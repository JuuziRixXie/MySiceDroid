package com.example.mysicedroid.Model.Entities

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Login")
data class Login @RequiresApi(Build.VERSION_CODES.O) constructor(
    @PrimaryKey val noControl: String,
    @ColumnInfo(name = "password")   val password: String
)

@Entity(tableName = "InfoAlumno")
data class InfoAlumno @RequiresApi(Build.VERSION_CODES.O) constructor(
    @PrimaryKey  val matricula: String,
    @ColumnInfo(name = "semActual") val semActual: String,
    @ColumnInfo(name = "especialidad") val especialidad: String,
    @ColumnInfo(name = "carrera") val carrera: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "cdtosAcumulados") var cdtosAcumulados: String,
    @ColumnInfo(name = "cdtosActuales") var cdtosActuales: String
)

@Entity(tableName = "CargaAcademica")
data class CargaAcademica @RequiresApi(Build.VERSION_CODES.O) constructor(
    @PrimaryKey val Grupo: String,
    @ColumnInfo(name = "Docente") val Docente: String,
    @ColumnInfo(name = "Sabado") val Sabado: String,
    @ColumnInfo(name = "Viernes") val Viernes: String,
    @ColumnInfo(name = "Jueves") val Jueves: String,
    @ColumnInfo(name = "Miercoles") val Miercoles: String,
    @ColumnInfo(name = "Martes") val Martes: String,
    @ColumnInfo(name = "Lunes") val Lunes: String,
    @ColumnInfo(name = "Materia") val Materia: String,
)

@Entity(tableName = "CalificacionesUnidad")
data class CalificacionesUnidad @RequiresApi(Build.VERSION_CODES.O) constructor(
    @PrimaryKey val Grupo: String,
    @ColumnInfo(name = "C13") val C13: String?,
    @ColumnInfo(name = "C12") val C12: String?,
    @ColumnInfo(name = "C11") val C11: String?,
    @ColumnInfo(name = "C10") val C10: String?,
    @ColumnInfo(name = "C9") val C9: String?,
    @ColumnInfo(name = "C8") val C8: String?,
    @ColumnInfo(name = "C7") val C7: String?,
    @ColumnInfo(name = "C6") val C6: String?,
    @ColumnInfo(name = "C5") val C5: String?,
    @ColumnInfo(name = "C4") val C4: String?,
    @ColumnInfo(name = "C3") val C3: String?,
    @ColumnInfo(name = "C2") val C2: String?,
    @ColumnInfo(name = "C1") val C1: String?,
    @ColumnInfo(name = "Materia") val Materia: String
)

@Entity(tableName = "CalificacionesFinales")
data class CalificacionesFinales @RequiresApi(Build.VERSION_CODES.O) constructor(
    @PrimaryKey val grupo: String,
    @ColumnInfo(name = "calif") val calif: String,
    @ColumnInfo(name = "acred") val acred: String,
    @ColumnInfo(name = "materia") val materia: String
)