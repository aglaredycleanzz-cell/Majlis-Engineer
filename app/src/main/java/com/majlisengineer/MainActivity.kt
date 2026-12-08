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

private val Ink = Color(0xFF0C1319)
private val Panel = Color(0xFF18242D)
private val Panel2 = Color(0xFF22323D)
private val Accent = Color(0xFFE3A13A)
private val Muted = Color(0xFF9EADB7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FordWorkshopApp(this) }
    }
}

private data class VehicleSystem(val id: String, val title: String, val subtitle: String, val icon: String)
private data class VehiclePart(val id: String, val name: String, val system: String, val function: String, val status: String = "مرجع عام")
private data class ServiceRecord(val date: String, val title: String, val mileage: String, val note: String)

private val systems = listOf(
    VehicleSystem("body", "الهيكل الخارجي", "الأبواب والزجاج والأغطية والصدامات", "🚘"),
    VehicleSystem("engine", "المحرك", "التزييت والتبريد والميكانيكا", "⚙"),
    VehicleSystem("trans", "ناقل الحركة الأوتوماتيكي", "ناقل الحركة ونظام الدفع", "▤"),
    VehicleSystem("fuel", "الوقود والهواء والعادم", "التغذية والسحب والانبعاثات", "⛽"),
    VehicleSystem("cooling", "التبريد والتكييف", "دورة التبريد وتكييف المقصورة", "❄"),
    VehicleSystem("susp", "التعليق والتوجيه", "المساعدات والأذرعة والتوجيه", "↗"),
    VehicleSystem("brake", "الفرامل", "الهيدروليك والأقراص والبطانات", "◉"),
    VehicleSystem("electric", "الكهرباء والإلكترونيات", "البطارية والتشغيل والشحن والضفائر", "⚡"),
    VehicleSystem("interior", "المقصورة الداخلية", "لوحة القيادة والمقاعد والأبواب", "▣"),
    VehicleSystem("wheels", "العجلات والإطارات", "الجنوط والإطارات ومحاور الدوران", "◉")
)

