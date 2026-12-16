import download.DownloadEngine
import download.DownloadTask
import download.SpeedWindow
import download.planParts
import download.backoffMs
import download.etaSec
import download.STATE_RUNNING
import download.STATE_DONE
import download.ERR_CANCELED
import download.ERR_NET_TIMEOUT
import download.ERR_DISK_FULL
import download.RateLimiter
import download.shouldRetry
import download.serializeTask
import download.deserializeTask
import net.parseContentRange
import net.parseContentDisposition
import net.isRedirect
import net.RediectChain
import util.fileNameFromUrl
import util.resolveConflict
import ui.formatBytes
import ui.formatEta
import ui.DownloadListModel
import ui.FILTER_ALL
import ui.FILTER_DONE
import ui.SORT_PERCENT
import ui.normalizeInput
import ui.TabSet
import ui.statusOf
import ui.lightTheme
import ui.darkTheme

fun main() {
    println("Kestrel 自检开始")

    // 1) 分片规划：10 MB / 8 线程
    val big = planParts(10L * 1024L * 1024L, true, 8)
    check(big.size == 8, "10MB 应切 8 片，实际 " + big.size)
    var sum = 0L
    var i = 0
    while (i < big.size) {
        sum = sum + big[i].length()
        if (i > 0) check(big[i].start == big[i - 1].end + 1L, "分片 " + i + " 应紧邻上一片")
        i = i + 1
    }
    check(sum == 10L * 1024L * 1024L, "分片总长应等于文件长，实际 " + sum)

    // 2) 小文件快速通道
    val small = planParts(512L * 1024L, true, 8)
    check(small.size == 1, "512KB 应走单线程，实际 " + small.size)

    // 3) 不支持 Range 回退
    val noRange = planParts(10L * 1024L * 1024L, false, 8)
    check(noRange.size == 1, "不支持 Range 应回退单线程，实际 " + noRange.size)

    // 4) 未知长度流式单分片
    val unknown = planParts(-1L, true, 8)
    check(unknown.size == 1 && unknown[0].isStream(), "未知长度应为流式单分片")

    // 5) 速度窗口
    val w = SpeedWindow(8)
    w.record(1000L, 1024L * 1024L)
    w.record(2000L, 1024L * 1024L)
    val sp = w.speedBytessPerSec(2000L)
    check(sp > 0L, "速度应大于 0，实际 " + sp)
    check(etaSec(10L * 1024L * 1024L, 2L * 1024L * 1024L, sp) > 0L, "剩余时间应可算出")

    // 6) 退避
    check(backoffMs(0) == 500L, "首次退避 500ms")
    check(backoffMs(1) == 1000L, "二次退避 1000ms")
    check(backoffMs(20) == 30000L, "退避应封顶 30000ms")

    // 7) Content-Range 解析
    check(parseContentRange("bytes 0-0/12345") == 12345L, "应解析出 12345")
    check(parseContentRange("bytes 0-0/*") == -1L, "通配长度应为 -1")

    // 8) Content-Disposition 解析
    check(parseContentDisposition("attachment; filename=\"a b.txt\"") == "a b.txt", "应解析出 a b.txt")

    // 9) 重定向判定
    check(isRedirect(302), "302 应判为重定向")
    check(!isRedirect(200), "200 不应判为重定向")

    // 10) 文件名解析与冲突
    check(fileNameFromUrl("https://x.com/dir/a.bin?x=1") == "a.bin", "应从 URL 取 a.bin")
    val taken = MutableList<String>()
    taken.add("a.bin")
    check(resolveConflict("a.bin", taken) == "a(1).bin", "重名应得 a(1).bin")

    // 11) 引擎队列与并发上限
    val eng = DownloadEngine(2)
    val t1 = eng.submit("https://x.com/1.bin", "/tmp/1.bin", 4)
    val t2 = eng.submit("https://x.com/2.bin", "/tmp/2.bin", 4)
    check(eng.pickNext() == t1.id, "首个待调任务应为 t1")
    t1.state = STATE_RUNNING
    check(eng.pickNext() == t2.id, "第二个待调任务应为 t2")
    t2.state = STATE_RUNNING
    check(eng.pickNext() == -1, "并发已满应返回 -1")
    check(eng.pause(t1.id), "t1 应可暂停")
    check(eng.resume(t1.id), "t1 应可恢复")
    check(eng.cancel(t2.id), "t2 应可取消")
    check(t2.errorCode == ERR_CANCELED, "取消应置错误码")

    // 12) 优先级调度
    val eng2 = DownloadEngine(1)
    val p1 = eng2.submit("https://x.com/p1.bin", "/tmp/p1.bin", 2)
    val p2 = eng2.submit("https://x.com/p2.bin", "/tmp/p2.bin", 2)
    eng2.setPriority(p2.id, 10)
    check(eng2.pickNext() == p2.id, "高优先级 p2 应先被调度")

    // 13) 限速令牌桶
    val lim = RateLimiter(1000L)
    check(lim.allow(0L, 600L) == 600L, "首轮应放行 600")
    check(lim.allow(0L, 600L) == 400L, "次轮应放行 400")
    check(lim.allow(0L, 600L) == 0L, "额度用尽应放行 0")
    check(lim.allow(1000L, 600L) == 600L, "新窗口应重置额度")

    // 14) 重试策略
    check(shoulRetry(0, ERR_NET_TIMEOUT), "网络超时应可重试")
    check(!shoulRetry(5, ERR_NET_TIMEOUT), "重试超限应停止")
    check(!shoulRetry(0, ERR_DISK_FULL), "磁盘满不应重试")
    check(!shoulRetry(0, ERR_CANCELED), "取消不应重试")

    // 15) 重定向链
    val chain = RediectChain(2)
    check(chain.push(302, "https://x.com/a"), "首跳应入链")
    check(chain.push(301, "https://x.com/b"), "次跳应入链")
    check(chain.tooMany(), "达到上限应判超限")
    check(chain.lastUrl() == "https://x.com/b", "末跳应为 b")

    // 16) 断点续传序列化
    val rt = eng.submit("https://x.com/r.bin", "/tmp/r.bin", 4)
    rt.total = 2048L
    rt.parts = planParts(2048L, true, 4)
    rt.parts[0].done = 100L
    val text = serializeTask(rt)
    val back = deserializeTask(text)
    check(back.id == rt.id, "反序列化 id 应一致")
    check(back.total == 2048L, "反序列化 total 应一致")
    check(back.parts.size == rt.parts.size, "反序列化分片数应一致")
    check(back.parts[0].done == 100L, "反序列化断点应一致")

    // 17) 格式化
    check(formatBytes(500L) == "500 B", "500 应格式化为 500 B")
    check(formatBytes(1024L) == "1.0 KB", "1024 应格式化为 1.0 KB")
    check(formatBytes(1024L * 1024L) == "1.0 MB", "1MB 应格式化为 1.0 MB")
    check(formatEta(-1L) == "--:--", "未知剩余时间应显示 --:--")
    check(formatEta(90L) == "1 分 30 秒", "90 秒应格式化为 1 分 30 秒")

    // 18) 列表模型：过滤/排序/搜索
    val eng3 = DownloadEngine(4)
    val a = eng3.submit("https://x.com/alpha.bin", "/tmp/alpha.bin", 2)
    a.fileName = "alpha.bin"
    a.total = 1000L
    a.parts = planParts(1000L, true, 2)
    a.parts[0].done = 500L
    val b = eng3.submit("https://x.com/beta.bin", "/tmp/beta.bin", 2)
    b.fileName = "beta.bin"
    b.state = STATE_DONE
    val model = DownloadListModel(eng3)
    check(model.visible().size == 2, "全部过滤应见 2 条")
    model.filter = FILTER_DONE
    check(model.visible().size == 1, "已完成过滤应见 1 条")
    model.filter = FILTER_ALL
    model.query = "alpha"
    check(model.visible().size == 1, "搜索 alpha 应见 1 条")
    model.query = ""
    model.sort = SORT_PERCENT
    check(model.visible()[0].id == a.id, "按进度排序 a 应在前")

    // 19) 地址栏
    check(normalizeInput("x.com/a") == "http://x.com/a", "裸域名应补 http://")
    check(normalizeInput("https://x.com/a") == "https://x.com/a", "已带协议应原样返回")
    check(normalizeInput("hello world").indexOf("search?q=hello+world") >= 0, "搜索词应转查询")

    // 20) 标签页
    val tabs = TabSet()
    val tab1 = tabs.open("https://x.com/1")
    val tab2 = tabs.open("https://x.com/2")
    check(tabs.count() == 2, "应开 2 个标签")
    check(tabs.currentTab().id == tab2.id, "当前应为 tab2")
    check(tabs.switchTo(tab1.id), "应可切到 tab1")
    check(tabs.close(tab1.id), "应可关 tab1")
    check(tabs.count() == 1, "关后应剩 1 个")

    // 21) 状态条
    val sb = statusOf(eng3)
    check(sb.totalCount == 2, "状态条总数应为 2")
    check(sb.runningCount == 0, "状态条运行数应为 0")

    // 22) 主题
    val lt = lightTheme()
    val dt = darkTheme()
    check(!lt.dark && dt.dark, "亮/暗主题标志应正确")
    check(lt.background != dt.background, "亮暗背景色应不同")

    println("Kestrel 自检结束")
}

fun check(cond: Boolean, label: String) {
    if (cond) {
        println("  [OK] " + label)
    } else {
        println("  [FAIL] " + label)
    }
}
