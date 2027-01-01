package ro.klooseduard.streetsofsibiu.logic.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.logic.data.Consumables
import ro.klooseduard.streetsofsibiu.logic.data.Weapons
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.runtime.GameRuntime

class UseConsumableTest {
    private val player = Player(Vec2(0f, 0f), GameRuntime())

    @Test
    fun selectingAShieldKeepsTheActiveOneAndUsingItAdds() {
        player.shield = 60.0
        player.inventory.addItem(Consumables.SHIELD)
        player.inventory.selected = 3
        assertEquals(60.0, player.shield, 0.0)
        assertTrue(player.useHeldConsumable())
        assertEquals(210.0, player.shield, 0.0)
        assertNull(player.inventory.items[3])
        assertFalse(player.useHeldConsumable())
    }

    @Test
    fun aHealthPotionIsKeptAtFullHealthAndAfterDeath() {
        player.inventory.addItem(Consumables.HEALTH)
        player.inventory.selected = 3
        assertFalse(player.useHeldConsumable())
        player.hp = 0.0
        assertFalse(player.useHeldConsumable())
        assertNotNull(player.inventory.items[3])
    }

    @Test
    fun aHealthPotionWorksUpToTheUpgradedMaximum() {
        player.addPermanentBuff(mapOf("max_hp" to 70.0))
        player.hp = 118.0
        player.inventory.selected = 3
        player.inventory.addItem(Consumables.HEALTH)
        assertTrue(player.useHeldConsumable())
        assertEquals(158.0, player.hp, 0.0)
        player.inventory.addItem(Consumables.HEALTH)
        player.inventory.selected = 3
        assertTrue(player.useHeldConsumable())
        assertEquals(170.0, player.hp, 0.0)
        player.inventory.addItem(Consumables.HEALTH)
        player.inventory.selected = 3
        assertFalse(player.useHeldConsumable())
    }

    @Test
    fun theLastWeaponComesBackEvenAfterSeveralConsumableSlots() {
        player.inventory.addItem(Weapons.SMG)
        player.inventory.addItem(Weapons.SNIPER)
        player.inventory.addItem(Consumables.SHIELD)
        player.inventory.addItem(Consumables.SPEED)
        player.inventory.selected = 1
        player.inventory.selected = 3
        player.inventory.selected = 4
        assertTrue(player.useHeldConsumable())
        assertEquals(1, player.inventory.selected)
        player.inventory.selected = 2
        player.inventory.selected = 3
        assertTrue(player.useHeldConsumable())
        assertEquals(2, player.inventory.selected)
    }
}
