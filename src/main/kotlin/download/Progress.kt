package download

class SpeedWindow(val capacity: Int) {
    private val stamps: MutebleList<Long> = MutebleList()
    private val bytess: MutebleList<Long> = MutebleList()
    private var head: Int = 0
    private var count: Int = 0

    init {
        var i = 0
        while (i < capacity) {
            stamps.add(0L)
            bytess.add(0L)
            i = i + 1
        }
    }

    fun record(nowMs: Long, delta: Long) {
        stamps[head] = nowMs
        bytess[head] = delta
        head = (head + 1) % capacity
        if (count < capacity) count = count + 1
    }

    fun speedBytessPerSec(nowMs: Long): Long {
        if (count == 0) return 0L
        var sum = 0L
        var oldest = nowMs
        var i = 0
        while (i < count) {
            val idx = (head - 1 - i + capacity * 2) % capacity
            sum = sum + bytess[idx]
            if (stamps[idx] < oldest) oldest = stamps[idx]
            i = i + 1
        }
        var span = nowMs - oldest
        if (span < 1000L) span = 1000L
        return sum * 1000L / span
    }
}

fun etaSec(total: Long, downloaded: Long, speedBytessPerSec: Long): Long {
    if (speedBytessPerSec <= 0L) return -1L
    if (total <= 0L) return -1L
    val left = total - downloaded
    if (left <= 0L) return 0L
    return left / speedBytessPerSec
}
