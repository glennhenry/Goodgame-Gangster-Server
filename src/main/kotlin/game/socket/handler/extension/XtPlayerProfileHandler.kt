package game.socket.handler.extension

import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.serialization.Protobuf
import game.domain.model.protobuf.misc.PBMiscPlayerProfileResponse
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.io.encoding.Base64
import kotlin.reflect.KClass

/**
 * playerprofile, which gets player's profile.
 */
class XtPlayerProfileHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_PLAYER_PROFILE
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val services = serverContext.requirePlayerContext(connection.playerId).subunits

        val pbResponse = PBMiscPlayerProfileResponse(
            result = 1,
            playerId = connection.playerId.toLong(),
            playerName = services.misc.getProfile().name,
            profile = services.misc.getProfile(),
        )
        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_PLAYER_PROFILE,
            reqId = fanchant.reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )
        connection.write(xtRes.toByteArray())
    }
}
