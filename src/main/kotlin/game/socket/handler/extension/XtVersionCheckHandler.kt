package game.socket.handler.extension

import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlin.reflect.KClass

/**
 * Handle version check (again)
 */
class XtVersionCheckHandler : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_VCK
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        val buildNumberServer = 2040 // same with game client
        val unknownField = 0
        connection.write(
            XtBuilder.makeXt(
                command = XtConstants.COMMAND_VCK,
                reqId = fanchant.reqId,
                statusCode = 0,
                mode = XtMode.Nothing,
                buildNumberServer,
                unknownField
            ).toByteArray()
        )
    }
}
