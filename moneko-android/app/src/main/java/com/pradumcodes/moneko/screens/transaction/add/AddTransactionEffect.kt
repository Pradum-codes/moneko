package com.pradumcodes.moneko.screens.transaction.add

sealed interface AddTransactionEffect {

    data object NavigateBack : AddTransactionEffect

    data class ShowSnackbar(
        val message: String
    ) : AddTransactionEffect
}