package download

const val ERR_OK: Int = 0
const val ERR_CANCELED: Int = 1000
const val ERR_NET_CONNECT: Int = 1001
const val ERR_NET_TIMEOUT: Int = 1002
const val ERR_NET_RESET: Int = 1003
const val ERR_HTTP_STATUS: Int = 1004
const val ERR_RANGE_UNSUPPORTED: Int = 1005
const val ERR_TOO_MANY_REDIRECT: Int = 1006
const val ERR_DISK_FULL: Int = 2001
const val ERR_DISK_WRITE: Int = 2002
const val ERR_DISK_PERMISION: Int = 2003
const val ERR_MERGE: Int = 2004
const val ERR_UNKNOWN: Int = 9000

fun errorName(code: Int): String {
    if (code == ERR_OK) return "OK"
    if (code == ERR_CANCELED) return "已取消"
    if (code == ERR_NET_CONNECT) return "连接失败"
    if (code == ERR_NET_TIMEOUT) return "超时"
    if (code == ERR_NET_RESET) return "连接被重置"
    if (code == ERR_HTTP_STATUS) return "HTTP 状态异常"
    if (code == ERR_RANGE_UNSUPPORTED) return "服务器不支持 Range"
    if (code == ERR_TOO_MANY_REDIRECT) return "重定向次数超限"
    if (code == ERR_DISK_FULL) return "磁盘空间不足"
    if (code == ERR_DISK_WRITE) return "写盘失败"
    if (code == ERR_DISK_PERMISION) return "无写权限"
    if (code == ERR_MERGE) return "分片合并失败"
    return "未知错误"
}

fun isNetError(code: Int): Boolean = code >= 1000 && code < 2000
fun isDiskError(code: Int): Boolean = code >= 2000 && code < 3000
