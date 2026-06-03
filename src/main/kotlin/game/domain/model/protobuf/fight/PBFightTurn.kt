package game.domain.model.protobuf.fight

import game.domain.model.protobuf.common.PBSide
import kotlinx.serialization.Serializable

@Serializable
data class PBFightTurn(
    val attacker: PBSide,
    val actions: List<PBFightAction>
)
