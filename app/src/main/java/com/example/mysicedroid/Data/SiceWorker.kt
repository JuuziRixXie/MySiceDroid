package com.example.mysicedroid.Data

import android.content.Context
import androidx.lifecycle.asFlow
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.mysicedroid.Workers.WorkerCargaDB
import com.example.mysicedroid.Workers.WorkerFinalesDB
import com.example.mysicedroid.Workers.WorkerRequestCarga
import com.example.mysicedroid.Workers.WorkerRequestFinales
import com.example.mysicedroid.Workers.WorkerRequestUnidad
import com.example.mysicedroid.Workers.WorkerUnidadDB
import com.example.mysicedroid.Workers.WorkerLoginDB
import com.example.mysicedroid.Workers.WorkerRequestLogin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

interface SiceWorker {

    val outputWorkInfo: Flow<WorkInfo>
    val outputWorkCA: Flow<WorkInfo>
    val outputWorkCaliFinales: Flow<WorkInfo>
    val outputWorkCalifParciales: Flow<WorkInfo>


    fun getAccess(matricula: String, password: String)
    fun getCargaAcademica()
    fun getCalificacionesFinales()
    fun getCalificacionesUnidad()
    // fun getKardex()
}

class WorkerManagement(context: Context): SiceWorker {
    private val workManager = WorkManager.getInstance(context)

    override fun getAccess(noControl: String, password: String) {
        var dataWorker = workDataOf(
            "noControl" to noControl,
            "password" to password
        )

        var workerLogin = OneTimeWorkRequestBuilder<WorkerRequestLogin>()
            .setInputData(dataWorker)
            .addTag("WorkerAcceso")
            .build()

        var workerDbLogin = OneTimeWorkRequestBuilder<WorkerLoginDB>()
            .addTag("WorkerAccessoInfo")
            .build()

        workManager.beginUniqueWork(
            "acceso",
            ExistingWorkPolicy.REPLACE,
            workerLogin
        ).then(workerDbLogin)
            .enqueue()
    }

    override fun getCargaAcademica() {
        var workerCarga = OneTimeWorkRequestBuilder<WorkerRequestCarga>()
            .addTag("WorkerConsultarCarga")
            .build()

        var workerDbCarga = OneTimeWorkRequestBuilder<WorkerCargaDB>()
            .addTag("WorkerInsertarCarga")
            .build()

        workManager.beginUniqueWork(
            "carga",
            ExistingWorkPolicy.REPLACE,
            workerCarga
        ).then(workerDbCarga)
            .enqueue()
    }

    /*  override fun getKardex() {
          var workerCarga = OneTimeWorkRequestBuilder<WorkerKardex>()
              .addTag("WorkerKardex")
              .build()

          var workerDbCarga = OneTimeWorkRequestBuilder<WorkerCargaDB>()
              .addTag("WorkerInsertarKardex")
              .build()

          workManager.beginUniqueWork(
              "kardex",
              ExistingWorkPolicy.REPLACE,
              workerCarga
          ).then(workerDbCarga)
              .enqueue()
      }
      */
    override fun getCalificacionesFinales() {
        var workerCalifFinal = OneTimeWorkRequestBuilder<WorkerRequestFinales>()
            .addTag("WorkerConsultarFinal")
            .build()

        var workerDbCalifFinal = OneTimeWorkRequestBuilder<WorkerFinalesDB>()
            .addTag("WorkerInsertarFinal")
            .build()

        workManager.beginUniqueWork(
            "califFinal",
            ExistingWorkPolicy.REPLACE,
            workerCalifFinal
        ).then(workerDbCalifFinal)
            .enqueue()
    }

    override fun getCalificacionesUnidad() {
        var workerCalifUnidad = OneTimeWorkRequestBuilder<WorkerRequestUnidad>()
            .addTag("WorkerConsultarUnidad")
            .build()

        var workerDbCalifUnidad = OneTimeWorkRequestBuilder<WorkerUnidadDB>()
            .addTag("WorkerInsertarUnidad")
            .build()

        workManager.beginUniqueWork(
            "califUnidad",
            ExistingWorkPolicy.REPLACE,
            workerCalifUnidad
        ).then(workerDbCalifUnidad)
            .enqueue()
    }

    override val outputWorkInfo: Flow<WorkInfo> = workManager.getWorkInfosByTagLiveData("WorkerAcceso").asFlow().mapNotNull{
        if(it.isNotEmpty()){
            it.first()
        }else{
            null
        }
    }

    override val outputWorkCA: Flow<WorkInfo> = workManager.getWorkInfosByTagLiveData("WorkerConsultarCarga").asFlow().mapNotNull{
        if(it.isNotEmpty()){
            it.first()

        }else{
            null
        }
    }

    override val outputWorkCaliFinales: Flow<WorkInfo> = workManager.getWorkInfosByTagLiveData("WorkerConsultarFinal").asFlow().mapNotNull{
        if(it.isNotEmpty()){
            it.first()

        }else{
            null
        }
    }

    override val outputWorkCalifParciales: Flow<WorkInfo> = workManager.getWorkInfosByTagLiveData("WorkerConsultarUnidad").asFlow().mapNotNull{
        if(it.isNotEmpty()){
            it.first()

        }else{
            null
        }
    }


}