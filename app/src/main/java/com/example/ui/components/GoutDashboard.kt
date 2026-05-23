package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GoutFlareEntry
import com.example.data.model.UricAcidEntry
import com.example.data.model.WaterLog
import com.example.ui.theme.*
import com.example.ui.viewmodel.GoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoutDashboard(
    viewModel: GoutViewModel,
    modifier: Modifier = Modifier
) {
    val uricAcidList by viewModel.uricAcidEntries.collectAsStateWithLifecycle()
    val flareList by viewModel.goutFlareEntries.collectAsStateWithLifecycle()
    val waterList by viewModel.waterLogs.collectAsStateWithLifecycle()
    val todayWater by viewModel.todayWaterMl.collectAsStateWithLifecycle()
    val averageUric by viewModel.averageUricAcid.collectAsStateWithLifecycle()

    val aiQuery by viewModel.aiFoodQuery.collectAsStateWithLifecycle()
    val aiResponse by viewModel.aiOutput.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Nhật ký", "Trợ lí AI (Purin)", "Cẩm nang")

    var showUricDialog by remember { mutableStateOf(false) }
    var showFlareDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "XIN CHÀO, BỆNH NHÂN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Slate500,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tình trạng Gút",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Emerald100)
                            .clickable { /* Toggle dynamic greeting */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VN",
                            fontWeight = FontWeight.Bold,
                            color = Emerald700,
                            fontSize = 15.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Slate100, thickness = 1.dp)
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    ExtendedFloatingActionButton(
                        onClick = { showFlareDialog = true },
                        icon = { Icon(Icons.Default.Healing, "Flare") },
                        text = { Text("Ghi Cơn Đau") },
                        containerColor = VibrantOrange,
                        contentColor = Color.White,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    ExtendedFloatingActionButton(
                        onClick = { showUricDialog = true },
                        icon = { Icon(Icons.Default.Add, "Uric") },
                        text = { Text("Chỉ Số Uric") },
                        containerColor = VibrantRose,
                        contentColor = Color.White
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundLight)
        ) {
            // --- Primary Indicator Card (Uric Acid) in Vibrant Gradient ---
            val displayUric = if (averageUric == 0.0) 8.4 else averageUric
            val isDemo = averageUric == 0.0
            
            val warningText = if (displayUric > 7.0) "Cảnh báo cao" else if (displayUric <= 6.0) "An toàn" else "Cận biên"
            val infoAdvice = if (displayUric > 7.0) {
                "Chỉ số của bạn đang cao hơn mức an toàn (6.0). Hãy hạn chế hải sản, bia hơi và thịt đỏ ngày hôm nay."
            } else if (displayUric <= 6.0) {
                "Chỉ số của bạn tuyệt vời! Tiếp tục duy trì thói quen uống nhiều nước và chế độ ăn ít purine."
            } else {
                "Chỉ số đang ở mức cận biên. Hãy uống thêm nước ấm và theo dõi phản ứng của cơ thể."
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(VibrantRose, VibrantOrange)
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isDemo) "Chỉ số Acid Uric (Mô phỏng)" else "Chỉ số Acid Uric trung bình",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = warningText.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "%.1f".format(displayUric),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "mg/dL",
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = infoAdvice,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.95f),
                        lineHeight = 18.sp
                    )
                }
            }

            // --- Quick Stats Grid (2 Cards Row) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Stat 1: Water
                val waterPercent = (todayWater.toFloat() / 2000f).coerceIn(0f, 1f)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VibrantBlueBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = VibrantBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Nước",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Slate500
                            )
                        }

                        Column {
                            Text(
                                text = "%.1f / 2.0L".format(todayWater / 1000f),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Slate900
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = waterPercent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = VibrantBlue,
                                trackColor = Slate100
                            )
                        }
                    }
                }

                // Stat 2: Pain Level / Active Flares
                val activeFlares = flareList.filter { !it.isCompleted }
                val (painText, painBadgeColor, painBadgeBg) = if (activeFlares.isEmpty()) {
                    Triple("Dịu nhẹ (0)", VibrantEmerald, Emerald100)
                } else {
                    val peakPain = activeFlares.maxOf { it.painLevel }
                    Triple("Đau ($peakPain/10)", AlertRed, VibrantRoseBg)
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(painBadgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = painBadgeColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Mức đau",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Slate500
                            )
                        }

                        Column {
                            Text(
                                text = painText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Slate900
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (activeFlares.isEmpty()) "Không có cơn đau" else "Đang đau ${activeFlares.size} khớp khớp",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = painBadgeColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- Navigation Tab Row ---
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MedicalPrimary
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        }
                    )
                }
            }

            // --- Tab Contents ---
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> LogsTab(
                        viewModel = viewModel,
                        uricList = uricAcidList,
                        flareList = flareList,
                        waterList = waterList,
                        todayWater = todayWater
                    )
                    1 -> AIPurineTab(
                        viewModel = viewModel,
                        query = aiQuery,
                        response = aiResponse,
                        isLoading = isAiLoading
                    )
                    2 -> EducationTab(averageUric = averageUric)
                }
            }
        }
    }

    // --- Add Uric Acid Input Dialog ---
    if (showUricDialog) {
        UricAcidInputDialog(
            onDismiss = { showUricDialog = false },
            onConfirm = { level, notes ->
                viewModel.addUricAcid(level, notes)
                showUricDialog = false
            }
        )
    }

    // --- Add Gout Flare Input Dialog ---
    if (showFlareDialog) {
        GoutFlareInputDialog(
            onDismiss = { showFlareDialog = false },
            onConfirm = { pain, loc, trigger, notes ->
                viewModel.addGoutFlare(pain, loc, trigger, notes)
                showFlareDialog = false
            }
        )
    }
}

