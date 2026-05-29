package com.example.mysicedroid.Data

import com.example.mysicedroid.Model.Entities.InfoAlumno
import com.example.mysicedroid.Model.Entities.Login
import com.example.mysicedroid.SiceApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

interface SiceOffline {
    suspend fun insertLogin(login: Login)
    suspend fun getAccesoDB(noControl: String, password: String): Boolean?
    suspend fun deleteUsuarios()
    suspend fun insertInfoAlumno(infoAlumno: InfoAlumno)
    suspend fun getInfoAlumnoDB(): InfoAlumno?
    suspend fun deleteInfoAlumno()
    suspend fun insertCargaAcademica(carga: com.example.mysicedroid.Model.Entities.CargaAcademica)
    suspend fun getCargaAcademicaDB(): List<com.example.mysicedroid.Model.Entities.CargaAcademica>
    suspend fun deleteCargaAcademica()
    suspend fun insertCalificacionesFinales(califFin: com.example.mysicedroid.Model.Entities.CalificacionesFinales)
    suspend fun getCalificacionesFinalesDB(): List<com.example.mysicedroid.Model.Entities.CalificacionesFinales>
    suspend fun deleteCalificacionesFinales()

    suspend fun insertCalificacionesUnidad(califFin: com.example.mysicedroid.Model.Entities.CalificacionesUnidad)
    suspend fun getCalificacionesUnidadDB(): List<com.example.mysicedroid.Model.Entities.CalificacionesUnidad>
    suspend fun deleteCalificacionesUnidad()


}

class SiceOfflineRepository() : SiceOffline {
    override suspend fun insertLogin(login: Login){
        SiceApplication.getUserLoginDao().insertUserLogin(login)
    }

    override suspend fun getAccesoDB(noControl: String, password: String): Boolean?{
        return SiceApplication.getUserLoginDao().getAccessoDB(noControl, password)
    }

    override suspend fun deleteUsuarios(){
        SiceApplication.getUserLoginDao().deleteUsuarios()
    }

    override suspend fun insertInfoAlumno(infoAlumno: InfoAlumno){
        SiceApplication.getUserInfoDao().insertInfoAlumno(infoAlumno)
    }

    override suspend fun getInfoAlumnoDB(): InfoAlumno?{
        return SiceApplication.getUserInfoDao().getAccessoDB()
    }

    override suspend fun deleteInfoAlumno(){
        SiceApplication.getUserInfoDao().deleteInfoAlumno()
    }

    override suspend fun insertCargaAcademica(carga: com.example.mysicedroid.Model.Entities.CargaAcademica){
        SiceApplication.getCargaAcadDao().insertCargaAcademica(carga)
    }

    override suspend fun getCargaAcademicaDB(): List<com.example.mysicedroid.Model.Entities.CargaAcademica>{
        return SiceApplication.getCargaAcadDao().getCargaAcademicaDB()
    }

    override suspend fun deleteCargaAcademica(){
        SiceApplication.getCargaAcadDao().deleteCargaAcademica()
    }

    override suspend fun insertCalificacionesFinales(califFin: com.example.mysicedroid.Model.Entities.CalificacionesFinales){
        SiceApplication.getCalifFinalDao().insertCalificacionesFinales(califFin)
    }

    override suspend fun getCalificacionesFinalesDB(): List<com.example.mysicedroid.Model.Entities.CalificacionesFinales>{
        return SiceApplication.getCalifFinalDao().getCalificacionesFinalesDB()
    }

    override suspend fun deleteCalificacionesFinales(){
        SiceApplication.getCalifFinalDao().deleteCalificaionesFinales()
    }

    override suspend fun insertCalificacionesUnidad(califUni: com.example.mysicedroid.Model.Entities.CalificacionesUnidad){
        SiceApplication.getCalifUnidadDao().insertCalificacionesUnidad(califUni)
    }

    override suspend fun getCalificacionesUnidadDB(): List<com.example.mysicedroid.Model.Entities.CalificacionesUnidad>{
        return SiceApplication.getCalifUnidadDao().getCalificacionesUnidadDB()
    }

    override suspend fun deleteCalificacionesUnidad(){
        SiceApplication.getCalifUnidadDao().deleteCalificacionesUnidad()
    }
}

