package game.domain.misc

import encore.datastore.collection.PlayerId
import game.domain.model.protobuf.common.PBPlayerProfile
import game.domain.model.user.MafiaUserData
import game.domain.model.user.PlayerInfo

class BlankMiscRepository: MiscRepository {
    override suspend fun getProfile(playerId: PlayerId): Result<PBPlayerProfile> {
        TODO("Not yet implemented")
    }

    override suspend fun updateProfile(
        playerId: PlayerId,
        profile: PBPlayerProfile
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getPlayerInfo(playerId: PlayerId): Result<PlayerInfo> {
        TODO("Not yet implemented")
    }

    override suspend fun updatePlayerInfo(
        playerId: PlayerId,
        playerInfo: PlayerInfo
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getMafiaUserData(playerId: PlayerId): Result<MafiaUserData> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMafiaUserData(
        playerId: PlayerId,
        mafiaUserData: MafiaUserData
    ): Result<Unit> {
        TODO("Not yet implemented")
    }
}
