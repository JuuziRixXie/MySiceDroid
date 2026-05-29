package com.example.mysicedroid.ui.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import  com.example.mysicedroid.Model.Models.Kardex
import com.example.mysicedroid.Model.Models.KardexItem
import com.example.mysicedroid.Navegate.AppScreens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date


@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("CoroutineCreationDuringComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Kardex(navController: NavController,
           loginViewModel: KardexViewModel,
           matricula: String?,
           modifier: Modifier = Modifier
){
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
        ,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = "Kardex")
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
        val scope = rememberCoroutineScope()
        LaunchedEffect(true) {
            scope.launch(Dispatchers.IO) {
                //AQUI va kardex

                loginViewModel.updateKardex(loginViewModel.getKardex())
            }
        }
        val localDate = LocalDate.now()
        // Convertir LocalDate a Date
        val date: Date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant())



        Box(
            modifier
                .padding(innerPadding)) {
            if (true) {
                //Log.d("Perro outside", loginViewModel.toString())
                Row(
                    Modifier
                        .border(2.dp, Color.DarkGray)
                        .fillMaxWidth()
                    )
                    {
                    Text(text = "Clave", Modifier.weight(0.1f))
                    Text(text = "Materia",
                        Modifier
                            .weight(0.5f)
                            .padding(start = 100.dp))
                    Text(text = "Calif  ")
                }
                LazyColumn(
                    Modifier
                        .padding(top = 20.dp)
                        .fillMaxSize()
                        .align(Alignment.Center),
                    content = {
                    items(loginViewModel.kardex.lstKardex){
                            kardex ->
                        Row(kardex)
                    }
                })
            }
        }
    }

}


@Composable
private fun Row(m: KardexItem){
    Row(
        Modifier
            .border(2.dp, Color.DarkGray)
            .fillMaxWidth()){
        Text(text = m.ClvOfiMat, Modifier.weight(0.3f))
        Text(text = m.Materia, Modifier.weight(0.5f))
        Text(text = m.Calif.toString())
    }
}