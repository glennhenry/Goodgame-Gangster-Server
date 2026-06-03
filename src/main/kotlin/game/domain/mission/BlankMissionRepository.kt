package game.domain.mission

import encore.datastore.collection.PlayerId
import game.domain.model.protobuf.common.PBMission
import game.domain.model.protobuf.mission.PBMissionViewResponse

class BlankMissionRepository: MissionRepository {
    override suspend fun getMissionViewResponse(playerId: PlayerId): Result<PBMissionViewResponse> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMissionViewResponse(
        playerId: PlayerId,
        viewResponse: PBMissionViewResponse
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getMissions(playerId: PlayerId): Result<List<PBMission>> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMissions(
        playerId: PlayerId,
        missions: List<PBMission>
    ): Result<Unit> {
        TODO("Not yet implemented")
    }
}
