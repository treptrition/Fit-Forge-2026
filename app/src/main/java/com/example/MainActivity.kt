package com.example

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import android.util.Log
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.AlarmManager
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.center
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.InputStream
import com.example.analytics.DailyRecoveryMetrics
import com.example.analytics.DataPoint
import com.example.analytics.LocalPredictiveEngine
import com.example.analytics.RecoveryAnalytics
import com.example.data.*
import com.example.api.GeminiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

// --- Exercise Split Helper Structures ---
data class ExerciseItem(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val isCompleted: Boolean = false
)

fun getExercisesForFocus(focus: String): List<ExerciseItem> {
    return when (focus) {
        "Push Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Flat Bench Press", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Incline Dumbbell Press", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Overhead Barbell Press", "Shoulders"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Lateral Raise", "Shoulders"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Cable Tricep Pushdown", "Triceps")
        )
        "Pull Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Lat Pulldown (Vertical Pull)", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Row (Horizontal Row)", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Incline Dumbbell Curl", "Biceps"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Face Pulls", "Rear Delts")
        )
        "Legs Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Back Squat", "Legs"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Romanian Deadlift", "Hamstrings"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Standing Calf Raise", "Calves"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Hanging Leg Raise", "Abs")
        )
        "Upper Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Bench Press", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Lat Pulldown", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Shoulder Press", "Shoulders"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Seated Cable Row", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Hammer Curl", "Biceps"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Cable Tricep Pushdown", "Triceps")
        )
        "Lower Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Back Squat", "Legs"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Romanian Deadlift", "Hamstrings"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Leg Press", "Legs"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Seated Calf Raise", "Calves"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Plank", "Abs")
        )
        "Full Body Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Back Squat", "Legs"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Flat Bench Press", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Lat Pulldown", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Lateral Raise", "Shoulders"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Hanging Leg Raise", "Abs")
        )
        "Chest Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Flat Bench Press", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Incline Dumbbell Press", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Chest Fly", "Chest")
        )
        "Back Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Lat Pulldown (Vertical Pull)", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Row (Horizontal Row)", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Pull-ups", "Back")
        )
        "Shoulders Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Overhead Barbell Press", "Shoulders"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Lateral Raise", "Shoulders"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Face Pulls", "Shoulders")
        )
        "Arms Day" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Bicep Curl", "Biceps"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Cable Tricep Pushdown", "Triceps"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Hammer Curl", "Biceps"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Tricep Overhead Extension", "Triceps")
        )
        "Power Upper" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Flat Bench Press (Heavy)", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Row (Heavy)", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Overhead Barbell Press (Heavy)", "Shoulders")
        )
        "Power Lower" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Barbell Back Squat (Heavy)", "Legs"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Deadlift (Heavy)", "Legs/Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Leg Press", "Legs")
        )
        "Hypertrophy Upper" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Incline Dumbbell Press", "Chest"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Lat Pulldown", "Back"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Lateral Raise", "Shoulders"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Incline Bicep Curl", "Biceps"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Tricep Pushdown", "Triceps")
        )
        "Hypertrophy Lower" -> listOf(
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Dumbbell Romanian Deadlift", "Hamstrings"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Leg Press", "Legs"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Leg Extension", "Legs"),
            ExerciseItem(java.util.UUID.randomUUID().toString(), "Standing Calf Raise", "Calves")
        )
        else -> emptyList()
    }
}

fun generateDefaultSplitSchedule(split: String, activeDays: List<String>): Map<String, List<ExerciseItem>> {
    val schedule = mutableMapOf<String, List<ExerciseItem>>()
    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    
    val activeSplitDays = when (split) {
        "Push Pull Legs" -> listOf("Push Day", "Pull Day", "Legs Day")
        "Upper Lower" -> listOf("Upper Day", "Lower Day")
        "Bro Split" -> listOf("Chest Day", "Back Day", "Shoulders Day", "Arms Day", "Legs Day")
        "Powerbuilding" -> listOf("Power Upper", "Power Lower", "Hypertrophy Upper", "Hypertrophy Lower")
        else -> listOf("Full Body Day")
    }

    var splitIdx = 0
    for (day in daysOfWeek) {
        if (activeDays.contains(day)) {
            val currentSplitLabel = activeSplitDays[splitIdx % activeSplitDays.size]
            splitIdx++
            schedule[day] = getExercisesForFocus(currentSplitLabel)
        } else {
            schedule[day] = emptyList() // Rest Day
        }
    }
    return schedule
}

fun serializeSchedule(schedule: Map<String, List<ExerciseItem>>): String {
    val root = org.json.JSONObject()
    for ((day, exercises) in schedule) {
        val arr = org.json.JSONArray()
        for (ex in exercises) {
            arr.put(org.json.JSONObject().apply {
                put("id", ex.id)
                put("name", ex.name)
                put("muscleGroup", ex.muscleGroup)
                put("isCompleted", ex.isCompleted)
            })
        }
        root.put(day, arr)
    }
    return root.toString()
}

fun deserializeSchedule(jsonStr: String): Map<String, List<ExerciseItem>> {
    val schedule = mutableMapOf<String, List<ExerciseItem>>()
    try {
        val root = org.json.JSONObject(jsonStr)
        val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        for (day in daysOfWeek) {
            val list = mutableListOf<ExerciseItem>()
            if (root.has(day)) {
                val arr = root.getJSONArray(day)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    list.add(ExerciseItem(
                        id = obj.optString("id", ""),
                        name = obj.optString("name", ""),
                        muscleGroup = obj.optString("muscleGroup", ""),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    ))
                }
            }
            schedule[day] = list
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return schedule
}

fun decodeUriToBitmap(context: android.content.Context, uri: android.net.Uri): android.graphics.Bitmap? {
    return try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: java.lang.Exception) {
        e.printStackTrace()
        null
    }
}

// --- Elegant Athletic Colors ---
val DarkBg = Color(0xFF08090D)
val DarkPanel = Color(0xFF11131A)
val DarkPanel2 = Color(0xFF181B24)
val VoltGreen = Color(0xFFB8EF46)
val AthleticCyan = Color(0xFF35C7D6)
val EnergyCoral = Color(0xFFFF6B6B)
val LightSilver = Color(0xFFF5F7FB)
val SoftGray = Color(0xFFA6ADBB)
val DarkMuted = Color(0xFF6F7786)
val DividerLine = Color(0x1AFFFFFF)

val DMSansFontFamily = FontFamily.SansSerif

enum class Tab(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Home),
    TRAIN("Track Train", Icons.Default.FitnessCenter),
    RECOVER("Predict Recover", Icons.Default.OfflineBolt),
    NUTRITION("Diet Fuel", Icons.Default.Restaurant),
    PROFILE("Profile", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    private lateinit var dataStore: LocalDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dataStore = LocalDataStore(this)
        createNotificationChannel()

        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                FitForgeApp(dataStore = dataStore)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Supplement Reminders"
            val descriptionText = "Get daily reminders to take your prescribed supplements on time."
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("supplement_reminders", name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

fun sendSupplementNotification(context: Context, title: String, message: String) {
    val channelId = "supplement_reminders"
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        System.currentTimeMillis().toInt(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.d("Notification", "POST_NOTIFICATIONS permission not granted.")
                return
            }
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun scheduleSupplementAlarm(context: Context, supplementName: String, timeString: String) {
    try {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val date = sdf.parse(timeString) ?: return
        val calendar = Calendar.getInstance().apply {
            val timeCal = Calendar.getInstance().apply { time = date }
            set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            
            // If the time has already passed today, schedule for tomorrow
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("title", "Supplement Reminder: $supplementName 💊")
            putExtra("message", "Time to take your scheduled dose of $supplementName.")
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            supplementName.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun FitForgeLogoBranding(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // 1. Main Left Slash of the FitForge Logo
        val path1 = Path().apply {
            moveTo(width * 0.435f, height * 0.731f)
            lineTo(width * 0.296f, height * 0.731f)
            cubicTo(
                width * 0.25f, height * 0.731f,
                width * 0.25f, height * 0.694f,
                width * 0.287f, height * 0.657f
            )
            lineTo(width * 0.62f, height * 0.324f)
            lineTo(width * 0.75f, height * 0.324f)
            lineTo(width * 0.75f, height * 0.417f)
            lineTo(width * 0.435f, height * 0.731f)
            close()
        }
        drawPath(path = path1, color = Color.White)

        // 2. Secondary Right Slash of the FitForge Logo
        val path2 = Path().apply {
            moveTo(width * 0.648f, height * 0.611f)
            lineTo(width * 0.519f, height * 0.611f)
            cubicTo(
                width * 0.472f, height * 0.611f,
                width * 0.472f, height * 0.574f,
                width * 0.509f, height * 0.537f
            )
            lineTo(width * 0.602f, height * 0.444f)
            lineTo(width * 0.731f, height * 0.444f)
            lineTo(width * 0.731f, height * 0.528f)
            lineTo(width * 0.648f, height * 0.611f)
            close()
        }
        drawPath(path = path2, color = Color.White)
    }
}

@Composable
fun LoadingSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentAlignment = Alignment.Center
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "SplashBG")
        val bgPulse by infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 0.7f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "BGPulse"
        )

        // Radial athletic glow in the background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    onDrawBehind {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    VoltGreen.copy(alpha = 0.10f * bgPulse),
                                    Color.Transparent
                                ),
                                center = size.center,
                                radius = size.minDimension * 0.8f
                            )
                        )
                    }
                }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.04f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "LogoScale"
            )

            Box(
                modifier = Modifier
                    .size(160.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale),
                contentAlignment = Alignment.Center
            ) {
                FitForgeLogoBranding(modifier = Modifier.fillMaxSize())
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "FITFORGE",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                fontFamily = DMSansFontFamily,
                color = Color.White,
                letterSpacing = 10.sp
            )
            
            Text(
                text = "FORGE YOUR ULTIMATE SELF",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DMSansFontFamily,
                color = VoltGreen,
                letterSpacing = 4.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            val progressProgress by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "Progress"
            )

            // Linear glowing progress track
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(2.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressProgress)
                        .background(VoltGreen, RoundedCornerShape(2.dp))
                )
            }
        }

        // "(created by utkarsh)" at center bottom in DM Sans font
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "created by utkarsh",
                fontSize = 12.sp,
                fontFamily = DMSansFontFamily,
                fontWeight = FontWeight.Normal,
                color = SoftGray,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
