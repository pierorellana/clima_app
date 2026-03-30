package com.viamatica.climaapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.viamatica.climaapp.env.theme.ClimaAppTheme
import com.viamatica.climaapp.shared.navigation.AppNavigation

@Composable
fun ClimaApp() {
    ClimaAppTheme {
        AppNavigation()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ClimaAppPreview() {
    ClimaApp()
}