package com.francekim.empreintedelame.ui.common

import com.francekim.empreintedelame.ui.common.GalaxyBackground
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.francekim.empreintedelame.R

/** Vrai quand l'utilisateur a choisi « Fond noir » dans À propos. Fourni par le NavGraph. */
val LocalBlackBackground = staticCompositionLocalOf { false }

/**
 * Fond des écrans : l'image de galaxie, ou un noir uni si le réglage « Fond noir » est actif.
 * Utilisé seulement par les 13 écrans de lecture (textes longs) et « Ma journée ». Accueil, introduction, Profils,
 * Méditation, À propos, historiques et entrées de modules gardent toujours la galaxie.
 */
@Composable
fun GalaxyBackground(modifier: Modifier = Modifier) {
    if (LocalBlackBackground.current) {
        Box(modifier = modifier.background(Color.Black))
    } else {
        Image(
            painter            = painterResource(R.drawable.bg_galaxy),
            contentDescription = null,
            contentScale       = ContentScale.Crop,
            modifier           = modifier
        )
    }
}
