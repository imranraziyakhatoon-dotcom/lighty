@file:OptIn(ExperimentalFoundationApi::class)

package com.imranalam.kharchabook

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private fun money(value: Double) = "₹" + String.format("%,.2f", value)

@Composable
fun HomeScreen(store: Store) {
    var list by remember { mutableStateOf(store.load()) }
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Kharcha?>(null) }
    var deleting by remember { mutableStateOf<Kharcha?>(null) }

    fun update(newList: List<Kharcha>) {
        list = newList
        store.save(newList)
    }

    val month = LocalDate.now().toString().take(7)
    val shown = list.filter { it.title.contains(query, ignoreCase = true) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editing = Kharcha(0L, "", 0.0, LocalDate.now().toString()) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Naya Kharcha") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp)
                    .clip(RoundedCornerShape(28.dp)).background(Gradient).padding(24.dp)
            ) {
                Text("Is mahine ka kharcha", color = Color.White)
                Text(
                    money(list.filter { it.date.startsWith(month) }.sumOf { it.amount }),
                    color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold
                )
                Text("Total: " + money(list.sumOf { it.amount }), color = Color.White)
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                shape = RoundedCornerShape(20.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Kharcha dhundo") }
            )
            if (shown.isEmpty()) {
                Text("Abhi koi kharcha nahi hai", Modifier.align(Alignment.CenterHorizontally).padding(32.dp))
            }
            LazyColumn(
                contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shown, key = { it.id }) { item ->
                    Card(
                        Modifier.fillMaxWidth().animateItemPlacement().clickable { editing = item },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.Bold)
                                Text(item.date, fontSize = 12.sp)
                            }
                            Text(money(item.amount), fontWeight = FontWeight.Bold)
                            IconButton(onClick = { deleting = item }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { item ->
        EditDialog(item, onClose = { editing = null }) { saved ->
            update(
                if (item.id == 0L) listOf(saved.copy(id = System.currentTimeMillis())) + list
                else list.map { if (it.id == saved.id) saved else it }
            )
            editing = null
        }
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete karein?") },
            text = { Text(item.title) },
            confirmButton = {
                TextButton(onClick = {
                    update(list.filter { it.id != item.id })
                    deleting = null
                }) { Text("Haan") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Nahi") } }
        )
    }
}

@Composable
private fun EditDialog(item: Kharcha, onClose: () -> Unit, onSave: (Kharcha) -> Unit) {
    var title by remember { mutableStateOf(item.title) }
    var amount by remember {
        mutableStateOf(if (item.amount == 0.0) "" else item.amount.toBigDecimal().toPlainString())
    }
    val value = amount.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (item.id == 0L) "Naya Kharcha" else "Kharcha Badlo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Kis cheez par?") }, singleLine = true)
                OutlinedTextField(
                    amount, { amount = it }, label = { Text("Kitne rupaye?") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && value != null && value > 0 && value.isFinite(),
                onClick = { onSave(item.copy(title = title.trim(), amount = value ?: 0.0)) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } }
    )
}
