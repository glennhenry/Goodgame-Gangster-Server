package game.socket.handler.extension

import encore.fancam.Fancam
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import kotlin.reflect.KClass

/**
 * Handle to "pin" or game's periodic ping message.
 *
 * Client seems to ignore it.
 */
class XtPinHandler : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_PIN
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        Fancam.debug { "Received xt pin message, ignoring." }
    }
}
