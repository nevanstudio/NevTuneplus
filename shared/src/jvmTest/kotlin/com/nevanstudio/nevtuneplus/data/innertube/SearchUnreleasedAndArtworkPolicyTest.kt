// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.data.innertube

import com.nevanstudio.nevtuneplus.data.model.ArtworkRequestPolicy
import com.nevanstudio.nevtuneplus.data.model.SearchResult
import com.nevanstudio.nevtuneplus.data.model.artworkAt
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchUnreleasedAndArtworkPolicyTest {

    @AfterTest
    fun resetPolicy() {
        ArtworkRequestPolicy.maxPixels = null
        ArtworkRequestPolicy.blockNetwork = false
    }

    private fun trackRowJson(videoId: String, title: String, videoType: String): String = """
        {
          "musicResponsiveListItemRenderer": {
            "playlistItemData": { "videoId": "$videoId" },
            "overlay": {
              "musicItemThumbnailOverlayRenderer": {
                "content": {
                  "musicPlayButtonRenderer": {
                    "playNavigationEndpoint": {
                      "watchEndpoint": {
                        "videoId": "$videoId",
                        "watchEndpointMusicSupportedConfigs": {
                          "watchEndpointMusicConfig": { "musicVideoType": "$videoType" }
                        }
                      }
                    }
                  }
                }
              }
            },
            "flexColumns": [
              { "musicResponsiveListItemFlexColumnRenderer": { "text": { "runs": [ { "text": "$title" } ] } } },
              { "musicResponsiveListItemFlexColumnRenderer": { "text": { "runs": [ { "text": "${if (videoType == "MUSIC_VIDEO_TYPE_ATV") "Song" else "Video"} • Artist Name" } ] } } }
            ]
          }
        }
    """.trimIndent()

    @Test
    fun searchAllIncludesOfficialAndUnreleasedTracks() {
        val response = Json.parseToJsonElement(
            """
            {
              "contents": {
                "tabbedSearchResultsRenderer": {
                  "tabs": [{
                    "tabRenderer": {
                      "content": {
                        "sectionListRenderer": {
                          "contents": [
                            { "musicShelfRenderer": { "contents": [
                              ${trackRowJson("vid_official", "Studio Single", "MUSIC_VIDEO_TYPE_ATV")},
                              ${trackRowJson("vid_unreleased", "Demo Session (Unreleased)", "MUSIC_VIDEO_TYPE_UGC")}
                            ] } }
                          ]
                        }
                      }
                    }
                  }]
                }
              }
            }
            """.trimIndent(),
        ).jsonObject

        val allTab = InnertubeParser.parseSearchPage(response, includeVideos = false, includeAllTracks = true)
            .rows.filterIsInstance<SearchResult.Track>()
        assertEquals(2, allTab.size)
        assertTrue(allTab.any { it.song.videoId == "vid_official" && !it.song.isVideo })
        assertTrue(allTab.any { it.song.videoId == "vid_unreleased" && it.song.isVideo })

        val songsOnly = InnertubeParser.parseSearchPage(response, includeVideos = false, includeAllTracks = false)
            .rows.filterIsInstance<SearchResult.Track>()
        assertEquals(listOf("vid_official"), songsOnly.map { it.song.videoId })
    }

    @Test
    fun artworkRequestPolicyCapsRequestedDimensions() {
        val url = "https://lh3.googleusercontent.com/sample=w544-h544-l90-rj"
        assertEquals("https://lh3.googleusercontent.com/sample=w1200-h1200-l90-rj", url.artworkAt(1200))

        ArtworkRequestPolicy.maxPixels = 320
        assertEquals("https://lh3.googleusercontent.com/sample=w320-h320-l90-rj", url.artworkAt(1200))
        assertEquals(
            "https://lh3.googleusercontent.com/sample=w1200-h1200-l90-rj",
            url.artworkAt(1200, respectPolicy = false),
        )
    }
}
