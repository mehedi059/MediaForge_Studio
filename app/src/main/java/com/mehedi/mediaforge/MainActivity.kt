package com.mehedi.mediaforge

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File
import java.io.FileOutputStream

enum class ToolScreen {
    DASHBOARD, VIDEO_TO_MP3, MP3_TRIM, VIDEO_TRIM
}

data class ToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val screen: ToolScreen?,
    val isComingSoon: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF090D16),
                    surface = Color(0xFF131B2E),
                    primary = Color(0xFF38BDF8),
                    secondary = Color(0xFFF43F5E)
                )
            ) {
                MediaForgeApp()
            }
        }
    }
}

@Composable
fun MediaForgeApp() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(ToolScreen.DASHBOARD) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (currentScreen) {
            ToolScreen.DASHBOARD -> DashboardScreen(
                onSelectTool = { tool ->
                    if (tool.isComingSoon) {
                        Toast.makeText(context, "পরবর্তী আপডেটে (ধাপ ৩) যুক্ত হবে!", Toast.LENGTH_SHORT).show()
                    } else if (tool.screen != null) {
                        currentScreen = tool.screen
                    }
                }
            )
            ToolScreen.VIDEO_TO_MP3 -> VideoToMp3Screen(onBack = { currentScreen = ToolScreen.DASHBOARD })
            ToolScreen.MP3_TRIM -> MediaTrimScreen(isVideo = false, onBack = { currentScreen = ToolScreen.DASHBOARD })
            ToolScreen.VIDEO_TRIM -> MediaTrimScreen(isVideo = true, onBack = { currentScreen = ToolScreen.DASHBOARD })
        }
    }
}

