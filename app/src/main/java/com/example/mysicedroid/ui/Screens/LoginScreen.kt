package com.example.mysicedroid.ui.screens

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import android.widget.Toast.*
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CancelPresentation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.Navigation.findNavController
import androidx.work.WorkManager
import com.example.accesologin.utils.NetworkUtils
import com.example.mysicedroid.Navegate.AppScreens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun LoginScreen(
    navController: NavController,
    loginViewModel: LoginViewModel,
    context: Context
){
    val LoginuiState by loginViewModel.UiStateLogin.collectAsStateWithLifecycle() // implementar
    var _matricula by remember { mutableStateOf("S20120225") }
    var _password by remember { mutableStateOf("L/c8f3_Z") }
    val _padding = 15.dp

    Scaffold(
        topBar ={
            TopAppBar(
                title = { 
                    Text(
                        text = "El SICEDROID",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.smallTopAppBarColors(
                    containerColor =MaterialTheme.colorScheme.primary
                )
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(_padding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier . fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var isError_User by rememberSaveable { mutableStateOf(false) }
                var isError_Pass by rememberSaveable { mutableStateOf(false) }
                TextField(
                    isError = isError_User,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(_padding)
                        .semantics {
                            if (isError_User) error("Usuario faltante")
                        },
                    value = _matricula,
                    onValueChange = { newText ->
                        _matricula = newText
                        isError_User=false
                    },
                    label = { Text("Numero de control") },
                    singleLine = true,
                    supportingText = {
                        if(isError_User){
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = "Usuario faltante *",
                                textAlign = TextAlign.End,
                                color = Color.Red
                            )
                        }
                    }
                )
                var passwordHidden by rememberSaveable { mutableStateOf(true) }
                TextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(_padding)
                        .semantics {
                            if (isError_Pass) error("Contraseña faltante")
                        },
                    value = _password,
                    singleLine = true,
                    onValueChange = { value ->
                        _password = value
                        isError_Pass = false
                    },
                    isError = isError_Pass,
                    label = {
                        Text("Contraseña")
                    },
                    visualTransformation =
                    if (passwordHidden) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordHidden = !passwordHidden }) {
                            val visibilityIcon =
                                if (passwordHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff

                            val description = if (passwordHidden) "Show password" else "Hide password"
                            Icon(imageVector = visibilityIcon, contentDescription = description)
                        }
                    },
                    supportingText = {
                        if(isError_Pass){
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = "Contraseña faltante *",
                                textAlign = TextAlign.End,
                                color = Color.Red
                            )
                        }
                    }
                )
                val scope = rememberCoroutineScope()
                var Denegado by rememberSaveable { mutableStateOf(false) }
                Button(
                    onClick = {
                        //Validar que haya algo en los campos de texto
                        if(_matricula.isNotEmpty() && _password.isNotEmpty()){
                            scope.launch {
                                loginViewModel.updateNoControl(_matricula)
                                loginViewModel.updatePassword(_password)

                                val workManager = WorkManager.getInstance(context)

                                //Verifica si tiene internet
                                if (NetworkUtils().isNetworkConnected(context)) {
                                        //Trae el accesso
                                        if  (loginViewModel.accesoLogin()) {

                                            loginViewModel.eliminarDatos()
                                            loginViewModel.getAcceso()



                                                navController.navigate(AppScreens.AccesoLoginApp.route + _matricula)

                                        } else {
                                            Toast.makeText(context, "Contraseña incorrecta", Toast.LENGTH_LONG).show()
                                        }
                                } else {
                                        if (loginViewModel.getAccesoDB()!!) {
                                            navController.navigate(AppScreens.AccesoLoginApp.route + _matricula)
                                        } else {
                                            Toast.makeText(context, "Contraseña incorrecta", Toast.LENGTH_LONG).show()
                                        }
                                }
                            }
                        }else{
                            //Mostrar mensaje de datos faltantes
                            if(_matricula.isEmpty())
                                isError_User=true
                            if(_password.isEmpty())
                                isError_Pass=true
                        }

                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(_padding)
                ) {
                    Text("Ingresar")
                }
                if(Denegado){
                    DialogResult(
                        LocalContext.current,
                        "Inicio fallido",
                        "Credenciales incorrectas"
                    ).show()
                    Denegado=false
                }
            }
        }
    }
}


fun ErrorMessage(text: String){

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogResult(
    context: Context,
    dialogTitle: String,
    dialogText: String
): Dialog {
    val builder = AlertDialog.Builder(context)
    builder
        .setTitle(dialogTitle)
        .setMessage(dialogText)
        .setPositiveButton("Aceptar") { dialog, which ->
            // Aquí puedes realizar acciones antes de cerrar el diálogo si es necesario
            dialog.dismiss()  // Cierra el cuadro de diálogo
        }

    return builder.create()
}