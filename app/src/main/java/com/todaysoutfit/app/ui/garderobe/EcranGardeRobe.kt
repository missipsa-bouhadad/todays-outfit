package com.todaysoutfit.app.ui.garderobe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.todaysoutfit.app.R
import com.todaysoutfit.app.ui.theme.MARGE_HAUT

// Les façons d'afficher les vêtements
enum class Affichage { CARROUSEL, GRILLE }

// La marge à gauche et à droite de l'écran
private val MARGE_COTES = 24.dp

// L'espace entre les éléments de l'écran, et entre les cartes en mode grille
private val ESPACE_GRILLE = 16.dp
// La largeur minimale d'une carte en mode grille (permet de décider du nombre de colonnes)
private val LARGEUR_MIN_CARTE = 125.dp

@Composable
fun EcranGardeRobe(
    // La hauteur cachée par la barre du bas : la liste passe derrière
    margeBas: Dp,
    onAjouter: () -> Unit,
    onModifier: (Long) -> Unit,
    viewModel: GardeRobeViewModel = viewModel(factory = GardeRobeViewModel.Factory),
) {
    // Les vêtements à afficher et les filtres appliqués, null tant que la base n'a pas répondu
    val etat by viewModel.etat.collectAsState()
    // Le texte tapé dans la recherche
    val recherche by viewModel.recherche.collectAsState()
    // true quand le menu des filtres est ouvert
    var menuOuvert by rememberSaveable { mutableStateOf(false) }
    // Carrousel ou grille : on commence par le carrousel
    var affichage by rememberSaveable { mutableStateOf(Affichage.CARROUSEL) }
    // L'id de la carte de la grille affichée en grand, null si aucune ne l'est
    var agrandi by rememberSaveable { mutableStateOf<Long?>(null) }
    // L'id du vêtement à supprimer, en attendant la confirmation
    var aSupprimer by rememberSaveable { mutableStateOf<Long?>(null) }

    // Gère le champ en cours de saisie : sert à quitter la recherche et fermer le clavier
    val focus = LocalFocusManager.current

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Toucher le fond de l'écran quitte la recherche
            .pointerInput(Unit) { detectTapGestures { focus.clearFocus() } }
            // Laisse la place au clavier
            .imePadding(),
    ) {
        // Rien à afficher tant que la base n'a pas répondu
        etat?.let {
            ListeVetements(
                etat = it,
                margeBas = margeBas,
                affichage = affichage,
                onAffichage = { nouveau -> affichage = nouveau },
                recherche = recherche,
                onRechercher = viewModel::changerRecherche,
                onFiltrer = { menuOuvert = true },
                onAgrandir = { id -> agrandi = id },
                onAjouter = onAjouter,
                onModifier = onModifier,
                onSupprimer = { id -> aSupprimer = id },
            )
        }
    }

    // Afficher la carte en grand quand on touche une petite carte de la grille
    etat?.vetements?.find { it.id == agrandi }?.let { vetement ->
        CarteAgrandie(
            vetement = vetement,
            onFermer = { agrandi = null },
            onModifier = {
                agrandi = null
                onModifier(vetement.id)
            },
            onSupprimer = { aSupprimer = vetement.id },
        )
    }

    aSupprimer?.let { id ->
        ConfirmationSuppression(
            titre = stringResource(R.string.confirmer_suppression),
            consequence = stringResource(R.string.consequence_suppression),
            onConfirmer = {
                viewModel.supprimer(id)
                aSupprimer = null
                agrandi = null
            },
            onAnnuler = { aSupprimer = null },
        )
    }

    if (menuOuvert) {
        MenuFiltres(
            filtres = etat?.filtres ?: Filtres(),
            onAppliquer = viewModel::changerFiltres,
            onFermer = { menuOuvert = false },
        )
    }
}

