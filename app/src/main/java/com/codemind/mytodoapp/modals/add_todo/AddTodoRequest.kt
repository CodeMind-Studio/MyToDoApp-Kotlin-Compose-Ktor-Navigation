package com.codemind.mytodoapp.modals.add_todo


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddTodoRequest(
    @SerialName("completed")
    val completed: Boolean = false, // false
    @SerialName("todo")
    val todo: String = "", // Use DummyJSON in the project
    @SerialName("userId")
    val userId: Int = 0 // 5
)