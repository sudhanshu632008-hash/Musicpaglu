package com.sudhanshu.musicpaglu

import com.sudhanshu.musicpaglu.data.stats.Backup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the backup files are called: under "Dial", with the files of the old name still the app's. */
class BackupNamesTest {

    @Test
    fun aBackupMadeByHandIsNamedForDial() {
        assertEquals("Dial-backup-2026-12-02.json", Backup.manualName("2026-12-02"))
        assertTrue(Backup.suggestedName().startsWith("Dial-backup-"))
        assertTrue(Backup.suggestedName().endsWith(".json"))
    }

    @Test
    fun anAutomaticBackupIsNamedForDial() {
        assertEquals("Dial-auto-backup-", Backup.AUTO_PREFIX)
        assertEquals("2026-12-02-0930", Backup.autoStamp("Dial-auto-backup-2026-12-02-0930.json"))
    }

    @Test
    fun anAutomaticBackupOfTheOldNameIsStillOneOfTheApps() {
        assertEquals("2026-11-30-2215", Backup.autoStamp("bitchord-auto-backup-2026-11-30-2215.json"))
    }

    @Test
    fun otherFilesInTheFolderAreNotAutomaticBackups() {
        assertNull(Backup.autoStamp("Dial-backup-2026-12-02.json"))
        assertNull(Backup.autoStamp("bitchord-backup-2026-12-02.json"))
        assertNull(Backup.autoStamp("Dial-auto-backup-2026-12-02-0930.txt"))
        assertNull(Backup.autoStamp("notes.json"))
    }

    @Test
    fun oldAndNewNamesSortTogetherByWhenTheyWereMade() {
        val names = listOf(
            "bitchord-auto-backup-2026-12-01-0800.json",
            "Dial-auto-backup-2026-12-02-0800.json",
            "bitchord-auto-backup-2026-11-30-0800.json",
            "Dial-auto-backup-2026-12-03-0800.json",
        )
        val newestFirst = names.sortedByDescending { Backup.autoStamp(it) }
        assertEquals(
            listOf(
                "Dial-auto-backup-2026-12-03-0800.json",
                "Dial-auto-backup-2026-12-02-0800.json",
                "bitchord-auto-backup-2026-12-01-0800.json",
                "bitchord-auto-backup-2026-11-30-0800.json",
            ),
            newestFirst,
        )
    }
}
