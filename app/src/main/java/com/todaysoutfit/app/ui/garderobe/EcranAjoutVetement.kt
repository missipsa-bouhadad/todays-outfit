package com.todaysoutfit.app.ui.garderobe

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.todaysoutfit.app.R
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import com.todaysoutfit.app.ui.theme.VertFonce

// Côté du cadre de la photo, qui est carré
private val TAILLE_CADRE = 140.dp

// Ombre sous le cadre et sous la photo. Le fond blanc cache l'ombre à l'intérieur
@Composable
private fun Modifier.elevation(): Modifier {
    val forme = RoundedCornerShape(20.dp)
    return shadow(6.dp, forme, clip = false).background(MaterialTheme.colorScheme.surface, forme)
}

@Composable
fun EcranAjoutVetement(
    onEnregistre: () -> Unit,
    viewModel: AjoutVetementViewModel = viewModel(factory = AjoutVetementViewModel.Factory),
) {
    // Lit le formulaire du ViewModel : l'écran se redessine à chaque changement
    val formulaire by viewModel.formulaire.collectAsState()

    // Une fois le vêtement enregistré, on quitte l'écran
    LaunchedEffect(formulaire.enregistre) {
        if (formulaire.enregistre) onEnregistre()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Laisse la place au clavier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 28.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // La photo à gauche, le nom et la couleur à droite
        Row(
            modifier = Modifier.padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ChoixPhoto(
                photo = formulaire.photo,
                erreur = formulaire.afficherErreurs && formulaire.photo == null,
                nouvellePhotoTemporaire = viewModel::nouvellePhotoTemporaire,
                onPhotoChoisie = viewModel::changerPhoto,
            )
            // SpaceBetween : Nom tout en haut, Couleur tout en bas, comme le cadre
            Column(
                modifier = Modifier.weight(1f).heightIn(min = TAILLE_CADRE),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                ChampTexte(stringResource(R.string.nom), formulaire.nom, viewModel::changerNom)
                ChampTexte(stringResource(R.string.couleur), formulaire.couleur, viewModel::changerCouleur)
            }
        }
        ChoixPuces(
            titre = stringResource(R.string.categorie),
            valeurs = Categorie.entries,
            libelle = { stringResource(it.libelle) },
            estChoisie = { it == formulaire.categorie },
            onClic = viewModel::changerCategorie,
            erreur = if (formulaire.afficherErreurs && formulaire.categorie == null) {
                stringResource(R.string.erreur_categorie)
            } else {
                null
            },
        )
        ChoixPuces(
            titre = stringResource(R.string.saisons),
            valeurs = Saison.entries,
            libelle = { stringResource(it.libelle) },
            estChoisie = { it in formulaire.saisons },
            onClic = viewModel::changerSaison,
            erreur = if (formulaire.afficherErreurs && formulaire.saisons.isEmpty()) {
                stringResource(R.string.erreur_saisons)
            } else {
                null
            },
        )
        ChoixPuces(
            titre = stringResource(R.string.chaleur),
            valeurs = Chaleur.entries,
            libelle = { stringResource(it.libelle) },
            estChoisie = { it == formulaire.chaleur },
            onClic = viewModel::changerChaleur,
        )
        ChoixImpermeable(formulaire.impermeable, viewModel::changerImpermeable)

        if (formulaire.echec) {
            TexteErreur(stringResource(R.string.erreur_enregistrement))
        }
        Button(
            onClick = viewModel::enregistrer,
            enabled = !formulaire.enCours,
            modifier = Modifier.fillMaxWidth(),
            colors = couleursBouton(),
        ) {
            Text(stringResource(R.string.enregistrer))
        }
    }
}

// Boutons en vert foncé
@Composable
private fun couleursBouton() = ButtonDefaults.buttonColors(containerColor = VertFonce)

