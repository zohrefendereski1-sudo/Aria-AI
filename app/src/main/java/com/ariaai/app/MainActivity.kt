package com.ariaai.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

private val AriaGreen = Color(0xFF16834A)
private val AriaRed = Color(0xFFDA3434)
private val PageBackground = Color(0xFFF5F8F5)
private val Ink = Color(0xFF17231C)

private enum class AriaTab { Chat, History, Voice, Store, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AriaApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AriaApp() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("aria_ai", Context.MODE_PRIVATE) }
    val messages = remember {
        mutableStateListOf<String>().apply {
            val saved = preferences.getString("messages", "[]") ?: "[]"
            runCatching {
                val array = JSONArray(saved)
                for (i in 0 until array.length()) add(array.getString(i))
            }
        }
    }
    var draft by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(AriaTab.Chat) }
    var coins by remember { mutableLongStateOf(preferences.getLong("demo_coins", 0L)) }

    fun saveMessages() {
        val array = JSONArray()
        messages.forEach { array.put(it) }
        preferences.edit().putString("messages", array.toString()).apply()
    }

    MaterialTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Scaffold(
                containerColor = PageBackground,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AriaMark()
                                Column(Modifier.padding(start = 10.dp)) {
                                    Text("آریا AI", fontWeight = FontWeight.Bold, color = Ink)
                                    Text("نسخهٔ دوم · پیش‌نمایش", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(selectedTab == AriaTab.Chat, { selectedTab = AriaTab.Chat }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("گفتگو") })
                        NavigationBarItem(selectedTab == AriaTab.History, { selectedTab = AriaTab.History }, icon = { Icon(Icons.Default.History, null) }, label = { Text("تاریخچه") })
                        NavigationBarItem(selectedTab == AriaTab.Voice, { selectedTab = AriaTab.Voice }, icon = { Icon(Icons.Default.Mic, null) }, label = { Text("صوتی") })
                        NavigationBarItem(selectedTab == AriaTab.Store, { selectedTab = AriaTab.Store }, icon = { Icon(Icons.Default.ShoppingBag, null) }, label = { Text("فروشگاه") })
                        NavigationBarItem(selectedTab == AriaTab.Settings, { selectedTab = AriaTab.Settings }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("تنظیمات") })
                    }
                },
                bottomBar = {
                    Column {
                        if (selectedTab == AriaTab.Chat) {
                            MessageComposer(
                                value = draft,
                                onValueChange = { draft = it },
                                onSend = {
                                    if (draft.isNotBlank()) {
                                        messages.add(draft.trim())
                                        draft = ""
                                        saveMessages()
                                    }
                                }
                            )
                        }
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(selectedTab == AriaTab.Chat, { selectedTab = AriaTab.Chat }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("گفتگو") })
                            NavigationBarItem(selectedTab == AriaTab.History, { selectedTab = AriaTab.History }, icon = { Icon(Icons.Default.History, null) }, label = { Text("تاریخچه") })
                            NavigationBarItem(selectedTab == AriaTab.Voice, { selectedTab = AriaTab.Voice }, icon = { Icon(Icons.Default.Mic, null) }, label = { Text("صوتی") })
                            NavigationBarItem(selectedTab == AriaTab.Store, { selectedTab = AriaTab.Store }, icon = { Icon(Icons.Default.ShoppingBag, null) }, label = { Text("فروشگاه") })
                            NavigationBarItem(selectedTab == AriaTab.Settings, { selectedTab = AriaTab.Settings }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("تنظیمات") })
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (selectedTab) {
                        AriaTab.Chat -> ChatScreen(messages)
                        AriaTab.History -> HistoryScreen(messages)
                        AriaTab.Voice -> VoiceScreen()
                        AriaTab.Store -> StoreScreen(coins)
                        AriaTab.Settings -> SettingsScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatScreen(messages: List<String>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            WelcomeCard()
            Text("از کجا شروع کنیم؟", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            SuggestionCard("💡", "ایده‌پردازی", "برای یک پروژهٔ جدید ایده پیدا کن")
            SuggestionCard("📚", "یادگیری", "یک موضوع را ساده و مرحله‌به‌مرحله یاد بگیر")
            SuggestionCard("✍️", "نوشتن", "در نوشتن و بهتر کردن متن کمک بگیر")
        }
        items(messages) { message -> MessageCard(message) }
        item {
            Text("پیام‌ها فعلاً روی همین دستگاه ذخیره می‌شوند؛ پاسخ هوش مصنوعی هنوز متصل نشده است.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}

@Composable
private fun HistoryScreen(messages: List<String>) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("تاریخچهٔ گفتگو", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("پیام‌های آزمایشی ذخیره‌شده روی این دستگاه", color = Color.Gray, fontSize = 13.sp)
        if (messages.isEmpty()) {
            InfoCard("هنوز پیامی ذخیره نشده است. اولین پیام را در بخش گفتگو بنویس.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { MessageCard(it) }
            }
        }
    }
}

@Composable
private fun VoiceScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("گفتگوی صوتی", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        InfoCard("رابط گفتگوی صوتی آماده‌سازی شده است. برای فعال شدن میکروفون و صدای آریا، اتصال امن به سرویس گفتار باید اضافه شود.")
        Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(112.dp).background(Color(0xFFE5F3E9), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = AriaGreen, modifier = Modifier.size(48.dp))
            }
        }
        Text("انتخاب صدای آریا", fontWeight = FontWeight.SemiBold, color = Ink)
        InfoCard("صدای اول و دوم در نسخهٔ آزمایشی غیرفعال هستند.")
    }
}

