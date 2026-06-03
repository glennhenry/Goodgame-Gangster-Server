package game.socket.handler.extension

import encore.auth.LoginResult
import encore.context.ServerContext
import encore.fancam.Fancam
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.network.transport.Connection
import encore.utils.types.okOrNull
import game.domain.model.request.LgnRequest
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import kotlin.reflect.KClass

class XtLoginHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_LOGIN
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    private val APPROVED = 0
    private val WRONG_CREDENTIALS_NAME = 1
    private val WRONG_CREDENTIALS_PASSWORD = 2
    private val PLAYER_BANNED = 3

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        Fancam.debug { "Received login request: ${fanchant.stringParts.joinToString()}" }

        val request = LgnRequest(
            name = fanchant.stringParts[0],
            pw = fanchant.stringParts[1]
        )

        val (successCode, playerId) = verifyUser(connection, request)
        val userId = playerId
        playerId?.let {
            connection.updatePlayerId(it.toString())
        }
        val rememberMe = 0   // 0: remembered (i.e., save to local data)

        // when player is inactive for long, give them bonuses;
        // which depends on how long they have been inactive.
        // lastLogin > x, add free drink and gold.
        // also synchronize with the part of code that response player data.
        val freeGold = 0
        val freeDrink = 0

        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_LOGIN,
            reqId = fanchant.reqId,
            statusCode = successCode,
            mode = XtMode.Nothing,
            userId, playerId, rememberMe, freeGold, freeDrink
        )
        connection.write(xtRes.toByteArray())
    }

    /**
     * Verify user and return status code.
     *
     * @return pair of status code with playerId if login success.
     */
    private suspend fun verifyUser(connection: Connection, req: LgnRequest): Pair<Int, Long?> {
        // Case: username not found
        val exists = serverContext.subunits.account.usernameExists(req.name)
        if (exists.okOrNull() ?: true) {
            return Pair(WRONG_CREDENTIALS_NAME, null)
        }

        // Case: password wrong
        val loginResult = serverContext.subunits.auth.login(req.name, req.pw).okOrNull()
            ?: return Pair(WRONG_CREDENTIALS_NAME, null)

        // Case: player is banned
        // unimplemented

        when (loginResult) {
            is LoginResult.AccountNotFound -> return Pair(WRONG_CREDENTIALS_NAME, null)
            is LoginResult.InvalidCredentials -> return Pair(WRONG_CREDENTIALS_PASSWORD, null)
            is LoginResult.Success -> {
                val playerId = loginResult.session.userId
                // Login success, mark as online
                connection.updateIdentity(playerId, req.name)
                serverContext.subunits.presence.markOnline(playerId)
                serverContext.contextRegistry.createContext(playerId, connection)
                return Pair(APPROVED, playerId.toLong())
            }
        }
    }
}
