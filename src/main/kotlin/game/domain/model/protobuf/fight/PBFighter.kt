package game.domain.model.protobuf.fight

import game.domain.model.protobuf.common.PBAttributes
import game.domain.model.protobuf.common.PBCharacterClass
import game.domain.model.protobuf.common.PBGender
import kotlinx.serialization.Serializable

@Serializable
data class PBFighter(
    val id: Long,
    val type: PBFighterType,
    val gender: PBGender,
    val characterClass: PBCharacterClass,
    val level: Int,
    val totalHp: Int,
    val currentHp: Int,
    val attributes: PBAttributes,
    val name: String?,
    val picString: String?
)
