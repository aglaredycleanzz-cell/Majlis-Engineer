package com.majlisengineer

import com.majlisengineer.engineering.EngineeringNodeType
import com.majlisengineer.engineering.VehicleEngineeringCatalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
fun HomeScreen(modifier: Modifier, recordCount: Int, checkedCount: Int, openSystems: (String?) -> Unit) {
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
                    Text("رمز المحرك وكود ناقل الحركة ومواصفات الفئة لا تزال قيد التحقق.",fontSize=11.sp,color=Muted)
                    Button(onClick={openSystems(null)},modifier=Modifier.fillMaxWidth()){Text("فتح دليل أنظمة السيارة")}
                }
            }
        }
        item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            MetricCard("سجلات الصيانة",recordCount.toString(),Modifier.weight(1f))
            MetricCard("فحوصات مكتملة","$checkedCount / ${maintenanceTasks.size}",Modifier.weight(1f))
        } }
        item { Text("أنظمة السيارة",fontSize=18.sp,fontWeight=FontWeight.Bold) }
        items(systems) { system ->
            val count = subsystems.count { it.systemId == system.id }
            Card(Modifier.fillMaxWidth().clickable { openSystems(system.id) },colors=CardDefaults.cardColors(containerColor=Panel)) {
                Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(system.icon,fontSize=24.sp,modifier=Modifier.width(42.dp))
                    Column(Modifier.weight(1f)){Text(system.title,fontWeight=FontWeight.SemiBold);Text("$count أنظمة فرعية • ${system.subtitle}",fontSize=10.sp,color=Muted)}
                    Text("›",color=Accent,fontSize=24.sp)
                }
            }
        }
    }
}

@Composable
fun MetricCard(title:String,value:String,modifier:Modifier=Modifier) {
    Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel)) {
        Column(Modifier.padding(14.dp)) { Text(title,fontSize=10.sp,color=Muted); Text(value,fontSize=23.sp,fontWeight=FontWeight.Bold,color=Accent) }
    }
}