// --- KPI Card Sub-Component ---
@Composable
fun KPICardItem(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = unit,
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Light
            )
        }
    }
}

// ==========================================
// TAB 1: LOGS VIEW
// ==========================================
@Composable
fun LogsTab(
    viewModel: GoutViewModel,
    uricList: List<UricAcidEntry>,
    flareList: List<GoutFlareEntry>,
    waterList: List<WaterLog>,
    todayWater: Int
) {
    var logsSection by remember { mutableIntStateOf(0) } // 0: Acid Uric, 1: Cơn đau, 2: Nước uống

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-filter switches inside Logs tab
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = logsSection == 0,
                onClick = { logsSection = 0 },
                label = { Text("Axit Uric (${uricList.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MedicalPrimary.copy(alpha = 0.15f),
                    selectedLabelColor = MedicalPrimary
                )
            )
            FilterChip(
                selected = logsSection == 1,
                onClick = { logsSection = 1 },
                label = { Text("Cơn Đau (${flareList.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WarningGold.copy(alpha = 0.15f),
                    selectedLabelColor = WarningGold
                )
            )
            FilterChip(
                selected = logsSection == 2,
                onClick = { logsSection = 2 },
                label = { Text("Nước Uống") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MedicalBlue.copy(alpha = 0.15f),
                    selectedLabelColor = MedicalBlue
                )
            )
        }

        // List display
        when (logsSection) {
            0 -> {
                if (uricList.isEmpty()) {
                    EmptyStateComponent(
                        icon = Icons.Default.Science,
                        text = "Chưa có chỉ số axit uric nào được lưu lẻ tẻ.\n Hãy ấn nút '+' góc dưới để ghi chép."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uricList) { entry ->
                            UricAcidRow(entry = entry, viewModel = viewModel)
                        }
                    }
                }
            }
            1 -> {
                if (flareList.isEmpty()) {
                    EmptyStateComponent(
                        icon = Icons.Default.Healing,
                        text = "Chúc mừng! Bạn không có cơn đau gout nào được lưu.\nNhấn nút 'Ghi Cơn Đau' khi đau cấp xảy ra."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(flareList) { entry ->
                            GoutFlareRow(entry = entry, viewModel = viewModel)
                        }
                    }
                }
            }
            2 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Quick add water logger panel
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MedicalLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Nước giúp hòa tan và đào thải Axit Uric qua nước tiểu",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MedicalPrimaryDark,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { viewModel.addWaterLog(250) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MedicalSecondary)
                                ) {
                                    Icon(Icons.Default.LocalDrink, null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+250ml")
                                }
                                Button(
                                    onClick = { viewModel.addWaterLog(500) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                                ) {
                                    Icon(Icons.Default.LocalDrink, null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+500ml")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Mục tiêu lý tưởng hàng ngày: 2000 - 3000ml nước.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (waterList.isEmpty()) {
                        EmptyStateComponent(
                            icon = Icons.Default.WaterDrop,
                            text = "Hôm nay chưa ghi nhận lượng nước uống nào."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(waterList) { log ->
                                WaterLogRow(log = log, viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateComponent(icon: ImageVector, text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.LightGray,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

// Row layouts for DB records
@Composable
fun UricAcidRow(entry: UricAcidEntry, viewModel: GoutViewModel) {
    val isNormalForMen = entry.levelMgDl <= 7.0
    val isNormalForWomen = entry.levelMgDl <= 6.0
    val statusColor = if (entry.levelMgDl < 6.0) SuccessGreen 
                      else if (entry.levelMgDl <= 7.0) WarningGold 
                      else AlertRed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = statusColor
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "%.1f".format(entry.levelMgDl),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "mg/dL",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    Text(
                        text = viewModel.formatDateTime(entry.timestamp),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    if (entry.notes.isNotBlank()) {
                        Text(
                            text = "Ghi chú: ${entry.notes}",
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            IconButton(onClick = { viewModel.deleteUricAcid(entry) }) {
                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.LightGray)
            }
        }
    }
}

@Composable
fun GoutFlareRow(entry: GoutFlareEntry, viewModel: GoutViewModel) {
    val painColor = when (entry.painLevel) {
        in 1..3 -> SuccessGreen
        in 4..7 -> WarningGold
        else -> AlertRed
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .background(painColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Healing,
                            contentDescription = null,
                            tint = painColor
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Đau ở: ${entry.jointLocation}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Độ đau: ", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                text = "${entry.painLevel}/10",
                                fontWeight = FontWeight.Bold,
                                color = painColor,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = viewModel.formatDateTime(entry.timestamp),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!entry.isCompleted) {
                        Button(
                            onClick = { viewModel.completeGoutFlare(entry) },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier
                                .height(30.dp)
                                .padding(end = 4.dp)
                        ) {
                            Text("Đã Hết Đau", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Badge(
                            containerColor = SuccessGreen.copy(alpha = 0.15f),
                            contentColor = SuccessGreen,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(" Đã dịu ", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    IconButton(onClick = { viewModel.deleteGoutFlare(entry) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.LightGray)
                    }
                }
            }

            if (entry.triggers.isNotBlank() || entry.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(6.dp))
                if (entry.triggers.isNotBlank()) {
                    Text(
                        text = "Tác nhân nghi ngờ: ${entry.triggers}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = WarningGold
                    )
                }
                if (entry.notes.isNotBlank()) {
                    Text(
                        text = "Chi tiết: ${entry.notes}",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun WaterLogRow(log: WaterLog, viewModel: GoutViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = MedicalBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Đã uống ${log.amountMl} ml nước",
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = viewModel.formatDateTime(log.timestamp).substringAfter(" "),
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            IconButton(
                onClick = { viewModel.deleteWaterLog(log) },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.LightGray)
            }
        }
    }
}


// ==========================================
// TAB 2: AI PURINE CHECKER
// ==========================================
@Composable
fun AIPurineTab(
    viewModel: GoutViewModel,
    query: String,
    response: String?,
    isLoading: Boolean
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val quickFoods = listOf(
        "Thịt bò", "Tôm hùm", "Bia Hà Nội", "Cherry (Anh đào)", "Đậu nành", "Nước ép cam", "Măng tây", "Sữa chua"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "TRA CỨU PURIN DIỆT GOUT BẰNG AI",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MedicalPrimaryDark
        )

        Text(
            text = "Nhập tên món ăn hoặc nguyên liệu để AI phân tích định lượng Purin, đánh giá rủi ro Gout và đề xuất giải pháp sức khỏe lành mạnh.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.DarkGray
        )

        // Text Search input
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.updateFoodQuery(it) },
            label = { Text("Món ăn muốn kiểm tra") },
            placeholder = { Text("Ví dụ: Hải sản, bia hơi, thịt chó...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { viewModel.updateFoodQuery("") }) {
                        Icon(Icons.Default.Close, "Clear")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        // Action Buttons
        Button(
            onClick = {
                focusManager.clearFocus()
                viewModel.checkFoodPurine(query)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = query.isNotBlank() && !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
        ) {
            Icon(Icons.Default.Psychology, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Phân Tích Bằng AI", fontWeight = FontWeight.Bold)
        }

        // Quick suggestions items
        Text(
            text = "Gợi ý kiểm tra nhanh:",
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Bold
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickFoods.forEach { food ->
                SuggestionChip(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.checkFoodPurine(food)
                    },
                    label = { Text(food) },
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        // AI Response Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = MedicalPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Trí tuệ nhân tạo đang phân tích giá trị dinh dưỡng purin...",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (response != null) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "KẾT QUẢ PHÂN TÍCH",
                                fontWeight = FontWeight.Bold,
                                color = MedicalPrimary,
                                fontSize = 14.sp
                            )
                        }

                        // Style formatted response text
                        Text(
                            text = response,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ Tuyên bố miễn trừ trách nhiệm: Lời khuyên dinh dưỡng từ AI chỉ mang tính chất tham khảo tổng quan dựa trên khoa học, không thay thế cho phác đồ điều trị và tư vấn cụ thể của bác sĩ.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            lineHeight = 15.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Kết quả phân tích từ chuyên gia AI GoutCare sẽ hiển thị ở đây.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// Simple FlowRow implementation to avoid external library requirements
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable () -> Unit
) {
    // Basic wrapper using Column & Row. We will let the custom layout flow.
    // Given the fixed list size, we can stack them inside rows.
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = horizontalArrangement
        ) {
            content()
        }
    }
}


// ==========================================
// TAB 3: MEDICAL EDUCATION & GUIDE
// ==========================================
@Composable
fun EducationTab(averageUric: Double) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "HIỂU BIẾT Y KHOA VỀ BỆNH GOUT",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MedicalPrimaryDark
        )

        // Personal Uric advice alert box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MedicalLight),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Đánh Giá Chỉ Số Axit Uric Của Bạn",
                    fontWeight = FontWeight.Bold,
                    color = MedicalPrimaryDark,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (averageUric == 0.0) {
                    Text(
                        text = "Hãy ghi lại chỉ số Axit Uric gần nhất của bạn. Hệ thống sẽ tự động phân tích rủi ro dựa trên tiêu chuẩn y tế.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                } else {
                    val statusText = if (averageUric < 6.0) {
                        "An toàn! Chỉ số trung bình của bạn rất ấn tượng (< 6.0 mg/dL). Đây là mức lý tưởng để giữ tinh thể muối urat không bị lắng đọng bồi đắp tại khớp xương đầu ngón chi."
                    } else if (averageUric <= 7.0) {
                        "Chú ý! Mức axit uric của bạn đang nằm cận biên (6.0 - 7.0 mg/dL). Bạn nên tăng uống nước, tránh uống bia, giảm hấp thụ hải sản và thịt đỏ."
                    } else {
                        "Cảnh báo nguy cơ cao! Chỉ số trung bình của bạn vượt quá ngưỡng an toàn (> 7.0 mg/dL). Khả năng bùng phát viêm khớp gout cấp tính và u tophi là rất lớn. Hãy bổ sung nhiều nước lọc và liên hệ ngay bác sĩ điều trị để nhận phác đồ dùng thuốc hạ axit uric chuyên biệt."
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Education Section 1: Target indexes
        EducationSection(
            title = "1. Ngưỡng Axit Uric Tiêu Chuẩn",
            content = "• Nam giới khỏe mạnh: < 7.0 mg/dL (hoặc < 420 µmol/L).\n" +
                    "• Nữ giới khỏe mạnh: < 6.0 mg/dL (hoặc < 360 µmol/L).\n" +
                    "• Người đã bị gout mạn tính: Cần kiểm soát ổn định nghiêm ngặt dưới 6.0 mg/dL để hòa tan tinh thể urat bị tích tụ."
        )

        // Education Section 2: Safe/Danger foods
        EducationSection(
            title = "2. Ba Nhóm Purin Trong Dinh Dưỡng",
            content = "💊 Nhóm rủi ro ĐỎ (Purin rất cao > 150mg/100g):\n" +
                    "   - Các loại bia, rượu, nước ngọt công nghiệp giàu đường fructose.\n" +
                    "   - Nội tạng động vật (gan, lòng, cật, tim, lách).\n" +
                    "   - Hải sản có vỏ (cua, ghẹ, sò điệp, tôm biển, cá trích).\n" +
                    "   - Thịt thú rừng, thịt chó, nước hầm xương đặc.\n\n" +
                    "⚠️ Nhóm dùng hạn chế VÀNG (Purin vừa 50-150mg/100g):\n" +
                    "   - Thịt đỏ (thịt bò, thịt heo, thịt cừu, thịt gà ta).\n" +
                    "   - Măng tây, nấm, súp lơ, cải bó xôi, các loại đậu hạt khô.\n\n" +
                    "✅ Nhóm khuyên dùng XANH (Purin thấp < 50mg/100g):\n" +
                    "   - Trái cây giàu Vitamin C (Anh đào Cherry, bưởi, cam, táo).\n" +
                    "   - Sữa tách béo, sữa chua ít đường (giúp đào thải uric acid).\n" +
                    "   - Các loại rau họ cải, dưa chuột, sắn dây.\n" +
                    "   - Trứng lá lốt, ngô mì ngũ cốc."
        )

        // Education Section 3: Safe treatments
        EducationSection(
            title = "3. Thói Quen Kiểm Soát Cơn Đau Cấp",
            content = "• Khi có dấu hiệu đau nhói đầu ngón chân cái (khởi phát cơn đau gout):\n" +
                    "  - Hãy uống ít nhất 1 lít nước lọc ấm ngay lập tức.\n" +
                    "  - Gác chân cao để giảm dồn ứ tuần hoàn, chườm lạnh (giúp co thắt viêm, tuyệt đối không chườm nóng gây sưng to hơn).\n" +
                    "  - Tránh xa hoàn toàn bất cứ rượu bia hay đồ ăn nhiều dầu mỡ nào.\n" +
                    "  - Nhờ tư vấn của bác sĩ về thuốc Colchicine hoặc thuốc kháng viêm NSAIDs trong 24 giờ đầu bùng phát."
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun EducationSection(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = MedicalPrimary,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 20.sp
            )
        }
    }
}


// ==========================================
// INPUT DIALOGS
// ==========================================

@Composable
fun UricAcidInputDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var levelInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ghi Chỉ Số Axit Uric",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MedicalPrimary
                )

                Text(
                    text = "Nhập chỉ số huyết thanh đo được từ phiếu kết quả xét nghiệm máu gần nhất của bạn.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                OutlinedTextField(
                    value = levelInput,
                    onValueChange = {
                        levelInput = it
                        isError = false
                    },
                    label = { Text("Chỉ số (mg/dL)") },
                    placeholder = { Text("Ví dụ: 6.5 hoặc 8.2") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    isError = isError,
                    singleLine = true
                )

                if (isError) {
                    Text(
                        text = "Vui lòng nhập một số hợp lệ (ví dụ: 7.2)!",
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Ghi chú phụ (nếu có)") },
                    placeholder = { Text("Ví dụ: Đo lúc nhịn ăn sáng") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Hủy", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val doubleVal = levelInput.toDoubleOrNull()
                            if (doubleVal != null && doubleVal > 0) {
                                onConfirm(doubleVal, notesInput)
                            } else {
                                isError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                    ) {
                        Text("Lưu Lại")
                    }
                }
            }
        }
    }
}

@Composable
fun GoutFlareInputDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, String) -> Unit
) {
    var painLevel by remember { mutableFloatStateOf(5f) }
    var locationInput by remember { mutableStateOf("") }
    var triggersInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }
    var triggerError by remember { mutableStateOf(false) }

    val presetLocations = listOf("Ngón chân cái (trái/phải)", "Cổ chân", "Đầu gối", "Cổ tay", "Khối ngón tay")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ghi Cơn Đau Gout Cấp",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = WarningGold
                )

                // Slider pain level
                Text(
                    text = "Mức độ đau hiện tại: ${painLevel.toInt()}/10",
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = painLevel,
                    onValueChange = { painLevel = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = WarningGold,
                        activeTrackColor = WarningGold
                    )
                )

                // Quick location selector
                Text(
                    text = "Vị trí khớp bị đau:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = locationInput,
                    onValueChange = {
                        locationInput = it
                        triggerError = false
                    },
                    label = { Text("Nhập vị trí đau") },
                    placeholder = { Text("Ví dụ: Ngón cái chân trái") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = triggerError,
                    singleLine = true
                )

                FlowRow(modifier = Modifier.fillMaxWidth()) {
                    presetLocations.forEach { loc ->
                        SuggestionChip(
                            onClick = { locationInput = loc },
                            label = { Text(loc, fontSize = 11.sp) },
                            modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = triggersInput,
                    onValueChange = { triggersInput = it },
                    label = { Text("Tác nhân nghi vấn (thức ăn/stress?)") },
                    placeholder = { Text("Ví dụ: Ăn lẩu hải sản, uống bia hôm qua") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Triệu chứng hay sốt hâm hấp?") },
                    placeholder = { Text("Ví dụ: Khớp tấy đỏ sưng to nóng bừng") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (triggerError) {
                    Text(
                        text = "Vui lòng nhập vị trí đau!",
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Hủy", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (locationInput.isNotBlank()) {
                                onConfirm(painLevel.toInt(), locationInput, triggersInput, notesInput)
                            } else {
                                triggerError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningGold)
                    ) {
                        Text("Ghi Nhật Ký")
                    }
                }
            }
        }
    }
}
