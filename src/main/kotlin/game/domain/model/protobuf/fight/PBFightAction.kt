package game.domain.model.protobuf.fight

import game.domain.model.protobuf.fight.fightaction.PBFightActionConsume
import game.domain.model.protobuf.fight.fightaction.PBFightActionEffect
import game.domain.model.protobuf.fight.fightaction.PBFightActionHit
import game.domain.model.protobuf.fight.fightaction.PBFightActionType
import kotlinx.serialization.Serializable

@Serializable
data class PBFightAction(
    val type: PBFightActionType,
    val hit: PBFightActionHit?,
    val consume: PBFightActionConsume?,
    val effect: PBFightActionEffect?
)
