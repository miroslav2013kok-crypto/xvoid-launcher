package com.xvoid.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

const val MC_PACKAGE = "com.mojang.minecraftpe"
const val SERVER_NAME = "XVOID"
const val SERVER_IP = "xvoid.pley.kik"
const val SERVER_PORT = 19132

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LauncherScreen(
                    isInstalled = { isMinecraftInstalled() },
                    onPlay = { joinServer() },
                    onInstall = { openPlayStore() }
                )
            }
        }
    }

    private fun isMinecraftInstalled(): Boolean = try {
        packageManager.getPackageInfo(MC_PACKAGE, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    private fun joinServer() {
        val connect = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("minecraft://connect/?serverUrl=$SERVER_IP&serverPort=$SERVER_PORT")
        ).setPackage(MC_PACKAGE)

        val addServer = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("minecraft://?addExternalServer=$SERVER_NAME|$SERVER_IP:$SERVER_PORT")
        ).setPackage(MC_PACKAGE)

        val launch = packageManager.getLaunchIntentForPackage(MC_PACKAGE)

        try {
            startActivity(connect)
        } catch (e: Exception) {
            try {
                startActivity(addServer)
            } catch (e2: Exception) {
                launch?.let { startActivity(it) }
            }
        }
    }

    private fun openPlayStore() {
        startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$MC_PACKAGE"))
        )
    }
}

@Composable
fun LauncherScreen(
    isInstalled: () -> Boolean,
    onPlay: () -> Unit,
    onInstall: () -> Unit
) {
    var installed by remember { mutableStateOf(isInstalled()) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(SERVER_NAME, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("$SERVER_IP:$SERVER_PORT")
        Spacer(Modifier.height(32.dp))

        if (installed) {
            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth()) {
                Text("Играть")
            }
        } else {
            Text("Minecraft Bedrock не найден")
            Spacer(Modifier.height(12.dp))
            Button(onClick = onInstall, modifier = Modifier.fillMaxWidth()) {
                Text("Установить из Google Play")
            }
            TextButton(onClick = { installed = isInstalled() }) {
                Text("Проверить снова")
            }
        }
    }
}
