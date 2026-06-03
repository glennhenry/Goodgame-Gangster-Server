package game.socket.messaging.extension

import encore.network.fanchant.Fanchant

data class XtFanchant(
    val zone: String?,
    val command: String,
    val reqId: Int,
    val mode: XtMode,
    val stringParts: List<String> = emptyList(),
    val pbPayload: ByteArray = byteArrayOf(0),
) : Fanchant {
    override val type: String = command

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as XtFanchant

        if (reqId != other.reqId) return false
        if (zone != other.zone) return false
        if (command != other.command) return false
        if (mode != other.mode) return false
        if (stringParts != other.stringParts) return false
        if (!pbPayload.contentEquals(other.pbPayload)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = reqId
        result = 31 * result + (zone?.hashCode() ?: 0)
        result = 31 * result + command.hashCode()
        result = 31 * result + mode.hashCode()
        result = 31 * result + stringParts.hashCode()
        result = 31 * result + pbPayload.contentHashCode()
        return result
    }
}