private val parts = listOf(
    VehiclePart("bonnet","غطاء المحرك","الهيكل الخارجي","غطاء مفصلي لحجرة المحرك. راجع شكل المفصلات والعزل ورقم القطعة حسب رقم الهيكل."),
    VehiclePart("front_bumper","الصدام الأمامي","الهيكل الخارجي","غطاء الصدام والحامل وامتصاص الصدمات والشبك وفتحات التهوية."),
    VehiclePart("rear_bumper","الصدام الخلفي","الهيكل الخارجي","غطاء الصدام الخلفي وحوامله وعاكساته."),
    VehiclePart("doors","الأبواب الأربعة","الهيكل الخارجي","أبواب جانبية مع المفصلات والأقفال والزجاج والرافعات."),
    VehiclePart("hatch","باب الصندوق الخلفي","الهيكل الخارجي","باب خلفي هاتشباك مع الزجاج والمفصلات والمساعدات والقفل."),
    VehiclePart("headlamps","المصابيح الأمامية","الهيكل الخارجي","وحدات الإضاءة الأمامية. تختلف حسب الفئة والسوق."),
    VehiclePart("tail_lamps","المصابيح الخلفية","الهيكل الخارجي","وحدات الإضاءة الخلفية وتوصيلاتها."),
    VehiclePart("engine_assembly","مجموعة المحرك","المحرك","المحرك 1.6 لتر حسب بيانات المالك. رمز المحرك والقدرة والعزم غير مثبتة بعد.","بيانات جزئية"),
    VehiclePart("cylinder_head","رأس الأسطوانات","المحرك","يغلق أعلى الأسطوانات ويضم الصمامات ومكونات تشغيلها. يلزم تحديد رمز المحرك قبل اعتماد التفاصيل."),
    VehiclePart("engine_block","كتلة المحرك","المحرك","الهيكل الأساسي للأسطوانات وممرات الزيت وسائل التبريد."),
    VehiclePart("oil_pump","مضخة الزيت","المحرك","تدوير زيت المحرك تحت ضغط ضمن دائرة التزييت."),
    VehiclePart("alternator","المولد","الكهرباء والإلكترونيات","يشحن البطارية ويغذي الأحمال الكهربائية أثناء عمل المحرك."),
    VehiclePart("starter","بادئ الحركة","الكهرباء والإلكترونيات","يدير المحرك عند بدء التشغيل."),
    VehiclePart("radiator","المبرد","التبريد والتكييف","ينقل الحرارة من سائل التبريد إلى الهواء."),
    VehiclePart("thermostat","منظم الحرارة","التبريد والتكييف","ينظم تدفق سائل التبريد بحسب درجة حرارة المحرك."),
    VehiclePart("water_pump","مضخة الماء","التبريد والتكييف","تدوّر سائل التبريد في المحرك والمبرد."),
    VehiclePart("ac_compressor","ضاغط المكيف","التبريد والتكييف","يضغط وسيط التبريد ضمن دائرة التكييف."),
    VehiclePart("transmission","ناقل الحركة الأوتوماتيكي","ناقل الحركة الأوتوماتيكي","نوع الناقل مؤكد أنه أوتوماتيكي؛ كود الناقل ونسبه غير موثقة."),
    VehiclePart("torque_converter","محول العزم","ناقل الحركة الأوتوماتيكي","ينقل العزم هيدروديناميكيًا بين المحرك وناقل الحركة في التصاميم التي تستخدمه؛ يلزم تأكيد كود الناقل."),
    VehiclePart("drive_shafts","أنصاف محاور الدفع","ناقل الحركة الأوتوماتيكي","تنقل العزم من مجموعة الدفع إلى العجلات الأمامية."),
    VehiclePart("air_filter","مرشح الهواء","الوقود والهواء والعادم","ينقي هواء السحب قبل دخوله إلى المحرك."),
    VehiclePart("throttle_body","بوابة الهواء","الوقود والهواء والعادم","تتحكم بكمية الهواء الداخلة للمحرك."),
    VehiclePart("fuel_pump","مضخة الوقود","الوقود والهواء والعادم","تغذي المحرك بالوقود؛ ضغط التشغيل والمواصفة يحتاجان مرجع المصنع."),
    VehiclePart("exhaust","مجموعة العادم","الوقود والهواء والعادم","تنقل غازات العادم وتضم مكونات معالجة الانبعاثات."),
    VehiclePart("front_strut","مساعد أمامي","التعليق والتوجيه","يمتص اهتزازات الطريق ويشارك في توجيه مجموعة العجلة."),
    VehiclePart("control_arm","ذراع تعليق أمامي","التعليق والتوجيه","يربط حامل العجلة بالهيكل ويسمح بحركة التعليق."),
    VehiclePart("steering_rack","علبة التوجيه","التعليق والتوجيه","تحول حركة المقود إلى حركة توجيه للعجلات."),
    VehiclePart("brake_disc","قرص الفرامل","الفرامل","سطح احتكاك دوار للفرملة؛ القطر والسماكة غير مثبتين."),
    VehiclePart("brake_caliper","كليبر الفرامل","الفرامل","يضغط البطانات على القرص عند الكبح."),
    VehiclePart("abs","وحدة ABS","الفرامل","تراقب سرعة العجلات وتتحكم بضغط الفرامل لمنع الانغلاق."),
    VehiclePart("battery","البطارية","الكهرباء والإلكترونيات","مصدر الطاقة عند إيقاف المحرك ومساند لمنظومة التشغيل."),
    VehiclePart("fuse_box","علبة الفيوزات","الكهرباء والإلكترونيات","توزع الحماية الكهربائية. يجب مطابقة مخطط العلبة مع نسخة السيارة."),
    VehiclePart("ecu","وحدة تحكم المحرك ECU","الكهرباء والإلكترونيات","تدير وظائف المحرك وفق الحساسات والمعايرة."),
    VehiclePart("dashboard","لوحة القيادة","المقصورة الداخلية","تضم العدادات والواجهات ومفاتيح التحكم."),
    VehiclePart("seats","المقاعد","المقصورة الداخلية","مقاعد أمامية وخلفية مع قواعد وأحزمة الأمان."),
    VehiclePart("steering_wheel","عجلة القيادة","المقصورة الداخلية","واجهة تحكم السائق وتتضمن تجهيزات الوسادة الهوائية حسب الفئة."),
    VehiclePart("wheels","الجنوط","العجلات والإطارات","مقاس الجنط وعدد المسامير والإزاحة يجب التحقق منها قبل شراء البديل."),
    VehiclePart("tyres","الإطارات","العجلات والإطارات","مقاس الإطار ومؤشرات الحمولة والسرعة تؤخذ من ملصق السيارة.")
)

private val maintenanceTasks = listOf(
    "فحص مستوى زيت المحرك وحالته",
    "فحص مستوى سائل التبريد والتسربات",
    "فحص زيت ناقل الحركة وفق إجراء المصنع",
    "فحص خراطيم التبريد والسيور",
    "فحص البطارية ونظام الشحن",
    "فحص أقمشة وأقراص الفرامل",
    "فحص الإطارات وضغطها وتآكلها",
    "فحص المساعدات والجلب والمفاصل",
    "فحص الإضاءة والفيوزات",
    "قراءة أكواد الأعطال بجهاز OBD-II"
)

private val labOptions = listOf(
    "طلاء الهيكل", "الجنوط", "الإطارات", "المقصورة والمقاعد", "الإضاءة",
    "التعليق", "الفرامل", "السحب والهواء", "العادم", "تيربو / سوبرتشارجر",
    "نظام الوقود", "ECU", "مكونات داخل المحرك", "ناقل الحركة"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FordWorkshopApp(context: Context) {
    var tab by remember { mutableStateOf("الرئيسية") }
    var search by remember { mutableStateOf("") }
    var selectedSystem by remember { mutableStateOf<String?>(null) }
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
                        onClick={tab=item; selectedSystem=null; selectedPart=null},
                        icon={ Text(when(item){"الرئيسية"->"⌂";"الأنظمة"->"⚙";"الصيانة"->"▤";else->"✦"}, fontSize=18.sp) },
                        label={Text(item)}
                    )
                }
            } },
        ) { padding ->
            when(tab) {
                "الرئيسية" -> HomeScreen(Modifier.padding(padding), records.size, checkedTasks.size) { tab="الأنظمة" }
                "الأنظمة" -> SystemsScreen(
                    Modifier.padding(padding), search, {search=it}, selectedSystem,
                    { selectedSystem=it; selectedPart=null }, selectedPart, {selectedPart=it}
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

