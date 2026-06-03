package game.domain.model.protobuf.equipment

import kotlinx.serialization.Serializable

@Serializable
data class PBEquipmentViewArmamentRequest(
    val playerId: Long?,
    val armamentNumber: Int?,
)
