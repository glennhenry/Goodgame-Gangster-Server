package game.definition

import encore.definition.GameDefinition

class EnemyNameDefinition : GameDefinition {
    val enemyMaleFirstName: MutableList<String> = mutableListOf()
    val enemyFemaleFirstName: MutableList<String> = mutableListOf()
    val enemySurnames: MutableList<String> = mutableListOf()
}
