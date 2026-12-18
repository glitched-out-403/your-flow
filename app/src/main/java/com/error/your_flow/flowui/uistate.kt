package com.error.your_flow.flowui

sealed interface uistate<out T> {
    data object Loading: uistate<Nothing>
    data class Success<T>(val data: T) : uistate<T>
    data class Error(val message: String): uistate<Nothing>
}