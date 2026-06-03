package game.socket.messaging.smartfox

import encore.utils.toInt

object SfBuilder {
    fun makeSys(action: String, r: Int = 0, inner: String = ""): String {
        return "<msg t='sys'><body action='$action' r='$r'>$inner</body></msg>\u0000"
    }

    fun apiOK(): String {
        return makeSys("apiOK")
    }

    fun logOK(r: Int, userId: Int, isMod: Boolean, name: String): String {
        return makeSys("logOK", r, "<login id='$userId' mod='${isMod.toInt()}' n='$name'/>")
    }

    fun logKO(r: Int, error: String): String {
        return makeSys("logKO", r, "<login e='$error'/>")
    }

    fun joinOk(r: Int, pid: Int): String {
        val inner = XmlBuilder("pid")
            .attr("id", pid.toString())
            .child("vars") {}
            .child("uLs") { attr("r", r.toString()) }
            .build()

        return makeSys("joinOK", r, inner)
    }

    /**
     * Round trip response. I think it signify the start of periodic ping.
     */
    fun roundTripResponse(r: Int = 1): String {
        return makeSys(action = "roundTripRes", r = r, inner = "")
    }
}

class XmlBuilder(private val name: String) {
    private val attributes = mutableMapOf<String, String>()
    private val children = mutableListOf<XmlBuilder>()
    private var textContent: String? = null

    fun attr(key: String, value: String): XmlBuilder {
        attributes[key] = value
        return this
    }

    fun text(value: String): XmlBuilder {
        textContent = value
        return this
    }

    fun child(name: String, block: XmlBuilder.() -> Unit = {}): XmlBuilder {
        val child = XmlBuilder(name)
        child.block()
        children.add(child)
        return this
    }

    fun build(indent: String = ""): String {
        val attrs = if (attributes.isNotEmpty()) {
            attributes.entries.joinToString(" ") { "${it.key}='${it.value}'" }
        } else ""
        val openTag = if (attrs.isNotEmpty()) "<$name $attrs>" else "<$name>"

        val inner = buildString {
            textContent?.let { append(it) }
            children.forEach { append(it.build(indent + "  ")) }
        }

        return if (inner.isEmpty()) {
            if (attrs.isNotEmpty()) "<$name $attrs/>" else "<$name/>"
        } else {
            "$openTag$inner</$name>"
        }
    }
}
