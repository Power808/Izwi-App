package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AskUiState
import com.example.data.ClientProfile
import com.example.data.ClientProfiles
import com.example.data.Kpi
import com.example.data.LanguagePct
import com.example.data.MainViewModel
import com.example.ui.theme.CardBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkDark
import com.example.ui.theme.LineDivider
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.NegRed
import com.example.ui.theme.NeuGrey
import com.example.ui.theme.PaperBg
import com.example.ui.theme.PosGreen
import com.example.ui.theme.TintBlue
import com.example.ui.theme.TintGold
import com.example.data.SavedTranslation
import com.example.data.TranslationItem
import com.example.data.Voice
import com.example.data.WriterUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IzwiApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Observe state from ViewModel
    val currentClient by viewModel.currentClient.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val aiProvider by viewModel.aiProvider.collectAsState()
    val apiKeyOverride by viewModel.apiKeyOverride.collectAsState()

    val profile = ClientProfiles.profiles[currentClient] ?: ClientProfiles.profiles["kwanda"]!!
    val voices by viewModel.activeVoicesAndCustom.collectAsState()
    val voiceFilter by viewModel.voiceFilter.collectAsState()
    val savedTranslations by viewModel.savedTranslations.collectAsState()

    // Sheet / dialog states
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAddVoiceSheet by remember { mutableStateOf(false) }

    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        topBar = {
            Column(modifier = Modifier.background(PaperBg)) {
                // Main Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Brand / Logo
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavyPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "NK",
                                color = NavySecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    "Nkqubela ",
                                    color = InkDark,
                                    fontWeight = FontWeight.W700,
                                    fontSize = 17.sp
                                )
                                Text(
                                    "Izwi",
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.W700,
                                    fontSize = 17.sp
                                )
                            }
                            Text(
                                "Voice of SA Market",
                                color = NeuGrey,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Client selection & settings icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClientDropdownSelector(
                            currentClient = currentClient,
                            onClientSelected = { viewModel.selectClient(it) }
                        )

                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier
                                    .testTag("settings_button")
                                    .size(36.dp)
                                    .border(1.dp, LineDivider, RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = InkDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Tabs Row matching HTML
                val tabTitles = listOf(
                    "Dashboard" to "dashboard",
                    "Voice Stream" to "voices",
                    "Ask Izwi" to "ask",
                    "Message Writer" to "writer",
                    "Reputation" to "reputation"
                )
                val selectedTabIndex = tabTitles.indexOfFirst { it.second == currentTab }.coerceAtLeast(0)

                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = PaperBg,
                    contentColor = NavyPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            color = NavyPrimary,
                            height = 3.dp,
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex])
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tabTitles.forEachIndexed { index, (title, tag) ->
                        Tab(
                            selected = currentTab == tag,
                            onClick = { viewModel.selectTab(tag) },
                            text = {
                                Text(
                                    title,
                                    fontWeight = if (currentTab == tag) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("tab_${tag}")
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (currentTab == "dashboard" || currentTab == "voices") {
                FloatingActionButton(
                    onClick = { showAddVoiceSheet = true },
                    containerColor = NavyPrimary,
                    contentColor = NavySecondary,
                    modifier = Modifier
                        .testTag("add_custom_voice_fab")
                        .navigationBarsPadding(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Inject Voice")
                        Text("Inject Voice", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PaperBg)
                .padding(innerPadding)
        ) {
            // Live status hero banner
            HeroBanner(profile = profile)

            // Dynamic Tab Contents
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (currentTab) {
                    "dashboard" -> DashboardScreen(
                        profile = profile,
                        viewModel = viewModel,
                        voicesByClient = voices
                    )
                    "voices" -> VoiceStreamScreen(
                        profile = profile,
                        viewModel = viewModel,
                        allVoices = voices,
                        activeFilter = voiceFilter
                    )
                    "ask" -> AskIzwiScreen(
                        profile = profile,
                        viewModel = viewModel
                    )
                    "writer" -> MessageWriterScreen(
                        profile = profile,
                        viewModel = viewModel,
                        savedTranslations = savedTranslations
                    )
                    "reputation" -> ReputationScreen(
                        profile = profile
                    )
                }
            }
        }

        // --- Bottom Sheet: Model Settings ---
        if (showSettingsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSettingsSheet = false },
                sheetState = bottomSheetState,
                containerColor = CardBg,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                SettingsDrawerContent(
                    provider = aiProvider,
                    keyStr = apiKeyOverride,
                    onSave = { prov, key ->
                        viewModel.updateSettings(prov, key)
                        coroutineScope.launch {
                            bottomSheetState.hide()
                        }.invokeOnCompletion {
                            showSettingsSheet = false
                        }
                    },
                    onClose = {
                        coroutineScope.launch { bottomSheetState.hide() }.invokeOnCompletion {
                            showSettingsSheet = false
                        }
                    }
                )
            }
        }

        // --- Bottom Sheet: Inject Customer Voice ---
        if (showAddVoiceSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddVoiceSheet = false },
                sheetState = bottomSheetState,
                containerColor = CardBg,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                InjectVoiceBottomSheet(
                    clientName = profile.label,
                    onSubmit = { author, quote, lang, channel ->
                        viewModel.submitCustomVoice(author, quote, lang, channel)
                        Toast.makeText(context, "Voice feedback injected live!", Toast.LENGTH_SHORT).show()
                        coroutineScope.launch { bottomSheetState.hide() }.invokeOnCompletion {
                            showAddVoiceSheet = false
                        }
                    },
                    onClose = {
                        coroutineScope.launch { bottomSheetState.hide() }.invokeOnCompletion {
                            showAddVoiceSheet = false
                        }
                    }
                )
            }
        }
    }
}

