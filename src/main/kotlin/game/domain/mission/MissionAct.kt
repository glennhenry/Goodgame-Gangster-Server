package game.domain.mission

import encore.acts.ActConcept
import encore.acts.StageAct
import encore.acts.choreo.BasicChoreography
import encore.acts.choreo.Choreography
import encore.acts.choreo.PerformMode
import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.network.transport.Connection
import kotlin.time.Duration

class MissionAct(private val serverContext: ServerContext) : StageAct<MissionActConcept> {
    override val enableLogging: Boolean = true

    override fun choreography(concept: MissionActConcept): Choreography<MissionActConcept> {
        return BasicChoreography(
            initialDelay = concept.missionDuration,
            performMode = PerformMode.Once
        )
    }

    override suspend fun perform(concept: MissionActConcept, performNumber: Int) {
        serverContext
            .requirePlayerContext(concept.connection.playerId)
            .subunits
            .ping
            .signalMissionComplete()
    }
}

data class MissionActConcept(
    val connection: Connection,
    val missionDuration: Duration
) : ActConcept
