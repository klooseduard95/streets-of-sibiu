package ro.klooseduard.streetsofsibiu.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.klooseduard.streetsofsibiu.core.input.AimInput
import ro.klooseduard.streetsofsibiu.logic.data.Weapons

class AimDistanceTest {
    @Test
    fun crosshairNeverGoesPastTheWeaponRange() {
        for (weapon in Weapons.all) for (step in 0..10) {
            val distance = AimInput.distanceFor(step / 10f, weapon.maxRange)
            assertTrue("${weapon.name} at $step: $distance", distance <= weapon.maxRange)
        }
    }

    @Test
    fun fullStickReachesTheWeaponRange() {
        for (weapon in Weapons.all.filter { !it.isSniper }) {
            assertEquals(weapon.name, weapon.maxRange.toFloat(), AimInput.distanceFor(1f, weapon.maxRange), 0.01f)
        }
        assertEquals(AimInput.MAX_DISTANCE, AimInput.distanceFor(1f, Weapons.SNIPER.maxRange), 0f)
    }
}
