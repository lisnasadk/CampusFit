package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CampusFitViewModel by viewModels {
        CampusFitViewModel.Factory(SharedPreferencesCampusFitRepository.create(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val offWhite = Color.parseColor("#F6F7F2")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(offWhite, offWhite),
            navigationBarStyle = SystemBarStyle.light(offWhite, offWhite),
        )
        setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = viewModel)
            }
        }
    }
}
