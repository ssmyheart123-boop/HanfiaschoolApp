package com.hanfia.school

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF12345A)
private val Blue = Color(0xFF1D4E89)
private val Gold = Color(0xFFD6A83E)
private val Pale = Color(0xFFF3F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HanfiaApp() }
    }
}

@Composable
fun HanfiaApp() {
    var role by remember { mutableStateOf<String?>(null) }
    var signedIn by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("Dashboard") }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, secondary = Gold, background = Pale)) {
        Surface(Modifier.fillMaxSize(), color = Pale) {
            when {
                !signedIn -> LoginScreen(
                    role = role, onRole = { role = it },
                    username = username, onUsername = { username = it },
                    password = password, onPassword = { password = it },
                    onLogin = { if (role != null && username.isNotBlank() && password.isNotBlank()) signedIn = true }
                )
                else -> HomeScreen(
                    role = role ?: "Student", selected = selected,
                    onSelect = { selected = it },
                    onLogout = { signedIn = false; role = null; password = ""; selected = "Dashboard" }
                )
            }
        }
    }
}

@Composable
fun LoginScreen(
    role: String?, onRole: (String) -> Unit,
    username: String, onUsername: (String) -> Unit,
    password: String, onPassword: (String) -> Unit, onLogin: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Navy).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(shape = RoundedCornerShape(24.dp), color = Gold, modifier = Modifier.size(76.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.School, null, tint = Navy, modifier = Modifier.size(44.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("HANFIA EDUCATIONAL INSTITUTE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Ranbirpora, Anantnag", color = Color(0xFFE8D7A8), fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Sign in", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy)
                Text("Choose your account type", color = Color.Gray)
                listOf("Admin", "Teacher", "Student", "Parent").forEach { item ->
                    FilterChip(
                        selected = role == item, onClick = { onRole(item) },
                        label = { Text(item) }, leadingIcon = {
                            Icon(when(item) {
                                "Admin" -> Icons.Default.AdminPanelSettings
                                "Teacher" -> Icons.Default.CoPresent
                                "Parent" -> Icons.Default.FamilyRestroom
                                else -> Icons.Default.School
                            }, null)
                        }
                    )
                }
                OutlinedTextField(username, onUsername, label = { Text("Username / ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(password, onPassword, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                Button(onClick = onLogin, enabled = role != null && username.isNotBlank() && password.isNotBlank(), modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
                    Text("Continue")
                }
                Text("Demo starter: any non-empty credentials work. Real account security must be connected before deployment.", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun HomeScreen(role: String, selected: String, onSelect: (String) -> Unit, onLogout: () -> Unit) {
    val menus = when(role) {
        "Admin" -> listOf("Dashboard", "Students", "Teachers", "Attendance", "Fees", "Exams & Results", "Notices", "Homework")
        "Teacher" -> listOf("Dashboard", "My Classes", "Attendance", "Homework", "Exams & Results", "Notices")
        "Parent" -> listOf("Dashboard", "My Child", "Attendance", "Fees", "Homework", "Exams & Results", "Notices")
        else -> listOf("Dashboard", "My Profile", "Attendance", "Homework", "Exams & Results", "Notices")
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(Navy).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, null, tint = Gold, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("HANFIA EDUCATIONAL INSTITUTE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("$role Portal • Ranbirpora, Anantnag", color = Color(0xFFE8D7A8), fontSize = 12.sp)
                }
                IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Sign out", tint = Color.White) }
            }
        }
        Row(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.width(142.dp).fillMaxHeight().background(Color.White).padding(8.dp)) {
                items(menus) { item ->
                    TextButton(onClick = { onSelect(item) }, modifier = Modifier.fillMaxWidth()) {
                        Text(item, color = if (selected == item) Blue else Color.DarkGray, fontWeight = if (selected == item) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp)
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().padding(14.dp)) {
                Text(selected, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy)
                Spacer(Modifier.height(12.dp))
                when(selected) {
                    "Dashboard" -> {
                        Text("Welcome to your $role portal.", color = Color.DarkGray)
                        Spacer(Modifier.height(14.dp))
                        listOf("Classes" to "Nursery – Class 10", "School" to "Hanfia Educational Institute", "Location" to "Ranbirpora, Anantnag", "Account" to "$role access").forEach { (a,b) ->
                            InfoCard(a,b)
                        }
                    }
                    "My Classes" -> ClassList()
                    "Students" -> InfoCard("Student records", "Connect the secure school database to add and manage students.")
                    "Teachers" -> InfoCard("Teacher records", "Connect the secure school database to manage staff accounts.")
                    "Attendance" -> InfoCard("Attendance register", "Daily class-wise attendance entry and reports will appear here.")
                    "Fees" -> InfoCard("Fee management", "Fee schedules, payments, dues and receipts will appear here.")
                    "Homework" -> InfoCard("Homework", "Post assignments and view submissions here.")
                    "Exams & Results" -> InfoCard("Exams & Results", "Exam schedules, marks and report cards will appear here.")
                    "Notices" -> InfoCard("School notices", "Announcements for students and parents will appear here.")
                    else -> InfoCard(selected, "This section is ready for backend integration.")
                }
            }
        }
    }
}

@Composable
fun ClassList() {
    val classes = listOf("Nursery", "LKG", "UKG") + (1..10).map { "Class $it" }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(classes) { InfoCard(" $it", "Class workspace") }
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth().padding(bottom = 9.dp), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFFFFF4D9), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.MenuBook, null, tint = Blue) }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Navy, fontWeight = FontWeight.SemiBold)
                Text(body, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
