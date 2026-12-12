package com.example.data

import com.example.model.Story
import com.example.model.StoryEpisode

object StoryParts {
    fun number(story: Story, episode: StoryEpisode): Int =
        story.chapters.flatMap { it.episodes }.indexOfFirst { it.id == episode.id } + 1

    // Restore the two-part preview and Play Billing together when subscriptions resume.
    const val subscriptionsEnabled = false

    fun allowed(part: Int, premium: Boolean) =
        part > 0 && (!subscriptionsEnabled || part <= 2 || premium)

    fun expand(story: Story): Story {
        val total = story.chapters.sumOf { it.episodes.size }
        if (total >= 3 || story.id.startsWith("courtyard_")) return story
        return story.copy(chapters = story.chapters.map { chapter ->
            val parts = chapter.episodes.flatMap { episode ->
                val te = episode.paragraphsTelugu
                val en = episode.paragraphsEnglish
                val count = minOf(if (total == 1) 4 else 2, te.size, if (en.isEmpty()) te.size else en.size)
                if (count < 2 || !episode.audioUrl.isNullOrBlank()) return@flatMap listOf(episode)
                fun slice(rows: List<String>, i: Int) =
                    rows.subList(i * rows.size / count, (i + 1) * rows.size / count)
                List(count) { i ->
                    episode.copy(
                        id = if (i == 0) episode.id else episode.id + "_part_" + (i + 1),
                        titleTelugu = episode.titleTelugu + " · భాగం " + (i + 1),
                        titleEnglish = if (episode.titleEnglish.isBlank()) "" else episode.titleEnglish + " · Part " + (i + 1),
                        paragraphsTelugu = slice(te, i), paragraphsEnglish = slice(en, i),
                        moralTelugu = if (i == count - 1) episode.moralTelugu else "",
                        moralEnglish = if (i == count - 1) episode.moralEnglish else "",
                        estimatedMinutes = maxOf(1, (episode.estimatedMinutes + count - 1) / count)
                    )
                }
            }
            chapter.copy(episodes = parts.mapIndexed { index, e -> e.copy(episodeNumber = index + 1) })
        })
    }
}
