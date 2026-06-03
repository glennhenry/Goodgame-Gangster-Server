package game

import com.mongodb.kotlin.client.coroutine.MongoDatabase
import encore.context.ContextFactory
import encore.context.PlayerContext
import encore.context.PlayerSubunits
import encore.datastore.DataStore
import encore.datastore.MongoCollectionName
import encore.datastore.collection.PlayerId
import encore.network.transport.Connection
import encore.subunit.scope.PlayerScope

/**
 * Real implementation of [ContextFactory].
 *
 * Context creation here is user-owned and must be updated accordingly.
 *
 * @property dataStore [DataStore] instance to retrieve player's data.
 */
class RealContextFactory(
    private val dataStore: DataStore,
    private val collectionName: MongoCollectionName,
    private val mongoDatabase: MongoDatabase
) : ContextFactory {
    override suspend fun createContext(
        playerId: PlayerId,
        connection: Connection
    ): PlayerContext {
        val account = requireNotNull(dataStore.getPlayerAccount(playerId)) {
            "Account not exist on context creation for $playerId"
        }

        /**
         *   val playerObjectsCollection = db.getCollection<PlayerObjects>("player_data")
         *
         *         val misc = MiscService(MiscRepositoryMongo(playerObjectsCollection)).also { it.init(playerId) }
         *         val mission = MissionService(MissionRepositoryMongo(playerObjectsCollection)).also { it.init(playerId) }
         *         val ping = PingService(PingRepositoryMongo(playerObjectsCollection)).also { it.init(playerId) }
         *         val fight = FightService().also { it.init(playerId) }
         *
         *         // calculate timer, such as updating if mission has finished while player is logged off
         *         if (ping.getPlayerStatus() == PBPlayerStatusConstants.MISSION) {
         *             if (ping.didMissionFinish(lastLogin)) {
         *                 ping.signalMissionComplete()
         *             } else {
         *                 ping.updateMissionProgressFromOffline(lastLogin)
         *             }
         *         }
         *
         *         return Subunit<PlayerScope>s(
         *             misc = misc,
         *             mission = mission,
         *             ping = ping,
         *             fight = fight
         *         )
         */

        val subunits = PlayerSubunits(example = "REPLACE")
        subunits.all().forEach { it.debut(PlayerScope(playerId)) }

        return PlayerContext(
            playerId = playerId,
            connection = connection,
            account = account,
            subunits = subunits
        )
    }
}
