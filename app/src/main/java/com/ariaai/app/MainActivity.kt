package com.ariaai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider

private val AriaGreen = Color(0xFF16834A)
private val AriaRed = Color(0xFFDA3434)
private val PageBackground = Color(0xFFF5F8F5)
private val Ink = Color(0xFF17231C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AriaApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AriaApp() {
    var draft by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<String>() }

    MaterialTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Scaffold(
                containerColor = PageBackground,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AriaMark()
                                Column(modifier = Modifier.padding(start = 10.dp)) {
                                    Text("آریا AI", fontWeight = FontWeight.Bold, color = Ink)
                                    Text("دستیار هوشمند تو", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { }) {
                                Icon(Icons.Default.Menu, contentDescription = "منو")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                    )
                },
                bottomBar = {
                    MessageComposer(
                        value = draft,
                        onValueChange = { draft = it },
                        onSend = {
                            if (draft.isNotBlank()) {
                                messages.add(draft.trim())
                                draft = ""
                            }
                        }
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(Modifier.height(12.dp))
                        WelcomeCard()
                    }
                    item {
                        Text(
                            "از کجا شروع کنیم؟",
                            color = Ink,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SuggestionCard("💡", "ایده‌پردازی", "برای یک پروژهٔ جدید ایده پیدا کن")
                            SuggestionCard("📚", "یادگیری", "یک موضوع را ساده و مرحله‌به‌مرحله یاد بگیر")
                            SuggestionCard("✍️", "نوشتن", "در نوشتن و بهتر کردن متن کمک بگیر")
                        }
                    }
                    items(messages) { message ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F3EA)),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(message, modifier = Modifier.padding(14.dp), color = Ink)
                        }
                    }
                    if (messages.isNotEmpty()) {
                        item {
                            Text(
                                "این نسخه نمایشی است؛ اتصال هوش مصنوعی در مرحلهٔ بعد اضافه می‌شود.",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AriaMark() {
    Box(
        modifier = Modifier.size(42.dp).background(Color(0xFFE8F4EC), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AriaGreen)
    }
}

@Composable
private fun WelcomeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("سلام! خوش اومدی 👋", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.size(width = 22.dp, height = 5.dp).background(AriaGreen))
                    Box(Modifier.size(width = 22.dp, height = 5.dp).background(Color.LightGray))
                    Box(Modifier.size(width = 22.dp, height = 5.dp).background(AriaRed))
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "من آریا هستم؛ همراهت برای یادگیری، خلاقیت و پیدا کردن جواب سؤال‌ها.",
                color = Color(0xFF58645C),
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun SuggestionCard(emoji: String, title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 24.sp)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MessageComposer(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit) {
    Surface(shadowElevation = 8.dp, color = Color.White) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f).background(PageBackground, RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 13.dp)
            ) {
                if (value.isEmpty()) {
                    Text("پیامت رو بنویس...", color = Color.Gray, fontSize = 14.sp)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink)
                )
            }
            IconButton(onClick = onSend, modifier = Modifier.padding(start = 8.dp).background(AriaGreen, CircleShape)) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال", tint = Color.White)
            }
        }
    }
}
