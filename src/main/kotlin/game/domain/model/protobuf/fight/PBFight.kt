package game.domain.model.protobuf.fight

import game.domain.model.protobuf.common.PBSide
import kotlinx.serialization.Serializable

@Serializable
data class PBFight(
    val leftFighter: PBFighter,
    val rightFighter: PBFighter,
    val winner: PBSide,
    val turns: List<PBFightTurn>,
    val leftAmmunition: List<PBFightItem>,
    val rightAmmunition: List<PBFightItem>
)
