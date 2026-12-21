package com.francekim.empreintedelame.ui.home

import android.app.Application
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.francekim.empreintedelame.R
import com.francekim.empreintedelame.data.database.AppDatabase
import com.francekim.empreintedelame.data.model.UserProfile
import com.francekim.empreintedelame.data.preferences.AppPreferencesRepository
import com.francekim.empreintedelame.data.repository.UserProfileRepository
import com.francekim.empreintedelame.ui.theme.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ─── Message « Vérifie ton heure de naissance » ───────────────────────────────
// Avant la version 1.8, le décalage UTC se saisissait à la main : il peut être faux.
// Ces profils se reconnaissent à leur pays vide. Sans heure de naissance, le Human
// Design n'est pas calculé (voir HumanDesignCalculator) : rien à vérifier.

fun UserProfile.needsUtcCheck(): Boolean =
    birthCountryCode.isEmpty() && (birthHour != 0 || birthMinute != 0)

class UtcCheckNoteViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = AppPreferencesRepository(app)
    private val profiles = UserProfileRepository(AppDatabase.getInstance(app).userProfileDao(), prefs)

    /** Profils à vérifier ; vide si le message a déjà été vu. */
    val toCheck = combine(profiles.allProfiles, prefs.utcCheckNoteSeen) { list, seen ->
        if (seen) emptyList() else list.filter { it.needsUtcCheck() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun markSeen() {
        viewModelScope.launch { prefs.setUtcCheckNoteSeen() }
    }
}

@Composable
fun UtcCheckNoteDialog(profiles: List<UserProfile>, onLater: () -> Unit, onCheck: () -> Unit) {
    // Textes lus ici : dans la fenêtre, ils suivraient la langue du téléphone
    // et non celle choisie dans l'application.
    val title = stringResource(R.string.utc_note_title)
    val text  = stringResource(R.string.utc_note_text, profiles.joinToString(", ") { it.firstName.split(" ").first() })
    val later = stringResource(R.string.utc_note_later)
    val check = stringResource(R.string.utc_note_check)

    AlertDialog(
        onDismissRequest = onLater,
        containerColor = BleuNuitSombre,
        title = { Text(title, color = Or) },
        text = { Text(text, color = BlancNacre, modifier = Modifier.verticalScroll(rememberScrollState())) },
        dismissButton = { TextButton(onClick = onLater) { Text(later, color = BlancNacre) } },
        confirmButton = { TextButton(onClick = onCheck) { Text(check, color = Or) } }
    )
}
