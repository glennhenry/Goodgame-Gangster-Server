package game.routes

import encore.route.RouteHandler
import io.ktor.http.HttpStatusCode
import io.ktor.server.http.content.staticFiles
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import java.io.File

/**
 * Serve file-related endpoints.
 *
 * This mostly serving static files:
 * - Game and website assets in the `assets` folder.
 * - Docs website on production in the `docs_build` folder.
 *
 * Since this is simple, it doesn't use the [RouteHandler]
 */
fun Route.fileRoutes() {
    get("/") {
        call.respondText(
            "The game is not served via website, " +
                    "open 'GoodgameGangster.exe' in 'assets/game/' directory"
        )
    }

    val docsDir = File("docs_build")
    if (File(docsDir, "index.html").exists()) {
        staticFiles("docs", docsDir)
    } else {
        get("/docs") {
            call.respond(
                HttpStatusCode.NotFound,
                "Docs website not available. Please start it with a separate vite server. " +
                        "If in prod, build the documentation website to access it."
            )
        }
    }

    // serve game files
    staticFiles("/game", File("assets/game"))

    // serve crossdomain (ftracking is redirected)
    staticFiles("crossdomain.xml", File("assets/gangster-files/crossdomain.xml"))
    staticFiles("/ftracking/crossdomain.xml", File("assets/gangster-files/crossdomain.xml"))

    // serve goodgame studio account and data files
    staticFiles("/gangster-account", File("assets/gangster-account"))
    staticFiles("/gangster-data", File("assets/gangster-data"))
    staticFiles("/gangster-files", File("assets/gangster-files"))

    // serve cookie saver and redirect duplicates link
    staticFiles("/cdn/CookieSaver.swf", File("assets/gangster-account/CookieSaver.swf"))
    staticFiles("/gangster-content/CookieSaver.swf", File("assets/gangster-account/CookieSaver.swf"))
}
