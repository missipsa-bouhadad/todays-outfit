package com.todaysoutfit.app.ui.garderobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison

// Les choix qui décrivent un vêtement, partagés par le formulaire d'ajout et le menu des filtres
@Composable
fun ChoixCaracteristiques(
    categorie: Categorie?,
    saisons: Set<Saison>,
    chaleur: Chaleur?,
    impermeable: Boolean,
    onCategorie: (Categorie) -> Unit,
    onSaison: (Saison) -> Unit,
    onChaleur: (Chaleur) -> Unit,
    onImpermeable: (Boolean) -> Unit,
    erreurCategorie: String? = null, // les filtres n'ont pas d'erreur
    erreurSaisons: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChoixPuces(
            titre = stringResource(R.string.categorie),
            valeurs = Categorie.entries,
            libelle = { stringResource(it.libelle) },
            estChoisie = { it == categorie },
            onClic = onCategorie,
            erreur = erreurCategorie,
        )
        ChoixPuces(
            titre = stringResource(R.string.saisons),
            valeurs = Saison.entries,
            libelle = { stringResource(it.libelle) },
            estChoisie = { it in saisons },
            onClic = onSaison,
            erreur = erreurSaisons,
        )
        ChoixPuces(
            titre = stringResource(R.string.chaleur),
            valeurs = Chaleur.entries,
            libelle = { stringResource(it.libelle) },
            estChoisie = { it == chaleur },
            onClic = onChaleur,
        )
        ChoixImpermeable(impermeable, onImpermeable)
    }
}

// Un titre et des puces à choisir. <T> : marche pour les catégories, les saisons et la chaleur
@Composable
private fun <T> ChoixPuces(
    titre: String,
    valeurs: List<T>,
    libelle: @Composable (T) -> String,
    estChoisie: (T) -> Boolean,
    onClic: (T) -> Unit,
    erreur: String? = null,
) {
    Column {
        TitreSection(titre)
        // FlowRow : passe à la ligne quand il n'y a plus de place
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            valeurs.forEach { valeur ->
                val choisie = estChoisie(valeur)
                FilterChip(
                    selected = choisie,
                    onClick = { onClic(valeur) },
                    label = { Text(libelle(valeur)) },
                    // Cercle vide, qui se remplit quand la puce est choisie
                    leadingIcon = {
                        Icon(
                            painterResource(if (choisie) R.drawable.ic_cercle_coche else R.drawable.ic_cercle_vide),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
        }
        if (erreur != null) TexteErreur(erreur)
    }
}

// Un onglet : bord droit à gauche, pente douce à droite
private val FormeOnglet = GenericShape { taille, _ ->
    val pente = taille.height
    lineTo(taille.width - pente, 0f)
    cubicTo(taille.width - pente / 2, 0f, taille.width - pente / 2, taille.height, taille.width, taille.height)
    lineTo(0f, taille.height)
    close()
}

// Le titre dans un onglet clair, posé sur une barre en dégradé
@Composable
private fun TitreSection(titre: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Text(
            text = titre,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer, FormeOnglet)
                .padding(start = 16.dp, end = 32.dp, top = 4.dp, bottom = 4.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleSmall,
        )
        // Du vert foncé à gauche au vert clair à droite
        val degrade = Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))
        Box(Modifier.fillMaxWidth().height(2.dp).background(degrade))
    }
}

@Composable
private fun ChoixImpermeable(impermeable: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        // Toute la ligne est touchable, pas seulement l'interrupteur
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = impermeable, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.impermeable), style = MaterialTheme.typography.titleMedium)
        Switch(checked = impermeable, onCheckedChange = null)
    }
}

// Une petite icône et le message, en rouge
@Composable
fun TexteErreur(texte: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_erreur),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.error,
        )
        Text(
            text = texte,
            // liveRegion : TalkBack lit le message dès qu'il apparaît
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
