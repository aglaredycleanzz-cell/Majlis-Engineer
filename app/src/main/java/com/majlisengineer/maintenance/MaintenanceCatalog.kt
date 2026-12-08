package com.majlisengineer

data class ServiceRecord(val date: String, val title: String, val mileage: String, val note: String)

val maintenanceTasks = listOf(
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

