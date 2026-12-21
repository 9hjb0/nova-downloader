package com.nova.downloader

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.app.DownloadManager
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF0B0D16)
private val Panel = Color(0xFF171A29)
private val Violet = Color(0xFF8B5CF6)
private val Cyan = Color(0xFF22D3EE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp(initialSharedText = sharedTextFrom(intent)) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        setContent { NovaApp(initialSharedText = sharedTextFrom(intent)) }
    }

    private fun sharedTextFrom(intent: Intent?): String {
        if (intent?.action != Intent.ACTION_SEND) return ""
        return intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
    }
}

@Composable
private fun NovaApp(initialSharedText: String = "") {
    val context = androidx.compose.ui.platform.LocalContext.current
    var url by remember { mutableStateOf(initialSharedText.trim()) }
    var tab by remember { mutableStateOf(0) }
    var showFormatDialog by remember { mutableStateOf(false) }
    var selectedFormat by remember { mutableStateOf("MP4 • فيديو") }
    var selectedQuality by remember { mutableStateOf("أفضل جودة متاحة") }
    var status by remember { mutableStateOf("") }

    fun isWebLink(value: String): Boolean =
        value.startsWith("https://", true) || value.startsWith("http://", true)

    fun openFormatPicker() {
        if (!isWebLink(url.trim())) {
            status = "انسخ رابطاً يبدأ بـ https:// أو http:// أولاً."
        } else {
            status = ""
            showFormatDialog = true
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Violet, secondary = Cyan
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("الرئيسية") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Download, null) }, label = { Text("التحميلات") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.History, null) }, label = { Text("السجل") })
                    NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("الإعدادات") })
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Ink, Color(0xFF17112B)))).padding(padding).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("NOVA", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text(" DOWNLOADER", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("نزّل محتواك المسموح به بسهولة", color = Color.LightGray, fontSize = 14.sp)
                Spacer(Modifier.height(28.dp))
                if (tab == 0) {
                    Text("ما الذي تريد تنزيله؟", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = url, onValueChange = { url = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("ألصق رابط الفيديو هنا") },
                        shape = RoundedCornerShape(16.dp), singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val copied = clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty().trim()
                            if (copied.isNotBlank()) {
                                url = copied
                                status = if (copied.startsWith("https://", true) || copied.startsWith("http://", true)) "تم جلب الرابط من الحافظة." else "محتوى الحافظة ليس رابط ويب صالحاً."
                            } else {
                                status = "الحافظة فارغة."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("لصق الرابط من الحافظة") }
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { openFormatPicker() }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Default.Download, null)
                        Spacer(Modifier.width(8.dp))
                        Text("تحليل الرابط واختيار الصيغة", fontWeight = FontWeight.Bold)
                    }
                    if (status.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(status, color = Color(0xFFFFB4AB), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(22.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(18.dp)) {
                            Text("ملاحظة", color = Cyan, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text("يدعم هذا الإصدار تنزيل ملفات الفيديو والصوت ذات الروابط المباشرة. روابط صفحات المنصات تحتاج مستخرجاً خاصاً بكل منصة، ولا يتم تجاوز تسجيل الدخول أو DRM أو قيود الوصول.", color = Color.LightGray, lineHeight = 21.sp)
                        }
                    }
                } else {
                    Text(listOf("", "التحميلات", "سجل النشاط", "الإعدادات")[tab], color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("سيتم تجهيز هذا القسم ضمن مراحل التطوير التالية.", color = Color.LightGray)
                }
                Spacer(Modifier.weight(1f))
                Text("NOVA Downloader • v0.2.0", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
        if (showFormatDialog) {
            AlertDialog(
                onDismissRequest = { showFormatDialog = false },
                containerColor = Panel,
                title = { Text("اختر نوع التحميل", color = Color.White) },
                text = {
                    Column {
                        Text("الرابط: $url", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))
                        listOf("MP4 • فيديو", "MP3 • صوت", "الصيغة الأصلية").forEach { format ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedFormat == format, onClick = { selectedFormat = format })
                                Text(format, color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("الجودة", color = Cyan, fontWeight = FontWeight.Bold)
                        listOf("أفضل جودة متاحة", "1080p", "720p", "480p").forEach { quality ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedQuality == quality, onClick = { selectedQuality = quality })
                                Text(quality, color = Color.White)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        showFormatDialog = false
                        try {
                            val parsed = Uri.parse(url.trim())
                            val path = parsed.lastPathSegment.orEmpty().lowercase()
                            val isVideo = path.endsWith(".mp4") || path.endsWith(".m4v") || path.endsWith(".webm") || path.endsWith(".mov")
                            val isAudio = path.endsWith(".mp3") || path.endsWith(".m4a") || path.endsWith(".aac") || path.endsWith(".ogg") || path.endsWith(".wav")
                            val formatAllowed = when (selectedFormat) {
                                "MP4 • فيديو" -> isVideo
                                "MP3 • صوت" -> isAudio
                                else -> isVideo || isAudio
                            }
                            if (!formatAllowed) {
                                status = "الرابط ليس ملفاً مباشراً بصيغة $selectedFormat. تغيير الامتداد لا يحوّل الملف."
                            } else {
                                val fileName = URLUtil.guessFileName(url.trim(), null, null)
                                val request = DownloadManager.Request(parsed)
                                    .setTitle(fileName)
                                    .setDescription("NOVA Downloader")
                                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    .setAllowedOverMetered(true)
                                    .setAllowedOverRoaming(false)
                                    .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
                                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                manager.enqueue(request)
                                status = "بدأ تنزيل الملف المباشر. ستجد إشعاراً عند اكتماله."
                            }
                        } catch (e: Exception) {
                            status = "تعذر بدء التنزيل. تحقق من الرابط واتصال الإنترنت."
                        }
                    }) { Text("تنزيل", color = Cyan) }
                },
                dismissButton = { TextButton(onClick = { showFormatDialog = false }) { Text("إلغاء", color = Color.LightGray) } }
            )
        }
    }
}
