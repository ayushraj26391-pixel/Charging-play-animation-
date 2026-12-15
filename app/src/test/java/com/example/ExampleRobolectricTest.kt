package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AnimationCatalog
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Charging Play", appName)
    }

    @Test
    fun `catalog contains 100 unique animations`() {
        val presets = AnimationCatalog.presets
        assertEquals(100, presets.size)
        assertEquals(100, presets.map { it.id }.toSet().size)
    }
}
