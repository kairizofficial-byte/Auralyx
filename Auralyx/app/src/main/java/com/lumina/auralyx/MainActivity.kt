package com.lumina.auralyx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.auralyx.ui.AuralyxApp
import com.lumina.auralyx.ui.theme.AuralyxTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate.onCreate(savedInstanceState)

        setContent {
            AuralyxTheme {
                Surface {
                    AuralyxApp()
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun DefaultPreview() {
    AuralyxTheme {
        Surface {
            AuralyxApp()
        }
    }
}