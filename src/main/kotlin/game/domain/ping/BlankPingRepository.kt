package game.domain.ping

import game.domain.model.protobuf.common.PBPlayerStatus
import game.domain.model.user.MafiaPoliceData
import game.domain.model.user.MafiaProgressData

class BlankPingRepository: PingRepository {
    override suspend fun getMissionProgress(playerId: Long): Result<MafiaProgressData> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMissionProgress(
        playerId: Long,
        progress: MafiaProgressData
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getPoliceData(playerId: Long): Result<MafiaPoliceData> {
        TODO("Not yet implemented")
    }

    override suspend fun updatePoliceData(
        playerId: Long,
        policeData: MafiaPoliceData
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getNextDuelTime(playerId: Long): Result<Long> {
        TODO("Not yet implemented")
    }

    override suspend fun updateNextDuelTime(playerId: Long, time: Long): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getPlayerStatus(playerId: Long): Result<PBPlayerStatus> {
        TODO("Not yet implemented")
    }

    override suspend fun updatePlayerStatus(
        playerId: Long,
        status: PBPlayerStatus
    ): Result<Unit> {
        TODO("Not yet implemented")
    }
}
