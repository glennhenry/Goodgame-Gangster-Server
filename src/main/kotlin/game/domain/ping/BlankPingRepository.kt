package game.domain.ping

import encore.datastore.collection.PlayerId
import game.domain.model.protobuf.common.PBPlayerStatus
import game.domain.model.user.MafiaPoliceData
import game.domain.model.user.MafiaProgressData

class BlankPingRepository: PingRepository {
    override suspend fun getMissionProgress(playerId: PlayerId): Result<MafiaProgressData> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMissionProgress(
        playerId: PlayerId,
        progress: MafiaProgressData
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getPoliceData(playerId: PlayerId): Result<MafiaPoliceData> {
        TODO("Not yet implemented")
    }

    override suspend fun updatePoliceData(
        playerId: PlayerId,
        policeData: MafiaPoliceData
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getNextDuelTime(playerId: PlayerId): Result<Long> {
        TODO("Not yet implemented")
    }

    override suspend fun updateNextDuelTime(
        playerId: PlayerId,
        time: Long
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getPlayerStatus(playerId: PlayerId): Result<PBPlayerStatus> {
        TODO("Not yet implemented")
    }

    override suspend fun updatePlayerStatus(
        playerId: PlayerId,
        status: PBPlayerStatus
    ): Result<Unit> {
        TODO("Not yet implemented")
    }
}
