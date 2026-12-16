package download

import net.parseLong

// D-05 断点续传：把任务与各分片断点序列化为文本，便于落盘与恢复
fun splitBy(text: String, sep: Char): MutableList<String> {
    val out = MutableList<String>()
    var start = 0
    var i = 0
    while (i < text.length) {
        if (text[i] == sep) {
            out.add(text.substring(start, i))
            start = i + 1
        }
        i = i + 1
    }
    out.add(text.substring(start))
    return out
}

fun serializeTask(t: DownloadTask): String {
    var s = "task|" + t.id + "|" + t.url + "|" + t.targetPath + "|" + t.total + "|" + t.threads
        + "|" + t.state + "|" + t.priority + "|" + t.rangeSupported + "\n"
    var i = 0
    while (i < t.parts.size) {
        val p = t.parts[i]
        s = s + "part|" + p.index + "|" + p.start + "|" + p.end + "|" + p.done + "\n"
        i = i + 1
    }
    return s
}

fun deserializeTask(text: String): DownloadTask {
    val lines = splitBy(text, '\n')
    var t: DownloadTask = DownloadTask(0, "", "", 1)
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        if (line.length > 0) {
            val f = splitBy(line, '|')
            if (f.size >= 6 && f[0] == "task") {
                t = DownloadTask(parseLong(f[1]).toInt(), f[2], f[3], parseLong(f[5]).toInt())
                t.total = parseLong(f[4])
                if (f.size >= 7) t.state = parseLong(f[6]).toInt()
                if (f.size >= 8) t.priority = parseLong(f[7]).toInt()
                if (f.size >= 9) t.rangeSupported = f[8] == "true"
            } else if (f.size >= 5 && f[0] == "part") {
                val p = Part(parseLong(f[1]).toInt(), parseLong(f[2]), parseLong(f[3]))
                p.done = parseLong(f[4])
                t.parts.add(p)
            }
        }
        i = i + 1
    }
    return t
}
