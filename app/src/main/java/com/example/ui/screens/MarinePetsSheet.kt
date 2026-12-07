package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MarinePetEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizedLabel
import com.example.model.MarinePetCatalog
import com.example.model.MarinePetSpecies
import com.example.model.PetCareAction
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AeroLiquidMeter
import com.example.ui.components.AquaDropsBadge
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.components.MarinePetAvatar
import com.example.ui.theme.AeroCoral
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber

@Composable
fun MarinePetsContent(
    marinePets: List<MarinePetEntity>,
    progress: PlayerProgressEntity,
    onBuyPet: (MarinePetSpecies, String?) -> Unit,
    onCarePet: (Long, PetCareAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var pendingSpecies by remember { mutableStateOf<MarinePetSpecies?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.petShopTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        strings.petShopSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AquaDropsBadge(drops = progress.aquaDrops)
            }
        }

        if (marinePets.isNotEmpty()) {
            item {
                Text(strings.ownedPetsSectionTitle, style = MaterialTheme.typography.titleMedium)
            }

            items(marinePets, key = { "owned_pet_${it.id}" }) { pet ->
                val species = pet.species ?: MarinePetCatalog.species.first()
                AeroGlassCard(
                    accentGlow = species.accentColor,
                    cornerRadius = 26.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("owned_marine_pet_${pet.id}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MarinePetAvatar(
                                speciesId = pet.speciesId,
                                cleanliness = pet.cleanliness,
                                happiness = pet.happiness,
                                isSleeping = pet.isSleeping,
                                avatarSize = 86.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(pet.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(shape = CircleShape, color = species.primaryColor.copy(alpha = 0.2f)) {
                                        Text(
                                            "Nv.${pet.level}",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    species.localizedLabel(strings.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AeroLiquidMeter(strings.hunger, pet.hunger, AeroSolarAmber, Icons.Rounded.Restaurant, Modifier.weight(1f))
                                    AeroLiquidMeter(strings.hydration, pet.hydration, AeroCyan, Icons.Rounded.WaterDrop, Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AeroLiquidMeter(strings.cleanliness, pet.cleanliness, AeroCyanBright, Icons.Rounded.CleaningServices, Modifier.weight(1f))
                                    AeroLiquidMeter(strings.happiness, pet.happiness, AeroCoral, Icons.Rounded.Favorite, Modifier.weight(1f))
                                }
                            }
                        }

                        // 6 Care Action Pills for Marine Pet!
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PetMiniCarePill(strings.petCareFeed, Icons.Rounded.Restaurant, AeroSolarAmber, { onCarePet(pet.id, PetCareAction.FEED) }, Modifier.weight(1f))
                            PetMiniCarePill(strings.petCareHydrate, Icons.Rounded.WaterDrop, AeroCyan, { onCarePet(pet.id, PetCareAction.HYDRATE) }, Modifier.weight(1f))
                            PetMiniCarePill(strings.petCareWash, Icons.Rounded.CleaningServices, AeroCyanBright, { onCarePet(pet.id, PetCareAction.WASH) }, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PetMiniCarePill(strings.petCarePlay, Icons.Rounded.SportsEsports, AeroMint, { onCarePet(pet.id, PetCareAction.PLAY) }, Modifier.weight(1f))
                            PetMiniCarePill(strings.petCarePamper, Icons.Rounded.Favorite, AeroCoral, { onCarePet(pet.id, PetCareAction.PAMPER) }, Modifier.weight(1f))
                            PetMiniCarePill(strings.petCareNap, Icons.Rounded.Bedtime, Color(0xFF6C5CE7), { onCarePet(pet.id, PetCareAction.NAP) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        items(MarinePetCatalog.species, key = { it.id }) { species ->
            val canAfford = progress.aquaDrops >= species.cost
            AeroGlassCard(
                accentGlow = species.primaryColor,
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("adopt_species_${species.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MarinePetAvatar(
                        speciesId = species.id,
                        avatarSize = 90.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(species.localizedLabel(strings.language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(species.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        ExpressiveSpringButton(
                            text = "${strings.adoptPetButton} · ${species.cost}",
                            icon = Icons.Rounded.Pets,
                            onClick = { pendingSpecies = species },
                            containerColor = species.primaryColor,
                            enabled = canAfford,
                            hapticsEnabled = progress.hapticsEnabled,
                            testTag = "buy_species_${species.id}",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    pendingSpecies?.let { species ->
        var customName by remember(species.id) { mutableStateOf(species.defaultName) }
        AlertDialog(
            onDismissRequest = { pendingSpecies = null },
            title = { Text(species.localizedLabel(strings.language)) },
            text = {
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text(strings.nameLabel) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onBuyPet(species, customName)
                    pendingSpecies = null
                }) {
                    Text("${strings.adoptConfirm} (${species.cost} ${strings.dropsUnit})")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSpecies = null }) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}

@Composable
private fun PetMiniCarePill(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = tint.copy(alpha = 0.2f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
        modifier = modifier.height(42.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}
