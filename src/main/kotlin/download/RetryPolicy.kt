package download

// D-06 / D-07：区分可重试与不可重试错误，避免对磁盘满、取消、Range 不支持做无意义重试
fun isRetryable(code: Int): Boolean {
    if (code == ERR_CANCELED) return false
    if (code == ERR_DISK_FULL) return false
    if (code == ERR_DISK_PERMISION) return false
    if (code == ERR_RANGE_UNSUPPORTED) return false
    if (code == ERR_TOO_MANY_REDIRECT) return false
    return true
}

fun shouldRetry(retry: Int, code: Int): Boolean {
    if (retry >= MAX_RETRY) return false
    return isRetryable(code)
}

fun nextRetryDelay(retry: Int): Long = backoffMs(retry)
