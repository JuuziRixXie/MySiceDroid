package com.example.mysicedroid.Model.Models

import org.simpleframework.xml.Element
import org.simpleframework.xml.Namespace
import org.simpleframework.xml.NamespaceList
import org.simpleframework.xml.Root


data class UserLogin(
    val acceso: Boolean,
    val estatus: String,
    val contrasenia: String,
    val matricula: String
)
data class UserInfo(
    val semActual: Int,
    val especialidad: String,
    val carrera: String,
    val nombre: String,
    val matricula: String,
    var cdtosAcumulados:Int,
    var cdtosActuales:Int
)
data class CargaAcademica(
    val Docente: String,
    val Sabado: String,
    val Viernes: String,
    val Jueves: String,
    val Miercoles: String,
    val Martes: String,
    val Lunes: String,
    val Materia: String,
    val Grupo: String
)
data class CalificacionesFinales(
    val calif: Int,
    val acred: String,
    val grupo: String,
    val materia: String,
)
data class CalificacionesUnidad(
    val C13: String?,
    val C12: String?,
    val C11: String?,
    val C10: String?,
    val C9: String?,
    val C8: String?,
    val C7: String?,
    val C6: String?,
    val C5: String?,
    val C4: String?,
    val C3: String?,
    val C2: String?,
    val C1: String?,
    val Materia: String,
    val Grupo: String
)
@Root(name = "soap:Envelope", strict = false)
@NamespaceList(
    Namespace(reference = "http://www.w3.org/2001/XMLSchema-instance", prefix = "xsi"),
    Namespace(reference = "http://www.w3.org/2001/XMLSchema", prefix = "xsd"),
    Namespace(prefix = "soap", reference = "http://schemas.xmlsoap.org/soap/envelope/")
)
data class EnvelopeAllKardex(
    @field:Element(name = "Body", required = false)
    @param:Element(name = "Body", required = false)
    val body: BodyAllKardexResponse? = null
)

@Root(name = "Body", strict = false)
@NamespaceList(
    Namespace(prefix = "soap", reference = "http://schemas.xmlsoap.org/soap/envelope/"),
    Namespace(reference = "http://tempuri.org/")
)
data class BodyAllKardexResponse(
    @field:Element(name = "getAllKardexConPromedioByAlumnoResponse", required = false)
    @param:Element(name = "getAllKardexConPromedioByAlumnoResponse", required = false)
    val getAllKardexConPromedioByAlumnoResponse: GetAllKardexConPromedioByAlumnoResponse? = null
)

@Root(name = "getAllKardexConPromedioByAlumnoResponse", strict = false)
@NamespaceList(
    Namespace(reference = "http://tempuri.org/")
)
data class GetAllKardexConPromedioByAlumnoResponse (
    @field:Element(name = "getAllKardexConPromedioByAlumnoResult", required = false)
    @param:Element(name = "getAllKardexConPromedioByAlumnoResult", required = false)
    val getAllKardexConPromedioByAlumnoResult: String ? = null
)

data class KardexItem(
    val FecEsp: String,
    val ClvMat: String,
    val ClvOfiMat: String,
    val Materia: String,
    val Cdts: Int,
    val Calif: Int,
    val Acred: String,
    val S1: String,
    val P1: String,
    val A1: String,
    val S2: String,
    val P2: String,
    val A2: String
)

data class Promedio(
    val PromedioGral: Double,
    val CdtsAcum: Int,
    val CdtsPlan: Int,
    val MatCursadas: Int,
    val MatAprobadas: Int,
    val AvanceCdts: Double
)

data class Kardex(
    val lstKardex: List<KardexItem>,
    val Promedio: Promedio
)