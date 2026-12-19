package com.example.sde.core.extraction

/**
 * الحقول التي يمكن للمستخدم طلبها، مع الكلمات التي يفهمها التطبيق لكل حقل.
 * RAW_TEXT: النص كاملًا كما قرأه OCR، ويُستخدم عندما يطلب المستخدم "اقرأ كل النص" أو لا يفهم التطبيق الأمر.
 */
enum class FieldType(val label: String, val keywords: List<String>) {
    NAME("الاسم", listOf("الاسم", "اسم", "الأسماء", "name")),
    NATIONAL_ID("الرقم القومي", listOf("الرقم القومي", "الرقم القومى", "القومي", "national id")),
    PHONE("رقم الهاتف", listOf("رقم الهاتف", "الهاتف", "الموبايل", "التليفون", "تليفون", "هاتف", "موبايل", "phone")),
    ADDRESS("العنوان", listOf("العنوان", "عنوان", "السكن", "address")),
    DATE("التاريخ", listOf("التاريخ", "تاريخ", "date")),
    AMOUNT("المبلغ", listOf("المبلغ", "مبلغ", "الإجمالي", "اجمالي", "القيمة", "amount", "total")),
    NOTES("ملاحظات", listOf("ملاحظات", "ملاحظة", "notes")),
    RAW_TEXT("النص كاملًا", emptyList()),
}
