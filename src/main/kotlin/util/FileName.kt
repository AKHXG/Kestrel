package util

fun fileNameFromUrl(url: String): String {
    var u = url
    val q = u.indexOf('?')
    if (q >= 0) u = u.substring(0, q)
    val h = u.indexOf('#')
    if (h >= 0) u = u.substring(0, h)
    var end = u.length
    while (end > 0 && u[end - 1] == '/') end = end - 1
    if (end == 0) return "download.bin"
    var start = end
    while (start > 0 && u[start - 1] != '/') start = start - 1
    val name = u.substring(start, end)
    if (name.length == 0) return "download.bin"
    return sanitize(name)
}

fun sanitize(name: String): String {
    var out = ""
    var i = 0
    while (i < name.length) {
        val c = name[i]
        if (c == '/' || c == '\\' || c == ':' || c == '*' || c == '?' || c == '"' || c == '<' || c == '>' || c == '|') {
            out = out + "_"
        } else {
            out = out + c
        }
        i = i + 1
    }
    if (out.length == 0) out = "download.bin"
    if (out.length > 128) {
        val dot = out.lastIndexOf('.')
        if (dot > 0 && out.length - dot <= 16) {
            val ext = out.substring(dot)
            val stem = out.substring(0, 128 - ext.length)
            out = stem + ext
        } else {
            out = out.substring(0, 128)
        }
    }
    return out
}

fun contains(list: MutableList<String>, v: String): Boolean {
    var i = 0
    while (i < list.size) {
        if (list[i] == v) return true
        i = i + 1
    }
    return false
}

fun resolveConflict(name: String, taken: MutableList<String>): String {
    if (!contains(taken, name)) return name
    val dot = name.lastIndexOf('.')
    var stem = name
    var ext = ""
    if (dot > 0) {
        stem = name.substring(0, dot)
        ext = name.substring(dot)
    }
    var n = 1
    while (n < 10000) {
        val cand = stem + "(" + n + ")" + ext
        if (!contains(taken, cand)) return cand
        n = n + 1
    }
    return name
}
