package com.example.mysicedroid.Navegate

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mysicedroid.ui.screens.Calificaciones
import com.example.mysicedroid.ui.screens.CalificacionesFinalesViewModel
import com.example.mysicedroid.ui.screens.CalificacionesUnidadViewModel
import com.example.mysicedroid.ui.screens.CargaAcademica
import com.example.mysicedroid.ui.screens.CargaAcademicaViewModel
import com.example.mysicedroid.ui.screens.HomeScreen
import com.example.mysicedroid.ui.screens.Kardex
import com.example.mysicedroid.ui.screens.KardexViewModel
import com.example.mysicedroid.ui.screens.LoginScreen
import com.example.mysicedroid.ui.screens.LoginViewModel
import com.example.mysicedroid.ui.screens.InfoViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel,
    infoViewModel: InfoViewModel,
    cargaViewModel: CargaAcademicaViewModel,
    calificacionesUnidadViewModel: CalificacionesUnidadViewModel,
    calificacionesFinalesViewModel: CalificacionesFinalesViewModel,
    kardexViewModel: KardexViewModel,
){
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AppScreens.LoginScreen.route){
        composable(AppScreens.LoginScreen.route){
            LoginScreen(navController, loginViewModel, LocalContext.current)
        }
        composable(AppScreens.Kardex.route+"{text}",
            arguments = listOf(navArgument(name = "text"){
                type= NavType.StringType})){
            Kardex(navController, kardexViewModel,it.arguments?.getString("text"))
        }
        composable(AppScreens.Calificaciones.route+"{text}",
            arguments = listOf(navArgument(name = "text"){
                type= NavType.StringType
            })){
            Calificaciones(navController,calificacionesUnidadViewModel ,calificacionesFinalesViewModel,it.arguments?.getString("text"))
        }
        composable(AppScreens.CargaAcademica.route+"{text}",
            arguments = listOf(navArgument(name = "text"){
                type= NavType.StringType})){
            CargaAcademica(navController, cargaViewModel,it.arguments?.getString("text"))
        }
        composable(AppScreens.AccesoLoginApp.route+"{text}",
            arguments = listOf(navArgument(name = "text"){
                type= NavType.StringType
            })){
            HomeScreen(navController, infoViewModel,it.arguments?.getString("text"))
        }
    }
}