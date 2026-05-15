package com.simple.rakthasevaconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyRequestScreen(navController: NavController) {
    var patientName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var hospital by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("High") }
    var expanded by remember { mutableStateOf(false) }
    var urgencyExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    val urgencyLevels = listOf("High", "Critical", "Medium")
    val db = FirebaseFirestore.getInstance()

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Request Sent! 🩸") },
            text = { Text("Your emergency blood request has been sent to all nearby donors.") },
            confirmButton = {
                Button(onClick = { showSuccess = false; navController.navigate("home") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B))) {
                    Text("OK")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("🚨 Emergency Blood Request", fontSize = 22.sp,
            fontWeight = FontWeight.Bold, color = Color(0xFFC0392B))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Fill in the details to alert nearby donors", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(value = patientName, onValueChange = { patientName = it },
            label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(value = bloodGroup, onValueChange = {}, readOnly = true,
                label = { Text("Blood Group Required") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp))
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                bloodGroups.forEach { group ->
                    DropdownMenuItem(text = { Text(group) },
                        onClick = { bloodGroup = group; expanded = false })
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(value = hospital, onValueChange = { hospital = it },
            label = { Text("Hospital Name") }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(value = contact, onValueChange = { contact = it },
            label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = urgencyExpanded, onExpandedChange = { urgencyExpanded = !urgencyExpanded }) {
            OutlinedTextField(value = urgency, onValueChange = {}, readOnly = true,
                label = { Text("Urgency Level") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = urgencyExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp))
            ExposedDropdownMenu(expanded = urgencyExpanded, onDismissRequest = { urgencyExpanded = false }) {
                urgencyLevels.forEach { level ->
                    DropdownMenuItem(text = { Text(level) },
                        onClick = { urgency = level; urgencyExpanded = false })
                }
            }
        }

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMessage, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (patientName.isEmpty() || bloodGroup.isEmpty() || hospital.isEmpty() || contact.isEmpty()) {
                    errorMessage = "Please fill in all fields"
                    return@Button
                }
                isLoading = true
                val request = hashMapOf(
                    "patientName" to patientName,
                    "bloodGroup" to bloodGroup,
                    "hospital" to hospital,
                    "contact" to contact,
                    "urgency" to urgency,
                    "status" to "open"
                )
                db.collection("requests").add(request)
                    .addOnSuccessListener { isLoading = false; showSuccess = true }
                    .addOnFailureListener { isLoading = false; errorMessage = "Failed: ${it.message}" }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B)),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("🚨 Send Emergency Alert", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text("Cancel", color = Color(0xFFC0392B))
        }
    }
}