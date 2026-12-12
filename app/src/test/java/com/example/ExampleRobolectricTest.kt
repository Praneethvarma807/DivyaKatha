package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Divya Kathalu", appName)
  }

  @Test
  fun bundledTeluguNarrationCoversEveryPart() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val catalog = com.example.data.StoryCatalogExpanded.allStories
    catalog.map(com.example.data.StoryParts::expand).forEach { story ->
      story.chapters.flatMap { it.episodes }.forEachIndexed { index, _ ->
        val name = "te_${story.id}_${index + 1}"
        val id = context.resources.getIdentifier(name, "raw", context.packageName)
        org.junit.Assert.assertTrue("Missing $name", id != 0)
        context.resources.openRawResource(id).use { stream ->
          org.junit.Assert.assertTrue("Empty $name", stream.read() >= 0)
        }
      }
    }
  }
}
