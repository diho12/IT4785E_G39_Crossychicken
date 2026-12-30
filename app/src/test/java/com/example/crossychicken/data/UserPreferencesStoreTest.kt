package com.example.crossychicken.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UserPreferencesStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun highScoreStore_LowerScoreSubmitted_RecordKept() = runTest {
        val store = HighScoreStore(createDataStore())
        assertEquals(0, store.best.first())

        store.submit(10)
        store.submit(4)

        assertEquals(10, store.best.first())
    }

    @Test
    fun soundSettingsStore_SoundTurnedOff_SettingSaved() = runTest {
        val store = SoundSettingsStore(createDataStore())
        assertTrue(store.enabled.first())

        store.setEnabled(false)

        assertFalse(store.enabled.first())
    }

    @Test
    fun chickenSkinStore_EnoughCoins_SkinBoughtAndSelected() = runTest {
        val dataStore = createDataStore()
        val coins = CoinStore(dataStore)
        val skins = ChickenSkinStore(dataStore)
        coins.add(ChickenSkin.COCOA.price + 5)

        assertTrue(skins.buy(ChickenSkin.COCOA))

        assertEquals(5, coins.total.first())
        assertEquals(setOf(ChickenSkin.CLASSIC, ChickenSkin.COCOA), skins.owned.first())
        assertEquals(ChickenSkin.COCOA, skins.selected.first())
    }

    @Test
    fun chickenSkinStore_OneCoinShort_NothingBought() = runTest {
        val dataStore = createDataStore()
        val coins = CoinStore(dataStore)
        val skins = ChickenSkinStore(dataStore)
        coins.add(ChickenSkin.GOLDEN.price - 1)

        assertFalse(skins.buy(ChickenSkin.GOLDEN))

        assertEquals(ChickenSkin.GOLDEN.price - 1, coins.total.first())
        assertEquals(setOf(ChickenSkin.CLASSIC), skins.owned.first())
    }

    @Test
    fun chickenSkinStore_BoughtTwice_PaidOnce() = runTest {
        val dataStore = createDataStore()
        val coins = CoinStore(dataStore)
        val skins = ChickenSkinStore(dataStore)
        coins.add(ChickenSkin.COCOA.price * 2)

        assertTrue(skins.buy(ChickenSkin.COCOA))
        assertFalse(skins.buy(ChickenSkin.COCOA))

        assertEquals(ChickenSkin.COCOA.price, coins.total.first())
    }

    @Test
    fun chickenSkinStore_LockedSkinSaved_ClassicUsed() = runTest {
        // chosen in a version where every chicken was free
        val dataStore = createDataStore()
        dataStore.edit { it[stringPreferencesKey("chicken_skin")] = ChickenSkin.GOLDEN.id }

        assertEquals(ChickenSkin.CLASSIC, ChickenSkinStore(dataStore).selected.first())
    }

    @Test
    fun chickenSkinStore_UnknownSkinSaved_ClassicUsed() = runTest {
        val dataStore = createDataStore()
        dataStore.edit { it[stringPreferencesKey("chicken_skin")] = "removed_skin" }

        assertEquals(ChickenSkin.CLASSIC, ChickenSkinStore(dataStore).selected.first())
    }

    @Test
    fun coinStore_CoinsAdded_TotalSaved() = runTest {
        val store = CoinStore(createDataStore())
        assertEquals(0, store.total.first())

        store.add(1)
        store.add(2)

        assertEquals(3, store.total.first())
    }

    @Test
    fun soundSettingsStore_MusicTurnedOff_OnlyMusicSaved() = runTest {
        val store = SoundSettingsStore(createDataStore())
        assertTrue(store.musicEnabled.first())

        store.setMusicEnabled(false)

        assertFalse(store.musicEnabled.first())
        assertTrue(store.enabled.first())
    }

    @Test
    fun gameMapStore_MapSelected_ChoiceSaved() = runTest {
        val store = GameMapStore(createDataStore())
        assertEquals(GameMap.MEADOW, store.selected.first())

        store.select(GameMap.SNOW)

        assertEquals(GameMap.SNOW, store.selected.first())
    }

    private fun TestScope.createDataStore(): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(folder.root, "test.preferences_pb")
        }
}
