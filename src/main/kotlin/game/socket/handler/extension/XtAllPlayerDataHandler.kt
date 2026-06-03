package game.socket.handler.extension

import encore.context.ServerContext
import encore.context.requirePlayerContext
import encore.datastore.collection.PlayerAccount
import encore.datastore.collection.PlayerObjects
import encore.fancam.Fancam
import encore.network.handler.FanchantHandler
import encore.network.handler.HandlerContext
import encore.serialization.Protobuf
import game.domain.model.components.AttributeCostsData
import game.domain.model.components.GoldConstantsData
import game.domain.model.components.toAucResponse
import game.domain.model.components.toPayload
import game.domain.model.constants.toCity
import game.domain.model.protobuf.common.PBPlayerStatusConstants
import game.domain.model.protobuf.equipment.PBEquipmentViewFoodResponse
import game.domain.model.protobuf.equipment.PBEquipmentViewGearResponse
import game.domain.model.protobuf.misc.PBMiscNewAchievementsResponse
import game.domain.model.protobuf.misc.PBMiscPlayerProfileResponse
import game.domain.model.protobuf.mission.PBMissionBoosterGetPlayerBoosterResponse
import game.domain.model.protobuf.shop.PBShopViewItemsResponse
import game.domain.model.response.PngResponse
import game.domain.model.response.SaeResponse
import game.domain.model.response.toResponse
import game.domain.model.user.MafiaGangData
import game.domain.model.user.toOudResponse
import game.domain.model.user.toPayload
import game.domain.model.user.toResponse
import game.domain.model.vo.toPayload
import game.socket.messaging.extension.XtBuilder
import game.socket.messaging.extension.XtBuilder.makeXt
import game.socket.messaging.extension.XtConstants
import game.socket.messaging.extension.XtFanchant
import game.socket.messaging.extension.XtMode
import io.ktor.util.date.getTimeMillis
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.io.encoding.Base64
import kotlin.math.max
import kotlin.reflect.KClass

/**
 * apd or get all player data handler.
 *
 * It handles apd message by sending all player's data to client.
 * After all data is sent, it sent back the apd command.
 *
 * This is only used during game init, not intended to be used in the middle of gameplay.
 * Instead, you should use services class.
 *
 * Each expected data is separated to their own method (e.g., loadAchievements, loadShop),
 * where each method send message to client directly. The [handle] method should wait until all
 * method finishes.
 */
@OptIn(ExperimentalSerializationApi::class)
class XtAllPlayerDataHandler(private val serverContext: ServerContext) : FanchantHandler<XtFanchant> {
    override val fanchantType: String = XtConstants.COMMAND_ALL_PLAYER_DATA
    override val expectedFanchantClass: KClass<XtFanchant> = XtFanchant::class

    // temporary data within local methods
    private var reqId: Int = 1
    private var playerId: Long = 0
    private val SUCCESS = 0 // typically PB responses do not have status code
    private lateinit var playerObjects: PlayerObjects
    private lateinit var playerAccount: PlayerAccount
    private lateinit var handlerContext: HandlerContext<XtFanchant>

    override suspend fun handle(ctx: HandlerContext<XtFanchant>): Unit = with(ctx) {
        // Initialize local variables instead of passing them to each method.

        this@XtAllPlayerDataHandler.playerId = this.connection.playerId.toLong()
        reqId = fanchant.reqId

        // Use data directly from DB to send to client
        playerAccount =
            requireNotNull(serverContext.dataStore.getPlayerAccount(connection.playerId)) {
                "Unexpected: PlayerAccount is null for playerId=${connection.playerId} during APD"
            }
        playerObjects =
            requireNotNull(serverContext.dataStore.getPlayerObjects(connection.playerId)) {
                "Unexpected: PlayerAccount is null for playerId=${connection.playerId} during APD"
            }
        handlerContext = ctx

        // load each data and send them to client
        loadAchievements()
        loadGoldConstantsData()
        loadNewAchievements()
        loadPlayerInfo()
        loadPlayerProfile()
        loadPaymentInfo()
        loadMafiaUserData()
        loadPlayerCurrency()
        loadArmament()
        loadArmamentPresetStatus()
        loadGear()
        loadFood()
        loadInventory()
        loadShopItems()
        loadAttributeCostsData()
        loadPlayerBooster()
        loadMissionBooster()
        loadViewMissions()
        loadWork()
        loadGamePing()
        loadSpecialEventData()
        loadLoginFeaturesData()
        loadPaymentHash()
        loadForumHash()
        loadActiveQuests()
        loadGangShop()
        loadPlayerGang()


        // send apd (ready message)
        val apdXtResponse = makeXt(
            command = XtConstants.COMMAND_ALL_PLAYER_DATA,
            reqId = reqId,
            statusCode = SUCCESS,
        )
        handlerContext.connection.write(apdXtResponse.toByteArray())
    }

