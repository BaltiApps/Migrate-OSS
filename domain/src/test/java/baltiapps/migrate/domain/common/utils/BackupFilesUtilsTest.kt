package baltiapps.migrate.domain.common.utils

import baltiapps.migrate.domain.BACKUP_FILE_NAME_CALL_LOGS
import baltiapps.migrate.domain.BACKUP_FILE_NAME_CONTACTS
import baltiapps.migrate.domain.BACKUP_FILE_NAME_SMS
import baltiapps.migrate.domain.common.model.GenericFile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFilesUtilsTest {

    private fun file(p: String): GenericFile = object : GenericFile {
        override val path: String = p
    }

    // ---- constants sanity ----

    @Test
    fun backupFileNameConstants_haveExpectedValues() {
        assertTrue(BACKUP_FILE_NAME_CONTACTS == "contacts.db")
        assertTrue(BACKUP_FILE_NAME_CALL_LOGS == "call_logs.db")
        assertTrue(BACKUP_FILE_NAME_SMS == "sms.db")
    }

    // ---- GenericFile overload ----

    @Test
    fun genericFile_matchesContactsDb() {
        assertTrue(BackupFilesUtils.shouldImportFile(file("contacts.db")))
    }

    @Test
    fun genericFile_matchesCallLogsDb() {
        assertTrue(BackupFilesUtils.shouldImportFile(file("call_logs.db")))
    }

    @Test
    fun genericFile_matchesSmsDb() {
        assertTrue(BackupFilesUtils.shouldImportFile(file("sms.db")))
    }

    @Test
    fun genericFile_matchesNestedPath() {
        assertTrue(BackupFilesUtils.shouldImportFile(file("/storage/emulated/0/Migrate/backup1/sms.db")))
    }

    @Test
    fun genericFile_unrelatedNameIsRejected() {
        assertFalse(BackupFilesUtils.shouldImportFile(file("random.txt")))
    }

    @Test
    fun genericFile_doesNotMatchMpngExtension() {
        // Behavioral difference vs. String overload: locked in intentionally.
        assertFalse(BackupFilesUtils.shouldImportFile(file("/backup/photo.mpng")))
    }

    @Test
    fun genericFile_doesNotMatchJsonExtension() {
        assertFalse(BackupFilesUtils.shouldImportFile(file("/backup/meta.json")))
    }

    // ---- String overload ----

    @Test
    fun string_matchesBareDbNames() {
        assertTrue(BackupFilesUtils.shouldImportFile("contacts.db"))
        assertTrue(BackupFilesUtils.shouldImportFile("call_logs.db"))
        assertTrue(BackupFilesUtils.shouldImportFile("sms.db"))
    }

    @Test
    fun string_matchesFullPathsWithDirectories() {
        assertTrue(BackupFilesUtils.shouldImportFile("/storage/emulated/0/Migrate/backup1/contacts.db"))
        assertTrue(BackupFilesUtils.shouldImportFile("/storage/emulated/0/Migrate/backup1/call_logs.db"))
        assertTrue(BackupFilesUtils.shouldImportFile("/storage/emulated/0/Migrate/backup1/sms.db"))
    }

    @Test
    fun string_trailingSlashIsTrimmed() {
        assertTrue(BackupFilesUtils.shouldImportFile("/backup/contacts.db/"))
        assertTrue(BackupFilesUtils.shouldImportFile("/backup/sms.db///"))
    }

    @Test
    fun string_matchesMpngExtension() {
        assertTrue(BackupFilesUtils.shouldImportFile("photo.mpng"))
        assertTrue(BackupFilesUtils.shouldImportFile("/backup/mms/1234.mpng"))
    }

    @Test
    fun string_matchesJsonExtension() {
        assertTrue(BackupFilesUtils.shouldImportFile("meta.json"))
        assertTrue(BackupFilesUtils.shouldImportFile("/backup/mms/1234.json"))
    }

    @Test
    fun string_extensionMatchIsCaseSensitive() {
        // Finding: uppercase extensions are NOT matched. Documented, not "fixed".
        assertFalse(BackupFilesUtils.shouldImportFile("meta.JSON"))
        assertFalse(BackupFilesUtils.shouldImportFile("photo.MPNG"))
    }

    @Test
    fun string_dbNameMatchIsCaseSensitive() {
        assertFalse(BackupFilesUtils.shouldImportFile("Contacts.db"))
    }

    @Test
    fun string_unrelatedNamesAreRejected() {
        assertFalse(BackupFilesUtils.shouldImportFile("random.txt"))
        assertFalse(BackupFilesUtils.shouldImportFile("/backup/random.txt"))
        assertFalse(BackupFilesUtils.shouldImportFile(""))
        assertFalse(BackupFilesUtils.shouldImportFile("/"))
    }

    @Test
    fun string_dbNameAsDirectoryComponentDoesNotMatchChild() {
        assertFalse(BackupFilesUtils.shouldImportFile("/backup/contacts.db/other.txt"))
    }

    @Test
    fun string_nameMerelyContainingDbNameIsRejected() {
        assertFalse(BackupFilesUtils.shouldImportFile("old_contacts.db"))
        assertFalse(BackupFilesUtils.shouldImportFile("contacts.db.bak"))
    }
}
