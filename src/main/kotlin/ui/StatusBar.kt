package ui

import download.DownloadEngine

class StatusBar(val runningCount: Int, val totalCount: Int, val totalSpeed: Long, val totalPercent: Int)

// 底部状态条：聚合运行数、总速度、总进度
fun statusOf(engine: DownloadEngine): StatusBar {
    val list = engine.all()
    var running = 0
    var speed = 0L
    var done = 0L
    var total = 0L
    var i = 0
    while (i < list.size) {
        val t = list[i]
        if (t.isRunning()) running = running + 1
        speed = speed + t.speed
        done = done + t.downloaded()
        if (t.total > 0L) total = total + t.total
        i = i + 1
    }
    var pct = 0
    if (total > 0L) pct = (done * 100L / total).toInt()
    return StatusBar(running, list.size, speed, pct)
}
