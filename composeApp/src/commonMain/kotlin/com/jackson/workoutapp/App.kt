package com.jackson.workoutapp

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.jackson.workoutapp.generated.Res
import com.jackson.workoutapp.generated.botanical_corner
import com.jackson.workoutapp.generated.empty_still_life
import com.jackson.workoutapp.generated.fraunces
import com.jackson.workoutapp.generated.fraunces_italic
import com.jackson.workoutapp.generated.hanken_grotesk
import com.jackson.workoutapp.generated.paper_background
import com.jackson.workoutapp.generated.timer_halo
import com.jackson.workoutapp.generated.zanshin_mark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private enum class Screen {
    Today,
    Schedule,
    Progress,
    CreatePlan,
    Settings,
    WorkoutPlayer,
}

private data class NavItem(
    val screen: Screen,
    val label: String,
    val icon: NavIcon,
)

private enum class NavIcon {
    Sun,
    Roof,
    Sprout,
    Lotus,
}

private enum class SessionFabState {
    Ready,
    Complete,
    Rest,
}

private val Paper = Color(0xFFF1ECE0)
private val PaperDeep = Color(0xFFE7E0D0)
private val Rice = Color(0xFFFBF8F1)
private val RiceMuted = Color(0xFFF5F1E7)
private val Pine = Color(0xFF2C372A)
private val Cedar = Color(0xFF3E4B36)
private val Moss = Color(0xFF566B45)
private val Sage = Color(0xFF93A07F)
private val SageDeep = Color(0xFF74835F)
private val Ochre = Color(0xFFBD8E4C)
private val Ink = Color(0xFF2A2922)
private val InkSoft = Color(0xFF5C5A4E)
private val InkFaint = Color(0xFF8F8C7C)
private val Line = Color(0x1A2E3A2C)
private val LineSoft = Color(0x102E3A2C)

private val AppColors: ColorScheme = lightColorScheme(
    primary = Pine,
    secondary = Moss,
    tertiary = Ochre,
    background = Paper,
    surface = Rice,
    surfaceVariant = RiceMuted,
    outline = Line,
    onBackground = Ink,
    onSurface = Ink,
    onPrimary = Color.White,
    onSecondary = Color.White,
)

// Brand typefaces (bundled, OFL): Fraunces for display/numerals, Hanken Grotesk for body.
// Exposed via CompositionLocal so any composable can reach the display face for headings.
private data class BrandFonts(val display: FontFamily, val body: FontFamily)

private val LocalFonts = staticCompositionLocalOf {
    BrandFonts(FontFamily.Serif, FontFamily.SansSerif)
}

@Composable
private fun rememberBrandFonts(): BrandFonts {
    val display = FontFamily(
        Font(Res.font.fraunces, FontWeight.Light),
        Font(Res.font.fraunces, FontWeight.Normal),
        Font(Res.font.fraunces, FontWeight.Medium),
        Font(Res.font.fraunces, FontWeight.SemiBold),
        Font(Res.font.fraunces_italic, FontWeight.Light, FontStyle.Italic),
        Font(Res.font.fraunces_italic, FontWeight.Normal, FontStyle.Italic),
    )
    val body = FontFamily(
        Font(Res.font.hanken_grotesk, FontWeight.Normal),
        Font(Res.font.hanken_grotesk, FontWeight.Medium),
        Font(Res.font.hanken_grotesk, FontWeight.SemiBold),
        Font(Res.font.hanken_grotesk, FontWeight.Bold),
    )
    return BrandFonts(display, body)
}

@Composable
private fun appTypography(fonts: BrandFonts): Typography = Typography(
    displayLarge = TextStyle(fontFamily = fonts.display, fontWeight = FontWeight.Light, color = Pine),
    headlineLarge = TextStyle(fontFamily = fonts.display, fontWeight = FontWeight.Light, color = Pine),
    headlineMedium = TextStyle(fontFamily = fonts.display, fontWeight = FontWeight.Normal, color = Pine),
    titleLarge = TextStyle(fontFamily = fonts.display, fontWeight = FontWeight.Normal, color = Pine),
    titleMedium = TextStyle(fontFamily = fonts.body, fontWeight = FontWeight.SemiBold, color = Ink),
    bodyLarge = TextStyle(fontFamily = fonts.body, color = Ink),
    bodyMedium = TextStyle(fontFamily = fonts.body, color = InkSoft),
    labelLarge = TextStyle(fontFamily = fonts.body, fontWeight = FontWeight.SemiBold),
)

@Composable
fun App(storage: AppStorage) {
    val repository = remember(storage) { WorkoutRepository(storage) }
    var data by remember { mutableStateOf(repository.load()) }
    var screen by remember { mutableStateOf(if (data.profile == null) Screen.Settings else Screen.Today) }
    var activeWorkout by remember { mutableStateOf<WorkoutDefinition?>(null) }

    fun persist(next: LocalData) {
        data = next
        repository.save(next)
    }

    fun activateProgram(config: ProgramConfig) {
        persist(ProgramLibrary.activate(data, config, Clock.System.now().toEpochMilliseconds()))
    }

    val fonts = rememberBrandFonts()
    CompositionLocalProvider(
        LocalFonts provides fonts,
        LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = fonts.body, color = Ink),
    ) {
    MaterialTheme(colorScheme = AppColors, typography = appTypography(fonts)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (data.profile == null) {
                SetupScreen(
                    onSave = { profile ->
                        val starterProgram = StarterProgramFactory.create(profile)
                        persist(
                            LocalData(
                                profile = profile,
                                activeProgram = starterProgram,
                                savedPrograms = ProgramLibrary.remember(
                                    emptyList(),
                                    starterProgram,
                                    Clock.System.now().toEpochMilliseconds(),
                                ),
                            ),
                        )
                        screen = Screen.Today
                    },
                )
            } else {
                val todayWorkout = ScheduleResolver.today(data.activeProgram).workout
                val doneToday = data.logs.any { isToday(it.completedAtEpochMillis) }
                val resumeWorkout = data.inProgressSession?.let { session ->
                    data.activeProgram?.workouts?.firstOrNull { it.id == session.workoutId }
                }
                val snackbarHostState = remember { SnackbarHostState() }
                fun startWorkout(workout: WorkoutDefinition) {
                    activeWorkout = workout
                    screen = Screen.WorkoutPlayer
                }
                val fabState = when {
                    resumeWorkout != null -> SessionFabState.Ready
                    todayWorkout == null -> SessionFabState.Rest
                    doneToday -> SessionFabState.Complete
                    else -> SessionFabState.Ready
                }
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        // The player owns the whole screen: showing the nav there made one
                        // stray tap silently discard the session.
                        if (screen != Screen.WorkoutPlayer) {
                            BottomNav(
                                screen = screen,
                                onSelect = { screen = it },
                                fabState = fabState,
                                fabLabel = if (resumeWorkout != null) "Resume" else null,
                                onFab = {
                                    when {
                                        resumeWorkout != null -> startWorkout(resumeWorkout)
                                        fabState == SessionFabState.Ready && todayWorkout != null -> startWorkout(todayWorkout)
                                        else -> screen = Screen.Today
                                    }
                                },
                            )
                        }
                    },
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .backgroundPaper()
                            .padding(padding),
                    ) {
                        val onProfile = { screen = Screen.Settings }
                        when (screen) {
                            Screen.Today -> TodayScreen(
                                data = data,
                                doneToday = doneToday,
                                resumeWorkout = resumeWorkout,
                                onResume = { resumeWorkout?.let(::startWorkout) },
                                onDiscardSession = { persist(data.copy(inProgressSession = null)) },
                                onStartWorkout = ::startWorkout,
                                onCreatePlan = { screen = Screen.CreatePlan },
                                onProfile = onProfile,
                            )

                            Screen.Schedule -> ScheduleScreen(
                                data = data,
                                snackbarHostState = snackbarHostState,
                                onStart = ::startWorkout,
                                onActivateProgram = ::activateProgram,
                                onProfile = onProfile,
                            )
                            Screen.Progress -> ProgressScreen(
                                logs = data.logs,
                                units = data.profile?.preferredUnits ?: UnitSystem.Imperial,
                                onProfile = onProfile,
                            )
                            Screen.CreatePlan -> CreatePlanScreen(
                                currentData = data,
                                snackbarHostState = snackbarHostState,
                                onProfile = onProfile,
                                onAdvisorBriefChange = { brief -> persist(data.copy(advisorBrief = brief)) },
                                onActivate = { config ->
                                    activateProgram(config)
                                    screen = Screen.Today
                                },
                            )

                            Screen.Settings -> SetupScreen(
                                existing = data.profile,
                                dataJson = remember(data) { StorageJson.encodeToString(LocalData.serializer(), data) },
                                onRestore = { restored ->
                                    persist(restored)
                                    screen = Screen.Today
                                },
                                onReset = { persist(LocalData()) },
                                onClose = { screen = Screen.Today },
                                onSave = { profile ->
                                    val previous = data.profile
                                    var program = data.activeProgram ?: StarterProgramFactory.create(profile)
                                    if (previous != null && data.activeProgram != null && profile.workoutDays != previous.workoutDays) {
                                        program = ProgramTransforms.remapSchedule(program, profile.workoutDays)
                                    }
                                    var logs = data.logs
                                    var savedPrograms = data.savedPrograms
                                    if (previous != null && previous.preferredUnits != profile.preferredUnits) {
                                        program = ProgramTransforms.convertWeights(program, previous.preferredUnits, profile.preferredUnits)
                                        logs = ProgramTransforms.convertLogWeights(logs, previous.preferredUnits, profile.preferredUnits)
                                        savedPrograms = ProgramTransforms.convertSavedWeights(savedPrograms, previous.preferredUnits, profile.preferredUnits)
                                    }
                                    persist(
                                        data.copy(
                                            profile = profile,
                                            activeProgram = program,
                                            savedPrograms = ProgramLibrary.remember(
                                                savedPrograms,
                                                program,
                                                Clock.System.now().toEpochMilliseconds(),
                                            ),
                                            logs = logs,
                                        ),
                                    )
                                    screen = Screen.Today
                                },
                            )

                            Screen.WorkoutPlayer -> activeWorkout?.let { workout ->
                                WorkoutPlayerScreen(
                                    program = data.activeProgram,
                                    workout = workout,
                                    units = data.profile?.preferredUnits ?: UnitSystem.Imperial,
                                    initialSession = data.inProgressSession?.takeIf { it.workoutId == workout.id },
                                    onSessionChange = { session -> persist(data.copy(inProgressSession = session)) },
                                    onFinish = { log ->
                                        persist(data.copy(logs = data.logs + log, inProgressSession = null))
                                        activeWorkout = null
                                        screen = Screen.Progress
                                    },
                                    onCancel = {
                                        persist(data.copy(inProgressSession = null))
                                        activeWorkout = null
                                        screen = Screen.Today
                                    },
                                )
                            } ?: TodayScreen(
                                data = data,
                                doneToday = doneToday,
                                resumeWorkout = resumeWorkout,
                                onResume = { resumeWorkout?.let(::startWorkout) },
                                onDiscardSession = { persist(data.copy(inProgressSession = null)) },
                                onStartWorkout = ::startWorkout,
                                onCreatePlan = { screen = Screen.CreatePlan },
                                onProfile = onProfile,
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glow: Boolean = false,
    leadingPlay: Boolean = false,
) {
    val shape = RoundedCornerShape(18.dp)
    // The one warm "brushstroke": a slow breathing ochre glow, reserved for the main CTA.
    val glowAlpha by if (glow) {
        rememberInfiniteTransition(label = "glow").animateFloat(
            initialValue = 0.18f,
            targetValue = 0.40f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "glowAlpha",
        )
    } else {
        remember { mutableStateOf(0f) }
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Moss, Pine)), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 17.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (glow) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Ochre.copy(alpha = glowAlpha), Color.Transparent),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.maxDimension * 0.55f,
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width / 2f, size.height / 2f),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingPlay) {
                Canvas(modifier = Modifier.size(13.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.12f, 0f)
                        lineTo(size.width, size.height / 2f)
                        lineTo(size.width * 0.12f, size.height)
                        close()
                    }
                    drawPath(path, Paper)
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text.uppercase(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.7.sp,
                color = Paper,
            )
        }
    }
}

@Composable
private fun AppOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Line),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Cedar,
            containerColor = Color.Transparent,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 15.dp, horizontal = 18.dp),
    ) {
        Text(text.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
    }
}

