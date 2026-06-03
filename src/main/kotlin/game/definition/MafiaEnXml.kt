package game.definition

import encore.definition.GameDataLoader
import encore.definition.GameDataSource
import encore.definition.GameDefinition
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.GZIPInputStream
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

class MafiaEnXmlSource : GameDataSource {
    override val path: String = "assets/gangster-data/games-languages/4/en.ggs"
    private val file = File(path)

    init {
        if (!file.exists()) {
            throw IllegalArgumentException("File doesn't exist: $path")
        }
    }

    override fun readText(): String {
        return "use readBytes :)"
    }

    override fun readBytes(): ByteArray {
        val zip = ZipFile(file)
        val entry = zip.getEntry("Mafia_en.xml") ?: error("Mafia_en.xml not found in $path")

        GZIPInputStream(zip.getInputStream(entry)).use {
            return it.readAllBytes()
        }
    }
}

/**
 * Loader for Mafia_en.xml
 * the xml contains a handful of game data
 * this load everything inside it, creating 3 definitions altogether
 */
class MafiaEnXmlLoader : GameDataLoader {
    private val enemyNameDefinition = EnemyNameDefinition()
    private val itemsDefinition = ItemsDefinition()
    private val questDefinition = QuestDefinition()

    override fun produce(source: GameDataSource): List<GameDefinition> {
        val stream = ByteArrayInputStream(source.readBytes())
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream)

        parseItems(document)
        parseQuests(document)
        parseEnemyName(document)

        return listOf(enemyNameDefinition, itemsDefinition, questDefinition)
    }

    fun parseItems(doc: Document) {
        val itemsNode = doc.getElementsByTagName("items").item(0) as Element
        val categories = itemsNode.childNodes

        for (i in 0 until categories.length) {
            val node = categories.item(i)
            if (node.nodeType != Node.ELEMENT_NODE) continue
            val category = node as Element

            when (category.tagName) {
                "items_accessory" -> loopTexts(category, itemsDefinition.accessoryById)
                "items_consumable" -> loopTexts(category, itemsDefinition.consumableById)
                "items_extras" -> loopTexts(category, itemsDefinition.extrasById)
                "items_food" -> loopTexts(category, itemsDefinition.foodById)
                "items_skill" -> loopTexts(category, itemsDefinition.skillById)

                "items_weapon" -> {
                    val groups = category.childNodes
                    for (j in 0 until groups.length) {
                        val groupNode = groups.item(j)
                        if (groupNode.nodeType != Node.ELEMENT_NODE) continue
                        loopTexts(groupNode as Element, itemsDefinition.weaponById)
                    }
                }

                "items_gear" -> {
                    val groups = category.childNodes
                    for (j in 0 until groups.length) {
                        val groupNode = groups.item(j)
                        if (groupNode.nodeType != Node.ELEMENT_NODE) continue
                        loopTexts(groupNode as Element, itemsDefinition.gearById)
                    }
                }
            }
        }
    }

    private fun loopTexts(parent: Element, target: MutableMap<Int, ItemRes>) {
        val children = parent.childNodes
        for (i in 0 until children.length) {
            val node = children.item(i)
            if (node.nodeType != Node.ELEMENT_NODE) continue
            val el = node as Element
            if (el.tagName == "text") {
                parseItem(el)?.let { item -> target[item.itemId] = item }
            }
        }
    }

    private fun parseItem(el: Element): ItemRes? {
        val id = el.getAttribute("id") // e.g. accessory_0_1_1
        val name = el.getAttribute("name")

        val parts = id.split("_")
        if (parts.size < 4) return null
        val subtypeId = parts[1].toInt()
        val itemId = parts[2].toInt()
        val level = parts[3].toInt()

        return ItemRes(subtypeId, itemId, level, name)
    }

    private fun parseQuests(doc: Document) {
        val questsNode = doc.getElementsByTagName("quests").item(0) as? Element
        questsNode?.let {
            val tasksGroups = it.getElementsByTagName("tasks")
            for (i in 0 until tasksGroups.length) {
                val groupNode = tasksGroups.item(i)
                if (groupNode.nodeType != Node.ELEMENT_NODE) continue
                val groupEl = groupNode as Element

                val textNodes = groupEl.getElementsByTagName("text")
                for (j in 0 until textNodes.length) {
                    val textNode = textNodes.item(j)
                    if (textNode.nodeType != Node.ELEMENT_NODE) continue
                    val textEl = textNode as Element

                    parseQuest(textEl)?.let { q ->
                        questDefinition.questById[q.questId] = q
                    }
                }
            }
        }
    }

    private fun parseQuest(el: Element): QuestRes? {
        val id = el.getAttribute("id") // e.g. MafiaQuest_task_1
        val name = el.getAttribute("name")

        val parts = id.split("_")
        if (parts.size < 3) return null
        val questId = parts[2]

        return QuestRes(questId.toInt(), name)
    }

    private fun parseEnemyName(document: Document) {
        val enemyNamesNode = document.getElementsByTagName("enemynames").item(0) as? Element
        enemyNamesNode?.childNodes?.let { nodes ->
            for (i in 0 until nodes.length) {
                val node = nodes.item(i)
                if (node.nodeType != Node.ELEMENT_NODE) continue
                val enemyName = node as Element
                if (enemyName.tagName != "text") continue

                val id = enemyName.getAttribute("id") // e.g., MafiaEnemyName_female_1
                val name = enemyName.getAttribute("name")

                when {
                    id.startsWith("MafiaEnemyName_female") -> enemyNameDefinition.enemyMaleFirstName.add(name)
                    id.startsWith("MafiaEnemyName_male") -> enemyNameDefinition.enemyFemaleFirstName.add(name)
                    id.startsWith("MafiaEnemyName_surname") -> enemyNameDefinition.enemySurnames.add(name)
                }
            }
        }
    }
}
