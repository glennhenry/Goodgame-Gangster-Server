package game.routes

import encore.fancam.Fancam
import encore.fancam.events.Level
import encore.route.RouteHandler
import encore.route.guard.NoAuthGuard
import encore.route.handle
import io.ktor.http.HttpStatusCode
import io.ktor.http.decodeURLPart
import io.ktor.server.request.receiveText
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post

class ApiRoutes : RouteHandler {
    override fun Route.install() {
        post("/ftracking") {
            handle(call, NoAuthGuard) {
                val body = call.receiveText().decodeURLPart()
                Fancam.debug("api_log") { "Received f tracking: $body" }
                call.respond(HttpStatusCode.OK)
            }
        }

        post("/tracking") {
            handle(call, NoAuthGuard) {
                val body = call.receiveText().decodeURLPart()
                Fancam.debug("api_log") { "Received tracking: $body" }
                call.respond(HttpStatusCode.OK)
            }
        }

        post("/logging") {
            handle(call, NoAuthGuard) {
                val body = call.receiveText().decodeURLPart()
                Fancam.event(Level.Debug, "api_log")
                    .message { "Received external logging: $body" }
                    .log()

                Fancam.event(Level.Debug, "api_log")
                    .message { "TL;DR; ${body.substringAfter("logMessage").substringBefore("errorCode")}" }
                    .log()

                call.respond(HttpStatusCode.OK)
            }
        }
    }
}

