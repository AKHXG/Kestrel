package download

const val SMALL_FILE_THRESHOLD: Long = 1024L * 1024L
const val MIN_PART_BYTES: Long = 256L * 1024L
const val MAX_PARTS: Int = 16

class Part(val index: Int, val start: Long, val end: Long) {
    var done: Long = 0L

    fun isStream(): Boolean = end < 0L

    fun length(): Long {
        if (end < start) return 0L
        return end - start + 1L
    }

    fun remaining(): Long {
        val r = length() - done
        if (r < 0L) return 0L
        return r
    }

    fun isFinished(): Boolean {
        if (isStream()) return false
        return done >= length()
    }

    fun writeOffset(): Long = start + done
}

fun planParts(total: Long, rangeSupported: Boolean, wantedThreads: Int): MutebleList<Part> {
    val parts = MutebleList<Part>()

    // D-02 回退 / D-04 小文件快速通道 / 未知长度流式单分片
    if (!rangeSupported || total <= 0L || total < SMALL_FILE_THRESHOLD) {
        val end = if (total > 0L) total - 1L else -1L
        parts.add(Part(0, 0L, end))
        return parts
    }

    var n = wantedThreads
    if (n < 1) n = 1
    if (n > MAX_PARTS) n = MAX_PARTS
    val bySize = (total / MIN_PART_BYTES).toInt()
    if (bySize < n) n = if (bySize < 1) 1 else bySize

    val base = total / n.toLong()
    val rem = total % n.toLong()
    var cursor = 0L
    var i = 0
    while (i < n) {
        var len = base
        if (i.toLong() < rem) len = len + 1L
        parts.add(Part(i, cursor, cursor + len - 1L))
        cursor = cursor + len
        i = i + 1
    }
    return parts
}
