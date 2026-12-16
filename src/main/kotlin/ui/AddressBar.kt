package ui

// B-01 地址栏：裸域名补协议，非 URL 输入转搜索引擎查询
fun isUrlLike(text: String): Boolean {
    if (text.length == 0) return false
    if (text.indexOf("://") >= 0) return true
    if (text.indexOf(".") >= 0 && text.indexOf(" ") < 0) return true
    return false
}

fun encodeQuery(text: String): String {
    var out = ""
    var i = 0
    while (i < text.length) {
        val c = text[i]
        if (c == ' ') out = out + "+"
        else out = out + c
        i = i + 1
    }
    return out
}

fun normalizeInput(text: String): String {
    val t = text.trim()
    if (t.length == 0) return ""
    if (t.indexOf("://") >= 0) return t
    if (isUrlLike(t)) return "http://" + t
    return "https://www.bing.com/search?q=" + encodeQuery(t)
}
