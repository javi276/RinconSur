package com.rinconsur.app.repository.remote

import com.rinconsur.app.repository.models.Registro
import com.rinconsur.app.repository.models.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Microservicio propio (Spring Boot). La URL base ya termina en /api/,
 * por eso los paths van sin barra inicial.
 * OJO: los paths ("registros", "users") deben coincidir con los @RequestMapping del backend.
 */
interface MicroservicioApiService {
    @GET("registros")
    suspend fun getRegistros(): List<Registro>

    @POST("registros")
    suspend fun crearRegistro(@Body registro: Registro): Registro

    @PUT("registros/{id}")
    suspend fun actualizarRegistro(@Path("id") id: Int, @Body registro: Registro): Registro

    @DELETE("registros/{id}")
    suspend fun eliminarRegistro(@Path("id") id: Int): Response<Unit>

    @GET("users")
    suspend fun getUsers(): List<User>

    @POST("users")
    suspend fun crearUser(@Body user: User): User
}
