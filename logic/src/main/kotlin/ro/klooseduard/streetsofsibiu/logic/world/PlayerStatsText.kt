package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import java.util.Locale

object PlayerStatsText {
    fun format(player: Player, level: Int): String {
        fun f(pattern: String, vararg args: Any) = pattern.format(Locale.ROOT, *args)
        return "Player Statistics\n" +
            "--------------------------\n" +
            (if (level > LevelRules.LEVEL_COUNT) f("Level: %d (endless)\n", level) else f("Level: %d/8\n", level)) +
            f("HP: %d / %d\n", player.hp.toInt(), player.stat("max_hp", player.maxHp).toInt()) +
            f("Shield: %d\n", player.shield.toInt()) +
            f("Bonus Damage: %d%%\n", player.stat("damage_bonus", 0.0).toInt()) +
            f("Speed mult: %.2fX\n", player.stat("speed", 1.0)) +
            f("Critical Chance: %d%%\n", player.stat("crit_chance", 0.0).toInt()) +
            f("Enemy Slowness: %d%%\n", ((1.0 - player.stat("slown_enemy", 1.0)) * 100).toInt()) +
            f("Damage Reduction: %d\n", player.stat("dmg_reduction_raw", player.dmgReductionRaw).toInt()) +
            f("Bonus Ammo Capacity: %d\n", player.stat("bonus_weapon_capacity", 0.0).toInt()) +
            f("Sniper Cooldown Reduction: -%.2fs\n", player.stat("sniper_cooldown_reduction", 0.0))
    }
}
