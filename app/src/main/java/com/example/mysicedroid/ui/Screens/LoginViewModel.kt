package com.example.mysicedroid.ui.screens

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.example.mysicedroid.Data.SiceOffline
import com.example.mysicedroid.Data.SiceOnline
import com.example.mysicedroid.Data.SiceWorker
import com.example.mysicedroid.Data.UserLoginDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

class LoginViewModel(private val siceRepository: SiceOnline, private val siceRepositoryOffline: SiceOffline,val workerRepository: SiceWorker) : ViewModel() {

    val UiStateLogin: StateFlow<WorkerStateL> = workerRepository.outputWorkInfo.map {
            info ->
        val currentWeek = info.outputData.getString("cargaStr")
        val date = info.outputData.getString("fechaGuardado")
        val carrera = info.outputData.getString("Carrera")
        val nombre = info.outputData.getString("nombre")
        val noControl = info.outputData.getString("noControl")
        val creditosA = info.outputData.getString("creditosA")
        val cdtAcumulado = info.outputData.getString("cdtAcumulado")
        val especialidad = info.outputData.getString("especialidad")
        when{
            info.state.isFinished && !noControl.isNullOrEmpty()&& !currentWeek.isNullOrEmpty() && !carrera.isNullOrEmpty() && !especialidad.isNullOrEmpty() && !cdtAcumulado.isNullOrEmpty() && !creditosA.isNullOrEmpty() && !nombre.isNullOrEmpty() ->{
                WorkerStateL.completo(date!!)
            }
            info.state == WorkInfo.State.FAILED->{
                WorkerStateL.Default
            }
            else->WorkerStateL.Loading
        }
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5_000),WorkerStateL.Loading )

    var noControl by mutableStateOf("")
    var contrasenia by mutableStateOf("")

    fun updateNoControl(nocontrol: String){
        noControl=nocontrol
    }
    fun updatePassword(password: String){
        contrasenia=password
    }

    suspend fun accesoLogin(): Boolean {
        return siceRepository.getAccesoLogin(noControl,contrasenia)
    }

    fun getAcceso(){
        return workerRepository.getAccess(noControl,contrasenia)
    }
    suspend fun getAccesoDB():Boolean?{
        return withContext(Dispatchers.IO) {
            siceRepositoryOffline.getAccesoDB(noControl, contrasenia)
        }
    }

    suspend fun eliminarDatos(){
        return withContext(Dispatchers.IO) {
            siceRepositoryOffline.deleteUsuarios()
            siceRepositoryOffline.deleteInfoAlumno()
            siceRepositoryOffline.deleteCargaAcademica()
        }
    }

}

sealed interface WorkerStateL{
    object Default: WorkerStateL
    object  Loading: WorkerStateL
    data class completo(val hora: String): WorkerStateL
}

class LoginViewModelFactory(
    private val siceRepository: SiceOnline,
    private val siceRepositoryOffline: SiceOffline,
    private val workerRepository: SiceWorker
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LoginViewModel(siceRepository, siceRepositoryOffline, workerRepository) as T
    }
}