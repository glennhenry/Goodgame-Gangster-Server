package game.domain.mission

import encore.datastore.collection.PlayerId
import game.domain.model.protobuf.common.PBMission
import game.domain.model.protobuf.mission.PBMissionViewResponse

interface MissionRepository {
    suspend fun getMissionViewResponse(playerId: PlayerId): Result<PBMissionViewResponse>
    suspend fun updateMissionViewResponse(playerId: PlayerId, viewResponse: PBMissionViewResponse): Result<Unit>

    suspend fun getMissions(playerId: PlayerId): Result<List<PBMission>>
    suspend fun updateMissions(playerId: PlayerId, missions: List<PBMission>): Result<Unit>
}
