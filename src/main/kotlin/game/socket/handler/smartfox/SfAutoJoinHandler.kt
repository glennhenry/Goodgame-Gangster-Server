package game.socket.handler.smartfox

import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.socket.messaging.smartfox.SfBuilder
import game.socket.messaging.smartfox.SfConstants
import game.socket.messaging.smartfox.SfFanchant
import kotlin.reflect.KClass

/**
 * Handle `autoJoin` message as a replacement for `getRmList`.
 */
class SfAutoJoinHandler : FanchantHandler<SfFanchant> {
    override val fanchantType: String = SfConstants.ACTION_AUTO_JOIN
    override val expectedFanchantClass: KClass<SfFanchant> = SfFanchant::class

    override suspend fun handle(ctx: HandlerContext<SfFanchant>): Unit = with(ctx) {
        // The pid here is not user in-game pid because user has not yet logged in to their account.
        connection.write(SfBuilder.joinOk(r = 1, pid = 0).toByteArray())
    }
}
