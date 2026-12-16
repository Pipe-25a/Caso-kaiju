package com.datacore.kaijuapp

import com.datacore.kaijuapp.data.remote.PokeApi
import com.datacore.kaijuapp.data.remote.PokemonDto
import com.datacore.kaijuapp.data.remote.SpritesDto
import com.datacore.kaijuapp.repository.PokemonRepository
import com.datacore.kaijuapp.viewmodel.KaijuEasterEggViewModel
import com.google.gson.JsonParseException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import retrofit2.HttpException

private class FakePokeApi : PokeApi {
    var falla: Throwable? = null
    val pedidos = mutableListOf<Int>()
    override suspend fun obtenerPokemon(id: Int): PokemonDto {
        falla?.let { throw it }
        pedidos += id
        return PokemonDto(id, "kaiju", SpritesDto(null, null), emptyList())
    }
}

class KaijuRadarTest {
    @get:Rule val main = MainDispatcherRule()

    private val api = FakePokeApi()
    private val vm = KaijuEasterEggViewModel(PokemonRepository(api))

    @Test fun repositorioPideSoloKaijus() = runTest {
        PokemonRepository(api).obtenerKaijuAleatorio()
        assertTrue(api.pedidos.single() in listOf(248, 383, 382, 306, 884, 635))
    }

    @Test fun invocarMuestraElKaijuYSePuedeCerrar() {
        vm.invocarKaiju()
        assertEquals("kaiju", vm.estado.value.pokemon?.name)
        assertFalse(vm.estado.value.cargando)
        vm.cerrar()
        assertFalse(vm.estado.value.visible)
    }

    @Test fun sieteClicsAbrenElDialogo() {
        repeat(6) { vm.onEasterEggClick() }
        assertFalse(vm.estado.value.visible)
        vm.onEasterEggClick()
        assertTrue(vm.estado.value.visible)
        vm.onEasterEggClick() // con el diálogo abierto se ignora
        assertEquals(1, api.pedidos.size)
    }

    private fun errorCon(falla: Throwable): String? {
        api.falla = falla
        vm.invocarKaiju()
        return vm.estado.value.error
    }

    @Test fun errorHttp() {
        assertEquals("El servidor respondió con error 500.", errorCon(HttpException(error<PokemonDto>(500))))
    }

    @Test fun errorSinRed() {
        assertTrue(errorCon(IOException())!!.startsWith("No pude conectar"))
    }

    @Test fun errorDeFormato() {
        assertEquals("La respuesta no tiene el formato esperado.", errorCon(JsonParseException("x")))
    }
}
