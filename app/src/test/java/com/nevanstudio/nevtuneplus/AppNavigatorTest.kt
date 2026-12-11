// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus

import com.nevanstudio.nevtuneplus.data.model.HomeShelf
import com.nevanstudio.nevtuneplus.ui.navigation.AppNavigator
import com.nevanstudio.nevtuneplus.ui.navigation.AppRoute
import com.nevanstudio.nevtuneplus.ui.navigation.SettingsSection
import com.nevanstudio.nevtuneplus.ui.navigation.isSettingsFlowRoute
import com.nevanstudio.nevtuneplus.ui.screens.settings.SettingsSearchCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * The app's one back stack, with a list standing in for the view model's
 * release pages.
 *
 * The cases are the ones the old per-page flags got wrong: a page opened from
 * a route has to come back to that route, and a route opened over a page has
 * to come back to that page, however deep the two are interleaved.
 */
class AppNavigatorTest {
    private val releases = mutableListOf<String>()
    private lateinit var navigator: AppNavigator

    @Before
    fun setUp() {
        navigator = AppNavigator(
            detailDepth = { releases.size },
            popDetail = {
                if (releases.isEmpty()) {
                    false
                } else {
                    releases.removeAt(releases.lastIndex)
                    navigator.onDetailStackShrunk(releases.size)
                    true
                }
            },
            clearDetails = {
                releases.clear()
                navigator.onDetailStackShrunk(0)
            },
        )
    }

