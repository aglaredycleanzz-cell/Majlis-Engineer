package com.majlisengineer

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

val Ink = Color(0xFF0C1319)
val Panel = Color(0xFF18242D)
val Panel2 = Color(0xFF22323D)
val Accent = Color(0xFFE3A13A)
val Muted = Color(0xFF9EADB7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FordWorkshopApp(this) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FordWorkshopApp(context: Context) {
    var tab by remember { mutableStateOf("الرئيسية") }
    var search by remember { mutableStateOf("") }
    var selectedSystem by remember { mutableStateOf<String?>(null) }
    var selectedSubsystem by remember { mutableStateOf<String?>(null) }
    var selectedPart by remember { mutableStateOf<VehiclePart?>(null) }
    var addRecord by remember { mutableStateOf(false) }
    var recordTitle by remember { mutableStateOf("") }
    var recordMileage by remember { mutableStateOf("") }
    var recordNote by remember { mutableStateOf("") }
    val prefs = remember { context.getSharedPreferences("ford_workshop", Context.MODE_PRIVATE) }
    val records = remember {
        mutableStateListOf<ServiceRecord>().apply {
            val raw = prefs.getString("service_records", "[]") ?: "[]"
            runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(ServiceRecord(o.optString("date"), o.optString("title"), o.optString("mileage"), o.optString("note")))
                }
            }
        }
    }
    val checkedTasks = remember { mutableStateListOf<String>().apply {
        val raw = prefs.getString("checked_tasks", "") ?: ""
        if (raw.isNotBlank()) addAll(raw.split("¦"))
    } }
    val enabledMods = remember { mutableStateListOf<String>().apply {
        val raw = prefs.getString("enabled_mods", "") ?: ""
        if (raw.isNotBlank()) addAll(raw.split("¦"))
    } }

    fun saveRecords() {
        val arr = JSONArray()
        records.forEach { r -> arr.put(JSONObject().put("date",r.date).put("title",r.title).put("mileage",r.mileage).put("note",r.note)) }
        prefs.edit().putString("service_records", arr.toString()).apply()
    }
    fun saveTasks() { prefs.edit().putString("checked_tasks", checkedTasks.joinToString("¦")).apply() }
    fun saveMods() { prefs.edit().putString("enabled_mods", enabledMods.joinToString("¦")).apply() }

    MaterialTheme(colorScheme = darkColorScheme(primary=Accent, secondary=Accent, background=Ink, surface=Panel, onSurface=Color.White)) {
        Scaffold(
            containerColor = Ink,
            topBar = { TopAppBar(
                title = { Column {
                    Text("ورشة فورد", fontWeight=FontWeight.Bold, fontSize=19.sp)
                    Text(VehicleIdentity.HEADER, fontSize=9.sp, color=Muted)
                } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor=Panel)
            ) },
            bottomBar = { NavigationBar(containerColor=Panel) {
                listOf("الرئيسية","الأنظمة","الصيانة","المختبر").forEach { item ->
                    NavigationBarItem(
                        selected=tab==item,
                        onClick={tab=item; selectedSystem=null; selectedSubsystem=null; selectedPart=null},
                        icon={ Text(when(item){"الرئيسية"->"⌂";"الأنظمة"->"⚙";"الصيانة"->"▤";else->"✦"}, fontSize=18.sp) },
                        label={Text(item)}
                    )
                }
            } },
        ) { padding ->
            when(tab) {
                "الرئيسية" -> HomeScreen(Modifier.padding(padding), records.size, checkedTasks.size) { systemId -> tab="الأنظمة"; selectedSystem=systemId; selectedSubsystem=null; selectedPart=null }
                "الأنظمة" -> SystemsScreen(
                    Modifier.padding(padding), search, {search=it}, selectedSystem,
                    { selectedSystem=it; selectedSubsystem=null; selectedPart=null },
                    selectedSubsystem, { selectedSubsystem=it; selectedPart=null }, selectedPart, {selectedPart=it}
                )
                "الصيانة" -> MaintenanceScreen(
                    Modifier.padding(padding), records, checkedTasks, { task ->
                        if (checkedTasks.contains(task)) checkedTasks.remove(task) else checkedTasks.add(task)
                        saveTasks()
                    }, { addRecord=true }, { index -> records.removeAt(index); saveRecords() }
                )
                else -> LabScreen(Modifier.padding(padding), enabledMods) { option ->
                    if (enabledMods.contains(option)) enabledMods.remove(option) else enabledMods.add(option)
                    saveMods()
                }
            }
        }
    }

    if(addRecord) {
        AlertDialog(
            onDismissRequest={addRecord=false},
            title={Text("إضافة عمل صيانة")},
            text={
                Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(recordTitle,{recordTitle=it},label={Text("العمل المنفذ")},singleLine=true)
                    OutlinedTextField(recordMileage,{recordMileage=it},label={Text("قراءة العداد")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
                    OutlinedTextField(recordNote,{recordNote=it},label={Text("ملاحظات")},minLines=2)
                }
            },
            confirmButton={ TextButton(onClick={
                if(recordTitle.isNotBlank()) {
                    records.add(0, ServiceRecord(java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()),recordTitle,recordMileage,recordNote))
                    saveRecords(); recordTitle=""; recordMileage=""; recordNote=""; addRecord=false
                }
            }){Text("حفظ")} },
            dismissButton={TextButton(onClick={addRecord=false}){Text("إلغاء")}}
        )
    }
}

