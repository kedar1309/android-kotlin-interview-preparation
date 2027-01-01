package com.example.testcomposeapplication.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ProductListData(var name : String, var desc : String, var date: String ){}


@Composable
fun ProductList(modifier: Modifier){
    var list = remember { getDummyproducts() }
    var showDialog by remember { mutableStateOf(false) }
    var noteTitle by remember { mutableStateOf("") }
    var noteDescription by remember { mutableStateOf("") }

    Column() {
        Button(modifier= Modifier.fillMaxWidth(). padding(top = 100.dp), onClick = { showDialog = true}) {Text(text = "Add Notes") }
        Spacer(modifier= Modifier.height(30.dp))
        LazyColumn(modifier= Modifier.padding( start = 10.dp)) {
            items(items = list){
                Text(modifier = Modifier.padding(start = 10.dp) , text = it.name, fontSize = 18.sp , fontWeight = FontWeight.Bold )
                Text(modifier = Modifier.padding(start = 10.dp),text = it.desc,  fontSize = 16.sp )
                Text(modifier = Modifier.padding(start = 10.dp),text =  it.date, fontSize = 15.sp)
                Spacer(modifier= Modifier.height(30.dp))
            }
        }

        // Dialog
        if (showDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDialog = false
                },
                title = {
                    Text(text = "Add New Note")
                },
                text = {
                    Column {
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            label = { Text("Title") }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = noteDescription,
                            onValueChange = { noteDescription = it },
                            label = { Text("Description") }
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            // Add note logic here
                            if (noteTitle.isNotBlank() && noteDescription.isNotBlank()) {
                                list.add(
                                    ProductListData(
                                        name = noteTitle,
                                        desc = noteDescription,
                                        date = "Today"
                                    )
                                )

                                showDialog = false
                                noteTitle = ""
                                noteDescription = ""
                            }
                        }
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }

}


fun getDummyproducts(): MutableList<ProductListData>{
    var temp = mutableListOf<ProductListData>()
    temp.add(ProductListData("Shopping List", "Buy milk, bread and vegetables", "Today"))
    temp.add(ProductListData("Meeting Notes", "Discuss project milestones and deadlines", "Dec 28"))
    temp.add(ProductListData("Weekend Plans", "Visit the park with family", "Dec 30"))
    return temp

}