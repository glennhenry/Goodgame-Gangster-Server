package game.socket.handler.smartfox

import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.socket.messaging.smartfox.SfBuilder
import game.socket.messaging.smartfox.SfConstants
import game.socket.messaging.smartfox.SfFanchant
import kotlin.reflect.KClass

/**
 * Version check, follows original SmartFox server.
 */
class SfVersionCheckHandler : FanchantHandler<SfFanchant> {
    override val fanchantType: String = SfConstants.ACTION_VER_CHK
    override val expectedFanchantClass: KClass<SfFanchant> = SfFanchant::class

    override suspend fun handle(ctx: HandlerContext<SfFanchant>): Unit = with(ctx) {
        connection.write(SfBuilder.apiOK().toByteArray())
    }
}
