package com.simats.vitasync

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.vitasync.apidata.ChangePasswordRequest
import com.simats.vitasync.service.RetrofitClient
import com.simats.vitasync.ui.theme.BrandOrange
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(navController: NavController) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("VitaSyncPrefs", Context.MODE_PRIVATE)
    val userId = sharedPrefs.getInt("USER_ID", -1)
    val coroutineScope = rememberCoroutineScope()

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }

    // Live Regex Validations
    val hasMinLength = newPassword.length in 6..8
    val hasUpper = newPassword.any { it.isUpperCase() }
    val hasLower = newPassword.any { it.isLowerCase() }
    val hasNumber = newPassword.any { it.isDigit() }
    val hasSpecial = newPassword.any { "!@#\$%^&*(),.?\":{}|<>".contains(it) }

    val isNewPasswordValid = hasMinLength && hasUpper && hasLower && hasNumber && hasSpecial
    val doPasswordsMatch = newPassword.isNotEmpty() && newPassword == confirmPassword
    val isFormValid = currentPassword.isNotEmpty() && isNewPasswordValid && doPasswordsMatch

    fun submitPasswordChange() {
        isLoading = true
        coroutineScope.launch {
            try {
                val request = ChangePasswordRequest(userId, currentPassword, newPassword)
                val response = RetrofitClient.api.changePassword(request)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Password successfully updated!", Toast.LENGTH_LONG).show()
                    navController.popBackStack()
                } else {
                    Toast.makeText(context, "Failed: Check your current password.", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Security", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAFAFA))
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)) {

            Text("Change Password", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF263238))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Your new password must be strictly 6-8 characters long and contain specific character types.", color = Color.Gray, fontSize = 14.sp, lineHeight = 22.sp)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                label = { Text("Current Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (currentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { currentPasswordVisible = !currentPasswordVisible }) {
                        Icon(if (currentPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandOrange)
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = { if(it.length <= 8) newPassword = it }, // Force max 8
                label = { Text("New Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                        Icon(if (newPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandOrange)
            )

            // Live Validation UI
            Surface(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = Color.Transparent) {
                Column {
                    ValidationRow("6-8 Characters", hasMinLength)
                    ValidationRow("One Uppercase Letter", hasUpper)
                    ValidationRow("One Lowercase Letter", hasLower)
                    ValidationRow("One Number", hasNumber)
                    ValidationRow("One Special Character", hasSpecial)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { if(it.length <= 8) confirmPassword = it },
                label = { Text("Confirm New Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = confirmPassword.isNotEmpty() && !doPasswordsMatch,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandOrange)
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { submitPasswordChange() },
                enabled = isFormValid && !isLoading,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, disabledContainerColor = Color.LightGray),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Save New Password", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ValidationRow(text: String, isValid: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(if (isValid) Color(0xFF4CAF50) else Color(0xFFE0E0E0)), contentAlignment = Alignment.Center) {
            if (isValid) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = if (isValid) Color(0xFF4CAF50) else Color.Gray, fontWeight = if (isValid) FontWeight.Bold else FontWeight.Normal)
    }
}