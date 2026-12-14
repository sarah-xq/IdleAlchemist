package com.example.idlealchemist.feature.trail

import com.example.idlealchemist.model.at
import com.example.idlealchemist.model.TrailRegion
import androidx.compose.runtime.derivedStateOf
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.LevelMap
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageStatus
import com.example.idlealchemist.model.earnedEssence
import com.example.idlealchemist.model.isOpen
import com.example.idlealchemist.feature.tutorial.tutorialTarget
import com.example.idlealchemist.model.TutorialTarget
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.WardrobeSlot
import com.example.idlealchemist.model.WardrobeState
import com.example.idlealchemist.model.equippedItem
import com.example.idlealchemist.ui.AlchemistProfileCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Color palette matching the HTML pixel-RPG design system. */
internal val ColorAbyssalSlate = Color(0xFF0E091B)
internal val ColorIronKeep = Color(0xFF1A132C)
internal val ColorWornLeather = Color(0xFF271C3D)
internal val ColorForgedSteel = Color(0xFF382E5C)
internal val ColorAetherCyan = Color(0xFF38D6D1)
internal val ColorDragonEmber = Color(0xFFE05338)
internal val ColorTransmutationGold = Color(0xFFEBB434)
internal val ColorWitchHazel = Color(0xFF9F5DE2)
internal val ColorAgedVellum = Color(0xFFEADCC9)
internal val ColorDustyAsh = Color(0xFF8E929E)

