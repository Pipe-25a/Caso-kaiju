package com.datacore.kaijuapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE movimientos ADD COLUMN timestamp INTEGER NOT NULL DEFAULT 0")
        db.execSQL("DROP TABLE IF EXISTS usuarios")
    }
}

@Database(
    entities = [ProductoEntity::class, MovimientoEntity::class],
    version = 2,
    exportSchema = true
)
abstract class KaijuDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductoDao

    abstract fun movimientoDao(): MovimientoDao

    companion object {
        @Volatile
        private var INSTANCIA: KaijuDatabase? = null

        fun getInstance(context: Context): KaijuDatabase =
            INSTANCIA ?: synchronized(this) {
                INSTANCIA ?: Room.databaseBuilder(
                    context.applicationContext,
                    KaijuDatabase::class.java,
                    "kaiju.db"
                )
                .addMigrations(MIGRATION_1_2)
                .build().also { INSTANCIA = it }
            }
    }
}
