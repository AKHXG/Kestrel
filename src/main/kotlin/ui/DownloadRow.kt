package ui

import download.DownloadTask
import download.DownloadEngine
import download.etaSec

class DownloadRow(
    val id: Int,
    val title: String,
    val subtitle: String,
    val percent: Int,
    val speedText: String,
    val etaText: String,
    val stateText: String,
    val canPause: Boolean,
    val canResume: Boolean,
    val canCancel: Boolean
)

fun rowOf(t: DownloadTask): DownloadRow {
    var stateText = "未知"
    if (t.isRunning()) stateText = "下载中"
    else if (t.isPaused()) stateText = "已暂停"
    else if (t.isDone()) stateText = "已完成"
    else if (t.isFailed()) stateText = "失败：" + t.errorMessage
    else if (t.isCanceled()) stateText = "已取消"
    else if (t.isActive()) stateText = "等待中"

    val title = if (t.fileName.length > 0) t.fileName else t.url
    val sub = formatBytes(t.downloaded()) + " / " + formatBytes(t.total)
    val eta = etaSec(t.total, t.downloaded(), t.speed)
    return DownloadRow(
        t.id,
        title,
        sub,
        t.percent(),
        formatSpeed(t.speed),
        formatEta(eta),
        stateText,
        t.isRunning(),
        t.isPaused(),
        t.isActive() || t.isPaused()
    )
}

fun rowsOf(engine: DownloadEngine): MutableList<DownloadRow> {
    val out = MutableList<DownloadRow>()
    val list = engine.all()
    var i = 0
    while (i < list.size) {
        out.add(rowOf(list[i]))
        i = i + 1
    }
    return out
}
