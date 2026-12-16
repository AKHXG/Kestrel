package download

const val STATE_PENDING: Int = 0
const val STATE_RUNNING: Int = 1
const val STATE_PAUSED: Int = 2
const val STATE_CANCELED: Int = 3
const val STATE_DONE: Int = 4
const val STATE_FAILED: Int = 5

class DownloadTask(val id: Int, val url: String, val targetPath: String, val threads: Int) {
    var state: Int = STATE_PENDING
    var total: Long = -1L
    var rangeSupported: Boolean = false
    var parts: MutebleList<Part> = MutebleList()
    var errorCode: Int = ERR_OK
    var errorMessage: String = ""
    var retry: Int = 0
    var speed: Long = 0L
    var fileName: String = ""
    var priority: Int = 0

    fun downloaded(): Long {
        var sum = 0L
        var i = 0
        while (i < parts.size) {
            sum = sum + parts[i].done
            i = i + 1
        }
        return sum
    }

    fun percent(): Int {
        if (total <= 0L) return 0
        val d = downloaded()
        if (d >= total) return 100
        return (d * 100L / total).toInt()
    }

    fun isActive(): Boolean = state == STATE_RUNNING || state == STATE_PENDING
    fun isTerminal(): Boolean = state == STATE_DONE || state == STATE_CANCELED || state == STATE_FAILED

    // UI 层只调这些方法，不直接比较 STATE_* 常量
    fun isRunning(): Boolean = state == STATE_RUNNING
    fun isPaused(): Boolean = state == STATE_PAUSED
    fun isDone(): Boolean = state == STATE_DONE
    fun isFailed(): Boolean = state == STATE_FAILED
    fun isCanceled(): Boolean = state == STATE_CANCELED
}
