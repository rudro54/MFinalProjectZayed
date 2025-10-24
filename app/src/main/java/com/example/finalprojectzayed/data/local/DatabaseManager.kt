package com.example.finalprojectzayed.data.local

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.finalprojectzayed.data.local.AppDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages a single application-wide instance of [AppDatabase] and allows recreation
 * if the underlying database becomes closed or corrupted at runtime.
 */
@Singleton
class DatabaseManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val TAG = "DatabaseManager"

    @Volatile
    private var instance: AppDatabase? = null

    private fun buildDatabase(): AppDatabase {
        // Use the expected database file name "easy_tim_db" so tools/inspectors looking
        // for that name will find the app's Room database.
        return Room.databaseBuilder(context, AppDatabase::class.java, "easy_tim_db")
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    Log.d(TAG, "Room database created (easy_tim_db). Tables should be initialized.")
                    dumpTables(db)

                    // Insert a demo user so sign-in works for testing without needing
                    // external data. Email: demo@local, Name: Demo User
                    try {
                        db.execSQL("INSERT INTO users (name, email, lastSyncedAt) VALUES ('Demo User', 'demo@local', 0)")
                        Log.d(TAG, "Inserted demo user into users table (demo@local)")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to insert demo user: ${e.message}", e)
                    }
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    Log.d(TAG, "Room database opened (easy_tim_db).")
                    dumpTables(db)
                }

                private fun dumpTables(db: SupportSQLiteDatabase) {
                    try {
                        val cursor = db.query("SELECT name, type FROM sqlite_master WHERE type IN ('table','view') ORDER BY name")
                        cursor.use {
                            val names = mutableListOf<String>()
                            while (it.moveToNext()) {
                                val name = it.getString(0)
                                val type = try { it.getString(1) } catch (_: Exception) { "table" }
                                names.add("$name ($type)")
                            }
                            Log.d(TAG, "Database objects: ${names.joinToString(", ")}")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to query sqlite_master: ${e.message}", e)
                    }
                }
            })
            .build()
    }

    fun getDatabase(): AppDatabase {
        // double-checked locking for lazy init
        val current = instance
        if (current != null) return current
        synchronized(this) {
            val again = instance
            if (again != null) return again
            val created = buildDatabase()
            instance = created
            return created
        }
    }

    /**
     * Attempts to recreate the Room database. Closes the old instance if present
     * and creates a new instance for future calls to [getDatabase].
     */
    fun recreateDatabase() {
        synchronized(this) {
            try {
                instance?.close()
            } catch (_: Exception) {
                // ignore
            }
            instance = buildDatabase()
        }
    }
}
