package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.islamic.IslamicData
import com.example.data.local.LibraryItemEntity
import com.example.data.local.UserPrefsState
import com.example.data.model.ItemCategory
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.LibraryItemCard
import com.example.ui.components.OceanStatCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.OceanBright
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanPrimary
import com.example.ui.theme.ThemeMode

@Composable
fun HomeScreen(
    prefs: UserPrefsState,
    recentItems: List<LibraryItemEntity>,
    totalCount: Int,
    fahmCount: Int,
    bayanCount: Int,
    onNavigateToFahm: () -> Unit,
    onNavigateToBayan: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToIslamic: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    onSaveInspiration: (title: String, content: String, source: String) -> Unit,
    onOpenLibraryItem: (LibraryItemEntity) -> Unit,
    onToggleFavorite: (LibraryItemEntity) -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val inspiration = remember { IslamicData.getDailyInspiration() }
    val (hijriDate, gregorianDate) = remember { IslamicData.getFormattedDates() }
    val isDark = prefs.themeMode == ThemeMode.DARK
    val city = remember(prefs.selectedCityKey) { IslamicData.cityByKey(prefs.selectedCityKey) }
    val prayerTimes = remember(city) { IslamicData.calculatePrayerTimes(city) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ---- HERO BRAND BANNER ----
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_hero_card"),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_ocean),
                        contentDescription = "خلفية وِجْهَة المحيطية",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    // Deep ocean gradient scrim ensuring crystal-clear Arabic text contrast
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        OceanDeep.copy(alpha = 0.72f),
                                        OceanDeep.copy(alpha = 0.86f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top bar inside Hero: Logo + Name + Quick Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_wijhah_logo),
                                    contentDescription = "شعار وِجْهَة",
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                )
                                Column {
                                    Text(
                                        text = "وِجْهَة | WIJHAH",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (prefs.userName.isNotBlank()) "أهلاً بك، ${prefs.userName}" else "رفيقك الإيماني والإنتاجي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(
                                    onClick = onToggleTheme,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .testTag("home_theme_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                        contentDescription = "تبديل المظهر",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                IconButton(
                                    onClick = onNavigateToSettings,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .testTag("home_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = "الملف الشخصي والإعدادات",
                                        tint = GoldSoft,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Slogan in calligraphic Amiri
                        Text(
                            text = "«إيمانٌ يرافقك، وخيرٌ يوجّهك.»",
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldSoft
                        )

                        // Date + Next Prayer pill row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hijriDate,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = gregorianDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, GoldSoft.copy(alpha = 0.45f)),
                                modifier = Modifier.clickable(onClick = onNavigateToIslamic)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "القادمة: ${prayerTimes.nextPrayerName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldSoft
                                    )
                                    Text(
                                        text = prayerTimes.nextPrayerTime,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- QUICK STATS STRIP ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OceanStatCard(
                        label = "ملفات فَهْم",
                        value = fahmCount.toString(),
                        icon = Icons.Rounded.MenuBook,
                        modifier = Modifier.weight(1f)
                    )
                    OceanStatCard(
                        label = "أعمال بَيَان",
                        value = bayanCount.toString(),
                        icon = Icons.Rounded.EditNote,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OceanStatCard(
                        label = "عناصر المكتبة",
                        value = totalCount.toString(),
                        icon = Icons.Rounded.Bookmarks,
                        modifier = Modifier.weight(1f)
                    )
                    OceanStatCard(
                        label = "تسبيحات اليوم",
                        value = prefs.tasbeehDailyTotal.toString(),
                        icon = Icons.Rounded.Spa,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ---- MAIN MODULES BENTO GRID ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "أقسام وِجْهَة",
                    subtitle = "أدوات ذكية لإنتاجيتك وإيمانك اليومي"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleBentoCard(
                        title = "فَهْم",
                        subtitle = "استيراد وتحليل المستندات",
                        icon = Icons.Rounded.MenuBook,
                        gradientColors = listOf(OceanDeep, OceanPrimary),
                        onClick = onNavigateToFahm,
                        testTag = "home_card_fahm",
                        modifier = Modifier.weight(1f)
                    )
                    ModuleBentoCard(
                        title = "بَيَان",
                        subtitle = "إنشاء المحتوى الإبداعي",
                        icon = Icons.Rounded.AutoAwesome,
                        gradientColors = listOf(OceanPrimary, OceanBright),
                        onClick = onNavigateToBayan,
                        testTag = "home_card_bayan",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleBentoCard(
                        title = "المكتبة",
                        subtitle = "حفظ وتنظيم النتائج",
                        icon = Icons.Rounded.Bookmarks,
                        gradientColors = listOf(Color(0xFF0E5A75), Color(0xFF1A849D)),
                        onClick = onNavigateToLibrary,
                        testTag = "home_card_library",
                        modifier = Modifier.weight(1f)
                    )
                    ModuleBentoCard(
                        title = "الأدوات الإسلامية",
                        subtitle = "أذكار، تسبيح، قبلة، مواقيت",
                        icon = Icons.Rounded.Mosque,
                        gradientColors = listOf(Color(0xFF0A4359), Color(0xFF126B82)),
                        onClick = onNavigateToIslamic,
                        testTag = "home_card_islamic",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ---- DAILY SPIRITUAL INSPIRATION CARD ----
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "إشراقة اليوم",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    copyToClipboard(context, "إشراقة اليوم", "${inspiration.text}\n${inspiration.source}")
                                    onCopied()
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.ContentCopy,
                                    contentDescription = "نسخ الإشراقة",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSaveInspiration(
                                        "إشراقة اليوم — ${inspiration.source}",
                                        "${inspiration.text}\n\n${inspiration.reflection}",
                                        inspiration.source
                                    )
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.BookmarkAdd,
                                    contentDescription = "حفظ في المكتبة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = inspiration.text,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = inspiration.source,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = inspiration.reflection,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---- RECENT ACTIVITIES ----
        item {
            SectionHeader(
                title = "الأنشطة الأخيرة",
                subtitle = if (recentItems.isEmpty()) "ستظهر هنا آخر أعمالك وتحليلاتك" else "اضغط على أي عنصر لفتحه أو تعديله",
                actionLabel = if (recentItems.isNotEmpty()) "عرض الكل" else null,
                onActionClick = onNavigateToLibrary
            )
        }

        if (recentItems.isEmpty()) {
            item {
                EmptyLibraryState(
                    title = "لا توجد أنشطة محفوظة بعد",
                    subtitle = "ابدأ بتحليل مستند عبر قسم «فَهْم» أو إنشاء نص جديد عبر قسم «بَيَان» ليظهر هنا.",
                    actionLabel = "جرّب قسم بَيَان",
                    onAction = onNavigateToBayan
                )
            }
        } else {
            items(recentItems, key = { it.id }) { item ->
                LibraryItemCard(
                    item = item,
                    onClick = { onOpenLibraryItem(item) },
                    onToggleFavorite = { onToggleFavorite(item) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ModuleBentoCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(132.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
