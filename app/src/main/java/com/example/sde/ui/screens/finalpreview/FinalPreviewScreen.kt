package com.example.sde.ui.screens.finalpreview

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import com.example.sde.ui.components.StepScreen

@Composable
fun FinalPreviewScreen(onBack: () -> Unit, onHome: () -> Unit) {
    StepScreen(
        title = "المعاينة النهائية",
        icon = Icons.Default.CheckCircle,
        description = "معاينة البيانات بعد توزيعها داخل القالب قبل التنفيذ. الملف الأصلي لن يتغير أبدًا، وستُنشأ نسخة جديدة.",
        phaseNote = "المرحلة السادسة: التعبئة الفعلية وحفظ نسخة جديدة.",
        onBack = onBack,
        primaryLabel = "العودة إلى الرئيسية",
        onPrimary = onHome,
    )
}
