package com.example.mysicedroid.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mysicedroid.Data.SiceOnline
import com.example.mysicedroid.Model.Models.Kardex
import com.example.mysicedroid.Model.Models.Promedio


class KardexViewModel(private val siceRepository: SiceOnline/*, private val siceRepositoryOffline: SiceRepositoryOffline, val workerRepository: WorkerRepository*/) : ViewModel() {
    var kardex by mutableStateOf(Kardex(emptyList(), Promedio(0.0,0,0,0,0,0.0)))

    fun updateKardex(kardexObj: Kardex) {
        kardex = kardexObj
    }

    /*fun getKardexWork(){
        return workerRepository.getKardex()
    }
        */
    suspend fun getKardex() : Kardex {
        return siceRepository.getKardex()
    }
}

class KardexViewModelFactory(
    private val siceRepository: SiceOnline
  //  private val siceRepositoryOffline: SiceRepositoryOffline,
   // private val workerRepository: WorkerRepository
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return KardexViewModel(siceRepository) as T
    }
}