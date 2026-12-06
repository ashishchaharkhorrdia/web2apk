package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [AppProjectEntity::class, BuildHistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "web2apk_database"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getDatabase(context).appDao()
                                dao.insertProject(
                                    AppProjectEntity(
                                        appName = "Shopify Store",
                                        packageName = "com.brand.shopifystore",
                                        url = "https://shopify.com",
                                        versionName = "1.0.0",
                                        versionCode = 1,
                                        primaryColorHex = "#96BF48",
                                        status = "BUILT",
                                        lastBuildTimestamp = System.currentTimeMillis() - 86400000L,
                                        artifactType = ".apk"
                                    )
                                )
                                dao.insertProject(
                                    AppProjectEntity(
                                        appName = "Tech News Blog",
                                        packageName = "com.blog.technews",
                                        url = "https://techcrunch.com",
                                        versionName = "1.2.0",
                                        versionCode = 2,
                                        primaryColorHex = "#14A800",
                                        status = "BUILT",
                                        lastBuildTimestamp = System.currentTimeMillis() - 3600000L,
                                        artifactType = ".aab"
                                    )
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
