package game.domain.mission

import com.mongodb.client.model.Filters
import com.mongodb.client.model.Updates
import com.mongodb.kotlin.client.coroutine.MongoCollection
import encore.datastore.collection.PlayerId
import game.domain.model.protobuf.common.PBMission
import game.domain.model.protobuf.mission.PBMissionViewResponse
import encore.datastore.collection.PlayerObjects
import encore.datastore.runMongoCatching
import encore.fancam.Fancam
import kotlinx.coroutines.flow.firstOrNull

class MongoMissionRepository(private val data: MongoCollection<PlayerObjects>): MissionRepository {
    override suspend fun getMissionViewResponse(playerId: PlayerId): Result<PBMissionViewResponse> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            data.find(filter)
                .firstOrNull()
                ?.missions
        }
    }

    override suspend fun updateMissionViewResponse(
        playerId: PlayerId,
        viewResponse: PBMissionViewResponse
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("missions", viewResponse)

            val result = data.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify view missions response for playerId=$playerId with missions=$viewResponse")
            }

            Unit
        }
    }

    override suspend fun getMissions(playerId: PlayerId): Result<List<PBMission>> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId.toString())



                val x =data.find(filter)

                x.firstOrNull()
                ?.missions
                ?.missions
        }
    }

    override suspend fun updateMissions(
        playerId: PlayerId,
        missions: List<PBMission>
    ): Result<Unit> {
        return runMongoCatching {
            val filter = Filters.eq("playerId", playerId)
            val update = Updates.set("missions.missions", missions)

            val result = data.updateOne(filter, update)

            if (result.matchedCount != 1L) {
                throw NoSuchElementException("No player found with id=$playerId")
            }

            if (result.modifiedCount != 1L) {
                throw NoSuchElementException("Failed to modify missions.missions for playerId=$playerId with missions=${missions.joinToString("")}")
            }

            Unit
        }
    }
}
