package game.domain.ping

import com.mongodb.client.model.Filters
import com.mongodb.client.model.Updates
import com.mongodb.kotlin.client.coroutine.MongoCollection
import encore.datastore.collection.PlayerObjects
import encore.datastore.runMongoCatching
import game.domain.model.protobuf.common.PBPlayerStatus
import game.domain.model.user.MafiaPoliceData
import game.domain.model.user.MafiaProgressData
import kotlinx.coroutines.flow.firstOrNull

class MongoPingRepository(private val collection: MongoCollection<PlayerObjects>): PingRepository {
    override suspend fun getMissionProgress(playerId: Long): Result<MafiaProgressData> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            collection
                .find(filter)
                .firstOrNull()
                ?.missionProgress
        }
    }

    override suspend fun updateMissionProgress(
        playerId: Long,
        progress: MafiaProgressData
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("missionProgress", progress)

            val result = collection.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify missionProgress for playerId=$playerId with missionProgress=$progress")
            }

            Unit
        }
    }

    override suspend fun getPoliceData(playerId: Long): Result<MafiaPoliceData> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            collection
                .find(filter)
                .firstOrNull()
                ?.policeData
        }
    }

    override suspend fun updatePoliceData(
        playerId: Long,
        policeData: MafiaPoliceData
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("policeData", policeData)

            val result = collection.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify policeData for playerId=$playerId with policeData=$policeData")
            }

            Unit
        }
    }

    override suspend fun getNextDuelTime(playerId: Long): Result<Long> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            collection
                .find(filter)
                .firstOrNull()
                ?.nextDuel
        }
    }

    override suspend fun updateNextDuelTime(playerId: Long, time: Long): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("nextDuel", time)

            val result = collection.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify nextDuel for playerId=$playerId with nextDuel=$time")
            }

            Unit
        }
    }

    override suspend fun getPlayerStatus(playerId: Long): Result<PBPlayerStatus> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            collection
                .find(filter)
                .firstOrNull()
                ?.playerStatus
        }
    }

    override suspend fun updatePlayerStatus(
        playerId: Long,
        status: PBPlayerStatus
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("playerStatus", status)

            val result = collection.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify playerStatus for playerId=$playerId with status=$status")
            }

            Unit
        }
    }
}
