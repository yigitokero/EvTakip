package com.yigitokero.evtakip.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.EvTakipApplication

inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline build: (AppContainer) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
            as EvTakipApplication
        build(application.container)
    }
}
