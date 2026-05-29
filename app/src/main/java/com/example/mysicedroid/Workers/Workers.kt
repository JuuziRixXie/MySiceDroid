package com.example.mysicedroid.Workers

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.mysicedroid.Model.Entities.CalificacionesFinales
import com.example.mysicedroid.Model.Entities.CalificacionesUnidad
import com.example.mysicedroid.Model.Entities.CargaAcademica
import com.example.mysicedroid.Model.Entities.InfoAlumno
import com.example.mysicedroid.Model.Entities.Login
import com.example.mysicedroid.SiceApplication
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date

class WorkerRequestLogin(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params){
    private val workManager = WorkManager.getInstance(ctx)
    var siceRepository = (ctx.applicationContext as SiceApplication).container.siceRepository

    override suspend fun doWork(): Result {
        var noControl=inputData.getString("noControl")
        var password=inputData.getString("password")
        if(!noControl.isNullOrEmpty() && !password.isNullOrEmpty()){
            val acceso=siceRepository.getAccesoLogin(noControl,password)
            if(acceso){
                val infoAlumno=siceRepository.getInfoAlumno()
                var outputData = workDataOf(
                    "noControl" to noControl,
                    "password" to password,
                    "semActual" to infoAlumno.semActual.toString(),
                    "especialidad" to infoAlumno.especialidad,
                    "carrera" to infoAlumno.carrera,
                    "nombre" to infoAlumno.nombre,
                    "matricula" to infoAlumno.matricula,
                    "cdtosAcumulados" to infoAlumno.cdtosAcumulados.toString(),
                    "cdtosActuales" to infoAlumno.cdtosActuales.toString(),
                    "Fecha" to Fecha()
                )
                return Result.success(outputData)
            }else{
                return Result.failure()
            }
        }
        return Result.failure()
    }

    fun Fecha(): String{
        val fecha = Date()
        val formato = SimpleDateFormat("dd/MM/yyyy hh:mm a")
        return formato.format(fecha)
    }
}


class WorkerLoginDB(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params) {
    var siceRepositoryOffline = (ctx.applicationContext as SiceApplication).container.siceRepositoryOffline

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result {
        var noControl=inputData.getString("noControl")
        var password=inputData.getString("password")
        var semActual = inputData.getString("semActual")
        var especialidad = inputData.getString("especialidad")
        var carrera = inputData.getString("carrera")
        var nombre = inputData.getString("nombre")
        var matricula = inputData.getString("matricula")
        var cdtosAcumulados = inputData.getString("cdtosAcumulados")
        var cdtosActuales = inputData.getString("cdtosActuales")
        if(!noControl.isNullOrEmpty() &&
            !password.isNullOrEmpty() &&
            !semActual.isNullOrEmpty() &&
            !especialidad.isNullOrEmpty() &&
            !carrera.isNullOrEmpty() &&
            !nombre.isNullOrEmpty() &&
            !matricula.isNullOrEmpty() &&
            !cdtosAcumulados.isNullOrEmpty() &&
            !cdtosActuales.isNullOrEmpty()){

            siceRepositoryOffline.insertLogin(Login(noControl,password))
            siceRepositoryOffline.insertInfoAlumno(InfoAlumno(matricula,semActual,especialidad,carrera,nombre,cdtosAcumulados,cdtosActuales))
            return Result.success()
        }
        return  Result.failure()
    }
}


class WorkerRequestCarga(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params){
    var siceRepository = (ctx.applicationContext as SiceApplication).container.siceRepository
    override suspend fun doWork(): Result {
        val cargaStr=siceRepository.getCargaAcademica()

        if(cargaStr.isNotBlank()){
            var outputData = workDataOf(
                "cargaStr" to cargaStr,
                "Fecha" to Fecha()
            )
            return Result.success(outputData)
        }else{
            return Result.failure()
        }
        return Result.failure()
    }

    fun Fecha(): String{
        val fecha = Date()
        val formato = SimpleDateFormat("dd/MM/yyyy hh:mm a")
        return formato.format(fecha)
    }
}

