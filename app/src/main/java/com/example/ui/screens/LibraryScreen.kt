package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LibraryItemEntity
import com.example.data.model.ItemCategory
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.LibraryItemCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryLabel
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.GoldAccent

private enum class LibraryFilter(val label: String) {
    ALL("الكل"),
    FAHM("فَهْم"),
    BAYAN("بَيَان"),
    ISLAMIC("إسلاميات"),
    NOTE("ملاحظات"),
    FAVORITES("المفضلة")
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    items: List<LibraryItemEntity>,
    onAddManualItem: (title: String, content: String, category: ItemCategory, tags: String) -> Unit,
    onUpdateItem: (LibraryItemEntity) -> Unit,
    onToggleFavorite: (LibraryItemEntity) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onCopied: () -> Unit,
    externalSelectedItem: LibraryItemEntity? = null,
    onClearExternalSelection: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LibraryFilter.ALL) }
    var showAddDialog by remember { mutableStateOf(false) }
    var activeItem by remember { mutableStateOf<LibraryItemEntity?>(null) }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    val itemToInspect = activeItem ?: externalSelectedItem

    val filteredItems = remember(items, searchQuery, selectedFilter) {
        items.filter { item ->
            val matchesFilter = when (selectedFilter) {
                LibraryFilter.ALL -> true
                LibraryFilter.FAHM -> item.category == ItemCategory.FAHM.name
                LibraryFilter.BAYAN -> item.category == ItemCategory.BAYAN.name
                LibraryFilter.ISLAMIC -> item.category == ItemCategory.ISLAMIC.name
                LibraryFilter.NOTE -> item.category == ItemCategory.NOTE.name
                LibraryFilter.FAVORITES -> item.isFavorite
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.content.contains(q, ignoreCase = true) ||
                item.tags.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("library_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "إضافة ملاحظة أو فائدة")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "المكتبة",
                    subtitle = "${filteredItems.size} من أصل ${items.size} عنصر محفوظ محلياً"
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث في العناوين أو المحتوى أو الوسوم…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "بحث") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input")
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LibraryFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("library_filter_${filter.name}")
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    EmptyLibraryState(
                        title = if (items.isEmpty()) "مكتبتك فارغة حالياً" else "لا توجد نتائج مطابقة",
                        subtitle = if (items.isEmpty()) {
                            "احفظ تحليلات «فَهْم» أو أعمال «بَيَان» أو أضف ملاحظاتك وفوائدك الإيمانية لتعود إليها في أي وقت."
                        } else {
                            "جرّب تغيير كلمة البحث أو اختيار تصنيف آخر."
                        },
                        actionLabel = "إضافة ملاحظة جديدة",
                        onAction = { showAddDialog = true }
                    )
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    LibraryItemCard(
                        item = item,
                        onClick = { activeItem = item },
                        onToggleFavorite = { onToggleFavorite(item) }
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // ---- ADD MANUAL ITEM DIALOG ----
    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var tags by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(ItemCategory.NOTE) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة عنصر جديد للمكتبة") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(ItemCategory.NOTE, ItemCategory.ISLAMIC, ItemCategory.BAYAN).forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.arLabel, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("العنوان") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_item_title")
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("المحتوى") },
                        minLines = 4,
                        maxLines = 8,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_item_content")
                    )
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("وسوم (مفصولة بفاصلة)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (content.isNotBlank()) {
                            onAddManualItem(title, content, category, tags)
                            showAddDialog = false
                        }
                    },
                    enabled = content.isNotBlank(),
                    modifier = Modifier.testTag("confirm_add_item_button")
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // ---- ITEM DETAIL / EDIT SHEET ----
    if (itemToInspect != null) {
        val liveItem = items.firstOrNull { it.id == itemToInspect.id } ?: itemToInspect
        var editing by remember(liveItem.id) { mutableStateOf(false) }
        var editTitle by remember(liveItem.id) { mutableStateOf(liveItem.title) }
        var editContent by remember(liveItem.id) { mutableStateOf(liveItem.content) }
        var editTags by remember(liveItem.id) { mutableStateOf(liveItem.tags) }

        ModalBottomSheet(
            onDismissRequest = {
                activeItem = null
                onClearExternalSelection()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = liveItem.subType.ifBlank { categoryLabel(liveItem.category) },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Row {
                        IconButton(onClick = { onToggleFavorite(liveItem) }) {
                            Icon(
                                imageVector = if (liveItem.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                contentDescription = "مفضلة",
                                tint = if (liveItem.isFavorite) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editing = !editing }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "تعديل",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { pendingDeleteId = liveItem.id }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                if (editing) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("العنوان") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editContent,
                        onValueChange = { editContent = it },
                        label = { Text("المحتوى") },
                        minLines = 6,
                        maxLines = 14,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTags,
                        onValueChange = { editTags = it },
                        label = { Text("الوسوم") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdateItem(
                                liveItem.copy(
                                    title = editTitle.trim().ifBlank { liveItem.title },
                                    content = editContent.trim(),
                                    tags = editTags.trim()
                                )
                            )
                            editing = false
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("حفظ التعديلات")
                    }
                } else {
                    Text(
                        text = liveItem.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${liveItem.wordCount} كلمة" + if (liveItem.sourceName.isNotBlank()) " • المصدر: ${liveItem.sourceName}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = liveItem.content,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, liveItem.title, liveItem.content)
                                onCopied()
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("نسخ")
                        }
                        Button(
                            onClick = { shareText(context, liveItem.title, liveItem.content) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مشاركة")
                        }
                    }
                }
            }
        }
    }

    // ---- DELETE CONFIRMATION ----
    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("حذف العنصر") },
            text = { Text("هل أنت متأكد من حذف هذا العنصر من المكتبة نهائياً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem(pendingDeleteId!!)
                        pendingDeleteId = null
                        activeItem = null
                        onClearExternalSelection()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) { Text("إلغاء") }
            }
        )
    }
}
