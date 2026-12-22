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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forsati.components.DemoChip
import com.example.forsati.components.DemoNoticeBanner
import com.example.forsati.components.MetricPillCard
import com.example.forsati.state.ForsatiUiState
import com.example.forsati.theme.ForsatiTheme
import com.example.forsati.theme.JetBrainsMonoFontFamily
import com.example.forsati.theme.Navy900
import com.example.forsati.theme.Turquoise400
import com.example.forsati.theme.Turquoise500
import com.example.forsati.types.UserProfile
import com.example.forsati.utils.ForsatiFormatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: ForsatiUiState,
    onSaveProfile: (UserProfile) -> Unit,
    onOpenCvAssistant: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ext = ForsatiTheme.colors
    val profile = uiState.profile
    val completeness = remember(profile) { ForsatiFormatters.calculateProfileCompleteness(profile) }
    var isEditing by remember { mutableStateOf(false) }

    var nameDraft by remember(profile) { mutableStateOf(profile.fullName) }
    var headlineDraft by remember(profile) { mutableStateOf(profile.headline) }
    var fieldDraft by remember(profile) { mutableStateOf(profile.fieldOfStudy) }
    var goalDraft by remember(profile) { mutableStateOf(profile.careerGoal) }
    var skillsDraft by remember(profile) { mutableStateOf(profile.skills.joinToString(", ")) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "الملف الشخصي",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    DemoChip()
                }

                // Identity Hero Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(ext.heroStart, ext.heroEnd)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "صورة الملف الشخصي",
                                    tint = Turquoise400,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = profile.fullName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = profile.headline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "${profile.location} • ${profile.educationLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Turquoise400
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "اكتمال الملف الشخصي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = "$completeness%",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Turquoise400
                                )
                            }
                            LinearProgressIndicator(
                                progress = { completeness / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = Turquoise400,
                                trackColor = Color.White.copy(alpha = 0.2f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPillCard("المحفوظات", "${uiState.savedIds.size}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    MetricPillCard("الطلبات", "${uiState.applications.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    MetricPillCard("المهارات", "${profile.skills.size}", ext.infoFg, Modifier.weight(1f))
                }

                DemoNoticeBanner(
                    text = "هذا ملف مستخدم تجريبي (DEMO) مخزن في ذاكرة الجلسة فقط. لا يوجد تسجيل دخول أو مزامنة سحابية في المرحلة الأولى."
                )

                // Profile Details / Edit
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ext.cardElevated,
                    border = BorderStroke(1.dp, ext.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "الأهداف والمهارات",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(
                                onClick = {
                                    if (isEditing) {
                                        val parsedSkills = skillsDraft
                                            .split(",", "،")
                                            .map { it.trim() }
                                            .filter { it.isNotBlank() }
                                        onSaveProfile(
                                            profile.copy(
                                                fullName = nameDraft,
                                                headline = headlineDraft,
                                                fieldOfStudy = fieldDraft,
                                                careerGoal = goalDraft,
                                                skills = parsedSkills
                                            )
                                        )
                                        isEditing = false
                                    } else {
                                        isEditing = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEditing) Turquoise500 else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isEditing) Navy900 else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.testTag("profile_edit_save_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(if (isEditing) "حفظ" else "تعديل", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (isEditing) {
                            OutlinedTextField(value = nameDraft, onValueChange = { nameDraft = it }, label = { Text("الاسم") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = headlineDraft, onValueChange = { headlineDraft = it }, label = { Text("العنوان المهني") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = fieldDraft, onValueChange = { fieldDraft = it }, label = { Text("التخصص") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = goalDraft, onValueChange = { goalDraft = it }, label = { Text("الهدف المهني") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = skillsDraft, onValueChange = { skillsDraft = it }, label = { Text("المهارات (مفصولة بفاصلة)") }, modifier = Modifier.fillMaxWidth())
                        } else {
                            ProfileRowItem("التخصص الدراسي", profile.fieldOfStudy)
                            ProfileRowItem("الهدف القادم", profile.careerGoal)
                            ProfileRowItem("اللغات", profile.languages.joinToString(" • "))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("المهارات", style = MaterialTheme.typography.labelMedium, color = ext.mutedText)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    profile.skills.forEach { skill ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = skill,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Links
                ProfileQuickLinkCard(
                    icon = Icons.Outlined.Description,
                    title = "مساعد السيرة الذاتية",
                    subtitle = "تحرير ومعاينة وفحص جاهزية سيرتك محلياً",
                    onClick = onOpenCvAssistant
                )
                ProfileQuickLinkCard(
                    icon = Icons.Outlined.Settings,
                    title = "إعدادات التطبيق",
                    subtitle = "المظهر (فاتح / داكن)، شارات DEMO، ومعلومات المشروع",
                    onClick = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun ProfileRowItem(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = ForsatiTheme.colors.mutedText)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ProfileQuickLinkCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val ext = ForsatiTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = ext.cardElevated,
        border = BorderStroke(1.dp, ext.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
            }
            Text(text = "←", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        }
    }
}
