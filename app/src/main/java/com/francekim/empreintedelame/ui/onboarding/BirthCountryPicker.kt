package com.francekim.empreintedelame.ui.onboarding

import android.icu.text.TimeZoneNames
import android.icu.util.TimeZone
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.francekim.empreintedelame.R
import com.francekim.empreintedelame.ui.theme.*
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

// ─── Pays et villes de naissance ──────────────────────────────────────────────
// Tout vient d'Android (aucun fichier à maintenir, aucune connexion).

/** Un choix de liste : code du pays ("CA") ou fuseau horaire ("America/Toronto"), et son nom affiché. */
data class PickerItem(val id: String, val name: String)

// Un fuseau peut avoir plusieurs noms : on ne garde que le principal.
// (SystemTimeZoneType.CANONICAL_LOCATION ferait la même chose, mais seulement depuis Android 9.)
private fun zoneIds(countryCode: String): List<String> =
    if (countryCode.isEmpty()) emptyList()
    else TimeZone.getAvailableIDs(countryCode).filter { it == TimeZone.getCanonicalID(it) }

private fun List<PickerItem>.sortedByName(locale: Locale): List<PickerItem> {
    val collator = Collator.getInstance(locale)
    return sortedWith { a, b -> collator.compare(a.name, b.name) }
}

fun birthCountries(locale: Locale): List<PickerItem> =
    Locale.getISOCountries()
        .filter { zoneIds(it).isNotEmpty() }
        .map { PickerItem(it, Locale("", it).getDisplayCountry(locale)) }
        .sortedByName(locale)

/** Villes de référence du pays : une par fuseau horaire. */
fun birthZones(countryCode: String, locale: Locale): List<PickerItem> {
    val names = TimeZoneNames.getInstance(locale)
    return zoneIds(countryCode)
        .map { PickerItem(it, names.getExemplarLocationName(it) ?: it.substringAfterLast('/').replace('_', ' ')) }
        .sortedByName(locale)
}

// « etats » doit trouver « États-Unis »
private fun String.forSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace('-', ' ')
        .lowercase()

// ─── Champ qui ouvre une liste avec recherche ─────────────────────────────────

@Composable
fun PickerField(
    label: String,
    items: List<PickerItem>,
    selectedId: String,
    onSelected: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }

    Box {
        OutlinedTextField(
            value = items.firstOrNull { it.id == selectedId }?.name ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label, color = BlancNacre.copy(alpha = 0.60f)) },
            trailingIcon = { Text("▾", color = Or) },
            singleLine = true,
            colors = profileFieldColors(),
            shape  = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable(onClickLabel = label) { open = true })
    }

    if (open) {
        // Textes lus ici : dans la fenêtre, ils suivraient la langue du téléphone
        // et non celle choisie dans l'application.
        val searchLabel = stringResource(R.string.profile_picker_search)
        val emptyText   = stringResource(R.string.profile_picker_empty)
        val cancelText  = stringResource(R.string.profile_delete_cancel_button)
        var query by remember { mutableStateOf("") }
        val results = remember(query, items) {
            val q = query.trim().forSearch()
            items.filter { q in it.name.forSearch() }
        }

        AlertDialog(
            onDismissRequest = { open = false },
            containerColor = BleuNuitSombre,
            title = { Text(label, color = Or) },
            text = {
                Column {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(searchLabel, color = BlancNacre.copy(alpha = 0.60f)) },
                        singleLine = true,
                        colors = profileFieldColors(),
                        shape  = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    if (results.isEmpty()) Text(emptyText, color = BlancNacre)
                    LazyColumn(Modifier.heightIn(max = 320.dp)) {
                        items(results, key = { it.id }) { item ->
                            Text(
                                text  = item.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (item.id == selectedId) Or else BlancNacre,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { open = false; onSelected(item.id) }
                                    .padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }) { Text(cancelText, color = BlancNacre) }
            }
        )
    }
}