// --- Dynamic Hero Banner ---
@Composable
fun HeroBanner(profile: ClientProfile) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(NavyPrimary, NavySecondary),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 1000f)
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    profile.heroTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    profile.heroSub + " sector: " + profile.sector,
                    color = Color(0xFFD7E3EF),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))

            // Pulse Live Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .background(Color(0x20FFFFFF), RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF5DD39E))
                )
                Text(
                    "Live Listening",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

// --- Client Selector Dropdown ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDropdownSelector(
    currentClient: String,
    onClientSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val clientOptions = listOf(
        "kwanda" to "Kwanda Retail",
        "khaya" to "Khaya Bank",
        "mthatha" to "City of Mthatha",
        "mazulu" to "MaZulu's Kitchen"
    )

    val activeLabel = clientOptions.firstOrNull { it.first == currentClient }?.second ?: "Choose..."

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(TintGold)
                .border(1.dp, LineDivider, RoundedCornerShape(99.dp))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                activeLabel,
                color = InkDark,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Expand dropdown",
                tint = NeuGrey,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CardBg)
        ) {
            clientOptions.forEach { (id, label) ->
                DropdownMenuItem(
                    text = { Text(label, fontSize = 13.sp, color = InkDark, fontWeight = FontWeight.Medium) },
                    onClick = {
                        onClientSelected(id)
                        expanded = false
                    }
                )
            }
        }
    }
}

