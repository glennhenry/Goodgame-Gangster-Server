package game.domain.model.protobuf.fight.fightaction

import game.domain.model.protobuf.fight.PBFightItem
import kotlinx.serialization.Serializable

@Serializable
data class PBFightActionConsume(
    val item: PBFightItem,
    val damage: Int?,
    val heal: Int?
)
