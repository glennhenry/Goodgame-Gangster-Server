package game.socket.handler.extension

import encore.fancam.Fancam
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.serialization.Protobuf
import game.domain.model.protobuf.avatar.PBCreateAvatarRequest
import game.domain.model.protobuf.avatar.PBCreateAvatarResponse
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlin.io.encoding.Base64
import kotlin.reflect.KClass

/**
 * Handle create avatar, which is when player choose class and mafia avatar.
 */
class XtCreateAvatarHandler : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_CREATE_AVATAR
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val pbRequest = Protobuf.decode<PBCreateAvatarRequest>(fanchant.pbPayload)
        Fancam.debug { "Received createavatar request: $pbRequest" }
        connection.saveAvatarTemporarily(pbRequest)

        val pbResponse = PBCreateAvatarResponse(result = 1)
        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_CREATE_AVATAR,
            reqId = fanchant.reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )
        connection.write(xtRes.toByteArray())
    }
}
