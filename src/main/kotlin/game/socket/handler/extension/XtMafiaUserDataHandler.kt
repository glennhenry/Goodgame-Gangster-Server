package game.socket.handler.extension

import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.fancam.Fancam
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.domain.model.user.toOudResponse
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlin.reflect.KClass

/**
 * OUD, which load mafia user data (kind of player's metadata).
 */
class XtMafiaUserDataHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_MAFIA_USER_DATA
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val services = serverContext.requirePlayerContext(connection.playerId).subunits

        Fancam.debug { "Got OUD: ${fanchant.stringParts.joinToString()}" }

        // if request don't appear, then it's player itself
        val reqPlayerId = fanchant.stringParts.firstOrNull()?.toLong() ?: connection.playerId.toLong()

        val mafiaUserData = services.misc.getOtherMafiaUserData(reqPlayerId)

        val oudXtResponse = XtBuilder.makeXt(
            command = XtConstants.COMMAND_MAFIA_USER_DATA,
            reqId = fanchant.reqId,
            statusCode = 0,
            mode = XtMode.Nothing,
            connection.playerId,
            mafiaUserData.toOudResponse()
        )
        connection.write(oudXtResponse.toByteArray())
    }
}