// --- TAB 1: DASHBOARD ---
@Composable
fun DashboardScreen(
    profile: ClientProfile,
    viewModel: MainViewModel,
    voicesByClient: List<Voice>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. KPIs Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Row 1
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(kpi = profile.kpis[0], modifier = Modifier.weight(1f))
                    KpiCard(kpi = profile.kpis[1], modifier = Modifier.weight(1f))
                }
                // Row 2
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(kpi = profile.kpis[2], modifier = Modifier.weight(1f))
                    KpiCard(kpi = profile.kpis[3], modifier = Modifier.weight(1f))
                }
            }
        }

        // 2. Main split panel (Live voice feed list)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                border = BorderStroke(1.dp, LineDivider),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Live Voice Feed",
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        fontSize = 15.sp
                    )
                    Text(
                        "Real-time continuous feedback streams categorized dynamically.",
                        color = NeuGrey,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Top 4 voices
                    voicesByClient.take(4).forEachIndexed { i, voice ->
                        VoiceRow(voice = voice)
                        if (i < 3) Divider(modifier = Modifier.padding(vertical = 8.dp), color = LineDivider)
                    }

                    if (voicesByClient.isEmpty()) {
                        Text(
                            "No custom voices added yet. Tap 'Inject Voice' to test the engine!",
                            color = NeuGrey,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // 3. Sentiment weekly & spark trend
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                border = BorderStroke(1.dp, LineDivider),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Sentiment This Week",
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        fontSize = 15.sp
                    )
                    Text(
                        "Positive vs neutral vs negative representation.",
                        color = NeuGrey,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Percentage bars stacked row
                    StackedSentimentProgressBar(sentiment = profile.sentiment)

                    Spacer(modifier = Modifier.height(14.dp))

                    // Spark trend graph
                    Text(
                        "7-Day Trend Score",
                        color = InkDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SparklineChart(points = profile.sparkPoints, color = NavyPrimary)
                }
            }
        }

        // 4. Language of conversation (Donut & legend)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                border = BorderStroke(1.dp, LineDivider),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Language Analysis",
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        fontSize = 15.sp
                    )
                    Text(
                        "Customer home languages distribution ratios.",
                        color = NeuGrey,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DonutChart(languages = profile.langs)

                        Spacer(modifier = Modifier.width(16.dp))

                        // Legend column
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            profile.langs.take(5).forEach { lang ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(android.graphics.Color.parseColor(lang.colorHex)))
                                    )
                                    Text(
                                        lang.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "${lang.pct}%",
                                        fontSize = 11.sp,
                                        color = NeuGrey
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Hot topics
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                border = BorderStroke(1.dp, LineDivider),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Hot Topics",
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        fontSize = 15.sp
                    )
                    Text(
                        "Key issues or highlights repeated across streams.",
                        color = NeuGrey,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    profile.topics.forEachIndexed { i, topic ->
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(topic.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = InkDark)
                                    Text(topic.sub, fontSize = 10.sp, color = NeuGrey)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    topic.vol,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = NavyPrimary
                                )
                            }
                            if (i < profile.topics.size - 1) {
                                Divider(modifier = Modifier.padding(vertical = 4.dp), color = LineDivider)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 2: VOICE STREAM ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceStreamScreen(
    profile: ClientProfile,
    viewModel: MainViewModel,
    allVoices: List<Voice>,
    activeFilter: String
) {
    // Unique list of channels based on available voices
    val availableChannels = listOf("all") + allVoices.map { it.channel }.distinct()

    Column(modifier = Modifier.fillMaxSize()) {
        // Channel filter chips scroll row
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(PaperBg)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableChannels.forEach { channel ->
                val isSelected = activeFilter == channel
                val label = if (channel == "all") "All Channels" else "${getChannelIcon(channel)} $channel"

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (isSelected) NavyPrimary else TintGold)
                        .clickable { viewModel.setVoiceFilter(channel) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (isSelected) NavySecondary else GoldAccent,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Divider(color = LineDivider)

        // Filtered voices list
        val filteredVoices = if (activeFilter == "all") {
            allVoices
        } else {
            allVoices.filter { it.channel == activeFilter }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredVoices) { voice ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, LineDivider),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        VoiceRow(voice = voice)
                    }
                }
            }

            if (filteredVoices.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No voice items match this channel filter yet.",
                            color = NeuGrey,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 3: ASK IZWI AI ---
@Composable
fun AskIzwiScreen(
    profile: ClientProfile,
    viewModel: MainViewModel
) {
    val query by viewModel.askQuery.collectAsState()
    val askState by viewModel.askState.collectAsState()
    val suggestionChips = ClientProfiles.askSuggestionsFor(profile.id)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Banner Tip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CardBg)
                .border(1.dp, LineDivider, RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Tip",
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        "South African NLP Engine Tip",
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary,
                        fontSize = 12.sp
                    )
                    Text(
                        "Ask Izwi in plain language about checkout feedback, app diagnostics, fraud levels, or requests. Dynamic prompts cross-analyze live structures using our local Gemini integrations.",
                        color = InkDark,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Search Grid Box
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.updateAskQuery(it) },
            placeholder = { Text("Ask Izwi anything... e.g., what's the water outage complaint this week?", fontSize = 13.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ask_izwi_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg,
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = LineDivider
            ),
            trailingIcon = {
                IconButton(
                    onClick = { viewModel.executeAsk() },
                    modifier = Modifier.testTag("ask_izwi_submit")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Submit Ask",
                        tint = NavyPrimary
                    )
                }
            }
        )

        // Suggestion Chips (Flow Row for wraps)
        FlowRowLayout {
            suggestionChips.forEach { suggestion ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(TintGold)
                        .border(1.dp, LineDivider, RoundedCornerShape(99.dp))
                        .clickable {
                            viewModel.updateAskQuery(suggestion)
                            viewModel.executeAsk()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        suggestion,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = NavyPrimary
                    )
                }
            }
        }

        // Response Render
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBg),
            border = BorderStroke(1.dp, LineDivider),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Izwi Response Hub",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = NavyPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                when (val state = askState) {
                    is AskUiState.Idle -> {
                        Text(
                            "Type a question above or select a hot suggestion chip. Izwi will search the live South African listening repository to map insights and suggest critical mitigation vectors.",
                            color = NeuGrey,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    is AskUiState.Loading -> {
                        // Custom Animated skeleton/loading lines
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Izwi is translating and indexing files...", color = NavyPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Box(modifier = Modifier.fillMaxWidth(0.9f).height(12.dp).background(Color(0xFFECEFF3), RoundedCornerShape(4.dp)))
                            Box(modifier = Modifier.fillMaxWidth(0.75f).height(12.dp).background(Color(0xFFECEFF3), RoundedCornerShape(4.dp)))
                            Box(modifier = Modifier.fillMaxWidth(0.85f).height(12.dp).background(Color(0xFFECEFF3), RoundedCornerShape(4.dp)))
                            Box(modifier = Modifier.fillMaxWidth(0.6f).height(12.dp).background(Color(0xFFECEFF3), RoundedCornerShape(4.dp)))
                        }
                    }
                    is AskUiState.Success -> {
                        Text(
                            state.response,
                            color = InkDark,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    is AskUiState.Error -> {
                        Column {
                            Text(
                                "Could not process request", 
                                color = NegRed, 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 13.sp
                            )
                            Text(
                                state.message,
                                color = NeuGrey,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 4: MULTILINGUAL MESSAGE WRITER ---
@Composable
fun MessageWriterScreen(
    profile: ClientProfile,
    viewModel: MainViewModel,
    savedTranslations: List<SavedTranslation>
) {
    val context = LocalContext.current
    val inputText by viewModel.writerInputText.collectAsState()
    val purpose by viewModel.writerPurpose.collectAsState()
    val audience by viewModel.writerAudience.collectAsState()
    val channel by viewModel.writerChannel.collectAsState()
    val selectedLangs by viewModel.selectedLanguages.collectAsState()
    val writerState by viewModel.writerState.collectAsState()

    val allSAOfficialLangs = listOf(
        "English", "isiZulu", "isiXhosa", "Afrikaans", "Sesotho", 
        "Sepedi", "Setswana", "Xitsonga", "Tshivenda", "siSwati", "isiNdebele"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Tips Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CardBg)
                .border(1.dp, LineDivider, RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Tip",
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        "Multilingual Translation & Phrasing",
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary,
                        fontSize = 12.sp
                    )
                    Text(
                        "Compose a communication update in any language. Izwi translates, adapts, and rates target messages across SA's official languages with compliance and POPIA checks.",
                        color = InkDark,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Main input card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBg),
            border = BorderStroke(1.dp, LineDivider),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Write New Communication", fontWeight = FontWeight.Bold, color = InkDark, fontSize = 14.sp)

                // Select communication purpose dropdown
                Column {
                    Text("PURPOSE OF THE MESSAGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeuGrey)
                    Spacer(modifier = Modifier.height(2.dp))
                    PurposeDropdown(
                        selected = purpose,
                        onSelected = { viewModel.updateWriterPurpose(it) }
                    )
                }

                // Channel Selector
                Column {
                    Text("TARGET PUBLIC CHANNEL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeuGrey)
                    Spacer(modifier = Modifier.height(2.dp))
                    ChannelDropdown(
                        selected = channel,
                        onSelected = { viewModel.updateWriterChannel(it) }
                    )
                }

                // Audience Input
                OutlinedTextField(
                    value = audience,
                    onValueChange = { viewModel.updateWriterAudience(it) },
                    label = { Text("Target Audience Profile (e.g. township commuters)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = LineDivider
                    )
                )

                // Languages Selection Flow Grid
                Column {
                    Text("SELECT REWRITE LANGUAGES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeuGrey)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRowLayout {
                        allSAOfficialLangs.forEach { lang ->
                            val isSelected = selectedLangs.contains(lang)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (isSelected) NavyPrimary else TintGold)
                                    .clickable { viewModel.toggleLanguage(lang) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    lang,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) NavySecondary else GoldAccent
                                )
                            }
                        }
                    }
                }

                // Message Text Area
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { viewModel.updateWriterInputText(it) },
                    placeholder = { Text("Write your message here in whatever language is easiest. Izwi adapts and translates automatically...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("writer_message_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = LineDivider
                    )
                )

                Button(
                    onClick = { viewModel.executeTranslation() },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("writer_translate_button")
                ) {
                    Text("Translate & Adapt Message", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Active output versions card index
        Text("Translations & Predictions", fontWeight = FontWeight.Bold, color = InkDark, fontSize = 13.sp)

        when (val state = writerState) {
            is WriterUiState.Idle -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, LineDivider),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("Construct a custom prompt and click above to see output translations.", color = NeuGrey, fontSize = 12.sp)
                    }
                }
            }
            is WriterUiState.Loading -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(2) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                            border = BorderStroke(1.dp, LineDivider),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(modifier = Modifier.width(80.dp).height(14.dp).background(LineDivider, RoundedCornerShape(4.dp)))
                                    Box(modifier = Modifier.width(100.dp).height(14.dp).background(LineDivider, RoundedCornerShape(4.dp)))
                                }
                                Box(modifier = Modifier.fillMaxWidth(0.9f).height(12.dp).background(LineDivider, RoundedCornerShape(4.dp)))
                                Box(modifier = Modifier.fillMaxWidth(0.75f).height(12.dp).background(LineDivider, RoundedCornerShape(4.dp)))
                            }
                        }
                    }
                }
            }
            is WriterUiState.Success -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.translations.forEach { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                            border = BorderStroke(1.dp, LineDivider),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Header: Language details + Scores
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.lang, fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 14.sp)

                                    // Metric Indicators
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        BadgeMetric(label = item.tone, color = Color(0xFF8A6A2B))
                                        BadgeMetric(label = item.reading_level, color = NavySecondary)
                                        BadgeMetric(
                                            label = item.predicted_sentiment,
                                            color = when {
                                                item.predicted_sentiment.contains("pos") -> PosGreen
                                                item.predicted_sentiment.contains("neg") -> NegRed
                                                else -> NeuGrey
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    item.text,
                                    color = InkDark,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Quick Actions: Save translation to Room
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = {
                                            viewModel.saveMessageTranslation(
                                                item = item,
                                                original = inputText,
                                                channel = channel,
                                                purpose = purpose
                                            )
                                            Toast.makeText(context, "Saved to Compliance Audit!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Save translation",
                                            tint = NavyPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is WriterUiState.Error -> {
                Text(state.message, color = NegRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // --- SECTION: SAVED MESSAGES (POPIA Compliance Audit list) ---
        if (savedTranslations.isNotEmpty()) {
            Divider(color = LineDivider, modifier = Modifier.padding(vertical = 10.dp))
            Text("Compliance & Notice Repository", fontWeight = FontWeight.Bold, color = InkDark, fontSize = 14.sp)

            savedTranslations.forEach { saved ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = BorderStroke(1.dp, LineDivider),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(saved.lang, fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 12.sp)
                                Text("Purpose: ${saved.purpose} | Channel: ${saved.channel}", fontSize = 10.sp, color = NeuGrey)
                            }
                            IconButton(onClick = { viewModel.deleteSavedTranslation(saved.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NegRed, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(saved.translatedText, fontSize = 12.sp, color = InkDark, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

// --- TAB 5: REPUTATION INDEX ---
@Composable
fun ReputationScreen(
    profile: ClientProfile
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Reputation Index Score Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBg),
            border = BorderStroke(1.dp, LineDivider),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Reputation Index", fontWeight = FontWeight.Bold, color = InkDark, fontSize = 15.sp)
                Text("A blended index mapping compliance, delay ratios, and language options.", color = NeuGrey, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "${profile.repScore}",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyPrimary,
                            lineHeight = 44.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (profile.repDelta >= 0) Color(0x3D00A86B) else Color(0x3DFF8A8A))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "${if (profile.repDelta >= 0) "+" else ""}${profile.repDelta}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (profile.repDelta >= 0) PosGreen else NegRed
                                )
                            }
                            Text("vs last week", color = NeuGrey, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // historical graph
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Weekly Trend History", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        SparklineChart(points = profile.repSpark, color = NavySecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Breakdown list progress bars
                profile.repBars.forEach { subItem ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(subItem.name, fontSize = 12.sp, color = InkDark, fontWeight = FontWeight.Medium)
                            Text("${subItem.value}", fontSize = 12.sp, color = NeuGrey, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(LineDivider)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(subItem.value / 100f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(NavyPrimary)
                            )
                        }
                    }
                }
            }
        }

        // Competitor indexes table
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBg),
            border = BorderStroke(1.dp, LineDivider),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Competitor Analysis", fontWeight = FontWeight.Bold, color = InkDark, fontSize = 15.sp)
                Text("Comparative indicators pulled solely from public feeds.", color = NeuGrey, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(12.dp))

                profile.competitors.forEachIndexed { idx, comp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(comp.name, fontSize = 12.sp, color = InkDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))

                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(LineDivider)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(comp.value / 100f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(NavySecondary)
                                )
                            }
                            Text(
                                "${comp.value}",
                                fontSize = 13.sp,
                                color = NavyPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(28.dp)
                            )
                        }
                    }
                    if (idx < profile.competitors.size - 1) {
                        Divider(color = LineDivider, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }
    }
}

// --- COMPOSE CORE SUB-COMPONENTS ---

@Composable
fun KpiCard(kpi: Kpi, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, LineDivider)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                kpi.label,
                fontSize = 11.sp,
                color = NeuGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    kpi.value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkDark
                )
                if (kpi.trend != "none") {
                    Text(
                        if (kpi.trend == "up") "↑" else "↓",
                        color = if (kpi.trend == "up") PosGreen else NegRed,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                kpi.sub,
                fontSize = 10.sp,
                color = NeuGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StackedSentimentProgressBar(sentiment: com.example.data.Sentiment) {
    val total = sentiment.pos + sentiment.neu + sentiment.neg
    val posRatio = if (total > 0) sentiment.pos.toFloat() / total else 0f
    val neuRatio = if (total > 0) sentiment.neu.toFloat() / total else 0f
    val negRatio = if (total > 0) sentiment.neg.toFloat() / total else 0f

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color(0xFFEDF0F3))
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (posRatio > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(posRatio)
                            .background(PosGreen)
                    )
                }
                if (neuRatio > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(neuRatio)
                            .background(Color(0xFFC1C5CC))
                    )
                }
                if (negRatio > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(negRatio)
                            .background(NegRed)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BadgeMetric(label = "Positive ${sentiment.pos}%", color = PosGreen)
            BadgeMetric(label = "Neutral ${sentiment.neu}%", color = NeuGrey)
            BadgeMetric(label = "Negative ${sentiment.neg}%", color = NegRed)
        }
    }
}

