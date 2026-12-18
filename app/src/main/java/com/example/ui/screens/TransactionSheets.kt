package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.FormattingUtils
import com.example.ui.TransactionFilter
import com.example.ui.theme.DueCrimson
import com.example.ui.theme.DueCrimsonContainer
import com.example.ui.theme.PaidEmerald
import com.example.ui.theme.PaidEmeraldContainer

private val incomeCategories = listOf(
    "দোকান ভাড়া",
    "জমির ফসল/আয়",
    "ব্যবসায়িক আয়",
    "অন্যান্য আয়"
)

private val expenseCategories = listOf(
    "মেরামত ও রক্ষণাবেক্ষণ",
    "জমির খাজনা/কর",
    "বিদ্যুৎ ও পানি বিল",
    "বাজার/পারিবারিক খরচ",
    "অন্যান্য ব্যয়"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    initialTransaction: TransactionEntity?,
    defaultType: TransactionType,
    onSave: (TransactionEntity) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)?,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember(initialTransaction, defaultType) {
        mutableStateOf(
            if (initialTransaction != null) {
                if (initialTransaction.isIncome) TransactionType.INCOME else TransactionType.EXPENSE
            } else {
                defaultType
            }
        )
    }
    var title by remember(initialTransaction) { mutableStateOf(initialTransaction?.title ?: "") }
    var category by remember(initialTransaction, defaultType) {
        mutableStateOf(
            initialTransaction?.category?.takeIf { it.isNotBlank() }
                ?: if (defaultType == TransactionType.INCOME) incomeCategories.first() else expenseCategories.first()
        )
    }
    var amountText by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.let { FormattingUtils.formatEditableNumber(it.amount) } ?: "")
    }
    var notes by remember(initialTransaction) { mutableStateOf(initialTransaction?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val availableCategories = if (selectedType == TransactionType.INCOME) incomeCategories else expenseCategories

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
                    text = if (initialTransaction == null) "নতুন আয় / ব্যয় হিসাব" else "লেনদেন সম্পাদনা",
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

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedType == TransactionType.INCOME,
                    onClick = {
                        selectedType = TransactionType.INCOME
                        if (category !in incomeCategories) category = incomeCategories.first()
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tx_type_income")
                ) {
                    Text("আয় (জমা)")
                }
                SegmentedButton(
                    selected = selectedType == TransactionType.EXPENSE,
                    onClick = {
                        selectedType = TransactionType.EXPENSE
                        if (category !in expenseCategories) category = expenseCategories.first()
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tx_type_expense")
                ) {
                    Text("ব্যয় (খরচ)")
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                label = { Text("বিবরণ / খাতের নাম *") },
                placeholder = {
                    Text(
                        if (selectedType == TransactionType.INCOME) "যেমন: দোকান নং ২ ভাড়া"
                        else "যেমন: দোকানের শাটার মেরামত"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_title_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text("টাকার পরিমাণ (৳) *") },
                placeholder = { Text("যেমন: 5000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ধরন / ক্যাটাগরি",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("নোট / মন্তব্য (ঐচ্ছিক)") },
                placeholder = { Text("অতিরিক্ত কোনো তথ্য থাকলে লিখুন...") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_notes_input")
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
                if (initialTransaction != null && onDelete != null) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("delete_tx_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "মুছুন",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("বাতিল")
                    }
                }

                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        val amount = amountText.trim().toDoubleOrNull()
                        when {
                            trimmedTitle.isEmpty() -> {
                                errorMessage = "বিবরণ বা খাতের নাম লিখুন"
                            }
                            amount == null || amount <= 0.0 -> {
                                errorMessage = "সঠিক টাকার পরিমাণ লিখুন"
                            }
                            else -> {
                                onSave(
                                    TransactionEntity(
                                        id = initialTransaction?.id ?: 0L,
                                        type = selectedType.name,
                                        title = trimmedTitle,
                                        category = category,
                                        amount = amount,
                                        notes = notes.trim(),
                                        timestamp = initialTransaction?.timestamp ?: System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.6f)
                        .height(50.dp)
                        .testTag("save_tx_button")
                ) {
                    Text("সংরক্ষণ করুন")
                }
            }
        }
    }

    if (showDeleteConfirm && initialTransaction != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("হিসাবটি মুছে ফেলবেন?") },
            text = { Text("${initialTransaction.title} লেনদেনটি স্থায়ীভাবে মুছে যাবে।") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(initialTransaction)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllTransactionsSheet(
    transactions: List<TransactionEntity>,
    filter: TransactionFilter,
    onFilterChange: (TransactionFilter) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সকল আয়-ব্যয়ের তালিকা",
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == TransactionFilter.ALL,
                    onClick = { onFilterChange(TransactionFilter.ALL) },
                    label = { Text("সব") }
                )
                FilterChip(
                    selected = filter == TransactionFilter.INCOME,
                    onClick = { onFilterChange(TransactionFilter.INCOME) },
                    label = { Text("আয়") }
                )
                FilterChip(
                    selected = filter == TransactionFilter.EXPENSE,
                    onClick = { onFilterChange(TransactionFilter.EXPENSE) },
                    label = { Text("ব্যয়") }
                )
            }

            if (transactions.isEmpty()) {
                Text(
                    text = "কোনো লেনদেন পাওয়া যায়নি।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionListItem(
                            transaction = tx,
                            onClick = { onTransactionClick(tx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionListItem(
    transaction: TransactionEntity,
    onClick: () -> Unit
) {
    val isIncome = transaction.isIncome
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_item_${transaction.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isIncome) PaidEmeraldContainer else DueCrimsonContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIncome) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                    contentDescription = if (isIncome) "আয়" else "ব্যয়",
                    tint = if (isIncome) PaidEmerald else DueCrimson,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        if (transaction.category.isNotBlank()) {
                            append(transaction.category)
                            append(" • ")
                        }
                        append(FormattingUtils.formatDate(transaction.timestamp))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = (if (isIncome) "+ " else "- ") + FormattingUtils.formatTaka(transaction.amount),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (isIncome) PaidEmerald else DueCrimson
            )
        }
    }
}
