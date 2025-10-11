/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package br.edu.utfpr.saudacaowearos.presentation

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.tooling.preview.devices.WearDevices
import br.edu.utfpr.saudacaowearos.R
import kotlinx.coroutines.delay
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    @SuppressLint("ObsoleteSdkInt")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this, arrayOf(
                        Manifest.permission.POST_NOTIFICATIONS
                    ),
                    1001
                )
            }
        }

        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            WearApp()
            WearReminderWater(this)
        }
    }
}

fun obterSaudacaoUsuario(time: LocalTime): String {
    return when (time.hour) {
        in 0..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
}


@Composable
fun WearApp() {
    var hora by remember {
        mutableStateOf(
            LocalTime.now()
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            hora = LocalTime.now()
            delay(1000L)
        }
    }
    val saudacao = obterSaudacaoUsuario(hora)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp), contentAlignment = Alignment.Center

    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = saudacao,
                style = MaterialTheme.typography.title3
            )
            Text(text = "Agora são", style = MaterialTheme.typography.caption2)
            Spacer(modifier = Modifier.height(4.dp))

            val displayHour = String.format("%02d:%02d:%02d", hora.hour, hora.minute, hora.second)

            Text(
                text = displayHour,
                style = MaterialTheme.typography.display3
            )
        }
    }
}

@Composable
fun WearReminderWater(context: Context) {
    var time by remember {
        mutableStateOf(LocalTime.now())
    }
    var notified by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        val channelId = "water_channel"
        val channelName = "Water Channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        if (manager.getNotificationChannel(channelId) == null) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }
        val TRIGGER_MINUTE = 51

        while (true) {
            time = LocalTime.now()
            if (time.minute == TRIGGER_MINUTE && !notified) {
                val notification = NotificationCompat.Builder(context, channelId)
                    .setContentTitle("Hora de se hidratar")
                    .setContentText("Bora tomar um copo d'água?")
                    .setSmallIcon(R.drawable.ic_water)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .build()
                manager.notify(1, notification)
                notified = true
            }
            if (time.minute != TRIGGER_MINUTE) {
                notified = false
            }
            delay(1000L)
        }
    }

}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp()
}