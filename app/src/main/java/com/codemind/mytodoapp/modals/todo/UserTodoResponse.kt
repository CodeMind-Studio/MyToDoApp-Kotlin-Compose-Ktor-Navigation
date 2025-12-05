package com.codemind.mytodoapp.modals.todo


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserTodoResponse(
    @SerialName("limit")
    val limit: Int = 0, // 2
    @SerialName("skip")
    val skip: Int = 0, // 0
    @SerialName("todos")
    val todos: List<Todo> = listOf(),
    @SerialName("total")
    val total: Int = 0 // 2
)