@Composable
fun DashboardScreen(onSelectTool: (ToolItem) -> Unit) {
    val tools = listOf(
        ToolItem("Video to MP3", "যেকোনো ভিডিও থেকে অডিও", Icons.Default.Audiotrack, Color(0xFF38BDF8), ToolScreen.VIDEO_TO_MP3),
        ToolItem("MP3 Trimmer", "অডিও কাটুন নিখুঁতভাবে", Icons.Default.ContentCut, Color(0xFFF43F5E), ToolScreen.MP3_TRIM),
        ToolItem("Video Trimmer", "ভিডিও ট্রিম ও ক্লিপ তৈরি", Icons.Default.MovieEdit, Color(0xFFA855F7), ToolScreen.VIDEO_TRIM),
        ToolItem("DOCX to PDF", "ওয়ার্ড ফাইল থেকে পিডিএফ", Icons.Default.PictureAsPdf, Color(0xFF10B981), null, isComingSoon = true),
        ToolItem("PDF to DOCX", "পিডিএফ থেকে এডিটেবল ওয়ার্ড", Icons.Default.Description, Color(0xFFF59E0B), null, isComingSoon = true)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "MediaForge Studio",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "All-in-One Converter & Editor",
            fontSize = 14.sp,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(tools) { tool ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            )
                        )
                        .clickable { onSelectTool(tool) }
                        .padding(18.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(tool.accentColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tool.icon,
                                contentDescription = tool.title,
                                tint = tool.accentColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = tool.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (tool.isComingSoon) "Coming in Phase 3" else tool.subtitle,
                            fontSize = 12.sp,
                            color = if (tool.isComingSoon) Color(0xFFF59E0B) else Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoToMp3Screen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var bitrate by remember { mutableStateOf("192k") }
    var isProcessing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("একটি ভিডিও ফাইল সিলেক্ট করুন") }
    var outputUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedUri = uri
            outputUri = null
            statusText = "ভিডিও সিলেক্ট হয়েছে। কনভার্ট বাটনে চাপুন।"
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        TopAppBar(
            title = { Text("Video to MP3", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { picker.launch("video/*") },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.VideoLibrary, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("গ্যালারি থেকে ভিডিও বেছে নিন")
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("অডিও কোয়ালিটি (Bitrate):", color = Color.White, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("128k", "192k", "320k").forEach { rate ->
                FilterChip(
                    selected = bitrate == rate,
                    onClick = { bitrate = rate },
                    label = { Text(rate) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val uri = selectedUri ?: return@Button
                isProcessing = true
                statusText = "MP3-তে রূপান্তর হচ্ছে, অপেক্ষা করুন..."
                val inputFile = copyUriToCache(context, uri, "input_video.mp4")
                val outFile = File(context.cacheDir, "MediaForge_${System.currentTimeMillis()}.mp3")

                val cmd = "-y -i \"${inputFile.absolutePath}\" -vn -acodec libmp3lame -ab $bitrate \"${outFile.absolutePath}\""
                FFmpegKit.executeAsync(cmd) { session ->
                    isProcessing = false
                    if (ReturnCode.isSuccess(session.returnCode)) {
                        val saved = saveToPublicMedia(context, outFile, outFile.name, "audio/mpeg", isAudio = true)
                        outputUri = saved
                        statusText = "সফলভাবে Music/MediaForge ফোল্ডারে সেভ হয়েছে!"
                    } else {
                        statusText = "কনভার্ট ব্যর্থ হয়েছে। অন্য ভিডিও চেষ্টা করুন।"
                    }
                }
            },
            enabled = selectedUri != null && !isProcessing,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (isProcessing) "প্রসেসিং হচ্ছে..." else "Convert to MP3", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        if (isProcessing) {
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(statusText, color = Color(0xFF38BDF8), fontSize = 14.sp)

        if (outputUri != null) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(outputUri, "audio/mpeg")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Play MP3"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("অডিওটি প্লে করুন")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaTrimScreen(isVideo: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var startTime by remember { mutableStateOf("00:00:00") }
    var endTime by remember { mutableStateOf("00:00:15") }
    var isProcessing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf(if (isVideo) "ভিডিও ফাইল সিলেক্ট করুন" else "অডিও (MP3) ফাইল সিলেক্ট করুন") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedUri = uri
            statusText = "ফাইল সিলেক্ট হয়েছে। সময় দিয়ে Trim চাপুন।"
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        TopAppBar(
            title = { Text(if (isVideo) "Video Trimmer" else "MP3 Trimmer", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { picker.launch(if (isVideo) "video/*" else "audio/*") },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (isVideo) "ভিডিও ফাইল বেছে নিন" else "অডিও ফাইল বেছে নিন")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = startTime,
                onValueChange = { startTime = it },
                label = { Text("Start (HH:MM:SS)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = endTime,
                onValueChange = { endTime = it },
                label = { Text("End (HH:MM:SS)") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val uri = selectedUri ?: return@Button
                isProcessing = true
                statusText = "ট্রিম করা হচ্ছে..."
                val ext = if (isVideo) "mp4" else "mp3"
                val inputFile = copyUriToCache(context, uri, "trim_input.$ext")
                val outFile = File(context.cacheDir, "Trimmed_${System.currentTimeMillis()}.$ext")

                val cmd = "-y -i \"${inputFile.absolutePath}\" -ss $startTime -to $endTime -c copy \"${outFile.absolutePath}\""
                FFmpegKit.executeAsync(cmd) { session ->
                    isProcessing = false
                    if (ReturnCode.isSuccess(session.returnCode)) {
                        saveToPublicMedia(
                            context,
                            outFile,
                            outFile.name,
                            if (isVideo) "video/mp4" else "audio/mpeg",
                            isAudio = !isVideo
                        )
                        statusText = "সফলভাবে ট্রিম হয়ে গ্যালারি/মিউজিক ফোল্ডারে সেভ হয়েছে!"
                    } else {
                        statusText = "ট্রিম ব্যর্থ হয়েছে। সময়ের ফরম্যাট (00:00:10) চেক করুন।"
                    }
                }
            },
            enabled = selectedUri != null && !isProcessing,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (isProcessing) "ট্রিম হচ্ছে..." else "Trim & Save", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        if (isProcessing) {
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(statusText, color = Color(0xFF38BDF8), fontSize = 14.sp)
    }
}

fun copyUriToCache(context: Context, uri: Uri, fileName: String): File {
    val file = File(context.cacheDir, fileName)
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(file).use { output ->
            input.copyTo(output)
        }
    }
    return file
}

fun saveToPublicMedia(context: Context, sourceFile: File, displayName: String, mimeType: String, isAudio: Boolean): Uri? {
    val collection = if (isAudio) {
        MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    } else {
        MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    }
    val subFolder = if (isAudio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES

    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
        put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
        put(MediaStore.MediaColumns.RELATIVE_PATH, "$subFolder/MediaForge")
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }

    val uri = context.contentResolver.insert(collection, values) ?: return null
    context.contentResolver.openOutputStream(uri)?.use { out ->
        sourceFile.inputStream().use { input ->
            input.copyTo(out)
        }
    }
    values.clear()
    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
    context.contentResolver.update(uri, values, null, null)
    return uri
}

