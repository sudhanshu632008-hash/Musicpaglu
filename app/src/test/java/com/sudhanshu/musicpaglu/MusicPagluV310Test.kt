package com.sudhanshu.musicpaglu

import com.sudhanshu.musicpaglu.data.model.Song
import com.sudhanshu.musicpaglu.data.settings.AppSettings
import com.sudhanshu.musicpaglu.data.settings.AppStyle
import com.sudhanshu.musicpaglu.data.settings.MiniPlayerShape
import com.sudhanshu.musicpaglu.data.settings.ProgressBarStyle
import com.sudhanshu.musicpaglu.data.settings.QuickTheme
import com.sudhanshu.musicpaglu.data.settings.QuickThemes
import com.sudhanshu.musicpaglu.data.settings.ThemeMode
import com.sudhanshu.musicpaglu.download.DownloadStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MusicPagluV310Test {

    private val song = Song(
        videoId = "test_01",
        title = "Kun Faya Kun",
        artist = "A. R. Rahman",
        thumbnailUrl = "https://example.com/thumb.jpg",
        fromAutoplay = false,
        albumName = "Rockstar",
    )

    @Test
    fun obsidianRippleBetaPresetIsUniqueAndRecognised() {
        val v = QuickThemes.values(QuickTheme.OBSIDIAN)
        assertEquals(ThemeMode.DARK, v.themeMode)
        assertEquals(AppStyle.GLASS, v.appStyle)
        assertEquals(ProgressBarStyle.WAVE, v.progressBar)
        assertEquals(MiniPlayerShape.SQUARED, v.miniPlayerShape)
        assertEquals(QuickTheme.OBSIDIAN, QuickThemes.matching(v))
    }

    @Test
    fun downloadFolderStructuresFormatExpectedSubpaths() {
        assertNull(DownloadStore.foldersForStructure(song, AppSettings.DownloadFolderStructure.SINGLE_FOLDER))
        assertEquals("A. R. Rahman", DownloadStore.foldersForStructure(song, AppSettings.DownloadFolderStructure.BY_ARTIST))
        assertEquals("Rockstar", DownloadStore.foldersForStructure(song, AppSettings.DownloadFolderStructure.BY_ALBUM))
        assertEquals(
            "A. R. Rahman/Rockstar/Kun Faya Kun",
            DownloadStore.foldersForStructure(song, AppSettings.DownloadFolderStructure.ARTIST_ALBUM_TITLE),
        )
    }

    @Test
    fun downloadFolderPathSanitizerStripsStorageAndMusicPrefixes() {
        assertEquals("MusicPaglu", AppSettings.sanitizeDownloadFolderPath("Music/MusicPaglu"))
        assertEquals("", AppSettings.sanitizeDownloadFolderPath("Music"))
        assertEquals("Hindi/Lossless", AppSettings.sanitizeDownloadFolderPath("/storage/emulated/0/Music/Hindi/Lossless/"))
    }
}
