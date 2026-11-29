package com.pawfect.app.ui.screens.petdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pawfect.app.ui.components.PawErrorState
import com.pawfect.app.ui.components.PawTag
import com.pawfect.app.ui.components.PetImage
import com.pawfect.app.ui.components.formatPetDistanceLabel
import com.pawfect.app.ui.theme.AccentCoral
import com.pawfect.app.ui.viewmodel.PetDetailViewModel

/**
 * Screen 5: Pet Detail Screen
 * [FROM MARKDOWN: Phase 5 - Screen 5]
 * Full-bleed pet photo, age/breed/gender header, descriptive bio, temperament chips, and "Start Adoption Chat" button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetDetailScreen(
    petId: String,
    onBack: () -> Unit,
    onStartAdoptionChat: () -> Unit,
    onViewCompatibility: () -> Unit,
    onApply: () -> Unit,
    viewModel: PetDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(petId) {
        viewModel.loadPet(petId)
    }

    val pet = uiState.pet
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        val message = uiState.error
        if (pet != null && message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (pet != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onViewCompatibility,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("My fit")
                        }

                        Button(
                            onClick = onApply,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Apply to adopt")
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (uiState.isLoading && pet == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (pet == null) {
            PawErrorState(
                message = uiState.error ?: "This pet could not be loaded.",
                onRetry = { viewModel.loadPet(petId) },
                modifier = Modifier.fillMaxSize().padding(paddingValues)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Full-bleed Pet Photo with Top Action Bar [FROM MARKDOWN: Screen 5]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    PetImage(
                        url = pet.photoUrl,
                        contentDescription = pet.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0x33000000),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    )

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }

                    IconButton(
                        onClick = { viewModel.toggleFavorite() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (uiState.isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (uiState.isFavorited) AccentCoral else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-28).dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(20.dp)
                ) {
                    // Age/Breed/Gender Header [FROM MARKDOWN: Screen 5]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = pet.name,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pet.breed} • ${pet.gender}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!pet.shelterName.isNullOrBlank()) {
                                val distInfo = formatPetDistanceLabel(pet)?.let { " · $it" }.orEmpty()
                                Text(
                                    text = "Listed by ${pet.shelterName}$distInfo",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                formatPetDistanceLabel(pet)?.let { distInfo ->
                                    Text(
                                        text = distInfo,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (pet.ageMonths >= 12) {
                                    "${pet.ageMonths / 12} yr ${pet.ageMonths % 12} mo"
                                } else {
                                    "${pet.ageMonths} months"
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Temperament Chips ("Active", "Family Friendly", "Good with Kids") [FROM MARKDOWN: Screen 5]
                    Text("Temperament", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pet.temperament.forEach { tag -> PawTag(tag) }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Descriptive Bio [FROM MARKDOWN: Screen 5]
                    Text("About ${pet.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pet.bioText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Exercise Needs & Habits
                    if (!pet.exerciseNeeds.isNullOrBlank()) {
                        Text("Exercise Routine", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pet.exerciseNeeds,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Care, Size & Lifestyle Details
                    val detailTags = buildList {
                        add("Size: ${pet.size.replaceFirstChar { it.uppercase() }}" + (pet.weightLbs?.let { " ($it lbs)" } ?: ""))
                        pet.ageGroup?.let { add("Stage: ${it.replace("_", " ").replaceFirstChar { c -> c.uppercase() }}") }
                        pet.groomingNeeds?.let { add("Grooming: ${it.replaceFirstChar { c -> c.uppercase() }}") }
                        pet.sheddingLevel?.let { add("Shedding: ${it.replaceFirstChar { c -> c.uppercase() }}") }
                        pet.noiseLevel?.let { add("Noise: ${it.replaceFirstChar { c -> c.uppercase() }}") }
                        pet.aloneTimeTolerance?.let { add("Alone time: ${it.replaceFirstChar { c -> c.uppercase() }}") }
                        pet.trainingLevel?.let { add("Training: ${it.replace("_", " ").replaceFirstChar { c -> c.uppercase() }}") }
                        pet.experienceLevelRequired?.let { add("Experience: ${it.replace("_", " ").replaceFirstChar { c -> c.uppercase() }}") }
                    }
                    if (detailTags.isNotEmpty()) {
                        Text("Care & Lifestyle Profile", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            detailTags.forEach { tag -> PawTag(tag) }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Quirks & Triggers
                    if (pet.quirks.isNotEmpty()) {
                        Text("Fun Quirks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        pet.quirks.forEach { quirk ->
                            Text("• $quirk", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (pet.triggers.isNotEmpty()) {
                        Text("Known Triggers / Sensitivities", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        pet.triggers.forEach { trigger ->
                            Text("• $trigger", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
