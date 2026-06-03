package game.domain.mission

import game.domain.model.protobuf.common.PBMission
import game.domain.model.protobuf.mission.PBMissionViewResponse

interface MissionRepository {
    suspend fun getMissionViewResponse(playerId: Long): Result<PBMissionViewResponse>
    suspend fun updateMissionViewResponse(playerId: Long, viewResponse: PBMissionViewResponse): Result<Unit>

    suspend fun getMissions(playerId: Long): Result<List<PBMission>>
    suspend fun updateMissions(playerId: Long, missions: List<PBMission>): Result<Unit>
}
