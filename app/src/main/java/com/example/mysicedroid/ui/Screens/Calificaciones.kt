package com.example.mysicedroid.ui.screens

import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.accesologin.utils.NetworkUtils
import com.example.accesologin.utils.UtilsOffL
import com.example.mysicedroid.Model.Models.CalificacionesFinales
import com.example.mysicedroid.Model.Models.CalificacionesUnidad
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
fun Calificaciones(navController: NavController,
                   calificacionesUnidadViewModel: CalificacionesUnidadViewModel,
                   calificacionesFinalesViewModel: CalificacionesFinalesViewModel,
           matricula: String?
){
    val uiCalifState by calificacionesUnidadViewModel.CalifworkUIsate.collectAsStateWithLifecycle()
    val uiCalifU by calificacionesFinalesViewModel.FinalCalifworkUIsate.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
        ,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = "Calificaciones")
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
        val ctx = LocalContext.current
        val localDate = LocalDate.now()
        // Convertir LocalDate a Date
        val date: Date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant())

        val coroutineScope = rememberCoroutineScope()
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

        //Obtiene las calificaciones por unidad
        LaunchedEffect(true) {
            coroutineScope.launch(Dispatchers.IO) {

                //Verifica si tiene internet
                if (NetworkUtils().isNetworkConnected(ctx)) {
                    //Trae los datos
                    calificacionesUnidadViewModel.updateCalificacionesUnidad(
                        calificacionesUnidadViewModel.getCalificacionesUnidad()
                    )
                    //Trae el worker y atualiza los datos
                    calificacionesUnidadViewModel.getCalifUnidadWork()
                } else {
                    val califUnidadListDB: List<com.example.mysicedroid.Model.Entities.CalificacionesUnidad> = calificacionesUnidadViewModel.getCalificacionesUnidadDB()


                    val listaCalificacionesUnidad: List<CalificacionesUnidad> =
                        califUnidadListDB.map { califUnidad ->
                            CalificacionesUnidad(
                                califUnidad.C13,
                                califUnidad.C12,
                                califUnidad.C11,
                                califUnidad.C10,
                                califUnidad.C9,
                                califUnidad.C8,
                                califUnidad.C7,
                                califUnidad.C6,
                                califUnidad.C5,
                                califUnidad.C4,
                                califUnidad.C3,
                                califUnidad.C2,
                                califUnidad.C1,
                                califUnidad.Materia,
                                califUnidad.Grupo
                            )
                        }
                    calificacionesUnidadViewModel.updateCalificacionesUnidad(listaCalificacionesUnidad)
                }
            }
        }

        LaunchedEffect(true) {
            coroutineScope.launch(Dispatchers.IO) {
                if (NetworkUtils().isNetworkConnected(ctx)) {
                    calificacionesFinalesViewModel.updateCalificacionesFinales(calificacionesFinalesViewModel.getCalificacionesFinales())
                    calificacionesFinalesViewModel.getCalifFinWork()
                } else {
                    val califFinListDB: List<com.example.mysicedroid.Model.Entities.CalificacionesFinales> = calificacionesFinalesViewModel.getCalificacionesFinalesDB()
                    val listaCalificacionesFinales: List<CalificacionesFinales> = califFinListDB.map { califFin ->
                        CalificacionesFinales(califFin.calif.toInt(), califFin.acred, califFin.grupo, califFin.materia)
                    }
                    calificacionesFinalesViewModel.updateCalificacionesFinales(listaCalificacionesFinales)
                }
            }
        }

        Box(
            Modifier
                .padding(innerPadding)) {
            Column(Modifier.padding(bottom = 5.dp)){
                Row(){
                    EstadosUF(uiStateCarga = uiCalifU, ctx =ctx )
                }

            }
            Column(Modifier.padding(bottom = 5.dp)){
                Row{
                    EstadosUP(uiStateCarga = uiCalifState, ctx =ctx )
                }

            }
         
            if (true) {

                LazyColumn(
                    Modifier
                        .padding(top = 20.dp)
                        .fillMaxSize()
                        .align(Alignment.Center),
                    content = {
                        items(calificacionesFinalesViewModel.calificacionesFinales.value){
                                item ->
                                ExpandCard(m = item, finder(item.grupo,calificacionesUnidadViewModel.calificacionesUnidad.value))
                        }
                    })
            }
        }
    }
}

