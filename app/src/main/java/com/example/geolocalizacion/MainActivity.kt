package com.example.geolocalizacion
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    PantallaMapa(this)
                }
            }
        }
    }
}

@Composable
fun PantallaMapa(activity: MainActivity) {

    // PLAZA DE ARMAS CAJAMARCA
    val cajamarca = LatLng(-7.157164, -78.517432)

    // POSICIÓN INICIAL
    var posicion by remember {
        mutableStateOf(cajamarca)
    }

    // MOSTRAR MAPA O NO
    var mostrarMapa by remember {
        mutableStateOf(false)
    }

    val cameraPositionState =
        rememberCameraPositionState {

            position = CameraPosition.fromLatLngZoom(
                posicion,
                15f
            )
        }

    val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(activity)

    val launcher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->

                        if (location != null) {

                            posicion = LatLng(
                                location.latitude,
                                location.longitude
                            )

                            cameraPositionState.position =
                                CameraPosition.fromLatLngZoom(
                                    posicion,
                                    15f
                                )

                            mostrarMapa = true
                        }
                    }
            }
        }

    // SI AÚN NO SE MUESTRA EL MAPA
    if (!mostrarMapa) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),

            verticalArrangement =
                Arrangement.Center,

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            // BOTÓN CAJAMARCA
            Button(
                onClick = {

                    posicion = cajamarca

                    cameraPositionState.position =
                        CameraPosition.fromLatLngZoom(
                            cajamarca,
                            15f
                        )

                    mostrarMapa = true
                },

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text("Plaza de Armas Cajamarca")
            }

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            // BOTÓN UBICACIÓN ACTUAL
            Button(

                onClick = {

                    if (
                        ContextCompat.checkSelfPermission(
                            activity,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {

                        fusedLocationClient.getCurrentLocation(
                            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                            null
                        ).addOnSuccessListener { location ->

                            if (location != null) {

                                posicion = LatLng(
                                    location.latitude,
                                    location.longitude
                                )

                                cameraPositionState.position =
                                    CameraPosition.fromLatLngZoom(
                                        posicion,
                                        15f
                                    )

                                mostrarMapa = true
                            }
                        }

                    } else {

                        launcher.launch(
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    }
                },

                modifier =
                    Modifier.fillMaxWidth()

            ) {

                Text("Mi ubicación actual")
            }
        }

    } else {

        // MAPA
        GoogleMap(
            modifier = Modifier.fillMaxSize(),

            cameraPositionState =
                cameraPositionState
        ) {

            Marker(
                state = MarkerState(
                    position = posicion
                ),

                title = "Ubicación"
            )
        }
    }
}