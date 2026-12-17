package com.example.pz11_pr_25107k_tsikh

/** Максимальная длина названия одной задачи. */
const val MAX_TITLE_LENGTH = 60

/**
 * Модель задачи: уникальный номер, название и состояние выполнения.
 */
data class Task(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)
