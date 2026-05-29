package com.example.mysicedroid.ui.screens

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Output
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.wear.compose.material.dialog.Dialog
import com.example.accesologin.utils.NetworkUtils
import com.example.mysicedroid.Navegate.AppScreens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    infoViewModel: InfoViewModel,
    text: String?,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    var ShowProfile by rememberSaveable { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val ctx = LocalContext.current

    LaunchedEffect(true) {
        coroutineScope.launch(Dispatchers.IO) {
            if (NetworkUtils().isNetworkConnected(ctx)) {
                val userInfo = infoViewModel.getInfoAlumno()
                infoViewModel.updateNombre(userInfo.nombre)
                infoViewModel.updateSemestreActual(userInfo.semActual)
                infoViewModel.updateMatricula(userInfo.matricula)
                infoViewModel.updateEspecialidad(userInfo.especialidad)
                infoViewModel.updateCarrera(userInfo.carrera)
                infoViewModel.updateCredAct(userInfo.cdtosActuales)
                infoViewModel.updateCredAcu(userInfo.cdtosAcumulados)
            }else{
                val userInfo = infoViewModel.getInfoAlumnoDB()!!
                infoViewModel.updateNombre(userInfo.nombre)
                infoViewModel.updateSemestreActual(userInfo.semActual.toInt())
                infoViewModel.updateMatricula(userInfo.matricula)
                infoViewModel.updateEspecialidad(userInfo.especialidad)
                infoViewModel.updateCarrera(userInfo.carrera)
                infoViewModel.updateCredAct(userInfo.cdtosActuales.toInt())
                infoViewModel.updateCredAcu(userInfo.cdtosAcumulados.toInt())
            }
        }
    }


    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier.width(200.dp)) {
                Text("Operaciones de consulta",
                    modifier = Modifier.padding(10.dp),
                    fontWeight = FontWeight.Bold,
                    )
                NavigationDrawerItem(
                    label = { Text(text = "Kardex") },
                    selected = false,
                    onClick = {
                        scope.launch {
                         //   val Kardex = loginViewModel.getKardex()
                            navController.navigate(AppScreens.Kardex.route+infoViewModel.matricula) }
                        }
                )
                Divider(thickness = 2.dp)
                NavigationDrawerItem(
                    label = { Text(text = "Calificaciones") },
                    selected = false,
                    onClick = { navController.navigate(AppScreens.Calificaciones.route+infoViewModel.matricula ) }
                )
                Divider(thickness = 2.dp)
                NavigationDrawerItem(
                    label = { Text(text = "Carga academica") },
                    selected = false,
                    onClick = { navController.navigate(AppScreens.CargaAcademica.route+infoViewModel.matricula ) }
                )
                Divider(thickness = 4.dp)
                IconButton(
                    onClick = { navController.navigate(AppScreens.LoginScreen.route) },
                    modifier.fillMaxWidth()

                ) {
                    Row(modifier.align(Alignment.CenterHorizontally)) {
                        Text(text = "Cerrar sesion")
                        Icon(Icons.Filled.Output , contentDescription = "logout")
                    }
                }
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.primary,
                    ),
                    title = {
                        Text(
                            "Bienvenido",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                            drawerState.apply {
                                if (isClosed) open() else close()
                            }
                        }}) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Localized description"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { ShowProfile=true}) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Localized description"
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            },
        ) { innerPadding ->
           Box(modifier.padding(innerPadding)) {

           }


            //Bloque para desplegar el dialog de perfil
            when {
                ShowProfile -> {
                    Dialog(
                        true,
                        properties = DialogProperties(usePlatformDefaultWidth = false),
                        onDismissRequest = { ShowProfile = false },
                        content = {
                            Scaffold(
                                modifier= modifier.fillMaxSize(),
                                bottomBar = {
                                    Box(modifier = modifier.padding(
                                        start = 150.dp,
                                        bottom = 25.dp
                                    )){
                                        IconButton(
                                            onClick = { ShowProfile = false },
                                            ) {
                                            Icon(imageVector = Icons.Filled.Close,
                                                contentDescription = null,
                                                modifier
                                                    .fillMaxSize(.9f)
                                                    .background(Color.DarkGray, shape = CircleShape)
                                            )

                                        }
                                    }

                                }
                            ) {innerPadding ->
                                Box(modifier = modifier.padding(innerPadding)){
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = modifier.padding(innerPadding)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .padding(7.dp)
                                                .fillMaxSize(),
                                            verticalArrangement = Arrangement.Top,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Spacer(modifier = Modifier.height(80.dp))

                                            Icon(imageVector = Icons.Filled.Person, contentDescription = null, modifier.fillMaxSize(.2f))
                                            Text(text = infoViewModel.nombre, fontWeight = FontWeight.Bold)
                                            Text(text = "No. Control: " + infoViewModel.matricula)
                                            Text(text = infoViewModel.carrera)
                                            Text(text = infoViewModel.especialidad)

                                            Spacer(modifier= Modifier.height(5.dp))
                                            Text(text = "Semestre actual: " + infoViewModel.semestreActual)
                                            Text(text = "Creditos acumulados: " + infoViewModel.creditosAcumulados)
                                            Text(text = "Creditos actuales: " + infoViewModel.creditosActuales)
                                        }
                                    }
                                }
                            }
                        }
                    )
                }

            }
        }
    }
}



