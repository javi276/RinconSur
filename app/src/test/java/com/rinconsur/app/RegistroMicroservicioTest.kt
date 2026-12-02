package com.rinconsur.app

import com.rinconsur.app.repository.models.Registro
import com.rinconsur.app.repository.models.User
import com.rinconsur.app.repository.remote.MicroservicioApiService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class RegistroMicroservicioTest {

    private class FakeMicroservicioService : MicroservicioApiService {
        val registros = mutableListOf<Registro>()

        override suspend fun getRegistros(): List<Registro> = registros
        override suspend fun crearRegistro(registro: Registro): Registro {
            val guardado = registro.copy(id = registros.size + 1)
            registros.add(guardado)
            return guardado
        }
        override suspend fun actualizarRegistro(id: Int, registro: Registro): Registro = registro
        override suspend fun eliminarRegistro(id: Int): Response<Unit> {
            registros.removeAll { it.id == id }
            return Response.success(Unit)
        }
        override suspend fun getUsers(): List<User> = emptyList()
        override suspend fun crearUser(user: User): User = user
    }

    @Test
    fun crearYEliminarRegistro_enMicroservicio_funcionaCorrectamente() = runTest {
        val microservicio = FakeMicroservicioService()
        val registroEntrada = Registro(
            accesoEntradaId = 1,
            sexo = "Femenino",
            acompanado = false,
            rangoEtario = "26-35",
            checkIn = "2026-11-28 13:30",
            encargado = "Karla",
            tienda = "Rincón Sur Central",
            turno = "Mañana"
        )

        val creado = microservicio.crearRegistro(registroEntrada)
        assertEquals(1, microservicio.getRegistros().size)
        assertEquals("Karla", creado.encargado)

        microservicio.eliminarRegistro(creado.id)
        assertEquals(0, microservicio.getRegistros().size)
    }
}