/**
 * Interactive Level Map representing the series of all levels.
 *
 * Implements the 2D scrolling forest map with connecting illuminated Bezier paths,
 * dark pine tree silhouettes, glowing spores, and interactive level nodes from the HTML spec.
 *
 * Encapsulates the [LevelMap] data structure:
 * - Internal ID ([LevelMap.id]): Cannot be accessed or modified by user. Enables scalability.
 * - Display World Name ([LevelMap.worldName]): Display-only name, unmodifiable by user.
 * - Loaded Level List ([LevelMap.levels]): Fixed order series of levels. Locked levels are inaccessible.
 *
 * @param profile Player profile snapshot.
 * @param levelMap Active level map definition.
 * @param availableMaps List of available level maps for map switching.
 * @param onSelectMap Callback when user switches maps.
 * @param levels Saved level progress keyed by stage number.
 * @param statuses Lock status of every level in the map.
 * @param selectedStage Stage currently inspected in the Tome modal, or null.
 * @param onStageSelected Called when a stage node is selected.
 * @param onDismissStage Called when the Tome modal is closed.
 * @param onPlayStage Called when an unlocked stage is played.
 * @param regions Where each region sits when [levelMap] is the whole continuous trail: each is
 * drawn in its own colours, the header follows the region on screen, and its name fades in as
 * the player scrolls into it. Empty for a single region.
 * @param modifier Layout modifier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrucibleTrailScreen(
    profile: AlchemistProfile,
    levelMap: LevelMap,
    availableMaps: List<LevelMap> = listOf(levelMap),
    onSelectMap: (Int) -> Unit = {},
    levels: Map<Int, LevelProgress>,
    statuses: Map<Int, StageStatus>,
    selectedStage: TrailStage?,
    onStageSelected: (TrailStage) -> Unit,
    onDismissStage: () -> Unit,
    onPlayStage: (TrailStage) -> Unit,
    /** Spendable Essence shown in the header; defaults to this map's completed rewards. */
    essenceCount: Long? = null,
    /** Outfit this alchemist wears; drives the still portrait on the profile card. */
    wardrobe: WardrobeState = WardrobeState(),
    /** Called with a new name when the player renames the alchemist from the profile card. */
    onRenameAlchemist: (String) -> Unit = {},
    regions: List<TrailRegion> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val stages = levelMap.levels
    // Each region is drawn in its own palette (Frostpine is snowy, Emberdeep fiery, and so on).
    // A single map uses its own theme everywhere.
    // Near a border the two regions' colours blend, so the trail never changes colour in a hard line.
    val mapPalette = paletteOf(levelMap.theme)
    fun paletteAtDp(y: Float): RegionPalette = blendedPaletteAt(regions, y, mapPalette)
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isListView by remember { mutableStateOf(false) }
    // The header floats over the trail and its height changes with the screen width (the title
    // can wrap), so the list view is pushed down by the header's measured height.
    var headerHeight by remember { mutableStateOf(DefaultHeaderHeight) }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    // The region in the middle of the screen drives the header and the title banner.
    var viewportHeightPx by remember { mutableStateOf(0) }
    val currentRegion by remember(regions) {
        derivedStateOf {
            val centerDp = with(density) { (scrollState.value + viewportHeightPx / 2).toDp().value }
            regions.at(centerDp)
        }
    }
    var bannerRegion by remember { mutableStateOf<TrailRegion?>(null) }
    LaunchedEffect(currentRegion?.name) {
        val region = currentRegion ?: return@LaunchedEffect
        bannerRegion = region
        delay(RegionBannerMillis)
        if (bannerRegion == region) bannerRegion = null
    }

    // Active (current) node
    val activeNode = stages.firstOrNull { statuses[it.number] == StageStatus.UNLOCKED }
        ?: stages.lastOrNull { statuses[it.number] == StageStatus.COMPLETED }
        ?: stages.firstOrNull()

    // Scroll to current active node on launch
    LaunchedEffect(levelMap.id, activeNode?.number) {
        if (!isListView && activeNode != null) {
            val yPx = activeNode.yPx
            val targetScroll = with(density) { (yPx.dp - 320.dp).toPx().toInt().coerceAtLeast(0) }
            scrollState.scrollTo(targetScroll)
        }
    }

    // Auto-dismiss toast
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2800)
            toastMessage = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAbyssalSlate)
            .onSizeChanged { size -> viewportHeightPx = size.height },
    ) {
        if (isListView) {
            // Compact List View Mode
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = headerHeight),
                contentAlignment = Alignment.TopCenter,
            ) {
                val horizontalPadding = if (maxWidth >= 720.dp) 32.dp else 16.dp

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = horizontalPadding,
                        vertical = 16.dp,
                    ),
                ) {
                    item(key = "player-summary") {
                        AlchemistProfileCard(
                            equipped = WardrobeSlot.entries.associateWith { slot ->
                                wardrobe.equippedItem(slot)
                            },
                            onRename = onRenameAlchemist,
                            profile = profile,
                            modifier = Modifier.padding(bottom = 20.dp),
                        )
                    }

                    itemsIndexed(
                        items = stages,
                        key = { _, stage -> stage.number },
                    ) { index, stage ->
                        val status = statuses[stage.number] ?: StageStatus.LOCKED
                        LevelMapNodeItem(
                            stage = stage,
                            status = status,
                            isLast = index == stages.lastIndex,
                            isSelected = selectedStage?.number == stage.number,
                            onClick = {
                                if (status == StageStatus.LOCKED) {
                                    toastMessage = "Trial ${stage.roman} (${stage.title}) is locked! Complete previous trials first."
                                } else {
                                    onStageSelected(stage)
                                }
                            },
                        )
                    }
                }
            }
        } else {
            // Visual 2D Forest Canvas Level Map Mode: tall enough for every node on this map.
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
            ) {
                val canvasWidth = maxWidth
                val canvasHeight = ((stages.maxOfOrNull { it.yPx } ?: 2450f) + 250f).dp
                val canvasWidthPx = with(density) { canvasWidth.toPx() }
                val canvasHeightPx = with(density) { canvasHeight.toPx() }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(canvasHeight)
                        .background(Brush.verticalGradient(colors = paletteOf(levelMap.theme).sky)),
                ) {
                    // Layer 1: Background Pine Trees & Spores
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // One sky down the whole trail: each region's own colours, fading into the next.
                        if (regions.isNotEmpty()) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    *trailSkyStops(regions, canvasHeight.value),
                                    startY = 0f,
                                    endY = size.height,
                                ),
                            )
                        }
                        // Pine Tree Silhouettes (Left and Right edges)
                        val random = Random(42)
                        // About one tree every 75dp of map, alternating sides.
                        val treeCount = (canvasHeight.value / 75f).toInt().coerceAtLeast(36)
                        for (i in 0 until treeCount) {
                            val isLeft = i % 2 == 0
                            val treeY = (i / treeCount.toFloat()) * canvasHeightPx + random.nextFloat() * 60f - 30f
                            val treeX = if (isLeft) {
                                (random.nextFloat() * 0.18f) * canvasWidthPx
                            } else {
                                (0.82f + random.nextFloat() * 0.18f) * canvasWidthPx
                            }
                            val scale = 0.75f + random.nextFloat() * 0.75f
                            val treeWidth = 120f * scale
                            val treeHeight = 190f * scale
                            val palette = paletteAtDp(treeY.toDp().value)
                            val fill = if (i % 3 == 0) palette.treeDark else palette.treeLight

                            val treePath = Path().apply {
                                moveTo(treeX, treeY)
                                lineTo(treeX - treeWidth / 2, treeY + treeHeight * 0.35f)
                                lineTo(treeX - treeWidth * 0.3f, treeY + treeHeight * 0.35f)
                                lineTo(treeX - treeWidth / 2 * 1.2f, treeY + treeHeight * 0.65f)
                                lineTo(treeX - treeWidth * 0.35f, treeY + treeHeight * 0.65f)
                                lineTo(treeX - treeWidth / 2 * 1.4f, treeY + treeHeight * 0.95f)
                                lineTo(treeX + treeWidth / 2 * 1.4f, treeY + treeHeight * 0.95f)
                                lineTo(treeX + treeWidth * 0.35f, treeY + treeHeight * 0.65f)
                                lineTo(treeX + treeWidth / 2 * 1.2f, treeY + treeHeight * 0.65f)
                                lineTo(treeX + treeWidth * 0.3f, treeY + treeHeight * 0.35f)
                                lineTo(treeX + treeWidth / 2, treeY + treeHeight * 0.35f)
                                close()
                            }
                            drawPath(path = treePath, color = fill, alpha = 0.5f)
                            if (palette.snowCaps) {
                                // Snow cap on the top tier.
                                val capPath = Path().apply {
                                    moveTo(treeX, treeY)
                                    lineTo(treeX - treeWidth * 0.28f, treeY + treeHeight * 0.2f)
                                    lineTo(treeX + treeWidth * 0.28f, treeY + treeHeight * 0.2f)
                                    close()
                                }
                                drawPath(path = capPath, color = Color(0xFFDDEEFF), alpha = 0.35f)
                            }
                        }

                        // Floating Spores / Fireflies
                        for (i in 0 until (canvasHeight.value / 68f).toInt().coerceAtLeast(40)) {
                            val sporeX = random.nextFloat() * canvasWidthPx
                            val sporeY = random.nextFloat() * canvasHeightPx
                            val radius = 3f + random.nextFloat() * 4f
                            val motes = paletteAtDp(sporeY.toDp().value)
                            val color = if (i % 2 == 0) motes.moteA else motes.moteB

                            drawCircle(
                                color = color.copy(alpha = 0.25f),
                                radius = radius * 2.5f,
                                center = Offset(sporeX, sporeY),
                            )
                            drawCircle(
                                color = color.copy(alpha = 0.8f),
                                radius = radius,
                                center = Offset(sporeX, sporeY),
                            )
                        }
                    }

                    // Layer 2: Connecting Winding Illuminated Bezier Path
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val pathEffectUnlocked = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))
                        val pathEffectLocked = PathEffect.dashPathEffect(floatArrayOf(12f, 16f))

                        for (i in 0 until stages.size - 1) {
                            val curr = stages[i]
                            val next = stages[i + 1]

                            val x1 = (curr.xPercent / 100f) * canvasWidthPx
                            val y1 = curr.yPx * density.density
                            val x2 = (next.xPercent / 100f) * canvasWidthPx
                            val y2 = next.yPx * density.density
                            val midY = (y1 + y2) / 2f

                            val path = Path().apply {
                                moveTo(x1, y1)
                                cubicTo(x1, midY, x2, midY, x2, y2)
                            }

                            val isSegmentUnlocked = (statuses[curr.number] == StageStatus.COMPLETED) &&
                                    (statuses[next.number] == StageStatus.COMPLETED || statuses[next.number] == StageStatus.UNLOCKED)

                            if (isSegmentUnlocked) {
                                // Outer Cyan Glow
                                drawPath(
                                    path = path,
                                    color = ColorAetherCyan.copy(alpha = 0.3f),
                                    style = Stroke(width = 16f, pathEffect = pathEffectUnlocked, cap = StrokeCap.Round),
                                )
                                // Main Illuminated Path
                                drawPath(
                                    path = path,
                                    color = ColorAetherCyan,
                                    style = Stroke(width = 7f, pathEffect = pathEffectUnlocked, cap = StrokeCap.Round),
                                )
                            } else {
                                // Locked Steel Path
                                drawPath(
                                    path = path,
                                    color = ColorForgedSteel.copy(alpha = 0.8f),
                                    style = Stroke(width = 5f, pathEffect = pathEffectLocked, cap = StrokeCap.Round),
                                )
                            }
                        }
                    }

                    // Region names written across the trail where each region begins.
                    regions.drop(1).forEach { region -> RegionBorderLabel(region) }

                    // Layer 3: Interactive Level Nodes & Cards
                    stages.forEach { stage ->
                        val status = statuses[stage.number] ?: StageStatus.LOCKED
                        val isCurrent = activeNode?.number == stage.number

                        val nodeX = (stage.xPercent / 100f) * canvasWidthPx
                        val nodeY = stage.yPx * density.density

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (nodeX - with(density) { 36.dp.toPx() }).toInt(),
                                        (nodeY - with(density) { 36.dp.toPx() }).toInt(),
                                    )
                                }
                                .size(72.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Floating Lantern Indicator for Active Node
                            if (isCurrent && status != StageStatus.LOCKED) {
                                Surface(
                                    color = ColorAbyssalSlate,
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, ColorAetherCyan),
                                    shadowElevation = 6.dp,
                                    // The node box is only 72dp wide; let the marker measure wider
                                    // than its parent so the text never wraps under the node.
                                    modifier = Modifier
                                        .offset(y = (-44).dp)
                                        .wrapContentSize(unbounded = true),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(ColorAetherCyan, CircleShape),
                                        )
                                        Text(
                                            text = "ALCHEMIST HERE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ColorAetherCyan,
                                            letterSpacing = 0.5.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }

                            // Node Button
                            val (nodeBg, nodeBorder, contentColor) = when {
                                status == StageStatus.COMPLETED -> Triple(ColorWornLeather, ColorTransmutationGold, ColorTransmutationGold)
                                status == StageStatus.UNLOCKED && stage.isBoss -> Triple(ColorWornLeather, ColorDragonEmber, ColorDragonEmber)
                                status == StageStatus.UNLOCKED -> Triple(ColorWornLeather, ColorAetherCyan, ColorAetherCyan)
                                else -> Triple(ColorIronKeep, ColorForgedSteel, ColorDustyAsh)
                            }

                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(nodeBg, RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (isCurrent) 3.dp else 2.dp,
                                        color = nodeBorder,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clickable {
                                        if (status == StageStatus.LOCKED) {
                                            toastMessage = "Trial ${stage.roman} (${stage.title}) is locked! Complete previous trials first."
                                        } else {
                                            onStageSelected(stage)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = when {
                                        status == StageStatus.COMPLETED -> "✓"
                                        status == StageStatus.LOCKED -> "🔒"
                                        stage.isBoss -> "👑"
                                        else -> stage.roman
                                    },
                                    // Numerals past 100 (CXXVIII) are long: shrink them to fit the node.
                                    fontSize = nodeLabelSize(stage.roman, 20f).sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor,
                                )
                            }
                        }

                        // Node Title Label Card below Node
                        val cardWidthDp = 160.dp
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (nodeX - with(density) { (cardWidthDp / 2).toPx() }).toInt(),
                                        (nodeY + with(density) { 38.dp.toPx() }).toInt(),
                                    )
                                }
                                .width(cardWidthDp)
                                .clickable {
                                    if (status == StageStatus.LOCKED) {
                                        toastMessage = "Trial ${stage.roman} (${stage.title}) is locked! Complete previous trials first."
                                    } else {
                                        onStageSelected(stage)
                                    }
                                },
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Surface(
                                color = ColorIronKeep.copy(alpha = 0.95f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (status == StageStatus.LOCKED) ColorForgedSteel else ColorWitchHazel,
                                ),
                                shadowElevation = 6.dp,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    if (stage.isBoss) {
                                        Text(
                                            text = "BOSS SANCTUM",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ColorDragonEmber,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(bottom = 2.dp),
                                        )
                                    }
                                    Text(
                                        text = "${stage.roman}. ${stage.title}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (status == StageStatus.LOCKED) ColorDustyAsh else ColorAgedVellum,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 15.sp,
                                        softWrap = true,
                                        maxLines = 2,
                                    )
                                    if (status == StageStatus.COMPLETED) {
                                        Text(
                                            text = "★★★",
                                            fontSize = 11.sp,
                                            color = ColorTransmutationGold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Layer 4: Fixed Top HUD Header, naming the region in the middle of the screen.
        val headerRegion = currentRegion
        TopFixedHUDHeader(
            worldName = headerRegion?.name ?: levelMap.worldName,
            subtitle = when {
                headerRegion != null && statuses[headerRegion.firstStage] == StageStatus.LOCKED ->
                    "Locked · Clear stage ${headerRegion.firstStage - 1} to enter"
                headerRegion != null -> headerRegion.subtitle
                levelMap.isOpen(levels) -> levelMap.subtitle
                else -> "Locked · Defeat stage ${levelMap.unlockAfterStage} to enter"
            },
            // Essence comes from completed stages' rewards; Sparks stay inside each stage.
            essenceCount = essenceCount ?: earnedEssence(stages, levels),
            levels = levels,
            isListView = isListView,
            availableMaps = availableMaps,
            currentMapId = levelMap.id,
            onSelectMap = onSelectMap,
            onToggleView = { isListView = !isListView },
            onCurrentNodeClick = {
                if (activeNode != null) {
                    val targetScroll = with(density) { (activeNode.yPx.dp - 320.dp).toPx().toInt().coerceAtLeast(0) }
                    coroutineScope.launch { scrollState.animateScrollTo(targetScroll) }
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { size -> headerHeight = with(density) { size.height.toDp() } }
                .tutorialTarget(TutorialTarget.TrailHeader),
        )

        // The name of the region just scrolled into, shown briefly under the header.
        if (!isListView) {
            RegionTitleBanner(
                region = bannerRegion,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = headerHeight + 24.dp),
            )
        }

        // Toast Notification Overlay
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
        ) {
            toastMessage?.let { msg ->
                Surface(
                    color = ColorIronKeep,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, ColorWitchHazel),
                    shadowElevation = 10.dp,
                    modifier = Modifier.padding(horizontal = 24.dp),
                ) {
                    Text(
                        text = msg,
                        color = ColorAgedVellum,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }

    // Tome Level Detail Modal
    if (selectedStage != null) {
        val stageIndex = stages.indexOf(selectedStage)

        TomeLevelDetailsModal(
            stage = selectedStage,
            status = statuses[selectedStage.number] ?: StageStatus.LOCKED,
            progress = levels[selectedStage.number] ?: LevelProgress(),
            previousStage = stages.getOrNull(stageIndex - 1),
            onPlay = { onPlayStage(selectedStage) },
            onDismiss = onDismissStage,
        )
    }
}

/** Font size for a stage's Roman numeral inside its round node, smaller for long numerals. */
internal fun nodeLabelSize(roman: String, full: Float): Float = when {
    roman.length <= 4 -> full
    roman.length <= 6 -> full * 0.72f
    else -> full * 0.58f
}

/** Header height assumed until it is first measured. */
private val DefaultHeaderHeight: Dp = 90.dp

