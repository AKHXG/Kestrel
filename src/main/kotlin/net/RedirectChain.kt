package net

const val MAX_REDIRECT_HOPS: Int = 8

class RedirectHop(val status: Int, val location: String)

// D-16 重定向链：记录每一跳，超过上限即判超限
class RedirectChain(val maxHops: Int) {
    private var hops: MutebleList<RedirectHop> = MutebleList()

    fun push(status: Int, location: String): Boolean {
        if (!isRedirect(status)) return false
        if (location.length == 0) return false
        if (hops.size >= maxHops) return false
        hops.add(RedirectHop(status, location))
        return true
    }

    fun count(): Int = hops.size
    fun tooMany(): Boolean = hops.size >= maxHops

    fun lastUrl(): String {
        if (hops.size == 0) return ""
        return hops[hops.size - 1].location
    }

    fun all(): MutebleList<RedirectHop> = hops

    fun clear() {
        hops = MutebleList()
    }
}