    /**
     * OGA, also known as avatar achievements, which load current player's achievements.
     */
    private suspend fun loadAchievements() {
        val ogaRes = makeXt(
            command = XtConstants.COMMAND_AVATAR_ACHIEVEMENTS,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            playerId, // can change to other's playerId
            playerObjects.achievements.toPayload()
        )
        handlerContext.connection.write(ogaRes.toByteArray())
    }

    /**
     * SGC, also known as gold constants data, corresponds to game's gold prices.
     */
    private suspend fun loadGoldConstantsData() {
        val sgcRes = makeXt(
            command = XtConstants.COMMAND_GOLD_CONSTANTS_DATA,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            GoldConstantsData().toPayload() // TO-DO make table
        )
        handlerContext.connection.write(sgcRes.toByteArray())
    }


    /**
     * newachievements, which load player's newly obtained achievements (which triggered when they are offline)
     */
    private suspend fun loadNewAchievements() {
        val pbResponse = PBMiscNewAchievementsResponse(achievements = playerObjects.newAchievements)
        val xtRes = makeXt(
            command = XtConstants.COMMAND_NEW_ACHIEVEMENTS,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    private suspend fun loadPlayerInfo() {
        val subunits = serverContext.requirePlayerContext(handlerContext.connection.playerId).subunits

        val oioRes = makeXt(
            command = XtConstants.COMMAND_PLAYER_INFO,
            reqId = reqId,
            statusCode = 0,
            mode = XtMode.Nothing,
            subunits.misc.getPlayerInfo().toPayload()
        )
        handlerContext.connection.write(oioRes.toByteArray())
    }

    private suspend fun loadPlayerProfile() {
        val services = serverContext.requirePlayerContext(handlerContext.connection.playerId).subunits

        val pbResponse = PBMiscPlayerProfileResponse(
            result = 1,
            playerId = handlerContext.connection.playerId.toLong(),
            playerName = services.misc.getProfile().name,
            profile = services.misc.getProfile(),
        )
        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_PLAYER_PROFILE,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * paymentinfo, which load player's payment information.
     *
     * not planning to implement.
     */
    private suspend fun loadPaymentInfo() {
        val xtRes = makeXt(
            command = XtConstants.COMMAND_PAYMENT_INFO,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.paymentInfo))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    private suspend fun loadMafiaUserData() {
        val services = serverContext.requirePlayerContext(handlerContext.connection.playerId).subunits

        Fancam.debug { "Got OUD: ${handlerContext.fanchant.stringParts.joinToString()}" }

        // if request don't appear, then it's player itself
        val reqPlayerId =
            handlerContext.fanchant.stringParts.firstOrNull()?.toLong() ?: handlerContext.connection.playerId.toLong()

        val mafiaUserData = services.misc.getOtherMafiaUserData(reqPlayerId)

        val oudXtResponse = XtBuilder.makeXt(
            command = XtConstants.COMMAND_MAFIA_USER_DATA,
            reqId = reqId,
            statusCode = 0,
            mode = XtMode.Nothing,
            handlerContext.connection.playerId,
            mafiaUserData.toOudResponse()
        )
        handlerContext.connection.write(oudXtResponse.toByteArray())
    }

    /**
     * playercurrency, which loads player's resources like gold and cash.
     */
    private suspend fun loadPlayerCurrency() {
        val xtRes = makeXt(
            command = XtConstants.COMMAND_PLAYER_CURRENCY,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.playerCurrency))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * viewarmament, which loads player's armament or preset of equipment.
     */
    private suspend fun loadArmament() {
        val usedArmamentIdx = playerObjects.armamentStatus.activeArmament - 1
        val xtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_ARMAMENT,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.armaments[usedArmamentIdx]))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * getarmamentpresetstatus, which loads preset status of player's equipment.
     */
    private suspend fun loadArmamentPresetStatus() {
        val xtRes = makeXt(
            command = XtConstants.COMMAND_GET_ARMAMENT_PRESET_STATUS,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.armamentStatus))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * viewgear, which loads player's gear (the 8 items that increases player's attributes)
     */
    private suspend fun loadGear() {
        val pbResponse = PBEquipmentViewGearResponse(playerId, playerObjects.gears)
        val xtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_GEAR,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * viewfood, which loads player's active food as boosters.
     */
    private suspend fun loadFood() {
        val pbResponse = PBEquipmentViewFoodResponse(playerId, playerObjects.foods)
        val xtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_FOOD,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * viewinventory, which loads player's inventory.
     */
    private suspend fun loadInventory() {
        val xtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_INVENTORY,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.inventory))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * viewitems, which loads shop items (black market, consumable, kiosk)
     */
    private suspend fun loadShopItems() {
        val blackMarketPbResponse = PBShopViewItemsResponse.dummyBlackMarket() // TO-DO make table
        val blackMarketXtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_ITEMS,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(blackMarketPbResponse))
        )
        handlerContext.connection.write(blackMarketXtRes.toByteArray())

        val consumablePbResponse = PBShopViewItemsResponse.dummyConsumables() // TO-DO make table
        val consumableXtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_ITEMS,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(consumablePbResponse))
        )
        handlerContext.connection.write(consumableXtRes.toByteArray())

        val kioskPbResponse = PBShopViewItemsResponse.dummyKiosk() // TO-DO make table
        val kioskXtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_ITEMS,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(kioskPbResponse))
        )
        handlerContext.connection.write(kioskXtRes.toByteArray())
    }

    /**
     * auc, which loads attributes (e.g., attack power, endurance) costs data.
     */
    private suspend fun loadAttributeCostsData() {
        val aucXtResponse = makeXt(
            command = XtConstants.COMMAND_ATTRIBUTE_COSTS_DATA,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            AttributeCostsData().toAucResponse() // TO-DO make table
        )
        handlerContext.connection.write(aucXtResponse.toByteArray())
    }

    /**
     * getplayerbooster, which loads player's booster.
     */
    private suspend fun loadPlayerBooster() {
        val pbResponse = PBMissionBoosterGetPlayerBoosterResponse(
            result = 1,
            playerId = playerId,
            boosters = playerObjects.boosters
        )
        val xtRes = makeXt(
            command = XtConstants.COMMAND_GET_PLAYER_BOOSTER,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(pbResponse))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * showmissionbooster, which loads mission booster.
     *
     * kind of unsure the difference with getplayerbooster.
     */
    private suspend fun loadMissionBooster() {
        val xtRes = makeXt(
            command = XtConstants.COMMAND_SHOW_MISSION_BOOSTER,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.missionBoosters))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    private suspend fun loadViewMissions() {
        // request is empty
        val mission = serverContext.requirePlayerContext(handlerContext.connection.playerId).subunits.mission

        // NOTE: tutorial mission and opponent is fixed in the client-side, so it can be unexpected
        val xtRes = XtBuilder.makeXt(
            command = XtConstants.COMMAND_VIEW_MISSIONS,
            reqId = handlerContext.fanchant.reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(mission.getMissionResponse()))
        )

        handlerContext.connection.write(xtRes.toByteArray())
    }

    /**
     * viewwork, which loads player's work progress.
     */
    private suspend fun loadWork() {
        val xtRes = makeXt(
            command = XtConstants.COMMAND_VIEW_WORK,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.work))
        )
        handlerContext.connection.write(xtRes.toByteArray())
    }

    private suspend fun loadGamePing() {
        val services = serverContext.requirePlayerContext(handlerContext.connection.playerId).subunits
        val profile = services.misc.getProfile()

        // update timer data on each ping
        // TO-DO update other timer than mission
        if (services.ping.getPlayerStatus() == PBPlayerStatusConstants.MISSION) {
            services.ping.tickMissionProgress()
        }

        val response = PngResponse(
            playerStatus = services.ping.getPlayerStatus() - 1,
            city = profile.cityId.toCity(),
            progressData = services.ping.getMissionProgress(),
            messageDataAmount = 0, // TO-DO only send the amount of new messages
            policeData = services.ping.getPoliceData(),
            duelCooldown = max(0, (getTimeMillis() - services.ping.getNextDuelTime()).toInt() / 1000),
            clanStatus = null
        )
        val pngXtResponse = XtBuilder.makeXt(
            command = XtConstants.COMMAND_PING,
            reqId = handlerContext.fanchant.reqId,
            statusCode = 0,
            mode = XtMode.Nothing,
            *response.toResponse().toTypedArray()
        )

        handlerContext.connection.write(pngXtResponse.toByteArray())
    }

    /**
     * sae, which loads special event data.
     */
    private suspend fun loadSpecialEventData() {
        val saeData = SaeResponse.noEvent()
        val saeXtResponse = makeXt(
            command = XtConstants.COMMAND_SPECIAL_EVENT_DATA,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            *saeData.toResponse().toTypedArray()
        )
        handlerContext.connection.write(saeXtResponse.toByteArray())
    }

    /**
     * lfe, which loads login features data.
     *
     * unsure what features are.
     */
    private suspend fun loadLoginFeaturesData() {
        val lfeXtResponse = makeXt(
            command = XtConstants.COMMAND_LOGIN_FEATURES_DATA,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            *playerObjects.loginFeaturesData.toResponse().toTypedArray()
        )
        handlerContext.connection.write(lfeXtResponse.toByteArray())
    }

    /**
     * gch, which generate payment hash (possibly unique code for payment).
     *
     * no need to implement.
     */
    private suspend fun loadPaymentHash() {
        val gchXtResponse = makeXt(
            command = XtConstants.COMMAND_PAYMENT_HASH,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            playerObjects.paymentHash
        )
        handlerContext.connection.write(gchXtResponse.toByteArray())
    }

    /**
     * gfl, which generate crypted forum hash.
     *
     * no need to implement.
     */
    private suspend fun loadForumHash() {
        val gflXtResponse = makeXt(
            command = XtConstants.COMMAND_CRYPTED_FORUM_HASH,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            playerObjects.forumHash
        )
        handlerContext.connection.write(gflXtResponse.toByteArray())
    }

    /**
     * getactivequests, which loads player's active quests.
     */
    private suspend fun loadActiveQuests() {
        val getActiveQuestsRes = makeXt(
            command = XtConstants.COMMAND_GET_ACTIVE_QUESTS,
            reqId = reqId,
            statusCode = null,
            mode = XtMode.Protobuf,
            Base64.encode(Protobuf.encode(playerObjects.quests)) // TO-DO make table
        )
        handlerContext.connection.write(getActiveQuestsRes.toByteArray())
    }

    /**
     * sgs, which loads game's gang shop, place where you hire one of five gang in character panel.
     */
    private suspend fun loadGangShop() {
        val sgsData = MafiaGangData.empty() // TO-DO make table
        val sgsXtResponse = makeXt(
            command = XtConstants.COMMAND_GANG_SHOP,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            *sgsData.toResponse().toTypedArray()
        )
        handlerContext.connection.write(sgsXtResponse.toByteArray())
    }

    /**
     * sga, which loads gang owned by player.
     */
    private suspend fun loadPlayerGang() {
        val sgaXtResponse = makeXt(
            command = XtConstants.COMMAND_PLAYER_GANG,
            reqId = reqId,
            statusCode = SUCCESS,
            mode = XtMode.Nothing,
            playerId,
            *playerObjects.gangs.toResponse().toTypedArray()
        )
        handlerContext.connection.write(sgaXtResponse.toByteArray())
    }
}
