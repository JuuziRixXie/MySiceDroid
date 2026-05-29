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
import com.example.mysicedroid.Model.Models.CargaAcademica
import com.example.mysicedroid.Model.Models.CalificacionesUnidad
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext


class CalificacionesUnidadViewModel(private val siceRepository: SiceOnline, private val siceRepositoryOffline: SiceOffline, val workerRepository: SiceWorker) : ViewModel() {
    val calificacionesUnidad = mutableStateOf<List<CalificacionesUnidad>>(emptyList())

    val CalifworkUIsate: StateFlow<WorkerCU> = workerRepository.outputWorkCalifParciales.map {
            info ->
        val calif = info.outputData.getString("unidadStr")
        val date = info.outputData.getString("Fecha")
        when{
            info.state.isFinished && !calif.isNullOrEmpty() ->{
                WorkerCU.completo(date!!)
            }
            info.state == WorkInfo.State.FAILED->{
                WorkerCU.Default
            }
            else->WorkerCU.Loading
        }
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5_000),WorkerCU.Loading )

    fun updateCalificacionesUnidad(calificacionesUnidadList: List<CalificacionesUnidad>) {
        calificacionesUnidad.value = calificacionesUnidadList
    }

    suspend fun getCalificacionesUnidad() : List<CalificacionesUnidad> {
        val CalifUniStr=siceRepository.getCalificacionesUnidad()
        if(CalifUniStr.isNotBlank()){
            val listType = object : TypeToken<List<CalificacionesUnidad>>() {}.type
            val calificacionesUnidadLista: List<CalificacionesUnidad> = Gson().fromJson(CalifUniStr, listType)
            return calificacionesUnidadLista
        }
        return emptyList()
    }

    fun getCalifUnidadWork(){


        return workerRepository.getCalificacionesUnidad()
    }

    suspend fun getCalificacionesUnidadDB():List<com.example.mysicedroid.Model.Entities.CalificacionesUnidad>{
        return withContext(Dispatchers.IO) {
            siceRepositoryOffline.getCalificacionesUnidadDB()
        }
    }
}

class CalificacionesUnidadViewModelFactory(
    private val siceRepository: SiceOnline,
    private val siceRepositoryOffline: SiceOffline,
    private val workerRepository: SiceWorker
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CalificacionesUnidadViewModel(siceRepository, siceRepositoryOffline, workerRepository) as T
    }
}
sealed interface WorkerCU{
    object Default: WorkerCU

    object Loading: WorkerCU

    data class completo(val tiempo: String): WorkerCU
}