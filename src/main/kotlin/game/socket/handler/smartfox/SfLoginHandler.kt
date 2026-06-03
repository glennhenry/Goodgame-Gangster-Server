package game.socket.handler.smartfox

import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtMode
import game.socket.messaging.smartfox.SfConstants
import game.socket.messaging.smartfox.SfFanchant
import kotlin.reflect.KClass

/**
 * Handle SmartFox server room login (not to be confused with game login).
 *
 * The game uses SmartFox extension and didn't expect `logOk` after `login` request.
 * Responding `logOk` to `login` results in client requesting `getRmList`.
 * The `getRmList` is supposed to be responded with `rmList`.
 * However, there are no handlers registered for `rmList`, hence stuck.
 *
 * Solution is to respond with `rlu`, this prompts the game to request `autoJoin` instead,
 * in which a handler for `joinOk` is registered.
 */
class SfLoginHandler : FanchantHandler<SfFanchant> {
    override val fanchantType: String = SfConstants.ACTION_LOGIN
    override val expectedFanchantClass: KClass<SfFanchant> = SfFanchant::class

    private val room = listOf(
        Room(
            roomId = 1,
            userCount = 0
        )
    )

    override suspend fun handle(ctx: HandlerContext<SfFanchant>): Unit = with(ctx) {
        val room = room.first()
        connection.write(
            XtBuilder.makeXt(
                command = XtConstants.COMMAND_RLU,
                reqId = fanchant.reqId,
                statusCode = null,
                mode = XtMode.Nothing,
                room.roomId,
                room.userCount,
                room.maxUsers,
                room.convertFlags(),
                room.name
            ).toByteArray()
        )
        // increase room user count
    }
}

/**
 * Representation of a SmartFox room.
 *
 * We currently use single room for everyone. Configuration follows the default of live server.
 *
 * In the context of gangster, room is logical instance of server (e.g., English 1, World 1, World 2, etc).
 * Multiple rooms can exist in one server instance. In other word, room is subset of zone.
 *
 * Zone is physical instance of server (i.e., English server has different zone with German server).
 */
data class Room(
    val roomId: Int,
    val userCount: Int,
    val maxUsers: Int = 1000,
    val temporary: Boolean = true,
    val game: Boolean = false,
    val private: Boolean = false,
    val limbo: Boolean = false,
    val name: String = "Lobby",
)

/**
 * Convert flags of room into Int (in this order: `private`, `temporary`, `game`, `limbo`).
 */
fun Room.convertFlags(): Int {
    var flags = 0
    if (private) flags = flags or 1
    if (temporary) flags = flags or 2
    if (game) flags = flags or 4
    if (limbo) flags = flags or 8
    return flags
}
