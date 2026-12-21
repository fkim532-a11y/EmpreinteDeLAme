package com.francekim.empreintedelame.ui.day

import android.app.Application
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.francekim.empreintedelame.R
import com.francekim.empreintedelame.domain.calculator.BiorhythmResult
import com.francekim.empreintedelame.ui.biorhythm.BiorhythmUiState
import com.francekim.empreintedelame.ui.biorhythm.BiorhythmViewModel
import com.francekim.empreintedelame.ui.common.GalaxyBackground
import com.francekim.empreintedelame.ui.hdpredictions.HdPredictionsUiState
import com.francekim.empreintedelame.ui.hdpredictions.HdPredictionsViewModel
import com.francekim.empreintedelame.ui.mirrorsoul.MirrorSoulUiState
import com.francekim.empreintedelame.ui.mirrorsoul.MirrorSoulViewModel
import com.francekim.empreintedelame.ui.moduleintro.ModuleIntroIds
import com.francekim.empreintedelame.ui.moduleintro.ModuleIntroViewModel
import com.francekim.empreintedelame.ui.navigation.Screen
import com.francekim.empreintedelame.ui.predictive.PredictiveUiState
import com.francekim.empreintedelame.ui.predictive.PredictiveViewModel
import com.francekim.empreintedelame.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// ─── Ma journée ───────────────────────────────────────────────────────────────
// Rassemble les lectures du jour de quatre modules. Aucun calcul ici : la page
// utilise les ViewModels de ces modules, et affiche donc toujours la même chose qu'eux.

@Composable
fun DayScreen(navController: NavController) {
    val factory = ViewModelProvider.AndroidViewModelFactory
        .getInstance(LocalContext.current.applicationContext as Application)
    val predictiveVm: PredictiveViewModel = viewModel(factory = factory)
    val hdVm: HdPredictionsViewModel      = viewModel(factory = factory)
    val biorhythmVm: BiorhythmViewModel   = viewModel(factory = factory)
    val mirrorVm: MirrorSoulViewModel     = viewModel(factory = factory)
    val introVm: ModuleIntroViewModel     = viewModel(factory = factory)

    val predictive by predictiveVm.uiState.collectAsStateWithLifecycle()
    val hd         by hdVm.uiState.collectAsStateWithLifecycle()
    val biorhythm  by biorhythmVm.uiState.collectAsStateWithLifecycle()
    val mirror     by mirrorVm.uiState.collectAsStateWithLifecycle()
    val answers    by mirrorVm.history.collectAsStateWithLifecycle(initialValue = emptyList())
    val seenIntros by introVm.seenModuleIntros.collectAsStateWithLifecycle()

    // Comme depuis l'accueil : la présentation du module s'affiche la première fois
    fun open(route: String, introId: String) {
        navController.navigate(if (introId in seenIntros) route else Screen.ModuleIntro.route(introId, "first"))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GalaxyBackground(modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
            ) {
                TextButton(onClick = {
                    if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
                        navController.popBackStack()
                    }
                }) {
                    Text("←", color = Or, style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.day_title), style = MaterialTheme.typography.titleLarge, color = Or)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(52.dp))
            }

            val p = predictive
            val h = hd
            val b = biorhythm
            val m = mirror

            if (p is PredictiveUiState.NoProfile) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text       = stringResource(R.string.day_no_profile),
                        style      = MaterialTheme.typography.bodyLarge,
                        color      = BlancNacre.copy(alpha = 0.70f),
                        textAlign  = TextAlign.Center,
                        lineHeight = 28.sp
                    )
                }
            } else if (p is PredictiveUiState.Ready && h is HdPredictionsUiState.Ready &&
                b is BiorhythmUiState.Ready && m is MirrorSoulUiState.Ready
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(
                        text  = todayLabel(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BlancNacre.copy(alpha = 0.70f)
                    )
                    Text(
                        text      = p.firstName.split(" ").first(),
                        style     = MaterialTheme.typography.headlineLarge,
                        color     = OrDore,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))

                    val personalDay = p.profile.personalDay
                    DayCard(
                        iconRes = R.drawable.ic_module_predictive,
                        title   = stringResource(R.string.predictive_personal_day_section),
                        text    = "$personalDay · ${p.interpretations[personalDay]?.keyword ?: ""}",
                        onClick = { open(Screen.NumerologyPredictive.route, ModuleIntroIds.PREDICTIVE) }
                    )
                    val gate = h.dailyGate.gate
                    DayCard(
                        iconRes = R.drawable.ic_module_crystals,
                        title   = stringResource(R.string.hd_predictions_gate_section),
                        text    = "$gate · ${h.gateInfo[gate]?.keyword ?: ""}",
                        onClick = { open(Screen.HdPredictions.route, ModuleIntroIds.HD_PREDICTIONS) }
                    )
                    DayCard(
                        iconRes = R.drawable.ic_module_biorhythm,
                        title   = stringResource(R.string.module_biorhythm),
                        onClick = { open(Screen.Biorhythm.route, ModuleIntroIds.BIORHYTHM) }
                    ) {
                        BiorhythmBars(b.result)
                    }

                    // Certains jours, le Miroir de l'Âme donne une phrase d'énergie, sans question
                    val isQuestion = m.entry.type == "question"
                    val answered   = answers.any { it.date == LocalDate.now().toString() }
                    DayCard(
                        iconRes = R.drawable.ic_module_mirrorsoul,
                        title   = stringResource(R.string.module_mirror_soul),
                        text    = m.entry.texte,
                        onClick = { open(Screen.MirrorSoul.route, ModuleIntroIds.MIRROR_SOUL) }
                    ) {
                        if (isQuestion) {
                            Text(
                                text  = stringResource(if (answered) R.string.day_read_answer else R.string.day_answer),
                                style = MaterialTheme.typography.labelMedium,
                                color = Or,
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .border(1.dp, OrDore, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Or)
                }
            }
        }
    }
}

