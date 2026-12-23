package com.example.testcomposeapplication.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.testcomposeapplication.R

@Composable
fun ProfileCompose(modifier: Modifier) {

    var name by rememberSaveable() { mutableStateOf("") }
    var email by rememberSaveable() { mutableStateOf("") }
    var age by rememberSaveable() { mutableStateOf("") }
    var address by rememberSaveable() { mutableStateOf("") }

    Column(modifier= Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Column(modifier= Modifier.padding(top = 10.dp)) {
           Image(
               modifier= Modifier.size(100.dp, 100.dp),
               painter = painterResource(R.drawable.view),
               contentDescription = "Profile pic",
               contentScale = ContentScale.Fit)
        }

        Spacer(modifier= Modifier.size(10.dp))

        OutlinedTextField(
            modifier= Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp),
            value = name,
            onValueChange = {name = it},
            placeholder = {Text("Enter name")})

        Spacer(modifier= Modifier.size(10.dp))

        OutlinedTextField(
            modifier= Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp),
            value = email,
            onValueChange = {email = it},
            placeholder = {Text("Enter email")},
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

        Spacer(modifier= Modifier.size(10.dp))

        OutlinedTextField(
            modifier= Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp),
            value = age,
            onValueChange = {age = it},
            placeholder = {Text("Enter age")})

        Spacer(modifier= Modifier.size(10.dp))

        OutlinedTextField(
            modifier= Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp),
            value = age,
            onValueChange = {age = it},
            placeholder = {Text("Enter age")},
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
             )

        Spacer(modifier= Modifier.size(10.dp))

        Button(modifier= Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp),
            onClick = {}) {
            Text("Save Profile")
        }
    }
}