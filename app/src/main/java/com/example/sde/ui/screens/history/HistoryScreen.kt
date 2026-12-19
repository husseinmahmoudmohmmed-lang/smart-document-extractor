package com.example.sde.ui.screens.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import com.example.sde.ui.components.StepScreen

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    StepScreen(
        title = "سجل العمليات",
        icon = Icons.Default.History,
        description = "ستظهر هنا العمليات السابقة مع إمكانية فتح الملفات الناتجة أو حذفها.",
        phaseNote = "المرحلة السابعة: حفظ سجل العمليات واستكمال المعالجة السابقة.",
        onBack = onBack,
    )
}
