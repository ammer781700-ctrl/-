package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.islamic.AdhkarCategory
import com.example.data.islamic.IslamicData
import com.example.data.local.UserPrefsState
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.OceanBright
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanPrimary
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class IslamicTab(val label: String, val icon: ImageVector) {
    TASBEEH("المسبحة", Icons.Rounded.Spa),
    ADHKAR("الأذكار", Icons.Rounded.MenuBook),
    PRAYER("المواقيت", Icons.Rounded.AccessTime),
    QIBLA("القبلة", Icons.Rounded.Explore),
    GEMS("جوامع الكلم", Icons.Rounded.AutoStories)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslamicToolsScreen(
    prefs: UserPrefsState,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onSelectTasbeehPhrase: (Int) -> Unit,
    onSelectTasbeehTarget: (Int) -> Unit,
    onSelectCity: (String) -> Unit,
    onSaveIslamicGem: (title: String, content: String, source: String) -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var activeTab by remember { mutableStateOf(IslamicTab.TASBEEH) }
    var activeAdhkarCategory by remember { mutableStateOf(AdhkarCategory.MORNING) }
    val adhkarProgress = remember { mutableStateMapOf<String, Int>() }

    val selectedCity = remember(prefs.selectedCityKey) { IslamicData.cityByKey(prefs.selectedCityKey) }
    val prayerTimes = remember(selectedCity) { IslamicData.calculatePrayerTimes(selectedCity) }
    val (hijriDate, gregorianDate) = remember { IslamicData.getFormattedDates() }
    val qiblaBearing = remember(selectedCity) {
        IslamicData.calculateQiblaBearing(selectedCity.latitude, selectedCity.longitude)
    }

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
                Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_islamic_banner),
                        contentDescription = "الأدوات الإسلامية",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(OceanDeep.copy(alpha = 0.85f), OceanDeep.copy(alpha = 0.35f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "الأدوات الإسلامية",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = hijriDate,
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldSoft
                        )
                        Text(
                            text = gregorianDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        // ---- SECTION SWITCHER ----
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IslamicTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        leadingIcon = {
                            Icon(tab.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("islamic_tab_${tab.name}")
                    )
                }
            }
        }

        when (activeTab) {
            // ================= TASBEEH =================
            IslamicTab.TASBEEH -> {
                item {
                    val safeIdx = prefs.tasbeehPhraseIndex.coerceIn(IslamicData.tasbeehPhrases.indices)
                    val currentPhrase = IslamicData.tasbeehPhrases[safeIdx]
                    val target = prefs.tasbeehTarget
                    val rawProgress = if (target > 0) (prefs.tasbeehCount % target).toFloat() / target else 0f
                    val displayProgress = if (target > 0 && prefs.tasbeehCount > 0 && prefs.tasbeehCount % target == 0) 1f else rawProgress
                    val animatedProgress by animateFloatAsState(
                        targetValue = displayProgress,
                        animationSpec = spring(stiffness = 260f),
                        label = "tasbeeh_progress"
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = currentPhrase,
                                fontFamily = AmiriFontFamily,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )

                            // Circular tactile Tasbeeh ring
                            Box(
                                modifier = Modifier
                                    .size(216.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onIncrementTasbeeh()
                                    }
                                    .testTag("tasbeeh_tap_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                val trackColor = MaterialTheme.colorScheme.primaryContainer
                                val arcStart = OceanPrimary
                                val arcEnd = OceanCyan
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 14.dp.toPx()
                                    val inset = strokeWidth / 2f + 6.dp.toPx()
                                    val diameter = size.minDimension - inset * 2f
                                    drawArc(
                                        color = trackColor,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = Size(diameter, diameter),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        brush = Brush.sweepGradient(listOf(arcStart, arcEnd, GoldAccent, arcStart)),
                                        startAngle = -90f,
                                        sweepAngle = if (target > 0) animatedProgress * 360f else 360f,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = Size(diameter, diameter),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${prefs.tasbeehCount}",
                                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (target > 0) "من $target • اضغط للتسبيح" else "اضغط للتسبيح",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "إجمالي اليوم: ${prefs.tasbeehDailyTotal}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                OutlinedButton(
                                    onClick = onResetTasbeeh,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp).testTag("tasbeeh_reset_button")
                                ) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تصفير")
                                }
                            }

                            // Target selector
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("الهدف:", style = MaterialTheme.typography.labelMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(33 to "33", 99 to "99", 100 to "100", 0 to "مفتوح").forEach { (value, label) ->
                                        FilterChip(
                                            selected = prefs.tasbeehTarget == value,
                                            onClick = { onSelectTasbeehTarget(value) },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }

                            // Phrase selector
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("اختر الذكر:", style = MaterialTheme.typography.labelMedium)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IslamicData.tasbeehPhrases.forEachIndexed { idx, phrase ->
                                        FilterChip(
                                            selected = safeIdx == idx,
                                            onClick = { onSelectTasbeehPhrase(idx) },
                                            label = { Text(phrase, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ================= ADHKAR =================
            IslamicTab.ADHKAR -> {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AdhkarCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = activeAdhkarCategory == cat,
                                onClick = { activeAdhkarCategory = cat },
                                label = { Text(cat.arTitle, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }

                val filteredAdhkar = IslamicData.adhkarList.filter { it.category == activeAdhkarCategory }
                items(filteredAdhkar, key = { it.id }) { dhikr ->
                    val current = adhkarProgress[dhikr.id] ?: 0
                    val done = current >= dhikr.targetCount
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (done) EmeraldSuccess.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = dhikr.text,
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 34.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dhikr.reference,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        copyToClipboard(context, activeAdhkarCategory.arTitle, dhikr.text)
                                        onCopied()
                                    }) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "نسخ", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = {
                                        onSaveIslamicGem(
                                            "ذكر — ${activeAdhkarCategory.arTitle}",
                                            "${dhikr.text}\n(${dhikr.reference})",
                                            dhikr.reference
                                        )
                                    }) {
                                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = "حفظ", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (done) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                adhkarProgress[dhikr.id] = if (done) 0 else current + 1
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (done) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                            Text(
                                                text = "$current / ${dhikr.targetCount}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ================= PRAYER TIMES =================
            IslamicTab.PRAYER -> {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("اختر المدينة (حساب فلكي محلي):", style = MaterialTheme.typography.titleSmall)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IslamicData.cities.forEach { city ->
                                    FilterChip(
                                        selected = city.key == selectedCity.key,
                                        onClick = { onSelectCity(city.key) },
                                        label = { Text(city.arName, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            val rows = listOf(
                                "الفجر" to prayerTimes.fajr,
                                "الشروق" to prayerTimes.sunrise,
                                "الظهر" to prayerTimes.dhuhr,
                                "العصر" to prayerTimes.asr,
                                "المغرب" to prayerTimes.maghrib,
                                "العشاء" to prayerTimes.isha
                            )
                            rows.forEach { (name, time) ->
                                val isNext = name == prayerTimes.nextPrayerName
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = if (isNext) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isNext) {
                                                Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primary) {
                                                    Text(
                                                        text = "القادمة",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = time,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "ملاحظة: المواقيت محسوبة فلكياً لمدينة ${selectedCity.arName} وقد تختلف دقيقة أو دقيقتين عن التقويم المحلي.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ================= QIBLA COMPASS =================
            IslamicTab.QIBLA -> {
                item {
                    QiblaCompassCard(
                        city = selectedCity,
                        qiblaBearing = qiblaBearing,
                        onSelectCity = onSelectCity
                    )
                }
            }

            // ================= WISDOM GEMS =================
            IslamicTab.GEMS -> {
                items(IslamicData.wisdomGems, key = { it.source }) { gem ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = gem.text,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = gem.source,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = gem.reflection,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                IconButton(onClick = {
                                    copyToClipboard(context, gem.source, "${gem.text}\n${gem.source}")
                                    onCopied()
                                }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "نسخ")
                                }
                                IconButton(onClick = {
                                    onSaveIslamicGem("فائدة — ${gem.source}", "${gem.text}\n\n${gem.reflection}", gem.source)
                                }) {
                                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = "حفظ", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QiblaCompassCard(
    city: com.example.data.islamic.IslamicCity,
    qiblaBearing: Double,
    onSelectCity: (String) -> Unit
) {
    val context = LocalContext.current
    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        hasSensor = rotationSensor != null
        val listener = object : SensorEventListener {
            private val rotMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    SensorManager.getOrientation(rotMatrix, orientation)
                    val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    deviceAzimuth = (deg + 360f) % 360f
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val needleAngle by animateFloatAsState(
        targetValue = (qiblaBearing.toFloat() - deviceAzimuth),
        animationSpec = spring(stiffness = 120f),
        label = "qibla_needle"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("بوصلة اتجاه القبلة", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "المدينة: ${city.arName}  •  زاوية القبلة: ${qiblaBearing.roundToInt()}° من الشمال",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IslamicData.cities.forEach { c ->
                    FilterChip(
                        selected = c.key == city.key,
                        onClick = { onSelectCity(c.key) },
                        label = { Text(c.arName, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringColor = MaterialTheme.colorScheme.outline
                val bgTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f - 10.dp.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawCircle(color = bgTint, radius = radius, center = center)
                    drawCircle(color = ringColor, radius = radius, center = center, style = Stroke(3.dp.toPx()))

                    // Degree ticks
                    for (deg in 0 until 360 step 15) {
                        val rad = Math.toRadians(deg.toDouble() - 90.0)
                        val inner = if (deg % 90 == 0) radius - 18.dp.toPx() else radius - 10.dp.toPx()
                        drawLine(
                            color = if (deg == 0) GoldAccent else ringColor,
                            start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
                            end = Offset(center.x + (radius * cos(rad)).toFloat(), center.y + (radius * sin(rad)).toFloat()),
                            strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Rotating Qibla Needle
                    rotate(degrees = needleAngle, pivot = center) {
                        drawLine(
                            brush = Brush.linearGradient(listOf(OceanBright, GoldAccent)),
                            start = center,
                            end = Offset(center.x, center.y - radius + 24.dp.toPx()),
                            strokeWidth = 6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = GoldAccent,
                            radius = 9.dp.toPx(),
                            center = Offset(center.x, center.y - radius + 24.dp.toPx())
                        )
                        drawLine(
                            color = ringColor.copy(alpha = 0.5f),
                            start = center,
                            end = Offset(center.x, center.y + radius * 0.45f),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    drawCircle(color = OceanDeep, radius = 9.dp.toPx(), center = center)
                    drawCircle(color = GoldSoft, radius = 4.dp.toPx(), center = center)
                }

                Text(
                    text = "ش",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp)
                )
            }

            Text(
                text = if (hasSensor) {
                    "البوصلة متصلة بحسّاس الدوران في جهازك. وجّه السهم الذهبي للأمام."
                } else {
                    "لا يوجد حسّاس بوصلة في هذا الجهاز؛ استخدم الزاوية ${qiblaBearing.roundToInt()}° شرق الشمال الجغرافي."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
