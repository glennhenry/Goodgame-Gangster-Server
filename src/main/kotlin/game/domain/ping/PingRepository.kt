package game.domain.ping

import game.domain.model.protobuf.common.PBPlayerStatus
import game.domain.model.user.MafiaPoliceData
import game.domain.model.user.MafiaProgressData

interface PingRepository {
    suspend fun getMissionProgress(playerId: Long): Result<MafiaProgressData>
    suspend fun updateMissionProgress(playerId: Long, progress: MafiaProgressData): Result<Unit>

    suspend fun getPoliceData(playerId: Long): Result<MafiaPoliceData>
    suspend fun updatePoliceData(playerId: Long, policeData: MafiaPoliceData): Result<Unit>

    suspend fun getNextDuelTime(playerId: Long): Result<Long>
    suspend fun updateNextDuelTime(playerId: Long, time: Long): Result<Unit>

    suspend fun getPlayerStatus(playerId: Long): Result<PBPlayerStatus>
    suspend fun updatePlayerStatus(playerId: Long, status: PBPlayerStatus): Result<Unit>
}
