package com.simple.rakthasevaconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    var requests by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    val isLoggedIn = auth.currentUser != null

    LaunchedEffect(Unit) {
        db.collection("requests")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    requests = snapshot.documents.map { doc ->
                        doc.data?.plus("id" to doc.id) ?: emptyMap()
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🩸 Raktha-Seva Connect",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                actions = {
                    if (isLoggedIn) {
                        TextButton(onClick = {
                            auth.signOut()
                            navController.navigate("home") {
                                popUpTo(0) { inclusive = true }
                            }
                        }) {
                            Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(onClick = {
                            navController.navigate("login")
                        }) {
                            Text("Donor Login", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFC0392B)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("request") },
                containerColor = Color(0xFFC0392B)
            ) {
                Text("+", fontSize = 24.sp, color = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (!isLoggedIn) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF0F0)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Are you a blood donor?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFFC0392B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Login to accept emergency requests and save lives.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { navController.navigate("login") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFC0392B)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Login as Donor", color = Color.White)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                "Emergency Blood Requests",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (requests.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No requests yet.\nTap + to post an emergency request.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(requests) { request ->
                        RequestCard(request, isLoggedIn, db)
                    }
                }
            }
        }
    }
}

@Composable
fun RequestCard(request: Map<String, Any>, isLoggedIn: Boolean, db: FirebaseFirestore) {
    val urgency = request["urgency"] as? String ?: "Medium"
    val isFulfilled = request["status"] as? String == "fulfilled"
    val urgencyColor = when (urgency) {
        "Critical" -> Color(0xFFC0392B)
        "High" -> Color(0xFFE67E22)
        else -> Color(0xFF27AE60)
    }
    var showContact by remember { mutableStateOf(false) }
    var declined by remember { mutableStateOf(false) }
    var accepted by remember { mutableStateOf(false) }
    var showThankYouDialog by remember { mutableStateOf(false) }

    if (showThankYouDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    "🩸 Thank You!",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC0392B)
                )
            },
            text = {
                Text(
                    "You have accepted this request. You are a lifesaver! " +
                            "The requester will contact you shortly on your registered number.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showThankYouDialog = false
                        val id = request["id"] as? String ?: ""
                        if (id.isNotEmpty()) {
                            db.collection("requests").document(id)
                                .update("status", "fulfilled")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC0392B)
                    )
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (!declined) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isFulfilled || accepted)
                    Color(0xFFE8F8F0) else Color.White
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        request["patientName"] as? String ?: "",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isFulfilled || accepted)
                                Color(0xFF27AE60) else urgencyColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            if (isFulfilled || accepted) "Being Helped ✓" else urgency,
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(
                                horizontal = 8.dp, vertical = 4.dp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFC0392B)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            request["bloodGroup"] as? String ?: "",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(
                                horizontal = 12.dp, vertical = 4.dp
                            )
                        )
                    }
                    Text(
                        request["hospital"] as? String ?: "",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (isFulfilled || accepted) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8F8F0)
                        )
                    ) {
                        Text(
                            "✅ A donor is on the way to help!",
                            fontSize = 13.sp,
                            color = Color(0xFF27AE60),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (showContact) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF0F0)
                        )
                    ) {
                        Text(
                            "📞 ${request["contact"] as? String ?: ""}",
                            fontSize = 14.sp,
                            color = Color(0xFFC0392B),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isLoggedIn && !isFulfilled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (!accepted) {
                                    showContact = true
                                    accepted = true
                                    showThankYouDialog = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (accepted)
                                    Color(0xFF27AE60) else Color(0xFFC0392B)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !accepted
                        ) {
                            Text(
                                if (accepted) "Accepted ✓" else "Accept",
                                color = Color.White
                            )
                        }
                        OutlinedButton(
                            onClick = { declined = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !accepted
                        ) {
                            Text("Decline", color = Color(0xFFC0392B))
                        }
                    }
                } else if (!isLoggedIn && !isFulfilled) {
                    Text(
                        "Login as donor to accept this request",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}