package game.socket.messaging.extension

/**
 * Always have trailing `\u0000` (null byte)
 *
 * Request structure:
 * - `%xt%<zone>%<command>%<reqId>%<payload>%`
 *
 * Response structure:
 * - protobuf: `%xt%<command>%<reqId>%-1%<payload>%`
 * - raw message: `%xt%<reqId>%<status_code>%<args_strings>%` (structure of args_strings depend on each message)
 */
object XtBuilder {
    /**
     * Utility to make Xt message
     *
     * @param command
     * @param reqId
     * @param statusCode only inserted if provided non-null code
     * @param mode if not protobuf, nothing will be inserted.
     * @param msg the payload which will be inserted after everything
     */
    fun makeXt(
        command: String, reqId: Int,
        statusCode: Int? = null, mode: XtMode = XtMode.Nothing, vararg msg: Any?
    ): String {
        return buildString {
            append("%xt")
            append("%$command")
            append("%$reqId")
            if (statusCode != null) {
                append("%$statusCode")
            }
            if (mode == XtMode.Protobuf) {
                append("%-1")
            }
            msg.forEach {
                if (it == null || it == "") {
                    append("%")
                } else {
                    append("%$it")
                }
            }
            append("%\u0000")
        }
    }
}
