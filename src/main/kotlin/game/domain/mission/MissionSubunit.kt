package game.domain.mission

import game.domain.model.protobuf.common.PBMission
import game.domain.model.protobuf.mission.PBMissionViewResponse
import encore.subunit.Subunit
import encore.subunit.scope.PlayerScope

class MissionSubunit(private val missionRepository: MissionRepository): Subunit<PlayerScope> {
    private var playerId: Long = 0
    private val missions = mutableListOf<PBMission>()
    // may need to refactor to split PlayerObjects from response
    private lateinit var missionViewResponse: PBMissionViewResponse

    fun getMissionById(missionId: Int): Pair<Int, PBMission?> {
        val idx = this.missions.indexOfFirst { it.id == missionId }
        return idx to this.missions.getOrNull(idx)
    }

    fun getAllMissions(): List<PBMission> = missions

    fun getMissionResponse(): PBMissionViewResponse = missionViewResponse

    override suspend fun debut(scope: PlayerScope): Result<Unit> {
        return runCatching {
            this.playerId = scope.playerId.toLong()
            this.missions.addAll(missionRepository.getMissions(playerId.toString()).getOrThrow())
            this.missionViewResponse = missionRepository.getMissionViewResponse(playerId.toString()).getOrThrow()
        }
    }

    override suspend fun disband(scope: PlayerScope): Result<Unit> {
        return Result.success(Unit)
    }
}
