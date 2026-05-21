@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, com.google.accompanist.permissions.ExperimentalPermissionsApi::class)
package com.example.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SpecialistEntity
import com.example.data.ToolEntity
import com.example.data.TransactionEntity
import com.example.scanner.CameraScannerView
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun InventoryApp(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf(Tab.DASHBOARD) }
    var showSplashScreen by remember { mutableStateOf(true) }
    
    val tools by viewModel.tools.collectAsStateWithLifecycle()
    val specialists by viewModel.specialists.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val scannedCode by viewModel.scannedCode.collectAsStateWithLifecycle()
    val sessionScans by viewModel.sessionScans.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Scan Action Sheet / Dialog State
    var showScanActionDialog by remember { mutableStateOf(false) }
    var activeScannedTool by remember { mutableStateOf<ToolEntity?>(null) }
    
    // Manage state of toast triggers
    LaunchedEffect(uiMessage) {
        uiMessage?.let { msg ->
            scope.launch {
                snackbarHostState.showSnackbar(msg)
            }
            viewModel.clearUiMessage()
        }
    }
    
    // Catch whenever a barcode is successfully parsed, and pull its entity
    LaunchedEffect(scannedCode) {
        scannedCode?.let { code ->
            val tool = tools.find { it.qrId.trim().lowercase() == code.trim().lowercase() }
            if (tool != null) {
                // Tool found, present options
                activeScannedTool = tool
                showScanActionDialog = true
            } else {
                // Tool not found, trigger dialog offering to register it
                activeScannedTool = ToolEntity(qrId = code, name = "أداة ذكية جديدة (Smart Tool)", category = "أجهزة ذكية (IT)", status = "Available")
                showScanActionDialog = true
            }
        }
    }
    
    Crossfade(
        targetState = showSplashScreen,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "app_root_transition"
    ) { isSplash ->
        if (isSplash) {
            SplashScreen(onFinished = { showSplashScreen = false })
        } else {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("inventory_app_scaffold"),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.QrCodeScanner,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "كاشير العهدة Pro",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF22C55E))
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "نشط ومستقر • LOCAL REALTIME",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, Color(0xFFE2E8F0), CircleShape)
                                    .clickable { /* Quick status feedback */ },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }
        },
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                label = "tab_fade_transition"
            ) { targetTab ->
                when (targetTab) {
                    Tab.DASHBOARD -> DashboardScreen(
                        tools = tools,
                        transactions = transactions,
                        onNavigateToScanner = { selectedTab = Tab.SCANNER }
                    )
                    Tab.SCANNER -> ScannerScreen(
                        viewModel = viewModel,
                        tools = tools,
                        sessionScans = sessionScans
                    )
                    Tab.TOOLS -> ToolsScreen(
                        tools = tools,
                        viewModel = viewModel
                    )
                    Tab.SPECIALISTS -> SpecialistsScreen(
                        specialists = specialists,
                        viewModel = viewModel
                    )
                    Tab.TRANSACTIONS -> TransactionsScreen(
                        transactions = transactions,
                        tools = tools,
                        specialists = specialists,
                        viewModel = viewModel
                    )
                }
            }
            
            // Bottom Action Sheet Dialogue for scanned Item
            if (showScanActionDialog && activeScannedTool != null) {
                ScanActionDialog(
                    tool = activeScannedTool!!,
                    specialists = specialists,
                    onDismiss = {
                        showScanActionDialog = false
                        activeScannedTool = null
                        viewModel.clearScannedCode()
                    },
                    onRegisterTool = { name, cat ->
                        viewModel.addNewTool(activeScannedTool!!.qrId, name, cat)
                        showScanActionDialog = false
                        activeScannedTool = null
                        viewModel.clearScannedCode()
                    },
                    onCheckOut = { specName ->
                        viewModel.checkoutTool(activeScannedTool!!.qrId, specName)
                        showScanActionDialog = false
                        activeScannedTool = null
                        viewModel.clearScannedCode()
                    },
                    onCheckIn = {
                        viewModel.checkinTool(activeScannedTool!!.qrId)
                        showScanActionDialog = false
                        activeScannedTool = null
                        viewModel.clearScannedCode()
                    }
                )
            }
        }
    }
}
}
}

