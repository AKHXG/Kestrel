package download

// D-20 限速令牌桶：按 1 秒窗口放行字节，bytessPerSec <= 0 表示不限速
class RateLimiter(val bytessPerSec: Long) {
    private var windowStart: Long = -1L
    private var used: Long = 0L

    fun allow(nowMs: Long, want: Long): Long {
        if (bytessPerSec <= 0L) return want
        if (windowStart < 0L || nowMs - windowStart >= 1000L) {
            windowStart = nowMs
            used = 0L
        }
        val left = bytessPerSec - used
        if (left <= 0L) return 0L
        var grant = want
        if (grant > left) grant = left
        used = used + grant
        return grant
    }

    fun reset() {
        windowStart = -1L
        used = 0L
    }
}
