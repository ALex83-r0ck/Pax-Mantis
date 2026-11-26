package com.alexander.paxmentis.screens

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.alexander.paxmentis.domain.PANIC_SPOKEN_INTRO
import com.alexander.paxmentis.domain.PANIC_STEPS
import com.alexander.paxmentis.domain.PanicPlanSection
import com.alexander.paxmentis.domain.formatElapsed
import com.alexander.paxmentis.domain.panicPeakProgress
import com.alexander.paxmentis.domain.panicReassurance
import com.alexander.paxmentis.domain.isPanicDone
import com.alexander.paxmentis.domain.nextPanicStep
import com.alexander.paxmentis.ui.components.EmergencyHelp
import com.alexander.paxmentis.ui.tts.rememberTts
import com.alexander.paxmentis.ui.viewmodels.PanicViewModel
import kotlinx.coroutines.delay

private const val STEP_DURATION_MS = 10_000L

@Composable
fun PanicScreen(
    viewModel: PanicViewModel = hiltViewModel(),
    onOpenCrisisPlan: (() -> Unit)? = null,
    onOpenPanicPlan: (() -> Unit)? = null
) {
    // step == PANIC_STEPS.size bedeutet: Übung durchlaufen.
    var step by rememberSaveable { mutableIntStateOf(0) }
    var useTTS by rememberSaveable { mutableStateOf(true) }
    val tts = rememberTts()
    val emergencyContact by viewModel.emergencyContact.collectAsState()
    val emergencyNumber by viewModel.emergencyNumber.collectAsState()
    val panicPlan by viewModel.panicPlan.collectAsState()
    val isDone = isPanicDone(step)

    // Beginn der Attacke (bzw. des Öffnens). elapsedRealtime läuft monoton weiter und übersteht
    // eine Bildschirmdrehung; ein erneutes Öffnen des Screens startet den Timer neu.
    val startedAt = rememberSaveable { SystemClock.elapsedRealtime() }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    LaunchedEffect(startedAt) {
        while (true) {
            elapsedSeconds = (SystemClock.elapsedRealtime() - startedAt) / 1000
            delay(1000)
        }
    }

    // Der beruhigende Satz kommt einmal vor dem ersten Atemschritt – nicht bei jeder Wiederholung.
    var introSpoken by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(step, useTTS) {
        if (!useTTS) {
            tts.stop()
        } else if (!isDone) {
            if (!introSpoken && step == 0) {
                introSpoken = true
                tts.speak("$PANIC_SPOKEN_INTRO ${PANIC_STEPS[step]}")
            } else {
                tts.speak(PANIC_STEPS[step])
            }
        }
    }

    // Automatisch weiter – inklusive Übergang in den "Fertig"-Zustand.
    LaunchedEffect(step) {
        if (!isPanicDone(step)) {
            delay(STEP_DURATION_MS)
            step = nextPanicStep(step)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "Notfallhilfe",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            PanicReassuranceCard(elapsedSeconds = elapsedSeconds)

            Spacer(modifier = Modifier.height(24.dp))

            if (!isDone) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = PANIC_STEPS[step],
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp),
                        lineHeight = 30.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                LinearProgressIndicator(
                    progress = { (step + 1).toFloat() / PANIC_STEPS.size },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = { step = nextPanicStep(step) }) {
                    Text(if (step == PANIC_STEPS.size - 1) "Fertig" else "Nächster Schritt")
                }
            } else {
                Text(
                    text = "Gefühl der Panik noch da?\nDu musst da nicht allein durch.",
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(onClick = { step = 0 }) {
                    Text("Übung wiederholen")
                }
            }

            // Der eigene Plan: in den eigenen Worten, und für den Menschen daneben.
            val helps = panicPlan[PanicPlanSection.HELPS].orEmpty()
            val partner = panicPlan[PanicPlanSection.PARTNER].orEmpty()
            val doesNotHelp = panicPlan[PanicPlanSection.DOES_NOT_HELP].orEmpty()

            if (helps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                PlanCard(
                    title = "Was dir hilft – das hast du selbst geschrieben",
                    lines = helps,
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (partner.isNotEmpty() || doesNotHelp.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                PartnerCard(partner = partner, doesNotHelp = doesNotHelp)
            }

            if (onOpenPanicPlan != null && panicPlan.isEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onOpenPanicPlan) {
                    Text("In einer ruhigen Minute: eigenen Panik-Plan anlegen")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Hilfe ist IMMER sichtbar – nicht erst nach Ende der Übung.
            EmergencyHelp(
                contactName = emergencyContact,
                contactNumber = emergencyNumber
            )

            if (onOpenPanicPlan != null && panicPlan.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = onOpenPanicPlan, modifier = Modifier.fillMaxWidth()) {
                    Text("Meinen Panik-Plan bearbeiten")
                }
            }

            if (onOpenCrisisPlan != null) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = onOpenCrisisPlan, modifier = Modifier.fillMaxWidth()) {
                    Text("Meinen Krisenplan öffnen")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = useTTS, onCheckedChange = { useTTS = it })
                Text("Sprachführung")
                if (!isDone) {
                    Spacer(modifier = Modifier.width(16.dp))
                    TextButton(onClick = { step = 0 }) {
                        Text("Neustart")
                    }
                }
            }
        }
    }
}

@Composable
private fun PanicReassuranceCard(elapsedSeconds: Long) {
    val reassurance = panicReassurance(elapsedSeconds)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                reassurance.headline,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                reassurance.detail,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            LinearProgressIndicator(
                progress = { panicPeakProgress(elapsedSeconds) },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "${formatElapsed(elapsedSeconds)} vergangen",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            // Ehrlichkeit vor Beruhigung: "nicht gefährlich" gilt für Panik, nicht für alles.
            Text(
                "Neue, ungewohnte Beschwerden – etwa Brustschmerz, der anders ist als sonst, " +
                    "Lähmung oder Ohnmacht? Dann ist es vielleicht keine Panik: Ruf die 112.",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    lines: List<String>,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = content)
            lines.forEach { Text("• $it", fontSize = 18.sp, lineHeight = 24.sp, color = content) }
        }
    }
}

/** Für den Menschen, der gerade daneben ist – das Handy kann einfach weitergereicht werden. */
@Composable
private fun PartnerCard(partner: List<String>, doesNotHelp: List<String>) {
    val content = MaterialTheme.colorScheme.onTertiaryContainer
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Für dich, wenn du gerade bei mir bist", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = content)
            if (partner.isNotEmpty()) {
                Text("Das hilft mir:", fontSize = 14.sp, color = content)
                partner.forEach { Text("• $it", fontSize = 18.sp, lineHeight = 24.sp, color = content) }
            }
            if (doesNotHelp.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Bitte lieber nicht:", fontSize = 14.sp, color = content)
                doesNotHelp.forEach { Text("• $it", fontSize = 18.sp, lineHeight = 24.sp, color = content) }
            }
        }
    }
}
