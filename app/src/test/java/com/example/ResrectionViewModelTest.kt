package com.example

import com.example.data.model.GameModeType
import com.example.data.model.TransactionCategory
import com.example.data.repository.ActionResult
import com.example.ui.viewmodel.ResrectionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResrectionViewModelTest {

    @Test
    fun registerForTournament_deductsDemoCreditsAndRecordsTransaction() {
        val vm = ResrectionViewModel()
        val initialTotal = vm.uiState.value.wallet.totalCredits
        val initialTxCount = vm.uiState.value.transactions.size
        val targetId = "trn_clash_titan" // entry = 75 demo credits

        vm.registerForTournament(targetId)

        val state = vm.uiState.value
        assertTrue(targetId in state.registeredTournamentIds)
        assertEquals(initialTotal - 75, state.wallet.totalCredits)
        assertEquals(initialTxCount + 1, state.transactions.size)
        assertEquals(-75, state.transactions.first().amountCredits)
    }

    @Test
    fun requestDemoCredits_updatesTargetCategoryOnly() {
        val vm = ResrectionViewModel()
        val beforeDeposited = vm.uiState.value.wallet.depositedCredits
        val beforeReward = vm.uiState.value.wallet.rewardCredits

        vm.requestDemoCredits(250, TransactionCategory.DEPOSITED)

        val after = vm.uiState.value.wallet
        assertEquals(beforeDeposited + 250, after.depositedCredits)
        assertEquals(beforeReward, after.rewardCredits)
    }

    @Test
    fun adminActions_areBlockedUntilAdminRoleActive() {
        val vm = ResrectionViewModel()
        assertFalse(vm.uiState.value.isAdmin)

        val beforePublished = vm.uiState.value.tournaments.first { it.id == "trn_draft_masters" }.isPublished
        vm.adminToggleTournamentPublish("trn_draft_masters")
        assertEquals(beforePublished, vm.uiState.value.tournaments.first { it.id == "trn_draft_masters" }.isPublished)

        vm.toggleDemoAdminRole()
        assertTrue(vm.uiState.value.isAdmin)
        vm.adminToggleTournamentPublish("trn_draft_masters")
        assertTrue(vm.uiState.value.tournaments.first { it.id == "trn_draft_masters" }.isPublished)

        val countBefore = vm.uiState.value.tournaments.size
        vm.adminCreateTournament("Test Cup", GameModeType.SOLO, 20, 1000, 32)
        assertEquals(countBefore + 1, vm.uiState.value.tournaments.size)
    }

    @Test
    fun signInWithEmail_validatesCredentials() {
        val vm = ResrectionViewModel()
        val invalid = vm.signInWithEmail("invalid-email", "123")
        assertTrue(invalid is ActionResult.Error)

        val valid = vm.signInWithEmail("player@resrection.gg", "secure99")
        assertTrue(valid is ActionResult.Success)
        assertEquals("player@resrection.gg", vm.uiState.value.currentUser.email)
    }
}
