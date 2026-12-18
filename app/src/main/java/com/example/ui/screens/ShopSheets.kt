package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import com.example.data.ShopEntity
import com.example.ui.FormattingUtils
import com.example.ui.components.AssetPhotoDisplay
import com.example.ui.components.AssetPhotoPickerBox
import com.example.ui.theme.BrassSecondary
import com.example.ui.theme.DueCrimson
import com.example.ui.theme.EmeraldPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopEditorSheet(
    initialShop: ShopEntity?,
    onCopyPhoto: suspend (Uri) -> String?,
    onSave: (ShopEntity, String?) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tenantName by remember(initialShop) { mutableStateOf(initialShop?.tenantName ?: "") }
    var shopName by remember(initialShop) { mutableStateOf(initialShop?.shopName ?: "") }
    var phone by remember(initialShop) { mutableStateOf(initialShop?.phone ?: "") }
    var monthlyRentText by remember(initialShop) {
        mutableStateOf(initialShop?.let { FormattingUtils.formatEditableNumber(it.monthlyRent) } ?: "")
    }
    var dueText by remember(initialShop) {
        mutableStateOf(initialShop?.let { FormattingUtils.formatEditableNumber(it.dueAmount) } ?: "")
    }
    var advanceText by remember(initialShop) {
        mutableStateOf(initialShop?.let { FormattingUtils.formatEditableNumber(it.advanceAmount) } ?: "")
    }
    var photoPath by remember(initialShop) { mutableStateOf(initialShop?.photoPath) }
    var notes by remember(initialShop) { mutableStateOf(initialShop?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                    text = if (initialShop == null) "নতুন দোকান যোগ করুন" else "দোকানের তথ্য সম্পাদনা",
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
                placeholderRes = R.drawable.img_shop_placeholder,
                label = "দোকানের ছবি",
                onCopyPhoto = onCopyPhoto,
                onPhotoChanged = { newPath -> photoPath = newPath }
            )

            OutlinedTextField(
                value = tenantName,
                onValueChange = {
                    tenantName = it
                    errorMessage = null
                },
                label = { Text("ভাড়াটিয়া / দোকানীর নাম *") },
                placeholder = { Text("যেমন: করিম মিয়া") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_tenant_name_input")
            )

            OutlinedTextField(
                value = shopName,
                onValueChange = { shopName = it },
                label = { Text("দোকানের নাম / নম্বর") },
                placeholder = { Text("যেমন: দোকান-০১, বিসমিল্লাহ স্টোর") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("মোবাইল নম্বর (ঐচ্ছিক)") },
                placeholder = { Text("017XXXXXXXX") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_phone_input")
            )

            OutlinedTextField(
                value = monthlyRentText,
                onValueChange = {
                    monthlyRentText = it
                    errorMessage = null
                },
                label = { Text("প্রতি মাসে ভাড়া / বেতন (৳) *") },
                placeholder = { Text("যেমন: 8000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_rent_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = dueText,
                    onValueChange = {
                        dueText = it
                        errorMessage = null
                    },
                    label = { Text("বকেয়া (৳)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shop_due_input")
                )

                OutlinedTextField(
                    value = advanceText,
                    onValueChange = {
                        advanceText = it
                        errorMessage = null
                    },
                    label = { Text("অগ্রিম (৳)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shop_advance_input")
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("অতিরিক্ত তথ্য / মন্তব্য") },
                placeholder = { Text("ভাড়ার চুক্তি বা অন্যান্য নোট...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_notes_input")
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
                        val trimmedTenant = tenantName.trim()
                        val rent = monthlyRentText.trim().toDoubleOrNull()
                        val due = if (dueText.isBlank()) 0.0 else dueText.trim().toDoubleOrNull()
                        val advance = if (advanceText.isBlank()) 0.0 else advanceText.trim().toDoubleOrNull()

                        when {
                            trimmedTenant.isEmpty() -> {
                                errorMessage = "ভাড়াটিয়ার নাম লিখুন"
                            }
                            rent == null || rent < 0.0 -> {
                                errorMessage = "সঠিক মাসিক ভাড়ার পরিমাণ লিখুন"
                            }
                            due == null || due < 0.0 -> {
                                errorMessage = "বকেয়ার পরিমাণ সঠিক নয়"
                            }
                            advance == null || advance < 0.0 -> {
                                errorMessage = "অগ্রিমের পরিমাণ সঠিক নয়"
                            }
                            else -> {
                                val entity = ShopEntity(
                                    id = initialShop?.id ?: 0L,
                                    shopName = shopName.trim(),
                                    tenantName = trimmedTenant,
                                    phone = phone.trim(),
                                    monthlyRent = rent,
                                    dueAmount = due,
                                    advanceAmount = advance,
                                    photoPath = photoPath,
                                    notes = notes.trim(),
                                    createdAt = initialShop?.createdAt ?: System.currentTimeMillis()
                                )
                                onSave(entity, initialShop?.photoPath)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_shop_button")
                ) {
                    Text("সংরক্ষণ করুন")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopDetailSheet(
    shop: ShopEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddMonthlyDue: () -> Unit,
    onRecordPayment: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var paymentInput by remember(shop.id, shop.dueAmount) {
        mutableStateOf(
            if (shop.dueAmount > 0.0) FormattingUtils.formatEditableNumber(shop.dueAmount)
            else FormattingUtils.formatEditableNumber(shop.monthlyRent)
        )
    }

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
                photoPath = shop.photoPath,
                placeholderRes = R.drawable.img_shop_placeholder,
                contentDescription = "${shop.tenantName}-এর দোকানের ছবি",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = shop.tenantName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (shop.shopName.isNotBlank()) {
                    Text(
                        text = shop.shopName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (shop.phone.isNotBlank()) {
                    Text(
                        text = "মোবাইল: ${shop.phone}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Key Financials Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailStatTile(
                    label = "মাসিক ভাড়া",
                    value = FormattingUtils.formatTaka(shop.monthlyRent),
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                DetailStatTile(
                    label = "মোট বকেয়া",
                    value = FormattingUtils.formatTaka(shop.dueAmount),
                    accent = if (shop.dueAmount > 0.0) DueCrimson else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                DetailStatTile(
                    label = "অগ্রিম জমা",
                    value = FormattingUtils.formatTaka(shop.advanceAmount),
                    accent = BrassSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            if (shop.notes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "মন্তব্য",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = shop.notes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            HorizontalDivider()

            // Quick Ledger Adjustment
            Text(
                text = "দ্রুত হিসাব আপডেট",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            FilledTonalButton(
                onClick = onAddMonthlyDue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_monthly_due_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("মাসিক ভাড়া (${FormattingUtils.formatTaka(shop.monthlyRent)}) বকেয়ায় যোগ করুন")
            }

            if (shop.dueAmount > 0.0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = paymentInput,
                        onValueChange = { paymentInput = it },
                        label = { Text("আদায়কৃত টাকা (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val amount = paymentInput.trim().toDoubleOrNull()
                            if (amount != null && amount > 0.0) {
                                onRecordPayment(amount)
                            }
                        },
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("collect_due_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("আদায়")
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
                        .testTag("edit_shop_button")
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
                        .testTag("delete_shop_button")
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
            title = { Text("দোকান মুছে ফেলবেন?") },
            text = { Text("${shop.tenantName}-এর দোকানের সকল হিসাব স্থায়ীভাবে মুছে যাবে।") },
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
private fun DetailStatTile(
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
