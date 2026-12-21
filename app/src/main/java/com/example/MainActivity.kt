package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.ktrpos.lite.KtrPosApplication
import com.ktrpos.lite.ui.navigation.KtrPosAppScaffold
import com.ktrpos.lite.ui.theme.KtrPosLiteTheme
import com.ktrpos.lite.ui.viewmodel.KtrPosViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: KtrPosViewModel by viewModels {
        val app = application as KtrPosApplication
        KtrPosViewModel.Factory(app.repository, app.storePreferences)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KtrPosLiteTheme {
                KtrPosAppScaffold(viewModel = viewModel)
            }
        }
    }
}
