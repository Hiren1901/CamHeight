package com.example.camheight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.camheight.navigation.AppNavigation
import com.example.camheight.screens.CameraWithGridScreen
import com.example.camheight.screens.PaperDetectionScreen
import com.example.camheight.ui.theme.CamHeightTheme


class MainActivity : ComponentActivity() {
    companion object {
        init {
            System.loadLibrary("opencv_java4")
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        installSplashScreen()

        setContent {
            CamHeightTheme {

                Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
//                    onBoardingScreen(events = {})
//                    AppNavigation()
                    PaperDetectionScreen()
                }

            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CamHeightTheme {
        Greeting("Android")
    }
}