class WorkerCargaDB(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params) {
    var siceRepositoryOffline = (ctx.applicationContext as SiceApplication).container.siceRepositoryOffline

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result {
        var cargaStr=inputData.getString("cargaStr")
        if(!cargaStr.isNullOrEmpty()){
            val listType = object : TypeToken<List<CargaAcademica>>() {}.type
            val cargaAcademicaLista: List<CargaAcademica> = Gson().fromJson(cargaStr, listType)
            if(cargaAcademicaLista!=null && cargaAcademicaLista.isNotEmpty()){
                for (elementoLista in cargaAcademicaLista) {
                    val carga=com.example.mysicedroid.Model.Entities.CargaAcademica(elementoLista.Grupo,elementoLista.Docente,elementoLista.Sabado,elementoLista.Viernes,elementoLista.Jueves,elementoLista.Miercoles,elementoLista.Martes,elementoLista.Lunes,elementoLista.Materia)
                    siceRepositoryOffline.insertCargaAcademica(carga)
                }
                return Result.success()
            }
        }
        return Result.failure()
    }
}


class WorkerRequestFinales(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params){
    var siceRepository = (ctx.applicationContext as SiceApplication).container.siceRepository
    override suspend fun doWork(): Result {
        val califFinalStr=siceRepository.getCalificacionesFinales()
        if(califFinalStr.isNotBlank()){
            var outputData = workDataOf(
                "califFinalStr" to califFinalStr,
                "Fecha" to Fecha()
            )
            return Result.success(outputData)
        }else{
            return Result.failure()
        }
        return Result.failure()
    }

    fun Fecha(): String{
        val fecha = Date()
        val formato = SimpleDateFormat("dd/MM/yyyy hh:mm a")
        return formato.format(fecha)
    }

}

class WorkerFinalesDB(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params) {
    var siceRepositoryOffline = (ctx.applicationContext as SiceApplication).container.siceRepositoryOffline

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result {
        var califFinalStr=inputData.getString("califFinalStr")
        if(!califFinalStr.isNullOrEmpty()){
            val listType = object : TypeToken<List<CalificacionesFinales>>() {}.type
            val calificacionesFinalLista: List<CalificacionesFinales> = Gson().fromJson(califFinalStr, listType)
            if(calificacionesFinalLista!=null && calificacionesFinalLista.isNotEmpty()){
                for (elementoLista in calificacionesFinalLista) {
                    val califFinal=com.example.mysicedroid.Model.Entities.CalificacionesFinales(elementoLista.grupo,elementoLista.calif.toString(),elementoLista.acred,elementoLista.materia)
                    siceRepositoryOffline.insertCalificacionesFinales(califFinal)
                }
                return Result.success()
            }
        }
        return Result.failure()
    }
}


class WorkerRequestUnidad(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params){
    var siceRepository = (ctx.applicationContext as SiceApplication).container.siceRepository
    override suspend fun doWork(): Result {
        val unidadStr=siceRepository.getCalificacionesUnidad()
        if(unidadStr.isNotBlank()){
            Log.e("Hola",unidadStr)
            var outputData = workDataOf(
                "unidadStr" to unidadStr,
                "Fecha" to Fecha()
            )
            return Result.success(outputData)
        }else{
            return Result.failure()
        }
        return Result.failure()
    }
}

fun Fecha(): String{
    val fecha = Date()
    val formato = SimpleDateFormat("dd/MM/yyyy hh:mm a")
    return formato.format(fecha)
}

class WorkerUnidadDB(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params) {
    var siceRepositoryOffline = (ctx.applicationContext as SiceApplication).container.siceRepositoryOffline

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result {
        var unidadStr=inputData.getString("unidadStrGet")
        Log.e("workUnidad","unidadStr")
        if(!unidadStr.isNullOrEmpty()){
            val listType = object : TypeToken<List<CalificacionesUnidad>>() {}.type
            val califUnidadLista: List<CalificacionesUnidad> = Gson().fromJson(unidadStr, listType)
            if(califUnidadLista!=null && califUnidadLista.isNotEmpty()){
                for (elementoLista in califUnidadLista) {
                    val califUnidad=com.example.mysicedroid.Model.Entities.CalificacionesUnidad(elementoLista.Grupo,elementoLista.C13,
                        elementoLista.C12,elementoLista.C11,elementoLista.C10,elementoLista.C9,elementoLista.C8,
                        elementoLista.C7,elementoLista.C6,elementoLista.C5,elementoLista.C4,elementoLista.C3,
                        elementoLista.C2,elementoLista.C1,elementoLista.Materia)
                    siceRepositoryOffline.insertCalificacionesUnidad(califUnidad)
                }
                return Result.success()
            }
        }
        return Result.failure()
    }
}