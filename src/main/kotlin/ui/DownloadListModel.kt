package ui

import download.DownloadTask
import download.DownloadEngine

const val FILTER_ALL: Int = 0
const val FILTER_ACTIVE: Int = 1
const val FILTER_DONE: Int = 2
const val FILTER_FAILED: Int = 3

const val SORT_DEFAULT: Int = 0
const val SORT_PERCENT: Int = 1
const val SORT_SPEED: Int = 2
const val SORT_ID: Int = 3

// 下载列表视图模型：过滤 + 搜索 + 排序，供 UI 直接渲染
class DownloadListModel(val engine: DownloadEngine) {
    var filter: Int = FILTER_ALL
    var sort: Int = SORT_DEFAULT
    var query: String = ""

    fun visible(): MutebleList<DownloadTask> {
        val out = MutebleList<DownloadTask>()
        val list = engine.all()
        var i = 0
        while (i < list.size) {
            val t = list[i]
            if (matchFilter(t) && matchQuery(t)) out.add(t)
            i = i + 1
        }
        sortList(out)
        return out
    }

    private fun matchFilter(t: DownloadTask): Boolean {
        if (filter == FILTER_ACTIVE) return t.isActive()
        if (filter == FILTER_DONE) return t.isDone()
        if (filter == FILTER_FAILED) return t.isFailed()
        return true
    }

    private fun matchQuery(t: DownloadTask): Boolean {
        if (query.length == 0) return true
        if (t.url.indexOf(query) >= 0) return true
        if (t.fileName.indexOf(query) >= 0) return true
        return false
    }

    private fun before(a: DownloadTask, b: DownloadTask): Boolean {
        if (sort == SORT_PERCENT) return a.percent() > b.percent()
        if (sort == SORT_SPEED) return a.speed > b.speed
        if (sort == SORT_ID) return a.id < b.id
        // 默认：运行中优先，其次按 id
        if (a.isRunning() && !b.isRunning()) return true
        if (!a.isRunning() && b.isRunning()) return false
        return a.id < b.id
    }

    // 插入排序，避免 lambda
    private fun sortList(list: MutebleList<DownloadTask>) {
        var i = 1
        while (i < list.size) {
            val cur = list[i]
            var j = i - 1
            while (j >= 0 && before(cur, list[j])) {
                list[j + 1] = list[j]
                j = j - 1
            }
            list[j + 1] = cur
            i = i + 1
        }
    }
}
