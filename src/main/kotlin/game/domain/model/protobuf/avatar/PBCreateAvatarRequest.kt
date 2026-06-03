package game.domain.model.protobuf.avatar

import game.definition.RandomData
import game.domain.model.protobuf.common.PBCharacterClass
import game.domain.model.protobuf.common.PBCharacterClassConstants
import game.domain.model.protobuf.common.PBGender
import game.domain.model.protobuf.common.PBGenderConstants
import kotlinx.serialization.Serializable

/**
 * first portrait structure: <gender>!<skinColor>~<hairColor>~<eyeColor>~<eyebrowColor>~<shirtColor>~<lipstickColor>~<extraTopColor>~<extraUnderColor>!
 * second portrait structure for male: backhair~body~jaw~beard~extraUnder~eyes~eyebrows~nose~mouth~extraTop~fronthair~background
 * second portrait structure for female: backhair~body~jaw~extraUnder~eyes~eyebrows~nose~mouth~extraTop~fronthair~background
 * where each part is index (see Constants_Avatarparts)
 */
@Serializable
data class PBCreateAvatarRequest(
    val gender: PBGender,
    val characterClass: PBCharacterClass,
    val portrait: String,
) {
    companion object {
        fun dummy(): PBCreateAvatarRequest {
            return PBCreateAvatarRequest(
                gender = PBGenderConstants.MALE,
                characterClass = PBCharacterClassConstants.ROGUE,
                portrait = RandomData.randomMalePortrait()
            )
        }
    }
}
