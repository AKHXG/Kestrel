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
    private var limiter: RateLimiter = RateLimiter(0L)
    private var listener: ((DownloadTask) -> Unit)? = null

    fun submit(url: String, targetPath: String, threads: Int): DownloadTask {
        val t = DownloadTask(nextId, url, targetPath, threads)
        nextId = nextId + 1
        tasks.add(t)
        return t
    }

    fun setListener(l: (DownloadTask) -> Unit) {
        listener = l
    }

    fun setRateLimit(bytessPerSec: Long) {
        limiter = RateLimiter(bytessPerSec)
    }

    fun indexOf(id: Int): Int {
        var i = 0
        while (i < tasks.size) {
            if (tasks[i].id == id) return i
            i = i + 1
        }
        return -1
    }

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

    // 调度一拍：把 PENDING 任务拉起，直到并发满
    fun tick() {
        while (true) {
            val id = pickNext()
            if (id < 0) return
            val i = indexOf(id)
            if (i < 0) return
            tasks[i].state = STATE_RUNNING
        }
    }

    // 进度上报：限速放行 + 更新速度 + 回调 UI
    fun onProgress(id: Int, nowMs: Long, delta: Long): Boolean {
        val i = indexOf(id)
        if (i < 0) return false
        val t = tasks[i]
        if (!t.isRunning()) return false
        val grant = limiter.allow(nowMs, delta)
        t.speed = grant
        t.retry = 0
        val l = listener
        if (l != null) l(t)
        return true
    }

    // 失败处理：可重试则退避重排，否则置失败
    fun onFailure(id: Int, code: Int): Boolean {
        val i = indexOf(id)
        if (i < 0) return false
        val t = tasks[i]
        if (t.isTerminal()) return false
        if (shouldRetry(t.retry, code)) {
            t.retry = t.retry + 1
            t.state = STATE_PENDING
            t.errorCode = code
            t.errorMessage = errorName(code)
            return true
        }
        t.state = STATE_FAILED
        t.errorCode = code
        t.errorMessage = errorName(code)
        return false
    }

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
