package game.domain.model.protobuf.misc

import game.Globals
import game.domain.model.protobuf.common.PBPlayerProfile
import kotlinx.serialization.Serializable

/**
 * result is enum where OK = 1, PLAYER_UNKNOWN = 2, INVALID_NAME = 3
 */
@Serializable
data class PBMiscPlayerProfileResponse(
    val result: Int = 1,
    val playerId: Long?,
    val playerName: String?,
    val profile: PBPlayerProfile?
) {
    companion object {
        fun dummy(): PBMiscPlayerProfileResponse {
            return PBMiscPlayerProfileResponse(
                result = 1,
                playerId = Globals.ADMIN_PLAYER_ID,
                playerName = Globals.ADMIN_USERNAME,
                profile = PBPlayerProfile.dummy()
            )
        }
    }
}
