package com.tracker75.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker75.core.AttendoCore
import com.tracker75.ui.components.*
import com.tracker75.ui.theme.AttendoColors
import com.tracker75.viewmodel.AttendoViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun SettingsAndHubScreen(vm: AttendoViewModel) {
    val snapshot by vm.snapshot.collectAsState()
    val deletedHistory by vm.deletedHistory.collectAsState()
    val syncKey = snapshot.optString("syncKey", "ATND-...")
    val currentTarget = snapshot.optJSONObject("report")?.optJSONObject("overall")?.optInt("targetPercent", 75) ?: 75
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var restoreCode by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.refreshDeletedHistory()
    }

    val deletedList = remember(deletedHistory) {
        (0 until deletedHistory.length()).map { deletedHistory.getJSONObject(it) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeading(
                label = "YOUR WORKSPACE · v13.1.0",
                title = "Hub & vault",
                detail = "Set your attendance goal and recover archived subjects."
            )
        }

        // Semester Target (Figma Make Hub)
        item {
            GlassCard {
                TileIcon(Icons.Rounded.TrackChanges, tint = AttendoColors.Amber, bg = AttendoColors.AmberSoft)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Semester target", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(
                    "Your target is used to calculate how many sessions you can miss and still stay on track.",
                    color = AttendoColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(70, 75, 80, 85).forEach { pct ->
                        GlassActionPill(
                            text = "$pct%",
                            selected = currentTarget == pct,
                            activeColor = AttendoColors.Indigo,
                            onClick = {
                                scope.launch {
                                    AttendoCore.invoke("set_setting", JSONObject().put("key", "global_target_percent").put("value", pct.toString()))
                                    vm.showBanner("Semester target set to $pct%")
                                    vm.refreshAll()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Recovery Vault
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TileIcon(Icons.Rounded.Archive, tint = AttendoColors.Indigo, bg = AttendoColors.AccentSoft)
                    GlassActionPill("Refresh", false, AttendoColors.Indigo, onClick = { vm.refreshDeletedHistory() })
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Recovery vault", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(
                    if (deletedList.isEmpty()) "No archived subjects — deleted items appear here."
                    else "Subjects you move here can be restored along with their attendance.",
                    color = AttendoColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        itemsIndexed(deletedList) { idx, item ->
            StaggeredEntrance(index = idx) {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.optString("label"), color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${item.optString("entityType").uppercase()} · ${item.optString("deletedAt").take(10)}", color = AttendoColors.TextSecondary, fontSize = 11.sp)
                        }
                        GlassActionPill(
                            text = "Restore",
                            selected = true,
                            activeColor = AttendoColors.Emerald,
                            icon = Icons.Rounded.Restore,
                            onClick = { vm.restoreDeletedItem(item.optLong("id")) }
                        )
                    }
                }
            }
        }

        // Cloud Sync & Delta OTA
        item {
            GlassCard {
                Text("Cloud Sync & Delta OTA", color = AttendoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Sync Key: $syncKey", color = AttendoColors.Indigo, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassActionPill("Backup", true, AttendoColors.Indigo, Icons.Rounded.CloudUpload, onClick = { vm.backupToCloud() }, modifier = Modifier.weight(1f))
                    GlassActionPill("Check OTA", false, AttendoColors.Emerald, Icons.Rounded.SystemUpdate, onClick = { vm.checkForUpdate(silent = false) }, modifier = Modifier.weight(1f))
                    GlassActionPill("Nudge", false, AttendoColors.Amber, Icons.Rounded.NotificationsActive, onClick = { vm.scheduleReminders(context) }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = restoreCode,
                        onValueChange = { restoreCode = it },
                        label = { Text("Restore Sync Key") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    GlassActionPill(
                        text = "Merge",
                        selected = true,
                        activeColor = AttendoColors.Emerald,
                        onClick = { if (restoreCode.isNotBlank()) vm.restoreFromCloud(restoreCode, "merge") }
                    )
                }
            }
        }
    }
}
