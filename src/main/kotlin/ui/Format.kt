package ui

fun oneDecimal(n: Long, unit: Long): String {
    val whole = n / unit
    val frac = (n % unit) * 10L / unit
    return "" + whole + "." + frac
}

fun formatBytes(n: Long): String {
    if (n < 0L) return "-" + formatBytes(-n)
    if (n < 1024L) return "" + n + " B"
    if (n < 1024L * 1024L) return oneDecimal(n, 1024L) + " KB"
    if (n < 1024L * 1024L * 1024L) return oneDecimal(n, 1024L * 1024L) + " MB"
    return oneDecimal(n, 1024L * 1024L * 1024L) + " GB"
}

fun formatSpeed(bytessPerSec: Long): String {
    if (bytessPerSec <= 0L) return "0 B/s"
    return formatBytes(bytessPerSec) + "/s"
}

fun pad2(n: Long): String {
    if (n < 10L) return "0" + n
    return "" + n
}

fun formatEta(sec: Long): String {
    if (sec < 0L) return "--:--"
    if (sec < 60L) return "" + sec + " 秒"
    val m = sec / 60L
    val s = sec % 60L
    if (m < 60L) return "" + m + " 分 " + pad2(s) + " 秒"
    val h = m / 60L
    val mm = m % 60L
    return "" + h + " 时 " + pad2(mm) + " 分"
}

fun formatPercent(p: Int): String = "" + p + "%"
