package br.utfpr.frequenciawear.presentation

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text

class MainActivity : ComponentActivity() {

    private lateinit var sensorManager: SensorManager
    private var humiditySensor: Sensor? = null
    private var sensorListener: SensorEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        humiditySensor = sensorManager.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY)

        setContent {
            val humidity = remember { mutableStateOf(Float.NaN) }
            val alertVisible = remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        event?.values?.firstOrNull()?.let { value ->
                            humidity.value = value
                            alertVisible.value = value < 15f
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }
                sensorListener = listener
                humiditySensor?.let {
                    sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
                }
            }

            DisposableEffect(Unit) {
                onDispose {
                    sensorListener?.let { sensorManager.unregisterListener(it) }
                }
            }

            MaterialTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (humiditySensor == null) {
                            Text(text = "Sensor de umidade não disponível")
                        } else {
                            Text(
                                text = if (humidity.value.isNaN()) "Aguardando leitura..."
                                else "Umidade: ${"%.1f".format(humidity.value)}%"
                            )
                        }
                    }

                    if (alertVisible.value) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.6f))
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                ) {
                                    Text(text = "Alerta de Umidade")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Umidade baixa: ${"%.1f".format(humidity.value)}%.\nAtenção: abaixo de 15%."
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(onClick = { alertVisible.value = false }) {
                                        Text(text = "OK")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
