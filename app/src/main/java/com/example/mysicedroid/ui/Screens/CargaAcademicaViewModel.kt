package com.example.mysicedroid.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.example.mysicedroid.Model.Models.CargaAcademica
import com.example.mysicedroid.Data.SiceOffline
import com.example.mysicedroid.Data.SiceOnline
import com.example.mysicedroid.Data.SiceWorker
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext


class CargaAcademicaViewModel(private val siceRepository: SiceOnline, private val siceRepositoryOffline: SiceOffline, val workerRepository: SiceWorker) : ViewModel() {
    val CargaworkUIsate: StateFlow<WorkerCarga> = workerRepository.outputWorkCA.map {
            info ->
        val currentWeek = info.outputData.getString("cargaStr")
        val date = info.outputData.getString("Fecha")
        when{
            info.state.isFinished && !currentWeek.isNullOrEmpty()  && !currentWeek.isNullOrEmpty()->{
                WorkerCarga.completo(date!!)
            }
            info.state == WorkInfo.State.FAILED->{
                WorkerCarga.Default
            }
            else->WorkerCarga.Loading
        }
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5_000),WorkerCarga.Loading )

    val cargaAcademica = mutableStateOf<List<CargaAcademica>>(emptyList())


    fun updateCargaAcademica(cargaAcademicaList: List<CargaAcademica>) {
        cargaAcademica.value = cargaAcademicaList
    }

    suspend fun getCargaAcademica() : List<CargaAcademica> {
        val cargaStr=siceRepository.getCargaAcademica()
        if(cargaStr.isNotBlank()){
            val listType = object : TypeToken<List<CargaAcademica>>() {}.type
            val cargaAcademicaLista: List<CargaAcademica> = Gson().fromJson(cargaStr, listType)
            return cargaAcademicaLista
        }
        return emptyList()
    }

    fun getCargaAcademicaWork(){
        return workerRepository.getCargaAcademica()
    }

    suspend fun getCargaAcademicaDB():List<com.example.mysicedroid.Model.Entities.CargaAcademica>{
        return withContext(Dispatchers.IO) {
            siceRepositoryOffline.getCargaAcademicaDB()
        }
    }

}

sealed interface WorkerCarga{
    object Default: WorkerCarga

    object Loading: WorkerCarga

    data class completo(val tiempo: String): WorkerCarga
}

class CargaAcademicaViewModelFactory(
    private val siceRepository: SiceOnline,
    private val siceRepositoryOffline: SiceOffline,
    private val workerRepository: SiceWorker
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CargaAcademicaViewModel(siceRepository, siceRepositoryOffline, workerRepository) as T
    }
}