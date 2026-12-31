package com.tracker75.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker75.ui.components.GlassActionPill
import com.tracker75.ui.components.GlassCard
import com.tracker75.ui.components.PageHeading
import com.tracker75.ui.components.TileIcon
import com.tracker75.ui.components.physicsPressable
import com.tracker75.ui.theme.AttendoColors
import com.tracker75.viewmodel.AttendoViewModel
import com.tracker75.viewmodel.ChatMsg

@Composable
fun ProxyAIScreen(vm: AttendoViewModel) {
    val messages by vm.chatMessages.collectAsState()
    val aiLoading by vm.aiLoading.collectAsState()
    var prompt by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "What is my attendance?",
        "How many can I miss?",
        "Mark all present",
        "Recover a subject"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 84.dp)
    ) {
        PageHeading(
            label = "WORKSPACE ASSISTANT",
            title = "Attendo Copilot",
            detail = "Groq Live + Rust Distillation · Full app control",
            action = {
                GlassActionPill(
                    text = "Clear",
                    selected = false,
                    activeColor = AttendoColors.Rose,
                    onClick = { vm.clearChat() }
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Suggestion Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { qp ->
                GlassActionPill(
                    text = qp,
                    selected = false,
                    activeColor = AttendoColors.Indigo,
                    icon = Icons.Rounded.NorthEast,
                    onClick = { vm.sendAiChat(qp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Transcript
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg)
            }
            if (aiLoading) {
                item {
                    GlassCard(cornerRadius = 16.dp, contentPadding = PaddingValues(12.dp)) {
                        Text("COPILOT", color = AttendoColors.Indigo, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Thinking...", color = AttendoColors.TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Compose Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(AttendoColors.DeepSurface)
                .border(1.dp, AttendoColors.Line, RoundedCornerShape(22.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = {
                    Text(
                        "Ask about your attendance…",
                        color = AttendoColors.TextMuted,
                        fontSize = 13.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = AttendoColors.TextPrimary,
                    unfocusedTextColor = AttendoColors.TextPrimary
                ),
                modifier = Modifier.weight(1f),
                maxLines = 3
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .physicsPressable(scaleDown = 0.88f) {
                        if (prompt.isNotBlank()) {
                            vm.sendAiChat(prompt)
                            prompt = ""
                        }
                    }
                    .clip(CircleShape)
                    .background(AttendoColors.Selected),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send",
                    tint = AttendoColors.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(msg: ChatMsg) {
    val isUser = msg.role == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        GlassCard(
            cornerRadius = 18.dp,
            accentColor = if (isUser) AttendoColors.AccentLine else null,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.widthIn(max = 330.dp)
        ) {
            Text(
                text = if (isUser) "YOU" else "COPILOT",
                color = if (isUser) AttendoColors.Indigo else AttendoColors.Emerald,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = msg.content.replace("**", "").replace("### ", ""),
                color = AttendoColors.TextPrimary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            msg.actionCard?.let { card ->
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AttendoColors.MintSoft)
                        .border(0.8.dp, AttendoColors.Emerald.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TileIcon(Icons.Rounded.AutoAwesome, tint = AttendoColors.Emerald, bg = AttendoColors.MintSoft, size = 32.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(card.optString("title"), color = AttendoColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(card.optString("description"), color = AttendoColors.TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
