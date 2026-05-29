package com.example.mysicedroid.Data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mysicedroid.Model.Entities.CalificacionesFinales
import com.example.mysicedroid.Model.Entities.CalificacionesUnidad
import com.example.mysicedroid.Model.Entities.CargaAcademica
import com.example.mysicedroid.Model.Entities.InfoAlumno
import com.example.mysicedroid.Model.Entities.Login

@Database(entities = [Login::class, InfoAlumno::class, CargaAcademica::class,
    CalificacionesFinales::class, CalificacionesUnidad::class], version = 1)
abstract class SiceDB : RoomDatabase() {
    abstract fun UserLoginDao(): UserLoginDao
    abstract fun UserInfoDao(): UserInfoDao
    abstract fun CargaAcademicaDao(): CargaAcademicaDao
    abstract fun CalificacionesFinalesDao(): CalificacionesFinalesDao
    abstract fun CalificacionesUnidadDao(): CalificacionesUnidadDao
}