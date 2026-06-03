package game.domain.model.protobuf.shop

import game.domain.model.protobuf.common.PBShopType
import kotlinx.serialization.Serializable

@Serializable
data class PBShopViewItemsRequest(
    val shop: PBShopType
)
