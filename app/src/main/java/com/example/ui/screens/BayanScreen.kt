package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.document.DocumentExtractor
import com.example.data.model.AiResultState
import com.example.data.model.BayanStyle
import com.example.data.model.BayanType
import com.example.ui.BayanFormState
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.OutputActionBar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.OceanBright
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanPrimary
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BayanScreen(
    form: BayanFormState,
    aiState: AiResultState,
    isLiveAiEnabled: Boolean,
    onTopicChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onTypeSelect: (BayanType) -> Unit,
    onStyleSelect: (BayanStyle) -> Unit,
    onWordCountChange: (Int) -> Unit,
    onGenerate: () -> Unit,
    onSaveOutput: (title: String, content: String, type: BayanType, style: BayanStyle) -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var editableDraft by remember { mutableStateOf("") }
    var draftTitle by remember { mutableStateOf("") }

    LaunchedEffect(aiState) {
        if (aiState is AiResultState.Success) {
            editableDraft = aiState.output.content
            draftTitle = aiState.output.title
        }
    }

    val topicSuggestions = remember {
        listOf(
            "أثر الذكر في طمأنينة القلب",
            "إتقان العمل بوصفه عبادة",
            "السكينة وإدارة الوقت",
            "قيمة الصبر واليقين"
        )
    }

    val wordPresets = remember { listOf(250, 500, 1000, 1500, 2000) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---- BANNER ----
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(138.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_bayan_banner),
                        contentDescription = "قسم بَيَان للكتابة الإبداعية",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(OceanDeep.copy(alpha = 0.88f), OceanDeep.copy(alpha = 0.35f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "بَيَان | استوديو الكتابة",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أنشئ الخواطر والمحاضرات والكلمات والمقالات حتى 2000 كلمة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldSoft
                        )
                    }
                }
            }
        }

        if (!isLiveAiEnabled) {
            item { AiFirebaseNoticeBanner(compact = true) }
        }

        // ---- COMPOSER FORM ----
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Topic
                    OutlinedTextField(
                        value = form.topic,
                        onValueChange = onTopicChange,
                        label = { Text("موضوع المحتوى") },
                        placeholder = { Text("مثال: أثر الامتنان والرضا في حياتنا اليومية") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bayan_topic_input")
                    )

                    // Quick suggestions
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        topicSuggestions.forEach { idea ->
                            SuggestionChip(
                                onClick = { onTopicChange(idea) },
                                label = { Text(idea, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    // Content Type
                    Text("نوع المحتوى", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BayanType.entries.forEach { type ->
                            val selected = form.selectedType == type
                            FilterChip(
                                selected = selected,
                                onClick = { onTypeSelect(type) },
                                label = { Text(type.arLabel, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("bayan_type_${type.name}")
                            )
                        }
                    }

                    // Writing Style
                    Text("الأسلوب الأدبي", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BayanStyle.entries.forEach { style ->
                            val selected = form.selectedStyle == style
                            FilterChip(
                                selected = selected,
                                onClick = { onStyleSelect(style) },
                                label = { Text(style.arLabel, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier.testTag("bayan_style_${style.name}")
                            )
                        }
                    }

                    // Word Count Slider (max 2000!)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("عدد الكلمات المطلوب", style = MaterialTheme.typography.titleSmall)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${form.targetWords} / 2000 كلمة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Slider(
                            value = form.targetWords.toFloat(),
                            onValueChange = { value ->
                                val stepped = ((value / 50f).roundToInt() * 50).coerceIn(100, 2000)
                                onWordCountChange(stepped)
                            },
                            valueRange = 100f..2000f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("bayan_word_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            wordPresets.forEach { preset ->
                                FilterChip(
                                    selected = form.targetWords == preset,
                                    onClick = { onWordCountChange(preset) },
                                    label = { Text("$preset", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = form.notes,
                        onValueChange = onNotesChange,
                        label = { Text("توجيهات أو محاور إضافية (اختياري)") },
                        placeholder = { Text("مثال: الاستشهاد بآية قرآنية، التركيز على الشباب…") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = onGenerate,
                        enabled = aiState !is AiResultState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("bayan_generate_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(OceanDeep, OceanPrimary, OceanBright))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (aiState is AiResultState.Loading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("جارٍ صياغة النص…", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldSoft)
                                    Spacer(Modifier.width(8.dp))
                                    Text("إنشاء المحتوى الآن", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- OUTPUT & EDITOR ----
        item {
            AnimatedVisibility(visible = aiState is AiResultState.Error || aiState is AiResultState.Success) {
                when (aiState) {
                    is AiResultState.Error -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    is AiResultState.Success -> {
                        val draftWords = remember(editableDraft) { DocumentExtractor.countWords(editableDraft) }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bayan_output_card"),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, OceanPrimary.copy(alpha = 0.45f)),
                            tonalElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "النص المُنشأ (قابل للتعديل)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "$draftWords كلمة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = draftTitle,
                                    onValueChange = { draftTitle = it },
                                    label = { Text("عنوان العمل") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = editableDraft,
                                    onValueChange = { editableDraft = it },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmiriFontFamily),
                                    minLines = 8,
                                    maxLines = 18,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutputActionBar(
                                    onCopy = {
                                        copyToClipboard(context, draftTitle, editableDraft)
                                        onCopied()
                                    },
                                    onShare = {
                                        shareText(context, draftTitle, editableDraft)
                                    },
                                    onSave = {
                                        onSaveOutput(
                                            draftTitle,
                                            editableDraft,
                                            form.selectedType,
                                            form.selectedStyle
                                        )
                                    }
                                )
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
