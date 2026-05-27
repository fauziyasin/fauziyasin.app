package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [ContactMessage::class, PortfolioProject::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactMessageDao(): ContactMessageDao
    abstract fun portfolioProjectDao(): PortfolioProjectDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fauziyasin_portfolio_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialProjects(database.portfolioProjectDao())
                }
            }
        }

        suspend fun populateInitialProjects(projectDao: PortfolioProjectDao) {
            val initialProjects = listOf(
                PortfolioProject(
                    title = "fauziyasin.app",
                    description = "Personal web portal with a modern, high-speed layout, integrated CV parser, customized markdown journal, and highly optimized server-side rendering with reactive layouts.",
                    tags = "Kotlin SDK, Next.js, React, TailwindCSS, Vercel, Node.js",
                    projectUrl = "https://fauziyasin.app",
                    stars = 42,
                    dateString = "Jan 2026",
                    category = "Web"
                ),
                PortfolioProject(
                    title = "EcoTrack Mobile",
                    description = "A native mobile application that estimates your carbon footprint in real-time by analyzing background travel patterns and energy consumption securely using localized database caches.",
                    tags = "Jetpack Compose, Kotlin, Room Database, Flow, WorkManager",
                    projectUrl = "https://github.com/fauziyasin/ecotrack",
                    stars = 128,
                    dateString = "Nov 2025",
                    category = "Mobile"
                ),
                PortfolioProject(
                    title = "Sentinel Cryptographic Ledger",
                    description = "An offline-first personal financial ledger designed to lock sensitive transactions locally using SQLCipher Room encryption and secure face/fingerprint biometric triggers.",
                    tags = "Android Cryptography, BiometricPrompt, Room, Material3",
                    projectUrl = "https://github.com/fauziyasin/sentinel-ledger",
                    stars = 85,
                    dateString = "Aug 2025",
                    category = "Mobile"
                ),
                PortfolioProject(
                    title = "WaveSynth Engine",
                    description = "An interactive visualizer and synthesizer that generates sine, square, and sawtooth waves dynamically, rendering them on a high-refresh canvas block with real-time feedback.",
                    tags = "Jetpack Compose Canvas, Kotlin Coroutines, OpenSL ES, SoundPool",
                    projectUrl = "https://github.com/fauziyasin/wavesynth",
                    stars = 64,
                    dateString = "May 2025",
                    category = "AI / Systems"
                )
            )
            projectDao.insertProjects(initialProjects)
        }
    }
}