@Composable
private fun StoreScreen(coins: Long) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("فروشگاه آریا", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F4EB)), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("کیف پول آزمایشی", color = Color.Gray)
                Text("$coins سکه", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = AriaGreen)
                Text("این موجودی فقط نمایشی است و ارزش پولی ندارد.", fontSize = 12.sp, color = Color.Gray)
            }
        }
        InfoCard("قالب‌ها، صداها و امکانات ویژه در این بخش قرار می‌گیرند. خرید و پرداخت واقعی هنوز فعال نیست.")
    }
}

@Composable
private fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("تنظیمات", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        InfoCard("حساب کاربری: ورود و ثبت‌نام پس از آماده شدن بک‌اند امن اضافه می‌شود.")
        InfoCard("زبان برنامه: فارسی و انگلیسی در نقشهٔ راه قرار دارند.")
        InfoCard("سرویس‌های هوش مصنوعی: اتصال ارائه‌دهندگان دیگر نیازمند بک‌اند امن است. کلید API را داخل برنامه یا GitHub وارد نکن.")
        InfoCard("حریم خصوصی: پیام‌های این پیش‌نمایش فقط به‌صورت محلی روی دستگاه ذخیره می‌شوند.")
    }
}

@Composable
private fun MessageCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F3EA)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(message, modifier = Modifier.padding(14.dp), color = Ink)
    }
}

@Composable
private fun InfoCard(message: String) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Text(message, modifier = Modifier.padding(16.dp), color = Ink, lineHeight = 23.sp)
    }
}

@Composable
private fun AriaMark() {
    Box(Modifier.size(42.dp).background(Color(0xFFE8F4EC), CircleShape), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AriaGreen)
    }
}

@Composable
private fun WelcomeCard() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(20.dp)) {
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
            Text("من آریا هستم؛ همراهت برای یادگیری، خلاقیت و پیدا کردن جواب سؤال‌ها.", color = Color(0xFF58645C), fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun SuggestionCard(emoji: String, title: String, subtitle: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 24.sp)
            Column(Modifier.padding(start = 12.dp)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MessageComposer(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit) {
    Surface(shadowElevation = 8.dp, color = Color.White) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).background(PageBackground, RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 13.dp)) {
                if (value.isEmpty()) Text("پیامت رو بنویس...", color = Color.Gray, fontSize = 14.sp)
                BasicTextField(value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), singleLine = true, textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink))
            }
            IconButton(onClick = onSend, modifier = Modifier.padding(start = 8.dp).background(AriaGreen, CircleShape)) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال", tint = Color.White)
            }
        }
    }
}
