package game.socket.messaging.smartfox

import encore.network.fanchant.Fanchant
import encore.network.fanchant.guide.DecodeResult
import encore.network.fanchant.guide.FanchantGuide
import encore.utils.startsWithString
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class SfFanchantGuide : FanchantGuide<String> {
    private val builder = DocumentBuilderFactory.newInstance().newDocumentBuilder()

    override fun verify(data: ByteArray): Boolean {
        return data.startsWithString("<")
    }

    override fun tryDecode(data: ByteArray): DecodeResult<String> {
        return DecodeResult.Success(data.decodeToString())
    }

    override fun materialize(decoded: String): Fanchant {
        val doc: Document = builder.parse(decoded.trimEnd { it == '\u0000' }.byteInputStream())

        // <msg t="...">
        val msgElement = doc.documentElement
        val type = msgElement.getAttribute("t")

        // <body action="..." r="...">
        val bodyElement = msgElement.getElementsByTagName("body")
            .item(0) as Element
        val action = bodyElement.getAttribute("action")
        val reqId = bodyElement.getAttribute("r").toIntOrNull() ?: 0

        // Inner XML/text inside <body> … </body>
        val inner = bodyElement.childNodes.let { nodeList ->
            buildString {
                for (i in 0 until nodeList.length) {
                    val node = nodeList.item(i)
                    append(node.toString())
                }
            }.trim()
        }

        return SfFanchant(
            type = action,
            action = action,
            reqId = reqId,
            body = inner
        )
    }
}
