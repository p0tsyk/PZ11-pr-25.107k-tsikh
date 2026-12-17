package com.example.pz11_pr_25107k_tsikh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.pz11_pr_25107k_tsikh.ui.TaskScreen
import com.example.pz11_pr_25107k_tsikh.ui.theme.PZ11pr25107ktsikhTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PZ11pr25107ktsikhTheme {
                TaskScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
