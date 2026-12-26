package com.ikdhun.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ikdhun.app.navigation.IkdhunApp
import com.ikdhun.app.ui.theme.IkdhunTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IkdhunTheme {
                IkdhunApp()
            }
        }
    }
}
