package com.tracker75.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker75.core.AttendoCore
import com.tracker75.ui.components.*
import com.tracker75.ui.theme.AttendoColors
import com.tracker75.viewmodel.AttendoViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TimetableScreen(
    vm: AttendoViewModel,
    onOpenCalendar: () -> Unit
) {
    val snapshot by vm.snapshot.collectAsState()
    val selectedDate by vm.selectedDate.collectAsState()
    val fullTimetable by vm.timetable.collectAsState()

    val report = snapshot.optJSONObject("report")
    val overall = report?.optJSONObject("overall")
    val theory = report?.optJSONObject("theory")
    val lab = report?.optJSONObject("lab")
    val dayClasses = snapshot.optJSONArray("dayClasses") ?: JSONArray()
    val subjects = snapshot.optJSONArray("subjects") ?: JSONArray()

    var showAddSlotDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var prefillDay by remember { mutableStateOf("Monday") }
    var prefillStart by remember { mutableStateOf("09:00") }
    var prefillEnd by remember { mutableStateOf("10:00") }
    var shiftTarget by remember { mutableStateOf<JSONObject?>(null) }
    var filter by remember { mutableStateOf("All") }
    var showFullWeekView by remember { mutableStateOf(false) }
    var simDeltaAtt by remember { mutableStateOf(0) }
    var simDeltaMiss by remember { mutableStateOf(0) }
    var showTargetSheet by remember { mutableStateOf(false) }

    val weekDays = remember {
        val cal = Calendar.getInstance()
        val dow = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
        cal.add(Calendar.DAY_OF_YEAR, -dow)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EE", Locale.US)
        val numFmt = SimpleDateFormat("d", Locale.US)
        (0..6).map {
            val d = cal.time
            val triple = Triple(fmt.format(d), dayFmt.format(d).take(2), numFmt.format(d))
            cal.add(Calendar.DAY_OF_YEAR, 1)
            triple
        }
    }

    val rawList = remember(dayClasses) { (0 until dayClasses.length()).map { dayClasses.getJSONObject(it) } }
    val filteredList = remember(rawList, filter) {
        when (filter) {
            "Present" -> rawList.filter { it.optCleanString("status") == "present" }
            "Absent" -> rawList.filter { it.optCleanString("status") == "absent" }
            else -> rawList
        }
    }
    val scope = rememberCoroutineScope()

    val pct = overall?.optInt("percent", 0) ?: 0
    val tgt = overall?.optInt("targetPercent", 75) ?: 75
    val attended = overall?.optDouble("attendedHours", 0.0)?.toInt() ?: 0
    val conducted = overall?.optDouble("conductedHours", 0.0)?.toInt() ?: 0
    val bunks = overall?.optInt("maxBunkableHours", 0) ?: 0
    val eligible = overall?.optBoolean("isEligible", true) ?: true

    val simAtt = (attended + simDeltaAtt).coerceAtLeast(0)
    val simCond = (conducted + simDeltaAtt + simDeltaMiss).coerceAtLeast(0)
    val displayPct = if (simCond > 0) ((simAtt * 100.0) / simCond).toInt() else pct
    val isSimActive = simDeltaAtt != 0 || simDeltaMiss != 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeading(
                label = "ATTENDANCE TRACKER",
                title = "Schedule",
                detail = selectedDate,
                action = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassActionPill(
                            text = "Undo",
                            selected = false,
                            activeColor = AttendoColors.Amber,
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            onClick = { vm.undoLastEdit() }
                        )
                        GlassActionPill(
                            text = "",
                            selected = true,
                            activeColor = AttendoColors.Indigo,
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = onOpenCalendar
                        )
                        GlassActionPill(
                            text = "Slot",
                            selected = true,
                            activeColor = AttendoColors.Selected,
                            icon = Icons.Rounded.Add,
                            onClick = { showAddSlotDialog = true }
                        )
                    }
                }
            )
        }

        // Interactive AttendanceHero with Live What-If
        item {
            StaggeredEntrance(index = 0) {
                val heroEligible = displayPct >= tgt
                GlassCard(accentColor = if (isSimActive) AttendoColors.Cyan else if (heroEligible) AttendoColors.Indigo else AttendoColors.Rose) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedLiquidRing(
                            percent = displayPct,
                            targetPercent = tgt,
                            size = 86.dp,
                            strokeWidth = 7.dp,
                            label = if (isSimActive) "WHAT-IF" else "OVERALL"
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = if (simCond == 0) "No sessions" else if (heroEligible) "On track" else "Below target",
                                fg = if (heroEligible) AttendoColors.Emerald else AttendoColors.Rose,
                                bg = if (heroEligible) AttendoColors.MintSoft else AttendoColors.RoseSoft
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (simCond > 0) "$simAtt / $simCond sessions" + (if (isSimActive) " (simulated)" else " attended") else "No attendance recorded",
                                color = AttendoColors.TextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "THEORY ${theory?.optInt("percent", 0) ?: 0}%",
                                    color = AttendoColors.IndigoLight,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "LAB ${lab?.optInt("percent", 0) ?: 0}%",
                                    color = AttendoColors.Cyan,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlassActionPill(
                            text = "+1 Attend",
                            selected = simDeltaAtt > 0,
                            activeColor = AttendoColors.Emerald,
                            onClick = { simDeltaAtt++ },
                            modifier = Modifier.weight(1f)
                        )
                        GlassActionPill(
                            text = "+1 Bunk",
                            selected = simDeltaMiss > 0,
                            activeColor = AttendoColors.Rose,
                            onClick = { simDeltaMiss++ },
                            modifier = Modifier.weight(1f)
                        )
                        if (isSimActive) {
                            GlassActionPill(
                                text = "Reset",
                                selected = true,
                                activeColor = AttendoColors.Cyan,
                                onClick = {
                                    simDeltaAtt = 0
                                    simDeltaMiss = 0
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3-Column Bento Stats (from Figma Make Stats)
        item {
            val presentToday = rawList.count { it.optCleanString("status") == "present" }
            val absentToday = rawList.count { it.optCleanString("status") == "absent" }
            val diff = pct - tgt
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBentoCard(
                    title = "Classes today",
                    value = rawList.size.toString().padStart(2, '0'),
                    sub = "$presentToday present · $absentToday absent",
                    icon = Icons.Rounded.Schedule,
                    tint = AttendoColors.Indigo,
                    bg = AttendoColors.AccentSoft,
                    modifier = Modifier.weight(1f)
                )
                StatBentoCard(
                    title = "Target",
                    value = "$tgt%",
                    sub = if (conducted > 0) "${if (diff > 0) "+" else ""}$diff pts · Tap" else "Tap to set",
                    icon = Icons.Rounded.TrackChanges,
                    tint = AttendoColors.Amber,
                    bg = AttendoColors.AmberSoft,
                    onClick = { showTargetSheet = true },
                    modifier = Modifier.weight(1f)
                )
                StatBentoCard(
                    title = "Safe to miss",
                    value = bunks.toString().padStart(2, '0'),
                    sub = if (eligible) "Remaining" else "Below target",
                    icon = Icons.Rounded.VerifiedUser,
                    tint = AttendoColors.Emerald,
                    bg = AttendoColors.MintSoft,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // WeekCard with Spring Sliding Selection
        item {
            val chosenIdx = weekDays.indexOfFirst { it.first == selectedDate }.coerceAtLeast(0)
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("This week", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(selectedDate, color = AttendoColors.TextSecondary, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val colW = maxWidth / 7
                    val pillOffset by animateDpAsState(
                        targetValue = colW * chosenIdx,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
                        label = "weekSlide"
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = pillOffset)
                            .width(colW)
                            .height(54.dp)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AttendoColors.Selected)
                            .border(0.9.dp, AttendoColors.Indigo.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDays.forEach { (iso, dayLbl, numLbl) ->
                            val sel = iso == selectedDate
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .physicsPressable(scaleDown = 0.92f) { vm.selectDate(iso) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    dayLbl,
                                    color = if (sel) AttendoColors.Indigo else AttendoColors.TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    numLbl,
                                    color = AttendoColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // ScheduleList Header + Today / Full Week Toggle + Segmented Filter
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionPill(
                        text = "Today's Classes",
                        selected = !showFullWeekView,
                        activeColor = AttendoColors.Indigo,
                        icon = Icons.Rounded.Today,
                        onClick = { showFullWeekView = false },
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionPill(
                        text = "Full Week Timetable",
                        selected = showFullWeekView,
                        activeColor = AttendoColors.Indigo,
                        icon = Icons.Rounded.ViewWeek,
                        onClick = { showFullWeekView = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!showFullWeekView) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "TIMETABLE",
                                color = AttendoColors.Indigo,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                            Text(
                                "Today's classes",
                                color = AttendoColors.TextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("All", "Present", "Absent").forEach { opt ->
                                GlassActionPill(
                                    text = opt,
                                    selected = filter == opt,
                                    activeColor = AttendoColors.Indigo,
                                    onClick = { filter = opt }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bulk Day Quick Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlassActionPill(
                            text = "All Present",
                            selected = false,
                            activeColor = AttendoColors.Emerald,
                            onClick = { vm.markEntireDay(selectedDate, "present") },
                            modifier = Modifier.weight(1f)
                        )
                        GlassActionPill(
                            text = "All Absent",
                            selected = false,
                            activeColor = AttendoColors.Rose,
                            onClick = { vm.markEntireDay(selectedDate, "absent") },
                            modifier = Modifier.weight(1f)
                        )
                        GlassActionPill(
                            text = "Holiday",
                            selected = false,
                            activeColor = AttendoColors.Amber,
                            onClick = { vm.markEntireDay(selectedDate, "holiday") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (showFullWeekView) {
            item(key = "full_week_matrix") {
                FullWeekTimetableMatrix(
                    fullTimetable = fullTimetable,
                    onDeleteSlot = { vm.deleteTimetableEntry(it) },
                    onAddEmptySlot = { day, start, end ->
                        prefillDay = day
                        prefillStart = start
                        prefillEnd = end
                        showAddSlotDialog = true
                    }
                )
            }
        } else if (filteredList.isEmpty()) {
            item {
                GlassCard(accentColor = AttendoColors.Indigo) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TileIcon(Icons.Rounded.CalendarMonth, tint = AttendoColors.Cyan, bg = AttendoColors.CyanWash)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            if (fullTimetable.length() == 0) "Build Your Timetable" else "No classes scheduled today",
                            color = AttendoColors.TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (fullTimetable.length() == 0) "Add your first class slot or paste your college timetable."
                            else "Pick another day or add a new class slot.",
                            color = AttendoColors.TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassActionPill(
                                text = "Add Class Slot",
                                selected = true,
                                activeColor = AttendoColors.Indigo,
                                icon = Icons.Rounded.Add,
                                onClick = { showAddSlotDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                            GlassActionPill(
                                text = "Paste Timetable",
                                selected = true,
                                activeColor = AttendoColors.Cyan,
                                icon = Icons.Rounded.ContentPaste,
                                onClick = { showImportDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        } else {
            itemsIndexed(filteredList) { idx, cls ->
                val cid = cls.optLong("id")
                StaggeredEntrance(index = idx + 1) {
                    DirectInteractiveClassCard(
                        cls = cls,
                        onMark = { st ->
                            val cur = cls.optCleanString("status")
                            vm.markInstance(cid, if (cur == st) null else st)
                        },
                        onShift = { shiftTarget = cls },
                        onUnshift = { vm.unshiftInstance(cid) }
                    )
                }
            }
        }

        // Real Database Insights (Zero Fake Sample Data)
        item {
            RealInsightsCard(
                subjects = subjects,
                heatmap = snapshot.optJSONObject("heatmap"),
                targetPct = tgt
            )
        }
    }

    if (showAddSlotDialog) {
        AddTimetableSlotDialog(
            subjects = subjects,
            initialDay = prefillDay,
            initialStart = prefillStart,
            initialEnd = prefillEnd,
            onDismiss = { showAddSlotDialog = false },
            onSave = { subjId, newSubjName, newSubjType, day, start, end, room ->
                if (subjId > 0L) {
                    vm.addTimetableEntry(subjId, day, start, end, room)
                } else if (newSubjName.isNotBlank()) {
                    scope.launch {
                        val nextColor = SUBJECT_COLOR_PALETTE[subjects.length() % SUBJECT_COLOR_PALETTE.size]
                        val p = JSONObject()
                            .put("name", newSubjName.trim())
                            .put("color", nextColor)
                            .put("target_percent", tgt)
                            .put("subject_type", newSubjType)
                            .put("is_frozen", 0)
                            .put("past_attended", 0)
                            .put("past_total", 0)
                            .put("credits", if (newSubjType == "lab") 2 else 3)
                        AttendoCore.invoke("add_subject", p).onSuccess { res ->
                            val newId = res.optLong("id", 0L)
                            if (newId > 0L) {
                                vm.addTimetableEntry(newId, day, start, end, room)
                            }
                        }
                    }
                }
                showAddSlotDialog = false
            }
        )
    }

    if (showImportDialog) {
        ImportTimetableDialog(
            onDismiss = { showImportDialog = false },
            onImport = { raw ->
                vm.extractAndImportTimetable(raw)
                showImportDialog = false
            }
        )
    }

    shiftTarget?.let { target ->
        ShiftLectureDialog(
            cls = target,
            onDismiss = { shiftTarget = null },
            onShift = { tgtDate, start, end, reason, perm ->
                vm.shiftInstance(target.optLong("id"), tgtDate, start, end, reason, perm)
                shiftTarget = null
            }
        )
    }

    if (showTargetSheet) {
        AlertDialog(
            onDismissRequest = { showTargetSheet = false },
            containerColor = AttendoColors.ElevatedSurface,
            title = { Text("Semester Target %", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(70, 75, 80, 85, 90).forEach { pctOpt ->
                        GlassActionPill(
                            text = "$pctOpt%",
                            selected = tgt == pctOpt,
                            activeColor = AttendoColors.Indigo,
                            onClick = {
                                scope.launch {
                                    AttendoCore.invoke("set_setting", JSONObject().put("key", "global_target_percent").put("value", pctOpt.toString()))
                                    vm.showBanner("Target set to $pctOpt%")
                                    vm.refreshAll()
                                    showTargetSheet = false
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTargetSheet = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun FullWeekTimetableMatrix(
    fullTimetable: JSONArray,
    onDeleteSlot: (Long) -> Unit,
    onAddEmptySlot: (String, String, String) -> Unit
) {
    val allSlots = remember(fullTimetable) {
        (0 until fullTimetable.length()).map { fullTimetable.getJSONObject(it) }
    }
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    // Build sorted period hour columns from existing slots + standard 09:00-17:00 fallback
    val periodColumns = remember(allSlots) {
        val set = linkedSetOf<Pair<String, String>>()
        allSlots
            .sortedBy { it.optString("start_time") }
            .forEach { set.add(it.optString("start_time") to it.optString("end_time")) }
        if (set.isEmpty()) {
            listOf(
                "09:00" to "10:00",
                "10:00" to "11:00",
                "11:00" to "12:00",
                "12:00" to "13:00",
                "14:00" to "15:00",
                "15:00" to "16:00"
            ).forEach { set.add(it) }
        }
        set.toList()
    }

    var selectedSlot by remember { mutableStateOf<JSONObject?>(null) }
    val hScroll = rememberScrollState()

    GlassCard(contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("WEEKLY GRID", color = AttendoColors.Indigo, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                Text("Swipe sideways to view all periods", color = AttendoColors.TextSecondary, fontSize = 12.sp)
            }
            Text(
                "${allSlots.size} total",
                color = AttendoColors.Indigo,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            // Sticky Day Column on the left
            Column(modifier = Modifier.width(56.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AttendoColors.ElevatedSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text("DAY", color = AttendoColors.TextMuted, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                days.forEach { day ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AttendoColors.ElevatedSurface)
                            .border(0.8.dp, AttendoColors.Line, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            day.take(3).uppercase(),
                            color = AttendoColors.TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Side-scrollable Period Columns
            Column(modifier = Modifier.horizontalScroll(hScroll)) {
                // Header Row (Period Hours)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    periodColumns.forEach { (start, end) ->
                        Box(
                            modifier = Modifier
                                .width(114.dp)
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AttendoColors.AccentSoft)
                                .border(0.8.dp, AttendoColors.AccentLine, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$start - $end",
                                color = AttendoColors.Indigo,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Day Rows x Period Columns
                days.forEach { day ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        periodColumns.forEach { (start, end) ->
                            val slot = allSlots.firstOrNull {
                                it.optString("day_of_week").equals(day, ignoreCase = true) &&
                                    it.optString("start_time") == start &&
                                    it.optString("end_time") == end
                            }
                            if (slot != null) {
                                val sColor = parseSubjectColor(slot.optString("subject_color"))
                                val room = slot.optString("room", "")
                                Column(
                                    modifier = Modifier
                                        .width(114.dp)
                                        .height(64.dp)
                                        .padding(vertical = 3.dp)
                                        .physicsPressable(scaleDown = 0.94f) { selectedSlot = slot }
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(sColor.copy(alpha = 0.18f))
                                        .border(1.dp, sColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = slot.optString("subject_name", "Subject"),
                                        color = AttendoColors.TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    if (room.isNotBlank()) {
                                        Text(
                                            text = room,
                                            color = sColor,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .width(114.dp)
                                        .height(64.dp)
                                        .padding(vertical = 3.dp)
                                        .physicsPressable(scaleDown = 0.94f) {
                                            onAddEmptySlot(day, start, end)
                                        }
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AttendoColors.ObsidianCanvas.copy(alpha = 0.5f))
                                        .border(0.6.dp, AttendoColors.Line.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+", color = AttendoColors.TextMuted, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedSlot?.let { slot ->
        AlertDialog(
            onDismissRequest = { selectedSlot = null },
            containerColor = AttendoColors.ElevatedSurface,
            title = { Text(slot.optString("subject_name", "Class Slot"), color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "${slot.optString("day_of_week")} Â· ${slot.optString("start_time")} â€“ ${slot.optString("end_time")}" +
                        slot.optString("room", "").takeIf { it.isNotBlank() }?.let { "\nRoom: $it" }.orEmpty(),
                    color = AttendoColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSlot(slot.optLong("id"))
                        selectedSlot = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AttendoColors.Rose, contentColor = AttendoColors.ObsidianCanvas)
                ) { Text("Delete Slot") }
            },
            dismissButton = {
                TextButton(onClick = { selectedSlot = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun StatBentoCard(
    title: String,
    value: String,
    sub: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    bg: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        TileIcon(icon = icon, tint = tint, bg = bg, size = 32.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, color = AttendoColors.TextSecondary, fontSize = 11.sp, maxLines = 1)
        Text(value, color = AttendoColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(sub, color = AttendoColors.TextMuted, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun DirectInteractiveClassCard(
    cls: JSONObject,
    onMark: (String) -> Unit,
    onShift: () -> Unit,
    onUnshift: () -> Unit
) {
    val name = cls.optCleanString("subject_name", "Subject")
    val start = cls.optCleanString("start_time", "09:00")
    val end = cls.optCleanString("end_time", "10:00")
    val room = cls.optCleanString("room", "")
    val status = cls.optCleanString("status", "")
    val isOverride = cls.optInt("is_override", 0) == 1
    val subjColor = parseSubjectColor(cls.optCleanString("subject_color"))

    val (stFg, stBg) = when (status) {
        "present" -> AttendoColors.Emerald to AttendoColors.MintSoft
        "absent" -> AttendoColors.Rose to AttendoColors.RoseSoft
        "holiday" -> AttendoColors.Amber to AttendoColors.AmberSoft
        "cancelled", "shifted" -> AttendoColors.TextSecondary to AttendoColors.ElevatedSurface
        else -> AttendoColors.Cyan to AttendoColors.AccentSoft
    }

    GlassCard(accentColor = subjColor.copy(alpha = 0.65f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(subjColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = AttendoColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    "$start - $end" + if (room.isNotBlank()) " · $room" else "",
                    color = AttendoColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            StatusPill(
                text = if (status.isBlank()) "Unmarked" else status.replaceFirstChar { it.uppercase() },
                fg = stFg,
                bg = stBg
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (isOverride) {
                GlassActionPill("Unshift", true, AttendoColors.Amber, onClick = onUnshift)
            } else {
                GlassActionPill("Shift", false, AttendoColors.Cyan, Icons.Rounded.SwapHoriz, onClick = onShift)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GlassActionPill("Present", status == "present", AttendoColors.Emerald, onClick = { onMark("present") }, modifier = Modifier.weight(1f))
            GlassActionPill("Absent", status == "absent", AttendoColors.Rose, onClick = { onMark("absent") }, modifier = Modifier.weight(1f))
            GlassActionPill("Holiday", status == "holiday", AttendoColors.Amber, onClick = { onMark("holiday") }, modifier = Modifier.weight(1f))
            GlassActionPill("Cancel", status == "cancelled", AttendoColors.IndigoLight, onClick = { onMark("cancelled") }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun RealInsightsCard(
    subjects: JSONArray,
    heatmap: JSONObject?,
    targetPct: Int
) {
    val streak = heatmap?.optInt("currentStreak", 0) ?: 0
    val bestStreak = heatmap?.optInt("longestStreak", 0) ?: 0
    val activeDays = heatmap?.optInt("activeDaysCount", 0) ?: 0
    val subjList = remember(subjects) { (0 until subjects.length()).map { subjects.getJSONObject(it) } }

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("LIVE INSIGHTS", color = AttendoColors.Cyan, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                Text("Attendance Health", color = AttendoColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            StatusPill(
                text = "$streak day streak",
                fg = AttendoColors.Amber,
                bg = AttendoColors.AmberSoft
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassActionPill("Best: $bestStreak d", false, AttendoColors.IndigoLight, onClick = {}, modifier = Modifier.weight(1f))
            GlassActionPill("Active: $activeDays d", false, AttendoColors.Emerald, onClick = {}, modifier = Modifier.weight(1f))
            GlassActionPill("Goal: $targetPct%", false, AttendoColors.Cyan, onClick = {}, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (subjList.isEmpty()) {
            Text(
                "Add subjects & mark classes to see real per-subject analytics here.",
                color = AttendoColors.TextSecondary,
                fontSize = 12.sp
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                subjList.take(6).forEach { item ->
                    val s = item.getJSONObject("subject")
                    val m = item.getJSONObject("metrics")
                    val pct = m.optInt("percent", 0)
                    val sColor = parseSubjectColor(s.optCleanString("color"))
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.optCleanString("name", "Subject"), color = AttendoColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("$pct%", color = sColor, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(AttendoColors.ElevatedSurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((pct / 100f).coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(sColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportTimetableDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AttendoColors.ElevatedSurface,
        title = { Text("Paste Timetable", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Example:\nMonday\n09:00 10:00 Operating Systems\n10:00 11:00 DBMS",
                    color = AttendoColors.TextSecondary,
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("Timetable text") },
                    minLines = 4,
                    maxLines = 8
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (rawText.isNotBlank()) onImport(rawText) }) { Text("Import") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddTimetableSlotDialog(
    subjects: JSONArray,
    initialDay: String = "Monday",
    initialStart: String = "09:00",
    initialEnd: String = "10:00",
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, String, String, String) -> Unit
) {
    val subjectList = remember(subjects) {
        (0 until subjects.length()).map { subjects.getJSONObject(it).getJSONObject("subject") }
    }
    var createNewMode by remember(subjectList) { mutableStateOf(subjectList.isEmpty()) }
    var selectedSubjId by remember { mutableStateOf(subjectList.firstOrNull()?.optLong("id") ?: 0L) }
    var newSubjName by remember { mutableStateOf("") }
    var newSubjType by remember { mutableStateOf("theory") }
    var day by remember(initialDay) { mutableStateOf(initialDay) }
    var start by remember(initialStart) { mutableStateOf(initialStart) }
    var end by remember(initialEnd) { mutableStateOf(initialEnd) }
    var room by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AttendoColors.ElevatedSurface,
        title = { Text("Add Timetable Slot", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (subjectList.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(subjectList) { _, s ->
                            val sid = s.optLong("id")
                            GlassActionPill(
                                text = s.optString("name"),
                                selected = !createNewMode && sid == selectedSubjId,
                                activeColor = AttendoColors.Indigo,
                                onClick = {
                                    createNewMode = false
                                    selectedSubjId = sid
                                }
                            )
                        }
                        item {
                            GlassActionPill(
                                text = "+ New",
                                selected = createNewMode,
                                activeColor = AttendoColors.Emerald,
                                onClick = { createNewMode = true }
                            )
                        }
                    }
                }
                if (createNewMode) {
                    OutlinedTextField(
                        value = newSubjName,
                        onValueChange = { newSubjName = it },
                        label = { Text("New Subject Name") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassActionPill("Theory", newSubjType == "theory", AttendoColors.Indigo, onClick = { newSubjType = "theory" }, modifier = Modifier.weight(1f))
                        GlassActionPill("Lab", newSubjType == "lab", AttendoColors.Cyan, onClick = { newSubjType = "lab" }, modifier = Modifier.weight(1f))
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")) { _, d ->
                        GlassActionPill(
                            text = d.take(3),
                            selected = day.equals(d, ignoreCase = true),
                            activeColor = AttendoColors.Cyan,
                            onClick = { day = d }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room (optional)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val targetId = if (createNewMode) 0L else selectedSubjId
                    onSave(targetId, newSubjName, newSubjType, day, start, end, room)
                },
                enabled = if (createNewMode) newSubjName.isNotBlank() else selectedSubjId > 0
            ) { Text("Save Slot") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ShiftLectureDialog(
    cls: JSONObject,
    onDismiss: () -> Unit,
    onShift: (String, String, String, String, Boolean) -> Unit
) {
    var tgtDate by remember { mutableStateOf(cls.optString("date", "")) }
    var start by remember { mutableStateOf("14:00") }
    var end by remember { mutableStateOf("15:00") }
    var reason by remember { mutableStateOf("Rescheduled") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AttendoColors.ElevatedSurface,
        title = { Text("Shift ${cls.optString("subject_name")}", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = tgtDate, onValueChange = { tgtDate = it }, label = { Text("Target Date (YYYY-MM-DD)") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") })
            }
        },
        confirmButton = {
            Button(onClick = { onShift(tgtDate, start, end, reason, false) }) { Text("Shift Class") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
