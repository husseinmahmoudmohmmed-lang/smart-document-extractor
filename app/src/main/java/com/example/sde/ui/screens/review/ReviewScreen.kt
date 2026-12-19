package com.example.sde.ui.screens.review

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import com.example.sde.ui.components.StepScreen

@Composable
fun ReviewScreen(onBack: () -> Unit, onNext: () -> Unit) {
    StepScreen(
        title = "مراجعة البيانات",
        icon = Icons.Default.Edit,
        description = "جدول قابل للتعديل يعرض السجلات المستخرجة ومصدر كل سجل، مع تمييز السجلات المكررة أو غير الواضحة.",
        phaseNote = "المرحلة الخامسة: التحرير وإضافة الأعمدة وحذفها وكشف التكرار.",
        onBack = onBack,
        primaryLabel = "متابعة إلى اختيار الصيغة",
        onPrimary = onNext,
    )
}
