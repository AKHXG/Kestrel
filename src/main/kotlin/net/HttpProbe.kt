package net

class ProbeResult(val rangeSupported: Boolean, val total: Long, val fileName: String, val finalUrl: String)

fun parseLong(text: String): Long {
    if (text.length == 0) return -1L
    var i = 0
    var neg = false
    if (text[0] == '-') {
        neg = true
        i = 1
    }
    var v = 0L
    while (i < text.length) {
        val c = text[i]
        if (c < '0' || c > '9') return -1L
        v = v * 10L + (c.toInt() - 48).toLong()
        i = i + 1
    }
    if (neg) return -v
    return v
}

// "bytes 0-0/12345" -> 12345 ; "bytes 0-0/*" -> -1
fun parseContentRange(value: String): Long {
    val slash = value.indexOf('/')
    if (slash < 0) return -1L
    val tail = value.substring(slash + 1).trim()
    if (tail.length == 0) return -1L
    if (tail == "*") return -1L
    return parseLong(tail)
}

// attachment; filename="a b.txt" -> a b.txt
// attachment; filename*=UTF-8''a.txt -> a.txt
fun parseContentDisposition(value: String): String {
    var key = "filename="
    var at = value.indexOf(key)
    if (at < 0) {
        key = "filename*="
        at = value.indexOf(key)
        if (at < 0) return ""
    }
    var rest = value.substring(at + key.length).trim()
    if (rest.length > 0 && rest[0] == '"') {
        rest = rest.substring(1)
        val q = rest.indexOf('"')
        if (q >= 0) rest = rest.substring(0, q)
    } else {
        val semi = rest.indexOf(';')
        if (semi >= 0) rest = rest.substring(0, semi)
    }
    val q2 = rest.indexOf("''")
    if (q2 >= 0) rest = rest.substring(q2 + 2)
    return rest.trim()
}

fun isRedirect(status: Int): Boolean {
    return status == 301 || status == 302 || status == 303 || status == 307 || status == 308
}

fun isRangeOk(status: Int): Boolean = status == 206
