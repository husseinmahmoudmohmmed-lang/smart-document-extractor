package com.example.sde.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sde.ui.screens.camera.CameraScreen
import com.example.sde.ui.screens.export.ExportFormatScreen
import com.example.sde.ui.screens.extraction.ExtractionScreen
import com.example.sde.ui.screens.finalpreview.FinalPreviewScreen
import com.example.sde.ui.screens.history.HistoryScreen
import com.example.sde.ui.screens.home.HomeScreen
import com.example.sde.ui.screens.mapping.FieldMappingScreen
import com.example.sde.ui.screens.preview.FilePreviewScreen
import com.example.sde.ui.screens.review.ReviewScreen
import com.example.sde.ui.screens.template.TemplatePickerScreen

/**
 * مخطط التنقل:
 *  - إنشاء ملف جديد: الرئيسية ← (الملفات أو الكاميرا) ← المعاينة ← الاستخراج ← المراجعة ← الصيغة
 *  - تعبئة قالب:    الرئيسية ← القالب ← ربط الحقول ← المعاينة النهائية
 */
@Composable
fun AppNavHost() {
    val nav = rememberNavController()

    fun go(route: Route) = nav.navigate(route.path)
    fun backToHome() {
        nav.popBackStack(Route.Home.path, inclusive = false)
    }

    NavHost(navController = nav, startDestination = Route.Home.path) {
        composable(Route.Home.path) {
            HomeScreen(
                onNewFileExtraction = { go(Route.FilePreview) },
                onTemplateExtraction = { go(Route.TemplatePicker) },
                onHistory = { go(Route.History) },
                onCamera = { go(Route.Camera) },
                onImported = { go(Route.FilePreview) },
            )
        }

        composable(Route.Camera.path) {
            CameraScreen(
                onBack = { nav.popBackStack() },
                onDone = {
                    // بعد الحفظ نذهب إلى المعاينة، ونزيل شاشة الكاميرا من المسار
                    nav.navigate(Route.FilePreview.path) {
                        popUpTo(Route.Home.path)
                    }
                },
            )
        }

        composable(Route.FilePreview.path) {
            FilePreviewScreen(
                onBack = { nav.popBackStack() },
                onNext = { go(Route.Extraction) },
            )
        }
        composable(Route.Extraction.path) {
            ExtractionScreen(
                onBack = { nav.popBackStack() },
                onNext = { go(Route.Review) },
            )
        }
        composable(Route.Review.path) {
            ReviewScreen(
                onBack = { nav.popBackStack() },
                onNext = { go(Route.ExportFormat) },
            )
        }
        composable(Route.ExportFormat.path) {
            ExportFormatScreen(onBack = { nav.popBackStack() })
        }

        composable(Route.TemplatePicker.path) {
            TemplatePickerScreen(
                onBack = { nav.popBackStack() },
                onNext = { go(Route.FieldMapping) },
            )
        }
        composable(Route.FieldMapping.path) {
            FieldMappingScreen(
                onBack = { nav.popBackStack() },
                onNext = { go(Route.FinalPreview) },
            )
        }
        composable(Route.FinalPreview.path) {
            FinalPreviewScreen(
                onBack = { nav.popBackStack() },
                onHome = { backToHome() },
            )
        }

        composable(Route.History.path) {
            HistoryScreen(onBack = { nav.popBackStack() })
        }
    }
}
