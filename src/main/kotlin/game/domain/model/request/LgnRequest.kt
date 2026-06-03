package game.domain.model.request

import kotlinx.serialization.Serializable

@Serializable
data class LgnRequest(
    val name: String,
    val pw: String,
    val lang: String = "en",
    val did: String = "",
    val connectTime: String = "",
    val roundTripTime: Int = 0,
    val accountId: String? = null,
)
