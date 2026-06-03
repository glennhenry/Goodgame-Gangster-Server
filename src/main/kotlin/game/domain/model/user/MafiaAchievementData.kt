package game.domain.model.user

import game.domain.model.vo.AchievementVO
import kotlinx.serialization.Serializable

@Serializable
data class MafiaAchievementData(
    val achievements: List<AchievementVO>
) {
    companion object {
        fun dummy(): MafiaAchievementData {
            return MafiaAchievementData(
                achievements = emptyList()
            )
        }
    }
}
