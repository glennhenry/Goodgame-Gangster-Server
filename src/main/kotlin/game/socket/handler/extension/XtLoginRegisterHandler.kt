package game.socket.handler.extension

import encore.context.ServerContext
import encore.fancam.Fancam
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.network.transport.Connection
import encore.utils.types.okOrNull
import game.domain.model.request.LreRequest
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlin.random.Random
import kotlin.reflect.KClass

/**
 * Register and login for new player.
 */
class XtLoginRegisterHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_LOGIN_REGISTER
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    private val APPROVED = 0
    private val SUGGEST_NAME_CHANGE = 5 // or 4
    private val NAME_ALREADY_EXIST = 6
    private val INVALID_EMAIL = 7
    private val PASSWORD_ISSUE = 9      // not sure
    private val PASSWORD_TOO_SHORT = 10 // if length < 4
    private val SERVER_ERROR = 11 // client doesn't check this

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        Fancam.debug { "Received login register request: ${fanchant.stringParts.joinToString()}" }

        val request = LreRequest(
            username = fanchant.stringParts[0],
            mail = fanchant.stringParts[1],
            pw = fanchant.stringParts[2]
        )

        val status = verifyUser(request)

        val payload = when (status) {
            SUGGEST_NAME_CHANGE -> {
                arrayOf(generateName())
            }

            NAME_ALREADY_EXIST -> {}
            INVALID_EMAIL -> {}
            PASSWORD_ISSUE -> {}
            PASSWORD_TOO_SHORT -> {}

            // APPROVED
            else -> {
                val playerId = serverContext.subunits.creation.createPlayer(
                    username = request.username,
                    email = request.mail,
                    password = request.pw,
                    avatar = connection.getAndClearAvatar()
                )
                connection.updateIdentity(playerId, request.username)

                // mark as online
                serverContext.subunits.presence.markOnline(playerId)
                serverContext.contextRegistry.createContext(playerId, connection)

                // [userId, playerId]
                arrayOf(playerId, playerId)
            }
        }

        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_LOGIN_REGISTER,
            reqId = fanchant.reqId,
            statusCode = status,
            mode = XtMode.Nothing,
            payload
        )

        connection.write(xtRes.toByteArray())
    }

    /**
     * Verify user and return status code
     */
    private suspend fun verifyUser(req: LreRequest): Int {
        // Case: username too short
        if (req.username.length < 6) {
            return SUGGEST_NAME_CHANGE
        }

        // Case: username already exists
        val exists = serverContext.subunits.account.usernameExists(req.username)
        if (exists.okOrNull() ?: true) {
            return NAME_ALREADY_EXIST
        }

        // Case: invalid email (can enhance verification later)
        if (!req.mail.contains("@")) {
            return INVALID_EMAIL
        }

        // Case: password too short
        if (req.pw.length < 4) {
            return PASSWORD_TOO_SHORT
        }

        // Case: unknown password fails, skip.

        return APPROVED
    }

    private fun generateName(): String {
        val firstName = listOf("Ultimate", "Awesome", "Powerful", "Merciful", "Strong").random()
        val lastName = listOf("Gangster", "Mafia", "Boss", "Leader", "Dude").random()
        val number = Random.nextInt(1, 50)

        return "$firstName$lastName$number"
    }
}
