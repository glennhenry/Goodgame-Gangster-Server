package game.domain.mission

import game.domain.model.protobuf.common.PBMission
import game.domain.model.protobuf.mission.PBMissionViewResponse

class BlankMissionRepository: MissionRepository {
    override suspend fun getMissionViewResponse(playerId: Long): Result<PBMissionViewResponse> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMissionViewResponse(
        playerId: Long,
        viewResponse: PBMissionViewResponse
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getMissions(playerId: Long): Result<List<PBMission>> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMissions(
        playerId: Long,
        missions: List<PBMission>
    ): Result<Unit> {
        TODO("Not yet implemented")
    }
}
