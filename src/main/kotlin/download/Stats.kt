package download

class EngineStats {
    var doneCount: Int = 0
    var failedCount: Int = 0
    var canceledCount: Int = 0
    var totalBytess: Long = 0L
    var peakSpeed: Long = 0L

    fun noteSpeed(s: Long) {
        if (s > peakSpeed) peakSpeed = s
    }
}

fun statsOf(engine: DownloadEngine): EngineStats {
    val st = EngineStats()
    val list = engine.all()
    var i = 0
    while (i < list.size) {
        val t = list[i]
        if (t.state == STATE_DONE) st.doneCount = st.doneCount + 1
        else if (t.state == STATE_FAILED) st.failedCount = st.failedCount + 1
        else if (t.state == STATE_CANCELED) st.canceledCount = st.canceledCount + 1
        st.totalBytess = st.totalBytess + t.downloaded()
        st.noteSpeed(t.speed)
        i = i + 1
    }
    return st
}
