package com.alexander.paxmentis.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexander.paxmentis.data.CrisisPlanItem
import com.alexander.paxmentis.data.UserPreferences
import com.alexander.paxmentis.data.repository.CrisisPlanRepository
import com.alexander.paxmentis.domain.PanicPlanSection
import com.alexander.paxmentis.domain.panicPlanShareText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Nur die Panik-Plan-Einträge, gruppiert nach Abschnitt. Krisenplan-Einträge fallen heraus. */
internal fun Flow<List<CrisisPlanItem>>.toPanicPlan(): Flow<Map<PanicPlanSection, List<CrisisPlanItem>>> =
    map { items ->
        items.mapNotNull { item -> PanicPlanSection.fromStored(item.section)?.let { it to item } }
            .groupBy({ it.first }, { it.second })
    }

@HiltViewModel
class PanicPlanViewModel @Inject constructor(
    private val repository: CrisisPlanRepository,
    userPreferences: UserPreferences
) : ViewModel() {

    /** null, solange noch geladen wird. */
    val plan: StateFlow<Map<PanicPlanSection, List<CrisisPlanItem>>?> = repository.getAllItems()
        .toPanicPlan()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val unavailable: StateFlow<Boolean> = repository.unavailable
    private val nickname: StateFlow<String> = userPreferences.nicknameFlow

    fun addItem(section: PanicPlanSection, text: String, onResult: (saved: Boolean) -> Unit) {
        val position = (plan.value?.get(section)?.maxOfOrNull { it.position } ?: -1) + 1
        viewModelScope.launch {
            onResult(
                repository.insertItem(
                    CrisisPlanItem(section = section.storedName, text = text.trim(), position = position)
                )
            )
        }
    }

    fun updateItem(item: CrisisPlanItem, text: String, onResult: (saved: Boolean) -> Unit) {
        viewModelScope.launch { onResult(repository.updateItem(item.copy(text = text.trim()))) }
    }

    fun deleteItem(item: CrisisPlanItem) {
        viewModelScope.launch { repository.deleteItem(item) }
    }

    /** Text für die Vertrauensperson; null, solange der Plan leer ist oder noch lädt. */
    fun shareText(): String? = plan.value?.let { current ->
        panicPlanShareText(current.mapValues { (_, items) -> items.map { it.text } }, nickname.value)
    }
}
