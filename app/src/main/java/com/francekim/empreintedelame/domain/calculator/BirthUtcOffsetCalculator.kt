package com.francekim.empreintedelame.domain.calculator

import java.util.Calendar
import java.util.TimeZone

// ─── Décalage UTC réel à la naissance, pour un fuseau donné ───────────────────
// Réutilise les données de fuseau horaire déjà intégrées à Android (tzdata IANA,
// ex. "Europe/Paris"), qui contiennent l'historique des changements d'heure de
// chaque pays, y compris les dates irrégulières fixées par décret en France entre
// 1976 et 1995 — bien plus fiable qu'une règle reconstituée à la main.
object BirthUtcOffsetCalculator {

    fun calculateOffsetMinutes(
        zoneId: String,
        year: Int, month: Int, day: Int,
        hour: Int, minute: Int
    ): Int {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone(zoneId))
        calendar.clear()
        calendar.set(year, month - 1, day, hour, minute, 0)
        val offsetMillis = calendar.get(Calendar.ZONE_OFFSET) + calendar.get(Calendar.DST_OFFSET)
        return offsetMillis / 60_000
    }
}
