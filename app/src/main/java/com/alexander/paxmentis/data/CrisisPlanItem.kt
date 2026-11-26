package com.alexander.paxmentis.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Ein Eintrag im Krisenplan ODER im Panik-Plan – beide teilen sich diese Tabelle.
 *
 * [section] ist entweder der Name einer [com.alexander.paxmentis.domain.CrisisPlanSection] oder der
 * `storedName` einer [com.alexander.paxmentis.domain.PanicPlanSection] (Präfix `PANIC_`). Wer die
 * Tabelle liest, muss deshalb immer über das passende `fromStored` filtern.
 * [phone] nur bei Krisenplan-Abschnitten mit Kontakten.
 */
@Entity(tableName = "crisis_plan_items")
data class CrisisPlanItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val section: String,
    val text: String,
    val phone: String? = null,
    val position: Int = 0
)
