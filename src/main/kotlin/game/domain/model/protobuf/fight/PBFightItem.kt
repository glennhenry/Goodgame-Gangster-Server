package game.domain.model.protobuf.fight

import game.domain.model.protobuf.common.PBItemQuality
import game.domain.model.protobuf.common.PBItemType
import kotlinx.serialization.Serializable

@Serializable
data class PBFightItem(
    val type: PBItemType,
    val itemId: Int,
    val quality: PBItemQuality,
    val subtype: Int?
)
