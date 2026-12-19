package com.example.sde.ui.screens.mapping

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.runtime.Composable
import com.example.sde.ui.components.StepScreen

@Composable
fun FieldMappingScreen(onBack: () -> Unit, onNext: () -> Unit) {
    StepScreen(
        title = "ربط الحقول",
        icon = Icons.Default.Link,
        description = "اربط كل حقل مستخرج بالعمود أو الخانة المناسبة في القالب. يقترح التطبيق المطابقة، ويمكنك تعديلها بنفسك.",
        phaseNote = "المرحلة السادسة: المطابقة الذكية مع إمكانية التعديل اليدوي.",
        onBack = onBack,
        primaryLabel = "متابعة إلى المعاينة النهائية",
        onPrimary = onNext,
    )
}
