package com.example.mysicedroid.NetWork

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST

interface LoginApiService {
    @Headers(
        "Content-Type: text/xml",
        "Accept-Charset: utf-8",
        "SOAPAction: http://tempuri.org/accesoLogin"
    )
    @POST("ws/wsalumnos.asmx")
    suspend fun accesoLogin(@Body requestBody: RequestBody): ResponseBody
    @GET("ws/wsalumnos.asmx")
    suspend fun obtenerCookie(): ResponseBody
}

interface InfoApiService {
    @Headers(
        "Content-Type: text/xml",
        "Accept-Charset: utf-8",
        "SOAPAction: http://tempuri.org/getAlumnoAcademico"
    )
    @POST("ws/wsalumnos.asmx")
    suspend fun infoAlumno(@Body requestBody: RequestBody): ResponseBody
}

interface CargaAcademicaApiService {
    @Headers(
        "Content-Type: text/xml",
        "Accept-Charset: utf-8",
        "SOAPAction: http://tempuri.org/getCargaAcademicaByAlumno"
    )
    @POST("/ws/wsalumnos.asmx")
    suspend fun cargaAcademica(@Body requestBody: RequestBody): ResponseBody
}

interface KardexApiService {
    @Headers(
        "Content-Type: text/xml",
        "Accept-Charset: utf-8",
        "SOAPAction: http://tempuri.org/getAllKardexConPromedioByAlumno"
    )
    @POST("ws/wsalumnos.asmx")
    suspend fun Kardex(@Body requestBody: RequestBody): ResponseBody
}

interface CalificacionesFinalesApiService {
    @Headers(
        "Content-Type: text/xml",
        "Accept-Charset: utf-8",
        "SOAPAction: http://tempuri.org/getAllCalifFinalByAlumnos"
    )
    @POST("ws/wsalumnos.asmx")
    suspend fun calificacionesFinales(@Body requestBody: RequestBody): ResponseBody
}

interface CalificacionesUnidadApiService {
    @Headers(
        "Content-Type: text/xml",
        "Accept-Charset: utf-8",
        "SOAPAction: http://tempuri.org/getCalifUnidadesByAlumno"
    )
    @POST("ws/wsalumnos.asmx")
    suspend fun calificacionesUnidad(@Body requestBody: RequestBody): ResponseBody
}