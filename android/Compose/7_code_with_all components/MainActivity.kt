
package com.example.composecomponents

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ComposeComponentsScreen()
            }
        }
    }
}

@Composable
fun ComposeComponentsScreen() {

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var showPassword by remember { mutableStateOf(false) }

    var isChecked by remember { mutableStateOf(false) }
    var selectedGender by remember { mutableStateOf("Male") }
    var isEnabled by remember { mutableStateOf(false) }

    var buttonMessage by remember { mutableStateOf("Welcome!") }

    val options = listOf(
        "Column",
        "Row",
        "LazyColumn",
        "TextField",
        "OutlinedTextField",
        "Password Field",
        "Checkbox",
        "RadioButton",
        "Switch",
        "Filled Button",
        "Outlined Button",
        "Text Button"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Compose Components Demo",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        // LazyColumn makes the screen scrollable
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Column
            item {
                Column {
                    Text(
                        text = "Column",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Items arranged vertically")

                    Text("First Item")
                    Text("Second Item")
                    Text("Third Item")
                }
            }

            // Row
            item {
                Column {
                    Text(
                        text = "Row",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Left")
                        Text("Center")
                        Text("Right")
                    }
                }
            }

            // TextField
            item {
                Column {
                    Text(
                        text = "TextField",
                        style = MaterialTheme.typography.titleMedium
                    )

                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Enter Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // OutlinedTextField
            item {
                Column {
                    Text(
                        text = "OutlinedTextField",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Enter Email") },
                        placeholder = { Text("example@gmail.com") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // Password Field
            item {
                Column {
                    Text(
                        text = "Password Field",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    showPassword = !showPassword
                                }
                            ) {
                                Text(
                                    if (showPassword) "Hide"
                                    else "Show"
                                )
                            }
                        }
                    )
                }
            }

            // Checkbox
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = {
                            isChecked = it
                        }
                    )

                    Text("Accept Terms and Conditions")
                }
            }

            // RadioButton
            item {
                Column {
                    Text(
                        text = "RadioButton",
                        style = MaterialTheme.typography.titleMedium
                    )

                    val genders = listOf("Male", "Female", "Other")

                    genders.forEach { gender ->

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected = selectedGender == gender,
                                onClick = {
                                    selectedGender = gender
                                }
                            )

                            Text(gender)
                        }
                    }
                }
            }

            // Switch
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Enable Notifications")

                    Switch(
                        checked = isEnabled,
                        onCheckedChange = {
                            isEnabled = it
                        }
                    )
                }
            }

            // Filled Button
            item {
                Column {
                    Text(
                        text = "Filled Button",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Button(
                        onClick = {
                            buttonMessage = "Filled Button Clicked!"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Submit")
                    }
                }
            }

            // Outlined Button
            item {
                Column {
                    Text(
                        text = "Outlined Button",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedButton(
                        onClick = {
                            buttonMessage = "Outlined Button Clicked!"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel")
                    }
                }
            }

            // Text Button
            item {
                Column {
                    Text(
                        text = "Text Button",
                        style = MaterialTheme.typography.titleMedium
                    )

                    TextButton(
                        onClick = {
                            buttonMessage = "Text Button Clicked!"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Learn More")
                    }
                }
            }

            // Button Result
            item {
                Text(
                    text = buttonMessage,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // LazyColumn with dynamic items
            item {
                Text(
                    text = "LazyColumn - Dynamic List",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(options) { option ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "Compose",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
