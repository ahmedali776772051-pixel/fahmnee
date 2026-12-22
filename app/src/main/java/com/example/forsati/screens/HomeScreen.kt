package com.example.forsati.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SavedSearch
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forsati.components.CategoryCardGrid
import com.example.forsati.components.DemoChip
import com.example.forsati.components.DemoNoticeBanner
import com.example.forsati.components.ForsatiBrandLogo
import com.example.forsati.components.OpportunityCard
import com.example.forsati.components.SectionHeader
import com.example.forsati.services.DemoOpportunityRepository
import com.example.forsati.state.ForsatiUiState
import com.example.forsati.theme.ForsatiTheme
import com.example.forsati.theme.JetBrainsMonoFontFamily
import com.example.forsati.theme.Navy900
import com.example.forsati.theme.Turquoise400
import com.example.forsati.theme.Turquoise500
import com.example.forsati.types.OpportunityCategory

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: ForsatiUiState,
    onStartSearch: (String) -> Unit,
    onCategorySelected: (OpportunityCategory) -> Unit,
    onOpenOpportunity: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenAgent: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenCvAssistant: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ext = ForsatiTheme.colors
    var searchText by remember { mutableStateOf("") }
    val categoryCounts = remember(uiState.opportunities) {
        OpportunityCategory.entries.associateWith { cat ->
            uiState.opportunities.count { it.category == cat }
        }
    }
    val latestOpportunities = remember(uiState.opportunities) {
        uiState.opportunities.take(4)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Header Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(ext.heroStart, ext.heroEnd)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top bar with logo and quick utility actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ForsatiBrandLogo(lightOnDark = true, iconSize = 36.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onOpenCvAssistant,
                                modifier = Modifier.testTag("home_cv_shortcut")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = "مساعد السيرة الذاتية",
                                    tint = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("home_profile_shortcut")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "الملف الشخصي",
                                    tint = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("home_settings_shortcut")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "الإعدادات",
                                    tint = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }

                    // Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Turquoise400,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "المرحلة الأولى • واجهات عصرية وبيانات تجريبية DEMO",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }

                    // Headline
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "اكتشف فرصتك القادمة بذكاء ووضوح",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Text(
                            text = "منصة عربية موحدة للبحث عن المنح الدراسية، الوظائف، فرص التدريب، والعمل عن بُعد مع أدوات تنظيم ومتابعة احترافية.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }

                    // Large Search Box + Start Search Button
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_search_input"),
                                placeholder = {
                                    Text(
                                        text = "ابحث عن منحة، وظيفة مطور، تدريب، أو عمل عن بُعد…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF64748B)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = "بحث",
                                        tint = Navy900
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = { onStartSearch(searchText) }
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC),
                                    focusedBorderColor = Turquoise500,
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedTextColor = Navy900,
                                    unfocusedTextColor = Navy900
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onStartSearch(searchText) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_start_search_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Turquoise500,
                                        contentColor = Navy900
                                    )
                                ) {
                                    Text(
                                        text = "ابدأ البحث",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("home_try_agent_button")
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onOpenAgent),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Navy900
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = Turquoise400,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "الوكيل AI",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Example search chips
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "أمثلة سريعة لطلبات البحث:",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DemoOpportunityRepository.searchSuggestions.take(4).forEachIndexed { idx, suggestion ->
                                Surface(
                                    modifier = Modifier
                                        .testTag("home_suggestion_$idx")
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            searchText = suggestion
                                            onStartSearch(suggestion)
                                        },
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Demo Transparency Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                DemoNoticeBanner(
                    text = "تنويه شفافية: جميع الفرص والنتائج المعروضة هنا هي بيانات تجريبية محلية (DEMO) لبناء واختبار واجهات المرحلة الأولى بدون إنترنت أو Backend."
                )
            }
        }

        // Categories Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "استكشف حسب التصنيف",
                    subtitle = "اختر نوع الفرصة المناسبة لهدفك الحالي",
                    actionLabel = "عرض الكل",
                    onAction = onOpenDiscover
                )
                CategoryCardGrid(
                    counts = categoryCounts,
                    onCategoryClick = onCategorySelected
                )
            }
        }

        // Latest Opportunities Header
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .padding(horizontal = 16.dp)
            ) {
                SectionHeader(
                    title = "أحدث الفرص (تجريبي)",
                    subtitle = "نماذج مختارة توضح تنسيق عرض المنح والوظائف والتدريب",
                    actionLabel = "تصفح الكل",
                    onAction = onOpenDiscover
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Latest Opportunity Cards
        items(latestOpportunities, key = { it.id }) { opportunity ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                OpportunityCard(
                    opportunity = opportunity,
                    isSaved = uiState.savedIds.contains(opportunity.id),
                    showDemoBadge = uiState.settings.showDemoBadges,
                    compact = uiState.settings.compactCards,
                    onOpen = { onOpenOpportunity(opportunity.id) },
                    onToggleSave = { onToggleSave(opportunity.id) }
                )
            }
        }

        // How it works section
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "كيف يعمل فرصتي AI؟",
                    subtitle = "رحلة واضحة من البحث إلى متابعة القبول"
                )
                HowItWorksStepCard(
                    stepNumber = "01",
                    icon = Icons.Rounded.SavedSearch,
                    title = "اكتب هدفك بلغة طبيعية",
                    description = "استخدم مربع البحث أو الوكيل الذكي لتحديد تخصصك، نوع الفرصة، وهل تفضل العمل عن بُعد أو التمويل الكامل."
                )
                HowItWorksStepCard(
                    stepNumber = "02",
                    icon = Icons.Rounded.TrackChanges,
                    title = "قارن، احفظ، وتابع طلباتك",
                    description = "احفظ الفرص المهمة، وأضفها إلى لوحة متابعة الطلبات مع تحديث المرحلة والملاحظات ومواعيد التقديم."
                )
                HowItWorksStepCard(
                    stepNumber = "03",
                    icon = Icons.Rounded.RocketLaunch,
                    title = "حسّن سيرتك الذاتية قبل التقديم",
                    description = "استخدم مساعد السيرة الذاتية لتجهيز ملخص قوي وفحص جاهزية سيرتك قبل إرسالها للجهات المانحة أو الشركات."
                )
            }
        }

        // Professional Footer
        item {
            Spacer(modifier = Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ext.cardElevated,
                    border = BorderStroke(1.dp, ext.subtleBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ForsatiBrandLogo(iconSize = 34.dp)
                            DemoChip()
                        }
                        Text(
                            text = "منصة عربية مصممة لاكتشاف المنح الدراسية، الوظائف، التدريب، والعمل عن بُعد. هذه هي المرحلة الأولى (تأسيس المشروع وبناء الواجهات) بدون خدمات مدفوعة أو مفاتيح API أو Backend.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(color = ext.subtleBorder)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            TextButton(onClick = onOpenDiscover) { Text("اكتشاف الفرص") }
                            TextButton(onClick = onOpenAgent) { Text("الوكيل الذكي") }
                            TextButton(onClick = onOpenCvAssistant) { Text("مساعد السيرة") }
                            TextButton(onClick = onOpenProfile) { Text("الملف الشخصي") }
                            TextButton(onClick = onOpenSettings) { Text("الإعدادات") }
                        }
                        Text(
                            text = "© 2026 فرصتي AI – Forsati AI • المرحلة الأولى: نموذج واجهات تفاعلي (DEMO)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HowItWorksStepCard(
    stepNumber: String,
    icon: ImageVector,
    title: String,
    description: String
) {
    val ext = ForsatiTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ext.cardElevated,
        border = BorderStroke(1.dp, ext.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stepNumber,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
