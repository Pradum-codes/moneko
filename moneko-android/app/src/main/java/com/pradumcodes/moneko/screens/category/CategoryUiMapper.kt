package com.pradumcodes.moneko.screens.category

import com.pradumcodes.moneko.R
import com.pradumcodes.moneko.data.local.entity.CategoryEntity
import com.pradumcodes.moneko.screens.transaction.add.Category

fun CategoryEntity.toUiCategory(): Category {
    return Category(
        id = id,
        name = name,
        icon = mapCategoryIcon(icon)
    )
}

private fun mapCategoryIcon(iconName: String?): Int {
    return when (iconName) {
        "cat_food" -> R.drawable.cat_food
        "cat_transport" -> R.drawable.cat_transport
        "cat_groceries" -> R.drawable.cat_groceries
        "cat_rent" -> R.drawable.cat_rent
        "cat_utilities" -> R.drawable.cat_utilities
        "cat_entertainment" -> R.drawable.cat_entertainment
        "cat_health" -> R.drawable.cat_health
        "cat_salary" -> R.drawable.cat_salary
        "cat_pocket_money" -> R.drawable.cat_pocket_money
        "cat_business" -> R.drawable.cat_business
        "cat_interest" -> R.drawable.cat_interest
        else -> R.drawable.moenko_logo
    }
}