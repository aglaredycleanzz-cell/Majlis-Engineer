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
                    Text("FOCUS HATCHBACK • 2008 • 1.6 • AUTOMATIC", fontSize=9.sp, color=Muted)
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

@Composable
private fun HomeScreen(modifier: Modifier, recordCount: Int, checkedCount: Int, openSystems: () -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(14.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Text("FORD FOCUS • MK2.5", color=Muted, fontSize=12.sp)
                    Text("2008", fontSize=34.sp, fontWeight=FontWeight.Black)
                    Text("هاتشباك 5 أبواب  •  1.6 لتر  •  أوتوماتيك", color=Color.White)
                    Box(Modifier.fillMaxWidth().height(112.dp).background(Panel2,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Text("FOCUS",fontSize=28.sp,fontWeight=FontWeight.Black,color=Accent)
                            Text("عارض 3D: لم يربط نموذج هندسي بعد",fontSize=11.sp,color=Muted)
                        }
                    }
                    Text("معلومات السيارة الأساسية مؤكدة من المالك. رمز المحرك وكود ناقل الحركة ومواصفات الفئة لا تزال قيد التحقق.",fontSize=11.sp,color=Muted)
                    Button(onClick=openSystems,modifier=Modifier.fillMaxWidth()){Text("فتح دليل أنظمة السيارة")}
                }
            }
        }
        item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            MetricCard("سجلات الصيانة",recordCount.toString(),Modifier.weight(1f))
            MetricCard("فحوصات مكتملة","$checkedCount / ${maintenanceTasks.size}",Modifier.weight(1f))
        } }
        item { Text("أقسام الورشة",fontSize=18.sp,fontWeight=FontWeight.Bold) }
        items(systems) { system ->
            Card(Modifier.fillMaxWidth().clickable(onClick=openSystems),colors=CardDefaults.cardColors(containerColor=Panel)) {
                Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(system.icon,fontSize=24.sp,modifier=Modifier.width(42.dp))
                    Column(Modifier.weight(1f)){Text(system.title,fontWeight=FontWeight.SemiBold);Text(system.subtitle,fontSize=10.sp,color=Muted)}
                    Text("›",color=Accent,fontSize=24.sp)
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title:String,value:String,modifier:Modifier=Modifier) {
    Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel)) {
        Column(Modifier.padding(14.dp)) { Text(title,fontSize=10.sp,color=Muted); Text(value,fontSize=23.sp,fontWeight=FontWeight.Bold,color=Accent) }
    }
}

