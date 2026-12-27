package br.com.esconderijo.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PactoEntity::class,
        CheckInEntity::class,
        RecaidaEntity::class,
        EmergenciaEntity::class,
        MissaoDiaEntity::class,
        DevocionalLidoEntity::class,
        GuardiaoEntity::class,
        ConfiguracaoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EsconderijoDatabase : RoomDatabase() {
    abstract fun pactoDao(): PactoDao
    abstract fun checkInDao(): CheckInDao
    abstract fun recaidaDao(): RecaidaDao
    abstract fun emergenciaDao(): EmergenciaDao
    abstract fun missaoDao(): MissaoDao
    abstract fun devocionalDao(): DevocionalDao
    abstract fun guardiaoDao(): GuardiaoDao
    abstract fun configuracaoDao(): ConfiguracaoDao

    companion object {
        @Volatile
        private var INSTANCE: EsconderijoDatabase? = null

        fun getInstance(context: Context): EsconderijoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EsconderijoDatabase::class.java,
                    "esconderijo.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
