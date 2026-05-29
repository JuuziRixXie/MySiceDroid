package com.example.mysicedroid.Data

import android.content.Context
import com.example.mysicedroid.NetWork.CalificacionesFinalesApiService
import com.example.mysicedroid.NetWork.CalificacionesUnidadApiService
import com.example.mysicedroid.NetWork.CargaAcademicaApiService
import com.example.mysicedroid.NetWork.InfoApiService
import com.example.mysicedroid.NetWork.KardexApiService
import com.example.mysicedroid.NetWork.LoginApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.simplexml.SimpleXmlConverterFactory

interface AppContainer {
    val siceRepository: SiceOnline
    val siceRepositoryOffline: SiceOffline
    val workerRepository: SiceWorker
}

class DefaultAppContainer(ctx: Context) : AppContainer {
    private val baseUrl = "https://sicenet.surguanajuato.tecnm.mx/"

    private val cliente = OkHttpClient.Builder().addInterceptor(CookiesInterceptor()).build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(SimpleXmlConverterFactory.create())
        .baseUrl(baseUrl)
        .client(cliente)
        .build()

    private val retrofitServiceLogin: LoginApiService by lazy {
        retrofit.create(LoginApiService::class.java)
    }

    private val retrofitServiceCarga: CargaAcademicaApiService by lazy {
        retrofit.create(CargaAcademicaApiService::class.java)
    }

    private val retrofitServiceInfo: InfoApiService by lazy {
        retrofit.create(InfoApiService::class.java)
    }

    private val retrofitServiceCalUnidad: CalificacionesUnidadApiService by lazy {
        retrofit.create(CalificacionesUnidadApiService::class.java)
    }

    private val retrofitServiceCalFinales: CalificacionesFinalesApiService by lazy {
        retrofit.create(CalificacionesFinalesApiService::class.java)
    }

    private val retrofitServiceKardex: KardexApiService by lazy {
        retrofit.create(KardexApiService::class.java)
    }

    override val siceRepository: SiceOnline by lazy {
        NetworkSiceRepository(retrofitServiceLogin, retrofitServiceCarga, retrofitServiceInfo, retrofitServiceCalUnidad, retrofitServiceCalFinales, retrofitServiceKardex)
    }

    override val siceRepositoryOffline: SiceOffline by lazy {
        SiceOfflineRepository()
    }

    override val workerRepository = WorkerManagement(ctx)
}

class CookiesInterceptor : Interceptor {

    // Variable para almacenar las cookies de manera persistente
    private val cookieStore = mutableMapOf<String, String>()

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()

        // Agregar las cookies al encabezado de la solicitud
        val cookiesHeader = StringBuilder()
        for ((name, value) in cookieStore) {
            if (cookiesHeader.isNotEmpty()) {
                cookiesHeader.append("; ")
            }
            cookiesHeader.append("$name=$value")
        }

        if (cookiesHeader.isNotEmpty()) {
            request = request.newBuilder()
                .header("Cookie", cookiesHeader.toString())
                .build()
        }

        val response = chain.proceed(request)

        // Almacenar las cookies de la respuesta para futuras solicitudes
        val receivedCookies = response.headers("Set-Cookie")
        for (cookie in receivedCookies) {
            val parts = cookie.split(";")[0].split("=")
            if (parts.size == 2) {
                val name = parts[0]
                val value = parts[1]
                cookieStore[name] = value
            }
        }

        return response
    }
}