@Composable
private fun BottomNav(
    screen: Screen,
    onSelect: (Screen) -> Unit,
    fabState: SessionFabState,
    fabLabel: String? = null,
    onFab: () -> Unit,
) {
    Surface(color = Rice, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            NavTab(NavItem(Screen.Today, "Today", NavIcon.Sun), screen, onSelect, Modifier.weight(1f))
            NavTab(NavItem(Screen.Schedule, "Plan", NavIcon.Roof), screen, onSelect, Modifier.weight(1f))
            StartSessionFab(state = fabState, labelOverride = fabLabel, onClick = onFab, modifier = Modifier.weight(1f))
            NavTab(NavItem(Screen.Progress, "Progress", NavIcon.Sprout), screen, onSelect, Modifier.weight(1f))
            NavTab(NavItem(Screen.CreatePlan, "Create", NavIcon.Lotus), screen, onSelect, Modifier.weight(1f))
        }
    }
}

@Composable
private fun NavTab(item: NavItem, screen: Screen, onSelect: (Screen) -> Unit, modifier: Modifier = Modifier) {
    val selected = item.screen == screen
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelect(item.screen) }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NavIconMark(icon = item.icon, selected = selected, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            item.label.uppercase(),
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            color = if (selected) Pine else InkFaint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        )
        Spacer(Modifier.height(3.dp))
        // active marker: a small ochre dot
        Canvas(Modifier.size(4.dp)) {
            if (selected) drawCircle(Ochre)
        }
    }
}