    @Test
    fun backUnwindsAPlaylistOpenedFromSpotifyUnderSettings() {
        navigator.push(AppRoute.Settings)
        navigator.push(AppRoute.AccountScrobbling)
        navigator.push(AppRoute.Spotify)
        releases += "spotify:playlist"
        releases += "artist"
        assertNull(navigator.visibleEntry())

        assertTrue(navigator.pop())
        assertEquals(listOf("spotify:playlist"), releases)
        assertNull(navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertEquals(AppRoute.Spotify, navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertEquals(AppRoute.AccountScrobbling, navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertEquals(AppRoute.Settings, navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertNull(navigator.visibleRoute())
        assertFalse(navigator.pop())
    }

    @Test
    fun settingsOverAReleaseComesBackToIt() {
        releases += "album"
        navigator.push(AppRoute.Settings)
        assertEquals(AppRoute.Settings, navigator.visibleRoute())
        // Already on screen: a second tap on the account button stays put.
        navigator.push(AppRoute.Settings)
        assertEquals(1, navigator.entries.size)

        assertTrue(navigator.pop())
        assertNull(navigator.visibleRoute())
        assertEquals(listOf("album"), releases)
        assertTrue(navigator.pop())
        assertTrue(releases.isEmpty())
    }

    @Test
    fun aReleaseRemovedUnderARouteDoesNotHideTheNextOne() {
        releases += "playlist"
        navigator.push(AppRoute.History)
        // Deleted from under the route, not popped.
        releases.clear()
        navigator.onDetailStackShrunk(0)

        releases += "album"
        assertNull(navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertEquals(AppRoute.History, navigator.visibleRoute())
    }

    @Test
    fun pushAllStartsFromWhicheverRouteIsShowing() {
        navigator.push(AppRoute.Settings)
        navigator.pushAll(AppRoute.Settings, AppRoute.ListenTogether)
        assertEquals(listOf(AppRoute.Settings, AppRoute.ListenTogether), navigator.entries.map { it.route })
        navigator.pushAll(AppRoute.Settings, AppRoute.ListenTogether)
        assertEquals(2, navigator.entries.size)
    }

    @Test
    fun clearAndResetLeaveNothingBehind() {
        navigator.push(AppRoute.Spotify)
        releases += "spotify:playlist"
        navigator.clear()
        assertTrue(navigator.entries.isEmpty())
        assertTrue(releases.isEmpty())
        assertFalse(navigator.pop())

        releases += "album"
        navigator.reset(AppRoute.Settings, AppRoute.ListenTogether)
        assertTrue(releases.isEmpty())
        assertEquals(AppRoute.ListenTogether, navigator.visibleRoute())
    }

    @Test
    fun showAllIsARouteLikeAnyOther() {
        navigator.push(AppRoute.LibraryShowAll(HomeShelf("Playlists", emptyList())))
        assertTrue(navigator.visibleRoute() is AppRoute.LibraryShowAll)
        releases += "playlist"
        assertTrue(navigator.pop())
        assertTrue(navigator.visibleRoute() is AppRoute.LibraryShowAll)
    }

    @Test
    fun smartPlaylistsRouteReturnsToLibraryTab() {
        navigator.push(AppRoute.SmartPlaylists)
        assertEquals(AppRoute.SmartPlaylists, navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertNull(navigator.visibleRoute())
    }

    @Test
    fun scenarioA_audioQualityToSubSettingPreservesEntryIdOnBack() {
        navigator.push(AppRoute.Settings)
        navigator.push(AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY))
        val audioQualityEntry = navigator.visibleEntry()!!
        navigator.push(AppRoute.Sources)
        assertEquals(AppRoute.Sources, navigator.visibleRoute())
        assertTrue(navigator.entries.last().id > audioQualityEntry.id)

        assertTrue(navigator.pop())
        assertEquals(AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY), navigator.visibleRoute())
        assertEquals(audioQualityEntry.id, navigator.visibleEntry()?.id)
    }

    @Test
    fun scenarioB_searchEqualizerPushesAndReturnsToSameSettingsEntry() {
        navigator.push(AppRoute.Settings)
        val settingsEntry = navigator.visibleEntry()!!

        val results = SettingsSearchCatalog.filter("equalizer")
        assertTrue(results.any { it.route == AppRoute.Equalizer })
        navigator.push(results.first { it.route == AppRoute.Equalizer }.route)
        assertEquals(AppRoute.Equalizer, navigator.visibleRoute())

        assertTrue(navigator.pop())
        assertEquals(AppRoute.Settings, navigator.visibleRoute())
        assertEquals(settingsEntry.id, navigator.visibleEntry()?.id)
    }

    @Test
    fun scenarioC_settingsAdvancedDiagnosticsUnwindsStepByStep() {
        navigator.push(AppRoute.Settings)
        val settingsId = navigator.visibleEntry()!!.id
        navigator.push(AppRoute.SettingsAdvanced)
        val advancedId = navigator.visibleEntry()!!.id
        navigator.push(AppRoute.SettingsDetail(SettingsSection.DIAGNOSTICS))
        val diagnosticsId = navigator.visibleEntry()!!.id

        assertTrue(advancedId > settingsId)
        assertTrue(diagnosticsId > advancedId)

        assertTrue(navigator.pop())
        assertEquals(AppRoute.SettingsAdvanced, navigator.visibleRoute())
        assertEquals(advancedId, navigator.visibleEntry()?.id)

        assertTrue(navigator.pop())
        assertEquals(AppRoute.Settings, navigator.visibleRoute())
        assertEquals(settingsId, navigator.visibleEntry()?.id)
    }

    @Test
    fun scenarioDE_exportedStateSurvivesRecreationAndProcessDeathWithIdsIntact() {
        navigator.push(AppRoute.Settings)
        navigator.push(AppRoute.SettingsAdvanced)
        navigator.push(AppRoute.SettingsDetail(SettingsSection.APPEARANCE))
        val saved = navigator.exportState()
        val originalEntries = navigator.entries.toList()

        val recreated = AppNavigator(
            detailDepth = { 0 },
            popDetail = { false },
            clearDetails = {},
        )
        recreated.restoreStateIfEmpty(saved)

        assertEquals(originalEntries, recreated.entries)
        assertTrue(recreated.pop())
        assertEquals(AppRoute.SettingsAdvanced, recreated.visibleRoute())
        assertTrue(recreated.pop())
        assertEquals(AppRoute.Settings, recreated.visibleRoute())
    }

    @Test
    fun scenarioF_enteringSettingDirectlyFromOutsideReturnsToOriginatorNotSettings() {
        releases += "album"
        navigator.push(AppRoute.ListenTogether)
        assertEquals(AppRoute.ListenTogether, navigator.visibleRoute())

        assertTrue(navigator.pop())
        assertNull(navigator.visibleRoute())
        assertEquals(listOf("album"), releases)
    }

    @Test
    fun allSearchCatalogDestinationsBelongToSettingsFlow() {
        assertTrue(SettingsSearchCatalog.allItems.isNotEmpty())
        assertTrue(SettingsSearchCatalog.allItems.all { it.route.isSettingsFlowRoute() })
    }

    @Test
    fun releaseOverSettingsFlowRouteAndBackPreservesUnderlyingRouteEntryId() {
        navigator.push(AppRoute.Settings)
        navigator.push(AppRoute.AccountScrobbling)
        navigator.push(AppRoute.Spotify)
        val spotifyId = navigator.visibleEntry()!!.id

        releases += "spotify:playlist:123"
        assertNull(navigator.visibleRoute())

        assertTrue(navigator.pop())
        assertEquals(AppRoute.Spotify, navigator.visibleRoute())
        assertEquals(spotifyId, navigator.visibleEntry()?.id)
    }

    @Test
    fun advancedDetailChainOverOpenReleaseUnwindsBackToRelease() {
        releases += "album:xyz"
        navigator.push(AppRoute.Settings)
        navigator.push(AppRoute.SettingsAdvanced)
        navigator.push(AppRoute.SettingsDetail(SettingsSection.EXPERIMENTAL))
        assertEquals(AppRoute.SettingsDetail(SettingsSection.EXPERIMENTAL), navigator.visibleRoute())

        assertTrue(navigator.pop())
        assertEquals(AppRoute.SettingsAdvanced, navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertEquals(AppRoute.Settings, navigator.visibleRoute())
        assertTrue(navigator.pop())
        assertNull(navigator.visibleRoute())
        assertEquals(listOf("album:xyz"), releases)
    }
}
