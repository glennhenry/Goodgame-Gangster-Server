package game.domain.model.protobuf.equipment

import kotlinx.serialization.Serializable

@Serializable
data class PBEquipmentViewFoodRequest(
    val playerId: Long,
)
