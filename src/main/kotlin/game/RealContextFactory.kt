package game

import com.mongodb.kotlin.client.coroutine.MongoDatabase
import encore.context.ContextFactory
import encore.context.PlayerContext
import encore.context.PlayerSubunits
import encore.datastore.DataStore
import encore.datastore.MongoCollectionName
import encore.datastore.collection.PlayerId
import encore.datastore.collection.PlayerObjects
import encore.network.transport.Connection
import encore.subunit.scope.PlayerScope
import game.domain.misc.MiscSubunit
import game.domain.misc.MongoMiscRepository
import game.domain.mission.MissionSubunit
import game.domain.mission.MongoMissionRepository
import game.domain.model.protobuf.common.PBPlayerStatusConstants
import game.domain.ping.MongoPingRepository
import game.domain.ping.PingSubunit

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

        val objectsCollection = mongoDatabase.getCollection<PlayerObjects>(collectionName.playerObjects)

        val ping = PingSubunit(MongoPingRepository(objectsCollection))
        val subunits = PlayerSubunits(
            misc = MiscSubunit(MongoMiscRepository(objectsCollection)),
            mission = MissionSubunit(MongoMissionRepository(objectsCollection)),
            ping = ping
        )

        subunits.all().forEach { it.debut(PlayerScope(playerId)) }

        // calculate timer, such as updating if mission has finished while player is logged off
        if (ping.getPlayerStatus() == PBPlayerStatusConstants.MISSION) {
            if (ping.didMissionFinish(account.profile.lastActiveAt)) {
                ping.signalMissionComplete()
            } else {
                ping.updateMissionProgressFromOffline(account.profile.lastActiveAt)
            }
        }

        return PlayerContext(
            playerId = playerId,
            connection = connection,
            account = account,
            subunits = subunits
        )
    }
}
