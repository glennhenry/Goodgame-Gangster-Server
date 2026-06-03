package game.socket.handler.extension

import encore.acts.ActScope
import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.serialization.Protobuf
import game.domain.mission.MissionAct
import game.domain.mission.MissionActConcept
import game.domain.model.protobuf.common.PBPlayerStatusConstants
import game.domain.model.protobuf.mission.PBMissionStartRequest
import game.domain.model.protobuf.mission.PBMissionStartResponse
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import io.ktor.util.date.getTimeMillis
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.OptIn
import kotlin.Unit
import kotlin.io.encoding.Base64
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.seconds
import kotlin.with

class XtStartMissionHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_START_MISSION
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    private val APPROVED = 1
    private val BUSY = 2
    private val NOT_ENOUGH_ENERGY = 3
    private val MISSION_NOT_AVAILABLE = 4

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val request = Protobuf.decode<PBMissionStartRequest>(fanchant.pbPayload)
        val services = serverContext.requirePlayerContext(connection.playerId).subunits

        val status = services.ping.getPlayerStatus()
        val energy = services.misc.getMafiaUserData().userMissionEnergy

        // NOTE: tutorial mission and opponent is fixed in the client-side, so it can be unexpected
        // the server now generates random mission
        val (missionGiver, activeMission) = services.mission.getMissionById(request.missionNumber)

        // TO-DO I think energy was fixed and affected by player level and booster
        val requiredEnergy = 3

        val result = if (status != PBPlayerStatusConstants.FREE) {
            BUSY
        } else if (energy < requiredEnergy) {
            NOT_ENOUGH_ENERGY
        } else if (activeMission == null) {
            MISSION_NOT_AVAILABLE
        } else {
            APPROVED
        }

        val pbResponse = PBMissionStartResponse(
            result = result,
            playerStatus = status,
            progressTime = 0, // because mission start, progress start from 0
            remainingTime = activeMission?.time,
            missionGiver = missionGiver + 1, // missionGiver is index of activeMission so plus one
            missionId = activeMission?.id
        )

        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_START_MISSION,
            reqId = fanchant.reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )

        connection.write(xtRes.toByteArray())

        if (activeMission != null) {
            // updates MafiaProgressData to globally reflect a mission is ongoing
            services.ping.signalStartMission(getTimeMillis(), activeMission.id, activeMission.time, missionGiver)

            // register the task on mission complete
            serverContext.stageActDirector.run(
                act = MissionAct(serverContext),
                concept = MissionActConcept(connection, activeMission.time.seconds),
                scope = ActScope(connection.playerId, connection.connectionScope)
            )
        }
    }
}
