package game.domain.model.protobuf.misc

import kotlinx.serialization.Serializable

@Serializable
data class PBMiscPlayerProfileRequest(
    val playerId: Long?,
    val playerName: String?,
    val shortInfo: Boolean
)
