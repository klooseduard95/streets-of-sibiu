package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.Consumables
import ro.klooseduard.streetsofsibiu.logic.data.DashType
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.ParryType
import ro.klooseduard.streetsofsibiu.logic.data.Perk
import ro.klooseduard.streetsofsibiu.logic.data.Weapons
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class RunSaveTest {
    private fun newPlayer() = Player(Vec2(0f, 0f), GameRuntime())

    private fun playedRun(): RunSave {
        val player = newPlayer()
        player.addPermanentBuff(mapOf("max_hp" to 20.0, "slown_enemy" to -0.05, "damage_bonus" to 12.0, "shield" to 50.0))
        player.addTemporaryBuff(mapOf("slown_enemy" to -1.0), 6.0)
        player.hp = 73.5
        player.selectedDash = DashType.MEDIUM
        player.selectedParry = ParryType.CHARGE
        player.perks += listOf(Perk.PIERCE, Perk.LIFESTEAL)
        player.inventory.addItem(Weapons.SMG)
        player.inventory.addItem(Consumables.RAGE)
        player.inventory.selected = 0
        (player.inventory.items[0] as HeldWeapon).currentAmmo = 7
        val score = RunScore()
        score.enemyKilled(EnemyType.THIEF, summoned = false)
        score.levelCleared(1)
        score.tick(61.25)
        return RunSave.capture("run-a", 2, player, score)
    }

    @Test
    fun aRunSurvivesSavingAndLoading() {
        val save = playedRun()
        val loaded = RunSave.decode(save.encode())!!
        assertEquals(save, loaded)
        val player = newPlayer()
        val score = RunScore()
        loaded.restore(player, score)
        assertEquals(73.5, player.hp, 0.0)
        assertEquals(120.0, player.stat("max_hp", player.maxHp), 0.0)
        assertEquals(50.0, player.shield, 0.0)
        assertEquals(1.1, player.stat("speed", 1.0), 1e-9)
        assertEquals(7, (player.heldItem as HeldWeapon).currentAmmo)
        assertEquals(Consumables.RAGE, (player.inventory.items[3] as HeldConsumable).def)
        assertEquals(setOf(Perk.PIERCE, Perk.LIFESTEAL), player.perks)
        assertEquals(120, score.points)
        assertEquals(61.25, score.seconds, 0.0)
        assertEquals(save, RunSave.capture("run-a", 2, player, score))
    }

    @Test
    fun temporaryPotionEffectsAreNotMadePermanent() {
        val player = newPlayer()
        playedRun().restore(player, RunScore())
        assertEquals(0.95, player.slownEnemy, 1e-9)
        assertEquals(0.95, player.stat("slown_enemy", 1.0), 1e-9)
    }

    @Test
    fun theWinIsNotCountedAgainAfterLoading() {
        val save = playedRun().copy(level = 9, points = 5000, seconds = 900.0, winSeconds = 800)
        val score = RunScore()
        RunSave.decode(save.encode())!!.restore(newPlayer(), score)
        score.gameWon()
        assertEquals(5000, score.points)
        assertEquals(800, score.winSeconds)
    }

    @Test
    fun damagedOrUnknownSavesAreIgnored() {
        val text = playedRun().encode()
        assertNotNull(RunSave.decode(text))
        assertNull(RunSave.decode(""))
        assertNull(RunSave.decode(text.take(text.length / 2)))
        assertNull(RunSave.decode(text.replace("version=1", "version=2")))
        assertNull(RunSave.decode(text.replace("primary_short", "primary_laser")))
        assertNull(RunSave.decode(text.replace("hp=73.5", "hp=0.0")))
        assertNull(RunSave.decode(text.replace("selected=0", "selected=9")))
    }

    @Test
    fun deathIsReportedAtOnceAlsoWhenAPotionKills() {
        val player = newPlayer()
        var deaths = 0
        player.onDeath = { deaths++ }
        player.hp -= 100
        player.hp -= 20
        assertEquals(1, deaths)
    }
}
