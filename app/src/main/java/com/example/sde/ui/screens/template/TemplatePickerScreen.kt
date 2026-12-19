package com.example.sde.ui.screens.template

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.runtime.Composable
import com.example.sde.ui.components.StepScreen

@Composable
fun TemplatePickerScreen(onBack: () -> Unit, onNext: () -> Unit) {
    StepScreen(
        title = "اختيار القالب",
        icon = Icons.Default.TableChart,
        description = "اختر ملف القالب الذي تريد تعبئته (Excel أو Word أو PDF)، ثم اختر الملفات المصدرية التي تحتوي على البيانات.",
        phaseNote = "المرحلة السادسة: تحليل القوالب وتحديد الجداول وخلايا الإدراج.",
        onBack = onBack,
        primaryLabel = "متابعة إلى ربط الحقول",
        onPrimary = onNext,
    )
}
