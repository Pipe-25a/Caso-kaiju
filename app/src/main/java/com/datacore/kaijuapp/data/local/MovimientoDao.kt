package com.datacore.kaijuapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Query("SELECT * FROM movimientos ORDER BY timestamp DESC")
    fun listarTodos(): Flow<List<MovimientoEntity>>

    @Query("SELECT * FROM movimientos WHERE id = :id")
    suspend fun buscarPorId(id: String): MovimientoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(movimiento: MovimientoEntity)

    @Query("UPDATE productos SET stockActual = :nuevoStock WHERE codigo = :codigo")
    suspend fun actualizarStock(codigo: String, nuevoStock: Int)

    @Transaction
    suspend fun registrarYActualizarStock(movimiento: MovimientoEntity, codigo: String, nuevoStock: Int) {
        insertar(movimiento)
        actualizarStock(codigo, nuevoStock)
    }
}