@Composable
private fun ChoixPhoto(
    photo: String?,
    erreur: Boolean,
    nouvellePhotoTemporaire: () -> Uri,
    onPhotoChoisie: (String) -> Unit,
) {
    // rememberSaveable : on retrouve ces valeurs même si Android ferme l'app pendant la prise de photo
    var photoTemporaire by rememberSaveable { mutableStateOf<String?>(null) }
    var appareilPhotoAbsent by rememberSaveable { mutableStateOf(false) }

    val appareilPhoto = rememberLauncherForActivityResult(TakePicture()) { photoPrise ->
        if (photoPrise) photoTemporaire?.let(onPhotoChoisie)
    }
    // Le sélecteur de photos d'Android ne demande aucune autorisation
    val galerie = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) onPhotoChoisie(uri.toString())
    }

    val ouvrirGalerie = { galerie.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
    val ouvrirAppareilPhoto = {
        val uri = nouvellePhotoTemporaire()
        photoTemporaire = uri.toString()
        try {
            appareilPhoto.launch(uri)
        } catch (_: ActivityNotFoundException) {
            appareilPhotoAbsent = true
        }
    }

    Column(
        modifier = Modifier.width(TAILLE_CADRE),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (photo == null) {
            CadreVide(erreur, ouvrirGalerie, ouvrirAppareilPhoto)
        } else {
            PhotoChoisie(photo, ouvrirGalerie, ouvrirAppareilPhoto)
        }
        if (erreur || appareilPhotoAbsent) Spacer(Modifier.height(8.dp))
        if (erreur) TexteErreur(stringResource(R.string.erreur_photo))
        if (appareilPhotoAbsent) TexteErreur(stringResource(R.string.erreur_appareil_photo))
    }
}

// Le cadre en pointillés, tant qu'il n'y a pas de photo
@Composable
private fun CadreVide(erreur: Boolean, onGalerie: () -> Unit, onAppareilPhoto: () -> Unit) {
    Column(
        modifier = Modifier
            .width(TAILLE_CADRE)
            // min : le cadre peut grandir si le téléphone est réglé sur une grande police
            .heightIn(min = TAILLE_CADRE)
            .elevation()
            .bordurePointillee(
                if (erreur) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
            )
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Toute cette zone ouvre la galerie
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onGalerie)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_envoyer_photo),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.choisir_photo),
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        SeparateurOu()
        Button(
            onClick = onAppareilPhoto,
            colors = couleursBouton(),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            Icon(painterResource(R.drawable.ic_appareil_photo), contentDescription = null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.camera))
        }
    }
}

// La photo remplit le cadre, avec un crayon en bas à droite pour la modifier
@Composable
private fun PhotoChoisie(photo: String, onGalerie: () -> Unit, onAppareilPhoto: () -> Unit) {
    var menuOuvert by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.size(TAILLE_CADRE).elevation()) {
        AsyncImage(
            model = photo,
            contentDescription = stringResource(R.string.photo_vetement),
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Crop,
        )
        FilledTonalIconButton(
            onClick = { menuOuvert = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
        ) {
            Icon(painterResource(R.drawable.ic_modifier), stringResource(R.string.modifier_photo))
        }
    }

    if (menuOuvert) {
        MenuPhoto(
            onFermer = { menuOuvert = false },
            onGalerie = onGalerie,
            onAppareilPhoto = onAppareilPhoto,
        )
    }
}

// Le menu qui sort du bas de l'écran
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuPhoto(onFermer: () -> Unit, onGalerie: () -> Unit, onAppareilPhoto: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onFermer) {
        LigneMenu(R.drawable.ic_galerie, stringResource(R.string.choisir_galerie)) {
            onFermer()
            onGalerie()
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        )
        LigneMenu(R.drawable.ic_appareil_photo, stringResource(R.string.prendre_photo)) {
            onFermer()
            onAppareilPhoto()
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun LigneMenu(icone: Int, texte: String, onClic: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClic)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icone), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(texte, style = MaterialTheme.typography.bodyLarge)
    }
}

// Un trait, le mot « OU », un trait
@Composable
private fun SeparateurOu() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(Modifier.weight(1f))
        Text(
            text = stringResource(R.string.ou),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        HorizontalDivider(Modifier.weight(1f))
    }
}

// Compose n'a pas de bordure en pointillés toute faite : on la dessine
private fun Modifier.bordurePointillee(couleur: Color) = drawBehind {
    val tiret = 6.dp.toPx()
    drawRoundRect(
        color = couleur,
        cornerRadius = CornerRadius(20.dp.toPx()),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(tiret, tiret)),
        ),
    )
}

@Composable
private fun ChampTexte(titre: String, valeur: String, onChange: (String) -> Unit) {
    // Champ « rempli » de Material : fond gris, trait en bas, le titre monte dans le champ
    TextField(
        value = valeur,
        onValueChange = onChange,
        label = { Text(titre) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        // Le clavier commence par une majuscule
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        // Trait et titre en vert foncé quand le champ est sélectionné
        colors = TextFieldDefaults.colors(focusedIndicatorColor = VertFonce, focusedLabelColor = VertFonce),
    )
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
        val degrade = Brush.horizontalGradient(listOf(VertFonce, MaterialTheme.colorScheme.primaryContainer))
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
        Switch(
            checked = impermeable,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = VertFonce),
        )
    }
}

// Une petite icône et le message, en rouge
@Composable
private fun TexteErreur(texte: String) {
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