enum class Tab {
    DASHBOARD,
    SCANNER,
    TOOLS,
    SPECIALISTS,
    TRANSACTIONS
}

@Composable
fun BottomNavigationBar(
    selectedTab: Tab,
    onTabSelected: (Tab) -> Unit
) {
    NavigationBar(
        modifier = Modifier.testTag("bottom_nav_bar"),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == Tab.DASHBOARD,
            onClick = { onTabSelected(Tab.DASHBOARD) },
            icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Dashboard") },
            label = { Text("لوحة التحكم", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == Tab.SCANNER,
            onClick = { onTabSelected(Tab.SCANNER) },
            icon = { Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scanner") },
            label = { Text("الماسح", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == Tab.TOOLS,
            onClick = { onTabSelected(Tab.TOOLS) },
            icon = { Icon(Icons.Filled.Handyman, contentDescription = "Tools") },
            label = { Text("العهدة والأدوات", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == Tab.SPECIALISTS,
            onClick = { onTabSelected(Tab.SPECIALISTS) },
            icon = { Icon(Icons.Filled.People, contentDescription = "Specialists") },
            label = { Text("الموظفين", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == Tab.TRANSACTIONS,
            onClick = { onTabSelected(Tab.TRANSACTIONS) },
            icon = { Icon(Icons.Filled.History, contentDescription = "History") },
            label = { Text("الحركات والتقارير", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        )
    }
}

// -------------------------------------------------------------------------
// Screen 1: Dashboard Composable
// -------------------------------------------------------------------------
@Composable
fun DashboardScreen(
    tools: List<ToolEntity>,
    transactions: List<TransactionEntity>,
    onNavigateToScanner: () -> Unit
) {
    val totalTools = tools.size
    val availableTools = tools.count { it.status == "Available" }
    val outTools = totalTools - availableTools
    
    val inUseRatio = if (totalTools > 0) outTools.toFloat() / totalTools else 0f
    
    // Calculate real-time scans done today dynamically
    val scansToday = remember(transactions) {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis
        transactions.count { it.date >= todayStart }
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Quick Scan Banner
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الماسح المستمر النشط ⚡",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "افتح الكاميرا المدمجة لقراءة الرموز فورا مع تسجيل الحركة تلقائيا وبشكل فوري.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onNavigateToScanner,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dashboard_scan_btn")
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("فتح الماسح", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Stats Row (2 Columns matching Design HTML)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Scans Today Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "عمليات مسح اليوم",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$scansToday",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Progress track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFE2E8F0))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (totalTools > 0) (scansToday.toFloat() / totalTools.coerceAtLeast(1)).coerceAtMost(1f) else 0.2f)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                // Pending Sync Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFBBDEFB))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "حالة المزامنة السحابية",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "0",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "قاعدة البيانات مؤمنة ومطابقةة ✅",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
        
        // Circular Gauge Canvas Visualizer
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "معدل استهلاك واستخدام العهدة",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(160.dp)
                    ) {
                        val baseColor = Color(0xFFF1F5F9)
                        val progressColor = if (inUseRatio > 0.6f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        
                        Canvas(modifier = Modifier.size(130.dp)) {
                            // Empty arc track
                            drawArc(
                                color = baseColor,
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Filled arc representing loan usage
                            drawArc(
                                color = progressColor,
                                startAngle = 135f,
                                sweepAngle = 270f * inUseRatio,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${(inUseRatio * 100).toInt()}%",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "خارج العهدة حالياً",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF16A34A)))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("متاح ومخزن: $availableTools", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(24.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFD97706)))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("معار للموظفين: $outTools", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        
        // Counter Grid UI Cards (Cashier Stats Style)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.Handyman, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("العهدة الكلية", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$totalTools", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("متاح بالتسليم", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$availableTools", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF16A34A))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.AssignmentInd, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("معار حالياً", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$outTools", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD97706))
                    }
                }
            }
        }
        
        // Recent Transaction Activity Headers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "آخر الحركات النشطة",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "سجل متقلب • Realtime",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد معاملات جرد مسجلة حتى الآن. امسح كودا لتفعيل الحركات الأولية.",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(transactions.take(4)) { transaction ->
                TransactionSimpleRow(transaction)
            }
        }
    }
}

@Composable
fun TransactionSimpleRow(transaction: TransactionEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isCheckout = transaction.action == "CHECKOUT"
            val badgeBgColor = if (isCheckout) Color(0xFFFEF3C7) else Color(0xFFDCFCE7)
            val badgeTextColor = if (isCheckout) Color(0xFFB45309) else Color(0xFF15803D)
            val icon = if (isCheckout) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward
            
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isCheckout) Color(0xFFD97706) else Color(0xFF16A34A),
                    modifier = Modifier.size(18.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.toolName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurface,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "الموظف: ${transaction.specialist}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isCheckout) "إعارة" else "إعادة",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                val sdf = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault())
                Text(
                    text = sdf.format(java.util.Date(transaction.date)),
                    fontSize = 10.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// Screen 2: Continuous Scanner Screen
// -------------------------------------------------------------------------
@Composable
fun ScannerScreen(
    viewModel: MainViewModel,
    tools: List<ToolEntity>,
    sessionScans: List<String>
) {
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    var selectedSimulatorCode by remember { mutableStateOf("TL-1") }
    var customSimulatorCode by remember { mutableStateOf("") }
    
    // Animation for green laser beam scanner overlay
    val infiniteTransition = rememberInfiniteTransition(label = "Laser scanner")
    val laserYOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Laser movement"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Explanatory Instructions
        Text(
            text = "مسح الباركود و كود الـ QR للعهد والأدوات",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Viewfinder or Permissions Request Column
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (cameraPermissionState.status.isGranted) {
                // CameraX view active
                CameraScannerView { code ->
                    viewModel.onCodeScanned(code)
                }
                
                // Virtual laser guide graphic overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val laserHeight = size.height * laserYOffset
                    drawLine(
                        color = Color(0xFF10B981),
                        start = Offset(0f, laserHeight),
                        end = Offset(size.width, laserHeight),
                        strokeWidth = 3.dp.toPx()
                    )
                }
                
                // Target bounding reticle graphic box
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                )
            } else {
                // Denied or not granted container
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "تصريح الكاميرا مطلوب للبدء بالمسح الضوئي",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { cameraPermissionState.launchPermissionRequest() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("grant_camera_btn")
                    ) {
                        Text("السماح بالوصول للكاميرا", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Cashier Assistant: Emulator Simulated Multi Scan Inputs Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🤖 لوحة محاكاة المسح (مهم جداً للتجربة على المتصفح):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Predefined QR drop buttons selector
                    val predefCodes = listOf("TL-1", "TL-2", "TL-3", "TL-4", "TL-NEW")
                    
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            predefCodes.forEach { code ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selectedSimulatorCode == code) MaterialTheme.colorScheme.primary 
                                            else Color(0xFFF1F5F9)
                                        )
                                        .clickable { 
                                            selectedSimulatorCode = code 
                                            customSimulatorCode = ""
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = code,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedSimulatorCode == code) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customSimulatorCode,
                        onValueChange = { 
                            customSimulatorCode = it
                            selectedSimulatorCode = ""
                        },
                        placeholder = { Text("أو اكتب كود مخصص...", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f).height(50.dp).testTag("custom_code_field"),
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        ),
                        singleLine = true
                    )
                    
                    Button(
                        onClick = {
                            val codeToScan = if (customSimulatorCode.isNotEmpty()) customSimulatorCode else selectedSimulatorCode
                            if (codeToScan.isNotEmpty()) {
                                viewModel.onCodeScanned(codeToScan)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("simulate_scan_btn")
                    ) {
                        Text("محاكاة مسح الكود", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }

        // Active Session Scans Log ListView
        Text(
            text = "سجل المسح في الجلسة الحالية:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        if (sessionScans.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "بانتظار مسح الأكواد المتعاقبة...",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(sessionScans) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.QrCode, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = item, fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("SUCCESS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Screen 3: Tools & Locker Management
// -------------------------------------------------------------------------
@Composable
fun ToolsScreen(
    tools: List<ToolEntity>,
    viewModel: MainViewModel
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    
    val categories = listOf("All", "أجهزة ذكية (IT)", "ملحقات (IT)", "معدات وفني (Tools)")

    val filteredTools = tools.filter {
        (selectedCategoryFilter == "All" || it.category == selectedCategoryFilter) &&
        (it.name.contains(searchQuery, true) || it.qrId.contains(searchQuery, true))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إدارة العهد والأدوات المخزنة",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Search and Filter Bar Row
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("بحث باسم الأداة أو الكود QR...", fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth().testTag("tool_search_bar"),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
            )

            // Horizontal Categories slider row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategoryFilter == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .clickable { selectedCategoryFilter = cat }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (cat == "All") "الكل" else cat.substringBefore(" ("),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // List of Inventory Materials/Tools
            if (filteredTools.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Handyman, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("لا توجد قطع عهدة مطابقة للبحث", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTools) { tool ->
                        ToolItemCard(tool = tool) {
                            viewModel.deleteTool(tool.qrId)
                        }
                    }
                }
            }
        }

        // Add Floating Action Button (FAB)
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_tool_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add New Tool", tint = MaterialTheme.colorScheme.onPrimary)
        }

        if (showAddDialog) {
            AddToolDialog(
                categories = categories.filter { it != "All" },
                onDismiss = { showAddDialog = false },
                onConfirm = { qr, name, category ->
                    viewModel.addNewTool(qr, name, category)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun ToolItemCard(
    tool: ToolEntity,
    onDelete: () -> Unit
) {
    val isAvailable = tool.status == "Available"
    val statusColor = if (isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val statusText = if (isAvailable) "متاحة للتسليم" else "معارة لـ ${tool.currentSpecialist}"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tool_card_${tool.qrId}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tool.qrId,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tool.category,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp).testTag("delete_tool_${tool.qrId}")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete Tool", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tool.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }

                val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                Text(
                    text = "آخر تحديث: ${sdf.format(java.util.Date(tool.lastUpdate))}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddToolDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (qr: String, name: String, category: String) -> Unit
) {
    var qrId by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull() ?: "") }
    var showDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "إضافة أداة عهدة جديدة للحقيبة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = qrId,
                    onValueChange = { qrId = it },
                    label = { Text("رمز باركود الأداة (QR / Barcode ID)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("add_tool_qr_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الأداة / الوصف", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("add_tool_name_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                )

                // Category selector button
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showDropdown = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("القسم: $selectedCategory", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                    }
                    DropdownMenu(
                        expanded = showDropdown,
                        onDismissRequest = { showDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, fontSize = 12.sp) },
                                onClick = {
                                    selectedCategory = cat
                                    showDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (qrId.isNotBlank() && name.isNotBlank()) {
                                onConfirm(qrId.trim(), name.trim(), selectedCategory)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        enabled = qrId.isNotBlank() && name.isNotBlank(),
                        modifier = Modifier.testTag("confirm_add_tool_btn")
                    ) {
                        Text("حفظ الأداة", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Screen 4: Specialists Management
// -------------------------------------------------------------------------
@Composable
fun SpecialistsScreen(
    specialists: List<SpecialistEntity>,
    viewModel: MainViewModel
) {
    var newName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "إدارة الموظفين والأخصائيين",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Add Specialist Row
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("اسم الموظف الجديد (مثلا أحمد)...", fontSize = 13.sp) },
                    modifier = Modifier.weight(1f).testTag("add_spec_name_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                )

                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            viewModel.addNewSpecialist(newName.trim())
                            newName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp),
                    enabled = newName.isNotBlank(),
                    modifier = Modifier.testTag("add_spec_btn")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة", fontWeight = FontWeight.Bold)
                }
            }
        }

        // List of Specialists database
        Text(
            text = "قائمة الأخصائيين المسجلين بالسيستم (${specialists.size})",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (specialists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "لا يوجد موظفين مسجلين حالياً بالرصيد.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(specialists) { spec ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = spec.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            IconButton(
                                onClick = { viewModel.removeSpecialist(spec.id) },
                                modifier = Modifier.size(24.dp).testTag("delete_spec_${spec.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove Specialist", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Screen 5: Transactions History & Export Reports Screen
// -------------------------------------------------------------------------
@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    tools: List<ToolEntity>,
    specialists: List<SpecialistEntity>,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper action bar for exporting records & reports
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "سجل الإعارات وحركات الكاشير",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // PDF/CSV Export shared link triggers Section 12 & 13
                Button(
                    onClick = {
                        shareInventoryCsv(context, tools, transactions)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("export_csv_btn")
                ) {
                    Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("جوجل شيت CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { showClearDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("clear_history_btn")
                ) {
                    Text("مسح", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }

        // Subtitle instructions
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "💡 ميزة 'جوجل شيت CSV' تصدر ملفاً متوافقاً تماماً مع Google Sheets لرفع التقارير ومزامنتها لحظياً ومشاركتها مع المدير.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp)
            )
        }

        // Full Interactive transaction logs
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "لا توجد حركات سحب أو استلام مسجلة حتى الآن.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(transactions) { trans ->
                    TransactionFullCard(trans)
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("هل تريد مسح سجل الحركات؟", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = { Text("هذا الإجراء سيقوم بتصفير السجل التاريخي بالكامل من قاعدة البيانات المحلية ولا يمكن التراجع عنه.", fontSize = 13.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearLogHistory()
                        showClearDialog = false
                    }
                ) {
                    Text("تأكيد المسح", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("إلغاء", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
fun TransactionFullCard(transaction: TransactionEntity) {
    val isCheckout = transaction.action == "CHECKOUT"
    val badgeBgColor = if (isCheckout) Color(0xFFFEF3C7) else Color(0xFFDCFCE7)
    val badgeTextColor = if (isCheckout) Color(0xFFB45309) else Color(0xFF15803D)
    val actionText = if (isCheckout) "حركة إعارة صرف عهدة 📤" else "حركة إرجاع استلام عهدة 📥"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = actionText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = badgeTextColor
                    )
                }

                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                Text(
                    text = sdf.format(java.util.Date(transaction.date)),
                    fontSize = 11.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("الأداة والبيانات: ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(transaction.toolName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = transaction.qrId,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "الأخصائي المسؤول: ${transaction.specialist}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// Helper to launch CSV Share Sheet
fun shareInventoryCsv(
    context: Context,
    tools: List<ToolEntity>,
    transactions: List<TransactionEntity>
) {
    val csvContent = StringBuilder()
    
    // Tools Sub-Table
    csvContent.append("=== TOOLS DATABASE (رصيد الأدوات) ===\n")
    csvContent.append("QR Code ID,Name,Category,Status,Current Specialist,Last Update\n")
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
    tools.forEach { tool ->
        csvContent.append("\"${tool.qrId}\",\"${tool.name}\",\"${tool.category}\",\"${tool.status}\",\"${tool.currentSpecialist}\",\"${sdf.format(java.util.Date(tool.lastUpdate))}\"\n")
    }
    
    csvContent.append("\n=== TRANSACTIONS LOG (سجل جرد المعاملات الكاشير) ===\n")
    csvContent.append("Timestamp,QR ID,Tool Name,Specialist Name,Action Type\n")
    transactions.forEach { trans ->
        csvContent.append("\"${sdf.format(java.util.Date(trans.date))}\",\"${trans.qrId}\",\"${trans.toolName}\",\"${trans.specialist}\",\"${trans.action}\"\n")
    }
    
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "تقارير كاشير جرد العهد ومزامنة جوجل شيت")
        putExtra(Intent.EXTRA_TEXT, csvContent.toString())
    }
    
    val shareIntent = Intent.createChooser(sendIntent, "تصدير للتقارير وجوجل شيت")
    context.startActivity(shareIntent)
}

// -------------------------------------------------------------------------
// Interactive Scan Overlay Bottom Dialogue Sheet
// -------------------------------------------------------------------------
@Composable
fun ScanActionDialog(
    tool: ToolEntity,
    specialists: List<SpecialistEntity>,
    onDismiss: () -> Unit,
    onRegisterTool: (name: String, category: String) -> Unit,
    onCheckOut: (specialistName: String) -> Unit,
    onCheckIn: () -> Unit
) {
    val isRegistered = tool.name != "أداة ذكية جديدة (Smart Tool)"
    var registerName by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("أجهزة ذكية (IT)") }
    var showDropdown by remember { mutableStateOf(false) }
    
    var selectedSpecialist by remember { mutableStateOf(specialists.firstOrNull()?.name ?: "") }
    var showSpecDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Scanned Item status code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "تم مسح: ${tool.qrId}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }

                if (!isRegistered) {
                    // Scenario A: Registration Form
                    Text(
                        text = "هذه الأداة غير مسجلة! سجلها الآن بالسيستم:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    
                    OutlinedTextField(
                        value = registerName,
                        onValueChange = { registerName = it },
                        label = { Text("اسم الأداة الجديد", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("scan_dialog_name_field"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )
                    
                    val cats = listOf("أجهزة ذكية (IT)", "ملحقات (IT)", "معدات وفني (Tools)")
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showDropdown = true },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("الفئة: $selectedCat", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            }
                        }
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            cats.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c, fontSize = 12.sp) },
                                    onClick = {
                                        selectedCat = c
                                        showDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Button(
                        onClick = {
                            if (registerName.isNotBlank()) {
                                onRegisterTool(registerName.trim(), selectedCat)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dialog_register_btn"),
                        enabled = registerName.isNotBlank()
                    ) {
                        Text("تسجيل الأداة وحفظها تلقائياً", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                    
                } else {
                    // Scenario B: Loan / Return Action (Cashier flow)
                    val isAvailable = tool.status == "Available"
                    
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tool.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "فئة: ${tool.category}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Current status alert message card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isAvailable) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    else MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = if (isAvailable) "حالة الأداة: متاح للتسليم والعهدة ✅" 
                                       else "حالة الأداة: خارج العهدة (معارة لـ: ${tool.currentSpecialist}) ⚠️",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    if (isAvailable) {
                        // Show checkout selector workflow
                        Text(
                            text = "اختر الموظف المستلم للعهدة:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        if (specialists.isEmpty()) {
                            Text(
                                text = "⚠️ برجاء تسجيل موظفين أولاً بقسم الموظفين لتتمكن من صرف الإعارات.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { showSpecDropdown = true },
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("select_spec_dropdown"),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = selectedSpecialist, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                                    }
                                }
                                DropdownMenu(
                                    expanded = showSpecDropdown,
                                    onDismissRequest = { showSpecDropdown = false },
                                    modifier = Modifier.fillMaxWidth(0.8f)
                                ) {
                                    specialists.forEach { spec ->
                                        DropdownMenuItem(
                                            text = { Text(spec.name, fontSize = 13.sp) },
                                            onClick = {
                                                selectedSpecialist = spec.name
                                                showSpecDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (selectedSpecialist.isNotEmpty()) {
                                    onCheckOut(selectedSpecialist)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("dialog_checkout_btn"),
                            enabled = selectedSpecialist.isNotEmpty()
                        ) {
                            Text("تأكيد صرف وإعارة القطعة 📤", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    } else {
                        // Return/Check-in button triggers
                        Button(
                            onClick = onCheckIn,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("dialog_checkin_btn")
                        ) {
                            Text("إرجاع واستلام العهدة الآن 📥", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var startAnimate by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnimate) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (startAnimate) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = EaseInOutCubic),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        startAnimate = true
        kotlinx.coroutines.delay(2200) // Beautiful 2.2s intro
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFEBF5FF),
                        Color(0xFFF3F4F9)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Elegant modern floating app-like badge container
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        alpha = alpha
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF0061A4))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            Spacer(modifier = Modifier.height(26.dp))
            
            Text(
                text = "كاشير العهدة الذكي",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1B1B1F),
                modifier = Modifier.graphicsLayer(alpha = alpha)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "تبسيط تتبع الأجهزة والمستندات بذكاء وأمان",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6B7280),
                modifier = Modifier.graphicsLayer(alpha = alpha)
            )
            
            Spacer(modifier = Modifier.height(36.dp))
            
            // Premium simple loading line or circular indicator to emphasize status
            CircularProgressIndicator(
                color = Color(0xFF0061A4),
                strokeWidth = 3.dp,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer(alpha = alpha)
            )
        }
    }
}
