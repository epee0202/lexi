package com.epee0202.lexi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.epee0202.lexi.AppContainer

class LexiViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.repository, container.ttsManager) as T

            modelClass.isAssignableFrom(GrammarViewModel::class.java) ->
                GrammarViewModel(container.repository, container.ttsManager) as T

            modelClass.isAssignableFrom(FlashcardViewModel::class.java) ->
                FlashcardViewModel(container.repository, container.ttsManager) as T

            modelClass.isAssignableFrom(Part5ViewModel::class.java) ->
                Part5ViewModel(container.repository, container.ttsManager) as T

            modelClass.isAssignableFrom(Part6ViewModel::class.java) ->
                Part6ViewModel(container.repository, container.ttsManager) as T

            modelClass.isAssignableFrom(Part7ViewModel::class.java) ->
                Part7ViewModel(container.repository, container.ttsManager) as T

            modelClass.isAssignableFrom(WeaknessReviewViewModel::class.java) ->
                WeaknessReviewViewModel(container.repository, container.ttsManager) as T

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
