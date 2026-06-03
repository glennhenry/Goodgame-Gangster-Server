package game.domain.misc

import game.domain.model.protobuf.common.PBPlayerProfile
import game.domain.model.user.MafiaUserData
import game.domain.model.user.PlayerInfo

class BlankMiscRepository: MiscRepository {
    override suspend fun getProfile(playerId: Long): Result<PBPlayerProfile> {
        TODO("Not yet implemented")
    }

    override suspend fun updateProfile(
        playerId: Long,
        profile: PBPlayerProfile
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getPlayerInfo(playerId: Long): Result<PlayerInfo> {
        TODO("Not yet implemented")
    }

    override suspend fun updatePlayerInfo(
        playerId: Long,
        playerInfo: PlayerInfo
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getMafiaUserData(playerId: Long): Result<MafiaUserData> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMafiaUserData(
        playerId: Long,
        mafiaUserData: MafiaUserData
    ): Result<Unit> {
        TODO("Not yet implemented")
    }
}
