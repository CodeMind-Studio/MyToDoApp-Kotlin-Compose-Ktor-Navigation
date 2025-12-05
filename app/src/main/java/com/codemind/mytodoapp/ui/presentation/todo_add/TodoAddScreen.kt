package com.codemind.mytodoapp.ui.presentation.todo_add

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.codemind.mytodoapp.modals.add_todo.AddTodoRequest
import com.codemind.mytodoapp.utils.Constants
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.logging.Logger
import kotlinx.coroutines.launch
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


class TodoAddScreenRoute : Screen {
    @Composable
    override fun Content() {
        TodoAddScreen()
    }

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoAddScreen() {

    val navigator = LocalNavigator.currentOrThrow

    val context = LocalContext.current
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

    var isLoading by remember { mutableStateOf(false) }
    var todoText by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()




    Column(Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Text("Add Todo", style = MaterialTheme.typography.titleMedium)
            },
            navigationIcon = {
                IconButton(onClick = {
                    navigator.pop()
                }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }

            }
        )
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                OutlinedTextField(
                    value = todoText,
                    onValueChange = {
                        todoText = it
                    },
                    label = { Text("Todo") }
                )
                Spacer(Modifier.height(8.dp))
                Button(enabled = !isLoading, onClick = {
                    if (todoText.isEmpty()) {
                        Toast.makeText(context, "Please enter todo", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        val res = client.post("https://dummyjson.com/todos/add") {
                            header(
                                "Content-Type",
                                "application/json"
                            )
                            setBody(
                                AddTodoRequest(
                                    todo = todoText,
                                    userId = Constants.USER_ID,
                                    completed = false
                                )
                            )
                        }.body<AddTodoRequest>()
                        if (res.todo.isNotEmpty()){
                            isLoading = false
                            Toast.makeText(context, "Todo added successfully", Toast.LENGTH_SHORT)
                                .show()
                        }

                    }

                }) {
                    Text("Continue")
                }
            }
        }
    }


}