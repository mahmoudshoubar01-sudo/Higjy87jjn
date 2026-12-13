package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.repository.StoreRepository
import com.example.ui.AtelierApp
import com.example.ui.StoreViewModel
import com.example.ui.theme.AtelierTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = StoreRepository(database.storeDao())

        setContent {
            AtelierTheme {
                val storeViewModel: StoreViewModel = viewModel(
                    factory = StoreViewModel.Factory(repository)
                )
                AtelierApp(viewModel = storeViewModel)
            }
        }
    }
}
