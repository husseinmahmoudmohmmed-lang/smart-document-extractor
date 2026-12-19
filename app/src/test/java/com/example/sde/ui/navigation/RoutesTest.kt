package com.example.sde.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutesTest {

    @Test
    fun allRoutePathsAreUnique() {
        val paths = Route.all.map { it.path }
        assertEquals(paths.size, paths.toSet().size)
    }

    @Test
    fun everyRouteHasArabicTitle() {
        Route.all.forEach { route ->
            assertTrue("Empty title for ${route.path}", route.title.isNotBlank())
        }
    }

    @Test
    fun appDefinesHomeCameraAndEightStepScreens() {
        // الرئيسية + الكاميرا + 8 شاشات من المواصفات
        assertEquals(10, Route.all.size)
    }
}