@Composable
private fun ListeVetements(
    etat: EtatGardeRobe,
    margeBas: Dp,
    affichage: Affichage,
    onAffichage: (Affichage) -> Unit,
    recherche: String,
    onRechercher: (String) -> Unit,
    onFiltrer: () -> Unit,
    onAgrandir: (Long) -> Unit,
    onAjouter: () -> Unit,
    onModifier: (Long) -> Unit,
    onSupprimer: (Long) -> Unit,
) {
    // Adaptive : le nombre de colonnes s'adapte à la largeur de l'écran
    // Lazy : seules les cartes visibles à l'écran sont dessinées
    LazyVerticalGrid(
        columns = GridCells.Adaptive(LARGEUR_MIN_CARTE),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = MARGE_COTES,
            top = MARGE_HAUT,
            end = MARGE_COTES,
            // En fin de liste, le dernier élément remonte au-dessus de la barre de navigation
            bottom = margeBas + 16.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(ESPACE_GRILLE),
        verticalArrangement = Arrangement.spacedBy(ESPACE_GRILLE),
    ) {
        if (!etat.gardeRobeVide) {
            // item ajoute un élément à LazyVerticalGrid, et cet élément prend la prochaine case libre de la grille.
            item(span = { GridItemSpan(maxLineSpan) }) {
                BarreRecherche(recherche, onRechercher, etat.filtres.nombre, onFiltrer)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                EnTeteVetements(etat.vetements.size, affichage, onAffichage)
            }
        }
        // Pourquoi il n'y a aucune carte
        if (etat.vetements.isEmpty()) {
            val texte = if (etat.gardeRobeVide) R.string.garde_robe_vide else R.string.aucun_resultat
            item(span = { GridItemSpan(maxLineSpan) }) { Message(stringResource(texte)) }
        }
        // Selon l'affichage choisi : le carrousel ou la grille
        when (affichage) {
            Affichage.CARROUSEL -> {
                if (etat.vetements.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Carrousel(etat.vetements, MARGE_COTES, onModifier, onSupprimer)
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val espaceHaut = when (etat.vetements.size) {
                        // Le message au-dessus a déjà sa marge
                        0 -> 0.dp
                        1 -> 36.dp
                        // Avec le compteur au-dessus, il faut moins d'espace
                        else -> 16.dp
                    }
                    BoutonAjout(stringResource(R.string.ajouter_vetement), onAjouter, espaceHaut)
                }
            }
            Affichage.GRILLE -> {
                items(etat.vetements, key = { it.id }) { vetement ->
                    SurCintre {
                        CarteVetement(vetement, onClic = { onAgrandir(vetement.id) })
                    }
                }
                if (etat.vetements.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) { CadreAjout(onAjouter) }
                } else {
                    // Dans la case qui suit le dernier vêtement, à la taille d'une carte
                    item {
                        SurCintre { CadreAjout(onAjouter, Modifier.aspectRatio(FORMAT_CARTE)) }
                    }
                }
            }
        }
    }
}

// Le nombre de vêtements à gauche, l'icône pour changer d'affichage à droite
@Composable
private fun EnTeteVetements(nombre: Int, affichage: Affichage, onAffichage: (Affichage) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            // plurals : choisit « vêtement » ou « vêtements » selon le nombre
            text = pluralStringResource(R.plurals.nombre_vetements, nombre, nombre),
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.primaryContainer,
                    RoundedCornerShape(16.dp),
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.titleSmall,
        )
        // Pousse l'icône à droite
        Spacer(Modifier.weight(1f))
        BoutonAffichage(affichage, onAffichage)
    }
}

// L'icône montre l'affichage qu'on aura en la touchant
@Composable
fun BoutonAffichage(
    affichage: Affichage,
    onAffichage: (Affichage) -> Unit,
    fond: Color = MaterialTheme.colorScheme.secondaryContainer,
) {
    val couleurs = IconButtonDefaults.filledTonalIconButtonColors(containerColor = fond)
    when (affichage) {
        Affichage.CARROUSEL -> FilledTonalIconButton(onClick = { onAffichage(Affichage.GRILLE) }, colors = couleurs) {
            Icon(painterResource(R.drawable.ic_affichage_grille), stringResource(R.string.afficher_grille))
        }
        Affichage.GRILLE -> FilledTonalIconButton(onClick = { onAffichage(Affichage.CARROUSEL) }, colors = couleurs) {
            Icon(painterResource(R.drawable.ic_affichage_carrousel), stringResource(R.string.afficher_carrousel))
        }
    }
}

// Le bouton arrondi avec un +
@Composable
fun BoutonAjout(texte: String, onClic: () -> Unit, espaceHaut: Dp = 0.dp) {
    // espaceHaut : éloigne le bouton de ce qu'il y a au-dessus
    Box(Modifier.fillMaxWidth().padding(top = espaceHaut), contentAlignment = Alignment.Center) {
        OutlinedButton(
            onClick = onClic,
            modifier = Modifier.heightIn(min = 48.dp).background(MaterialTheme.colorScheme.surface, CircleShape),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Icon(painterResource(R.drawable.ic_ajouter), contentDescription = null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(texte)
        }
    }
}

// Le cadre en pointillés qui ouvre le formulaire
@Composable
private fun CadreAjout(onClic: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            // La même forme de capsule que les cartes
            .bordurePointillee(MaterialTheme.colorScheme.outline, CircleShape)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClic)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Icon(
            painterResource(R.drawable.ic_ajouter),
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.ajouter_vetement),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

// Un texte centré, quand il n'y a aucune carte
@Composable
fun Message(texte: String) {
    Text(
        text = texte,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 32.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge,
    )
}