fun FitForgeApp(dataStore: LocalDataStore) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Splash screen state
    var showSplashScreen by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2200)
        showSplashScreen = false
    }

    // App state
    var isSetupComplete by remember { mutableStateOf(dataStore.isSetupComplete) }
    var currentTab by remember { mutableStateOf(Tab.DASHBOARD) }

    // User Profile state
    var profile by remember { mutableStateOf(dataStore.getUserProfile()) }

    // Lists & Logs states
    val workoutLogs = remember { mutableStateListOf<WorkoutLog>().apply { addAll(dataStore.getWorkoutLogs()) } }
    val recoveryLogs = remember { mutableStateListOf<RecoveryLog>().apply { addAll(dataStore.getRecoveryLogs()) } }
    val foodLogs = remember { mutableStateListOf<FoodLog>().apply { addAll(dataStore.getFoodLogs()) } }

    // AI recommendations cache states
    var aiPlans by remember { mutableStateOf(dataStore.getAIRecommendations()) }

    // Interactive logging inputs
    var selectedExercise by remember { mutableStateOf("Bench Press") }
    var customExerciseName by remember { mutableStateOf("") }
    var liftWeightStr by remember { mutableStateOf("") }
    var liftRepsStr by remember { mutableStateOf("") }
    var liftRpe by remember { mutableStateOf(8f) }

    // Daily Recovery inputs
    var recoverySleep by remember { mutableStateOf(8f) }
    var recoverySoreness by remember { mutableStateOf(3f) }
    var recoveryFatigue by remember { mutableStateOf(3f) }
    var recoveryHydration by remember { mutableStateOf(2.5f) }

    // Daily Nutrition inputs
    var foodName by remember { mutableStateOf("") }
    var foodCaloriesStr by remember { mutableStateOf("") }
    var foodProteinStr by remember { mutableStateOf("") }
    var foodCarbsStr by remember { mutableStateOf("") }
    var foodFatStr by remember { mutableStateOf("") }

    // Backup & restore text
    var backupStringInput by remember { mutableStateOf("") }

    // Load AI flags
    var isGeneratingWorkout by remember { mutableStateOf(false) }
    var isGeneratingDiet by remember { mutableStateOf(false) }

    // Get current date string
    fun getTodayDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    var currentDateStr by remember { mutableStateOf(getTodayDate()) }

    // Selected workout split state
    var selectedWorkoutSplit by remember { mutableStateOf(dataStore.getSelectedWorkoutSplit()) }

    // Gym availability days
    val gymAvailabilityDays = remember {
        val list = mutableStateListOf<String>()
        val savedDays = dataStore.getWorkoutSplitScheduleJson()
        if (savedDays != null) {
            val parsedMap = deserializeSchedule(savedDays)
            for ((day, exercises) in parsedMap) {
                if (exercises.isNotEmpty()) {
                    list.add(day)
                }
            }
        }
        if (list.isEmpty()) {
            when (profile.trainingDays) {
                3 -> list.addAll(listOf("Monday", "Wednesday", "Friday"))
                4 -> list.addAll(listOf("Monday", "Tuesday", "Thursday", "Friday"))
                5 -> list.addAll(listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday"))
                else -> list.addAll(listOf("Monday", "Tuesday", "Thursday", "Friday"))
            }
        }
        list
    }

    // Split schedule exercises map
    val splitScheduleMap = remember {
        val map = mutableStateMapOf<String, List<ExerciseItem>>()
        val saved = dataStore.getWorkoutSplitScheduleJson()
        if (saved != null) {
            map.putAll(deserializeSchedule(saved))
        } else {
            val generated = generateDefaultSplitSchedule(selectedWorkoutSplit, gymAvailabilityDays)
            map.putAll(generated)
            dataStore.saveWorkoutSplitScheduleJson(serializeSchedule(generated))
        }
        map
    }

    // List of supplements
    val standardSupplements = remember {
        listOf(
            "Whey Protein Scoop",
            "Creatine Monohydrate",
            "Omega 3 Fish Oil",
            "Vitamin D3",
            "Vitamin B12",
            "Multivitamin"
        )
    }

    // Daily completed supplements list
    val completedSupplementsToday = remember(currentDateStr) {
        val list = mutableStateListOf<String>()
        list.addAll(dataStore.getSupplementLogsForDate(currentDateStr))
        list
    }

    // Meal image analysis state
    var isAnalyzingMealImage by remember { mutableStateOf(false) }
    var analyzedMealThumbnail by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    // Dynamic nutritional targets
    val calculatedMacros = remember(profile) {
        // sex offset
        val sexOffset = if (profile.sex == "female") -161 else 5
        val bmr = (10 * profile.weight) + (6.25 * profile.height) - (5 * profile.age) + sexOffset
        
        val activityMultiplier = when (profile.activity) {
            "sedentary" -> 1.15
            "light" -> 1.25
            "moderate" -> 1.35
            "high" -> 1.50
            "athlete" -> 1.70
            else -> 1.25
        }
        val neat = bmr * activityMultiplier
        val dailyWorkoutExpenditure = (profile.weight * 1.0 * 4.5 * profile.trainingDays) / 7
        val tdee = neat + dailyWorkoutExpenditure

        val goalCalorieMultiplier = when (profile.goal) {
            "fat_loss" -> 0.82
            "lean_gain" -> 1.08
            "strength" -> 1.04
            else -> 0.96 // recomposition minor deficit
        }
        val caloriesTarget = max(1200.0, tdee * goalCalorieMultiplier).toInt()

        val proteinRatio = when (profile.goal) {
            "fat_loss" -> 1.6 + (profile.trainingDays * 0.05)
            "strength" -> 1.5 + (profile.trainingDays * 0.05)
            else -> 1.4 + (profile.trainingDays * 0.05)
        }
        val proteinTarget = (profile.weight * proteinRatio).toInt()
        val fatTarget = (profile.weight * 0.8).toInt()
        val carbsTarget = max(20, (caloriesTarget - (proteinTarget * 4) - (fatTarget * 9)) / 4)

        Triple(caloriesTarget, proteinTarget, Pair(carbsTarget, fatTarget))
    }

    val dailyCaloriesTarget = calculatedMacros.first
    val dailyProteinTarget = calculatedMacros.second
    val dailyCarbsTarget = calculatedMacros.third.first
    val dailyFatTarget = calculatedMacros.third.second
 
    // Clock monitor: handles midnight auto-reset, archiving prior days, and updating date
    LaunchedEffect(dailyCaloriesTarget) {
        val lastDate = dataStore.getLastActiveDate()
        val today = getTodayDate()
        if (lastDate.isNotEmpty() && lastDate != today) {
            // App was opened after a date transition: archive the last active date's summary
            dataStore.archiveDaySummary(lastDate, dailyCaloriesTarget)
            dataStore.setLastActiveDate(today)
            currentDateStr = today
        } else if (lastDate.isEmpty()) {
            dataStore.setLastActiveDate(today)
        }
        // Ensure today's active progress summary is synced
        dataStore.archiveDaySummary(today, dailyCaloriesTarget)

        // Continuously check the clock for midnight transition
        while (true) {
            kotlinx.coroutines.delay(10_000L)
            val nowStr = getTodayDate()
            if (nowStr != currentDateStr) {
                // Clock crossed midnight (12:00 AM)! Auto-archive the completed day
                dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                dataStore.setLastActiveDate(nowStr)
                val previousDate = currentDateStr
                currentDateStr = nowStr

                // Refresh state lists for the new day
                foodLogs.clear()
                foodLogs.addAll(dataStore.getFoodLogs())
                completedSupplementsToday.clear()
                completedSupplementsToday.addAll(dataStore.getSupplementLogsForDate(nowStr))

                Toast.makeText(
                    context,
                    "Midnight reset: Food log refreshed for $nowStr. Day $previousDate archived to Track Progress!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Local predictive calculations
    val currentDailyRecoveryMetrics = remember(recoveryLogs.size, currentDateStr) {
        val todayLog = recoveryLogs.find { it.dateString == currentDateStr }
        if (todayLog != null) {
            DailyRecoveryMetrics(todayLog.sleepHours, todayLog.soreness, todayLog.fatigue, todayLog.hydrationLiters)
        } else {
            DailyRecoveryMetrics(8.0, 1, 1, 2.0) // default baseline
        }
    }

    val localRecoveryPrediction = remember(currentDailyRecoveryMetrics) {
        LocalPredictiveEngine.analyzeRecovery(currentDailyRecoveryMetrics)
    }

    val currentStrengthForecast = remember(workoutLogs.size, selectedExercise) {
        val exerciseLogs = workoutLogs.filter { it.exerciseName == selectedExercise }
            .sortedBy { it.id } // chronological by timestamp ID
        val points = exerciseLogs.mapIndexed { idx, log ->
            DataPoint(idx.toDouble(), log.estimated1RM)
        }
        LocalPredictiveEngine.forecastStrength(points)
    }

    // Main layout
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBg
    ) {
        if (!isSetupComplete) {
            // Setup wizard screens
            SetupWizardScreen(
                initialProfile = profile,
                onSetupComplete = { completedProfile ->
                    profile = completedProfile
                    dataStore.saveUserProfile(completedProfile)
                    isSetupComplete = true
                }
            )
        } else {
            // Main dynamic application layout
            Scaffold(
                containerColor = DarkBg,
                bottomBar = {
                    Surface(
                        color = DarkPanel,
                        tonalElevation = 3.dp,
                        border = BorderStroke(0.5.dp, DividerLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            NavigationBar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 680.dp),
                                containerColor = DarkPanel,
                                tonalElevation = 0.dp,
                                windowInsets = NavigationBarDefaults.windowInsets
                            ) {
                                Tab.values().forEach { tab ->
                                    val isSelected = currentTab == tab
                                    val labelText = when (tab) {
                                        Tab.DASHBOARD -> "Dashboard"
                                        Tab.TRAIN -> "Train"
                                        Tab.RECOVER -> "Recover"
                                        Tab.NUTRITION -> "Fuel"
                                        Tab.PROFILE -> "Profile"
                                    }
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.title,
                                                tint = if (isSelected) VoltGreen else SoftGray,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = labelText,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                                color = if (isSelected) VoltGreen else SoftGray,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        alwaysShowLabel = true,
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = Color(0x22B8EF46),
                                            selectedIconColor = VoltGreen,
                                            unselectedIconColor = SoftGray,
                                            selectedTextColor = VoltGreen,
                                            unselectedTextColor = SoftGray
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(DarkBg)
                ) {
                    // Header Bar
                    HeaderBar(profileName = profile.name, currentTab = currentTab)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .background(DarkBg),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                        when (currentTab) {
                            Tab.DASHBOARD -> {
                                DashboardScreen(
                                    profile = profile,
                                    caloriesTarget = dailyCaloriesTarget,
                                    proteinTarget = dailyProteinTarget,
                                    carbsTarget = dailyCarbsTarget,
                                    fatTarget = dailyFatTarget,
                                    foodLogs = foodLogs,
                                    workoutLogs = workoutLogs,
                                    recoveryPercentage = localRecoveryPrediction.recoveryPercentage,
                                    readinessState = localRecoveryPrediction.readinessState,
                                    recoveryAdvice = localRecoveryPrediction.recommendation,
                                    strengthForecast = currentStrengthForecast,
                                    selectedExercise = selectedExercise,
                                    onExerciseSelected = { selectedExercise = it },
                                    splitScheduleMap = splitScheduleMap,
                                    selectedWorkoutSplit = selectedWorkoutSplit,
                                    completedSupplementsToday = completedSupplementsToday,
                                    standardSupplements = standardSupplements,
                                    onToggleSupplement = { supp ->
                                        if (completedSupplementsToday.contains(supp)) {
                                            completedSupplementsToday.remove(supp)
                                        } else {
                                            completedSupplementsToday.add(supp)
                                        }
                                        dataStore.saveSupplementLogsForDate(currentDateStr, completedSupplementsToday)
                                    },
                                    getSupplementTime = { supp -> dataStore.getSupplementTime(supp) },
                                    onSaveSupplementTime = { supp, time ->
                                        dataStore.saveSupplementTime(supp, time)
                                        scheduleSupplementAlarm(context, supp, time)
                                    },
                                    currentDateStr = currentDateStr,
                                    dataStore = dataStore
                                )
                            }
                            Tab.TRAIN -> {
                                TrainScreen(
                                    workoutLogs = workoutLogs,
                                    selectedExercise = selectedExercise,
                                    onExerciseSelected = { selectedExercise = it },
                                    customExerciseName = customExerciseName,
                                    onCustomExerciseNameChange = { customExerciseName = it },
                                    liftWeightStr = liftWeightStr,
                                    onLiftWeightChange = { liftWeightStr = it },
                                    liftRepsStr = liftRepsStr,
                                    onLiftRepsChange = { liftRepsStr = it },
                                    liftRpe = liftRpe,
                                    onLiftRpeChange = { liftRpe = it },
                                    onAddWorkoutLog = {
                                        val exName = if (selectedExercise == "Custom" && customExerciseName.isNotBlank()) {
                                            customExerciseName.trim()
                                        } else {
                                            selectedExercise
                                        }
                                        val weight = liftWeightStr.toDoubleOrNull() ?: 0.0
                                        val reps = liftRepsStr.toIntOrNull() ?: 0
                                        if (exName.isNotBlank() && weight > 0 && reps > 0) {
                                            dataStore.saveWorkoutLog(exName, weight, reps, liftRpe.toInt(), currentDateStr)
                                            // Refresh
                                            workoutLogs.clear()
                                            workoutLogs.addAll(dataStore.getWorkoutLogs())
                                            dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                                            // Reset
                                            liftWeightStr = ""
                                            liftRepsStr = ""
                                            customExerciseName = ""
                                            Toast.makeText(context, "Strength set logged!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Invalid weight or reps.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onDeleteWorkoutLog = { id ->
                                        dataStore.deleteWorkoutLog(id)
                                        workoutLogs.clear()
                                        workoutLogs.addAll(dataStore.getWorkoutLogs())
                                        dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                                    },
                                    selectedWorkoutSplit = selectedWorkoutSplit,
                                    onSelectedWorkoutSplitChange = { newSplit ->
                                        selectedWorkoutSplit = newSplit
                                        dataStore.saveSelectedWorkoutSplit(newSplit)
                                        val generated = generateDefaultSplitSchedule(newSplit, gymAvailabilityDays)
                                        splitScheduleMap.clear()
                                        splitScheduleMap.putAll(generated)
                                        dataStore.saveWorkoutSplitScheduleJson(serializeSchedule(generated))
                                    },
                                    onDayFocusChanged = { day, focus ->
                                        val generated = getExercisesForFocus(focus)
                                        splitScheduleMap[day] = generated
                                        dataStore.saveWorkoutSplitScheduleJson(serializeSchedule(splitScheduleMap.toMap()))
                                    },
                                    gymAvailabilityDays = gymAvailabilityDays,
                                    onToggleGymDay = { day ->
                                        if (gymAvailabilityDays.contains(day)) {
                                            gymAvailabilityDays.remove(day)
                                        } else {
                                            gymAvailabilityDays.add(day)
                                        }
                                        val generated = generateDefaultSplitSchedule(selectedWorkoutSplit, gymAvailabilityDays)
                                        splitScheduleMap.clear()
                                        splitScheduleMap.putAll(generated)
                                        dataStore.saveWorkoutSplitScheduleJson(serializeSchedule(generated))
                                    },
                                    splitScheduleMap = splitScheduleMap,
                                    onToggleExerciseCompleted = { day, exId ->
                                        val dayList = splitScheduleMap[day]?.map {
                                            if (it.id == exId) it.copy(isCompleted = !it.isCompleted) else it
                                        } ?: emptyList()
                                        splitScheduleMap[day] = dayList
                                        dataStore.saveWorkoutSplitScheduleJson(serializeSchedule(splitScheduleMap.toMap()))
                                    },
                                    onAddExerciseToDay = { day, name, muscle ->
                                        val dayList = splitScheduleMap[day]?.toMutableList() ?: mutableListOf()
                                        dayList.add(ExerciseItem(java.util.UUID.randomUUID().toString(), name, muscle))
                                        splitScheduleMap[day] = dayList
                                        dataStore.saveWorkoutSplitScheduleJson(serializeSchedule(splitScheduleMap.toMap()))
                                    },
                                    onDeleteExerciseFromDay = { day, exId ->
                                        val dayList = splitScheduleMap[day]?.filter { it.id != exId } ?: emptyList()
                                        splitScheduleMap[day] = dayList
                                        dataStore.saveWorkoutSplitScheduleJson(serializeSchedule(splitScheduleMap.toMap()))
                                    }
                                )
                            }
                            Tab.RECOVER -> {
                                RecoverScreen(
                                    currentDate = currentDateStr,
                                    sleepHours = recoverySleep,
                                    onSleepHoursChange = { recoverySleep = it },
                                    soreness = recoverySoreness,
                                    onSorenessChange = { recoverySoreness = it },
                                    fatigue = recoveryFatigue,
                                    onFatigueChange = { recoveryFatigue = it },
                                    hydration = recoveryHydration,
                                    onHydrationChange = { recoveryHydration = it },
                                    onSaveRecovery = {
                                        val metrics = DailyRecoveryMetrics(
                                            sleepHours = recoverySleep.toDouble(),
                                            muscleSoreness = recoverySoreness.toInt(),
                                            nervousFatigue = recoveryFatigue.toInt(),
                                            hydrationLiters = recoveryHydration.toDouble()
                                        )
                                        dataStore.saveRecoveryLog(metrics, currentDateStr)
                                        recoveryLogs.clear()
                                        recoveryLogs.addAll(dataStore.getRecoveryLogs())
                                        dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                                        Toast.makeText(context, "Recovery metrics analyzed on-device!", Toast.LENGTH_SHORT).show()
                                    },
                                    prediction = localRecoveryPrediction,
                                    logs = recoveryLogs
                                )
                            }
                            Tab.NUTRITION -> {
                                NutritionScreen(
                                    caloriesTarget = dailyCaloriesTarget,
                                    proteinTarget = dailyProteinTarget,
                                    carbsTarget = dailyCarbsTarget,
                                    fatTarget = dailyFatTarget,
                                    foodLogs = foodLogs,
                                    foodName = foodName,
                                    onFoodNameChange = { foodName = it },
                                    foodCaloriesStr = foodCaloriesStr,
                                    onFoodCaloriesChange = { foodCaloriesStr = it },
                                    foodProteinStr = foodProteinStr,
                                    onFoodProteinChange = { foodProteinStr = it },
                                    foodCarbsStr = foodCarbsStr,
                                    onFoodCarbsChange = { foodCarbsStr = it },
                                    foodFatStr = foodFatStr,
                                    onFoodFatChange = { foodFatStr = it },
                                    onAddFood = {
                                        val cVal = foodCaloriesStr.toIntOrNull() ?: 0
                                        val pVal = foodProteinStr.toIntOrNull() ?: 0
                                        val cTargetVal = foodCarbsStr.toIntOrNull() ?: 0
                                        val fVal = foodFatStr.toIntOrNull() ?: 0
                                        if (foodName.isNotBlank() && cVal > 0) {
                                            dataStore.saveFoodLog(foodName.trim(), cVal, pVal, cTargetVal, fVal, currentDateStr)
                                            foodLogs.clear()
                                            foodLogs.addAll(dataStore.getFoodLogs())
                                            dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                                            foodName = ""
                                            foodCaloriesStr = ""
                                            foodProteinStr = ""
                                            foodCarbsStr = ""
                                            foodFatStr = ""
                                            Toast.makeText(context, "Food logged!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Specify food name and calories.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onQuickLog = { name, c, p, carb, f ->
                                        dataStore.saveFoodLog(name, c, p, carb, f, currentDateStr)
                                        foodLogs.clear()
                                        foodLogs.addAll(dataStore.getFoodLogs())
                                        dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                                        Toast.makeText(context, "Quick-logged $name!", Toast.LENGTH_SHORT).show()
                                    },
                                    onDeleteFood = { id ->
                                        dataStore.deleteFoodLog(id)
                                        foodLogs.clear()
                                        foodLogs.addAll(dataStore.getFoodLogs())
                                        dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                                    },
                                    onResetFood = {
                                        dataStore.clearFoodLogsForDate(currentDateStr)
                                        foodLogs.clear()
                                        foodLogs.addAll(dataStore.getFoodLogs())
                                        dataStore.archiveDaySummary(currentDateStr, dailyCaloriesTarget)
                                        Toast.makeText(context, "Today's food log has been reset to 0.", Toast.LENGTH_SHORT).show()
                                    },
                                    aiDietPlan = aiPlans.generatedDietPlan,
                                    isGenerating = isGeneratingDiet,
                                    onGenerateDiet = {
                                        isGeneratingDiet = true
                                        coroutineScope.launch {
                                            val plan = GeminiClient.generateDietPlan(
                                                profile,
                                                dailyCaloriesTarget,
                                                dailyProteinTarget,
                                                dailyCarbsTarget,
                                                dailyFatTarget
                                            )
                                            dataStore.saveAIRecommendations(aiPlans.generatedWorkoutPlan, plan)
                                            aiPlans = dataStore.getAIRecommendations()
                                            isGeneratingDiet = false
                                        }
                                    },
                                    currentDateStr = currentDateStr
                                )
                            }
                            Tab.PROFILE -> {
                                ProfileScreen(
                                    profile = profile,
                                    onProfileUpdate = { updatedProfile ->
                                        profile = updatedProfile
                                        dataStore.saveUserProfile(updatedProfile)
                                        Toast.makeText(context, "Profile saved!", Toast.LENGTH_SHORT).show()
                                    },
                                    onResetApp = {
                                        dataStore.resetAll()
                                        profile = UserProfile()
                                        workoutLogs.clear()
                                        recoveryLogs.clear()
                                        foodLogs.clear()
                                        aiPlans = AIRecommendations()
                                        isSetupComplete = false
                                    },
                                    dataStore = dataStore,
                                    backupStringInput = backupStringInput,
                                    onBackupStringChange = { backupStringInput = it },
                                    onImportBackup = {
                                        if (backupStringInput.isNotBlank()) {
                                            val success = dataStore.importBackupString(backupStringInput)
                                            if (success) {
                                                profile = dataStore.getUserProfile()
                                                workoutLogs.clear()
                                                workoutLogs.addAll(dataStore.getWorkoutLogs())
                                                recoveryLogs.clear()
                                                recoveryLogs.addAll(dataStore.getRecoveryLogs())
                                                foodLogs.clear()
                                                foodLogs.addAll(dataStore.getFoodLogs())
                                                aiPlans = dataStore.getAIRecommendations()
                                                isSetupComplete = dataStore.isSetupComplete
                                                backupStringInput = ""
                                                Toast.makeText(context, "Backup imported successfully!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Invalid backup string.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(28.dp))
                    }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSplashScreen,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(600))
        ) {
            LoadingSplashScreen()
        }
    }
}

@Composable
fun HeaderBar(profileName: String, currentTab: Tab) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkPanel),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "FitForge",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = VoltGreen,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Elite Analytics · ${currentTab.title}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftGray
                )
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                border = BorderStroke(1.dp, Color(0x33B8EF46)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = profileName.take(8).uppercase(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = VoltGreen,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DASHBOARD TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun DashboardScreen(
    profile: UserProfile,
    caloriesTarget: Int,
    proteinTarget: Int,
    carbsTarget: Int,
    fatTarget: Int,
    foodLogs: List<FoodLog>,
    workoutLogs: List<WorkoutLog>,
    recoveryPercentage: Int,
    readinessState: String,
    recoveryAdvice: String,
    strengthForecast: com.example.analytics.StrengthForecast,
    selectedExercise: String,
    onExerciseSelected: (String) -> Unit,
    
    // Sneak Peek additions
    splitScheduleMap: Map<String, List<ExerciseItem>>,
    selectedWorkoutSplit: String,
    completedSupplementsToday: List<String>,
    standardSupplements: List<String>,
    onToggleSupplement: (String) -> Unit,
    getSupplementTime: (String) -> String,
    onSaveSupplementTime: (String, String) -> Unit,
    currentDateStr: String,
    dataStore: LocalDataStore
) {
    val todayFoodLogs = remember(foodLogs.size, currentDateStr, foodLogs.toList()) {
        foodLogs.filter { it.dateString == currentDateStr }
    }
    val loggedCalories = todayFoodLogs.sumOf { it.calories }
    val loggedProtein = todayFoodLogs.sumOf { it.protein }

    var selectedSubTab by remember { mutableStateOf("OVERVIEW") }
    var editingSupplement by remember { mutableStateOf<String?>(null) }
    var inputTimeStr by remember { mutableStateOf("08:00 AM") }

    val exerciseOptions = listOf("Bench Press", "Back Squat", "Deadlift", "Overhead Press")

    // Get active day of week
    val todayDayOfWeek = remember {
        val sdf = SimpleDateFormat("EEEE", Locale.getDefault())
        sdf.format(Date())
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // --- SUB-TAB SELECTOR (DAILY OVERVIEW vs TRACK PROGRESS) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .background(DarkPanel, RoundedCornerShape(10.dp))
                .border(0.5.dp, DividerLine, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .background(
                        if (selectedSubTab == "OVERVIEW") VoltGreen else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { selectedSubTab = "OVERVIEW" }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("dashboard_overview_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DAILY OVERVIEW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedSubTab == "OVERVIEW") Color.Black else LightSilver,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .background(
                        if (selectedSubTab == "TRACK_PROGRESS") VoltGreen else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { selectedSubTab = "TRACK_PROGRESS" }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("dashboard_track_progress_tab"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = if (selectedSubTab == "TRACK_PROGRESS") Color.Black else VoltGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "TRACK PROGRESS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSubTab == "TRACK_PROGRESS") Color.Black else LightSilver,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (selectedSubTab == "TRACK_PROGRESS") {
            TrackProgressCalendarView(
                dataStore = dataStore,
                currentDateStr = currentDateStr,
                caloriesTarget = caloriesTarget,
                foodLogs = foodLogs,
                recoveryLogs = dataStore.getRecoveryLogs(),
                workoutLogs = workoutLogs
            )
        } else {
            // --- SECTION 1: PHYSICAL READINESS BANNER ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TRAINING READINESS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGray,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = readinessState,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = when (readinessState) {
                                "PEAK" -> VoltGreen
                                "OPTIMAL" -> AthleticCyan
                                "FATIGUED" -> EnergyCoral
                                else -> Color.Yellow
                            }
                        )
                    }
                    Text(
                        text = "$recoveryPercentage%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = when {
                            recoveryPercentage >= 85 -> VoltGreen
                            recoveryPercentage >= 65 -> AthleticCyan
                            recoveryPercentage >= 45 -> Color.Yellow
                            else -> EnergyCoral
                        },
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = recoveryAdvice,
                    fontSize = 11.sp,
                    color = LightSilver,
                    lineHeight = 15.sp
                )
            }
        }

        // --- SECTION 2: FOOD & NUTRITION SNEAK PEEK ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NUTRITION SNEAK PEEK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VoltGreen,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${caloriesTarget - loggedCalories} kcal left",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftGray
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "CALORIES", fontSize = 9.sp, color = SoftGray, fontWeight = FontWeight.Bold)
                        Text(text = "$loggedCalories / $caloriesTarget kcal", fontSize = 13.sp, fontWeight = FontWeight.Black, color = VoltGreen, fontFamily = FontFamily.Monospace)
                        LinearProgressIndicator(
                            progress = if (caloriesTarget > 0) loggedCalories.toFloat() / caloriesTarget else 0f,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            color = VoltGreen,
                            trackColor = DarkPanel2
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "PROTEIN", fontSize = 9.sp, color = SoftGray, fontWeight = FontWeight.Bold)
                        Text(text = "$loggedProtein / $proteinTarget g", fontSize = 13.sp, fontWeight = FontWeight.Black, color = AthleticCyan, fontFamily = FontFamily.Monospace)
                        LinearProgressIndicator(
                            progress = if (proteinTarget > 0) loggedProtein.toFloat() / proteinTarget else 0f,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            color = AthleticCyan,
                            trackColor = DarkPanel2
                        )
                    }
                }
            }
        }

        // --- SECTION 3: WORKOUT SPLIT SNEAK PEEK ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "TRAINING ROUTINE SNEAK PEEK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VoltGreen,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                val todayExercises = splitScheduleMap[todayDayOfWeek] ?: emptyList()
                val completedCount = todayExercises.count { it.isCompleted }
                val totalCount = todayExercises.size

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$selectedWorkoutSplit - $todayDayOfWeek",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = LightSilver
                        )
                        Text(
                            text = if (totalCount == 0) "Rest Day" else "$completedCount of $totalCount completed today",
                            fontSize = 11.sp,
                            color = SoftGray
                        )
                    }

                    if (totalCount > 0) {
                        CircularProgressIndicator(
                            progress = completedCount.toFloat() / totalCount,
                            modifier = Modifier.size(36.dp),
                            color = VoltGreen,
                            trackColor = DarkPanel2,
                            strokeWidth = 4.dp
                        )
                    }
                }
            }
        }

        // --- SECTION 4: SUPPLEMENT QUICK-TRACKER ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SUPPLEMENT QUICK-CHECK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VoltGreen,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${completedSupplementsToday.size} / ${standardSupplements.size} Taken",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AthleticCyan
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                ScrollableRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    standardSupplements.forEach { supp ->
                        val isTaken = completedSupplementsToday.contains(supp)
                        val alarmTime = getSupplementTime(supp)
                        Card(
                            modifier = Modifier
                                .clickable { onToggleSupplement(supp) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isTaken) Color(0x22B8EF46) else DarkPanel2
                            ),
                            border = BorderStroke(1.dp, if (isTaken) VoltGreen.copy(alpha = 0.5f) else Color.Transparent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(if (isTaken) VoltGreen else Color.Transparent, CircleShape)
                                        .border(1.dp, if (isTaken) VoltGreen else SoftGray, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isTaken) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = supp.replace(" Monohydrate", "").replace(" Fish Oil", "").replace(" Scoop", ""),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isTaken) LightSilver else SoftGray
                                    )
                                    Text(
                                        text = "⏰ $alarmTime",
                                        fontSize = 8.sp,
                                        color = SoftGray
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Reminder Time",
                                    tint = VoltGreen,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable {
                                            editingSupplement = supp
                                            inputTimeStr = alarmTime
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dialog for editing supplement alarm
        if (editingSupplement != null) {
            val supp = editingSupplement!!
            val context = LocalContext.current
            AlertDialog(
                onDismissRequest = { editingSupplement = null },
                title = {
                    Text(
                        text = "Configure Reminder: ${supp.replace(" Monohydrate", "").replace(" Fish Oil", "")}",
                        color = LightSilver,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Enter daily scheduled alert time (format e.g., '08:30 AM', '04:15 PM'):",
                            color = SoftGray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        OutlinedTextField(
                            value = inputTimeStr,
                            onValueChange = { inputTimeStr = it },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = LightSilver,
                                unfocusedTextColor = LightSilver,
                                focusedBorderColor = VoltGreen,
                                unfocusedBorderColor = DividerLine,
                                focusedContainerColor = DarkPanel2,
                                unfocusedContainerColor = DarkPanel2
                            ),
                            placeholder = { Text("08:00 AM", color = DarkMuted) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = {
                                sendSupplementNotification(
                                    context,
                                    "Test Alert: $supp 💊",
                                    "Your local background notification service is working perfectly!"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                            border = BorderStroke(1.dp, VoltGreen.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = VoltGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Notification Now", color = VoltGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val regex = Regex("^(0[1-9]|1[0-2]):[0-5][0-9] (AM|PM)$", RegexOption.IGNORE_CASE)
                            if (regex.matches(inputTimeStr.trim())) {
                                onSaveSupplementTime(supp, inputTimeStr.trim().uppercase())
                                editingSupplement = null
                                Toast.makeText(context, "Saved and scheduled reminder!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Invalid format! Please use HH:MM AM/PM", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VoltGreen)
                    ) {
                        Text("Save", color = Color.Black, fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingSupplement = null }) {
                        Text("Cancel", color = SoftGray)
                    }
                },
                containerColor = DarkPanel,
                tonalElevation = 6.dp
            )
        }

        // --- SECTION 5: AUTOMATED PROGRESS VISUALIZATION ---
        Text(
            text = "STRENGTH PROGRESS CURVE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "e1RM Strength Curve",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LightSilver
                    )
                    Text(
                        text = selectedExercise,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VoltGreen
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                val exerciseShortNames = mapOf(
                    "Bench Press" to "Bench",
                    "Back Squat" to "Squat",
                    "Deadlift" to "Deadlift",
                    "Overhead Press" to "OHP"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    exerciseOptions.forEach { ex ->
                        val isSel = ex == selectedExercise
                        val label = exerciseShortNames[ex] ?: ex
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .background(
                                    color = if (isSel) VoltGreen else DarkPanel2,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSel) VoltGreen else DividerLine,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onExerciseSelected(ex) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("exercise_curve_tab_${ex.lowercase().replace(" ", "_")}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.Black else LightSilver,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                val strengthData = remember(workoutLogs, selectedExercise) {
                    workoutLogs.filter { it.exerciseName == selectedExercise }
                        .sortedBy { it.id }
                        .mapIndexed { idx, log -> DataPoint(idx.toDouble(), log.estimated1RM) }
                }

                if (strengthData.size >= 2) {
                    LiftingGraph(
                        points = strengthData,
                        forecast = strengthForecast,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .background(DarkPanel2, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Log at least 2 workouts for $selectedExercise to generate the automated predictive regression trend.",
                            fontSize = 11.sp,
                            color = DarkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}
}

// ─────────────────────────────────────────────────────────────────────────────
// TRACK PROGRESS CALENDAR VIEW (MONTHLY GRID WITH DAY-WISE DETAILS)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TrackProgressCalendarView(
    dataStore: LocalDataStore,
    currentDateStr: String,
    caloriesTarget: Int,
    foodLogs: List<FoodLog>,
    recoveryLogs: List<RecoveryLog>,
    workoutLogs: List<WorkoutLog>
) {
    // Current viewed month (Calendar)
    var viewedCalendar by remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        mutableStateOf(cal)
    }

    var selectedDateStr by remember { mutableStateOf(currentDateStr) }

    // Date formatters
    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val dayFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val displayFormat = remember { SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()) }

    // All summaries from dataStore
    val savedSummaries = remember(foodLogs.size, recoveryLogs.size, workoutLogs.size, currentDateStr) {
        dataStore.getDailyProgressLogs().associateBy { it.dateString }
    }

    // Days in current viewed month
    val year = viewedCalendar.get(Calendar.YEAR)
    val month = viewedCalendar.get(Calendar.MONTH)

    val daysInMonth = remember(year, month) {
        val cal = viewedCalendar.clone() as Calendar
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val firstDayOfWeek = remember(year, month) {
        val cal = viewedCalendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.get(Calendar.DAY_OF_WEEK) - 1
    }

    // Derive summary for a given date
    fun getSummaryForDate(dateStr: String): DailyProgressSummary? {
        val saved = savedSummaries[dateStr]
        if (saved != null) return saved
        // If it's today's date and not yet saved in summaries list, construct live summary
        if (dateStr == currentDateStr) {
            val todayFoods = foodLogs.filter { it.dateString == currentDateStr }
            val todayRecovery = recoveryLogs.find { it.dateString == currentDateStr }
            val todayWorkouts = workoutLogs.filter { it.dateString == currentDateStr }
            val totalCal = todayFoods.sumOf { it.calories }
            val totalP = todayFoods.sumOf { it.protein }
            val totalC = todayFoods.sumOf { it.carbs }
            val totalF = todayFoods.sumOf { it.fat }
            val sleep = todayRecovery?.sleepHours ?: 7.5
            val sore = todayRecovery?.soreness ?: 2
            val fat = todayRecovery?.fatigue ?: 2
            val hyd = todayRecovery?.hydrationLiters ?: 2.5
            val rec = LocalPredictiveEngine.analyzeRecovery(
                DailyRecoveryMetrics(sleep, sore, fat, hyd)
            )
            return DailyProgressSummary(
                dateString = currentDateStr,
                totalCalories = totalCal,
                caloriesTarget = caloriesTarget,
                totalProtein = totalP,
                totalCarbs = totalC,
                totalFat = totalF,
                recoveryPercentage = rec.recoveryPercentage,
                readinessState = rec.readinessState,
                sleepHours = sleep,
                workoutCount = todayWorkouts.size,
                completedExercises = todayWorkouts.map { it.exerciseName }.distinct()
            )
        }
        return null
    }

    val selectedSummary = remember(selectedDateStr, savedSummaries, foodLogs.size) {
        getSummaryForDate(selectedDateStr)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("track_progress_container"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- MONTH NAVIGATION HEADER ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val newCal = viewedCalendar.clone() as Calendar
                        newCal.add(Calendar.MONTH, -1)
                        viewedCalendar = newCal
                    },
                    modifier = Modifier.size(48.dp).testTag("prev_month_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Previous Month",
                        tint = VoltGreen
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = monthYearFormat.format(viewedCalendar.time).uppercase(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = LightSilver,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Interactive Daily Calendar Scheme",
                        fontSize = 10.sp,
                        color = SoftGray
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = {
                            val todayCal = Calendar.getInstance()
                            todayCal.set(Calendar.DAY_OF_MONTH, 1)
                            viewedCalendar = todayCal
                            selectedDateStr = currentDateStr
                        },
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = "TODAY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = VoltGreen
                        )
                    }

                    IconButton(
                        onClick = {
                            val newCal = viewedCalendar.clone() as Calendar
                            newCal.add(Calendar.MONTH, 1)
                            viewedCalendar = newCal
                        },
                        modifier = Modifier.size(48.dp).testTag("next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Month",
                            tint = VoltGreen
                        )
                    }
                }
            }
        }

        // --- CALENDAR GRID CARD ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Day of week labels
                val dayNames = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    dayNames.forEach { dayName ->
                        Text(
                            text = dayName,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dayName == "SUN" || dayName == "SAT") AthleticCyan else SoftGray
                        )
                    }
                }

                // Grid of Days
                val totalSlots = firstDayOfWeek + daysInMonth
                val totalRows = (totalSlots + 6) / 7

                for (rowIndex in 0 until totalRows) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (colIndex in 0 until 7) {
                            val slotIndex = rowIndex * 7 + colIndex
                            val dayNum = slotIndex - firstDayOfWeek + 1
                            if (dayNum in 1..daysInMonth) {
                                val dateStr = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayNum)
                                val isSelected = dateStr == selectedDateStr
                                val isToday = dateStr == currentDateStr
                                val summary = getSummaryForDate(dateStr)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .background(
                                            color = when {
                                                isSelected -> VoltGreen.copy(alpha = 0.25f)
                                                isToday -> DarkPanel2
                                                summary != null -> Color(0x15FFFFFF)
                                                else -> Color.Transparent
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            width = if (isSelected) 1.5.dp else if (isToday) 1.dp else 0.5.dp,
                                            color = when {
                                                isSelected -> VoltGreen
                                                isToday -> AthleticCyan
                                                summary != null -> DividerLine
                                                else -> Color.Transparent
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedDateStr = dateStr }
                                        .testTag("calendar_day_$dateStr"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected || isToday) FontWeight.Black else FontWeight.Normal,
                                            color = when {
                                                isSelected -> VoltGreen
                                                isToday -> AthleticCyan
                                                summary != null -> LightSilver
                                                else -> DarkMuted
                                            }
                                        )

                                        // Status dots
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(top = 2.dp)
                                        ) {
                                            if (summary != null) {
                                                // Calorie dot
                                                if (summary.totalCalories > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .background(VoltGreen, CircleShape)
                                                    )
                                                }
                                                // Recovery dot
                                                if (summary.recoveryPercentage > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .background(
                                                                if (summary.recoveryPercentage >= 70) AthleticCyan else EnergyCoral,
                                                                CircleShape
                                                            )
                                                    )
                                                }
                                                // Workout dot
                                                if (summary.workoutCount > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .background(Color.Yellow, CircleShape)
                                                    )
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.size(4.dp))
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(52.dp))
                            }
                        }
                    }
                }

                // Legend
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = VoltGreen, label = "Calories Logged")
                    LegendItem(color = AthleticCyan, label = "Recovery %")
                    LegendItem(color = Color.Yellow, label = "Workout Logged")
                }
            }
        }

        // --- SELECTED DAY DETAILS CARD ---
        val parsedDate = try {
            dayFormat.parse(selectedDateStr)
        } catch (e: Exception) {
            null
        }
        val formattedHeader = if (parsedDate != null) displayFormat.format(parsedDate) else selectedDateStr

        Card(
            modifier = Modifier.fillMaxWidth().testTag("day_details_card"),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, if (selectedDateStr == currentDateStr) VoltGreen.copy(alpha = 0.5f) else DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (selectedDateStr == currentDateStr) "TODAY'S METRICS" else "DAY PROGRESS LOG",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = VoltGreen,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = formattedHeader,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = LightSilver
                        )
                    }

                    if (selectedSummary != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                            border = BorderStroke(1.dp, AthleticCyan.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${selectedSummary.readinessState} · ${selectedSummary.recoveryPercentage}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = when (selectedSummary.readinessState) {
                                    "PEAK" -> VoltGreen
                                    "OPTIMAL" -> AthleticCyan
                                    else -> EnergyCoral
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedSummary != null && (selectedSummary.totalCalories > 0 || selectedSummary.workoutCount > 0 || selectedSummary.recoveryPercentage > 0)) {
                    // Macro & Calories breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Daily Calorie Intake", fontSize = 12.sp, color = SoftGray)
                        Text(
                            text = "${selectedSummary.totalCalories} / ${selectedSummary.caloriesTarget} kcal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = VoltGreen,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Linear progress bar for calories
                    val calorieRatio = (selectedSummary.totalCalories.toFloat() / max(1, selectedSummary.caloriesTarget)).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(DarkPanel2, RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(calorieRatio)
                                .background(
                                    Brush.horizontalGradient(listOf(VoltGreen, AthleticCyan)),
                                    RoundedCornerShape(3.dp)
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Macros breakdown row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricPill(name = "PROTEIN", value = "${selectedSummary.totalProtein}g", color = AthleticCyan)
                        MetricPill(name = "CARBS", value = "${selectedSummary.totalCarbs}g", color = Color.Yellow)
                        MetricPill(name = "FATS", value = "${selectedSummary.totalFat}g", color = EnergyCoral)
                        MetricPill(name = "SLEEP", value = "${selectedSummary.sleepHours}h", color = SoftGray)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = DividerLine, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Workouts section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "WORKOUT SESSION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGray,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = if (selectedSummary.workoutCount > 0) "${selectedSummary.workoutCount} sets logged" else "Rest Day",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedSummary.workoutCount > 0) AthleticCyan else DarkMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (selectedSummary.completedExercises.isNotEmpty()) {
                        ScrollableRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedSummary.completedExercises.forEach { ex ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                                    border = BorderStroke(0.5.dp, DividerLine)
                                ) {
                                    Text(
                                        text = "⚡ $ex",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LightSilver,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    } else if (selectedSummary.workoutCount == 0) {
                        Text(
                            text = "No heavy resistance sets recorded on this date.",
                            fontSize = 11.sp,
                            color = DarkMuted
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.EventNote,
                                contentDescription = null,
                                tint = DarkMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No log entry saved for $formattedHeader.",
                                fontSize = 12.sp,
                                color = SoftGray
                            )
                            Text(
                                text = "FitForge automatically archives daily calories, recovery, and workouts at midnight.",
                                fontSize = 10.sp,
                                color = DarkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- MONTHLY SUMMARY METRICS ---
        val monthSummaries = savedSummaries.values.filter {
            it.dateString.startsWith(String.format(Locale.US, "%04d-%02d", year, month + 1))
        }

        if (monthSummaries.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                border = BorderStroke(1.dp, DividerLine)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "MONTHLY AGGREGATE SUMMARY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VoltGreen,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val daysTracked = monthSummaries.size
                        val avgCalories = (monthSummaries.map { it.totalCalories }.average()).toInt()
                        val totalWorkouts = monthSummaries.sumOf { it.workoutCount }
                        val avgRecovery = (monthSummaries.map { it.recoveryPercentage }.average()).toInt()

                        MetricPill(name = "DAYS", value = "$daysTracked", color = VoltGreen)
                        MetricPill(name = "AVG KCAL", value = "$avgCalories", color = AthleticCyan)
                        MetricPill(name = "TOTAL SETS", value = "$totalWorkouts", color = Color.Yellow)
                        MetricPill(name = "AVG REC", value = "$avgRecovery%", color = EnergyCoral)
                    }
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
        Text(text = label, fontSize = 9.sp, color = SoftGray, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MetricPill(name: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = name, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SoftGray)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Black, color = color, fontFamily = FontFamily.Monospace)
    }
}

/**
 * Custom line chart with Linear Regression Projection line
 */
@Composable
fun LiftingGraph(
    points: List<DataPoint>,
    forecast: com.example.analytics.StrengthForecast,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val padding = 30f

        val xMax = points.maxOf { it.x } + 1.0 // include space for prediction
        val xMin = points.minOf { it.x }
        val yMax = max(forecast.predictedNext1RM, points.maxOf { it.y }) + 5.0
        val yMin = max(0.0, points.minOf { it.y } - 5.0)

        val xRange = if (xMax - xMin == 0.0) 1.0 else xMax - xMin
        val yRange = if (yMax - yMin == 0.0) 1.0 else yMax - yMin

        // Draw grid lines
        val gridCount = 4
        for (i in 0..gridCount) {
            val yVal = yMin + (i * (yRange / gridCount))
            val py = height - padding - ((yVal - yMin) / yRange) * (height - 2 * padding)
            drawLine(
                color = Color(0x0DFFFFFF),
                start = Offset(padding, py.toFloat()),
                end = Offset(width - padding, py.toFloat()),
                strokeWidth = 2f
            )
        }

        // Map data points
        val px = points.map { pt ->
            val cx = padding + ((pt.x - xMin) / xRange) * (width - 2 * padding)
            val cy = height - padding - ((pt.y - yMin) / yRange) * (height - 2 * padding)
            Offset(cx.toFloat(), cy.toFloat())
        }

        // Draw regression prediction trend line
        // Calculate point 0 and point end on regression line
        val m = (forecast.weeklyProgressRateKg / 3.0) // slope per session
        val b = forecast.currentEstimated1RM - (m * points.last().x)
        val trendStartCy = height - padding - (((m * xMin + b) - yMin) / yRange) * (height - 2 * padding)
        val trendEndCy = height - padding - (((m * xMax + b) - yMin) / yRange) * (height - 2 * padding)
        val trendStartX = padding
        val trendEndX = width - padding

        drawLine(
            color = EnergyCoral.copy(alpha = 0.5f),
            start = Offset(trendStartX, trendStartCy.toFloat()),
            end = Offset(trendEndX, trendEndCy.toFloat()),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )

        // Draw path connecting actual points
        val path = Path().apply {
            if (px.isNotEmpty()) {
                moveTo(px.first().x, px.first().y)
                for (i in 1 until px.size) {
                    lineTo(px[i].x, px[i].y)
                }
            }
        }

        drawPath(
            path = path,
            color = AthleticCyan,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )

        // Draw forecasted point glow
        val nextX = xMax
        val nextY = forecast.predictedNext1RM
        val predPx = padding + ((nextX - xMin) / xRange) * (width - 2 * padding)
        val predPy = height - padding - ((nextY - yMin) / yRange) * (height - 2 * padding)

        drawCircle(
            color = VoltGreen,
            radius = 10f,
            center = Offset(predPx.toFloat(), predPy.toFloat())
        )
        drawCircle(
            color = VoltGreen.copy(alpha = 0.3f),
            radius = 22f,
            center = Offset(predPx.toFloat(), predPy.toFloat())
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// TRAINING TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TrainScreen(
    workoutLogs: List<WorkoutLog>,
    selectedExercise: String,
    onExerciseSelected: (String) -> Unit,
    customExerciseName: String,
    onCustomExerciseNameChange: (String) -> Unit,
    liftWeightStr: String,
    onLiftWeightChange: (String) -> Unit,
    liftRepsStr: String,
    onLiftRepsChange: (String) -> Unit,
    liftRpe: Float,
    onLiftRpeChange: (Float) -> Unit,
    onAddWorkoutLog: () -> Unit,
    onDeleteWorkoutLog: (String) -> Unit,
    
    // Split schedule states & actions
    selectedWorkoutSplit: String,
    onSelectedWorkoutSplitChange: (String) -> Unit,
    onDayFocusChanged: (String, String) -> Unit,
    gymAvailabilityDays: List<String>,
    onToggleGymDay: (String) -> Unit,
    splitScheduleMap: Map<String, List<ExerciseItem>>,
    onToggleExerciseCompleted: (String, String) -> Unit,
    onAddExerciseToDay: (String, String, String) -> Unit,
    onDeleteExerciseFromDay: (String, String) -> Unit
) {
    var activeScheduleTabDay by remember { mutableStateOf("Monday") }
    var splitDropdownExpanded by remember { mutableStateOf(false) }
    
    // Add custom exercise inputs for active split day
    var newExName by remember { mutableStateOf("") }
    var newExMuscle by remember { mutableStateOf("Chest") }
    val muscleGroups = listOf("Chest", "Back", "Shoulders", "Legs", "Biceps", "Triceps", "Abs", "Cardio")
    val allDays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Column(modifier = Modifier.fillMaxWidth()) {
        // --- WORKOUT SPLIT SCHEDULER ---
        Text(
            text = "WORKOUT SPLIT & ROUTINE ORGANIZER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = VoltGreen,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Split selection with Dropdown
                Text(text = "Choose Workout Split", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkPanel2, RoundedCornerShape(8.dp))
                            .border(1.dp, DividerLine, RoundedCornerShape(8.dp))
                            .clickable { splitDropdownExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedWorkoutSplit,
                            color = VoltGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown chevron",
                            tint = SoftGray
                        )
                    }

                    DropdownMenu(
                        expanded = splitDropdownExpanded,
                        onDismissRequest = { splitDropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkPanel2)
                            .border(1.dp, DividerLine)
                    ) {
                        val availableSplits = listOf("Push Pull Legs", "Upper Lower", "Full Body", "Bro Split", "Powerbuilding")
                        availableSplits.forEach { splitOption ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = splitOption,
                                        color = if (splitOption == selectedWorkoutSplit) VoltGreen else LightSilver,
                                        fontWeight = if (splitOption == selectedWorkoutSplit) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSelectedWorkoutSplitChange(splitOption)
                                    splitDropdownExpanded = false
                                },
                                modifier = Modifier.background(DarkPanel2)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Gym availability checklist
                Text(text = "Gym Available Days", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allDays.forEach { day ->
                        val isAvail = gymAvailabilityDays.contains(day)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .background(
                                    color = if (isAvail) AthleticCyan else DarkPanel2,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { onToggleGymDay(day) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.take(3).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isAvail) Color.Black else SoftGray
                            )
                        }
                    }
                }
            }
        }

        // Active day schedule browser
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Weekly Exercise Plan",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightSilver
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Day selector tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allDays.forEach { day ->
                        val isSelected = day == activeScheduleTabDay
                        val hasExercises = splitScheduleMap[day]?.isNotEmpty() == true
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .background(
                                    color = if (isSelected) VoltGreen else if (hasExercises) DarkPanel2 else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .border(
                                    width = 0.5.dp,
                                    color = if (isSelected) VoltGreen else if (hasExercises) DividerLine else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { activeScheduleTabDay = day }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.take(3),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else if (hasExercises) LightSilver else DarkMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Focus Chips for Active Split Day
                Text(
                    text = "QUICK PRESET FOCUS:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftGray,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                val availableFocuses = when (selectedWorkoutSplit) {
                    "Push Pull Legs" -> listOf("Push Day", "Pull Day", "Legs Day", "Rest Day")
                    "Upper Lower" -> listOf("Upper Day", "Lower Day", "Rest Day")
                    "Bro Split" -> listOf("Chest Day", "Back Day", "Shoulders Day", "Arms Day", "Legs Day", "Rest Day")
                    "Powerbuilding" -> listOf("Power Upper", "Power Lower", "Hypertrophy Upper", "Hypertrophy Lower", "Rest Day")
                    else -> listOf("Full Body Day", "Rest Day")
                }

                ScrollableRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableFocuses.forEach { focus ->
                        val dayExercises = splitScheduleMap[activeScheduleTabDay] ?: emptyList()
                        val isFocusMatched = when (focus) {
                            "Rest Day" -> dayExercises.isEmpty()
                            "Push Day" -> dayExercises.isNotEmpty() && dayExercises.any { it.muscleGroup.lowercase() == "chest" || it.muscleGroup.lowercase() == "triceps" }
                            "Pull Day" -> dayExercises.isNotEmpty() && dayExercises.any { it.muscleGroup.lowercase() == "back" || it.muscleGroup.lowercase() == "biceps" }
                            "Legs Day" -> dayExercises.isNotEmpty() && dayExercises.any { it.muscleGroup.lowercase() == "legs" || it.muscleGroup.lowercase() == "quads" }
                            "Upper Day" -> dayExercises.isNotEmpty() && dayExercises.any { it.muscleGroup.lowercase() == "chest" || it.muscleGroup.lowercase() == "shoulders" }
                            "Lower Day" -> dayExercises.isNotEmpty() && dayExercises.any { it.muscleGroup.lowercase() == "legs" }
                            "Chest Day" -> dayExercises.isNotEmpty() && dayExercises.all { it.muscleGroup.lowercase() == "chest" }
                            "Back Day" -> dayExercises.isNotEmpty() && dayExercises.all { it.muscleGroup.lowercase() == "back" }
                            "Shoulders Day" -> dayExercises.isNotEmpty() && dayExercises.all { it.muscleGroup.lowercase() == "shoulders" }
                            "Arms Day" -> dayExercises.isNotEmpty() && dayExercises.all { it.muscleGroup.lowercase() == "biceps" || it.muscleGroup.lowercase() == "triceps" }
                            "Power Upper" -> dayExercises.isNotEmpty() && dayExercises.any { it.name.lowercase().contains("heavy") && (it.muscleGroup.lowercase() == "chest" || it.muscleGroup.lowercase() == "shoulders") }
                            "Power Lower" -> dayExercises.isNotEmpty() && dayExercises.any { it.name.lowercase().contains("heavy") && it.muscleGroup.lowercase() == "legs" }
                            "Hypertrophy Upper" -> dayExercises.isNotEmpty() && dayExercises.any { it.name.lowercase().contains("incline") || it.name.lowercase().contains("curl") }
                            "Hypertrophy Lower" -> dayExercises.isNotEmpty() && dayExercises.any { it.name.lowercase().contains("romanian") || it.name.lowercase().contains("calf") }
                            "Full Body Day" -> dayExercises.isNotEmpty() && dayExercises.any { it.muscleGroup.lowercase() == "chest" } && dayExercises.any { it.muscleGroup.lowercase() == "legs" }
                            else -> false
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isFocusMatched) AthleticCyan.copy(alpha = 0.25f) else DarkPanel2,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isFocusMatched) AthleticCyan else DividerLine,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    onDayFocusChanged(activeScheduleTabDay, focus)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = focus,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFocusMatched) AthleticCyan else LightSilver
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val dayExercises = splitScheduleMap[activeScheduleTabDay] ?: emptyList()
                if (dayExercises.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Rest Day 🧘 · Prioritize recovery protocols.",
                            fontSize = 12.sp,
                            color = SoftGray,
                            fontStyle = FontStyle.Italic
                        )
                    }
                } else {
                    dayExercises.forEach { ex ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .background(DarkPanel2, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = ex.isCompleted,
                                    onCheckedChange = { onToggleExerciseCompleted(activeScheduleTabDay, ex.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = VoltGreen,
                                        uncheckedColor = SoftGray,
                                        checkmarkColor = Color.Black
                                    ),
                                    modifier = Modifier.testTag("exercise_check_${ex.id}")
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = ex.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ex.isCompleted) SoftGray else LightSilver,
                                        textDecoration = if (ex.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = ex.muscleGroup.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VoltGreen.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteExerciseFromDay(activeScheduleTabDay, ex.id) },
                                modifier = Modifier.size(36.dp).testTag("delete_exercise_${ex.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete exercise",
                                    tint = EnergyCoral,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = DividerLine, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Form to add custom exercise to active tab day
                Text(
                    text = "Add Custom Exercise to $activeScheduleTabDay",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftGray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newExName,
                        onValueChange = { newExName = it },
                        label = { Text("Exercise name") },
                        modifier = Modifier.weight(1.5f).testTag("new_exercise_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                    OutlinedTextField(
                        value = newExMuscle,
                        onValueChange = { newExMuscle = it },
                        label = { Text("Muscle") },
                        modifier = Modifier.weight(1f).testTag("new_exercise_muscle_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                    Button(
                        onClick = {
                            if (newExName.isNotBlank() && newExMuscle.isNotBlank()) {
                                onAddExerciseToDay(activeScheduleTabDay, newExName.trim(), newExMuscle.trim())
                                newExName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(top = 4.dp).testTag("add_exercise_to_split_button")
                    ) {
                        Text(text = "Add", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- LOG STRENGTH ---
        Text(
            text = "LOG INDIVIDUAL STRENGTH SETS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = VoltGreen,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Target Lift Select", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold)
                
                val presetExercises = listOf("Bench Press", "Back Squat", "Deadlift", "Overhead Press", "Barbell Row", "Bicep Curl", "Custom")
                ScrollableRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetExercises.forEach { ex ->
                        val isSelected = ex == selectedExercise
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) VoltGreen else DarkPanel2,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { onExerciseSelected(ex) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = ex,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else LightSilver
                            )
                        }
                    }
                }

                if (selectedExercise == "Custom") {
                    OutlinedTextField(
                        value = customExerciseName,
                        onValueChange = onCustomExerciseNameChange,
                        label = { Text("Exercise Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = liftWeightStr,
                        onValueChange = onLiftWeightChange,
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("weight_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                    OutlinedTextField(
                        value = liftRepsStr,
                        onValueChange = onLiftRepsChange,
                        label = { Text("Reps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reps_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "RPE: ${liftRpe.toInt()}", fontSize = 12.sp, color = SoftGray)
                    Text(
                        text = if (liftRpe >= 9) "Near Failure" else if (liftRpe >= 7) "Moderate Effort" else "Warmup",
                        fontSize = 11.sp,
                        color = if (liftRpe >= 9) EnergyCoral else AthleticCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = liftRpe,
                    onValueChange = onLiftRpeChange,
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = VoltGreen,
                        activeTrackColor = VoltGreen,
                        inactiveTrackColor = DarkPanel2
                    )
                )

                val weightVal = liftWeightStr.toDoubleOrNull() ?: 0.0
                val repsVal = liftRepsStr.toIntOrNull() ?: 0
                val liveE1RM = LocalPredictiveEngine.calculateEpley1RM(weightVal, repsVal)

                if (liveE1RM > 0) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Calculated Estimated 1RM:", fontSize = 12.sp, color = SoftGray)
                            Text(text = String.format("%.1f kg", liveE1RM), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VoltGreen)
                        }
                    }
                }

                Button(
                    onClick = onAddWorkoutLog,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .testTag("save_set_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                ) {
                    Text(text = "Log Strength Set", fontWeight = FontWeight.Black)
                }
            }
        }

        // Strength logs history
        Text(
            text = "CHRONOLOGICAL STRENGTH HISTORY",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            if (workoutLogs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp), contentAlignment = Alignment.Center
                ) {
                    Text(text = "No lifting logs registered yet.", color = DarkMuted, fontSize = 12.sp)
                }
            } else {
                Column(modifier = Modifier.padding(8.dp)) {
                    workoutLogs.takeLast(6).reversed().forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = log.exerciseName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LightSilver)
                                Text(
                                    text = "${log.weight} kg × ${log.reps} reps (RPE ${log.rpe}) · e1RM: ${String.format("%.1f kg", log.estimated1RM)}",
                                    fontSize = 11.sp,
                                    color = SoftGray
                                )
                            }
                            IconButton(onClick = { onDeleteWorkoutLog(log.id) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = EnergyCoral)
                            }
                        }
                        Divider(color = DividerLine)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// RECOVERY ASSESSMENT TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun RecoverScreen(
    currentDate: String,
    sleepHours: Float,
    onSleepHoursChange: (Float) -> Unit,
    soreness: Float,
    onSorenessChange: (Float) -> Unit,
    fatigue: Float,
    onFatigueChange: (Float) -> Unit,
    hydration: Float,
    onHydrationChange: (Float) -> Unit,
    onSaveRecovery: () -> Unit,
    prediction: RecoveryAnalytics,
    logs: List<RecoveryLog>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "DAILY RECOVERY ASSESSMENT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = VoltGreen,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Sleep Hours
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Sleep Duration", fontSize = 12.sp, color = LightSilver, fontWeight = FontWeight.Bold)
                    Text(text = String.format("%.1f hours", sleepHours), fontSize = 12.sp, color = VoltGreen, fontFamily = FontFamily.Monospace)
                }
                Slider(
                    value = sleepHours,
                    onValueChange = onSleepHoursChange,
                    valueRange = 4f..12f,
                    colors = SliderDefaults.colors(thumbColor = VoltGreen, activeTrackColor = VoltGreen, inactiveTrackColor = DarkPanel2)
                )

                // Soreness
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Muscle Soreness", fontSize = 12.sp, color = LightSilver, fontWeight = FontWeight.Bold)
                    Text(text = "${soreness.toInt()} / 10", fontSize = 12.sp, color = EnergyCoral, fontFamily = FontFamily.Monospace)
                }
                Slider(
                    value = soreness,
                    onValueChange = onSorenessChange,
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(thumbColor = EnergyCoral, activeTrackColor = EnergyCoral, inactiveTrackColor = DarkPanel2)
                )

                // CNS Fatigue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Central Fatigue", fontSize = 12.sp, color = LightSilver, fontWeight = FontWeight.Bold)
                    Text(text = "${fatigue.toInt()} / 10", fontSize = 12.sp, color = EnergyCoral, fontFamily = FontFamily.Monospace)
                }
                Slider(
                    value = fatigue,
                    onValueChange = onFatigueChange,
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(thumbColor = EnergyCoral, activeTrackColor = EnergyCoral, inactiveTrackColor = DarkPanel2)
                )

                // Hydration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Water Intake", fontSize = 12.sp, color = LightSilver, fontWeight = FontWeight.Bold)
                    Text(text = String.format("%.1f L", hydration), fontSize = 12.sp, color = AthleticCyan, fontFamily = FontFamily.Monospace)
                }
                Slider(
                    value = hydration,
                    onValueChange = onHydrationChange,
                    valueRange = 0.5f..5f,
                    colors = SliderDefaults.colors(thumbColor = AthleticCyan, activeTrackColor = AthleticCyan, inactiveTrackColor = DarkPanel2)
                )

                Button(
                    onClick = onSaveRecovery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                ) {
                    Text(text = "Analyze & Log Daily Recovery", fontWeight = FontWeight.Black)
                }
            }
        }

        // Diagnostic analytics output card
        Text(
            text = "ADAPTIVE PHYSIOLOGICAL RECOMMENDATIONS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, Color(0x3335C7D6))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "On-Device Recovery Score:", fontSize = 12.sp, color = SoftGray)
                    Text(
                        text = "${prediction.recoveryPercentage}% (${prediction.readinessState})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = VoltGreen
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = prediction.recommendation,
                    fontSize = 12.sp,
                    color = LightSilver,
                    lineHeight = 17.sp
                )
            }
        }

        // Historial recovery list
        Text(
            text = "RECOVERY TIMELINE LOGS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp), contentAlignment = Alignment.Center
                ) {
                    Text(text = "No recovery logs recorded yet.", color = DarkMuted, fontSize = 12.sp)
                }
            } else {
                Column(modifier = Modifier.padding(8.dp)) {
                    logs.takeLast(5).reversed().forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Date: ${log.dateString}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LightSilver)
                                Text(
                                    text = "Sleep: ${log.sleepHours}h · Soreness: ${log.soreness}/10 · Fatigue: ${log.fatigue}/10 · Water: ${log.hydrationLiters}L",
                                    fontSize = 11.sp,
                                    color = SoftGray
                                )
                            }
                        }
                        Divider(color = DividerLine)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// NUTRITION TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun NutritionScreen(
    caloriesTarget: Int,
    proteinTarget: Int,
    carbsTarget: Int,
    fatTarget: Int,
    foodLogs: List<FoodLog>,
    foodName: String,
    onFoodNameChange: (String) -> Unit,
    foodCaloriesStr: String,
    onFoodCaloriesChange: (String) -> Unit,
    foodProteinStr: String,
    onFoodProteinChange: (String) -> Unit,
    foodCarbsStr: String,
    onFoodCarbsChange: (String) -> Unit,
    foodFatStr: String,
    onFoodFatChange: (String) -> Unit,
    onAddFood: () -> Unit,
    onQuickLog: (String, Int, Int, Int, Int) -> Unit,
    onDeleteFood: (String) -> Unit,
    onResetFood: () -> Unit,
    aiDietPlan: String,
    isGenerating: Boolean,
    onGenerateDiet: () -> Unit,
    currentDateStr: String
) {
    val todayFoodLogs = remember(foodLogs.size, currentDateStr, foodLogs.toList()) {
        foodLogs.filter { it.dateString == currentDateStr }
    }
    val loggedCalories = todayFoodLogs.sumOf { it.calories }
    val loggedProtein = todayFoodLogs.sumOf { it.protein }
    val loggedCarbs = todayFoodLogs.sumOf { it.carbs }
    val loggedFat = todayFoodLogs.sumOf { it.fat }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Target bars
        Text(
            text = "DAILY METRIC BALANCE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = VoltGreen,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Calories Remaining", fontSize = 12.sp, color = SoftGray)
                    Text(
                        text = "${max(0, caloriesTarget - loggedCalories)} kcal left",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = VoltGreen,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Carb / Protein / Fat indicators
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MacroRow(name = "CALORIES", value = loggedCalories, target = caloriesTarget, unit = "kcal", color = VoltGreen)
                    MacroRow(name = "PROTEIN", value = loggedProtein, target = proteinTarget, unit = "g", color = AthleticCyan)
                    MacroRow(name = "CARBS", value = loggedCarbs, target = carbsTarget, unit = "g", color = Color.Yellow)
                    MacroRow(name = "FATS", value = loggedFat, target = fatTarget, unit = "g", color = EnergyCoral)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onResetFood,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2, contentColor = EnergyCoral),
                    border = BorderStroke(1.dp, Color(0x33FF6B6B))
                ) {
                    Text(text = "Reset Today's Food Log", fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- AI PHOTO MEAL ANALYZER & LOGGER ---
        Text(
            text = "AI PHOTO MEAL ANALYZER & LOGGER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = VoltGreen,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )

        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        var isAnalyzingPhoto by remember { mutableStateOf(false) }

        // Camera Contract
        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) {
                isAnalyzingPhoto = true
                coroutineScope.launch {
                    val result = GeminiClient.analyzeMealImage(bitmap)
                    isAnalyzingPhoto = false
                    if (result != null) {
                        onQuickLog(result.name, result.calories, result.protein, result.carbs, result.fat)
                        Toast.makeText(context, "Logged: ${result.name} (${result.calories} kcal) via AI!", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "AI analysis failed. Please try again or log manually.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        // Gallery Contract
        val galleryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                try {
                    val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    if (bitmap != null) {
                        isAnalyzingPhoto = true
                        coroutineScope.launch {
                            val result = GeminiClient.analyzeMealImage(bitmap)
                            isAnalyzingPhoto = false
                            if (result != null) {
                                onQuickLog(result.name, result.calories, result.protein, result.carbs, result.fat)
                                Toast.makeText(context, "Logged: ${result.name} (${result.calories} kcal) via AI!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "AI analysis failed. Please try again or log manually.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Failed to load selected image.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, Color(0x33B8EF46))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (isAnalyzingPhoto) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = VoltGreen, modifier = Modifier.size(24.dp))
                        Column {
                            Text(
                                text = "Analyzing Meal Picture...",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = LightSilver
                            )
                            Text(
                                text = "Estimating precise micro & macros...",
                                fontSize = 11.sp,
                                color = SoftGray
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Take a picture of your meal or upload from gallery. FitForge AI will scan the picture, detect the meal, estimate macros, and instantly log it for you.",
                        fontSize = 12.sp,
                        color = SoftGray,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { cameraLauncher.launch() },
                            modifier = Modifier.weight(1f).testTag("camera_log_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Camera", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Camera", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f).testTag("gallery_log_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2, contentColor = VoltGreen),
                            border = BorderStroke(1.dp, VoltGreen),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Gallery", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Gallery", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Quick log items (perfect for rapid gym use)
        Text(
            text = "TAP TO QUICK LOG FIT-FOODS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )

        ScrollableRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val presets = listOf(
                Triple("Whey Protein Scoop", 120, 24),
                Triple("100g Paneer", 265, 18),
                Triple("Chicken Breast 100g", 165, 31),
                Triple("Double Eggs", 144, 12),
                Triple("Oats 50g dry", 195, 8),
                Triple("Cooked Dal 150g", 140, 8),
                Triple("Roti (1 piece)", 80, 2)
            )
            presets.forEach { pr ->
                Card(
                    modifier = Modifier
                        .clickable { onQuickLog(pr.first, pr.second, pr.third, 0, 0) },
                    colors = CardDefaults.cardColors(containerColor = DarkPanel)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(text = pr.first.split(" ").take(2).joinToString(" "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightSilver)
                        Text(text = "${pr.second} kcal · P: ${pr.third}g", fontSize = 10.sp, color = AthleticCyan)
                    }
                }
            }
        }

        // Custom Add Food
        Text(
            text = "LOG A CUSTOM FOOD MEAL",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = foodName,
                    onValueChange = onFoodNameChange,
                    label = { Text("Food / Meal Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VoltGreen,
                        unfocusedBorderColor = DarkPanel2,
                        focusedTextColor = LightSilver,
                        unfocusedTextColor = LightSilver
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = foodCaloriesStr,
                        onValueChange = onFoodCaloriesChange,
                        label = { Text("kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                    OutlinedTextField(
                        value = foodProteinStr,
                        onValueChange = onFoodProteinChange,
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = foodCarbsStr,
                        onValueChange = onFoodCarbsChange,
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                    OutlinedTextField(
                        value = foodFatStr,
                        onValueChange = onFoodFatChange,
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltGreen,
                            unfocusedBorderColor = DarkPanel2,
                            focusedTextColor = LightSilver,
                            unfocusedTextColor = LightSilver
                        )
                    )
                }

                Button(
                    onClick = onAddFood,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                ) {
                    Text(text = "Add to Today's Food Log", fontWeight = FontWeight.Black)
                }
            }
        }

        // Food History list
        Text(
            text = "TODAY'S FOOD JOURNAL",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            val todayFoods = foodLogs.filter { it.dateString == currentDateStr }
            if (todayFoods.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp), contentAlignment = Alignment.Center
                ) {
                    Text(text = "No food logs registered today.", color = DarkMuted, fontSize = 12.sp)
                }
            } else {
                Column(modifier = Modifier.padding(8.dp)) {
                    todayFoods.reversed().forEach { food ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = food.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LightSilver)
                                Text(
                                    text = "${food.calories} kcal · P: ${food.protein}g · C: ${food.carbs}g · F: ${food.fat}g",
                                    fontSize = 11.sp,
                                    color = SoftGray
                                )
                            }
                            IconButton(onClick = { onDeleteFood(food.id) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = EnergyCoral)
                            }
                        }
                        Divider(color = DividerLine)
                    }
                }
            }
        }

        // AI Personalized Nutrition Recommendations
        Text(
            text = "PERSONALIZED AI DIET PLAN & MEALS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 20.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, Color(0x33B8EF46))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (isGenerating) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp), contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VoltGreen)
                    }
                } else {
                    if (aiDietPlan.isBlank()) {
                        Text(
                            text = "Consult the FitForge AI dietician to synthesize a high-performance meal structure tailored directly to your caloric goals, physical dimensions, recovery levels, and specific dietary styles.",
                            fontSize = 12.sp,
                            color = SoftGray,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onGenerateDiet,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                        ) {
                            Text(text = "✦ Generate Diet with AI", fontWeight = FontWeight.Black)
                        }
                    } else {
                        MarkdownBlock(text = aiDietPlan)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onGenerateDiet,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2, contentColor = VoltGreen),
                            border = BorderStroke(1.dp, VoltGreen)
                        ) {
                            Text(text = "Regenerate Meal Structure", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MacroRow(name: String, value: Int, target: Int, unit: String, color: Color) {
    val progress = if (target > 0) value.toFloat() / target else 0f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SoftGray)
            Text(text = "$value / $target $unit", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightSilver, fontFamily = FontFamily.Monospace)
        }
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .height(4.dp),
            color = color,
            trackColor = DarkPanel2
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PROFILE & SETTINGS TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ProfileScreen(
    profile: UserProfile,
    onProfileUpdate: (UserProfile) -> Unit,
    onResetApp: () -> Unit,
    dataStore: LocalDataStore,
    backupStringInput: String,
    onBackupStringChange: (String) -> Unit,
    onImportBackup: () -> Unit
) {
    var editName by remember { mutableStateOf(profile.name) }
    var editAge by remember { mutableStateOf(profile.age.toString()) }
    var editSex by remember { mutableStateOf(profile.sex) }
    var editWeight by remember { mutableStateOf(profile.weight.toString()) }
    var editHeight by remember { mutableStateOf(profile.height.toString()) }
    var editGoal by remember { mutableStateOf(profile.goal) }
    var editActivity by remember { mutableStateOf(profile.activity) }
    var editDiet by remember { mutableStateOf(profile.diet) }
    var editExperience by remember { mutableStateOf(profile.experience) }
    var editDays by remember { mutableStateOf(profile.trainingDays.toString()) }
    var editEquipment by remember { mutableStateOf(profile.equipment) }
    var editLimitations by remember { mutableStateOf(profile.limitations) }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "EDIT COACHING PROFILE & PARAMETERS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = VoltGreen,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = editAge,
                        onValueChange = { editAge = it },
                        label = { Text("Age (years)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                    )
                    OutlinedTextField(
                        value = editDays,
                        onValueChange = { editDays = it },
                        label = { Text("Weekly Gym Days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = editWeight,
                        onValueChange = { editWeight = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                    )
                    OutlinedTextField(
                        value = editHeight,
                        onValueChange = { editHeight = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                    )
                }

                // Sex / Goal Dropdowns or select lists
                Text(text = "Coaching Goal", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                val profileGoalRows = remember {
                    listOf(
                        listOf("fat_loss" to "Fat Loss", "recomposition" to "Recomposition"),
                        listOf("lean_gain" to "Lean Gain", "strength" to "Strength")
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    profileGoalRows.forEach { rowPairs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowPairs.forEach { (gKey, gLabel) ->
                                val isSel = editGoal == gKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) VoltGreen else DarkPanel2)
                                        .border(1.dp, if (isSel) VoltGreen else Color(0x33B8EF46), RoundedCornerShape(6.dp))
                                        .clickable { editGoal = gKey }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = gLabel.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isSel) Color.Black else LightSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Text(text = "Lifestyle / Neat Level", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                val actRows = remember {
                    listOf(
                        listOf("sedentary", "light", "moderate"),
                        listOf("high", "athlete")
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    actRows.forEach { rowActs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowActs.forEach { act ->
                                val isSel = editActivity == act
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 38.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) VoltGreen else DarkPanel2)
                                        .border(1.dp, if (isSel) VoltGreen else Color(0x33B8EF46), RoundedCornerShape(6.dp))
                                        .clickable { editActivity = act }
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = act.uppercase(),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isSel) Color.Black else LightSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Text(text = "Dietary Preferences", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                val dietRowsProfile = remember {
                    listOf(
                        listOf("vegetarian" to "Vegetarian", "eggetarian" to "Eggetarian"),
                        listOf("nonveg" to "Non-Veg", "vegan" to "Vegan")
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dietRowsProfile.forEach { rowDiets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowDiets.forEach { (dKey, dLabel) ->
                                val isSel = editDiet == dKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) VoltGreen else DarkPanel2)
                                        .border(1.dp, if (isSel) VoltGreen else Color(0x33B8EF46), RoundedCornerShape(6.dp))
                                        .clickable { editDiet = dKey }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dLabel.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isSel) Color.Black else LightSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Text(text = "Available Equipment", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                val eqRowsProfile = remember {
                    listOf(
                        listOf("full_gym" to "Full Gym", "basic_gym" to "Basic Gym"),
                        listOf("home" to "Home Workout", "bodyweight" to "Bodyweight")
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eqRowsProfile.forEach { rowEqs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowEqs.forEach { (eqKey, eqLabel) ->
                                val isSel = editEquipment == eqKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) VoltGreen else DarkPanel2)
                                        .border(1.dp, if (isSel) VoltGreen else Color(0x33B8EF46), RoundedCornerShape(6.dp))
                                        .clickable { editEquipment = eqKey }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = eqLabel.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isSel) Color.Black else LightSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = editLimitations,
                    onValueChange = { editLimitations = it },
                    label = { Text("Medical / Injury limitations (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                )

                Button(
                    onClick = {
                        val ageNum = editAge.toIntOrNull() ?: profile.age
                        val weightNum = editWeight.toDoubleOrNull() ?: profile.weight
                        val heightNum = editHeight.toDoubleOrNull() ?: profile.height
                        val daysNum = editDays.toIntOrNull() ?: profile.trainingDays
                        
                        onProfileUpdate(
                            UserProfile(
                                name = editName.trim(),
                                age = ageNum,
                                sex = editSex,
                                weight = weightNum,
                                height = heightNum,
                                goal = editGoal,
                                activity = editActivity,
                                diet = editDiet,
                                experience = editExperience,
                                trainingDays = daysNum,
                                equipment = editEquipment,
                                limitations = editLimitations.trim()
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                ) {
                    Text(text = "Save Profile Settings", fontWeight = FontWeight.Black)
                }
            }
        }

        // Serverless backup & Restore
        Text(
            text = "DATA MANAGEMENT & BACKUP",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Since FitForge is completely local-first and does not store your private training data on a server, you can generate a portable backup string of your logs, physical stats, and history.",
                    fontSize = 11.sp,
                    color = SoftGray,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = {
                            val backupStr = dataStore.getExportBackupString()
                            clipboardManager.setText(AnnotatedString(backupStr))
                            Toast.makeText(context, "Full backup copied to Clipboard!", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2, contentColor = VoltGreen),
                        border = BorderStroke(1.dp, VoltGreen)
                    ) {
                        Text(text = "Copy Backup String", fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DividerLine)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = backupStringInput,
                    onValueChange = onBackupStringChange,
                    label = { Text("Paste Backup String here") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                )

                Button(
                    onClick = onImportBackup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                ) {
                    Text(text = "Restore / Import Backup", fontWeight = FontWeight.Black)
                }
            }
        }

        // Hard Reset App
        Button(
            onClick = onResetApp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FF6B6B), contentColor = EnergyCoral),
            border = BorderStroke(1.dp, EnergyCoral)
        ) {
            Text(text = "Wipe All Logs & Reset FitForge", fontWeight = FontWeight.Bold)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SETUP WIZARD (ONBOARDING)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SetupWizardScreen(
    initialProfile: UserProfile,
    onSetupComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableStateOf(1) }

    // Onboarding form state variables
    var name by remember { mutableStateOf(initialProfile.name) }
    var ageStr by remember { mutableStateOf(initialProfile.age.toString()) }
    var sex by remember { mutableStateOf(initialProfile.sex) }
    var weightStr by remember { mutableStateOf(initialProfile.weight.toString()) }
    var heightStr by remember { mutableStateOf(initialProfile.height.toString()) }
    var goal by remember { mutableStateOf(initialProfile.goal) }
    var activity by remember { mutableStateOf(initialProfile.activity) }
    var diet by remember { mutableStateOf(initialProfile.diet) }
    var experience by remember { mutableStateOf(initialProfile.experience) }
    var daysStr by remember { mutableStateOf(initialProfile.trainingDays.toString()) }
    var equipment by remember { mutableStateOf(initialProfile.equipment) }
    var limitations by remember { mutableStateOf(initialProfile.limitations) }

    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .wrapContentHeight()
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DividerLine)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Brand Mark
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Color(0x1AB8EF46), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0x59B8EF46), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "F", fontSize = 24.sp, fontWeight = FontWeight.Black, color = VoltGreen)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "FitForge Onboarding", fontSize = 22.sp, fontWeight = FontWeight.Black, color = LightSilver)
                Text(text = "Step $step of 3", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SoftGray)
                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = step,
                    label = "setupSteps"
                ) { targetStep ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        when (targetStep) {
                            1 -> {
                                Text(text = "COACHING BASICS", fontSize = 11.sp, color = VoltGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Your Name") },
                                    modifier = Modifier.fillMaxWidth().testTag("setup_name_input"),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = ageStr,
                                        onValueChange = { ageStr = it },
                                        label = { Text("Age (years)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("setup_age_input"),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                                    )
                                    OutlinedTextField(
                                        value = daysStr,
                                        onValueChange = { daysStr = it },
                                        label = { Text("Gym Days / Week") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("setup_days_input"),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (name.isNotBlank() && ageStr.toIntOrNull() != null && daysStr.toIntOrNull() != null) {
                                                step = 2
                                            } else {
                                                Toast.makeText(context, "Fill Name, Age, and Gym Days.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("next_step_1_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                                    ) {
                                        Text(text = "Next: Physical Dimensions", fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            2 -> {
                                Text(text = "PHYSICAL DIMENSIONS", fontSize = 11.sp, color = VoltGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = weightStr,
                                        onValueChange = { weightStr = it },
                                        label = { Text("Weight (kg)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("setup_weight_input"),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                                    )
                                    OutlinedTextField(
                                        value = heightStr,
                                        onValueChange = { heightStr = it },
                                        label = { Text("Height (cm)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("setup_height_input"),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VoltGreen, unfocusedBorderColor = DarkPanel2, focusedTextColor = LightSilver, unfocusedTextColor = LightSilver)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(text = "Biological Sex (For BMR estimation)", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    val sexes = remember { listOf("male", "female") }
                                    sexes.forEach { s ->
                                        val isSel = sex == s
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) VoltGreen else DarkPanel2)
                                                .border(1.dp, if (isSel) VoltGreen else Color(0x33B8EF46), RoundedCornerShape(8.dp))
                                                .clickable { sex = s }
                                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                                .testTag("setup_sex_${s}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = s.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Black, color = if (isSel) Color.Black else LightSilver)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { step = 1 },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2, contentColor = LightSilver)
                                    ) {
                                        Text(text = "Back")
                                    }
                                    Button(
                                        onClick = {
                                            if (weightStr.toDoubleOrNull() != null && heightStr.toDoubleOrNull() != null) {
                                                step = 3
                                            } else {
                                                Toast.makeText(context, "Fill weight and height parameters.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.weight(2f).heightIn(min = 48.dp).testTag("next_step_2_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                                    ) {
                                        Text(text = "Next: Goal & Diet", fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            3 -> {
                                Text(text = "ATHLETIC GOALS & DIETARY PREFERENCE", fontSize = 11.sp, color = VoltGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
                                
                                Text(text = "Athletic Goal", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                                
                                val goalRows = remember {
                                    listOf(
                                        listOf("fat_loss" to "Fat Loss", "recomposition" to "Recomposition"),
                                        listOf("lean_gain" to "Lean Gain", "strength" to "Strength")
                                    )
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    goalRows.forEach { rowPairs ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowPairs.forEach { (gKey, gLabel) ->
                                                val isSel = goal == gKey
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 44.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isSel) VoltGreen else DarkPanel2)
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isSel) VoltGreen else Color(0x33B8EF46),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .clickable { goal = gKey }
                                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                                        .testTag("goal_option_${gKey}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = gLabel.uppercase(),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (isSel) Color.Black else LightSilver,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(text = "Dietary Style", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                                
                                val dietRows = remember {
                                    listOf(
                                        listOf("vegetarian" to "Vegetarian", "eggetarian" to "Eggetarian"),
                                        listOf("nonveg" to "Non-Veg", "vegan" to "Vegan")
                                    )
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    dietRows.forEach { rowPairs ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowPairs.forEach { (dKey, dLabel) ->
                                                val isSel = diet == dKey
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 44.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isSel) VoltGreen else DarkPanel2)
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isSel) VoltGreen else Color(0x33B8EF46),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .clickable { diet = dKey }
                                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                                        .testTag("diet_option_${dKey}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = dLabel.uppercase(),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (isSel) Color.Black else LightSilver,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(text = "Equipment Setup", fontSize = 11.sp, color = SoftGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                                
                                val equipmentRows = remember {
                                    listOf(
                                        listOf("full_gym" to "Full Gym", "basic_gym" to "Basic Gym"),
                                        listOf("home" to "Home Workout", "bodyweight" to "Bodyweight")
                                    )
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    equipmentRows.forEach { rowPairs ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowPairs.forEach { (eqKey, eqLabel) ->
                                                val isSel = equipment == eqKey
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 44.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isSel) VoltGreen else DarkPanel2)
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isSel) VoltGreen else Color(0x33B8EF46),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .clickable { equipment = eqKey }
                                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                                        .testTag("eq_option_${eqKey}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = eqLabel.uppercase(),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (isSel) Color.Black else LightSilver,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { step = 2 },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2, contentColor = LightSilver)
                                    ) {
                                        Text(text = "Back")
                                    }
                                    Button(
                                        onClick = {
                                            onSetupComplete(
                                                UserProfile(
                                                    name = name.trim(),
                                                    age = ageStr.toIntOrNull() ?: 19,
                                                    sex = sex,
                                                    weight = weightStr.toDoubleOrNull() ?: 74.0,
                                                    height = heightStr.toDoubleOrNull() ?: 175.0,
                                                    goal = goal,
                                                    activity = activity,
                                                    diet = diet,
                                                    experience = experience,
                                                    trainingDays = daysStr.toIntOrNull() ?: 4,
                                                    equipment = equipment,
                                                    limitations = limitations.trim()
                                                )
                                            )
                                        },
                                        modifier = Modifier.weight(2f).heightIn(min = 48.dp).testTag("submit_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = VoltGreen, contentColor = Color.Black)
                                    ) {
                                        Text(text = "Launch FitForge ✦", fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HELPER COMPOSABLES
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ScrollableRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}

/**
 * Basic Markdown rendering helper for AI plan displays.
 */
@Composable
fun MarkdownBlock(text: String) {
    val lines = text.split("\n")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        lines.forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("###")) {
                Text(
                    text = trimmed.removePrefix("###").trim(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = VoltGreen,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            } else if (trimmed.startsWith("##")) {
                Text(
                    text = trimmed.removePrefix("##").trim(),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = VoltGreen,
                    modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                )
            } else if (trimmed.startsWith("#")) {
                Text(
                    text = trimmed.removePrefix("#").trim(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = VoltGreen,
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                )
            } else if (trimmed.startsWith("-") || trimmed.startsWith("*")) {
                Row(modifier = Modifier.fillMaxWidth().padding(start = 8.dp)) {
                    Text(text = "• ", fontSize = 12.sp, color = VoltGreen, fontWeight = FontWeight.Bold)
                    Text(
                        text = trimmed.substring(1).trim(),
                        fontSize = 12.sp,
                        color = LightSilver,
                        lineHeight = 16.sp
                    )
                }
            } else if (trimmed.isNotEmpty()) {
                Text(
                    text = trimmed,
                    fontSize = 12.sp,
                    color = LightSilver,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