@Composable
fun SystemsScreen(
    modifier:Modifier,
    query:String,
    onQuery:(String)->Unit,
    selectedSystem:String?,
    onSystem:(String?)->Unit,
    selectedSubsystem:String?,
    onSubsystem:(String?)->Unit,
    part:VehiclePart?,
    onPart:(VehiclePart?)->Unit
) {
    val currentSystem = systems.firstOrNull { it.id == selectedSystem }
    val currentSubsystem = subsystems.firstOrNull { it.id == selectedSubsystem }
    val matchingParts = parts.filter { p ->
        (selectedSystem == null || p.systemId == selectedSystem) &&
        (selectedSubsystem == null || p.subsystemId == selectedSubsystem) &&
        (query.isBlank() || p.name.contains(query,true) || p.function.contains(query,true))
    }
    Column(modifier.fillMaxSize().padding(12.dp)) {
        OutlinedTextField(query,onQuery,Modifier.fillMaxWidth(),label={Text("ابحث عن قطعة أو مكوّن")},singleLine=true)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
            TextButton(onClick={onPart(null);onSubsystem(null);onSystem(null)}) { Text("كل الأنظمة") }
            if(currentSystem!=null) {
                Text("›",color=Muted)
                TextButton(onClick={onPart(null);onSubsystem(null)}) { Text(currentSystem.title,maxLines=1) }
            }
            if(currentSubsystem!=null) {
                Text("›",color=Muted)
                Text(currentSubsystem.title,color=Accent,fontSize=11.sp,maxLines=1)
            }
        }
        Spacer(Modifier.height(4.dp))
        when {
            part != null -> {
                val engineeringEvidence = VehicleEngineeringCatalog.evidenceForPart(part.id)
                val componentNodeRef = VehicleEngineeringCatalog.nodeReferenceFor(EngineeringNodeType.COMPONENT, part.id)
                val relationships = VehicleEngineeringCatalog.relationships.filter {
                    it.sourceNodeId == componentNodeRef || it.targetNodeId == componentNodeRef
                }
                val model3dLink = VehicleEngineeringCatalog.model3dLinkFor(part.id)
                Card(colors=CardDefaults.cardColors(containerColor=Panel)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                        Text(part.name,fontSize=22.sp,fontWeight=FontWeight.Bold)
                        Text("${systems.firstOrNull { it.id==part.systemId }?.title.orEmpty()}  /  ${subsystems.firstOrNull { it.id==part.subsystemId }?.title.orEmpty()}",color=Accent)
                        Divider(color=Panel2)
                        Text("وظيفة الجزء",fontWeight=FontWeight.Bold)
                        Text(part.function)
                        Text("حالة التوثيق: ${part.status}",fontSize=11.sp,color=Accent)
                        Text("حالة الدليل: ${engineeringEvidence?.verification?.labelAr ?: "مجهول"}",fontSize=11.sp,color=Accent)
                        Text("انطباق الدليل: ${engineeringEvidence?.applicability?.labelAr ?: "غير معروف"}",fontSize=11.sp,color=Muted)
                        Text(engineeringEvidence?.rationale.orEmpty(),fontSize=11.sp,color=Muted)
                        engineeringEvidence?.references.orEmpty().forEach { reference ->
                            val source = VehicleEngineeringCatalog.source(reference.sourceId)
                            if (source != null) {
                                Text("المصدر المرشح: ${source.title}",fontSize=11.sp,fontWeight=FontWeight.SemiBold)
                                Text("محدد المصدر: ${reference.locator}",fontSize=10.sp,color=Muted)
                                Text(source.uri,fontSize=10.sp,color=Muted)
                                Text(source.limitations,fontSize=10.sp,color=Muted)
                            }
                        }
                        if(part.reference.isNotBlank()) {
                            Text("المرجع الفني",fontWeight=FontWeight.Bold)
                            Text(part.reference,fontSize=11.sp,color=Muted)
                        }
                        if(part.circuitElements.isNotBlank()) {
                            Text("عناصر الدائرة في مخطط فورد",fontWeight=FontWeight.Bold)
                            Text(part.circuitElements,fontSize=11.sp,color=Muted)
                        }
                        Text("العلاقات الميكانيكية/الكهربائية",fontWeight=FontWeight.SemiBold)
                        if (relationships.isEmpty()) {
                            Text("لا توجد علاقة مستقلة موثقة لهذا الجزء حتى الآن.",fontSize=11.sp,color=Muted)
                        } else {
                            relationships.forEach { relationship ->
                                Text("${relationship.sourceNodeId} — ${relationship.type} → ${relationship.targetNodeId}",fontSize=10.sp,color=Muted)
                                Text("${relationship.verification.labelAr} • ${relationship.evidenceReferences.joinToString { "${it.sourceId}: ${it.locator}" }}",fontSize=10.sp,color=Muted)
                            }
                        }
                        Text(
                            if (model3dLink == null) "ربط 3D: غير متاح؛ لا يوجد mesh موثق لهذا الجزء."
                            else "ربط 3D: ${model3dLink.meshId} • ترتيب التفكيك ${model3dLink.explodedOrder}",
                            fontSize=11.sp,
                            color=Muted
                        )
                        Text("رقم القطعة ومواصفات المطابقة غير معتمدة قبل مطابقة رقم الهيكل ومرجع المصنع.",fontSize=11.sp,color=Muted)
                        OutlinedButton(onClick={onPart(null)}){Text("العودة إلى المكونات")}
                    }
                }
            }
            query.isNotBlank() -> {
                Text("${matchingParts.size} نتيجة بحث",fontSize=11.sp,color=Muted)
                LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    items(matchingParts) { p -> PartCard(p,onPart) }
                }
            }
            selectedSystem == null -> {
                Text("اختر نظامًا لعرض تقسيمه ومكوّناته.",fontSize=12.sp,color=Muted)
                LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    items(systems) { s ->
                        val childCount=subsystems.count { it.systemId==s.id }
                        Card(Modifier.fillMaxWidth().clickable { onSystem(s.id);onSubsystem(null);onPart(null) },colors=CardDefaults.cardColors(containerColor=Panel)) {
                            Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                                Text(s.icon,fontSize=23.sp,modifier=Modifier.width(42.dp))
                                Column(Modifier.weight(1f)){Text(s.title,fontWeight=FontWeight.SemiBold);Text("$childCount أقسام فرعية • ${s.subtitle}",fontSize=10.sp,color=Muted)}
                                Text("›",fontSize=24.sp,color=Accent)
                            }
                        }
                    }
                }
            }
            selectedSubsystem == null -> {
                Text(currentSystem?.title.orEmpty(),fontSize=19.sp,fontWeight=FontWeight.Bold)
                Text("اختر مجموعة فرعية لعرض جميع أجزائها.",fontSize=11.sp,color=Muted)
                LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    items(subsystems.filter { it.systemId==selectedSystem }) { sub ->
                        val count=parts.count { it.subsystemId==sub.id }
                        Card(Modifier.fillMaxWidth().clickable { onSubsystem(sub.id);onPart(null) },colors=CardDefaults.cardColors(containerColor=Panel)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Text(sub.title,Modifier.weight(1f),fontWeight=FontWeight.SemiBold)
                                    Text("$count مكوّن",fontSize=10.sp,color=Accent)
                                }
                                Text(sub.description,fontSize=11.sp,color=Muted)
                            }
                        }
                    }
                }
            }
            else -> {
                Text(currentSubsystem?.title.orEmpty(),fontSize=19.sp,fontWeight=FontWeight.Bold)
                Text("${matchingParts.size} مكوّن مسجل في هذا القسم",fontSize=11.sp,color=Muted)
                LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    items(matchingParts) { p -> PartCard(p,onPart) }
                }
            }
        }
    }
}

@Composable
private fun PartCard(part:VehiclePart,onPart:(VehiclePart?)->Unit) {
    Card(Modifier.fillMaxWidth().clickable { onPart(part) },colors=CardDefaults.cardColors(containerColor=Panel)) {
        Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(part.name,fontWeight=FontWeight.SemiBold); Text(part.status,fontSize=10.sp,color=Muted) }
            Text("تفاصيل ›",fontSize=11.sp,color=Accent)
        }
    }
}

@Composable
fun MaintenanceScreen(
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
fun LabScreen(modifier:Modifier, enabled:List<String>, toggle:(String)->Unit) {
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
