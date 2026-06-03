package game.domain.model.protobuf.equipment

import kotlinx.serialization.Serializable

@Serializable
data class PBEquipmentViewGearRequest(
    val playerId: Long?
)
