package com.tracker75.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

@Composable
fun SubjectsScreen(
    vm: AttendoViewModel,
    onOpenVault: () -> Unit
) {
    val snapshot by vm.snapshot.collectAsState()
    val subjects = snapshot.optJSONArray("subjects") ?: JSONArray()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<JSONObject?>(null) }
    var showSimDialog by remember { mutableStateOf(false) }

    val list = remember(subjects) { (0 until subjects.length()).map { subjects.getJSONObject(it) } }
    val defaultNextColor = SUBJECT_COLOR_PALETTE[list.size % SUBJECT_COLOR_PALETTE.size]
    var filterMode by remember { mutableStateOf("All") }
    val filteredSubjects = remember(list, filterMode) {
        when (filterMode) {
            "Safe" -> list.filter { it.getJSONObject("metrics").optBoolean("isEligible", true) }
            "At Risk" -> list.filter { !it.getJSONObject("metrics").optBoolean("isEligible", true) }
            "Theory" -> list.filter { it.getJSONObject("subject").optString("subject_type") == "theory" }
            "Lab" -> list.filter { it.getJSONObject("subject").optString("subject_type") == "lab" }
            else -> list
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PageHeading(
                label = "YOUR COURSES",
                title = "Subjects",
                detail = "Each course carries its own signature color across your timetable.",
                action = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassActionPill("Vault", false, AttendoColors.Amber, Icons.Rounded.Archive, onClick = onOpenVault)
                        GlassActionPill("What-If", false, AttendoColors.Indigo, Icons.Rounded.Calculate, onClick = { showSimDialog = true })
                        GlassActionPill("Add", true, AttendoColors.Selected, Icons.Rounded.Add, onClick = { showAddDialog = true })
                    }
                }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(listOf("All", "Safe", "At Risk", "Theory", "Lab")) { _, mode ->
                    GlassActionPill(
                        text = mode,
                        selected = filterMode == mode,
                        activeColor = if (mode == "At Risk") AttendoColors.Rose else AttendoColors.Cyan,
                        onClick = { filterMode = mode }
                    )
                }
            }
        }

        if (filteredSubjects.isEmpty()) {
            item {
                GlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TileIcon(Icons.AutoMirrored.Rounded.MenuBook)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No active subjects", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Add a subject or restore from the Recovery Vault.", color = AttendoColors.TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            itemsIndexed(filteredSubjects) { idx, item ->
                val subj = item.getJSONObject("subject")
                val metrics = item.getJSONObject("metrics")
                val pct = metrics.optInt("percent", 0)
                val tgt = metrics.optInt("targetPercent", 75)
                val eligible = metrics.optBoolean("isEligible", true)
                val bunks = metrics.optInt("maxBunkableHours", 0)
                val needed = metrics.optInt("neededConsecutiveHours", 0)
                val attended = metrics.optDouble("attendedHours", 0.0).toInt()
                val conducted = metrics.optDouble("conductedHours", 0.0).toInt()

                val subjColor = parseSubjectColor(
                    subj.optString("color"),
                    parseSubjectColor(SUBJECT_COLOR_PALETTE[idx % SUBJECT_COLOR_PALETTE.size])
                )
                val stFg = if (eligible) AttendoColors.Emerald else AttendoColors.Rose
                val stBg = if (eligible) AttendoColors.MintSoft else AttendoColors.RoseSoft
                val animRatio by animateFloatAsState(
                    targetValue = (pct / 100f).coerceIn(0f, 1f),
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
                    label = "subjProgress"
                )

                StaggeredEntrance(index = idx) {
                    GlassCard(accentColor = subjColor.copy(alpha = 0.75f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TileIcon(
                                    Icons.AutoMirrored.Rounded.MenuBook,
                                    tint = subjColor,
                                    bg = subjColor.copy(alpha = 0.18f),
                                    size = 38.dp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(subjColor)
                                )
                            }
                            StatusPill(
                                text = if (eligible) "On track" else "Below target",
                                fg = stFg,
                                bg = stBg
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(subj.optString("name"), color = AttendoColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${subj.optString("subject_type").uppercase()} · ${subj.optInt("credits", 3)} credits",
                            color = AttendoColors.TextSecondary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text("$pct%", color = subjColor, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            Text("$attended / $conducted sessions", color = AttendoColors.TextSecondary, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AttendoColors.ElevatedSurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animRatio)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(subjColor)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (eligible) "Safe to miss: $bunks hr(s)" else "Need $needed hr(s) for $tgt%",
                                color = stFg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlassActionPill("Edit", false, subjColor, onClick = { editingSubject = subj })
                                GlassActionPill("Move to vault", false, AttendoColors.Rose, Icons.Rounded.Archive, onClick = { vm.deleteSubject(subj.optLong("id")) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || editingSubject != null) {
        SubjectFormDialog(
            existing = editingSubject,
            defaultColor = defaultNextColor,
            onDismiss = {
                showAddDialog = false
                editingSubject = null
            },
            onSave = { name, colorHex, type, tgt, credits, pastAtt, pastTot ->
                vm.addOrUpdateSubject(
                    id = editingSubject?.optLong("id"),
                    name = name,
                    color = colorHex,
                    targetPercent = tgt,
                    subjectType = type,
                    isFrozen = false,
                    pastAttended = pastAtt,
                    pastTotal = pastTot,
                    credits = credits
                )
                showAddDialog = false
                editingSubject = null
            }
        )
    }

    if (showSimDialog) {
        WhatIfSimulatorDialog(onDismiss = { showSimDialog = false })
    }
}

@Composable
private fun SubjectFormDialog(
    existing: JSONObject?,
    defaultColor: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Int, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf(existing?.optString("name") ?: "") }
    var colorHex by remember { mutableStateOf(existing?.optString("color")?.takeIf { it.isNotBlank() } ?: defaultColor) }
    var type by remember { mutableStateOf(existing?.optString("subject_type") ?: "theory") }
    var target by remember { mutableStateOf((existing?.optInt("target_percent") ?: 75).toString()) }
    var credits by remember { mutableStateOf((existing?.optInt("credits") ?: 3).toString()) }
    var pastAtt by remember { mutableStateOf((existing?.optInt("past_attended") ?: 0).toString()) }
    var pastTot by remember { mutableStateOf((existing?.optInt("past_total") ?: 0).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AttendoColors.ElevatedSurface,
        title = {
            Text(
                if (existing == null) "New Subject" else "Edit Subject",
                color = AttendoColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Subject Name") })
                Text("Subject Color", color = AttendoColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(SUBJECT_COLOR_PALETTE) { _, hex ->
                        val c = parseSubjectColor(hex)
                        val selected = colorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .physicsPressable(scaleDown = 0.88f) { colorHex = hex }
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color(0x44FFFFFF),
                                    shape = CircleShape
                                )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassActionPill("Theory", type == "theory", AttendoColors.Indigo, onClick = { type = "theory" }, modifier = Modifier.weight(1f))
                    GlassActionPill("Lab", type == "lab", AttendoColors.Emerald, onClick = { type = "lab" }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target %") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = credits, onValueChange = { credits = it }, label = { Text("Credits") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pastAtt, onValueChange = { pastAtt = it }, label = { Text("Past Attended") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pastTot, onValueChange = { pastTot = it }, label = { Text("Past Total") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name.trim(),
                            colorHex,
                            type,
                            target.toIntOrNull() ?: 75,
                            credits.toIntOrNull() ?: 3,
                            pastAtt.toIntOrNull() ?: 0,
                            pastTot.toIntOrNull() ?: 0
                        )
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun WhatIfSimulatorDialog(onDismiss: () -> Unit) {
    var attended by remember { mutableStateOf("18") }
    var conducted by remember { mutableStateOf("20") }
    var addAttend by remember { mutableStateOf("0") }
    var addMiss by remember { mutableStateOf("3") }
    var resultText by remember { mutableStateOf("Adjust values & tap Simulate") }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AttendoColors.ElevatedSurface,
        title = { Text("What-If Bunk Simulator", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = attended, onValueChange = { attended = it }, label = { Text("Attended") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = conducted, onValueChange = { conducted = it }, label = { Text("Conducted") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = addAttend, onValueChange = { addAttend = it }, label = { Text("+ Attend") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = addMiss, onValueChange = { addMiss = it }, label = { Text("+ Bunk") }, modifier = Modifier.weight(1f))
                }
                Text(resultText, color = AttendoColors.Indigo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        confirmButton = {
            Button(onClick = {
                scope.launch {
                    val p = JSONObject()
                        .put("attended", attended.toDoubleOrNull() ?: 0.0)
                        .put("conducted", conducted.toDoubleOrNull() ?: 0.0)
                        .put("additional_attended", addAttend.toDoubleOrNull() ?: 0.0)
                        .put("additional_missed", addMiss.toDoubleOrNull() ?: 0.0)
                        .put("target_percent", 75)
                    AttendoCore.invoke("simulate_attendance", p).onSuccess { r ->
                        resultText = "${r.optInt("projectedPercent")}% · ${r.optString("statusMessage")}"
                    }
                }
            }) { Text("Simulate") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
