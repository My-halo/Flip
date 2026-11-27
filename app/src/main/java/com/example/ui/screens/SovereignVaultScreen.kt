package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ui.MainViewModel

@Composable
fun SovereignVaultScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    SafeDropScreen(
        viewModel = viewModel,
        modifier = modifier
    )
}
