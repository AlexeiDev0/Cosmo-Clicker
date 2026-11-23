package com.example.myapplication

object CaseController {
    fun sellValue(type: CaseType): Double = GameRules.calculateCaseCost(0, type) * 0.25

    fun purchaseToInventory(state: GameState, type: CaseType, count: Int,
                            now: Long = System.currentTimeMillis()): GameState? {
        if (type == CaseType.HALLOWEEN && !HalloweenEvent.isActive(now)) return null
        if (count <= 0 || count > 100 || !state.totalDebris.isFinite() || state.totalDebris < 0.0) return null
        val owned = state.ownedCases[type] ?: 0
        val purchases = state.casePurchasesByType[type] ?: 0
        if (owned > 100 - count || purchases > Int.MAX_VALUE - count) return null
        val price = bundleCost(purchases, type, count)
        if (!price.isFinite() || price <= 0.0 || state.totalDebris < price) return null
        val remaining = state.totalDebris - price
        if (!remaining.isFinite() || remaining >= state.totalDebris) return null
        return state.copy(totalDebris = remaining,
            ownedCases = state.ownedCases + (type to owned + count),
            casePurchasesByType = state.casePurchasesByType + (type to purchases + count))
    }

    fun openOwned(state: GameState, type: CaseType, count: Int): GameState? {
        val owned = state.ownedCases[type] ?: 0
        if (count <= 0 || count > owned || state.isOpeningCase || state.lastDroppedDroneId != null ||
            state.showCaseBundleSummary) return null
        return state.copy(ownedCases = state.ownedCases + (type to owned - count),
            isOpeningCase = true, openingCaseType = type, pendingCaseOpenings = count - 1,
            isRewardCaseOpening = true, caseBundleRewards = emptyMap(), showCaseBundleSummary = false)
    }

    fun sellOwned(state: GameState, type: CaseType, count: Int): GameState? {
        val owned = state.ownedCases[type] ?: 0
        if (count <= 0 || count > owned || !state.totalDebris.isFinite()) return null
        val refund = sellValue(type) * count
        val balance = state.totalDebris + refund
        if (!balance.isFinite()) return null
        return state.copy(totalDebris = balance, ownedCases = state.ownedCases + (type to owned - count))
    }
    /** Older saves omitted the displayed reward, leaving paid bundle cases stranded. */
    fun restoreOpening(state: GameState): GameState {
        if (state.isOpeningCase || state.lastDroppedDroneId != null || state.showCaseBundleSummary ||
            state.pendingCaseOpenings <= 0 || state.openingCaseType == null) return state
        return state.copy(isOpeningCase = true, pendingCaseOpenings = state.pendingCaseOpenings - 1)
    }

    fun purchaseCountsAfterOpening(state: GameState, type: CaseType): Map<CaseType, Int> =
        if (state.isRewardCaseOpening) state.casePurchasesByType
        else state.casePurchasesByType + (type to ((state.casePurchasesByType[type] ?: 0) + 1))

    fun cost(casesPurchased: Int, type: CaseType = CaseType.COMMON): Double =
        GameRules.calculateCaseCost(casesPurchased, type)

    fun bundleCost(casesPurchased: Int, type: CaseType, count: Int): Double =
        GameRules.calculateCaseBundleCost(casesPurchased, type, count)

    fun maxAffordable(balance: Double, casesPurchased: Int, type: CaseType): Int =
        GameRules.maxAffordableCases(balance, casesPurchased, type)

    fun startOpening(state: GameState, type: CaseType, count: Int, now: Long = System.currentTimeMillis()): GameState? {
        if (type == CaseType.HALLOWEEN && !HalloweenEvent.isActive(now)) return null
        if (count <= 0 || !state.totalDebris.isFinite() || state.totalDebris < 0.0) return null
        val safeCount = count
        val price = bundleCost(state.casePurchasesByType[type] ?: 0, type, safeCount)
        if (!price.isFinite() || price <= 0.0 || state.isOpeningCase ||
            state.lastDroppedDroneId != null || state.showCaseBundleSummary || state.totalDebris < price) return null
        val remainingDebris = state.totalDebris - price
        if (!remainingDebris.isFinite() || remainingDebris >= state.totalDebris) return null
        return state.copy(
            totalDebris = remainingDebris,
            isOpeningCase = true,
            openingCaseType = type,
            pendingCaseOpenings = safeCount - 1,
            isRewardCaseOpening = false,
            caseBundleRewards = emptyMap(),
            showCaseBundleSummary = false,
            lastDroppedDroneId = null
        )
    }

    fun collectDisplayedReward(state: GameState): GameState? {
        if (state.lastDroppedDroneId == null) return null
        if (state.pendingCaseOpenings > 0 && state.openingCaseType != null) {
            return state.copy(
                lastDroppedDroneId = null,
                isOpeningCase = true,
                pendingCaseOpenings = state.pendingCaseOpenings - 1
            )
        }
        val isBundle = state.caseBundleRewards.values.sum() >= 2
        return state.copy(
            lastDroppedDroneId = null,
            openingCaseType = null,
            pendingCaseOpenings = 0,
            isRewardCaseOpening = false,
            showCaseBundleSummary = isBundle,
            caseBundleRewards = if (isBundle) state.caseBundleRewards else emptyMap()
        )
    }
}
