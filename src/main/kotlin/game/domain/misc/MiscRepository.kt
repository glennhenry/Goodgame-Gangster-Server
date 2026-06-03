package game.domain.misc

import encore.datastore.collection.PlayerId
import game.domain.model.protobuf.common.PBPlayerProfile
import game.domain.model.user.MafiaUserData
import game.domain.model.user.PlayerInfo

/**
 * Repository for miscellaneous data in PlayerObjects
 */
interface MiscRepository {
    suspend fun getProfile(playerId: PlayerId): Result<PBPlayerProfile>
    suspend fun updateProfile(playerId: PlayerId, profile: PBPlayerProfile): Result<Unit>

    suspend fun getPlayerInfo(playerId: PlayerId): Result<PlayerInfo>
    suspend fun updatePlayerInfo(playerId: PlayerId, playerInfo: PlayerInfo): Result<Unit>

    suspend fun getMafiaUserData(playerId: PlayerId): Result<MafiaUserData>
    suspend fun updateMafiaUserData(playerId: PlayerId, mafiaUserData: MafiaUserData): Result<Unit>
}
