package com.turkoglu.ezanvaktiapp

import androidx.compose.ui.window.ComposeUIViewController
import com.turkoglu.ezanvaktiapp.di.initKoinIos

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoinIos()
    }
) {
    App()
}
