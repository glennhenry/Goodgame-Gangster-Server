package game.domain.misc

import game.domain.model.protobuf.common.PBPlayerProfile
import game.domain.model.user.MafiaUserData
import game.domain.model.user.PlayerInfo

/**
 * Repository for miscellaneous data in PlayerObjects
 */
interface MiscRepository {
    suspend fun getProfile(playerId: Long): Result<PBPlayerProfile>
    suspend fun updateProfile(playerId: Long, profile: PBPlayerProfile): Result<Unit>

    suspend fun getPlayerInfo(playerId: Long): Result<PlayerInfo>
    suspend fun updatePlayerInfo(playerId: Long, playerInfo: PlayerInfo): Result<Unit>

    suspend fun getMafiaUserData(playerId: Long): Result<MafiaUserData>
    suspend fun updateMafiaUserData(playerId: Long, mafiaUserData: MafiaUserData): Result<Unit>
}
