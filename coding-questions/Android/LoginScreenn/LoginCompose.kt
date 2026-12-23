package com.example.testcomposeapplication.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.testcomposeapplication.R

@Composable
fun LoginCompose(modifier: Modifier) {
    var username by rememberSaveable() { mutableStateOf("") }
    var password by rememberSaveable() { mutableStateOf("") }


    Column(modifier= Modifier.fillMaxSize() , horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {

        Image(
            modifier= Modifier.size(100.dp, 100.dp),
            painter = painterResource(R.drawable.view),
            contentDescription = "Logo image",
            contentScale = ContentScale.Fit
            )

        OutlinedTextField(
            modifier= Modifier.fillMaxWidth().padding(end = 10.dp, start = 10.dp, top = 10.dp),
            value = username,
            onValueChange = {username = it},
            placeholder = {Text(text = "Enter username")}
        )
        Spacer(modifier= Modifier.padding(top = 25.dp))

        OutlinedTextField(
            modifier= Modifier.fillMaxWidth().padding(end = 10.dp, start = 10.dp),
            value = password,
            onValueChange = {password = it},
            placeholder = {Text(text = "Enter password")},
            visualTransformation =  PasswordVisualTransformation()

        )
        Spacer(modifier= Modifier.padding(top = 25.dp))

        Button(
            modifier= Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp),
            onClick = {}) {
            Text(text = "Login")
        }
    }
}