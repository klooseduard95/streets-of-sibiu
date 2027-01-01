package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.Consumables
import ro.klooseduard.streetsofsibiu.logic.data.DashType
import ro.klooseduard.streetsofsibiu.logic.data.ParryType
import ro.klooseduard.streetsofsibiu.logic.data.Perk
import ro.klooseduard.streetsofsibiu.logic.data.Stat
import ro.klooseduard.streetsofsibiu.logic.data.Weapons

data class SavedItem(val id: String, val ammo: Int)

data class RunSave(
    val runId: String,
    val level: Int,
    val points: Int,
    val kills: Int,
    val levelsCleared: Int,
    val seconds: Double,
    val winSeconds: Int?,
    val hp: Double,
    val shield: Double,
    val dash: DashType,
    val parry: ParryType?,
    val perks: Set<Perk>,
    val buffs: Map<String, Double>,
    val items: List<SavedItem?>,
    val selected: Int,
) {
    val isWon: Boolean get() = winSeconds != null

    fun restore(player: Player, score: RunScore) {
        score.restore(points, kills, levelsCleared, seconds, winSeconds)
        player.selectedDash = dash
        player.selectedParry = parry
        player.perks.clear()
        player.perks += perks
        player.buffModifiers.clear()
        player.buffModifiers += buffs
        player.slownEnemy = 1.0 + (buffs[Stat.SLOWN_ENEMY.godotName] ?: 0.0)
        player.shield = shield
        player.hp = hp
        items.forEachIndexed { slot, item -> player.inventory.items[slot] = item?.let(::held) }
        player.inventory.firstWeaponSlot?.let { player.inventory.selected = it }
        player.inventory.selected = selected
        player.onStatsChanged()
    }

    fun encode(): String = linkedMapOf(
        "version" to "$VERSION",
        "run" to runId,
        "level" to "$level",
        "points" to "$points",
        "kills" to "$kills",
        "cleared" to "$levelsCleared",
        "seconds" to "$seconds",
        "win" to (winSeconds?.toString() ?: ""),
        "hp" to "$hp",
        "shield" to "$shield",
        "dash" to dash.name,
        "parry" to (parry?.name ?: ""),
        "perks" to perks.joinToString(",") { it.name },
        "buffs" to buffs.entries.joinToString(",") { "${it.key}:${it.value}" },
        "items" to items.joinToString(",") { item -> item?.let { "${it.id}:${it.ammo}" } ?: "" },
        "selected" to "$selected",
    ).entries.joinToString("\n") { "${it.key}=${it.value}" }

    companion object {
        private const val VERSION = 1
        private const val SLOTS = 5

        fun capture(runId: String, level: Int, player: Player, score: RunScore) = RunSave(
            runId = runId,
            level = level,
            points = score.points,
            kills = score.kills,
            levelsCleared = score.levelsCleared,
            seconds = score.seconds,
            winSeconds = score.winSeconds,
            hp = player.hp,
            shield = player.shield,
            dash = player.selectedDash,
            parry = player.selectedParry,
            perks = player.perks.toSet(),
            buffs = player.buffModifiers.toMap(),
            items = player.inventory.items.map { item ->
                when (item) {
                    is HeldWeapon -> item.def?.let { SavedItem(it.id, item.currentAmmo) }
                    is HeldConsumable -> item.def?.let { SavedItem(it.id, 0) }
                    null -> null
                }
            },
            selected = player.inventory.selected,
        )

        fun decode(text: String): RunSave? = runCatching {
            val fields = text.lines().associate { it.substringBefore('=') to it.substringAfter('=') }
            fun field(name: String) = fields.getValue(name)
            fun list(name: String) = field(name).split(',').filter { it.isNotEmpty() }
            require(field("version").toInt() == VERSION)
            RunSave(
                runId = field("run"),
                level = field("level").toInt(),
                points = field("points").toInt(),
                kills = field("kills").toInt(),
                levelsCleared = field("cleared").toInt(),
                seconds = field("seconds").toDouble(),
                winSeconds = field("win").ifEmpty { null }?.toInt(),
                hp = field("hp").toDouble(),
                shield = field("shield").toDouble(),
                dash = DashType.valueOf(field("dash")),
                parry = field("parry").ifEmpty { null }?.let(ParryType::valueOf),
                perks = list("perks").map(Perk::valueOf).toSet(),
                buffs = list("buffs").associate { it.substringBefore(':') to it.substringAfter(':').toDouble() },
                items = field("items").split(',').map { entry ->
                    if (entry.isEmpty()) null else SavedItem(entry.substringBefore(':'), entry.substringAfter(':').toInt())
                },
                selected = field("selected").toInt(),
            ).also { save ->
                require(save.runId.isNotEmpty() && save.level > 1 && save.hp >= 1 && save.seconds >= 0)
                require(save.items.size == SLOTS && save.selected in 0 until SLOTS)
                save.items.filterNotNull().forEach(::held)
            }
        }.getOrNull()

        private fun held(item: SavedItem): PlayerItem {
            Weapons.all.firstOrNull { it.id == item.id }?.let { def -> return HeldWeapon.of(def).apply { currentAmmo = item.ammo } }
            return HeldConsumable(Consumables.all.first { it.id == item.id })
        }
    }
}
