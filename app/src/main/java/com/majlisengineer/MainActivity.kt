package com.majlisengineer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101820)
private val Panel = Color(0xFF1B2832)
private val Accent = Color(0xFFE04438)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FordWorkshopApp() }
    }
}
private data class VehicleSystem(val title: String, val subtitle: String, val icon: String)
private data class VehiclePart(val name: String, val system: String, val note: String, val status: String)
private val systems = listOf(
    VehicleSystem("الهيكل الخارجي","الأبواب والأغطية والزجاج والصدامات","🚘"),
    VehicleSystem("المحرك","المكونات الميكانيكية والتزييت والتبريد","⚙"),
    VehicleSystem("ناقل الحركة الأوتوماتيكي","مجموعة النقل والدفع الأمامي","▤"),
    VehicleSystem("نظام الوقود والهواء","التغذية والسحب والعادم","⛽"),
    VehicleSystem("التعليق والتوجيه","الأذرعة والمساعدات والتوجيه","↗"),
    VehicleSystem("الفرامل","الأقراص والبطانات والهيدروليك","◉"),
    VehicleSystem("الكهرباء","البطارية والشحن والتشغيل والضفائر","⚡"),
    VehicleSystem("المقصورة الداخلية","لوحة القيادة والمقاعد والأبواب","▣"),
    VehicleSystem("العجلات والإطارات","الجنوط والإطارات ومقاسات التركيب","◉")
)
private val parts = listOf(
    VehiclePart("غطاء المحرك","الهيكل الخارجي","غطاء أمامي مفصلي؛ تفاصيل التثبيت تُراجع حسب رقم الهيكل.","مرجع عام"),
    VehiclePart("الصدام الأمامي","الهيكل الخارجي","يتكون من غطاء وحوامل وملحقات؛ تختلف حسب الفئة.","يحتاج تحقق"),
    VehiclePart("المحرك 1.6 لتر","المحرك","السعة مؤكدة من المالك؛ رمز المحرك ومواصفاته الدقيقة غير مثبتة.","بيانات جزئية"),
    VehiclePart("ناقل الحركة","ناقل الحركة الأوتوماتيكي","السيارة أوتوماتيك حسب تأكيد المالك؛ كود الناقل غير مثبت.","بيانات جزئية"),
    VehiclePart("مجموعة التعليق الأمامي","التعليق والتوجيه","تُعرض كمنظومة مستقلة؛ لا تعتمد أرقام قطع قبل مطابقة رقم الهيكل.","مرجع عام"),
    VehiclePart("أقراص الفرامل","الفرامل","المقاس والنوع مرتبطان بالفئة وتجهيز المحور.","يحتاج تحقق"),
    VehiclePart("البطارية ودائرة الشحن","الكهرباء","تتضمن البطارية والمولد والتوصيلات الرئيسية.","مرجع عام")
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun FordWorkshopApp() {
    var tab by remember { mutableStateOf("الرئيسية") }
    var system by remember { mutableStateOf<String?>(null) }
    var part by remember { mutableStateOf<VehiclePart?>(null) }
    var query by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = darkColorScheme(primary=Accent,background=Ink,surface=Panel,onSurface=Color.White)) {
        Scaffold(containerColor=Ink,topBar={ TopAppBar(title={ Column {
            Text("ورشة فورد",fontWeight=FontWeight.Bold)
            Text("FOCUS HATCHBACK • 2008 • 1.6 • AUTOMATIC",fontSize=10.sp,color=Color.LightGray)
        }},colors=TopAppBarDefaults.topAppBarColors(containerColor=Panel)) },
        bottomBar={ NavigationBar(containerColor=Panel) {
            listOf("الرئيسية","الأجزاء","الصيانة","المختبر").forEach {
                NavigationBarItem(selected=tab==it,onClick={tab=it;system=null;part=null},
                    icon={Text(when(it){"الرئيسية"->"⌂";"الأجزاء"->"⚙";"الصيانة"->"▤";else->"✦"})},label={Text(it)})
            }
        }}) { padding ->
            when(tab) {
                "الرئيسية" -> HomeScreen(Modifier.padding(padding)){tab="الأجزاء"}
                "الأجزاء" -> PartsScreen(Modifier.padding(padding),query,{query=it},system,{system=it;part=null},part,{part=it})
                "الصيانة" -> SimpleScreen(Modifier.padding(padding),"سجل الصيانة",listOf("تغيير زيت المحرك والفلاتر","فحص نظام التبريد","فحص الفرامل والتعليق","فحص البطارية والشحن"),"هذه بنود متابعة عامة وليست جدول صيانة مصنع معتمدًا.")
                else -> SimpleScreen(Modifier.padding(padding),"مختبر التعديلات",listOf("الهيكل والطلاء والجنوط","المقصورة والإضاءة","التعليق والفرامل","السحب والعادم","الشحن التوربيني","وحدة التحكم ECU"),"التعديلات افتراضية حتى تثبت ملاءمتها هندسيًا.")
            }
        }
    }
}
@Composable private fun HomeScreen(modifier:Modifier,onOpen:()->Unit) {
    Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("FORD FOCUS",color=Color.LightGray);Text("2008",fontSize=34.sp,fontWeight=FontWeight.Black)
                Text("هاتشباك 5 أبواب • محرك 1.6 لتر • ناقل أوتوماتيكي",color=Color.LightGray)
                Box(Modifier.fillMaxWidth().height(145.dp).background(Color(0xFF263641),RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) {
                    Column(horizontalAlignment=Alignment.CenterHorizontally) {
                        Text("🚘",fontSize=62.sp);Text("عارض السيارة ثلاثي الأبعاد قيد البناء",fontSize=12.sp)
                    }
                }
                Text("لن نعرض صورة ثابتة على أنها نموذج 3D تفاعلي.",color=Color(0xFFFFC6A8),fontSize=11.sp)
                Button(onClick=onOpen,modifier=Modifier.fillMaxWidth()){Text("استعراض أنظمة وأجزاء السيارة")}
            }
        }
        Text("أنظمة الورشة",fontWeight=FontWeight.Bold,fontSize=20.sp)
        systems.take(4).forEach { s -> Card(Modifier.fillMaxWidth().clickable(onClick=onOpen),colors=CardDefaults.cardColors(containerColor=Panel)) {
            Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                Text(s.icon,fontSize=25.sp,modifier=Modifier.width(44.dp))
                Column(Modifier.weight(1f)){Text(s.title,fontWeight=FontWeight.Bold);Text(s.subtitle,fontSize=11.sp,color=Color.LightGray)}
                Text("‹",color=Accent,fontSize=25.sp)
            }
        }}
    }
}
@Composable private fun PartsScreen(modifier:Modifier,query:String,onQuery:(String)->Unit,selected:String?,onSystem:(String?)->Unit,part:VehiclePart?,onPart:(VehiclePart?)->Unit) {
    val visible=parts.filter{(selected==null||it.system==selected)&&(query.isBlank()||it.name.contains(query,true)||it.system.contains(query,true))}
    Column(modifier.fillMaxSize().padding(14.dp)) {
        OutlinedTextField(query,onQuery,Modifier.fillMaxWidth(),label={Text("ابحث عن جزء أو نظام")},singleLine=true)
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected==null,{onSystem(null)},label={Text("الكل")}) }
            items(systems){s->FilterChip(selected==s.title,{onSystem(if(selected==s.title)null else s.title)},label={Text(s.title)})}
        }
        Spacer(Modifier.height(8.dp))
        if(part!=null) Card(colors=CardDefaults.cardColors(containerColor=Panel)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(part.name,fontSize=20.sp,fontWeight=FontWeight.Bold);Text(part.system,color=Accent)
                Spacer(Modifier.height(8.dp));Text(part.note)
                Spacer(Modifier.height(8.dp));Text("حالة البيانات: "+part.status,color=Color(0xFFFFD18A),fontSize=12.sp)
                TextButton(onClick={onPart(null)}){Text("العودة إلى القائمة")}
            }
        } else LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            items(visible){p->Card(Modifier.fillMaxWidth().clickable{onPart(p)},colors=CardDefaults.cardColors(containerColor=Panel)) {
                Column(Modifier.padding(14.dp)){Text(p.name,fontWeight=FontWeight.Bold);Text(p.system,color=Color.LightGray,fontSize=11.sp);Text(p.status,color=Color(0xFFFFD18A),fontSize=10.sp)}
            }}
        }
    }
}
@Composable private fun SimpleScreen(modifier:Modifier,title:String,rows:List<String>,note:String) {
    Column(modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text(title,fontSize=22.sp,fontWeight=FontWeight.Bold)
        rows.forEach{Card(colors=CardDefaults.cardColors(containerColor=Panel)){Text(it,Modifier.fillMaxWidth().padding(16.dp))}}
        Text(note,color=Color(0xFFFFC6A8),fontSize=11.sp)
    }
}