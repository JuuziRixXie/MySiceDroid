package com.example.mysicedroid.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mysicedroid.Model.Entities.CalificacionesFinales
import com.example.mysicedroid.Model.Entities.CalificacionesUnidad
import com.example.mysicedroid.Model.Entities.CargaAcademica
import com.example.mysicedroid.Model.Entities.InfoAlumno
import com.example.mysicedroid.Model.Entities.Login

@Dao
interface UserLoginDao {
    @Insert
    fun insertUserLogin(login: Login)

    @Query("SELECT EXISTS (SELECT 1 FROM Login WHERE noControl=:noControl AND password=:password)")
    fun getAccessoDB(noControl: String, password: String): Boolean?

    @Query("DELETE FROM Login")
    fun deleteUsuarios()
}

@Dao
interface UserInfoDao {
    @Insert
    fun insertInfoAlumno(infoAlumno: InfoAlumno)

    @Query("SELECT * FROM InfoAlumno")
    fun getAccessoDB(): InfoAlumno?

    @Query("DELETE FROM InfoAlumno")
    fun deleteInfoAlumno()
}

@Dao
interface CargaAcademicaDao {
    @Insert
    fun insertCargaAcademica(cargaAcademica: CargaAcademica)

    @Query("SELECT * FROM CargaAcademica")
    fun getCargaAcademicaDB(): List<CargaAcademica>

    @Query("DELETE FROM CargaAcademica")
    fun deleteCargaAcademica()
}

@Dao
interface CalificacionesFinalesDao {
    @Insert
    fun insertCalificacionesFinales(califFinal: CalificacionesFinales)

    @Query("SELECT * FROM CalificacionesFinales")
    fun getCalificacionesFinalesDB(): List<CalificacionesFinales>

    @Query("DELETE FROM CalificacionesFinales")
    fun deleteCalificaionesFinales()
}

@Dao
interface CalificacionesUnidadDao {
    @Insert
    fun insertCalificacionesUnidad(califUnidad: CalificacionesUnidad)

    @Query("SELECT * FROM CalificacionesUnidad")
    fun getCalificacionesUnidadDB(): List<CalificacionesUnidad>

    @Query("DELETE FROM CalificacionesUnidad")
    fun deleteCalificacionesUnidad()}
