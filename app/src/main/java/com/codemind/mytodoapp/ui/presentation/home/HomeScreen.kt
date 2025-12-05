package com.codemind.mytodoapp.ui.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.codemind.mytodoapp.modals.todo.Todo
import com.codemind.mytodoapp.modals.todo.UserTodoResponse
import com.codemind.mytodoapp.ui.presentation.todo_add.TodoAddScreenRoute
import com.codemind.mytodoapp.utils.Constants
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/*
 * Copyright (c) $today.year Codemind Studio.
 *
 * All rights reserved.
 *
 * This software and associated documentation files (the "Software") are
 * the confidential and proprietary information of Codemind Studio.
 *
 * Unauthorized copying, modification, distribution, reverse engineering,
 * sublicensing, or any form of commercial or non-commercial use, in whole
 * or in part, is strictly prohibited without a valid written license
 * agreement from Codemind Studio.
 *
 * This Software is protected under applicable intellectual property and
 * copyright laws. All copies must retain this notice and all other
 * proprietary markings of Codemind Studio.
 *
 * Disclaimer:
 * This Software is provided "AS IS," without warranty of any kind,
 * express or implied, including but not limited to warranties of
 * merchantability, fitness for a particular purpose, or non-infringement.
 * In no event shall Codemind Studio be liable for any claim, damages,
 * or other liability, whether in an action of contract, tort, or otherwise,
 * arising from, out of, or in connection with the Software or the use
 * or other dealings in the Software.
 *
 * Private Product – Not for public release.
 */


class HomeScreenRoute : Screen {
    @Composable
    override fun Content() {
        HomeScreen()
    }

}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {

    val navigator = LocalNavigator.currentOrThrow
    var isLoading by remember { mutableStateOf(false) }
    var todoList by remember { mutableStateOf(emptyList<Todo>()) }


    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                }
            )
        }
        install(Logging) {
            level = LogLevel.ALL
        }
    }

    LaunchedEffect(Unit) {
        isLoading = true
        val response = client.get("https://dummyjson.com/todos/user/${Constants.USER_ID}")
            .body<UserTodoResponse>()
        todoList = response.todos
        isLoading = false
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (!isLoading && todoList.isNotEmpty()) {
            LazyColumn(Modifier.fillMaxSize()) {
                items(todoList) {
                    TodoItem(todoText = it.todo, isChecked = it.completed) { isChecked ->

                    }
                }
            }
        }
        if (!isLoading && todoList.isEmpty()) {
            Text(
                "No ToDo Item Added Currently",
                style = MaterialTheme.typography.labelMedium,
            )
        }


        if (isLoading) {
            Text(
                "Loading...",
                style = MaterialTheme.typography.labelMedium,
            )
        }



        FloatingActionButton(
            onClick = {
                navigator.push(TodoAddScreenRoute())
            },
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Text(text = "Add")
        }

    }

}


@Composable
fun TodoItem(todoText: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    var isCheckboxChecked by remember { mutableStateOf(isChecked) }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(todoText, style = MaterialTheme.typography.labelMedium)
        Checkbox(
            checked = isCheckboxChecked,
            onCheckedChange = {
                isCheckboxChecked = it
                onCheckedChange(it)
            },
        )
    }
}