package com.alexander.paxmentis.domain

/*
 * Panik-Plan und Beruhigung während einer Attacke.
 * Reine Logik ohne Android-Abhängigkeiten, damit sie per JVM-Unit-Test prüfbar ist.
 */

// --- Panik-Plan -------------------------------------------------------------------------

/**
 * Persönlicher Panik-Plan: in einer ruhigen Minute ausgefüllt, in der Attacke angezeigt –
 * für einen selbst und für die Vertrauensperson, die gerade daneben ist.
 *
 * Bewusst getrennt vom Krisenplan ([CrisisPlanSection]): Der ist für suizidale Krisen gedacht
 * und hat einen festen Ablauf. Gespeichert wird trotzdem in derselben verschlüsselten Tabelle
 * `crisis_plan_items` – mit eigenen [storedName]s. Der Krisenplan ignoriert unbekannte Abschnitte
 * (siehe [CrisisPlanSection.fromStored]), umgekehrt ignoriert [fromStored] die Krisenplan-Abschnitte.
 * So kommt der Panik-Plan ohne Datenbank-Migration aus.
 */
enum class PanicPlanSection(
    val storedName: String,
    val title: String,
    val question: String,
    val example: String
) {
    HELPS(
        "PANIC_HELPS",
        "Was mir in einer Attacke hilft",
        "Was hat dir schon einmal geholfen, als die Panik kam?",
        "z. B. kaltes Wasser ins Gesicht, langsam ausatmen, ans Fenster gehen, Füße fest auf den Boden."
    ),
    DOES_NOT_HELP(
        "PANIC_DOES_NOT_HELP",
        "Was mir nicht hilft",
        "Was macht es schlimmer – auch wenn es gut gemeint ist?",
        "z. B. ständig gefragt werden, ob es geht. „Beruhig dich doch.“ Enge Räume, laute Stimmen."
    ),
    PARTNER(
        "PANIC_PARTNER",
        "Was meine Vertrauensperson tun kann",
        "Was soll der Mensch neben dir tun oder sagen?",
        "z. B. ruhig neben mir sitzen, mit mir zusammen ausatmen, meine Hand halten, sagen: „Ich bleib bei dir.“"
    );

    companion object {
        /** Liefert null für alles, was nicht zum Panik-Plan gehört (z. B. Krisenplan-Einträge). */
        fun fromStored(name: String): PanicPlanSection? = entries.firstOrNull { it.storedName == name }
    }
}

/**
 * Der Plan als Text zum Teilen mit der Vertrauensperson. Leere Abschnitte fallen weg.
 * @return null, wenn der Plan leer ist.
 */
fun panicPlanShareText(plan: Map<PanicPlanSection, List<String>>, name: String): String? {
    val filled = PanicPlanSection.entries.filter { !plan[it].isNullOrEmpty() }
    if (filled.isEmpty()) return null
    val owner = name.trim().ifBlank { null }
    return buildString {
        append(if (owner != null) "Panik-Plan von $owner" else "Mein Panik-Plan")
        append("\n\nWenn ich eine Panikattacke habe:\n")
        filled.forEach { section ->
            append("\n").append(section.title).append(":\n")
            plan.getValue(section).forEach { append("• ").append(it).append("\n") }
        }
    }.trimEnd()
}

// --- Beruhigung während der Attacke -----------------------------------------------------

/** Panikattacken erreichen ihren Höhepunkt meist innerhalb von etwa 10 Minuten. */
const val PANIC_PEAK_SECONDS = 10 * 60L

/** Ab hier lohnt es sich, Unterstützung zu holen, statt allein weiter auszuhalten. */
const val PANIC_LONG_SECONDS = 20 * 60L

data class PanicReassurance(val headline: String, val detail: String)

fun panicReassurance(elapsedSeconds: Long): PanicReassurance = when {
    elapsedSeconds < PANIC_PEAK_SECONDS -> PanicReassurance(
        "Das ist eine Panikattacke. Sie ist unangenehm, aber nicht gefährlich.",
        "Sie erreicht meist innerhalb von etwa 10 Minuten ihren Höhepunkt und klingt dann von selbst ab. " +
            "Du musst nichts dagegen tun – nur atmen und sie vorbeiziehen lassen."
    )
    elapsedSeconds < PANIC_LONG_SECONDS -> PanicReassurance(
        "Der Höhepunkt ist meist überschritten.",
        "Dein Körper fährt jetzt Schritt für Schritt herunter – auch wenn es sich noch nicht so anfühlt."
    )
    else -> PanicReassurance(
        "Du hältst das schon eine ganze Weile aus. Das ist stark.",
        "Wenn es nicht nachlässt, musst du da nicht allein durch: Ruf deine Vertrauensperson an " +
            "oder den ärztlichen Bereitschaftsdienst (116117)."
    )
}

/** Fortschritt bis zum typischen Höhepunkt, 0..1. */
fun panicPeakProgress(elapsedSeconds: Long): Float =
    (elapsedSeconds.coerceAtLeast(0).toFloat() / PANIC_PEAK_SECONDS).coerceIn(0f, 1f)

/** "m:ss", ab einer Stunde "h:mm:ss". */
fun formatElapsed(elapsedSeconds: Long): String {
    val total = elapsedSeconds.coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

/** Wird beim Öffnen des Panik-Screens einmal vorgelesen, vor dem ersten Atemschritt. */
const val PANIC_SPOKEN_INTRO =
    "Das ist eine Panikattacke. Sie ist unangenehm, aber nicht gefährlich. Und sie geht vorbei."
