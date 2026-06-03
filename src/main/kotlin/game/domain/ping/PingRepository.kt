package game.domain.ping

import encore.datastore.collection.PlayerId
import game.domain.model.protobuf.common.PBPlayerStatus
import game.domain.model.user.MafiaPoliceData
import game.domain.model.user.MafiaProgressData

interface PingRepository {
    suspend fun getMissionProgress(playerId: PlayerId): Result<MafiaProgressData>
    suspend fun updateMissionProgress(playerId: PlayerId, progress: MafiaProgressData): Result<Unit>

    suspend fun getPoliceData(playerId: PlayerId): Result<MafiaPoliceData>
    suspend fun updatePoliceData(playerId: PlayerId, policeData: MafiaPoliceData): Result<Unit>

    suspend fun getNextDuelTime(playerId: PlayerId): Result<Long>
    suspend fun updateNextDuelTime(playerId: PlayerId, time: Long): Result<Unit>

    suspend fun getPlayerStatus(playerId: PlayerId): Result<PBPlayerStatus>
    suspend fun updatePlayerStatus(playerId: PlayerId, status: PBPlayerStatus): Result<Unit>
}
