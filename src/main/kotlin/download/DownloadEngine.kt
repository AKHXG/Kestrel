package download

const val BASE_BACKOFF_MS: Long = 500L
const val MAX_BACKOFF_MS: Long = 30000L
const val MAX_RETRY: Int = 5

fun backoffMs(retry: Int): Long {
    var v = BASE_BACKOFF_MS
    var i = 0
    while (i < retry) {
        v = v * 2L
        if (v >= MAX_BACKOFF_MS) return MAX_BACKOFF_MS
        i = i + 1
    }
    return v
}

class DownloadEngine(val maxConcurrent: Int) {
    private val tasks: MutableList<DownloadTask> = MutableList()
    private var nextId: Int = 1

    fun submit(url: String, targetPath: String, threads: Int): DownloadTask {
        val t = DownloadTask(nextId, url, targetPath, threads)
        nextId = nextId + 1
        tasks.add(t)
        return t
    }

    fun indexOf(id: Int): Int {
        var i = 0
        while (i < tasks.size) {
            if (tasks[i].id == id) return i
            i = i + 1
        }
        return -1
    }

    // D-11 优先级调整：数值越大越先调度
    fun setPriority(id: Int, pri: Int): Boolean {
        val i = indexOf(id)
        if (i < 0) return false
        tasks[i].priority = pri
        return true
    }

    fun pause(id: Int): Boolean {
        val i = indexOf(id)
        if (i < 0) return false
        val t = tasks[i]
        if (t.state != STATE_RUNNING) return false
        t.state = STATE_PAUSED
        return true
    }

    fun resume(id: Int): Boolean {
        val i = indexOf(id)
        if (i < 0) return false
        val t = tasks[i]
        if (t.state != STATE_PAUSED) return false
        t.state = STATE_PENDING
        return true
    }

    fun cancel(id: Int): Boolean {
        val i = indexOf(id)
        if (i < 0) return false
        val t = tasks[i]
        if (t.isTerminal()) return false
        t.state = STATE_CANCELED
        t.errorCode = ERR_CANCELED
        t.errorMessage = errorName(ERR_CANCELED)
        return true
    }

    fun runnings(): Int {
        var n = 0
        var i = 0
        while (i < tasks.size) {
            if (tasks[i].state == STATE_RUNNING) n = n + 1
            i = i + 1
        }
        return n
    }

    // 并发未满时，在 PENDING 中取 priority 最大者；同优先级按 id 升序（先到先调度）
    fun pickNext(): Int {
        if (runnings() >= maxConcurrent) return -1
        var best = -1
        var bestPri = -2147483648
        var i = 0
        while (i < tasks.size) {
            val t = tasks[i]
            if (t.state == STATE_PENDING) {
                if (best < 0 || t.priority > bestPri) {
                    bestPri = t.priority
                    best = t.id
                }
            }
            i = i + 1
        }
        return best
    }

    // 返回副本，避免 UI 层改到内部任务表
    fun all(): MutableList<DownloadTask> {
        val out = MutableList<DownloadTask>()
        var i = 0
        while (i < tasks.size) {
            out.add(tasks[i])
            i = i + 1
        }
        return out
    }
}
