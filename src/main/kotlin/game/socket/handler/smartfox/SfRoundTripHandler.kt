package game.socket.handler.smartfox

import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.socket.messaging.smartfox.SfBuilder
import game.socket.messaging.smartfox.SfConstants
import game.socket.messaging.smartfox.SfFanchant
import kotlin.reflect.KClass

/**
 * Respond to round trip message, which we believe is initial ping.
 */
class SfRoundTripHandler : FanchantHandler<SfFanchant> {
    override val fanchantType: String = SfConstants.ACTION_ROUND_TRIP
    override val expectedFanchantClass: KClass<SfFanchant> = SfFanchant::class

    override suspend fun handle(ctx: HandlerContext<SfFanchant>): Unit = with(ctx) {
        connection.write(SfBuilder.roundTripResponse().toByteArray())
    }
}
