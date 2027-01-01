package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.Stat
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRandom
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class PlayerStatsTextTest {
    @Test
    fun sniperCooldownReductionKeepsItsDecimals() {
        val player = Player(Vec2(0f, 0f), GameRuntime(GameRandom(1)))
        player.addPermanentBuff(mapOf(Stat.SNIPER_COOLDOWN_REDUCTION.godotName to 0.15))
        assertTrue(PlayerStatsText.format(player, 1).contains("Sniper Cooldown Reduction: -0.15s"))
    }
}
