package ro.klooseduard.streetsofsibiu.logic.data

enum class Perk(val desc: String, val icon: String, val needsGun: Boolean = false, val needsDash: Boolean = false) {
    PIERCE("Piercing Bullets\nBullets go through the first enemy they hit", "item/item_assets/item icons/sniper.png", needsGun = true),
    RICOCHET("Ricochet\nBullets bounce once off walls", "item/item_assets/item icons/smg.png", needsGun = true),
    LIFESTEAL("Street Hunger\n+2 HP for every kill", "item/item_assets/item icons/heal bottle.png"),
    DASH_STRIKE("Dash Strike\nDashing through enemies deals 15 damage", "item/item_assets/item icons/dash1.png", needsDash = true);

    companion object {
        const val LIFESTEAL_HP = 2.0
        const val DASH_DAMAGE = 15.0
        const val OFFER_CHANCE = 0.5

        fun available(owned: Set<Perk>, hasGun: Boolean, hasDash: Boolean): List<Perk> =
            entries.filter { it !in owned && (hasGun || !it.needsGun) && (hasDash || !it.needsDash) }
    }
}
