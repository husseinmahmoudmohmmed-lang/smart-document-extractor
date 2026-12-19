package com.example.sde

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * اختبار دخاني للتأكد من أن بيئة الاختبار الوحدي تعمل.
 * ستُضاف اختبارات حقيقية للمنطق مع كل مرحلة.
 */
class ProjectSmokeTest {
    @Test
    fun testRunnerIsWorking() {
        assertEquals(4, 2 + 2)
    }
}
