package com.pradumcodes.moneko.screens.home

sealed interface HomeScreenEvent {
    data object TransactionClicked : HomeScreenEvent
}