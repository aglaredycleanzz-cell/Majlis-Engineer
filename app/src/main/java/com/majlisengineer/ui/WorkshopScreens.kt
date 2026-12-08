package com.majlisengineer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
