package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.ConsumableDef
import ro.klooseduard.streetsofsibiu.logic.data.ItemDef
import ro.klooseduard.streetsofsibiu.logic.data.ItemType
import ro.klooseduard.streetsofsibiu.logic.data.PlayerDefs
import ro.klooseduard.streetsofsibiu.logic.data.WeaponDef

class Inventory(private val player: Player) {
    val items: Array<PlayerItem?> = arrayOfNulls(5)
    var onChanged: () -> Unit = {}

    private var lastWeaponSlot = 0

    var selected = 0
        set(value) {
            if (items[field] is HeldWeapon) lastWeaponSlot = field
            equipChange(items[field], null)
            field = value
            equipChange(null, items[field])
            onChanged()
        }

    init {
        items[2] = HeldWeapon.of(ro.klooseduard.streetsofsibiu.logic.data.Weapons.PUNCH)
    }

    val selectedItem: PlayerItem? get() = items[selected]

    private fun equipChange(old: PlayerItem?, new: PlayerItem?) {
        if (old is HeldWeapon) player.clearWeaponModifiers()
        if (new is HeldWeapon) player.applyWeaponModifiers(new.def?.modifiers ?: emptyMap())
    }

    fun typeOf(item: PlayerItem?): ItemType? = when (item) {
        is HeldWeapon -> item.def?.type
        is HeldConsumable -> ItemType.CONSUMABLE
        null -> null
    }

    fun addItem(def: ItemDef): Boolean {
        val type = def.type
        for (i in PlayerDefs.validSlots(type)) {
            if (items[i] == null) {
                items[i] = fresh(def)
                if (i == selected) equipChange(null, items[i])
                onChanged()
                return true
            }
        }
        return false
    }

    fun swapItem(def: ItemDef): PlayerItem? =
        if (selected in PlayerDefs.validSlots(def.type)) swapItemAt(selected, def) else null

    fun swapItemAt(slot: Int, def: ItemDef): PlayerItem? {
        if (slot !in PlayerDefs.validSlots(def.type)) return null
        val old = items[slot]
        items[slot] = fresh(def)
        onChanged()
        return old
    }

    private fun fresh(def: ItemDef): PlayerItem = when (def) {
        is WeaponDef -> HeldWeapon.of(def)
        is ConsumableDef -> HeldConsumable(def)
        else -> error("Unknown item $def")
    }

    fun defOf(item: PlayerItem?): ItemDef? = when (item) {
        is HeldWeapon -> item.def
        is HeldConsumable -> item.def
        null -> null
    }

    val firstWeaponSlot: Int? get() = items.indices.firstOrNull { items[it] is HeldWeapon }

    fun consumeSelected() {
        items[selected] = null
        selected = if (items[lastWeaponSlot] is HeldWeapon) lastWeaponSlot else firstWeaponSlot ?: selected
    }
}
