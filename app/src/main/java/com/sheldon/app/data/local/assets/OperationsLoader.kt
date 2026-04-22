package com.sheldon.app.data.local.assets

import android.content.Context
import com.google.gson.Gson
import com.sheldon.app.data.dto.EquationsWrapper
import com.sheldon.app.domain.model.Operation
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OperationsLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val gson = Gson()

    private val operations: List<Operation> by lazy {
        val json = context.assets
            .open("equations.json")
            .bufferedReader()
            .use { it.readText() }
        val wrapper = gson.fromJson(json, EquationsWrapper::class.java)
        wrapper.equations.map { it.toDomain() }
    }

    fun load(): List<Operation> = operations
}
