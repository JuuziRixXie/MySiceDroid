package com.example.mysicedroid.ui.screens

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
import com.example.mysicedroid.Model.Models.CalificacionesFinales
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext


class CalificacionesFinalesViewModel(private val siceRepository: SiceOnline, private val siceRepositoryOffline: SiceOffline, val workerRepository: SiceWorker) : ViewModel() {
    val calificacionesFinales = mutableStateOf<List<CalificacionesFinales>>(emptyList())

    val FinalCalifworkUIsate: StateFlow<WorkerCF> = workerRepository.outputWorkCaliFinales.map {
            info ->
        val calif = info.outputData.getString("califFinalStr")
        val date = info.outputData.getString("Fecha")
        when{
            info.state.isFinished && !calif.isNullOrEmpty() ->{
                WorkerCF.completo(date!!)
            }
            info.state == WorkInfo.State.FAILED->{
                WorkerCF.Default
            }
            else->WorkerCF.Loading
        }
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5_000),WorkerCF.Loading )

    fun updateCalificacionesFinales(calificacionesFinalesList: List<CalificacionesFinales>) {
        calificacionesFinales.value = calificacionesFinalesList
    }
    
    suspend fun getCalificacionesFinales() : List<CalificacionesFinales> {
        val CalifFinStr=siceRepository.getCalificacionesFinales()
        if(CalifFinStr.isNotBlank()){
            val listType = object : TypeToken<List<CalificacionesFinales>>() {}.type
            val calificacionesFinalesLista: List<CalificacionesFinales> = Gson().fromJson(CalifFinStr, listType)
            return calificacionesFinalesLista
        }
        return emptyList()
    }

    fun getCalifFinWork(){
        return workerRepository.getCalificacionesFinales()
    }

    suspend fun getCalificacionesFinalesDB():List<com.example.mysicedroid.Model.Entities.CalificacionesFinales>{
        return withContext(Dispatchers.IO) {
            siceRepositoryOffline.getCalificacionesFinalesDB()
        }
    }
}

class CalificacionesFinalesViewModelFactory(
    private val siceRepository: SiceOnline,
    private val siceRepositoryOffline: SiceOffline,
    private val workerRepository: SiceWorker
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CalificacionesFinalesViewModel(siceRepository, siceRepositoryOffline, workerRepository) as T
    }
}

sealed interface WorkerCF{
    object Default: WorkerCF

    object Loading: WorkerCF

    data class completo(val tiempo: String): WorkerCF
}