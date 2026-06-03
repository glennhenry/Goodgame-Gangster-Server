package game.socket.handler.extension

import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.fancam.Fancam
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.serialization.Protobuf
import game.domain.fight.FightSubunit
import game.domain.model.protobuf.common.Difficulty
import game.domain.model.protobuf.common.PBCharacterClass
import game.domain.model.protobuf.common.PBPlayerProfile
import game.domain.model.protobuf.common.PBPlayerStatusConstants
import game.domain.model.protobuf.common.toFightReward
import game.domain.model.protobuf.fight.PBFight
import game.domain.model.protobuf.mission.PBMissionQuitMissionResponse
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.io.encoding.Base64
import kotlin.random.Random
import kotlin.reflect.KClass

class XtQuitMissionHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_QUIT_MISSION
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    private val CONTINUE_MISSION_TO_FIGHT = 1
    private val NOT_ENOUGH_GOLD_TO_SKIP = 2
    private val ABANDON_MISSION = 4

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val services = serverContext.requirePlayerContext(connection.playerId).subunits
        val playerProfile = services.misc.getProfile()

        val missionId = services.ping.getMissionProgress().actionId
        val activeMission =
            requireNotNull(services.mission.getMissionById(missionId).second) { "activeMission null during quitmission handling" }

        val result = if (services.ping.getPlayerStatus() == PBPlayerStatusConstants.MISSION) {
            // mission still in progress
            // two possibility: skip timer with gold or abandon mission
            // TO-DO
            ABANDON_MISSION

        } else if (services.ping.getPlayerStatus() == PBPlayerStatusConstants.FINISH_MISSION) {
            // mission completed normally, continue to fight
            CONTINUE_MISSION_TO_FIGHT
        } else {
            Fancam.warn { "Invalid state during QuitMission handling, status: ${services.ping.getPlayerStatus()}" }
            ABANDON_MISSION
        }

        val fightResult = continueMissionToFight(
            playerId = connection.playerId.toLong(),
            playerProfile = playerProfile,
            opponentClass = activeMission.opponentClass,
            fightSubunit = serverContext.subunits.fight
        )

        // supposedly:
        // - update achievement
        // - update player level, stats

        // 20% chance of obtaining 1-100 gold
        val goldChance = 0.2
        val goldAmount = if (Random.nextDouble() < goldChance) Random.nextInt(1, 100) else 0

        // reward from mission data
        val reward = activeMission.toFightReward(gold = goldAmount)

        val response = PBMissionQuitMissionResponse(
            result = result,
            fight = fightResult,
            reward = reward
        )

        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_QUIT_MISSION,
            reqId = fanchant.reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(response))
        )

        connection.write(xtRes.toByteArray())
    }

    fun continueMissionToFight(
        playerId: Long,
        playerProfile: PBPlayerProfile,
        opponentClass: PBCharacterClass,
        fightSubunit: FightSubunit
    ): PBFight {
        val playerLevel = playerProfile.level
        val playerFighter = fightSubunit.createPlayerFighter(
            id = playerId,
            weaponDmgRange = (3 * playerLevel)..(8 * playerLevel),
            playerProfile = playerProfile
        )

        val npcProfile = PBPlayerProfile.generateProfileRelativeToPlayer(
            characterClass = opponentClass,
            playerProfile = playerProfile,
            difficulty = Difficulty.VERY_EASY,
        )
        val npcFighter = fightSubunit.createNPCFighter(
            weaponDmgRange = (1 * playerLevel)..(4 * playerLevel),
            npcProfile = npcProfile
        )

        val fightResult = fightSubunit.beginFight(
            leftFighter = playerFighter,
            rightFighter = npcFighter
        )

        return fightResult
    }
}
