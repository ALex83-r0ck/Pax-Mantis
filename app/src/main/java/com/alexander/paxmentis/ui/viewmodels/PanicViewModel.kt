package com.alexander.paxmentis.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexander.paxmentis.data.UserPreferences
import com.alexander.paxmentis.data.repository.CrisisPlanRepository
import com.alexander.paxmentis.domain.PanicPlanSection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PanicViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    crisisPlanRepository: CrisisPlanRepository
) : ViewModel() {
    val emergencyContact: StateFlow<String> = userPreferences.emergencyContactFlow
    val emergencyNumber: StateFlow<String> = userPreferences.emergencyNumberFlow
    val nickname: StateFlow<String> = userPreferences.nicknameFlow

    /**
     * Der eigene Panik-Plan als reiner Text. Leer, solange nichts eingetragen ist, noch geladen
     * wird oder die Datenbank nicht verfügbar ist – der Panik-Screen funktioniert dann wie bisher.
     */
    val panicPlan: StateFlow<Map<PanicPlanSection, List<String>>> = crisisPlanRepository.getAllItems()
        .toPanicPlan()
        .map { plan -> plan.mapValues { (_, items) -> items.map { it.text } } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
}
