package com.bukuwarung.app.util

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.bukuwarung.app.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Backup format: raw SQLite .bwdb file
class BackupManager(private val context: Context, private val db: AppDatabase) {

    suspend fun exportTo(destUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching<Unit> {
            db.close()
            val dbFile = context.getDatabasePath(AppDatabase.DB_NAME)
            context.contentResolver.openOutputStream(destUri)?.use { out ->
                dbFile.inputStream().use { it.copyTo(out) }
            } ?: error("Tidak bisa membuka tujuan file")
        }
    }

    /**
     * Read adminPasswordHash from a backup file WITHOUT importing it.
     * Returns null if file unreadable or store table doesn't exist.
     */
    suspend fun readPasswordHashFromBackup(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "backup_verify.bwdb")
        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                tempFile.outputStream().use { input.copyTo(it) }
            } ?: return@withContext null

            val sqliteDb = SQLiteDatabase.openDatabase(
                tempFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY
            )
            val cursor = sqliteDb.rawQuery(
                "SELECT adminPasswordHash FROM store WHERE id = 1 LIMIT 1", null
            )
            val hash = if (cursor.moveToFirst()) cursor.getString(0) else null
            cursor.close()
            sqliteDb.close()
            hash
        } catch (e: Exception) {
            null
        } finally {
            tempFile.delete()
        }
    }

    /**
     * Import backup after password has been verified externally.
     */
    suspend fun importFrom(sourceUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching<Unit> {
            db.close()
            val dbFile = context.getDatabasePath(AppDatabase.DB_NAME)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dbFile.outputStream().use { input.copyTo(it) }
            } ?: error("Tidak bisa membaca file backup")
        }
    }

    /**
     * Verify password then import. Returns error with message if password wrong.
     */
    suspend fun importWithPasswordVerification(sourceUri: Uri, password: String): Result<Unit> {
        val storedHash = readPasswordHashFromBackup(sourceUri)
            ?: return Result.failure(Exception("File backup tidak valid atau tidak terbaca"))
        val enteredHash = hashPassword(password)
        if (enteredHash != storedHash) {
            return Result.failure(Exception("Password salah. Impor dibatalkan."))
        }
        return importFrom(sourceUri)
    }
}