@Composable
fun VoiceRow(voice: Voice) {
    val initials = voice.author.split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .map { it[0] }
        .take(2)
        .joinToString("")
        .uppercase()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Initials avatar circle
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(TintBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                initials.ifEmpty { "CO" },
                fontWeight = FontWeight.Bold,
                color = NavyPrimary,
                fontSize = 12.sp
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            // Meta details row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    voice.author,
                    fontWeight = FontWeight.Bold,
                    color = InkDark,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .border(1.dp, LineDivider, RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        "${getChannelIcon(voice.channel)} ${voice.channel}",
                        fontSize = 9.sp,
                        color = NeuGrey,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .border(1.dp, LineDivider, RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        voice.lang,
                        fontSize = 9.sp,
                        color = NeuGrey,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                // Custom flag badge
                if (voice.isCustom) {
                    Box(
                        modifier = Modifier
                            .background(TintGold, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "LIVE INJECT",
                            fontSize = 8.sp,
                            color = Color(0xFF8A6A2B),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(voice.ago, fontSize = 9.sp, color = NeuGrey)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Text Quote
            Text(
                "\"${voice.quote}\"",
                fontSize = 13.sp,
                color = InkDark,
                lineHeight = 16.sp
            )

            // English machine translation if not English
            if (voice.trans.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "“${voice.trans}”",
                    color = NeuGrey,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun BadgeMetric(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            label.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}

// --- CANVAS GRAPH DRAWINGS ---

@Composable
fun SparklineChart(points: List<Float>, color: Color) {
    Canvas(
        modifier = Modifier
            .height(55.dp)
            .fillMaxWidth()
    ) {
        if (points.size < 2) return@Canvas

        val w = size.width
        val h = size.height
        val min = points.minOrNull() ?: 0f
        val max = points.maxOrNull() ?: 1f
        val range = if (max == min) 1f else max - min

        val step = w / (points.size - 1)
        val pointsCoordinates = points.mapIndexed { idx, value ->
            Offset(
                x = idx * step,
                y = h - ((value - min) / range) * h
            )
        }

        val path = Path().apply {
            moveTo(pointsCoordinates[0].x, pointsCoordinates[0].y)
            for (i in 1 until pointsCoordinates.size) {
                lineTo(pointsCoordinates[i].x, pointsCoordinates[i].y)
            }
        }

        // Draw background gradient brush
        val alphaGradientPath = Path().apply {
            moveTo(0f, h)
            for (pt in pointsCoordinates) {
                lineTo(pt.x, pt.y)
            }
            lineTo(w, h)
            close()
        }

        drawPath(
            path = alphaGradientPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.15f), Color.Transparent),
                startY = 0f,
                endY = h
            )
        )

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw small indicator circles at point vertices
        pointsCoordinates.forEach { pt ->
            drawCircle(color = color, radius = 2.5.dp.toPx(), center = pt)
        }
    }
}

@Composable
fun DonutChart(languages: List<LanguagePct>) {
    val total = languages.sumOf { it.pct }
    if (total == 0) return

    Canvas(modifier = Modifier.size(110.dp)) {
        val w = size.width
        val h = size.height
        val radius = size.minDimension / 2
        val strokeWidth = 14.dp.toPx()

        var currentAngle = -90f

        languages.forEach { lang ->
            val sweepAngle = (lang.pct.toFloat() / total) * 360f
            val color = Color(android.graphics.Color.parseColor(lang.colorHex))

            drawArc(
                color = color,
                startAngle = currentAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth),
                size = Size(w - strokeWidth, h - strokeWidth),
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
            )

            currentAngle += sweepAngle
        }
    }
}

// --- DROPDOWNS & LAYOUT UTILS ---

@Composable
fun PurposeDropdown(selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        "Apology for service outage",
        "Promotion announcement",
        "Public notice",
        "Customer thank you",
        "Warning / safety notice",
        "Recruitment"
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkDark)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = NeuGrey)
            }
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, fontSize = 13.sp) },
                    onClick = {
                        onSelected(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ChannelDropdown(selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val channels = listOf(
        "SMS", "WhatsApp", "Facebook post", "X post", 
        "Instagram caption", "Email subject line", "Printed notice", "Radio announcement"
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkDark)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = NeuGrey)
            }
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
            channels.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, fontSize = 13.sp) },
                    onClick = {
                        onSelected(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRowLayout(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        content()
    }
}

// --- SETTINGS SHEET ---
@Composable
fun SettingsDrawerContent(
    provider: String,
    keyStr: String,
    onSave: (String, String) -> Unit,
    onClose: () -> Unit
) {
    var selectedProvider by remember { mutableStateOf(provider) }
    var apiKeyText by remember { mutableStateOf(keyStr) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Izwi AI Settings", fontWeight = FontWeight.Bold, color = InkDark, fontSize = 17.sp)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = NeuGrey)
            }
        }

        Text(
            "Ask Izwi and the Multilingual Writer can execute queries directly using a live AI model. Provide an API key to switch from offline preloaded dataset results to active modeling.",
            fontSize = 12.sp,
            color = NeuGrey,
            lineHeight = 16.sp
        )

        // Select AI Mode
        Column {
            Text("AI SERVICE PROVIDER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeuGrey)
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { selectedProvider = "demo" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedProvider == "demo") NavyPrimary else Color.Transparent,
                        contentColor = if (selectedProvider == "demo") NavySecondary else InkDark
                    ),
                    border = BorderStroke(1.dp, if (selectedProvider == "demo") NavyPrimary else LineDivider)
                ) {
                    Text("Demo Mode", fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = { selectedProvider = "gemini" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedProvider == "gemini") NavyPrimary else Color.Transparent,
                        contentColor = if (selectedProvider == "gemini") NavySecondary else InkDark
                    ),
                    border = BorderStroke(1.dp, if (selectedProvider == "gemini") NavyPrimary else LineDivider)
                ) {
                    Text("Live Gemini", fontSize = 13.sp)
                }
            }
        }

        // Key inputs if Gemini
        if (selectedProvider == "gemini") {
            OutlinedTextField(
                value = apiKeyText,
                onValueChange = { apiKeyText = it },
                label = { Text("Gemini API Key") },
                placeholder = { Text("paste your AI key securely here...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("api_key_override_input"),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NavyPrimary,
                    unfocusedBorderColor = LineDivider
                )
            )
            Text(
                "Security Notice: Storing credentials on-device is only for prototyping. Always use a secure backend in production configurations.",
                color = GoldAccent,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel", fontSize = 13.sp)
            }
            Button(
                onClick = { onSave(selectedProvider, apiKeyText) },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                modifier = Modifier
                    .weight(1f)
                    .testTag("save_settings_button")
            ) {
                Text("Save Configuration", fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
    }
}

// --- CUSTOM CUSTOMER VOICE SHEET ---
@Composable
fun InjectVoiceBottomSheet(
    clientName: String,
    onSubmit: (String, String, String, String) -> Unit,
    onClose: () -> Unit
) {
    var author by remember { mutableStateOf("") }
    var quote by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf("English") }
    var channel by remember { mutableStateOf("WhatsApp") }

    val languages = listOf("English", "isiZulu", "isiXhosa", "Afrikaans", "Sesotho")
    val channels = listOf("WhatsApp", "X", "Facebook", "Google Reviews", "Hellopeter")

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Inject Customer Voice", fontWeight = FontWeight.Bold, color = InkDark, fontSize = 17.sp)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = NeuGrey)
            }
        }

        Text(
            "Test model evaluation pipelines dynamically! Insert a user review on behalf of $clientName. The local sentiment indexer instantly maps translations.",
            fontSize = 12.sp,
            color = NeuGrey,
            lineHeight = 16.sp
        )

        OutlinedTextField(
            value = author,
            onValueChange = { author = it },
            label = { Text("Author Name / Initials") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = LineDivider
            )
        )

        // Select Language flow row
        Column {
            Text("CUSTOMER SPEECH LANGUAGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeuGrey)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRowLayout {
                languages.forEach { l ->
                    val isSel = lang == l
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (isSel) NavyPrimary else TintGold)
                            .clickable { lang = l }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(l, fontSize = 11.sp, color = if (isSel) NavySecondary else GoldAccent)
                    }
                }
            }
        }

        // Select Channel
        Column {
            Text("SENDER SOCIAL CHANNEL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeuGrey)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRowLayout {
                channels.forEach { ch ->
                    val isSel = channel == ch
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (isSel) NavyPrimary else TintGold)
                            .clickable { channel = ch }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(ch, fontSize = 11.sp, color = if (isSel) NavySecondary else GoldAccent)
                    }
                }
            }
        }

        // Quote Content input
        OutlinedTextField(
            value = quote,
            onValueChange = { quote = it },
            label = { Text("What the customer said (quote content)") },
            placeholder = { Text("e.g., 'Ndiyathanda inkonzo yakho kodwa kuye kwakho ukulibaziseka'...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(85.dp)
                .testTag("inject_voice_input"),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = LineDivider
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) {
                Text("Cancel", fontSize = 13.sp)
            }
            Button(
                onClick = {
                    if (quote.trim().isNotEmpty()) {
                        onSubmit(author, quote, lang, channel)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                modifier = Modifier
                    .weight(1f)
                    .testTag("inject_voice_submit")
            ) {
                Text("Submit Review", fontSize = 13.sp)
            }
        }
    }
}

// --- HELPER STRINGS MAPPING ---

fun getChannelIcon(channel: String): String {
    return when (channel.trim()) {
        "Hellopeter" -> "📮"
        "X" -> "𝕏"
        "Facebook" -> "📘"
        "WhatsApp" -> "💬"
        "Instagram" -> "📸"
        "Google Reviews" -> "⭐"
        "Radio call in" -> "📻"
        "Email" -> "✉️"
        else -> "•"
    }
}

// Border Stroke Custom Helper for Android older SDKs
fun BorderStroke(width: Dp, color: Color) = androidx.compose.foundation.BorderStroke(width, SolidColor(color))
