package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.ItemDef
import ro.klooseduard.streetsofsibiu.logic.data.PlayerDefs
import ro.klooseduard.streetsofsibiu.logic.data.WeaponDef
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import kotlin.math.sqrt

class Interactable(
    var x: Float,
    var y: Float,
    var interactName: String = "",
    var isInteractable: Boolean = true,
    val radius: Double = GameItem.INTERACTABLE_RADIUS,
    var interact: () -> Unit = {},
    val halfWidth: Double = 0.0,
    val halfHeight: Double = 0.0,
) {
    var isEnabled = true
    var canUse: () -> Boolean = { true }

    var isFreed = false; internal set
}

class GameItem(position: Vec2, var def: ItemDef) {
    var isFreed = false; private set
    val interactable = Interactable(position.x, position.y, "Pick up " + def.name)
    val x: Float get() = interactable.x
    val y: Float get() = interactable.y

    init {
        interactable.interact = { pickUp() }
        interactable.canUse = { canPickUp() }
    }

    fun moveTo(position: Vec2) {
        interactable.x = position.x
        interactable.y = position.y
    }

    private fun canPickUp(): Boolean {
        val inventory = player.inventory
        val slots = PlayerDefs.validSlots(def.type)
        return slots.size == 1 || inventory.selected in slots || slots.any { inventory.items[it] == null }
    }

    internal lateinit var player: Player
    internal var onFreed: (GameItem) -> Unit = {}

    private fun pickUp() {
        if (!interactable.isInteractable) return
        val inventory = player.inventory
        val picked = def
        val freeSlot = PlayerDefs.validSlots(picked.type).firstOrNull { inventory.items[it] == null }
        if (inventory.addItem(picked)) {
            if (picked is WeaponDef && freeSlot != null) inventory.selected = freeSlot
            interactable.isInteractable = false
            free()
        } else {
            val slots = PlayerDefs.validSlots(def.type)
            val slot = if (inventory.selected in slots) inventory.selected else slots.singleOrNull() ?: return
            val dropped = inventory.defOf(inventory.swapItemAt(slot, picked))
            if (picked is WeaponDef) inventory.selected = slot
            if (dropped != null) {
                def = dropped
                interactable.interactName = "Switch with " + dropped.name
            }
        }
    }

    private fun free() {
        isFreed = true
        interactable.isFreed = true
        onFreed(this)
    }

    companion object {
        const val INTERACTABLE_RADIUS = 95.0
    }
}

class InteractionSystem(private val player: Player) {
    var items = mutableListOf<GameItem>()
    var fixtures: List<Interactable> = emptyList()
    private val current = mutableListOf<Interactable>()
    private var canInteract = true

    var labelVisible = false; private set
    var labelText = ""; private set

    val interactables: List<Interactable> get() = current

    fun spawn(item: GameItem): GameItem {
        item.player = player
        item.onFreed = { items -= it }
        items += item
        return item
    }

    fun clearItems() {
        items.toList().forEach { it.interactable.isFreed = true }
        items.clear()
    }

    fun flushPhysicsQueries() {
        current.removeAll { it.isFreed }
        val px = player.position.x.toDouble()
        val py = player.position.y.toDouble()
        val inRange = fixtures.filter { it.isEnabled && !it.isFreed && overlaps(px, py, it) } +
            items.filter { !it.isFreed && overlaps(px, py, it.interactable) }.map { it.interactable }
        current.removeAll { it !in inRange }
        for (area in inRange) if (area !in current) current += area
    }

    private fun overlaps(px: Double, py: Double, area: Interactable): Boolean {
        if (area.halfWidth > 0) {
            val cx = px.coerceIn(area.x - area.halfWidth, area.x + area.halfWidth)
            val cy = py.coerceIn(area.y - area.halfHeight, area.y + area.halfHeight)
            return (px - cx) * (px - cx) + (py - cy) * (py - cy) < RANGE_RADIUS * RANGE_RADIUS
        }
        val dx = px - area.x
        val dy = py - area.y
        return sqrt(dx * dx + dy * dy) < RANGE_RADIUS + area.radius
    }

    fun interactPressed() {
        if (!canInteract || current.isEmpty()) return
        canInteract = false
        labelVisible = false
        current.first().interact()
        canInteract = true
    }

    fun process() {
        if (current.isNotEmpty() && canInteract) {
            val p = player.position
            current.sortWith(compareBy({ !it.canUse() }, { (it.x - p.x) * (it.x - p.x) + (it.y - p.y) * (it.y - p.y) }))
            if (current[0].isInteractable) {
                labelText = current[0].interactName
                labelVisible = true
            }
        } else {
            labelVisible = false
        }
    }

    companion object {
        const val RANGE_RADIUS = 30.0 * 1.5
    }
}
