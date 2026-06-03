package game.socket.handler.extension

import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.serialization.Protobuf
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.io.encoding.Base64
import kotlin.reflect.KClass

/**
 * viewmissions, which loads player's available missions.
 */
class XtViewMissionsHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_VIEW_MISSIONS
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        // request is empty
        val mission = serverContext.requirePlayerContext(connection.playerId).subunits.mission

        // NOTE: tutorial mission and opponent is fixed in the client-side, so it can be unexpected
        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_VIEW_MISSIONS,
            reqId = fanchant.reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(mission.getMissionResponse()))
        )

        connection.write(xtRes.toByteArray())
    }
}
