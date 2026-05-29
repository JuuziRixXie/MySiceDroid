package com.example.mysicedroid.ui.screens

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mysicedroid.Data.SiceOffline
import com.example.mysicedroid.Data.SiceOnline
import com.example.mysicedroid.Data.SiceWorker
import com.example.mysicedroid.Model.Entities.InfoAlumno
import com.example.mysicedroid.Model.Models.UserInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.simpleframework.xml.core.Persister

class InfoViewModel(private val siceRepository: SiceOnline, private val siceRepositoryOffline: SiceOffline, val workerRepository: SiceWorker) : ViewModel() {
    var matricula by mutableStateOf("")
    var nombre by mutableStateOf("")
    var carrera by mutableStateOf("")
    var especialidad by mutableStateOf("")
    var semestreActual by mutableStateOf(0)
    var creditosActuales by mutableStateOf(0)
    var creditosAcumulados by mutableStateOf(0)

    fun updateMatricula(Matricula: String){
        matricula=Matricula
    }

    fun updateNombre(Nombre: String){
        nombre=Nombre
    }

    fun updateCarrera(Carrera: String) {
        carrera = Carrera
    }

    fun updateEspecialidad(Especialidad: String){
        especialidad=Especialidad
    }

    fun updateSemestreActual(SemestreActual: Int) {
        semestreActual = SemestreActual
    }

    fun updateCredAct(CredAct: Int){
        creditosActuales = CredAct
    }

    fun updateCredAcu(CredAcu: Int){
        creditosAcumulados = CredAcu
    }

    suspend fun getInfoAlumno(): UserInfo {
        return siceRepository.getInfoAlumno()
    }

    suspend fun getInfoAlumnoDB(): InfoAlumno? {
        return siceRepositoryOffline.getInfoAlumnoDB()
    }
}

class InfoViewModelFactory(
    private val siceRepository: SiceOnline,
    private val siceRepositoryOffline: SiceOffline,
    private val workerRepository: SiceWorker
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return InfoViewModel(siceRepository, siceRepositoryOffline, workerRepository) as T
    }
}