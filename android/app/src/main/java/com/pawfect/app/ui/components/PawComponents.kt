package com.pawfect.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import com.pawfect.app.data.model.AdoptionStatusResponseDto
import com.pawfect.app.data.model.PetDto
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pawfect.app.BuildConfig

/**
 * PawFect's brand mark: a soft paw printed in the current accent.
 * Drawn in canvas so it scales crisply everywhere without an asset.
 */
@Composable
fun PawLogo(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.46f),
            size = Size(w * 0.60f, h * 0.44f)
        )
        val radius = w * 0.105f
        drawCircle(tint, radius, Offset(w * 0.24f, h * 0.33f))
        drawCircle(tint, radius, Offset(w * 0.41f, h * 0.20f))
        drawCircle(tint, radius, Offset(w * 0.59f, h * 0.20f))
        drawCircle(tint, radius, Offset(w * 0.76f, h * 0.33f))
    }
}

/** A pet photo that always renders something warm, even if the URL is missing or fails. */
@Composable
fun PetImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val fullUrl = remember(url) {
        val sanitized = when {
            url.isNullOrBlank() -> null
            url.contains("photo-1513360309081-38a60b9d997c") -> "https://images.unsplash.com/photo-1533743983669-94fa5c4338ec"
            url.contains("photo-1529429617124-95b104e86bcd") -> "https://images.unsplash.com/photo-1587300003388-59208cc962cb"
            else -> url
        }

        if (sanitized == null) null
        else if (sanitized.startsWith("http://") || sanitized.startsWith("https://")) {
            if (sanitized.contains("unsplash.com") && !sanitized.contains("w=")) {
                val sep = if (sanitized.contains("?")) "&" else "?"
                "$sanitized${sep}auto=format&fit=crop&w=800&q=80"
            } else {
                sanitized
            }
        } else {
            val base = BuildConfig.API_BASE_URL.removeSuffix("api/v1/").removeSuffix("/")
            val path = if (sanitized.startsWith("/")) sanitized else "/$sanitized"
            "$base$path"
        }
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.secondaryContainer
                )
            )
        )
    ) {
        PawLogo(
            modifier = Modifier
                .align(Alignment.Center)
                .size(36.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
        )
        if (!fullUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(fullUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun PawSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
fun PawTag(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.small, color = container) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PawEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.Pets,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(18.dp)
                    .size(28.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            Button(onClick = onAction, shape = MaterialTheme.shapes.medium) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun PawErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    PawEmptyState(
        title = "Something went wrong",
        message = message,
        modifier = modifier,
        icon = Icons.Filled.Warning,
        actionLabel = "Try again",
        onAction = onRetry
    )
}

/** Pulsing placeholder used while content loads, instead of a bare spinner. */
@Composable
fun PawSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "skeletonAlpha"
    )
    Box(
        modifier = modifier.background(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha),
            shape = shape
        )
    )
}

/** Shared read-only district dropdown used across adopter & shelter forms. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistrictDropdownField(
    selectedDistrict: String,
    districts: List<String>,
    onDistrictSelected: (String) -> Unit,
    label: String = "Nearest District",
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedDistrict,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Select district") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            districts.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onDistrictSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Formats a pet's shelter district and distance into a compact display label. */
fun formatPetDistanceLabel(pet: PetDto): String? {
    val place = pet.shelterDistrict?.takeIf { it.isNotBlank() }
        ?: pet.shelterCity?.takeIf { it.isNotBlank() }
    val km = pet.distanceKm
    return when {
        km != null && km < 1.0 -> if (place != null) "$place · Same district" else "Same district"
        km != null -> if (place != null) "$place · ~${km.roundToInt()} km away" else "~${km.roundToInt()} km away"
        else -> place
    }
}

private val TIME_TOKEN_REGEX = Regex("""\b(\d{1,2}):(\d{2})\s*(AM|PM)\b""", RegexOption.IGNORE_CASE)

private fun parseOperatingHoursPair(raw: String): Pair<Pair<Int, Int>?, Pair<Int, Int>?> {
    val matches = TIME_TOKEN_REGEX.findAll(raw).toList()
    if (matches.size < 2) return null to null
    fun to24(m: MatchResult): Pair<Int, Int> {
        val h12 = m.groupValues[1].toIntOrNull()?.coerceIn(1, 12) ?: 9
        val min = m.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: 0
        val isPm = m.groupValues[3].equals("PM", ignoreCase = true)
        val h24 = when {
            isPm && h12 != 12 -> h12 + 12
            !isPm && h12 == 12 -> 0
            else -> h12
        }
        return h24 to min
    }
    return to24(matches[0]) to to24(matches[1])
}

private fun formatTime12h(hour24: Int, minute: Int): String {
    val amPm = if (hour24 >= 12) "PM" else "AM"
    val h12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%02d:%02d %s", h12, minute, amPm)
}

/**
 * Structured Material 3 TimePicker range selector for shelter operating hours.
 * Replaces free-text entry and emits `"hh:mm AM - hh:mm PM"`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperatingHoursTimeRangePicker(
    operatingHours: String,
    onOperatingHoursChange: (String) -> Unit,
    label: String = "Operating Hours *",
    modifier: Modifier = Modifier
) {
    val (parsedOpen, parsedClose) = remember(operatingHours) { parseOperatingHoursPair(operatingHours) }
    var openTime by remember(operatingHours) { mutableStateOf(parsedOpen) }
    var closeTime by remember(operatingHours) { mutableStateOf(parsedClose) }
    var pickingOpening by remember { mutableStateOf<Boolean?>(null) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimeSlotChip(
                caption = "Opens",
                timeText = openTime?.let { formatTime12h(it.first, it.second) } ?: "Select time",
                isSelected = openTime != null,
                onClick = { pickingOpening = true },
                modifier = Modifier.weight(1f)
            )
            TimeSlotChip(
                caption = "Closes",
                timeText = closeTime?.let { formatTime12h(it.first, it.second) } ?: "Select time",
                isSelected = closeTime != null,
                onClick = { pickingOpening = false },
                modifier = Modifier.weight(1f)
            )
        }
        if (openTime != null && closeTime != null) {
            Text(
                text = "Hours: ${formatTime12h(openTime!!.first, openTime!!.second)} - ${formatTime12h(closeTime!!.first, closeTime!!.second)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        } else if (operatingHours.isNotBlank()) {
            Text(
                text = "Current: $operatingHours (tap Opens & Closes to update)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    val isOpening = pickingOpening
    if (isOpening != null) {
        val initial = if (isOpening) (openTime ?: (9 to 0)) else (closeTime ?: (18 to 0))
        val pickerState = rememberTimePickerState(
            initialHour = initial.first,
            initialMinute = initial.second,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { pickingOpening = null },
            title = { Text(if (isOpening) "Select Opening Time" else "Select Closing Time") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                Button(onClick = {
                    val chosen = pickerState.hour to pickerState.minute
                    val nextOpen = if (isOpening) chosen else openTime
                    val nextClose = if (isOpening) closeTime else chosen
                    openTime = nextOpen
                    closeTime = nextClose
                    if (nextOpen != null && nextClose != null) {
                        onOperatingHoursChange(
                            "${formatTime12h(nextOpen.first, nextOpen.second)} - ${formatTime12h(nextClose.first, nextClose.second)}"
                        )
                    }
                    pickingOpening = null
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingOpening = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TimeSlotChip(
    caption: String,
    timeText: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Displays shelter pickup details (location + maps directions, operating hours,
 * phone call action) and a thank-you message when an adoption is approved.
 */
@Composable
fun ShelterApprovalDetailsCard(
    application: AdoptionStatusResponseDto,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val petName = application.petName ?: "your companion"
    val isApproved = application.stageStatus.equals("adopt", ignoreCase = true)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isApproved) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Thank you for adopting $petName!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = application.thankYouMessage
                                ?: "We are thrilled that $petName has found a loving forever home with you.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        val locationLine = listOfNotNull(
            application.shelterAddress?.takeIf { it.isNotBlank() },
            application.shelterDistrict?.takeIf { it.isNotBlank() }
        ).joinToString(", ")

        if (!application.shelterName.isNullOrBlank() || locationLine.isNotBlank() ||
            !application.shelterOperatingHours.isNullOrBlank() || !application.shelterPhone.isNullOrBlank()
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = application.shelterName ?: "Adoption Center Details",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    if (locationLine.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = locationLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    application.shelterOperatingHours?.takeIf { it.isNotBlank() }?.let { hours ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Hours: $hours",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    application.shelterPhone?.takeIf { it.isNotBlank() }?.let { phone ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Phone: $phone",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (locationLine.isNotBlank() ||
                            (application.shelterLatitude != null && application.shelterLongitude != null)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val query = Uri.encode(
                                        listOfNotNull(application.shelterName, locationLine.takeIf { it.isNotBlank() })
                                            .joinToString(", ")
                                    )
                                    val geoUri = if (application.shelterLatitude != null && application.shelterLongitude != null) {
                                        Uri.parse("geo:${application.shelterLatitude},${application.shelterLongitude}?q=$query")
                                    } else {
                                        Uri.parse("geo:0,0?q=$query")
                                    }
                                    val opened = runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                    }.isSuccess
                                    if (!opened) {
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
                                                )
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Directions")
                            }
                        }

                        application.shelterPhone?.takeIf { it.isNotBlank() }?.let { phone ->
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Call Shelter")
                            }
                        }
                    }
                }
            }
        }
    }
}
