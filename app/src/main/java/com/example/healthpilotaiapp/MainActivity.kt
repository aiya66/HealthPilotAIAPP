package com.example.healthpilotaiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.healthpilotaiapp.ui.home.HealthPilotHome
import com.example.healthpilotaiapp.ui.theme.HealthPilotAIAPPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HealthPilotAIAPPTheme {
                HealthPilotHome()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HealthPilotPreview() {
    HealthPilotAIAPPTheme {
        HealthPilotHome()
    }
}
