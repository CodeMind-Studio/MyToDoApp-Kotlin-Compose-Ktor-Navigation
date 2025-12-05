package com.codemind.mytodoapp.modals.todo


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Todo(
    @SerialName("completed")
    val completed: Boolean = false, // false
    @SerialName("id")
    val id: Int = 0, // 47
    @SerialName("todo")
    val todo: String = "", // Learn Javascript
    @SerialName("userId")
    val userId: Int = 0 // 1
)