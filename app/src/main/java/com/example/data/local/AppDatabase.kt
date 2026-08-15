package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.BoostDao
import com.example.data.local.dao.PubgConfigDao
import com.example.data.local.entity.BoostRecord
import com.example.data.local.entity.PubgConfigPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [BoostRecord::class, PubgConfigPreset::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun boostDao(): BoostDao
    abstract fun pubgConfigDao(): PubgConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pubg_booster.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).pubgConfigDao().insertAll(
                                listOf(
                                    PubgConfigPreset(
                                        presetName = "90 FPS Extreme Smooth (Tournament)",
                                        gameVersion = "Global",
                                        resolution = "720p (HD)",
                                        graphics = "Smooth",
                                        fpsTarget = "90 FPS",
                                        antiAliasing = "Close",
                                        style = "Colorful",
                                        shadows = false,
                                        vulkanGpu = true,
                                        zeroLagMode = true,
                                        potatoGraphics = false,
                                        soundQuality = "Ultra"
                                    ),
                                    PubgConfigPreset(
                                        presetName = "120 FPS Ultra Max (Flagship)",
                                        gameVersion = "Global",
                                        resolution = "1080p (FHD)",
                                        graphics = "Smooth",
                                        fpsTarget = "120 FPS Extreme",
                                        antiAliasing = "Close",
                                        style = "Classic",
                                        shadows = false,
                                        vulkanGpu = true,
                                        zeroLagMode = true,
                                        potatoGraphics = false,
                                        soundQuality = "Ultra"
                                    ),
                                    PubgConfigPreset(
                                        presetName = "Potato Low-End Fix (No Lag)",
                                        gameVersion = "Global",
                                        resolution = "540p (qHD)",
                                        graphics = "Smooth",
                                        fpsTarget = "60 FPS",
                                        antiAliasing = "Close",
                                        style = "Soft",
                                        shadows = false,
                                        vulkanGpu = false,
                                        zeroLagMode = true,
                                        potatoGraphics = true,
                                        soundQuality = "High"
                                    ),
                                    PubgConfigPreset(
                                        presetName = "HDR High Quality + 60 FPS",
                                        gameVersion = "Global",
                                        resolution = "1080p (FHD)",
                                        graphics = "HDR",
                                        fpsTarget = "60 FPS",
                                        antiAliasing = "2X",
                                        style = "Realistic",
                                        shadows = true,
                                        vulkanGpu = true,
                                        zeroLagMode = false,
                                        potatoGraphics = false,
                                        soundQuality = "Ultra"
                                    ),
                                    PubgConfigPreset(
                                        presetName = "BGMI / India Extreme 90 FPS",
                                        gameVersion = "BGMI",
                                        resolution = "720p (HD)",
                                        graphics = "Smooth",
                                        fpsTarget = "90 FPS",
                                        antiAliasing = "Close",
                                        style = "Colorful",
                                        shadows = false,
                                        vulkanGpu = true,
                                        zeroLagMode = true,
                                        potatoGraphics = false,
                                        soundQuality = "Ultra"
                                    )
                                )
                            )
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
