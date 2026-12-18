package com.example.datingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.datingapp.app.DatingAppRoot
import com.example.datingapp.app.theme.DatingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DatingTheme {
                DatingAppRoot()
            }
        }
    }
}
