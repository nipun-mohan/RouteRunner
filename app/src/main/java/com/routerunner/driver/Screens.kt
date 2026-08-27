package com.routerunner.driver

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.routerunner.driver.domain.model.DeliveryStatus
import com.routerunner.driver.domain.model.DeliveryStop
import com.routerunner.driver.presentation.DriverUiState
import com.routerunner.driver.presentation.DriverViewModel

@Composable
fun LoginScreen(error: Boolean, onLogin: (String, String) -> Unit) {
    var driverId by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primary) {
            Icon(Icons.Default.LocalShipping, null, Modifier.padding(14.dp).size(34.dp), Color.White)
        }
        Spacer(Modifier.height(24.dp))
        Text("RouteRunner", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Driver delivery app", color = Color.Gray)
        Spacer(Modifier.height(36.dp))
        OutlinedTextField(driverId, { driverId = it }, Modifier.fillMaxWidth(), label = { Text("Driver ID") }, leadingIcon = { Icon(Icons.Default.Badge, null) }, singleLine = true)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(pin, { pin = it }, Modifier.fillMaxWidth(), label = { Text("4-digit PIN") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        if (error) Text("Enter a driver ID and at least 4 PIN characters.", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
        Button({ onLogin(driverId, pin) }, Modifier.fillMaxWidth().height(54.dp)) { Text("Start shift") }
        Text("Demo: any driver ID and 4+ character PIN", Modifier.padding(top = 14.dp).align(Alignment.CenterHorizontally), color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun DriverNavigation(vm: DriverViewModel, state: DriverUiState) {
    val nav = rememberNavController()
    NavHost(nav, "route") {
        composable("route") { RouteScreen(state) { id -> vm.selectStop(id); nav.navigate("stop/$id") } }
        composable("stop/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            StopScreen(state, vm::scanNext, { vm.complete(DeliveryStatus.ATTEMPTED) }, { nav.popBackStack() }, { nav.navigate("proof") })
        }
        composable("proof") { ProofScreen(vm) { nav.navigate("route") { popUpTo("route") { inclusive = true } } } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteScreen(state: DriverUiState, openStop: (Int) -> Unit) {
    val done = state.stops.count { it.status != DeliveryStatus.PENDING }
    Scaffold(topBar = { TopAppBar(title = { Column { Text("Today’s route", fontWeight = FontWeight.Bold); Text("DRV-204 · Bengaluru Central", style = MaterialTheme.typography.bodySmall) } }, actions = { IconButton({}) { Icon(Icons.Default.Notifications, null) } }) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("$done of ${state.stops.size} stops complete", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp)); LinearProgressIndicator(if (state.stops.isEmpty()) 0f else done / state.stops.size.toFloat(), Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(8.dp)); Text("${state.stops.sumOf { it.packages.size }} packages · 28 km remaining", color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Stops", Modifier.padding(top = 24.dp, bottom = 6.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(state.stops, key = { it.id }) { stop -> StopCard(stop) { openStop(stop.id) } }
        }
    }
}

@Composable
private fun StopCard(stop: DeliveryStop, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = if (stop.status == DeliveryStatus.PENDING) Color.White else Color(0xFFEAF6EE))) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(12.dp), color = if (stop.status == DeliveryStatus.PENDING) Color(0xFFE8F1F8) else Color(0xFFD7EFDF)) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { if (stop.status == DeliveryStatus.PENDING) Text("${stop.id}", fontWeight = FontWeight.Bold) else Icon(Icons.Default.Check, null, tint = Color(0xFF218548)) }
            }
            Column(Modifier.padding(horizontal = 14.dp).weight(1f)) {
                Text(stop.customer, fontWeight = FontWeight.Bold); Text(stop.address, maxLines = 2, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                Text("${stop.window} · ${stop.packages.size} package${if (stop.packages.size == 1) "" else "s"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopScreen(state: DriverUiState, scanNext: () -> Unit, reportIssue: () -> Unit, back: () -> Unit, proof: () -> Unit) {
    val stop = state.selectedStop ?: return
    val context = LocalContext.current
    Scaffold(topBar = { TopAppBar(title = { Text("Stop ${stop.id} of ${state.stops.size}") }, navigationIcon = { IconButton(back) { Icon(Icons.Default.ArrowBack, null) } }) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Text(stop.customer, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text(stop.address, color = Color.DarkGray); Text("Delivery window ${stop.window}", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp)) }
            item { Button({ context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(stop.address)}"))) }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Navigation, null); Spacer(Modifier.width(8.dp)); Text("Navigate") } }
            if (stop.instructions.isNotBlank()) item { InfoCard(Icons.Default.Info, "Delivery instructions", stop.instructions) }
            item { Text("Packages", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            items(stop.packages) { pkg ->
                val scanned = pkg in state.scannedPackages
                Card(colors = CardDefaults.cardColors(containerColor = if (scanned) Color(0xFFEAF6EE) else Color.White)) { Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(if (scanned) Icons.Default.CheckCircle else Icons.Default.Inventory2, null, tint = if (scanned) Color(0xFF218548) else Color.Gray); Text(pkg, Modifier.padding(start = 12.dp).weight(1f), fontWeight = FontWeight.Medium); Text(if (scanned) "Scanned" else "Pending", style = MaterialTheme.typography.labelMedium) } }
            }
            item {
                OutlinedButton(scanNext, Modifier.fillMaxWidth(), enabled = state.scannedPackages.size < stop.packages.size) { Icon(Icons.Default.QrCodeScanner, null); Spacer(Modifier.width(8.dp)); Text(if (state.scannedPackages.size == stop.packages.size) "All packages scanned" else "Scan next package") }
                Spacer(Modifier.height(8.dp))
                Button(proof, Modifier.fillMaxWidth(), enabled = state.scannedPackages.size == stop.packages.size) { Text("Continue to delivery") }
                TextButton({ reportIssue(); proof() }, Modifier.fillMaxWidth()) { Text("Report delivery issue") }
            }
        }
    }
}

@Composable private fun InfoCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, text: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5DD))) { Row(Modifier.padding(16.dp)) { Icon(icon, null, tint = Color(0xFF9A6500)); Column(Modifier.padding(start = 12.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(text) } } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProofScreen(vm: DriverViewModel, finish: () -> Unit) {
    var recipient by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var photoAdded by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text("Proof of delivery") }) }) { padding ->
        Column(Modifier.padding(padding).padding(20.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Complete delivery", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Record who received the package and add a doorstep photo.", color = Color.Gray)
            OutlinedTextField(recipient, { recipient = it }, Modifier.fillMaxWidth(), label = { Text("Recipient name") }, leadingIcon = { Icon(Icons.Default.Person, null) })
            OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(), label = { Text("Delivery notes (optional)") }, minLines = 3)
            OutlinedButton({ photoAdded = true }, Modifier.fillMaxWidth().height(72.dp)) { Icon(if (photoAdded) Icons.Default.CheckCircle else Icons.Default.AddAPhoto, null); Spacer(Modifier.width(10.dp)); Text(if (photoAdded) "Photo added" else "Add delivery photo") }
            Spacer(Modifier.weight(1f))
            Button({ vm.complete(DeliveryStatus.DELIVERED); finish() }, Modifier.fillMaxWidth().height(54.dp), enabled = recipient.isNotBlank() && photoAdded) { Icon(Icons.Default.Check, null); Spacer(Modifier.width(8.dp)); Text("Confirm delivery") }
        }
    }
}
