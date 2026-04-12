package com.medianexus.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medianexus.ui.theme.DarkColorScheme

data class PreviewItem(
    val filename: String,
    val isWrongDate: Boolean,
    val currentDate: String,
    val newDate: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreenUI(
    items: List<PreviewItem>,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onStart: () -> Unit
) {
    var onlyDifferences by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Preview", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E2124))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = onCancel,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkColorScheme.primary, contentColor = Color.Black)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onStart,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkColorScheme.primary, contentColor = Color.Black)
                    ) {
                        Text("Start")
                    }
                }
            }
        },
        containerColor = Color(0xFF1E2124) // Slightly lighter than black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Controls row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Only differences", color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = onlyDifferences,
                        onCheckedChange = { onlyDifferences = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkColorScheme.primary,
                            checkedTrackColor = DarkColorScheme.primary.copy(alpha = 0.5f)
                        )
                    )
                }
                Row {
                    Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = DarkColorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Default.SyncAlt, contentDescription = "Sort", tint = DarkColorScheme.primary)
                }
            }

            Text(
                "Files count:${items.size}",
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Divider(color = Color.Gray, modifier = Modifier.padding(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(items) { item ->
                    PreviewListItem(item)
                }
            }
        }
    }
}

@Composable
fun PreviewListItem(item: PreviewItem) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color.DarkGray)
                    ) {
                        // Thumbnail placeholder
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(item.filename, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        if (item.isWrongDate) {
                            Text("Wrong date", color = Color.Red, fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        }
                    }
                }
                Row {
                    Icon(Icons.Default.DateRange, contentDescription = "Edit Date", tint = Color.Gray) // Replace with custom icon if available
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = DarkColorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Text("Current ", color = Color.White, modifier = Modifier.width(60.dp))
                Text(item.currentDate, color = Color.White)
            }
            Row {
                Text("New ", color = Color.White, modifier = Modifier.width(60.dp))
                Text(item.newDate, color = Color.White)
            }
        }
    }
}
