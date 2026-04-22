package com.sheldon.app.data.dto

import com.sheldon.app.domain.model.Operation

data class EquationsWrapper(
    val equations: List<OperationDto>
)

data class OperationDto(
    val id: Int,
    val expression: String,
    val levels: List<Int>,
    val valid: Int,
    val invalid: List<Int>
) {
    fun toDomain(): Operation = Operation(
        id            = id,
        expression    = expression,
        correctAnswer = valid,
        wrongAnswers  = invalid,
        levels        = levels
    )
}
