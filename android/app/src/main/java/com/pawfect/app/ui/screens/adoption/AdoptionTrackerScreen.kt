package com.pawfect.app.ui.screens.adoption

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pawfect.app.data.model.AdoptionStatusResponseDto
import com.pawfect.app.ui.components.PawEmptyState
import com.pawfect.app.ui.components.PawErrorState
import com.pawfect.app.ui.components.PawSkeleton
import com.pawfect.app.ui.components.PawTag
import com.pawfect.app.ui.components.ShelterApprovalDetailsCard
import com.pawfect.app.ui.viewmodel.AdoptionTrackerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdoptionTrackerScreen(
    onBack: () -> Unit,
    onBrowsePets: () -> Unit,
    viewModel: AdoptionTrackerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedApplication by remember { mutableStateOf<AdoptionStatusResponseDto?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My adoptions", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    repeat(3) { PawSkeleton(Modifier.fillMaxWidth().height(104.dp)) }
                }
            }

            uiState.isEmpty -> {
                Box(Modifier.fillMaxSize().padding(paddingValues)) {
                    PawEmptyState(
                        title = "No adoptions yet",
                        message = "When you apply to adopt a companion, you can follow its approval and pickup details here.",
                        icon = Icons.Filled.Pets,
                        actionLabel = "Find a companion",
                        onAction = onBrowsePets,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            uiState.applications.isEmpty() && uiState.error != null -> {
                Box(Modifier.fillMaxSize().padding(paddingValues)) {
                    PawErrorState(
                        message = uiState.error ?: "Could not load your adoptions.",
                        onRetry = {
                            viewModel.clearError()
                            viewModel.load()
                        },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.applications, key = { it.applicationId }) { application ->
                        ApplicationCard(
                            application = application,
                            onClick = {
                                selectedApplication = application
                                viewModel.markApplicationNotificationsRead(application.applicationId)
                            }
                        )
                    }
                }
            }
        }
    }

    selectedApplication?.let { app ->
        AdoptionDetailDialog(
            application = app,
            onDismiss = { selectedApplication = null }
        )
    }
}

@Composable
private fun ApplicationCard(
    application: AdoptionStatusResponseDto,
    onClick: () -> Unit
) {
    val isApproved = application.stageStatus.equals("adopt", ignoreCase = true)
    Card(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(9.dp).size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        application.petName ?: "Companion",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Applied ${formatAppliedDate(application.submittedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StageBadge(application.stageStatus)
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val score = application.compatibilityScore
                if (score != null) {
                    PawTag("$score% match")
                }
                if (!application.shelterName.isNullOrBlank()) {
                    PawTag(application.shelterName)
                }
            }

            if (!application.shelterNote.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = application.shelterNote,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isApproved) {
                    "Tap for thank-you note, shelter address, hours & phone"
                } else {
                    "Tap to view status & shelter contact"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AdoptionDetailDialog(
    application: AdoptionStatusResponseDto,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = application.petName ?: "Companion",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                StageBadge(application.stageStatus)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShelterApprovalDetailsCard(application = application)

                if (!application.shelterNote.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Shelter note", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(application.shelterNote, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (application.stageHistory.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Progress timeline", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        application.stageHistory.forEach { entry ->
                            val label = stageDisplayName(entry.stage)
                            Text(
                                "• $label (${formatAppliedDate(entry.timestamp)})${entry.note?.let { " — $it" } ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

private fun stageDisplayName(stage: String): String = when (stage.lowercase()) {
    "apply" -> "Submitted"
    "review" -> "In review"
    "adopt" -> "Approved"
    "rejected" -> "Not selected"
    else -> stage.replaceFirstChar { it.uppercase() }
}

@Composable
private fun StageBadge(stage: String) {
    val label = stageDisplayName(stage)
    val container = when (stage.lowercase()) {
        "apply" -> MaterialTheme.colorScheme.secondaryContainer
        "review" -> MaterialTheme.colorScheme.tertiaryContainer
        "adopt" -> MaterialTheme.colorScheme.primaryContainer
        "rejected" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Surface(shape = MaterialTheme.shapes.small, color = container) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

/** Renders an ISO-8601 timestamp as a short, locale-safe date. */
private fun formatAppliedDate(raw: String): String {
    val datePart = raw.substringBefore('T')
    if (datePart.length == 10) return datePart
    return raw.take(10)
}
