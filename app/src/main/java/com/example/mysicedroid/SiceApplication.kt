package com.example.mysicedroid

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.room.Room
import com.example.mysicedroid.Data.AppContainer
import com.example.mysicedroid.Data.CalificacionesFinalesDao
import com.example.mysicedroid.Data.CalificacionesUnidadDao
import com.example.mysicedroid.Data.CargaAcademicaDao
import com.example.mysicedroid.Data.DefaultAppContainer
import com.example.mysicedroid.Data.SiceDB
import com.example.mysicedroid.Data.UserInfoDao
import com.example.mysicedroid.Data.UserLoginDao


class SiceApplication : Application() {
    lateinit var container: AppContainer
    private var db : SiceDB? = null

    init {
        instance = this
    }

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this.applicationContext)
    }

    fun getAppContainer(): AppContainer {
        return container
    }

    private fun getDb(): SiceDB{
        return if (db != null){
            db!!
        } else {
            db = Room.databaseBuilder(
                instance!!.applicationContext,
                SiceDB::class.java, "SiceDataBase"
            ).fallbackToDestructiveMigration()
                .build()
            db!!
        }
    }

    companion object {
        private var instance: SiceApplication? = null

        fun getUserLoginDao(): UserLoginDao {
            return instance!!.getDb().UserLoginDao()
        }

        fun getUserInfoDao(): UserInfoDao {
            return instance!!.getDb().UserInfoDao()
        }

        fun getCargaAcadDao(): CargaAcademicaDao {
            return instance!!.getDb().CargaAcademicaDao()
        }

        fun getCalifFinalDao(): CalificacionesFinalesDao {
            return instance!!.getDb().CalificacionesFinalesDao()
        }

        fun getCalifUnidadDao(): CalificacionesUnidadDao {
            return instance!!.getDb().CalificacionesUnidadDao()
        }
    }
}
