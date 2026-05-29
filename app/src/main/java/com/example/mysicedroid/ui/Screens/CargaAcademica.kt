package com.example.mysicedroid.ui.screens

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.accesologin.utils.NetworkUtils
import com.example.accesologin.utils.UtilsOffL
import com.example.mysicedroid.Model.Models.CargaAcademica
import com.example.mysicedroid.Navegate.AppScreens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CargaAcademica(navController: NavController,
                   cargaViewModel: CargaAcademicaViewModel,
                   matricula: String?,
                   modifier: Modifier = Modifier
){
    val CargaUIS by cargaViewModel.CargaworkUIsate.collectAsStateWithLifecycle()// como llamo esto?
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
        ,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = "Carga Academica")
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.navigate(AppScreens.AccesoLoginApp.route + matricula) }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ){innerPadding ->
        val coroutineScope = rememberCoroutineScope()
        val ctx = LocalContext.current

        LaunchedEffect(true) {
            coroutineScope.launch(Dispatchers.IO) {
                if (NetworkUtils().isNetworkConnected(ctx)) {
                    cargaViewModel.updateCargaAcademica(cargaViewModel.getCargaAcademica())
                    cargaViewModel.getCargaAcademicaWork()
                }else{
                    val cargaListDB: List<com.example.mysicedroid.Model.Entities.CargaAcademica> = cargaViewModel.getCargaAcademicaDB()
                    val listaCargasAcademicas: List<CargaAcademica> = cargaListDB.map { carga ->
                        CargaAcademica(carga.Docente, carga.Sabado, carga.Viernes, carga.Jueves,carga.Miercoles,carga.Martes,carga.Lunes,carga.Materia, carga.Grupo)
                    }
                    cargaViewModel.updateCargaAcademica(listaCargasAcademicas)
                }
            }
        }

        Box(
            modifier
                .padding(innerPadding)
                ) {
            Column(Modifier.padding(bottom = 5.dp)){
                Estados(uiStateCarga = CargaUIS, ctx = ctx)
            }
            if (cargaViewModel.cargaAcademica.value.isNotEmpty()) {
                Row (
                    Modifier
                        .border(2.dp, Color.DarkGray)
                        .fillMaxWidth()
                ){
                    Text(text = "Materia", Modifier.size(width = 130.dp, height = 35.dp))
                    Text(text = "Lunes", Modifier.size(width = 80.dp, height = 35.dp))
                    Text(text = "Martes", Modifier.size(width = 80.dp, height = 35.dp))
                    Text(text = "Miercoles", Modifier.size(width = 80.dp, height = 35.dp))
                    Text(text = "Jueves", Modifier.size(width = 80.dp, height = 35.dp))
                    Text(text = "Viernes", Modifier.size(width = 80.dp, height = 35.dp))
                }
                LazyColumn(
                    Modifier
                        .padding(top = 20.dp)
                        .fillMaxSize()
                        .align(Alignment.Center),
                    content = {
                        items(cargaViewModel.cargaAcademica.value){
                                item ->
                            Renglon(item)

                        }
                    })
            }
        }
    }
}

@Composable
private fun Renglon(m: CargaAcademica){
    Row(
        Modifier
            .border(2.dp, Color.DarkGray)
            .fillMaxWidth()){
        Text(text = m.Materia+"\n"+m.Grupo+"\n"+m.Docente, Modifier.size(width = 130.dp, height = 80.dp))
        Text(text = m.Lunes, Modifier.size(width = 80.dp, height = 80.dp))
        Text(text = m.Martes, Modifier.size(width = 80.dp, height = 80.dp))
        Text(text = m.Miercoles, Modifier.size(width = 80.dp, height = 80.dp))
        Text(text = m.Jueves, Modifier.size(width = 80.dp, height = 80.dp))
        Text(text = m.Viernes, Modifier.size(width = 80.dp, height = 80.dp))
    }
}


@Composable
fun Estados(uiStateCarga: WorkerCarga, ctx: Context){
    when (uiStateCarga) {
        is WorkerCarga.Default -> {
        }
        is WorkerCarga.Loading -> {
        }
        is WorkerCarga.completo -> {
            UtilsOffL().saveString(ctx, "cargaHora", uiStateCarga.tiempo)
        }
    }
    if (!NetworkUtils().isNetworkConnected(ctx)) {
        Text(
            text = "Ultima actualizacion:\n"+UtilsOffL().getString(ctx,"cargaHora","")!!,
            overflow= TextOverflow.Ellipsis,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}