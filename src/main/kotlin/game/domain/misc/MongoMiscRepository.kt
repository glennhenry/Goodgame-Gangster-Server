package game.domain.misc

import com.mongodb.client.model.Filters
import com.mongodb.client.model.Updates
import com.mongodb.kotlin.client.coroutine.MongoCollection
import game.domain.model.protobuf.common.PBPlayerProfile
import game.domain.model.user.MafiaUserData
import game.domain.model.user.PlayerInfo
import encore.datastore.collection.PlayerObjects
import encore.datastore.runMongoCatching
import kotlinx.coroutines.flow.firstOrNull

class MongoMiscRepository(private val collection: MongoCollection<PlayerObjects>) : MiscRepository {
    override suspend fun getProfile(playerId: Long): Result<PBPlayerProfile> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            collection
                .find(filter)
                .firstOrNull()
                ?.profile
        }
    }

    override suspend fun updateProfile(
        playerId: Long,
        profile: PBPlayerProfile
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("profile", profile)

            val result = collection.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify profile for playerId=$playerId with profile=$profile")
            }

            Unit
        }
    }

    override suspend fun getPlayerInfo(playerId: Long): Result<PlayerInfo> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            collection
                .find(filter)
                .firstOrNull()
                ?.playerInfo
        }
    }

    override suspend fun updatePlayerInfo(
        playerId: Long,
        playerInfo: PlayerInfo
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("playerInfo", playerInfo)

            val result = collection.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify playerInfo for playerId=$playerId with playerInfo=$playerInfo")
            }

            Unit
        }
    }

    override suspend fun getMafiaUserData(playerId: Long): Result<MafiaUserData> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            collection
                .find(filter)
                .firstOrNull()
                ?.mafiaUserData
        }
    }

    override suspend fun updateMafiaUserData(
        playerId: Long,
        mafiaUserData: MafiaUserData
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("mafiaUserData", mafiaUserData)

            val result = collection.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify mafiaUserData for playerId=$playerId with mafiaUserData=$mafiaUserData")
            }

            Unit
        }
    }
}
