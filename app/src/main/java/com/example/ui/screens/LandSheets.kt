package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LandEntity
import com.example.ui.FormattingUtils
import com.example.ui.components.AssetPhotoDisplay
import com.example.ui.components.AssetPhotoPickerBox
import com.example.ui.theme.BrassSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TealTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandEditorSheet(
    initialLand: LandEntity?,
    onCopyPhoto: suspend (Uri) -> String?,
    onSave: (LandEntity, String?) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(initialLand) { mutableStateOf(initialLand?.title ?: "") }
    var location by remember(initialLand) { mutableStateOf(initialLand?.location ?: "") }
    var lengthText by remember(initialLand) {
        mutableStateOf(initialLand?.let { FormattingUtils.formatEditableNumber(it.lengthFt) } ?: "")
    }
    var widthText by remember(initialLand) {
        mutableStateOf(initialLand?.let { FormattingUtils.formatEditableNumber(it.widthFt) } ?: "")
    }
    var priceText by remember(initialLand) {
        mutableStateOf(initialLand?.let { FormattingUtils.formatEditableNumber(it.purchasePrice) } ?: "")
    }
    var photoPath by remember(initialLand) { mutableStateOf(initialLand?.photoPath) }
    var notes by remember(initialLand) { mutableStateOf(initialLand?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val parsedLength = lengthText.trim().toDoubleOrNull() ?: 0.0
    val parsedWidth = widthText.trim().toDoubleOrNull() ?: 0.0
    val liveSqFt = (parsedLength * parsedWidth).coerceAtLeast(0.0)
    val liveShotangsho = liveSqFt / 435.6
    val liveKatha = liveSqFt / 720.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialLand == null) "নতুন জমিন যোগ করুন" else "জমিনের তথ্য সম্পাদনা",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "বন্ধ করুন"
                    )
                }
            }

            AssetPhotoPickerBox(
                photoPath = photoPath,
                placeholderRes = R.drawable.img_land_placeholder,
                label = "জমির ছবি",
                onCopyPhoto = onCopyPhoto,
                onPhotoChanged = { newPath -> photoPath = newPath }
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                label = { Text("জমির নাম / পরিচিতি *") },
                placeholder = { Text("যেমন: উত্তর পাড়ার ভিটা জমি") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("land_title_input")
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("অবস্থান / মৌজা / দাগ-খতিয়ান") },
                placeholder = { Text("যেমন: মৌজা-রামপুর, দাগ-২৪৫") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("land_location_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = lengthText,
                    onValueChange = {
                        lengthText = it
                        errorMessage = null
                    },
                    label = { Text("দৈর্ঘ্য (ফুট) *") },
                    placeholder = { Text("যেমন: 60") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("land_length_input")
                )

                OutlinedTextField(
                    value = widthText,
                    onValueChange = {
                        widthText = it
                        errorMessage = null
                    },
                    label = { Text("প্রস্থ (ফুট) *") },
                    placeholder = { Text("যেমন: 45") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("land_width_input")
                )
            }

            if (liveSqFt > 0.0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SquareFoot,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Column {
                            Text(
                                text = "স্বয়ংক্রিয় ক্ষেত্রফল হিসাব",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "${FormattingUtils.formatNumber(liveSqFt)} বর্গফুট • ${FormattingUtils.formatNumber(liveShotangsho)} শতাংশ • ${FormattingUtils.formatNumber(liveKatha)} কাঠা",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = priceText,
                onValueChange = {
                    priceText = it
                    errorMessage = null
                },
                label = { Text("কেনা দাম (৳) *") },
                placeholder = { Text("যেমন: 1500000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("land_price_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("বিস্তারিত বিবরণ / মন্তব্য") },
                placeholder = { Text("দলিল নম্বর, সীমানা বা অন্যান্য তথ্য...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("land_notes_input")
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("বাতিল")
                }

                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        val length = lengthText.trim().toDoubleOrNull()
                        val width = widthText.trim().toDoubleOrNull()
                        val price = priceText.trim().toDoubleOrNull()

                        when {
                            trimmedTitle.isEmpty() -> {
                                errorMessage = "জমির নাম বা পরিচিতি লিখুন"
                            }
                            length == null || length <= 0.0 -> {
                                errorMessage = "সঠিক দৈর্ঘ্য লিখুন"
                            }
                            width == null || width <= 0.0 -> {
                                errorMessage = "সঠিক প্রস্থ লিখুন"
                            }
                            price == null || price < 0.0 -> {
                                errorMessage = "সঠিক কেনা দাম লিখুন"
                            }
                            else -> {
                                val entity = LandEntity(
                                    id = initialLand?.id ?: 0L,
                                    title = trimmedTitle,
                                    location = location.trim(),
                                    lengthFt = length,
                                    widthFt = width,
                                    purchasePrice = price,
                                    photoPath = photoPath,
                                    notes = notes.trim(),
                                    createdAt = initialLand?.createdAt ?: System.currentTimeMillis()
                                )
                                onSave(entity, initialLand?.photoPath)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_land_button")
                ) {
                    Text("সংরক্ষণ করুন")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandDetailSheet(
    land: LandEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AssetPhotoDisplay(
                photoPath = land.photoPath,
                placeholderRes = R.drawable.img_land_placeholder,
                contentDescription = "${land.title}-এর ছবি",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = land.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (land.location.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = land.location,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Dimensions & Valuation Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LandStatTile(
                    label = "দৈর্ঘ্য",
                    value = "${FormattingUtils.formatNumber(land.lengthFt)} ফুট",
                    accent = TealTertiary,
                    modifier = Modifier.weight(1f)
                )
                LandStatTile(
                    label = "প্রস্থ",
                    value = "${FormattingUtils.formatNumber(land.widthFt)} ফুট",
                    accent = TealTertiary,
                    modifier = Modifier.weight(1f)
                )
                LandStatTile(
                    label = "কেনা দাম",
                    value = FormattingUtils.formatCompactTaka(land.purchasePrice),
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "পরিমাপের বিস্তারিত",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider()
                    LandDetailRow("মোট ক্ষেত্রফল", "${FormattingUtils.formatNumber(land.areaSqFt)} বর্গফুট")
                    LandDetailRow("শতাংশ / শতক", "${FormattingUtils.formatNumber(land.areaShotangsho)} শতাংশ")
                    LandDetailRow("কাঠা হিসাব", "${FormattingUtils.formatNumber(land.areaKatha)} কাঠা")
                    LandDetailRow("মোট ক্রয়মূল্য", FormattingUtils.formatTaka(land.purchasePrice), EmeraldPrimary)
                    if (land.pricePerShotangsho > 0.0) {
                        LandDetailRow(
                            "প্রতি শতাংশ মূল্য",
                            FormattingUtils.formatTaka(land.pricePerShotangsho),
                            BrassSecondary
                        )
                    }
                }
            }

            if (land.notes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "মন্তব্য / দাগ-খতিয়ান",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = land.notes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_land_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("সম্পাদনা")
                }

                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("delete_land_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("মুছুন")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("জমির তথ্য মুছে ফেলবেন?") },
            text = { Text("${land.title}-এর সকল তথ্য স্থায়ীভাবে মুছে যাবে।") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("মুছুন", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun LandStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun LandDetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