@Composable
private fun StartSessionFab(
    state: SessionFabState,
    labelOverride: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bloomProgress by animateFloatAsState(
        targetValue = if (state == SessionFabState.Ready) 1f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "sessionLotusBloom",
    )
    val breathAlpha by if (state == SessionFabState.Ready) {
        rememberInfiniteTransition(label = "sessionFabBreath").animateFloat(
            initialValue = 0.16f,
            targetValue = 0.34f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "sessionFabBreathAlpha",
        )
    } else {
        remember { mutableStateOf(0f) }
    }
    val label = labelOverride ?: when (state) {
        SessionFabState.Ready -> "Start"
        SessionFabState.Complete -> "Done"
        SessionFabState.Rest -> "Rest"
    }
    val iconColor = if (state == SessionFabState.Rest) Cedar else Paper
    val labelColor = when (state) {
        SessionFabState.Ready -> Pine
        SessionFabState.Complete -> SageDeep
        SessionFabState.Rest -> InkFaint
    }
    val buttonBrush = when (state) {
        SessionFabState.Ready -> Brush.verticalGradient(listOf(Moss, Pine))
        SessionFabState.Complete -> Brush.verticalGradient(listOf(SageDeep, Cedar))
        SessionFabState.Rest -> Brush.verticalGradient(listOf(RiceMuted, PaperDeep))
    }
    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .size(58.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onClick),
                shape = RoundedCornerShape(50),
                shadowElevation = 10.dp,
                color = Color.Transparent,
                border = if (state == SessionFabState.Rest) BorderStroke(1.dp, Line) else null,
            ) {
                Box(
                    modifier = Modifier.background(buttonBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(30.dp)) {
                        if (state == SessionFabState.Ready && breathAlpha > 0f) {
                            drawCircle(
                                color = Ochre.copy(alpha = breathAlpha),
                                radius = size.minDimension * 0.56f,
                                center = Offset(size.width / 2f, size.height / 2f),
                            )
                        }
                        drawLotusMorph(
                            progress = bloomProgress,
                            strokeColor = iconColor,
                            fillColor = if (state == SessionFabState.Ready) Paper.copy(alpha = 0.10f) else null,
                            accent = if (state == SessionFabState.Ready) Ochre else null,
                            stroke = 2f,
                        )
                    }
                }
            }
            Text(
                label.uppercase(),
                modifier = Modifier.offset(y = (-6).dp),
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                color = labelColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SetupScreen(
    existing: UserProfile? = null,
    dataJson: String? = null,
    onRestore: ((LocalData) -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    onSave: (UserProfile) -> Unit,
) {
    var selectedGoals by remember { mutableStateOf(existing?.goals?.toSet() ?: setOf(TrainingGoal.GeneralFitness)) }
    var experience by remember { mutableStateOf(existing?.experienceLevel ?: ExperienceLevel.Beginner) }
    var days by remember { mutableStateOf(existing?.workoutDays?.toSet() ?: setOf(Weekday.Monday, Weekday.Wednesday, Weekday.Friday)) }
    var minutes by rememberSaveable { mutableStateOf((existing?.sessionMinutes ?: 30).toString()) }
    var equipment by remember { mutableStateOf(existing?.equipment?.toSet() ?: setOf(Equipment.Bodyweight)) }
    var constraints by rememberSaveable { mutableStateOf(existing?.constraints ?: "") }
    var units by remember { mutableStateOf(existing?.preferredUnits ?: UnitSystem.Imperial) }

    Page(
        title = if (existing == null) "Set Up Your Training" else "Profile",
        onTopAction = onClose,
        topActionKind = HeaderActionKind.Close,
        insetSystemBars = existing == null,
    ) {
        SectionTitle("Goals")
        ChipGrid {
            TrainingGoal.entries.forEach { goal ->
                ToggleChip(
                    label = goal.label(),
                    selected = goal in selectedGoals,
                    onClick = {
                        selectedGoals = if (goal in selectedGoals) selectedGoals - goal else selectedGoals + goal
                    },
                )
            }
        }

        SectionTitle("Experience")
        ChipGrid {
            ExperienceLevel.entries.forEach { level ->
                ToggleChip(level.name, experience == level) { experience = level }
            }
        }

        SectionTitle("Workout Days")
        ChipGrid {
            Weekday.entries.forEach { day ->
                ToggleChip(day.shortLabel(), day in days) {
                    days = if (day in days) days - day else days + day
                }
            }
        }
        if (existing != null) {
            Text("Changing days remaps your active plan's weekly schedule.", fontSize = 12.sp, color = InkFaint)
        }

        SectionTitle("Equipment")
        ChipGrid {
            Equipment.entries.forEach { item ->
                ToggleChip(item.label(), item in equipment) {
                    equipment = if (item in equipment) equipment - item else equipment + item
                }
            }
        }

        OutlinedTextField(
            value = minutes,
            onValueChange = { minutes = it.filter { char -> char.isDigit() }.take(3) },
            label = { Text("Session minutes") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = constraints,
            onValueChange = { constraints = it },
            label = { Text("Constraints, injuries, avoidances") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle("Units")
        ChipGrid {
            UnitSystem.entries.forEach { unit ->
                ToggleChip(unit.name, units == unit) { units = unit }
            }
        }
        if (existing != null) {
            Text("Switching units converts the weights in your active plan and history.", fontSize = 12.sp, color = InkFaint)
            Spacer(Modifier.height(8.dp))
        }

        AppButton(
            text = if (existing == null) "Save Profile and Create Starter Plan" else "Save Profile",
            onClick = {
                val profile = UserProfile(
                    goals = selectedGoals.ifEmpty { setOf(TrainingGoal.GeneralFitness) }.toList(),
                    experienceLevel = experience,
                    workoutDays = days.ifEmpty { setOf(Weekday.Monday) }.toList().sortedBy { it.ordinal },
                    sessionMinutes = minutes.toIntOrNull()?.coerceIn(10, 180) ?: 30,
                    equipment = equipment.ifEmpty { setOf(Equipment.Bodyweight) }.toList(),
                    constraints = constraints.trim(),
                    preferredUnits = units,
                )
                onSave(profile)
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (existing != null) {
            DataManagementSection(dataJson = dataJson, onRestore = onRestore, onReset = onReset)
        }
    }
}

// Backup/restore/reset for a local-only app: the clipboard is the only door the data
// has to the outside world, mirroring how plans come in.
@Composable
private fun DataManagementSection(
    dataJson: String?,
    onRestore: ((LocalData) -> Unit)?,
    onReset: (() -> Unit)?,
) {
    val clipboard = rememberTextClipboard()
    var dataMessage by remember { mutableStateOf<String?>(null) }
    var pendingRestore by remember { mutableStateOf<LocalData?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    SectionTitle("Data")
    CardBlock {
        Text("Backup & Restore", fontWeight = FontWeight.Bold)
        Text("Everything lives only on this device. Copy a backup somewhere safe now and then.", fontSize = 13.sp, color = InkSoft)
        if (dataJson != null) {
            Spacer(Modifier.height(10.dp))
            AppOutlinedButton(
                "Copy Backup to Clipboard",
                {
                    clipboard.setText(dataJson)
                    dataMessage = "Backup copied. Paste it into a note or file to keep it."
                },
                Modifier.fillMaxWidth(),
            )
        }
        if (onRestore != null) {
            Spacer(Modifier.height(8.dp))
            AppOutlinedButton(
                "Restore from Clipboard",
                {
                    val restored = clipboard.getText()?.let { pasted ->
                        runCatching { StorageJson.decodeFromString(LocalData.serializer(), pasted) }.getOrNull()
                    }
                    if (restored == null) {
                        dataMessage = "The clipboard doesn't contain a valid Zanshin backup."
                    } else {
                        dataMessage = null
                        pendingRestore = restored
                    }
                },
                Modifier.fillMaxWidth(),
            )
        }
        pendingRestore?.let { restored ->
            Spacer(Modifier.height(10.dp))
            Text("Replace everything with this backup?", fontWeight = FontWeight.SemiBold)
            Text(
                "Plan: ${restored.activeProgram?.metadata?.name ?: "none"} · ${restored.logs.size} logged workouts",
                fontSize = 13.sp,
                color = InkSoft,
            )
            Spacer(Modifier.height(8.dp))
            AppButton("Replace All Data", { onRestore?.invoke(restored); pendingRestore = null }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            AppOutlinedButton("Cancel", { pendingRestore = null }, Modifier.fillMaxWidth())
        }
        dataMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, fontSize = 13.sp, color = SageDeep)
        }
    }
    if (onReset != null) {
        CardBlock {
            Text("Start Over", fontWeight = FontWeight.Bold)
            Text("Erases your profile, plan, and workout history from this device.", fontSize = 13.sp, color = InkSoft)
            Spacer(Modifier.height(10.dp))
            if (!confirmReset) {
                AppOutlinedButton("Reset All Data", { confirmReset = true }, Modifier.fillMaxWidth())
            } else {
                Text("This cannot be undone.", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF9A1B1B))
                Spacer(Modifier.height(8.dp))
                AppButton("Erase Everything", { onReset() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                AppOutlinedButton("Cancel", { confirmReset = false }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun TodayScreen(
    data: LocalData,
    doneToday: Boolean,
    resumeWorkout: WorkoutDefinition?,
    onResume: () -> Unit,
    onDiscardSession: () -> Unit,
    onStartWorkout: (WorkoutDefinition) -> Unit,
    onCreatePlan: () -> Unit,
    onProfile: () -> Unit,
) {
    val today = ScheduleResolver.today(data.activeProgram)
    Page(title = "Today", onTopAction = onProfile) {
        Text(today.day.name, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (resumeWorkout != null) {
            CardBlock(botanical = true) {
                Eyebrow("Session in progress")
                Text(resumeWorkout.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${data.inProgressSession?.setLogs?.size ?: 0} sets logged so far")
                Spacer(Modifier.height(12.dp))
                AppButton("Resume Session", onResume, Modifier.fillMaxWidth(), glow = true, leadingPlay = true)
                Spacer(Modifier.height(8.dp))
                AppOutlinedButton("Discard Session", onDiscardSession, Modifier.fillMaxWidth())
            }
        }
        if (today.workout == null) {
            EmptyState("Rest day", "No workout is scheduled today. Create or paste a plan to change the schedule.")
            AppOutlinedButton("Create Plan", onCreatePlan, Modifier.fillMaxWidth())
        } else {
            CardBlock(botanical = resumeWorkout == null) {
                Text(today.workout.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (today.workout.focus.isNotBlank()) Text(today.workout.focus)
                Spacer(Modifier.height(12.dp))
                Text("${today.workout.exercises.size} main exercises")
                Spacer(Modifier.height(12.dp))
                when {
                    resumeWorkout?.id == today.workout.id -> {}
                    doneToday -> {
                        Text("Completed today", color = SageDeep, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        AppOutlinedButton("Repeat Workout", { onStartWorkout(today.workout) }, Modifier.fillMaxWidth())
                    }
                    else -> AppButton("Begin Movement", { onStartWorkout(today.workout) }, Modifier.fillMaxWidth(), glow = true, leadingPlay = true)
                }
            }
            SectionTitle("Plan")
            WorkoutSummary(today.workout, data.activeProgram)
        }
    }
}

@Composable
private fun ScheduleScreen(
    data: LocalData,
    snackbarHostState: SnackbarHostState,
    onStart: (WorkoutDefinition) -> Unit,
    onActivateProgram: (ProgramConfig) -> Unit,
    onProfile: () -> Unit,
) {
    val program = data.activeProgram
    val clipboard = rememberTextClipboard()
    val scope = rememberCoroutineScope()
    val todayDay = ScheduleResolver.today(program).day
    var expandedDay by remember { mutableStateOf<Weekday?>(null) }
    var expandedProgramId by remember { mutableStateOf<String?>(null) }
    fun copyPlan(config: ProgramConfig) {
        clipboard.setText(AppJson.encodeToString(ProgramConfig.serializer(), config))
        scope.launch { snackbarHostState.showSnackbar("Plan JSON copied.") }
    }
    Page(title = "Current Plan", onTopAction = onProfile) {
        if (program == null) {
            EmptyState("No active plan", "Create or paste a plan to start training.")
            return@Page
        }

        CardBlock(botanical = true) {
            Text(program.metadata.name, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            if (program.metadata.description.isNotBlank()) Text(program.metadata.description)
            if (program.metadata.notes.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(program.metadata.notes, fontSize = 13.sp, color = InkSoft)
            }
            Spacer(Modifier.height(10.dp))
            ProgramPreview(program)
            Spacer(Modifier.height(10.dp))
            AppOutlinedButton("Copy Plan JSON", { copyPlan(program) }, Modifier.fillMaxWidth())
        }

        SectionTitle("Workout Details")
        ProgramWorkoutDetails(program)

        SectionTitle("Weekly Schedule")
        Text("Tap a day to preview or start its workout, even off-schedule.", fontSize = 13.sp, color = InkSoft)
        ScheduleResolver.week(program).forEach { day ->
            CardBlock {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = day.workout != null) {
                            expandedDay = if (expandedDay == day.day) null else day.day
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(day.day.name, fontWeight = FontWeight.Bold)
                        if (day.day == todayDay) {
                            Spacer(Modifier.width(8.dp))
                            TargetBubble("Today")
                        }
                    }
                    Text(day.workout?.name ?: "Rest", color = MaterialTheme.colorScheme.secondary)
                }
                if (expandedDay == day.day && day.workout != null) {
                    Spacer(Modifier.height(10.dp))
                    if (day.workout.focus.isNotBlank()) {
                        Text(day.workout.focus, fontSize = 13.sp, color = InkSoft)
                        Spacer(Modifier.height(8.dp))
                    }
                    ExerciseFlowRows(
                        blocks = day.workout.warmup + day.workout.exercises + day.workout.cooldown,
                        exerciseMap = exerciseMapFor(program),
                    )
                    Spacer(Modifier.height(12.dp))
                    AppButton("Start This Workout", { onStart(day.workout) }, Modifier.fillMaxWidth(), leadingPlay = true)
                }
            }
        }

        SectionTitle("Saved Plans")
        val savedPlans = data.savedPrograms
            .filterNot { it.program == program }
            .sortedByDescending { it.savedAtEpochMillis }
        if (savedPlans.isEmpty()) {
            EmptyState("No previous plans yet", "Activated plans will appear here so you can switch back later.")
        } else {
            savedPlans.forEach { saved ->
                CardBlock {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(saved.program.metadata.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Saved ${formatLogDate(saved.savedAtEpochMillis)}", fontSize = 12.sp, color = InkFaint)
                        }
                        Text("${saved.program.workouts.size} workouts", fontSize = 13.sp, color = InkSoft)
                    }
                    if (saved.program.metadata.description.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(saved.program.metadata.description, fontSize = 13.sp, color = InkSoft)
                    }
                    Spacer(Modifier.height(10.dp))
                    AppOutlinedButton(
                        if (expandedProgramId == saved.id) "Hide Details" else "Review Plan",
                        { expandedProgramId = if (expandedProgramId == saved.id) null else saved.id },
                        Modifier.fillMaxWidth(),
                    )
                    if (expandedProgramId == saved.id) {
                        Spacer(Modifier.height(10.dp))
                        ProgramPreview(saved.program)
                    }
                    Spacer(Modifier.height(8.dp))
                    AppButton("Make Active", { onActivateProgram(saved.program) }, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    AppOutlinedButton("Copy Plan JSON", { copyPlan(saved.program) }, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ProgramWorkoutDetails(config: ProgramConfig) {
    val exerciseMap = exerciseMapFor(config)
    config.workouts.forEachIndexed { index, workout ->
        CardBlock {
            Text(workout.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (workout.focus.isNotBlank()) Text(workout.focus, fontSize = 13.sp, color = InkSoft)
            if (workout.notes.isNotBlank()) Text(workout.notes, fontSize = 13.sp, color = InkSoft)
            Spacer(Modifier.height(10.dp))
            ExerciseFlowRows(
                blocks = workout.warmup + workout.exercises + workout.cooldown,
                exerciseMap = exerciseMap,
            )
        }
        if (index != config.workouts.lastIndex) Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun ProgressScreen(logs: List<WorkoutSessionLog>, units: UnitSystem, onProfile: () -> Unit) {
    if (logs.isEmpty()) {
        Page(title = "Progress", onTopAction = onProfile) {
            EmptyStateIllustrated(
                title = "No workouts logged yet",
                body = "Run a workout, follow the rest timers, and finish it to grow your history.",
            )
        }
        return
    }
    LazyPage(title = "Progress", onTopAction = onProfile) {
        item { Text("${logs.size} completed workouts", fontWeight = FontWeight.SemiBold) }
        items(items = logs.asReversed(), key = { it.id }) { log ->
            ProgressLogCard(log, units)
        }
    }
}

@Composable
private fun ProgressLogCard(log: WorkoutSessionLog, units: UnitSystem) {
    CardBlock {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(log.workoutName, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Text(formatLogDate(log.completedAtEpochMillis), fontSize = 12.sp, color = InkFaint)
        }
        Text("${log.setLogs.count { it.completed }} of ${log.setLogs.size} sets completed")
        val skippedNames = log.setLogs.filterNot { it.completed }.map { it.exerciseName }.distinct()
        if (skippedNames.isNotEmpty()) Text("Skipped: ${skippedNames.joinToString()}", fontSize = 13.sp, color = InkSoft)
        if (log.notes.isNotBlank()) Text("Notes: ${log.notes}", fontSize = 13.sp, color = InkSoft)
        Spacer(Modifier.height(8.dp))
        log.setLogs.take(6).forEach {
            Text("${it.exerciseName} set ${it.setNumber}: ${it.summary(units)}", fontSize = 13.sp)
        }
        if (log.setLogs.size > 6) {
            Text("+${log.setLogs.size - 6} more sets", fontSize = 13.sp, color = SageDeep)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CreatePlanScreen(
    currentData: LocalData,
    snackbarHostState: SnackbarHostState,
    onProfile: () -> Unit,
    onAdvisorBriefChange: (AdvisorBrief) -> Unit,
    onActivate: (ProgramConfig) -> Unit,
) {
    // Deliberately not rememberSaveable: a large pasted program in saved instance
    // state risks TransactionTooLargeException on Android.
    var rawJson by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ImportResult?>(null) }
    var showPromptPreview by rememberSaveable { mutableStateOf(false) }
    var pendingActivation by remember { mutableStateOf<ProgramConfig?>(null) }
    val importer = remember { ProgramImporter() }
    val clipboard = rememberTextClipboard()
    val scope = rememberCoroutineScope()
    val prompt = remember(currentData) { PromptPackageBuilder.build(currentData) }
    val premadePlans = remember(currentData.profile) {
        PremadePlanLibrary.plansFor(currentData.profile ?: UserProfile())
    }
    // Validation results and the activation card render below the fold; pull them
    // into view so tapping the buttons has a visible effect.
    val resultAnchor = remember { BringIntoViewRequester() }
    val activationAnchor = remember { BringIntoViewRequester() }
    LaunchedEffect(result) { if (result != null) resultAnchor.bringIntoView() }
    LaunchedEffect(pendingActivation) { if (pendingActivation != null) activationAnchor.bringIntoView() }

    Page(title = "Create Plan", onTopAction = onProfile) {
        Text("Start with a premade plan, brief the Advisor, or paste generated JSON for review.")

        SectionTitle("Premade Plans")
        premadePlans.forEach { plan ->
            CardBlock {
                Text(plan.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(plan.subtitle)
                Spacer(Modifier.height(6.dp))
                Text("${plan.config.workouts.size} workouts scheduled across ${plan.config.schedule.size} days", fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                AppButton(
                    "Review This Plan",
                    {
                        pendingActivation = plan.config
                        result = null
                    },
                    Modifier.fillMaxWidth(),
                )
            }
        }

        SectionTitle("Advisor Brief")
        AdvisorBriefCard(
            brief = currentData.advisorBrief,
            recentLogCount = currentData.logs.takeLast(8).size,
            onChange = onAdvisorBriefChange,
            onCopyPrompt = {
                clipboard.setText(prompt)
                scope.launch { snackbarHostState.showSnackbar("Advisor prompt copied.") }
            },
            showPromptPreview = showPromptPreview,
            onTogglePromptPreview = { showPromptPreview = !showPromptPreview },
            prompt = prompt,
        )

        SectionTitle("Paste Generated JSON")
        OutlinedTextField(
            value = rawJson,
            onValueChange = {
                rawJson = it
                result = null
                pendingActivation = null
            },
            label = { Text("Generated plan or patch JSON") },
            minLines = 10,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppOutlinedButton(
                text = "Paste",
                onClick = {
                    val pasted = clipboard.getText()
                    if (pasted == null) {
                        scope.launch { snackbarHostState.showSnackbar("Clipboard is empty.") }
                    } else {
                        rawJson = pasted
                        result = null
                        pendingActivation = null
                    }
                },
                modifier = Modifier.weight(1f),
            )
            AppButton(
                text = "Validate JSON",
                onClick = {
                    pendingActivation = null
                    result = importer.parseAndValidate(rawJson, currentData.activeProgram)
                },
                modifier = Modifier.weight(1f),
            )
        }

        Column(Modifier.bringIntoViewRequester(resultAnchor)) {
            when (val checked = result) {
                is ImportResult.Failure -> CardBlock {
                    Text("Import errors", fontWeight = FontWeight.Bold, color = Color(0xFF9A1B1B))
                    checked.errors.forEach { Text("- $it") }
                }

                is ImportResult.Success -> CardBlock {
                    Text(
                        if (checked.kind == ImportKind.PlanPatch) "Patch applied" else "Validated plan",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (checked.summary.isNotBlank()) {
                        Text(checked.summary, fontSize = 13.sp, color = InkSoft)
                        Spacer(Modifier.height(6.dp))
                    }
                    PlanChangeSummary(currentData.activeProgram, checked.config)
                    Spacer(Modifier.height(8.dp))
                    ProgramPreview(checked.config)
                    Spacer(Modifier.height(8.dp))
                    AppButton("Review and Edit", { pendingActivation = checked.config }, Modifier.fillMaxWidth())
                }

                null -> if (currentData.activeProgram != null) {
                    Text("Active program: ${currentData.activeProgram.metadata.name}")
                }
            }
        }

        pendingActivation?.let { config ->
            Column(Modifier.bringIntoViewRequester(activationAnchor)) {
                SectionTitle("Review & Edit")
                PlanReviewEditor(
                    currentProgram = currentData.activeProgram,
                    config = config,
                    units = currentData.profile?.preferredUnits ?: UnitSystem.Imperial,
                    onChange = { pendingActivation = it },
                    onActivate = onActivate,
                    onCancel = { pendingActivation = null },
                )
            }
        }
    }
}

@Composable
private fun AdvisorBriefCard(
    brief: AdvisorBrief,
    recentLogCount: Int,
    onChange: (AdvisorBrief) -> Unit,
    onCopyPrompt: () -> Unit,
    showPromptPreview: Boolean,
    onTogglePromptPreview: () -> Unit,
    prompt: String,
) {
    CardBlock {
        Text("Brief the Advisor", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Your profile, active plan, this brief, and $recentLogCount recent logs are bundled into the copied prompt.")

        SectionTitle("Need")
        ChipGrid {
            AdvisorIntent.entries.forEach { intent ->
                ToggleChip(intent.label(), brief.intent == intent) {
                    onChange(brief.copy(intent = intent))
                }
            }
        }

        SectionTitle("Mode")
        ChipGrid {
            AdvisorPromptMode.entries.forEach { mode ->
                ToggleChip(mode.label(), brief.mode == mode) {
                    onChange(brief.copy(mode = mode))
                }
            }
        }

        SectionTitle("Preferences")
        Text("Coaching tone", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = InkFaint)
        ChipGrid {
            AdvisorCoachTone.entries.forEach { tone ->
                ToggleChip(tone.label(), brief.coachTone == tone) {
                    onChange(brief.copy(coachTone = tone))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Progression", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = InkFaint)
        ChipGrid {
            AdvisorProgression.entries.forEach { progression ->
                ToggleChip(progression.label(), brief.progression == progression) {
                    onChange(brief.copy(progression = progression))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Variety", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = InkFaint)
        ChipGrid {
            AdvisorVariety.entries.forEach { variety ->
                ToggleChip(variety.label(), brief.variety == variety) {
                    onChange(brief.copy(variety = variety))
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = brief.notes,
            onValueChange = { onChange(brief.copy(notes = it)) },
            label = { Text("What should the Advisor know right now?") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = brief.likedExercises,
            onValueChange = { onChange(brief.copy(likedExercises = it)) },
            label = { Text("Exercises or styles you like") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = brief.dislikedExercises,
            onValueChange = { onChange(brief.copy(dislikedExercises = it)) },
            label = { Text("Exercises or styles to avoid") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = brief.lastFeedback,
            onValueChange = { onChange(brief.copy(lastFeedback = it)) },
            label = { Text("Feedback from the last plan or workout") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        AppButton(
            text = "Copy Advisor Prompt",
            onClick = onCopyPrompt,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        AppOutlinedButton(
            text = if (showPromptPreview) "Hide Prompt Preview" else "Show Prompt Preview",
            onClick = onTogglePromptPreview,
            modifier = Modifier.fillMaxWidth(),
        )
        if (showPromptPreview) {
            Spacer(Modifier.height(8.dp))
            SelectionContainer {
                Text(prompt, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PlanChangeSummary(current: ProgramConfig?, next: ProgramConfig) {
    val currentWorkoutIds = current?.workouts.orEmpty().map { it.id }.toSet()
    val nextWorkoutIds = next.workouts.map { it.id }.toSet()
    val currentExerciseIds = (BuiltInExerciseLibrary.byId().keys + current?.exercises.orEmpty().map { it.id }).toSet()
    val nextExerciseIds = (BuiltInExerciseLibrary.byId().keys + next.exercises.map { it.id }).toSet()
    val dayChange = (current?.schedule?.size ?: 0) to next.schedule.size
    val workoutChange = currentWorkoutIds.size to nextWorkoutIds.size
    val newCustomExercises = next.exercises.count { it.id !in currentExerciseIds }
    val removedCustomExercises = current?.exercises.orEmpty().count { it.id !in nextExerciseIds }

    Text("What changed", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, color = InkFaint)
    Text("Scheduled days: ${dayChange.first} -> ${dayChange.second}", fontSize = 13.sp)
    Text("Workouts: ${workoutChange.first} -> ${workoutChange.second}", fontSize = 13.sp)
    Text("New custom exercises: $newCustomExercises", fontSize = 13.sp)
    if (removedCustomExercises > 0) {
        Text("Removed custom exercises: $removedCustomExercises", fontSize = 13.sp)
    }
}

@Composable
private fun PlanReviewEditor(
    currentProgram: ProgramConfig?,
    config: ProgramConfig,
    units: UnitSystem,
    onChange: (ProgramConfig) -> Unit,
    onActivate: (ProgramConfig) -> Unit,
    onCancel: () -> Unit,
) {
    val errors = remember(config) { ProgramValidator.validate(config) }
    CardBlock {
        Text("Replace active program?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        val currentName = currentProgram?.metadata?.name ?: "No active program"
        Text("$currentName -> ${config.metadata.name}")
        Spacer(Modifier.height(8.dp))
        PlanChangeSummary(currentProgram, config)
        Spacer(Modifier.height(8.dp))
        ProgramPreview(config)
    }

    CardBlock {
        Text("Plan details", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        OutlinedTextField(
            value = config.metadata.name,
            onValueChange = { onChange(config.copy(metadata = config.metadata.copy(name = it))) },
            label = { Text("Plan name") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = config.metadata.description,
            onValueChange = { onChange(config.copy(metadata = config.metadata.copy(description = it))) },
            label = { Text("Description") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = config.metadata.notes,
            onValueChange = { onChange(config.copy(metadata = config.metadata.copy(notes = it))) },
            label = { Text("Plan notes") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    CardBlock {
        Text("Schedule", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Toggle days; Zanshin keeps the workout rotation in order.", fontSize = 13.sp, color = InkSoft)
        Spacer(Modifier.height(8.dp))
        val selectedDays = config.schedule.map { it.day }.toSet()
        ChipGrid {
            Weekday.entries.forEach { day ->
                ToggleChip(day.shortLabel(), day in selectedDays) {
                    val nextDays = if (day in selectedDays) selectedDays - day else selectedDays + day
                    if (nextDays.isNotEmpty()) {
                        onChange(ProgramTransforms.remapSchedule(config, nextDays.toList()))
                    }
                }
            }
        }
    }

    SectionTitle("Workout Edits")
    config.workouts.forEachIndexed { index, workout ->
        EditableWorkoutCard(
            workout = workout,
            config = config,
            units = units,
            onChange = { updated ->
                onChange(
                    config.copy(
                        workouts = config.workouts.mapIndexed { workoutIndex, existing ->
                            if (workoutIndex == index) updated else existing
                        },
                    ),
                )
            },
        )
    }

    CardBlock {
        if (errors.isNotEmpty()) {
            Text("Fix before activating", fontWeight = FontWeight.Bold, color = Color(0xFF9A1B1B))
            errors.take(5).forEach { Text("- $it", fontSize = 13.sp) }
            if (errors.size > 5) Text("+${errors.size - 5} more issues", fontSize = 13.sp, color = InkSoft)
            Spacer(Modifier.height(10.dp))
        }
        AppButton(
            "Activate Program",
            { if (errors.isEmpty()) onActivate(config) },
            Modifier.fillMaxWidth().alpha(if (errors.isEmpty()) 1f else 0.45f),
        )
        if (errors.isNotEmpty()) {
            Text("Activation is blocked until validation passes.", fontSize = 12.sp, color = InkFaint)
        }
        Spacer(Modifier.height(8.dp))
        AppOutlinedButton("Cancel", onCancel, Modifier.fillMaxWidth())
    }
}

@Composable
private fun EditableWorkoutCard(
    workout: WorkoutDefinition,
    config: ProgramConfig,
    units: UnitSystem,
    onChange: (WorkoutDefinition) -> Unit,
) {
    val exerciseMap = exerciseMapFor(config)
    CardBlock {
        Text(workout.name.ifBlank { workout.id }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        OutlinedTextField(
            value = workout.name,
            onValueChange = { onChange(workout.copy(name = it)) },
            label = { Text("Workout name") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = workout.focus,
            onValueChange = { onChange(workout.copy(focus = it)) },
            label = { Text("Focus") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = workout.notes,
            onValueChange = { onChange(workout.copy(notes = it)) },
            label = { Text("Workout notes") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        EditableBlockList(
            title = "Main Exercises",
            blocks = workout.exercises,
            exerciseMap = exerciseMap,
            units = units,
            onChange = { onChange(workout.copy(exercises = it)) },
        )
    }
}

@Composable
private fun EditableBlockList(
    title: String,
    blocks: List<ExerciseBlock>,
    exerciseMap: Map<String, ExerciseDefinition>,
    units: UnitSystem,
    onChange: (List<ExerciseBlock>) -> Unit,
) {
    SectionTitle(title)
    blocks.forEachIndexed { index, block ->
        EditableExerciseBlock(
            block = block,
            exercise = exerciseMap[block.exerciseId],
            units = units,
            canRemove = blocks.size > 1,
            onChange = { updated ->
                onChange(blocks.mapIndexed { blockIndex, existing -> if (blockIndex == index) updated else existing })
            },
            onRemove = {
                onChange(blocks.filterIndexed { blockIndex, _ -> blockIndex != index })
            },
        )
        if (index != blocks.lastIndex) {
            HorizontalDivider(color = Line)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun EditableExerciseBlock(
    block: ExerciseBlock,
    exercise: ExerciseDefinition?,
    units: UnitSystem,
    canRemove: Boolean,
    onChange: (ExerciseBlock) -> Unit,
    onRemove: () -> Unit,
) {
    Text(exercise?.name ?: block.exerciseId, fontWeight = FontWeight.SemiBold)
    if (block.notes.isNotBlank()) {
        Text(block.notes, fontSize = 13.sp, color = InkSoft)
    }
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumberField(
            value = block.sets.toString(),
            onValueChange = { value -> onChange(block.copy(sets = value.toIntOrNull() ?: 0)) },
            label = "Sets",
            modifier = Modifier.weight(1f),
        )
        NumberField(
            value = block.restSeconds.toString(),
            onValueChange = { value -> onChange(block.copy(restSeconds = value.toIntOrNull() ?: 0)) },
            label = "Rest sec",
            modifier = Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (block.targetSeconds != null) {
            NumberField(
                value = block.targetSeconds.toString(),
                onValueChange = { value -> onChange(block.copy(targetSeconds = value.toIntOrNull() ?: 0)) },
                label = "Seconds",
                modifier = Modifier.weight(1f),
            )
        } else {
            OutlinedTextField(
                value = block.targetReps.orEmpty(),
                onValueChange = { onChange(block.copy(targetReps = it.ifBlank { null })) },
                label = { Text("Reps") },
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedTextField(
            value = block.targetWeight?.cleanString().orEmpty(),
            onValueChange = { value -> onChange(block.copy(targetWeight = value.toDoubleOrNull())) },
            label = { Text("Weight ${units.weightLabel()}") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = block.notes,
        onValueChange = { onChange(block.copy(notes = it)) },
        label = { Text("Exercise notes") },
        minLines = 1,
        modifier = Modifier.fillMaxWidth(),
    )
    if (canRemove) {
        Spacer(Modifier.height(8.dp))
        AppOutlinedButton("Remove Exercise", onRemove, Modifier.fillMaxWidth())
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { char -> char.isDigit() }.take(4)) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

@Composable
private fun ProgramPreview(config: ProgramConfig) {
    val exerciseMap = BuiltInExerciseLibrary.byId() + config.exercises.associateBy { it.id }
    if (config.metadata.description.isNotBlank()) {
        Text(config.metadata.description)
        Spacer(Modifier.height(8.dp))
    }
    Text("${config.workouts.size} workouts · ${config.schedule.size} scheduled days", fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    Text("Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, color = InkFaint)
    config.schedule.sortedBy { it.day.ordinal }.forEach { scheduled ->
        val workout = config.workouts.firstOrNull { it.id == scheduled.workoutId }
        Text("${scheduled.day.shortLabel()}: ${workout?.name ?: scheduled.workoutId}", fontSize = 13.sp)
    }
    Spacer(Modifier.height(8.dp))
    Text("Workouts", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, color = InkFaint)
    config.workouts.take(4).forEach { workout ->
        val sample = workout.exercises
            .take(3)
            .joinToString { block -> exerciseMap[block.exerciseId]?.name ?: block.exerciseId }
        val extra = if (workout.exercises.size > 3) " +" + (workout.exercises.size - 3) else ""
        Text(workout.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(listOf(workout.focus, "$sample$extra").filter { it.isNotBlank() }.joinToString(" · "), fontSize = 13.sp)
    }
    if (config.workouts.size > 4) {
        Text("+${config.workouts.size - 4} more workouts", fontSize = 13.sp, color = SageDeep)
    }
}

private const val PrepSeconds = 5

private enum class StepPhase { Prep, Active, Rest }

private data class WorkoutStep(
    val block: ExerciseBlock,
    val exercise: ExerciseDefinition?,
    val setNumber: Int,
    val totalSets: Int,
    val section: String,
) {
    val isTimed: Boolean get() = block.targetSeconds != null
    val name: String get() = exercise?.name ?: block.exerciseId
}

@Composable
private fun WorkoutPlayerScreen(
    program: ProgramConfig?,
    workout: WorkoutDefinition,
    units: UnitSystem,
    initialSession: InProgressSession? = null,
    onSessionChange: (InProgressSession?) -> Unit = {},
    onFinish: (WorkoutSessionLog) -> Unit,
    onCancel: () -> Unit,
) {
    val exerciseMap = remember(program) {
        BuiltInExerciseLibrary.byId() + (program?.exercises.orEmpty().associateBy { it.id })
    }
    val steps = remember(workout.id) {
        buildList {
            fun section(name: String, blocks: List<ExerciseBlock>) {
                blocks.forEach { block ->
                    val exercise = exerciseMap[block.exerciseId]
                    (1..block.sets).forEach { setNumber ->
                        add(WorkoutStep(block, exercise, setNumber, block.sets, name))
                    }
                }
            }
            section("Warm-Up", workout.warmup)
            section("Movement", workout.exercises)
            section("Cool-Down", workout.cooldown)
        }
    }

    if (steps.isEmpty()) {
        Page(title = workout.name) {
            EmptyState("Nothing to run", "This workout has no exercises. Edit the plan and try again.")
            AppOutlinedButton("Back", onCancel, Modifier.fillMaxWidth())
        }
        return
    }

    val haptics = LocalHapticFeedback.current
    val pulseScope = rememberCoroutineScope()
    // Steps are recorded strictly in order, so the restored session's set count is
    // also the index of the next step to perform.
    val restoredCount = initialSession?.setLogs?.size ?: 0
    var index by remember(workout.id) { mutableStateOf(restoredCount.coerceIn(0, steps.lastIndex)) }
    var phase by remember(workout.id) { mutableStateOf(StepPhase.Prep) }
    var paused by remember(workout.id) { mutableStateOf(false) }
    var timeLeft by remember(workout.id) { mutableStateOf(0) }
    var totalTime by remember(workout.id) { mutableStateOf(0) }
    var finished by remember(workout.id) { mutableStateOf(restoredCount > steps.lastIndex) }
    val recorded = remember(workout.id) {
        mutableStateListOf<SetLog>().apply { initialSession?.setLogs?.let(::addAll) }
    }
    val recordedStepIndices = remember(workout.id) {
        mutableStateListOf<Int>().apply { addAll(0 until minOf(restoredCount, steps.size)) }
    }
    var sessionNotes by rememberSaveable(workout.id) { mutableStateOf(initialSession?.notes ?: "") }
    val startedAt = remember(workout.id) { initialSession?.startedAtEpochMillis ?: Clock.System.now().toEpochMilliseconds() }
    // Per-block exercise swaps chosen from the config's substitutions list.
    val swaps = remember(workout.id) { mutableStateMapOf<String, String>() }
    var showQuitConfirm by remember(workout.id) { mutableStateOf(false) }

    val step = steps[index.coerceIn(0, steps.lastIndex)]
    val swappedExercise = swaps[step.block.exerciseId]?.let { exerciseMap[it] }
    val shownStep = if (swappedExercise != null) step.copy(exercise = swappedExercise) else step
    var reps by remember(workout.id, index) { mutableStateOf(step.block.defaultReps().ifBlank { "10" }) }
    var weight by remember(workout.id, index) { mutableStateOf(step.block.targetWeight?.cleanString() ?: "") }

    fun recordStep(stepIndex: Int, completed: Boolean) {
        if (stepIndex in recordedStepIndices) return
        val currentStep = steps.getOrNull(stepIndex) ?: return
        val loggedExercise = swaps[currentStep.block.exerciseId]?.let { exerciseMap[it] } ?: currentStep.exercise
        recordedStepIndices.add(stepIndex)
        recorded.add(
            SetLog(
                exerciseId = loggedExercise?.id ?: currentStep.block.exerciseId,
                exerciseName = loggedExercise?.name ?: currentStep.block.exerciseId,
                setNumber = currentStep.setNumber,
                completed = completed,
                reps = if (currentStep.isTimed) null else reps.toIntOrNull(),
                seconds = if (currentStep.isTimed) currentStep.block.targetSeconds else null,
                weight = weight.toDoubleOrNull()?.takeIf { it > 0 },
                notes = "",
            ),
        )
        onSessionChange(
            InProgressSession(
                workoutId = workout.id,
                startedAtEpochMillis = startedAt,
                stepIndex = recorded.size,
                setLogs = recorded.toList(),
                notes = sessionNotes,
            ),
        )
    }

    fun beginActive(expectedIndex: Int) {
        if (!finished && index == expectedIndex && phase == StepPhase.Prep) {
            phase = StepPhase.Active
        }
    }

    fun completeEffort(expectedIndex: Int, completed: Boolean) {
        if (finished || index != expectedIndex || phase != StepPhase.Active) return
        recordStep(expectedIndex, completed)
        if (expectedIndex >= steps.lastIndex) finished = true else phase = StepPhase.Rest
    }

    fun advanceRest(expectedIndex: Int) {
        if (finished || index != expectedIndex || phase != StepPhase.Rest) return
        if (expectedIndex >= steps.lastIndex) {
            finished = true
        } else {
            val next = steps[expectedIndex + 1]
            index = expectedIndex + 1
            // Another set of the same exercise: the rest was the get-ready time,
            // so a second 5-second prep would just be dead air.
            phase = if (next.block.exerciseId == steps[expectedIndex].block.exerciseId) StepPhase.Active else StepPhase.Prep
        }
    }

    fun onTimeout(expectedIndex: Int, expectedPhase: StepPhase) {
        if (finished || index != expectedIndex || phase != expectedPhase) return
        when (expectedPhase) {
            StepPhase.Prep -> beginActive(expectedIndex)
            StepPhase.Active -> completeEffort(expectedIndex, completed = true)
            StepPhase.Rest -> {
                advanceRest(expectedIndex)
            }
        }
    }

    LaunchedEffect(workout.id, index, phase, finished) {
        if (finished) return@LaunchedEffect
        val expectedIndex = index
        val expectedPhase = phase
        val duration = when (phase) {
            StepPhase.Prep -> PrepSeconds
            StepPhase.Rest -> step.block.restSeconds
            StepPhase.Active -> if (step.isTimed) step.block.targetSeconds ?: 0 else 0
        }
        paused = false
        totalTime = duration
        timeLeft = duration
        // Rep-based effort has no countdown; wait for the user to confirm.
        if (phase == StepPhase.Active && !step.isTimed) return@LaunchedEffect
        if (duration <= 0) {
            onTimeout(expectedIndex, expectedPhase)
            return@LaunchedEffect
        }
        while (timeLeft > 0) {
            delay(1000L)
            if (!paused) {
                timeLeft -= 1
                if (timeLeft in 1..3) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
        // A triple pulse, launched separately so changing phase doesn't cancel it:
        // a single soft tick is unnoticeable with the phone on the floor mid-workout.
        playTimerTone()
        pulseScope.launch {
            repeat(3) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(160L)
            }
        }
        onTimeout(expectedIndex, expectedPhase)
    }

    fun buildLog(): WorkoutSessionLog = WorkoutSessionLog(
        id = "session_${Clock.System.now().toEpochMilliseconds()}",
        programName = program?.metadata?.name ?: "Unknown program",
        workoutId = workout.id,
        workoutName = workout.name,
        completedAtEpochMillis = Clock.System.now().toEpochMilliseconds(),
        setLogs = recorded.toList(),
        skippedExerciseIds = recorded.filterNot { it.completed }.map { it.exerciseId }.distinct(),
        notes = sessionNotes.trim(),
    )

    PlatformBackHandler(enabled = true) { showQuitConfirm = true }
    if (!finished) KeepScreenOn()

    Box(modifier = Modifier.fillMaxSize().backgroundPaper()) {
        ScreenBackground()
        if (finished) {
            FinishSummary(
                workout = workout,
                recorded = recorded,
                units = units,
                notes = sessionNotes,
                onNotesChange = { sessionNotes = it },
                onFinish = { onFinish(buildLog()) },
                onDiscard = { showQuitConfirm = true },
            )
        } else {
            val nextStep = steps.getOrNull(index + 1)
            val swapChoices = remember(step.block.exerciseId, program) {
                (listOfNotNull(step.exercise) + step.block.substitutions.mapNotNull { exerciseMap[it] })
                    .distinctBy { it.id }
            }
            PlayerStage(
                step = shownStep,
                phase = phase,
                stepNumber = index + 1,
                totalSteps = steps.size,
                timeLeft = timeLeft,
                totalTime = totalTime,
                paused = paused,
                units = units,
                reps = reps,
                weight = weight,
                nextStep = nextStep,
                swapChoices = swapChoices,
                selectedExerciseId = (swappedExercise ?: step.exercise)?.id ?: step.block.exerciseId,
                onSwap = { exerciseId ->
                    if (exerciseId == step.block.exerciseId) {
                        swaps.remove(step.block.exerciseId)
                    } else {
                        swaps[step.block.exerciseId] = exerciseId
                    }
                },
                onReps = { reps = it },
                onWeight = { weight = it },
                onTogglePause = { paused = !paused },
                onAddTime = { timeLeft += it; totalTime = maxOf(totalTime, timeLeft) },
                onBeginNow = { beginActive(index) },
                onDone = { completeEffort(index, completed = true) },
                onSkip = { completeEffort(index, completed = false) },
                onSkipRest = { advanceRest(index) },
                onQuit = { showQuitConfirm = true },
            )
        }
        if (showQuitConfirm) {
            QuitConfirmDialog(
                completedSets = recorded.count { it.completed },
                totalSteps = steps.size,
                canSave = recorded.isNotEmpty(),
                onSaveExit = {
                    showQuitConfirm = false
                    onFinish(buildLog())
                },
                onDiscard = {
                    showQuitConfirm = false
                    onCancel()
                },
                onDismiss = { showQuitConfirm = false },
            )
        }
    }
}

@Composable
private fun QuitConfirmDialog(
    completedSets: Int,
    totalSteps: Int,
    canSave: Boolean,
    onSaveExit: () -> Unit,
    onDiscard: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Rice,
            border = BorderStroke(1.dp, LineSoft),
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    "Leave this session?",
                    fontFamily = LocalFonts.current.display,
                    fontSize = 24.sp,
                    color = Pine,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (canSave) "You've completed $completedSets of $totalSteps sets. Save them to your history, or discard the session." else "Nothing has been logged yet.",
                    color = InkSoft,
                )
                Spacer(Modifier.height(16.dp))
                if (canSave) {
                    AppButton("Save Progress & Exit", onSaveExit, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                }
                AppOutlinedButton("Discard Session", onDiscard, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("KEEP GOING", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = Cedar)
                }
            }
        }
    }
}

@Composable
private fun PlayerStage(
    step: WorkoutStep,
    phase: StepPhase,
    stepNumber: Int,
    totalSteps: Int,
    timeLeft: Int,
    totalTime: Int,
    paused: Boolean,
    units: UnitSystem,
    reps: String,
    weight: String,
    nextStep: WorkoutStep?,
    swapChoices: List<ExerciseDefinition>,
    selectedExerciseId: String,
    onSwap: (String) -> Unit,
    onReps: (String) -> Unit,
    onWeight: (String) -> Unit,
    onTogglePause: () -> Unit,
    onAddTime: (Int) -> Unit,
    onBeginNow: () -> Unit,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    onSkipRest: () -> Unit,
    onQuit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Eyebrow(step.section)
            TextButton(
                onClick = onQuit,
                colors = ButtonDefaults.textButtonColors(contentColor = InkFaint),
            ) {
                Text("QUIT", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
        }
        StepProgressBar(stepNumber = stepNumber, totalSteps = totalSteps)
        Spacer(Modifier.height(22.dp))

        when (phase) {
            StepPhase.Prep -> {
                Text("GET READY", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp, color = SageDeep)
                Spacer(Modifier.height(10.dp))
                Text(
                    step.name,
                    fontFamily = LocalFonts.current.display,
                    fontWeight = FontWeight.Light,
                    fontSize = 34.sp,
                    color = Pine,
                )
                Spacer(Modifier.height(18.dp))
                TimerRing(timeLeft = timeLeft, totalTime = totalTime, centerLabel = timeLeft.toString(), accent = Sage)
                Spacer(Modifier.height(8.dp))
                Text(step.targetDescription(units), color = InkSoft)
                if (swapChoices.size > 1) {
                    Spacer(Modifier.height(14.dp))
                    Text("SWAP EXERCISE", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = InkFaint)
                    Spacer(Modifier.height(6.dp))
                    ChipGrid {
                        swapChoices.forEach { choice ->
                            ToggleChip(choice.name, selected = choice.id == selectedExerciseId) { onSwap(choice.id) }
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                AppButton("Begin Now", onBeginNow, Modifier.fillMaxWidth(), glow = true, leadingPlay = true)
            }

            StepPhase.Active -> {
                Text(
                    "SET ${step.setNumber} OF ${step.totalSets}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    color = SageDeep,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    step.name,
                    fontFamily = LocalFonts.current.display,
                    fontWeight = FontWeight.Light,
                    fontSize = 32.sp,
                    color = Pine,
                )
                Spacer(Modifier.height(18.dp))
                if (step.isTimed) {
                    TimerRing(
                        timeLeft = timeLeft,
                        totalTime = totalTime,
                        centerLabel = timeLeft.toString(),
                        sublabel = "seconds",
                        accent = Ochre,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PlayerPill(if (paused) "Resume" else "Pause", onTogglePause, Modifier.weight(1f))
                        PlayerPill("+10s", { onAddTime(10) }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    AppButton("Done", onDone, Modifier.fillMaxWidth())
                } else {
                    val (repMain, repSub) = step.repTargetParts()
                    Box(contentAlignment = Alignment.Center) {
                        TimerRing(timeLeft = 0, totalTime = 0, centerLabel = repMain, sublabel = repSub, accent = Ochre)
                    }
                    Spacer(Modifier.height(20.dp))
                    Stepper(label = "Reps done", value = reps, step = 1.0, suffix = "") { onReps(it) }
                    Spacer(Modifier.height(10.dp))
                    Stepper(
                        label = "Weight",
                        value = weight,
                        step = if (units == UnitSystem.Imperial) 5.0 else 2.5,
                        suffix = " ${units.weightLabel()}",
                    ) { onWeight(it) }
                    Spacer(Modifier.height(20.dp))
                    AppButton("Done", onDone, Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(8.dp))
                PlayerPill("Skip set", onSkip, Modifier.fillMaxWidth())
                step.exercise?.let { exercise ->
                    Spacer(Modifier.height(18.dp))
                    CardBlock {
                        Text("Form", fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp, color = InkFaint)
                        Spacer(Modifier.height(6.dp))
                        exercise.instructions.forEachIndexed { i, instruction ->
                            Text("${i + 1}. $instruction", fontSize = 13.sp)
                        }
                        if (step.block.notes.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(step.block.notes, fontSize = 13.sp, color = SageDeep)
                        }
                    }
                }
            }

            StepPhase.Rest -> {
                Text("REST", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp, color = SageDeep)
                Spacer(Modifier.height(18.dp))
                TimerRing(
                    timeLeft = timeLeft,
                    totalTime = totalTime,
                    centerLabel = timeLeft.toString(),
                    sublabel = "seconds",
                    accent = Moss,
                )
                Spacer(Modifier.height(18.dp))
                if (nextStep != null) {
                    Text("NEXT", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = InkFaint)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        nextStep.name,
                        fontFamily = LocalFonts.current.display,
                        fontSize = 22.sp,
                        color = Pine,
                    )
                    Text(nextStep.targetDescription(units), fontSize = 13.sp, color = InkSoft)
                }
                Spacer(Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlayerPill(if (paused) "Resume" else "Pause", onTogglePause, Modifier.weight(1f))
                    PlayerPill("+20s", { onAddTime(20) }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                AppButton("Skip Rest", onSkipRest, Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun StepProgressBar(stepNumber: Int, totalSteps: Int) {
    val progress = (stepNumber.toFloat() / totalSteps).coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(Color(0x14566B45), RoundedCornerShape(3.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(5.dp)
                    .background(Brush.horizontalGradient(listOf(Sage, Moss)), RoundedCornerShape(3.dp)),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text("Step $stepNumber of $totalSteps", fontSize = 11.sp, color = InkFaint)
    }
}

@Composable
private fun TimerRing(
    timeLeft: Int,
    totalTime: Int,
    centerLabel: String,
    sublabel: String? = null,
    accent: Color = Ochre,
) {
    val progress = if (totalTime > 0) (timeLeft.toFloat() / totalTime).coerceIn(0f, 1f) else 1f
    Box(modifier = Modifier.size(208.dp), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(Res.drawable.timer_halo),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.38f),
            contentScale = ContentScale.Fit,
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 12f
            val inset = stroke * 1.4f
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = Color(0x14566B45),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (totalTime > 0) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = -360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Long labels (rep ranges like "8-12") must still fit inside the ring.
            val centerSize = when {
                centerLabel.length <= 3 -> 56.sp
                centerLabel.length <= 6 -> 42.sp
                else -> 30.sp
            }
            Text(
                centerLabel,
                fontFamily = LocalFonts.current.display,
                fontWeight = FontWeight.Light,
                fontSize = centerSize,
                color = Pine,
            )
            if (sublabel != null) {
                Text(sublabel, fontSize = 12.sp, letterSpacing = 1.5.sp, color = InkFaint)
            }
        }
    }
}

@Composable
private fun PlayerPill(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Cedar, containerColor = Rice),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp, horizontal = 16.dp),
    ) {
        Text(text.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
    }
}

@Composable
private fun Stepper(
    label: String,
    value: String,
    step: Double,
    suffix: String,
    onChange: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Rice,
        border = BorderStroke(1.dp, Line),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = InkFaint)
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepperButton("–") {
                    val current = value.toDoubleOrNull() ?: 0.0
                    val next = (current - step).coerceAtLeast(0.0)
                    onChange(next.cleanString())
                }
                Text(
                    (value.toDoubleOrNull()?.cleanString() ?: value.ifBlank { "—" }) + suffix,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontFamily = LocalFonts.current.display,
                    fontSize = 22.sp,
                    color = Pine,
                )
                StepperButton("+") {
                    val current = value.toDoubleOrNull() ?: 0.0
                    onChange((current + step).cleanString())
                }
            }
        }
    }
}

@Composable
private fun StepperButton(symbol: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(36.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = RiceMuted,
        border = BorderStroke(1.dp, Line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(symbol, fontSize = 20.sp, color = Cedar, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FinishSummary(
    workout: WorkoutDefinition,
    recorded: List<SetLog>,
    units: UnitSystem,
    notes: String,
    onNotesChange: (String) -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        LotusMark(Modifier.width(40.dp).height(40.dp))
        Spacer(Modifier.height(12.dp))
        Eyebrow("Complete")
        Text(
            workout.name,
            fontSize = 38.sp,
            lineHeight = 40.sp,
            fontFamily = LocalFonts.current.display,
            fontWeight = FontWeight.Light,
            color = Pine,
        )
        Spacer(Modifier.height(16.dp))
        val done = recorded.count { it.completed }
        CardBlock {
            Text("$done of ${recorded.size} sets completed", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            recorded.forEach {
                Text("${it.exerciseName} set ${it.setNumber}: ${it.summary(units)}", fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChange,
            label = { Text("Workout notes") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        AppButton("Finish Workout", onFinish, Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        AppOutlinedButton("Discard", onDiscard, Modifier.fillMaxWidth())
        Spacer(Modifier.height(40.dp))
    }
}

private fun exerciseMapFor(program: ProgramConfig?): Map<String, ExerciseDefinition> =
    BuiltInExerciseLibrary.byId() + program?.exercises.orEmpty().associateBy { it.id }

@Composable
private fun WorkoutSummary(workout: WorkoutDefinition, program: ProgramConfig?) {
    CardBlock {
        ExerciseFlowRows(
            blocks = workout.warmup + workout.exercises + workout.cooldown,
            exerciseMap = exerciseMapFor(program),
        )
    }
}

@Composable
private fun ExerciseFlowRows(
    blocks: List<ExerciseBlock>,
    exerciseMap: Map<String, ExerciseDefinition>,
) {
    var expandedKey by remember(blocks) { mutableStateOf<String?>(null) }
    blocks.forEachIndexed { index, block ->
        val key = "${block.exerciseId}_$index"
        ExerciseFlowRow(
            block = block,
            exercise = exerciseMap[block.exerciseId],
            isLast = index == blocks.lastIndex,
            expanded = expandedKey == key,
            onToggle = {
                expandedKey = if (expandedKey == key) null else key
            },
        )
    }
}

@Composable
private fun ExerciseFlowRow(
    block: ExerciseBlock,
    exercise: ExerciseDefinition?,
    isLast: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle)) {
        RainChainNode(
            isLast = isLast,
            modifier = Modifier.width(28.dp).height(if (expanded) 220.dp else 74.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    exercise?.name ?: block.exerciseId,
                    fontFamily = LocalFonts.current.display,
                    fontWeight = FontWeight.Normal,
                    fontSize = 18.sp,
                    color = Pine,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                TargetBubble(block.targetBubbleText())
            }
            val descriptor = exercise?.muscleGroups?.joinToString(" / ") ?: block.notes
            if (descriptor.isNotBlank()) {
                Text(descriptor, fontSize = 13.sp, color = InkSoft)
            }
            Text("Rest ${block.restSeconds}s", fontSize = 12.sp, color = SageDeep, fontWeight = FontWeight.SemiBold)
            if (expanded) {
                ExerciseDetails(block = block, exercise = exercise)
            }
        }
    }
}

@Composable
private fun ExerciseDetails(block: ExerciseBlock, exercise: ExerciseDefinition?) {
    Spacer(Modifier.height(10.dp))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = RiceMuted,
        border = BorderStroke(1.dp, Line),
    ) {
        Column(Modifier.padding(12.dp)) {
            if (exercise == null) {
                Text("No exercise details found for ${block.exerciseId}.", fontSize = 13.sp, color = InkSoft)
                return@Column
            }
            val metadata = buildList {
                add(exercise.category.name)
                add(exercise.difficulty.name)
                add("${exercise.impact.name} impact")
                if (exercise.unilateral) add("unilateral")
            }
            Text(metadata.joinToString(" · "), fontSize = 12.sp, color = InkFaint, fontWeight = FontWeight.Bold)
            if (exercise.equipment.isNotEmpty()) {
                Text("Equipment: ${exercise.equipment.joinToString { it.label() }}", fontSize = 13.sp, color = InkSoft)
            }
            if (exercise.movementPatterns.isNotEmpty()) {
                Text("Pattern: ${exercise.movementPatterns.joinToString { it.label() }}", fontSize = 13.sp, color = InkSoft)
            }
            if (exercise.primaryMuscles.isNotEmpty()) {
                Text("Primary: ${exercise.primaryMuscles.joinToString()}", fontSize = 13.sp, color = InkSoft)
            }
            if (exercise.secondaryMuscles.isNotEmpty()) {
                Text("Secondary: ${exercise.secondaryMuscles.joinToString()}", fontSize = 13.sp, color = InkSoft)
            }
            if (exercise.instructions.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Instructions", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = InkFaint)
                exercise.instructions.forEachIndexed { index, instruction ->
                    Text("${index + 1}. $instruction", fontSize = 13.sp, color = Ink)
                }
            }
            if (exercise.coachingCues.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Cues", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = InkFaint)
                exercise.coachingCues.forEach { cue ->
                    Text("- $cue", fontSize = 13.sp, color = InkSoft)
                }
            }
            if (block.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text("Plan note: ${block.notes}", fontSize = 13.sp, color = SageDeep, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun RainChainNode(isLast: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val x = size.width / 2f
        val nodeY = 13f
        drawCircle(Ochre.copy(alpha = 0.95f), radius = 4.3f, center = Offset(x, nodeY))
        drawCircle(Rice, radius = 2.0f, center = Offset(x, nodeY))
        if (!isLast) {
            var y = nodeY + 12f
            while (y < size.height) {
                drawCircle(Sage.copy(alpha = 0.55f), radius = 2.4f, center = Offset(x, y))
                y += 13f
            }
        }
    }
}

@Composable
private fun TargetBubble(text: String) {
    Surface(
        color = Color(0x1ABD8E4C),
        contentColor = Moss,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color(0x33BD8E4C)),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
        )
    }
}

private enum class HeaderActionKind { Profile, Close }

@Composable
private fun Page(
    title: String,
    modifier: Modifier = Modifier,
    onTopAction: (() -> Unit)? = null,
    topActionKind: HeaderActionKind = HeaderActionKind.Profile,
    // Set when this page renders outside the Scaffold (first-run setup), which
    // otherwise provides the system-bar padding.
    insetSystemBars: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .backgroundPaper(),
    ) {
        ScreenBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (insetSystemBars) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            BrandHeader(onAction = onTopAction, actionKind = topActionKind)
            Spacer(Modifier.height(22.dp))
            Eyebrow(title)
            Text(
                title,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                fontFamily = LocalFonts.current.display,
                fontWeight = FontWeight.Light,
                color = Pine,
            )
            Spacer(Modifier.height(16.dp))
            content()
            Spacer(Modifier.height(96.dp))
        }
    }
}

// Lazy twin of Page for unbounded lists (workout history) so old entries don't
// recompose on every visit.
@Composable
private fun LazyPage(
    title: String,
    onTopAction: (() -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .backgroundPaper(),
    ) {
        ScreenBackground()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
        ) {
            item {
                BrandHeader(onAction = onTopAction)
                Spacer(Modifier.height(22.dp))
                Eyebrow(title)
                Text(
                    title,
                    fontSize = 40.sp,
                    lineHeight = 40.sp,
                    fontFamily = LocalFonts.current.display,
                    fontWeight = FontWeight.Light,
                    color = Pine,
                )
                Spacer(Modifier.height(16.dp))
            }
            content()
        }
    }
}

// `botanical = true` drapes the watercolor branch into the top corner. Used sparingly —
// only the Today hero card — so it stays a focal accent instead of repeating per cell.
@Composable
private fun CardBlock(botanical: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, LineSoft),
        colors = CardDefaults.cardColors(containerColor = Rice),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box {
            if (botanical) {
                Image(
                    painter = painterResource(Res.drawable.botanical_corner),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(88.dp)
                        .graphicsLayer(scaleX = -1f)
                        .alpha(0.6f),
                    contentScale = ContentScale.Fit,
                )
            }
            Column(modifier = Modifier.padding(18.dp), content = content)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Spacer(Modifier.height(18.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            title.uppercase(),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = InkFaint,
        )
        Spacer(Modifier.width(10.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Line,
        )
    }
    Spacer(Modifier.height(6.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToggleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(20.dp),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Line,
            selectedBorderColor = SageDeep,
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = RiceMuted,
            selectedContainerColor = Color(0x1A566B45),
            labelColor = Cedar,
            selectedLabelColor = Pine,
        ),
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ChipGrid(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        content()
    }
}

@Composable
private fun EmptyState(title: String, body: String) {
    CardBlock {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(body)
    }
}

@Composable
private fun EmptyStateIllustrated(title: String, body: String) {
    CardBlock {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(Res.drawable.empty_still_life),
                contentDescription = null,
                modifier = Modifier.width(220.dp).height(170.dp),
                contentScale = ContentScale.Fit,
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(body)
    }
}

// Stacked stones with a small lotus-leaf sprig, drawn in a fixed 240x180 space.
@Composable
private fun PlantStonesMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 240f
        val sy = size.height / 180f
        fun px(x: Float, y: Float) = Offset(x * sx, y * sy)

        // ground
        val ground = Path().apply {
            moveTo(47f * sx, 151f * sy)
            cubicTo(95f * sx, 163f * sy, 145f * sx, 163f * sy, 193f * sx, 151f * sy)
        }
        drawPath(ground, Pine.copy(alpha = 0.16f), style = Stroke(width = 3f, cap = StrokeCap.Round))

        // three stacked stones (bottom widest)
        data class Stone(val cx: Float, val cy: Float, val w: Float, val h: Float)
        listOf(
            Stone(120f, 134f, 64f, 26f),
            Stone(122f, 110f, 50f, 24f),
            Stone(125f, 90f, 36f, 20f),
        ).forEach { s ->
            val topLeft = px(s.cx - s.w / 2f, s.cy - s.h / 2f)
            val sz = Size(s.w * sx, s.h * sy)
            drawOval(Sage.copy(alpha = 0.10f), topLeft = topLeft, size = sz)
            drawOval(InkSoft.copy(alpha = 0.30f), topLeft = topLeft, size = sz, style = Stroke(width = 2f))
        }

        // stems
        val stemRight = Path().apply {
            moveTo(127f * sx, 84f * sy)
            cubicTo(125f * sx, 55f * sy, 133f * sx, 33f * sy, 152f * sx, 18f * sy)
        }
        val stemLeft = Path().apply {
            moveTo(120f * sx, 85f * sy)
            cubicTo(110f * sx, 60f * sy, 93f * sx, 43f * sy, 68f * sx, 33f * sy)
        }
        drawPath(stemRight, Moss.copy(alpha = 0.76f), style = Stroke(width = 3f, cap = StrokeCap.Round))
        drawPath(stemLeft, Moss.copy(alpha = 0.76f), style = Stroke(width = 3f, cap = StrokeCap.Round))

        // leaves (teardrop fills with moss outline)
        fun leaf(cx: Float, cy: Float, w: Float, h: Float, lean: Float) {
            val path = Path().apply {
                moveTo((cx) * sx, (cy + h / 2f) * sy)
                cubicTo(
                    (cx - w / 2f + lean) * sx, (cy) * sy,
                    (cx - w / 2f + lean) * sx, (cy - h / 2f) * sy,
                    (cx) * sx, (cy - h / 2f) * sy,
                )
                cubicTo(
                    (cx + w / 2f + lean) * sx, (cy - h / 2f) * sy,
                    (cx + w / 2f + lean) * sx, (cy) * sy,
                    (cx) * sx, (cy + h / 2f) * sy,
                )
                close()
            }
            drawPath(path, Sage.copy(alpha = 0.14f))
            drawPath(path, Moss.copy(alpha = 0.58f), style = Stroke(width = 2f))
        }
        leaf(156f, 40f, 26f, 18f, 6f)
        leaf(134f, 52f, 18f, 24f, -4f)
        leaf(64f, 46f, 26f, 16f, -6f)
        leaf(82f, 60f, 22f, 18f, 4f)

        // ochre accent at the base
        val accent = Path().apply {
            moveTo(101f * sx, 83f * sy)
            cubicTo(115f * sx, 91f * sy, 125f * sx, 91f * sy, 139f * sx, 83f * sy)
        }
        drawPath(accent, Ochre.copy(alpha = 0.72f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    }
}

private fun Modifier.backgroundPaper(): Modifier = background(
    Brush.verticalGradient(
        listOf(Rice, Paper, PaperDeep),
    ),
)

@Composable
private fun BrandHeader(onAction: (() -> Unit)? = null, actionKind: HeaderActionKind = HeaderActionKind.Profile) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LotusMark(Modifier.width(28.dp).height(28.dp))
            Spacer(Modifier.width(9.dp))
            Text(
                "ZANSHIN",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 4.sp,
                color = Pine,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "daily form",
                fontSize = 15.sp,
                fontFamily = LocalFonts.current.display,
                color = SageDeep,
            )
        }
        if (onAction == null) {
            RainChainMark(Modifier.width(24.dp).height(24.dp))
        } else {
            Surface(
                modifier = Modifier.clickable(onClick = onAction),
                shape = RoundedCornerShape(40.dp),
                color = Rice,
                border = BorderStroke(1.dp, Line),
                shadowElevation = 2.dp,
            ) {
                Box(
                    modifier = Modifier.padding(9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HeaderActionGlyph(actionKind, Modifier.width(18.dp).height(18.dp))
                }
            }
        }
    }
}

// Top-right header action. Placeholder shapes — to be refined in the aesthetics pass.
@Composable
private fun HeaderActionGlyph(kind: HeaderActionKind, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val color = SageDeep
        when (kind) {
            HeaderActionKind.Profile -> {
                drawCircle(color, radius = size.minDimension * 0.20f, center = Offset(size.width / 2f, size.height * 0.34f), style = Stroke(width = 1.8f))
                drawArc(
                    color = color,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.18f, size.height * 0.52f),
                    size = Size(size.width * 0.64f, size.height * 0.66f),
                    style = Stroke(width = 1.8f, cap = StrokeCap.Round),
                )
            }
            HeaderActionKind.Close -> {
                drawLine(color, Offset(size.width * 0.24f, size.height * 0.24f), Offset(size.width * 0.76f, size.height * 0.76f), strokeWidth = 1.8f, cap = StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.76f, size.height * 0.24f), Offset(size.width * 0.24f, size.height * 0.76f), strokeWidth = 1.8f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun Eyebrow(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.width(30.dp), color = SageDeep)
        Spacer(Modifier.width(12.dp))
        Text(
            title.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
            color = InkFaint,
        )
    }
    Spacer(Modifier.height(12.dp))
}

// The full-bleed washi background: a zen stone, raked-sand ripples, and a pine sprig
// on warm paper. Its composition keeps the upper field empty for the header/title;
// cropped to fill so the stone anchors the lower screen behind the content.
@Composable
private fun ScreenBackground() {
    Image(
        painter = painterResource(Res.drawable.paper_background),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        alignment = Alignment.Center,
    )
}

@Composable
private fun LotusMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.zanshin_mark),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

// Animated lotus geometry for the central session button. Progress 0 is a closed
// bud; progress 1 is an open bloom.
private fun DrawScope.drawLotusMorph(
    progress: Float,
    strokeColor: Color,
    fillColor: Color? = null,
    accent: Color? = null,
    stroke: Float = 2f,
) {
    val p = progress.coerceIn(0f, 1f)
    val sx = size.width / 40f
    val sy = size.height / 40f

    fun points(vararg values: Float): FloatArray = values

    fun morph(from: FloatArray, to: FloatArray): FloatArray =
        FloatArray(from.size) { index -> from[index] + (to[index] - from[index]) * p }

    fun petal(values: FloatArray): Path = Path().apply {
        moveTo(values[0] * sx, values[1] * sy)
        cubicTo(values[2] * sx, values[3] * sy, values[4] * sx, values[5] * sy, values[6] * sx, values[7] * sy)
        cubicTo(values[8] * sx, values[9] * sy, values[10] * sx, values[11] * sy, values[0] * sx, values[1] * sy)
        close()
    }

    val center = petal(points(20f, 7f, 23f, 16f, 23f, 27f, 20f, 34f, 17f, 27f, 17f, 16f))
    val leftClosed = points(20f, 34f, 15f, 27f, 14f, 18f, 17f, 11f, 19f, 18f, 20f, 26f)
    val rightClosed = points(20f, 34f, 25f, 27f, 26f, 18f, 23f, 11f, 21f, 18f, 20f, 26f)
    val leftInner = petal(morph(leftClosed, points(20f, 34f, 13f, 27f, 9f, 19f, 11f, 12f, 16f, 16f, 19f, 26f)))
    val rightInner = petal(morph(rightClosed, points(20f, 34f, 27f, 27f, 31f, 19f, 29f, 12f, 24f, 16f, 21f, 26f)))
    val leftOuter = petal(morph(leftClosed, points(20f, 35f, 11f, 31f, 5f, 24f, 4f, 17f, 12f, 19f, 18f, 28f)))
    val rightOuter = petal(morph(rightClosed, points(20f, 35f, 29f, 31f, 35f, 24f, 36f, 17f, 28f, 19f, 22f, 28f)))

    if (fillColor != null) {
        listOf(leftOuter, rightOuter).forEach { drawPath(it, fillColor.copy(alpha = fillColor.alpha * p * 0.55f)) }
        listOf(leftInner, rightInner, center).forEach { drawPath(it, fillColor.copy(alpha = fillColor.alpha * (0.55f + p * 0.45f))) }
    }
    listOf(leftOuter, rightOuter).forEach {
        drawPath(it, strokeColor.copy(alpha = 0.18f + p * 0.34f), style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
    listOf(leftInner, rightInner, center).forEach {
        drawPath(it, strokeColor, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
    if (accent != null && p > 0f) {
        drawLine(
            accent.copy(alpha = p),
            Offset(14f * sx, 37f * sy),
            Offset(26f * sx, 37f * sy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

// Shared lotus geometry (40x40 design space) used by the Create nav icon.
// `bloom = false` draws a closed bud.
private fun DrawScope.drawLotus(
    strokeColor: Color,
    fillColor: Color? = null,
    accent: Color? = null,
    stroke: Float = 2f,
    bloom: Boolean = true,
) {
    val sx = size.width / 40f
    val sy = size.height / 40f
    fun petal(vararg c: Float): Path = Path().apply {
        moveTo(c[0] * sx, c[1] * sy)
        cubicTo(c[2] * sx, c[3] * sy, c[4] * sx, c[5] * sy, c[6] * sx, c[7] * sy)
        cubicTo(c[8] * sx, c[9] * sy, c[10] * sx, c[11] * sy, c[0] * sx, c[1] * sy)
        close()
    }

    val center = petal(20f, 7f, 23f, 16f, 23f, 27f, 20f, 34f, 17f, 27f, 17f, 16f)
    if (bloom) {
        val leftInner = petal(20f, 34f, 13f, 27f, 9f, 19f, 11f, 12f, 16f, 16f, 19f, 26f)
        val rightInner = petal(20f, 34f, 27f, 27f, 31f, 19f, 29f, 12f, 24f, 16f, 21f, 26f)
        val leftOuter = petal(20f, 35f, 11f, 31f, 5f, 24f, 4f, 17f, 12f, 19f, 18f, 28f)
        val rightOuter = petal(20f, 35f, 29f, 31f, 35f, 24f, 36f, 17f, 28f, 19f, 22f, 28f)

        if (fillColor != null) {
            listOf(leftOuter, rightOuter).forEach { drawPath(it, fillColor.copy(alpha = fillColor.alpha * 0.6f)) }
            listOf(leftInner, rightInner, center).forEach { drawPath(it, fillColor) }
        }
        listOf(leftOuter, rightOuter).forEach { drawPath(it, strokeColor.copy(alpha = 0.5f), style = Stroke(width = stroke, cap = StrokeCap.Round)) }
        listOf(leftInner, rightInner, center).forEach { drawPath(it, strokeColor, style = Stroke(width = stroke, cap = StrokeCap.Round)) }
    } else {
        // closed bud: the center petal flanked by two petals hugging it shut
        val leftHug = petal(20f, 34f, 15f, 27f, 14f, 18f, 17f, 11f, 19f, 18f, 20f, 26f)
        val rightHug = petal(20f, 34f, 25f, 27f, 26f, 18f, 23f, 11f, 21f, 18f, 20f, 26f)
        if (fillColor != null) listOf(leftHug, rightHug, center).forEach { drawPath(it, fillColor) }
        listOf(leftHug, rightHug, center).forEach { drawPath(it, strokeColor, style = Stroke(width = stroke, cap = StrokeCap.Round)) }
    }
    if (accent != null) {
        drawLine(accent, Offset(14f * sx, 37f * sy), Offset(26f * sx, 37f * sy), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
private fun RainChainMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val x = size.width / 2f
        repeat(3) { index ->
            val cy = 3f + index * size.height / 3f
            drawCircle(SageDeep.copy(alpha = 0.75f), radius = 2.6f, center = Offset(x, cy))
            if (index < 2) {
                drawLine(Sage.copy(alpha = 0.55f), Offset(x, cy + 3.8f), Offset(x, cy + size.height / 3f - 3.8f), strokeWidth = 1.2f)
            }
        }
    }
}

// Bottom-nav glyphs: sun (Today), eave (Week), seedling (Progress), lotus (Create).
// Line-weight kept consistent so the row reads as one set.
@Composable
private fun NavIconMark(icon: NavIcon, selected: Boolean, modifier: Modifier = Modifier) {
    val color = if (selected) Ochre else SageDeep
    Canvas(modifier = modifier) {
        when (icon) {
            NavIcon.Sun -> {
                drawCircle(color, radius = size.minDimension * 0.22f, center = Offset(size.width / 2f, size.height / 2f), style = Stroke(width = 2f))
                repeat(8) { index ->
                    val angle = index * (kotlin.math.PI.toFloat() / 4f)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r1 = size.minDimension * 0.34f
                    val r2 = size.minDimension * 0.46f
                    drawLine(
                        color,
                        Offset(cx + r1 * kotlin.math.cos(angle), cy + r1 * kotlin.math.sin(angle)),
                        Offset(cx + r2 * kotlin.math.cos(angle), cy + r2 * kotlin.math.sin(angle)),
                        strokeWidth = 1.8f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            NavIcon.Roof -> {
                val apex = Offset(size.width / 2f, size.height * 0.24f)
                drawLine(color, apex, Offset(size.width * 0.12f, size.height * 0.58f), strokeWidth = 2f, cap = StrokeCap.Round)
                drawLine(color, apex, Offset(size.width * 0.88f, size.height * 0.58f), strokeWidth = 2f, cap = StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.18f, size.height * 0.66f), Offset(size.width * 0.82f, size.height * 0.66f), strokeWidth = 2f, cap = StrokeCap.Round)
            }
            NavIcon.Sprout -> {
                val cx = size.width / 2f
                val w = size.width
                val h = size.height
                // stem
                drawLine(color, Offset(cx, h * 0.88f), Offset(cx, h * 0.46f), strokeWidth = 1.8f, cap = StrokeCap.Round)
                // two symmetric leaves reaching up-and-out from the stem
                fun leaf(dir: Float) {
                    val path = Path().apply {
                        moveTo(cx, h * 0.62f)
                        quadraticTo(cx + dir * w * 0.30f, h * 0.42f, cx + dir * w * 0.27f, h * 0.24f)
                        quadraticTo(cx + dir * w * 0.05f, h * 0.42f, cx, h * 0.62f)
                        close()
                    }
                    drawPath(path, color)
                }
                leaf(-1f)
                leaf(1f)
            }
            NavIcon.Lotus -> drawLotus(strokeColor = color, accent = if (selected) Ochre else null, stroke = 1.8f)
        }
    }
}

private fun ExerciseBlock.defaultReps(): String = targetReps
    ?.let { Regex("\\d+").find(it)?.value }
    .orEmpty()

private fun ExerciseBlock.targetBubbleText(): String {
    val target = targetReps ?: targetSeconds?.let { "${it}s" } ?: "Open"
    return "$sets x $target"
}

// Splits a free-form rep target ("8-12 each side") into a compact ring label and a
// sublabel, so qualifiers don't blow out the 56sp center text.
private fun WorkoutStep.repTargetParts(): Pair<String, String> {
    val raw = (block.targetReps ?: block.defaultReps()).ifBlank { "—" }
    val match = Regex("^\\s*(\\d+(?:\\s*[-–]\\s*\\d+)?)\\s*(.*)$").find(raw)
    val main = match?.groupValues?.get(1)?.replace(Regex("\\s"), "")
    val rest = match?.groupValues?.get(2)?.trim().orEmpty()
    return when {
        main.isNullOrBlank() -> raw to "reps"
        rest.isBlank() -> main to "reps"
        else -> main to "reps · $rest"
    }
}

private fun WorkoutStep.targetDescription(units: UnitSystem): String {
    val effort = if (isTimed) "${block.targetSeconds}s" else "${block.targetReps ?: block.defaultReps()} reps"
    val load = block.targetWeight?.let { " · ${it.cleanString()} ${units.weightLabel()}" }.orEmpty()
    return "$effort$load · rest ${block.restSeconds}s"
}

private fun UnitSystem.weightLabel(): String = when (this) {
    UnitSystem.Imperial -> "lb"
    UnitSystem.Metric -> "kg"
}

private fun Double.cleanString(): String = if (this % 1.0 == 0.0) toInt().toString() else toString()

private fun SetLog.summary(units: UnitSystem): String {
    if (!completed) return "skipped"
    val parts = buildList {
        reps?.let { add("$it reps") }
        seconds?.let { add("${it}s") }
        weight?.let { add("${it.cleanString()} ${units.weightLabel()}") }
    }
    return parts.ifEmpty { listOf("completed") }.joinToString()
}

private fun TrainingGoal.label(): String = when (this) {
    TrainingGoal.GeneralFitness -> "General fitness"
    TrainingGoal.Strength -> "Strength"
    TrainingGoal.MuscleGain -> "Muscle gain"
    TrainingGoal.FatLoss -> "Fat loss"
    TrainingGoal.Mobility -> "Mobility"
    TrainingGoal.Endurance -> "Endurance"
}

private fun Equipment.label(): String = when (this) {
    Equipment.Bodyweight -> "Bodyweight"
    Equipment.Dumbbells -> "Dumbbells"
    Equipment.AdjustableDumbbells -> "Adjustable DBs"
    Equipment.ResistanceBands -> "Bands"
    Equipment.PullUpBar -> "Pull-up bar"
    Equipment.Bench -> "Bench"
    Equipment.YogaMat -> "Yoga mat"
    Equipment.YogaBlock -> "Yoga block"
    Equipment.Kettlebell -> "Kettlebell"
    Equipment.JumpRope -> "Jump rope"
    Equipment.CableMachine -> "Cable machine"
    Equipment.LatPulldownMachine -> "Lat pulldown"
    Equipment.SeatedRowMachine -> "Seated row"
    Equipment.ChestPressMachine -> "Chest press"
    Equipment.LegPressMachine -> "Leg press"
    Equipment.LegCurlMachine -> "Leg curl"
    Equipment.Treadmill -> "Treadmill"
    Equipment.StationaryBike -> "Bike"
    Equipment.RowingMachine -> "Rower"
}

private fun AdvisorIntent.label(): String = when (this) {
    AdvisorIntent.BuildNewPlan -> "New plan"
    AdvisorIntent.AdjustCurrentPlan -> "Adjust plan"
    AdvisorIntent.MakeEasier -> "Make easier"
    AdvisorIntent.MakeHarder -> "Make harder"
    AdvisorIntent.WorkAroundIssue -> "Work around issue"
    AdvisorIntent.BreakPlateau -> "Break plateau"
    AdvisorIntent.AddVariety -> "Add variety"
}

private fun AdvisorPromptMode.label(): String = when (this) {
    AdvisorPromptMode.Generate -> "Generate"
    AdvisorPromptMode.Refine -> "Refine"
    AdvisorPromptMode.Repair -> "Repair"
    AdvisorPromptMode.Substitute -> "Substitute"
    AdvisorPromptMode.Deload -> "Deload"
    AdvisorPromptMode.Progress -> "Progress"
}

private fun AdvisorCoachTone.label(): String = when (this) {
    AdvisorCoachTone.Balanced -> "Balanced"
    AdvisorCoachTone.Direct -> "Direct"
    AdvisorCoachTone.Gentle -> "Gentle"
    AdvisorCoachTone.Minimal -> "Minimal"
}

private fun AdvisorProgression.label(): String = when (this) {
    AdvisorProgression.Conservative -> "Conservative"
    AdvisorProgression.Moderate -> "Moderate"
    AdvisorProgression.Aggressive -> "Aggressive"
}

private fun AdvisorVariety.label(): String = when (this) {
    AdvisorVariety.Familiar -> "Familiar"
    AdvisorVariety.Balanced -> "Balanced"
    AdvisorVariety.Varied -> "Varied"
}

private fun MovementPattern.label(): String = when (this) {
    MovementPattern.HorizontalPush -> "horizontal push"
    MovementPattern.VerticalPush -> "vertical push"
    MovementPattern.HorizontalPull -> "horizontal pull"
    MovementPattern.VerticalPull -> "vertical pull"
    MovementPattern.Squat -> "squat"
    MovementPattern.Hinge -> "hinge"
    MovementPattern.Lunge -> "lunge"
    MovementPattern.Carry -> "carry"
    MovementPattern.Rotation -> "rotation"
    MovementPattern.AntiExtension -> "anti-extension"
    MovementPattern.AntiRotation -> "anti-rotation"
    MovementPattern.Balance -> "balance"
    MovementPattern.Stretch -> "stretch"
    MovementPattern.MobilityFlow -> "mobility flow"
    MovementPattern.CyclicalCardio -> "cardio"
    MovementPattern.Isolation -> "isolation"
    MovementPattern.Other -> "other"
}

private fun Weekday.shortLabel(): String = name.take(3)

private fun formatLogDate(epochMillis: Long): String {
    val zone = TimeZone.currentSystemDefault()
    val dateTime = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)
    val today = Clock.System.now().toLocalDateTime(zone).date
    fun cap(name: String) = name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
    val base = "${cap(dateTime.dayOfWeek.name)}, ${cap(dateTime.month.name)} ${dateTime.dayOfMonth}"
    return if (dateTime.date.year == today.year) base else "$base, ${dateTime.date.year}"
}

private fun isToday(epochMillis: Long): Boolean {
    val zone = TimeZone.currentSystemDefault()
    val day = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone).date
    val today = Clock.System.now().toLocalDateTime(zone).date
    return day == today
}
