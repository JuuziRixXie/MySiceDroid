package com.example.mysicedroid.Data

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.mysicedroid.Model.Models.EnvelopeAllKardex
import com.example.mysicedroid.Model.Models.Kardex
import com.example.mysicedroid.Model.Models.Promedio
import com.example.mysicedroid.Model.Models.UserInfo
import com.example.mysicedroid.Model.Models.UserLogin
import com.example.mysicedroid.NetWork.CalificacionesFinalesApiService
import com.example.mysicedroid.NetWork.CalificacionesUnidadApiService
import com.example.mysicedroid.NetWork.CargaAcademicaApiService
import com.example.mysicedroid.NetWork.InfoApiService
import com.example.mysicedroid.NetWork.KardexApiService
import com.example.mysicedroid.NetWork.LoginApiService
import com.google.gson.Gson
import okhttp3.RequestBody.Companion.toRequestBody
import org.simpleframework.xml.core.Persister
import java.io.IOException

interface SiceOnline {
    suspend fun getAccesoLogin(noControl: String, password: String): Boolean

    suspend fun getCargaAcademica(): String

    suspend fun getCalificacionesUnidad(): String

    suspend fun getCalificacionesFinales(): String

    suspend fun getInfoAlumno(): UserInfo

    suspend fun getKardex(): Kardex
}

class NetworkSiceRepository(private val loginApiService: LoginApiService,
                            private val cargaAcademicaApiService: CargaAcademicaApiService,
                            private val infoApiService: InfoApiService,
                            private val calificacionesUnidadApiService: CalificacionesUnidadApiService,
                            private val calificacionesFinalesApiService: CalificacionesFinalesApiService,
                            private val kardexApiService: KardexApiService
) : SiceOnline {
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getAccesoLogin(noControl: String, password: String): Boolean{
        val peticion = """
            <soap:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
              <soap:Body>
                <accesoLogin xmlns="http://tempuri.org/">
                  <strMatricula>${noControl}</strMatricula>
                  <strContrasenia>${password}</strContrasenia>
                  <tipoUsuario>ALUMNO</tipoUsuario>
                </accesoLogin>
              </soap:Body>
            </soap:Envelope>
            """.trimIndent()
        val requestBody=peticion.toRequestBody()
        loginApiService.obtenerCookie()
        try {
            var json=loginApiService.accesoLogin(requestBody).string().split("{","}")
            if(json.size>1){
                val userLogin = Gson().fromJson("{"+json[1]+"}", UserLogin::class.java)
                if(userLogin.acceso){

                    return true
                }else{
                    return false
                }
            } else {
                return false
            }
        }catch (e: IOException){
            return false
        }
    }

    override suspend fun getCargaAcademica(): String {
        val peticion = """
            <soap:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
              <soap:Body>
                <getCargaAcademicaByAlumno xmlns="http://tempuri.org/" />
              </soap:Body>
            </soap:Envelope>
            """.trimIndent()
        val requestBody=peticion.toRequestBody()
        try {
            var json=cargaAcademicaApiService.cargaAcademica(requestBody).string().split("[","]")
            if(json.size>1){
                return "["+json[1]+"]"
            } else {
                return ""
            }
        }catch (e: IOException){
            return ""
        }
    }

    override suspend fun getCalificacionesUnidad(): String {
        val peticion = """
            <?xml version="1.0" encoding="utf-8"?>
                <soap:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                    <soap:Body>
                        <getCalifUnidadesByAlumno xmlns="http://tempuri.org/" />
                    </soap:Body>
                </soap:Envelope>
            """.trimIndent()
        val requestBody=peticion.toRequestBody()
        try {
            var json=calificacionesUnidadApiService.calificacionesUnidad(requestBody).string().split("[","]")
            if(json.size>1){
                return "["+json[1]+"]"
            } else {
                return ""
            }
        }catch (e: IOException){
            return ""
        }
    }

    override suspend fun getCalificacionesFinales(): String {
        val peticion = """
            <?xml version="1.0" encoding="utf-8"?>
                <soap:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                    <soap:Body>
                        <getAllCalifFinalByAlumnos xmlns="http://tempuri.org/">
                            <bytModEducativo>1</bytModEducativo>
                        </getAllCalifFinalByAlumnos>
                    </soap:Body>
                </soap:Envelope>
            """.trimIndent()
        val requestBody=peticion.toRequestBody()
        try {
            var json=calificacionesFinalesApiService.calificacionesFinales(requestBody).string().split("[","]")
            if(json.size>1){
                return "["+json[1]+"]"
            } else {
                return ""
            }
        }catch (e: IOException){
            return ""
        }
    }

    override suspend fun getKardex(): Kardex {
        val peticion = """
            <?xml version="1.0" encoding="utf-8"?>
                <soap:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                  <soap:Body>
                    <getAllKardexConPromedioByAlumno xmlns="http://tempuri.org/">
                      <aluLineamiento>1</aluLineamiento>
                    </getAllKardexConPromedioByAlumno>
                  </soap:Body>
                </soap:Envelope>
            """.trimIndent()
        val requestBody=peticion.toRequestBody()
        try {
            var xmlString=kardexApiService.Kardex(requestBody).string()
            val serializer = Persister()
            val envelope: EnvelopeAllKardex = serializer.read(EnvelopeAllKardex::class.java, xmlString)
            val result = envelope.body?.getAllKardexConPromedioByAlumnoResponse?.getAllKardexConPromedioByAlumnoResult
            val JSONdeserializado = Gson().fromJson(result, Kardex::class.java)
            return JSONdeserializado
        }catch (e: IOException){
            return Kardex(emptyList(), Promedio(0.0,0,0,0,0,0.0))
        }
    }

    override suspend fun getInfoAlumno(): UserInfo {
        val peticion = """
            <?xml version="1.0" encoding="utf-8"?>
               <soap:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                 <soap:Body>
                     <getAlumnoAcademico xmlns="http://tempuri.org/" />
                 </soap:Body>
               </soap:Envelope>
            """.trimIndent()
        val requestBody=peticion.toRequestBody()
        try {
            var json=infoApiService.infoAlumno(requestBody).string().split("{","}")
            if(json.size>1){
                val userInfo = Gson().fromJson("{"+json[1]+"}", UserInfo::class.java)
                return userInfo
            } else {
                return UserInfo(0,"SICEMOVIL", "SISTEMAS", "SIN NOMBRE", "S00000000",0,0)
            }
        }catch (e: IOException){
            return return UserInfo(0,"SICEMOVIL", "SISTEMAS", "SIN NOMBRE", "S00000000",0,0)
        }
    }
}
