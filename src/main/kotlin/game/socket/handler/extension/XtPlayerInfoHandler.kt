package game.socket.handler.extension

import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.domain.model.user.toPayload
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlin.reflect.KClass

/**
 * OIO, which gets player's info.
 */
class XtPlayerInfoHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_PLAYER_INFO
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val services = serverContext.requirePlayerContext(connection.playerId).subunits

        val oioRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_PLAYER_INFO,
            reqId = fanchant.reqId,
            statusCode = 0,
            mode = XtMode.Nothing,
            services.misc.getPlayerInfo().toPayload()
        )
        connection.write(oioRes.toByteArray())
    }
}
