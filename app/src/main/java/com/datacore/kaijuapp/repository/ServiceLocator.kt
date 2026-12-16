package com.datacore.kaijuapp.repository

import android.content.Context
import com.datacore.kaijuapp.data.local.KaijuDatabase

object ServiceLocator {
    lateinit var inventarioRepository: InventarioRepository
    lateinit var movimientoRepository: MovimientoRepository

    fun inicializar(context: Context) {
        val db = KaijuDatabase.getInstance(context)
        inventarioRepository = InventarioRepository(db.productoDao()).apply { inicializar() }
        movimientoRepository = MovimientoRepository(db.movimientoDao()).apply { inicializar() }
    }
}
