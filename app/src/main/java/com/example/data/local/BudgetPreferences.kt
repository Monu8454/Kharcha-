package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kharchaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kharcha_preferences"
)

class BudgetPreferences(private val context: Context) {

    private val monthlyBudgetKey = doublePreferencesKey("monthly_budget_limit")

    val monthlyBudgetFlow: Flow<Double?> = context.kharchaDataStore.data.map { prefs ->
        val value = prefs[monthlyBudgetKey]
        if (value != null && value > 0.0) value else null
    }

    suspend fun saveMonthlyBudget(amount: Double) {
        context.kharchaDataStore.edit { prefs ->
            if (amount > 0.0) {
                prefs[monthlyBudgetKey] = amount
            } else {
                prefs.remove(monthlyBudgetKey)
            }
        }
    }

    suspend fun clearMonthlyBudget() {
        context.kharchaDataStore.edit { prefs ->
            prefs.remove(monthlyBudgetKey)
        }
    }
}
