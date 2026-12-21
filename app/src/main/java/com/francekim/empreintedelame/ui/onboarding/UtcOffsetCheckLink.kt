package com.francekim.empreintedelame.ui.onboarding

import android.icu.text.TimeZoneNames
import java.text.Normalizer
import java.util.Locale

// ─── Lien de vérification du décalage UTC ─────────────────────────────────────
// Ouvre timeanddate.com sur la ville et l'année de naissance, par exemple
// https://www.timeanddate.com/time/zone/canada/toronto?year=1990#tzm-tm
// (« #tzm-tm » descend au tableau des changements d'heure : le haut de la page
// montre l'heure actuelle.) Sans ces informations, ouvre la recherche par ville. Une adresse inconnue du
// site affiche elle aussi une recherche.

private const val SEARCH_URL = "https://www.timeanddate.com/time/zone/"

// Pays et villes que le site nomme autrement qu'Android (vérifiés le 21/12/2026)
private val SITE_COUNTRIES = mapOf(
    "US" to "usa", "GB" to "uk", "CD" to "congo-demrep", "CG" to "congo",
    "CZ" to "czech-republic", "TR" to "turkey"
)
private val SITE_CITIES = mapOf(
    "Atlantic/Canary" to "las-palmas",
    "America/Dawson" to "dawson-city",
    "America/Goose_Bay" to "happy-valley-goose-bay",
    "America/Guadeloupe" to "basse-terre",
    "America/Martinique" to "fort-de-france",
    "Asia/Saigon" to "ho-chi-minh",
    "Indian/Mauritius" to "port-louis",
    "Indian/Mayotte" to "mamoudzou",
    "Indian/Reunion" to "saint-denis"
)

fun utcOffsetCheckUrl(countryCode: String, zoneId: String, year: Int?): String {
    if (countryCode.isEmpty() || zoneId.isEmpty() || year == null || year !in 1900..2100) return SEARCH_URL
    val country = SITE_COUNTRIES[countryCode]
        ?: Locale("", countryCode).getDisplayCountry(Locale.ENGLISH).forUrl()
    val city = SITE_CITIES[zoneId]
        ?: TimeZoneNames.getInstance(Locale.ENGLISH).getExemplarLocationName(zoneId)
            ?.substringBefore(',')?.forUrl()   // « Knox, Indiana » → « knox »
        ?: return SEARCH_URL
    return "$SEARCH_URL$country/$city?year=$year#tzm-tm"
}

// « Côte d'Ivoire » → « cote-divoire »
private fun String.forUrl(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(Locale.ENGLISH)
        .replace(Regex("[’'.]"), "")
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