@Composable
private fun SystemsScreen(
    modifier:Modifier, query:String, onQuery:(String)->Unit, selected:String?,
    onSystem:(String?)->Unit, part:VehiclePart?, onPart:(VehiclePart?)->Unit
) {
    val visibleParts=parts.filter { (selected==null || it.system==selected) &&
        (query.isBlank() || it.name.contains(query,true) || it.system.contains(query,true) || it.function.contains(query,true)) }
    Column(modifier.fillMaxSize().padding(12.dp)) {
        OutlinedTextField(query,onQuery,Modifier.fillMaxWidth(),label={Text("ابحث باسم القطعة أو النظام")},singleLine=true)
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            item { FilterChip(selected==null,{onSystem(null)},label={Text("كل الأنظمة")}) }
            items(systems) { s -> FilterChip(selected==s.title,{onSystem(if(selected==s.title)null else s.title)},label={Text(s.title)}) }
        }
        Spacer(Modifier.height(8.dp))
        if(part!=null) {
            Card(colors=CardDefaults.cardColors(containerColor=Panel)) {
                Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Text(part.name,fontSize=22.sp,fontWeight=FontWeight.Bold)
                    Text(part.system,color=Accent)
                    Divider(color=Panel2)
                    Text("وظيفة الجزء",fontWeight=FontWeight.Bold)
                    Text(part.function)
                    Text("حالة التوثيق: ${part.status}",fontSize=11.sp,color=Accent)
                    Text("رقم القطعة ومواصفات المطابقة: غير معتمدة قبل مطابقة رقم الهيكل ومرجع المصنع.",fontSize=11.sp,color=Muted)
                    OutlinedButton(onClick={onPart(null)}){Text("العودة إلى دليل الأجزاء")}
                }
            }
        } else {
            Text("${visibleParts.size} جزءًا في الدليل",fontSize=11.sp,color=Muted,modifier=Modifier.padding(vertical=4.dp))
            LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                items(visibleParts) { p ->
                    Card(Modifier.fillMaxWidth().clickable{onPart(p)},colors=CardDefaults.cardColors(containerColor=Panel)) {
                        Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text(p.name,fontWeight=FontWeight.SemiBold); Text(p.system,fontSize=10.sp,color=Muted) }
                            Text("تفاصيل ›",fontSize=11.sp,color=Accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaintenanceScreen(
    modifier:Modifier, records:List<ServiceRecord>, checked:List<String>,
    toggle:(String)->Unit, add:()->Unit, delete:(Int)->Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("فحص وصيانة السيارة",fontSize=21.sp,fontWeight=FontWeight.Bold); Text("قائمة متابعة شخصية وليست جدول مصنع معتمدًا",fontSize=10.sp,color=Muted) }
                Button(onClick=add){Text("＋ سجل")}
            }
        }
        item { Text("قائمة الفحص",fontWeight=FontWeight.Bold,fontSize=16.sp) }
        items(maintenanceTasks) { task ->
            Card(colors=CardDefaults.cardColors(containerColor=Panel)) {
                Row(Modifier.fillMaxWidth().clickable{toggle(task)}.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Checkbox(checked.contains(task),onCheckedChange={toggle(task)},colors=CheckboxDefaults.colors(checkedColor=Accent))
                    Text(task,Modifier.weight(1f),fontSize=13.sp)
                }
            }
        }
        item { Divider(color=Panel2); Text("سجل الأعمال المنفذة",fontWeight=FontWeight.Bold,fontSize=17.sp) }
        if(records.isEmpty()) item { Text("لا توجد سجلات بعد. أضف أول عملية صيانة لتبدأ سجل السيارة.",color=Muted,fontSize=12.sp) }
        itemsIndexed(records) { index, r ->
            Card(colors=CardDefaults.cardColors(containerColor=Panel)) {
                Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(r.title,Modifier.weight(1f),fontWeight=FontWeight.SemiBold)
                        TextButton(onClick={delete(index)}){Text("حذف",color=Color(0xFFE58C82))}
                    }
                    Text("${r.date}  •  العداد: ${r.mileage.ifBlank{"غير مسجل"}}",fontSize=10.sp,color=Accent)
                    if(r.note.isNotBlank()) Text(r.note,fontSize=12.sp,color=Muted)
                }
            }
        }
    }
}

@Composable
private fun LabScreen(modifier:Modifier, enabled:List<String>, toggle:(String)->Unit) {
    LazyColumn(modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
        item {
            Text("مختبر التعديلات",fontSize=22.sp,fontWeight=FontWeight.Bold)
            Text("حدد التعديلات التي تريد دراستها. هذه قائمة تخطيط وليست محاكاة أداء أو إثبات توافق.",fontSize=11.sp,color=Muted)
            Spacer(Modifier.height(6.dp))
            MetricCard("تعديلات محددة",enabled.size.toString(),Modifier.fillMaxWidth())
        }
        items(labOptions) { option ->
            Card(colors=CardDefaults.cardColors(containerColor=Panel)) {
                Row(Modifier.fillMaxWidth().clickable{toggle(option)}.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(option,fontWeight=FontWeight.SemiBold)
                        Text(if(enabled.contains(option)) "مضاف إلى قائمة الدراسة" else "غير محدد",fontSize=10.sp,color=Muted)
                    }
                    Switch(checked=enabled.contains(option),onCheckedChange={toggle(option)})
                }
            }
        }
        item {
            Text("تنبيه هندسي: أي تعديل على المحرك أو الوقود أو الفرامل أو التعليق يحتاج حسابات وفحص توافق ومراجعة اشتراطات السلامة قبل التنفيذ على السيارة.",fontSize=11.sp,color=Accent)
        }
    }
}
