package com.example.myapplication

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HalloweenEventTest {
    private fun at(year: Int, month: Int, day: Int, hour: Int = 12): Long =
        Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin")).apply {
            clear()
            set(year, month, day, hour, 0)
        }.timeInMillis

    private fun active(at: Long) = HalloweenEvent.isActive(
        at, Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"))
    )

    @Test fun eventEndsAfterOctober31AndDoesNotRepeatNextYear() {
        assertFalse(active(at(2026, Calendar.SEPTEMBER, 30)))
        assertTrue(active(at(2026, Calendar.OCTOBER, 1)))
        assertTrue(active(at(2026, Calendar.OCTOBER, 31, 23)))
        assertFalse(active(at(2026, Calendar.NOVEMBER, 1, 0)))
        assertFalse(active(at(2027, Calendar.OCTOBER, 24)))
    }

    @Test fun seasonalCasePurchaseStopsAtDeadlineButExistingOpeningSurvives() {
        val state = GameState(totalDebris = 2_000_000.0)
        val bought = CaseController.startOpening(state, CaseType.HALLOWEEN, 1,
            at(2026, Calendar.OCTOBER, 31, 23))
        assertNotNull(bought)
        assertEquals(CaseType.HALLOWEEN, bought!!.openingCaseType)
        assertEquals(1_000_000.0, bought.totalDebris, 0.0)
        assertNull(CaseController.startOpening(state, CaseType.HALLOWEEN, 1,
            at(2026, Calendar.NOVEMBER, 1, 0)))
        assertEquals(bought, CaseController.restoreOpening(bought))
    }

    @Test fun bothExclusiveDronesAreNotFusionRewards() {
        val exclusive = FleetConfig(HalloweenEvent.DRONE_ID, "Pumpkin Wraith", 150_000.0, 0,
            rarity = Rarity.EPIC)
        val second = exclusive.copy(id = HalloweenEvent.SECOND_DRONE_ID, name = "Phantom Bat")
        val normal = exclusive.copy(id = "drone_27")
        val recipe = DroneFusionRecipe(Rarity.RARE, Rarity.EPIC, 12)
        assertEquals(listOf(normal), DroneFusionEngine.rewards(listOf(exclusive, second, normal), recipe))
        assertEquals(setOf("drone_42", "drone_43"), HalloweenEvent.exclusiveDroneIds)
        assertEquals(mapOf(Rarity.EPIC to 100), GameRules.caseRarityWeights(CaseType.HALLOWEEN))
    }

    @Test fun seasonalCaseHasEightDistinctOpeningFrames() {
        val frames = (1..8).map { GameResourceRegistry.caseFrame(CaseType.HALLOWEEN, it) }
        assertEquals(8, frames.toSet().size)
        assertEquals(R.drawable.drone_halloween_2026, GameResourceRegistry.drone(42))
        assertEquals(R.drawable.drone_halloween_bat_2026, GameResourceRegistry.drone(43))
    }

    @Test fun boughtCasesCanBeOpenedOrSoldWithoutLosingOthers() {
        val initial = GameState(totalDebris = 2_000_000.0)
        val purchased = CaseController.purchaseToInventory(initial, CaseType.COMMON, 3)!!
        assertEquals(3, purchased.ownedCases[CaseType.COMMON])
        assertEquals(3, purchased.casePurchasesByType[CaseType.COMMON])
        val sold = CaseController.sellOwned(purchased, CaseType.COMMON, 1)!!
        assertEquals(2, sold.ownedCases[CaseType.COMMON])
        assertEquals(purchased.totalDebris + 6_250.0, sold.totalDebris, 0.0)
        val opening = CaseController.openOwned(sold, CaseType.COMMON, 2)!!
        assertEquals(0, opening.ownedCases[CaseType.COMMON])
        assertTrue(opening.isOpeningCase)
        assertTrue(opening.isRewardCaseOpening)
        assertEquals(1, opening.pendingCaseOpenings)
        assertEquals(3, opening.casePurchasesByType[CaseType.COMMON])
        assertNull(CaseController.openOwned(opening, CaseType.COMMON, 1))
    }

    @Test fun halloweenCaseMayBeOpenedAfterEventAndCannotBeBoughtAfter() {
        val initial = GameState(totalDebris = 2_000_000.0)
        val bought = CaseController.purchaseToInventory(initial, CaseType.HALLOWEEN, 1,
            at(2026, Calendar.OCTOBER, 31))!!
        assertNull(CaseController.purchaseToInventory(initial, CaseType.HALLOWEEN, 1,
            at(2026, Calendar.NOVEMBER, 1)))
        assertNotNull(CaseController.openOwned(bought, CaseType.HALLOWEEN, 1))
    }
}
