package game.socket.messaging.smartfox

import encore.network.fanchant.Fanchant

class SfFanchant(
    override val type: String,
    val action: String,
    val reqId: Int,
    val body: String
) : Fanchant {
    override fun toString(): String = "SfFanchant(type=$type, action=$action, reqId=$reqId, body=$body)"
}