// « Lundi 21 décembre »
private fun todayLabel(): String {
    val locale = Locale.getDefault()
    return LocalDate.now()
        .format(DateTimeFormatter.ofPattern("EEEE d MMMM", locale))
        .replaceFirstChar { it.titlecase(locale) }
}

// ─── Une carte : icône, titre, texte, et un contenu en plus si besoin ─────────

@Composable
private fun DayCard(
    @DrawableRes iconRes: Int,
    title: String,
    text: String? = null,
    onClick: () -> Unit,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(shape)
            .background(BleuNuitSombre.copy(alpha = 0.72f))
            .border(1.dp, OrDore.copy(alpha = 0.33f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        Image(painterResource(iconRes), contentDescription = null, modifier = Modifier.size(50.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = OrDore)
            if (text != null) {
                Spacer(Modifier.height(3.dp))
                Text(text, style = MaterialTheme.typography.bodyLarge, color = BlancNacre)
            }
            extra()
        }
        Text(
            text     = "›",
            style    = MaterialTheme.typography.headlineSmall,
            color    = OrDore,
            modifier = Modifier.align(Alignment.CenterVertically).padding(start = 8.dp)
        )
    }
}

// ─── Barres des biorythmes : vers la droite si le cycle est haut, vers la gauche s'il est bas ───

@Composable
private fun BiorhythmBars(result: BiorhythmResult) {
    val style = MaterialTheme.typography.bodySmall
    // Trois colonnes : la place des noms et des pourcentages suit la taille du texte
    // choisie sur le téléphone, les barres prennent le reste.
    val values = listOf(result.physical.value, result.emotional.value, result.intellectual.value)
    val labels = listOf(
        stringResource(R.string.biorhythm_cycle_physical),
        stringResource(R.string.biorhythm_cycle_emotional),
        stringResource(R.string.biorhythm_cycle_intellectual)
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp).height(IntrinsicSize.Min)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            labels.forEach { Text(it, style = style, color = BlancNacre, maxLines = 1) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f).fillMaxHeight()) {
            values.forEach { BiorhythmBar(it, Modifier.weight(1f)) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.End) {
            values.forEach {
                Text("%+d %%".format((it * 100).roundToInt()), style = style, color = BlancNacre, maxLines = 1)
            }
        }
    }
}

@Composable
private fun BiorhythmBar(value: Double, modifier: Modifier = Modifier) {
    val size  = abs(value).toFloat().coerceIn(0.01f, 1f)
    val color = if (value >= 0) Color(0xFF81C784) else VioletLisible
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.13f))
        ) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterEnd) {
                if (value < 0) Box(Modifier.fillMaxWidth(size).fillMaxHeight().background(color))
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(Color.White.copy(alpha = 0.6f)))
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                if (value >= 0) Box(Modifier.fillMaxWidth(size).fillMaxHeight().background(color))
            }
        }
    }
}
