package ui

class Tab(val id: Int, var url: String, var title: String)

// B-02 多标签页：开/关/切，current 为当前标签下标
class TabSet {
    private var tabs: MutableList<Tab> = MutableList()
    private var nextId: Int = 1
    var current: Int = -1

    fun open(url: String): Tab {
        val t = Tab(nextId, url, url)
        nextId = nextId + 1
        tabs.add(t)
        current = tabs.size - 1
        return t
    }

    // 关闭后修正 current：关前置标签则前移一位；关当前标签则指向同下标的后续标签，越界则退到末尾
    fun close(id: Int): Boolean {
        var rem = -1
        var i = 0
        while (i < tabs.size && rem < 0) {
            if (tabs[i].id == id) rem = i
            i = i + 1
        }
        if (rem < 0) return false

        val kept = MutableList<Tab>()
        i = 0
        while (i < tabs.size) {
            if (i != rem) kept.add(tabs[i])
            i = i + 1
        }
        tabs = kept

        if (tabs.size == 0) {
            current = -1
            return true
        }
        if (rem < current) {
            current = current - 1
        } else if (rem == current) {
            if (current >= tabs.size) current = tabs.size - 1
        }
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

    // 返回副本，避免调用方改到内部列表
    fun all(): MutableList<Tab> {
        val out = MutableList<Tab>()
        var i = 0
        while (i < tabs.size) {
            out.add(tabs[i])
            i = i + 1
        }
        return out
    }
}
