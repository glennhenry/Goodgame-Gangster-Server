package game.domain.misc

import encore.subunit.Subunit
import encore.subunit.scope.PlayerScope
import game.domain.model.protobuf.common.PBPlayerProfile
import game.domain.model.user.MafiaUserData
import game.domain.model.user.PlayerInfo

class MiscSubunit(private val miscRepository: MiscRepository): Subunit<PlayerScope> {
    private var playerId: Long = 0
    private lateinit var profile: PBPlayerProfile
    private lateinit var mafiaUserData: MafiaUserData
    private lateinit var playerInfo: PlayerInfo

    fun getProfile(): PBPlayerProfile = profile
    fun getMafiaUserData(): MafiaUserData = mafiaUserData
    fun getPlayerInfo(): PlayerInfo = playerInfo

    fun getOtherMafiaUserData(playerId: Long): MafiaUserData {
        // TO-DO returns other
        return mafiaUserData
    }

    override suspend fun debut(scope: PlayerScope): Result<Unit> {
        return runCatching {
            this.playerId = scope.playerId.toLong()
            this.profile = miscRepository.getProfile(playerId.toString()).getOrThrow()
            this.playerInfo = miscRepository.getPlayerInfo(playerId.toString()).getOrThrow()
            this.mafiaUserData = miscRepository.getMafiaUserData(playerId.toString()).getOrThrow()
        }
    }

    override suspend fun disband(scope: PlayerScope): Result<Unit> {
        return runCatching { }
    }
}
