package ui

class Tab(val id: Int, var url: String, var title: String)

// B-02 多标签页：开/关/切，current 为当前标签下标
class TabSet {
    private var tabs: MutebleList<Tab> = MutebleList()
    private var nextId: Int = 1
    var current: Int = -1

    fun open(url: String): Tab {
        val t = Tab(nextId, url, url)
        nextId = nextId + 1
        tabs.add(t)
        current = tabs.size - 1
        return t
    }

    fun close(id: Int): Boolean {
        val kept = MutebleList<Tab>()
        var i = 0
        var found = false
        while (i < tabs.size) {
            if (tabs[i].id == id) found = true
            else kept.add(tabs[i])
            i = i + 1
        }
        if (!found) return false
        tabs = kept
        if (current >= tabs.size) current = tabs.size - 1
        return true
    }

    fun switchTo(id: Int): Boolean {
        var i = 0
        while (i < tabs.size) {
            if (tabs[i].id == id) {
                current = i
                return true
            }
            i = i + 1
        }
        return false
    }

    fun count(): Int = tabs.size

    fun currentTab(): Tab {
        if (current < 0 || current >= tabs.size) return Tab(0, "", "")
        return tabs[current]
    }

    fun all(): MutebleList<Tab> = tabs
}
