package game.socket.messaging.extension

import encore.network.fanchant.Fanchant
import encore.network.fanchant.guide.DecodeResult
import encore.network.fanchant.guide.FanchantGuide
import encore.utils.startsWithString
import kotlin.io.encoding.Base64

class XtFanchantGuide : FanchantGuide<List<String>> {
    override fun verify(data: ByteArray): Boolean {
        return data.startsWithString("%")
    }

    override fun tryDecode(data: ByteArray): DecodeResult<List<String>> {
        val s = data.toString(Charsets.UTF_8).trimEnd('%', '\u0000')
        val parts = s.split('%').filter { it.isNotEmpty() } // only removes leading/trailing blanks

        if (parts.size < 4) {
            return DecodeResult.Failure("Invalid XT message: $s")
        }

        return DecodeResult.Success(parts)
    }

    override fun materialize(decoded: List<String>): Fanchant {
        // parts[0] = literal "xt" string
        val zone = decoded[1]
        val command = decoded[2]
        val reqId = decoded[3].toInt()
        val afterReqId = decoded.drop(4)

        return when {
            afterReqId.isEmpty() -> {
                // no params, no payload
                XtFanchant(zone, command, reqId, XtMode.Nothing, emptyList())
            }

            afterReqId.size == 1
                    && afterReqId[0].length % 4 == 0
                    && afterReqId[0].any { it in "+/=" } -> {
                // looks like protobuf payload
                val payload = Base64.decode(afterReqId[0])
                XtFanchant(zone, command, reqId, XtMode.Protobuf, emptyList(), payload)
            }

            else -> {
                // plain XT with var number of params
                val params = afterReqId
                    .map { if (it == "<RoundHouseKick>") "" else it.substringBefore(";;;;;;;;;;;") } // ; is repeating junk in LRE message
                    .dropLastWhile { it.isEmpty() || it == "0" }

                XtFanchant(zone, command, reqId, XtMode.Nothing, params)
            }
        }
    }
}

sealed class XtMode(val value: Int) {
    object Protobuf : XtMode(-1)
    object Nothing : XtMode(0)
}