private fun finder(materia: String, lista: List<CalificacionesUnidad>): CalificacionesUnidad {
    val calis =  lista.find { it.Grupo.equals(materia)}
    //Log.d("INFO",calis.toString())
    if (calis != null){
        return calis
    }
    return CalificacionesUnidad("","","","","","","","","","","","","","","")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpandCard(m: CalificacionesFinales, c: CalificacionesUnidad){
    val openAlertDialog = remember { mutableStateOf(false) }
    var content = remember { mutableStateOf("") }

    when {
        openAlertDialog.value -> {
            if (c.Grupo.equals(m.grupo)){
                Log.d("Entro",c.Materia)
                if(c.C1!=null && c.C1.isNotBlank())
                    content.value = content.value +"-Unidad 1: " + c.C1 +"\n"
                if(c.C2!= null && c.C2.isNotBlank())
                    content.value = content.value + "Unidad 2: "+ c.C2 +"\n"
                if(c.C3!=null && c.C3.isNotBlank())
                    content.value = content.value + "Unidad 3: "+c.C3 +"\n"
                if(c.C4 != null && c.C4.isNotBlank())
                    content.value = content.value + "Unidad 4: "+c.C4 +"\n"
                if(c.C5!=null && c.C5.isNotBlank())
                    content.value = content.value + "Unidad 5: "+c.C5 +"\n"
                if(c.C6!=null && c.C6.isNotBlank())
                    content.value = content.value + "Unidad 6: "+c.C6 +"\n"
                if(c.C7!=null && c.C7.isNotBlank())
                    content.value = content.value + "Unidad 7: "+c.C7 +"\n"
                if(c.C8!=null&&c.C8.isNotBlank())
                    content.value = content.value + "Unidad 8: "+c.C8 +"\n"
                if(c.C9!=null&&c.C9.isNotBlank())
                    content.value = content.value + "Unidad 9: "+c.C9 +"\n"
                if(c.C10!=null && c.C10.isNotBlank())
                    content.value = content.value + "Unidad 10: "+c.C10 +"\n"
                if(c.C11 != null && c.C11.isNotBlank())
                    content.value = content.value + "Unidad 11: "+c.C11 +"\n"
                if(c.C12!= null && c.C12.isNotBlank())
                    content.value = content.value + "Unidad 12: "+c.C12 +"\n"
                if(c.C13!=null && c.C13.isNotBlank())
                    content.value = content.value + "Unidad 13: "+c.C13 +"\n"
            }else{
                Log.d("No entro", ":C")
            }
            DataDialog(
                onDismissRequest = { openAlertDialog.value = false },
                onConfirmation = {
                    openAlertDialog.value = false
                },
                dialogTitle = m.materia,
                content = content.value.split("-")[1]
            )
        }
    }

    Card(
        onClick = {
            openAlertDialog.value=true
        },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onTertiary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .padding(bottom = 5.dp)
    ) {
       Row(
           verticalAlignment = Alignment.CenterVertically
       ) {
            Text(
                text = m.materia,
                modifier = Modifier
                    .weight(0.5f)
                    .align(Alignment.CenterVertically),
                textAlign = TextAlign.Center,
            )
           Text(text = "Calf. Final: ${m.calif}",
               modifier = Modifier
                   .padding(16.dp),
               textAlign = TextAlign.End,
               )
           
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    content: String
) {
    AlertDialog(
        title = {
            Column {
                Text(
                    text = dialogTitle,
                    fontSize = 10.sp,
                    lineHeight = 10.sp
                )
                Text(text = "Calif. parciales")
            }
        },
        text = {
            //TODO(Cambiar esta parte por calif parciales)
            Text(text = content)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("OK")
            }
        }
    )
}

@Composable
fun EstadosUP(uiStateCarga:WorkerCU, ctx: Context){
    when (uiStateCarga) {
        is WorkerCU.Default -> {
        }
        is WorkerCU.Loading -> {
        }
        is WorkerCU.completo -> {
            UtilsOffL().saveString(ctx,"CFHora",uiStateCarga.tiempo)
        }
    }
    if (!NetworkUtils().isNetworkConnected(ctx)) {
        Text(
            text = "Ultima actualizacion:\n"+ UtilsOffL().getString(ctx,"CFHora","")!!,
            overflow= TextOverflow.Ellipsis,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EstadosUF(uiStateCarga:WorkerCF, ctx: Context){
    when (uiStateCarga) {
        is WorkerCF.Default -> {
        }
        is WorkerCF.Loading -> {
        }
        is WorkerCF.completo -> {
            UtilsOffL().saveString(ctx, "HoraCF", uiStateCarga.tiempo)
        }
    }
    if (!NetworkUtils().isNetworkConnected(ctx)) {
        Text(
            text = "Ultima actualizacion:\n"+UtilsOffL().getString(ctx,"HoraCF","")!!,
            overflow= TextOverflow.Ellipsis,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}