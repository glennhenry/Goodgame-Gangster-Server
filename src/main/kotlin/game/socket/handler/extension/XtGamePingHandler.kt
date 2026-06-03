package game.socket.handler.extension

import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.domain.model.constants.toCity
import game.domain.model.protobuf.common.PBPlayerStatusConstants
import game.domain.model.response.PngResponse
import game.domain.model.response.toResponse
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import io.ktor.util.date.getTimeMillis
import kotlin.math.max
import kotlin.reflect.KClass

/**
 * png, which loads player's ping data (mission progress, duel cooldown, police, etc)
 *
 * this handler is static, it only handles png when apd (on game load) and png if game request themself.
 * the rest of ping data is sent by PingTask.
 */
class XtGamePingHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_PING
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val services = serverContext.requirePlayerContext(connection.playerId).subunits
        val profile = services.misc.getProfile()

        // update timer data on each ping
        // TO-DO update other timer than mission
        if (services.ping.getPlayerStatus() == PBPlayerStatusConstants.MISSION) {
            services.ping.tickMissionProgress()
        }

        val response = PngResponse(
            playerStatus = services.ping.getPlayerStatus() - 1,
            city = profile.cityId.toCity(),
            progressData = services.ping.getMissionProgress(),
            messageDataAmount = 0, // TO-DO only send the amount of new messages
            policeData = services.ping.getPoliceData(),
            duelCooldown = max(0, (getTimeMillis() - services.ping.getNextDuelTime()).toInt() / 1000),
            clanStatus = null
        )
        val pngXtResponse = XtBuilder.makeXt(
            command = XtConstants.COMMAND_PING,
            reqId = fanchant.reqId,
            statusCode = 0,
            mode = XtMode.Nothing,
            *response.toResponse().toTypedArray()
        )

        connection.write(pngXtResponse.toByteArray())
    }
}
