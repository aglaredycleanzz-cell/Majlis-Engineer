package com.majlisengineer

import com.majlisengineer.engineering.FuseRelayCatalog
import com.majlisengineer.engineering.FuseSpecification
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FuseRelayScreen(modifier: Modifier, onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    var selectedSection by remember { mutableStateOf("حجرة المحرك") }
    var search by remember { mutableStateOf("") }

    val visibleFuses = when (selectedSection) {
        "حجرة المحرك" -> FuseRelayCatalog.engineCompartmentFuses
        "المقصورة" -> FuseRelayCatalog.passengerCompartmentFuses
        else -> emptyList()
    }.filter { fuse ->
        search.isBlank() ||
            fuse.designation.contains(search.trim(), ignoreCase = true) ||
            fuse.position.toString().contains(search.trim(), ignoreCase = true) ||
            fuse.protectedCircuits.contains(search.trim(), ignoreCase = true) ||
            fuse.condition.orEmpty().contains(search.trim(), ignoreCase = true)
    }

    LazyColumn(
        modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("رجوع") }
                Column(Modifier.weight(1f)) {
                    Text("الفيوزات والريليهات", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(VehicleIdentity.DISPLAY_NAME, fontSize = 11.sp, color = Accent)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("مهم: مرجع مطابق للجيل، لا للسيارة الفردية", fontWeight = FontWeight.Bold, color = Accent)
                    Text(
                        "جدول الفيوزات من دليل Ford UK الرسمي لـFocus EU (C307) لعام 2008. لا نعرف سوق سيارتك أو تاريخ تصنيعها أو تجهيزاتها، لذلك تظهر البيانات كمرجع مرشح وليست خريطة مؤكدة لسيارتك.",
                        fontSize = 12.sp
                    )
                    Text(
                        "الصور التي أرسلتها تُظهر علبة حجرة المحرك ولوحة داخلية وريليه منفصلاً. الصور وحدها لا تربط مواضع الفتحات بالأرقام والوظائف، ولا تثبت أن الريليه المنفصل هو K22.",
                        fontSize = 11.sp,
                        color = Muted
                    )
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf("حجرة المحرك", "المقصورة", "الريليات").forEach { section ->
                    FilterChip(
                        selected = selectedSection == section,
                        onClick = { selectedSection = section; search = "" },
                        label = { Text(section) }
                    )
                }
            }
        }

        if (selectedSection == "الريليات") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("K22 — ${FuseRelayCatalog.relayReferences.first().nameAr}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(FuseRelayCatalog.relayReferences.first().function, fontSize = 12.sp)
                        Text(
                            "المصدر يصف دائرة بدء الحركة في نسخة 1.6L Z6 أوتوماتيك؛ كود Z6 غير مثبت لسيارتك، وأصل النسخة المنشورة لم يُصادق عليه عبر Ford Service Info.",
                            fontSize = 11.sp,
                            color = Accent
                        )
                        Text(FuseRelayCatalog.relayReferences.first().physicalLocation, fontSize = 11.sp, color = Muted)
                        Text(FuseRelayCatalog.relayReferences.first().notes, fontSize = 11.sp, color = Muted)
                        Text("المحدد: ${FuseRelayCatalog.relayReferences.first().sourceLocator}", fontSize = 10.sp, color = Muted)
                        Text(
                            "فتح نسخة المصدر المنشورة",
                            Modifier.clickable { uriHandler.openUri(FuseRelayCatalog.source(FuseRelayCatalog.C307_WIRING_SOURCE_ID)!!.uri) },
                            color = Accent,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            item {
                Text(
                    "دليل المالك يذكر ريليات ضمن بعض دوائر الفيوزات (مثل F12 وF15 وF25 وF133)، لكنه لا يقدم جدولاً مستقلاً لمواضع الريليات أو أرقامها. لا أستنتج موقعاً من صورة الريليه أو شكله.",
                    fontSize = 11.sp,
                    color = Muted
                )
            }
        } else {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("ابحث برقم الفيوز أو الدائرة") },
                    singleLine = true
                )
            }
            item {
                Text(
                    "${visibleFuses.size} سجلاً في إصدار الدليل المحدد • قد يحتوي الجدول خيارات لا توجد في سيارتك.",
                    fontSize = 11.sp,
                    color = Muted
                )
            }
            items(visibleFuses, key = { it.id }) { fuse -> FuseCard(fuse) }
        }

        item {
            val manualSource = FuseRelayCatalog.source(FuseRelayCatalog.FORD_C307_MANUAL_SOURCE_ID)!!
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(manualSource.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text(manualSource.scope, fontSize = 10.sp, color = Muted)
                    Text(manualSource.limitation, fontSize = 10.sp, color = Muted)
                    Text(
                        "فتح جدول Ford الرسمي",
                        Modifier.clickable { uriHandler.openUri(manualSource.uri) },
                        color = Accent,
                        fontSize = 11.sp
                    )
                    Text(
                        "لا تستبدل فيوزاً اعتماداً على هذا الجدول وحده؛ طابق مخطط غطاء علبة سيارتك أو دليلها بحسب السوق وتاريخ التصنيع.",
                        fontSize = 11.sp,
                        color = Accent
                    )
                }
            }
        }
    }
}

@Composable
private fun FuseCard(fuse: FuseSpecification) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${fuse.designation}  •  ${fuse.rating}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                if (fuse.isNotUsed) Text("غير مستخدم", fontSize = 10.sp, color = Muted)
                else Text("مرجع Ford — غير مثبت لسيارتك", fontSize = 9.sp, color = Accent)
            }
            Text(fuse.protectedCircuits, fontSize = 12.sp)
            fuse.condition?.let { Text("شرط/تجهيز مذكور في الجدول: $it", fontSize = 10.sp, color = Muted) }
            if (fuse.alternativeGroup != null) {
                Text("يوجد صف بديل أو تجهيز بديل لهذا الرقم؛ لا تجمع البدائل قبل التحقق من سيارتك.", fontSize = 10.sp, color = Accent)
            }
        }
    }
}
