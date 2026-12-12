package com.example

import com.example.data.StoryParts
import com.example.data.StoryCatalogExpanded
import org.junit.Assert.*
import org.junit.Test

class PartAccessTest {
    @Test fun boundary() {
        assertFalse(StoryParts.allowed(0, true))
        assertTrue(StoryParts.allowed(1, false))
        assertTrue(StoryParts.allowed(2, false))
        assertTrue(StoryParts.allowed(3, false))
        assertTrue(StoryParts.allowed(48, false))
        assertTrue(StoryParts.allowed(3, true))
    }

    @Test fun catalog() {
        val stories = StoryCatalogExpanded.allStories
        assertTrue(stories.isNotEmpty())
        assertEquals(stories.size, stories.distinctBy { it.id }.size)
        stories.forEach { original ->
            val story = StoryParts.expand(original)
            val before = original.chapters.flatMap { it.episodes }
            val parts = story.chapters.flatMap { it.episodes }
            assertTrue(story.id, parts.isNotEmpty())
            assertEquals(story.id, before.flatMap { it.paragraphsTelugu }, parts.flatMap { it.paragraphsTelugu })
            assertEquals(story.id, before.flatMap { it.paragraphsEnglish }, parts.flatMap { it.paragraphsEnglish })
            parts.forEachIndexed { i, ep ->
                assertEquals(story.id, i + 1, StoryParts.number(story, ep))
                assertTrue(ep.id, ep.paragraphsTelugu.any { it.isNotBlank() })
            }
            println("PARTS " + story.id + " " + parts.size)
        }
    }
}
