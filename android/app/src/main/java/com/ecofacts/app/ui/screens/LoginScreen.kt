package com.ecofacts.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ecofacts.app.navigation.Screen
import com.ecofacts.app.ui.viewmodel.UserViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.util.Log

/**
 * Authentication screen with login, signup, and guest access.
 * @author Irtiza Aziz
 */
// login and signup screen
// added error dialogs

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: UserViewModel = hiltViewModel()
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var loading by remember { mutableStateOf(false) }
    var errMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    // val testEmail = "test@test.com"

    // error popup
    if (errMsg != null) {
        AlertDialog(
            onDismissRequest = { errMsg = null },
            title = { Text("Attention") },
            text = { Text(errMsg!!) },
            confirmButton = {
                TextButton(onClick = { errMsg = null }) {
                    Text("OK")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LoginBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LoginHeader()

            AuthForm(
                isLoading = loading,
                onLogin = { email, pwd ->
                    loading = true
                    Log.d("LOGIN", "attempting login for $email")
                    viewModel.signIn(email, pwd) { ok, err ->
                        loading = false
                        if (ok) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                            errMsg = err ?: "Login Failed"
                        }
                    }
                },
                onSignUp = { name, email, pwd ->
                    loading = true
                    viewModel.signUp(name, email, pwd) { ok, err ->
                        loading = false
                        if (ok) {
                            println("signup success!")
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                             errMsg = err ?: "Sign Up Failed"
                        }
                    }
                },
                onGuest = {
                    loading = true
                    viewModel.continueAsGuest { ok ->
                        loading = false
                        if (ok) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                            errMsg = "Guest Login Failed"
                        }
                    }
                },
                onError = { msg ->
                    errMsg = msg
                    // Log.d("VALIDATE", "validation error: $msg")
                }
            )
        }
    }
}

@Composable
fun AuthForm(
    isLoading: Boolean,
    onLogin: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onGuest: () -> Unit,
    onError: (String) -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(40.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Decorative Gradient Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF4ADE80), Color(0xFF3B82F6))
                        )
                    )
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isRegister) "Create Account" else "Welcome Back",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Inputs
            if (isRegister) {
                EcoTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Name",
                    icon = Icons.Rounded.Person
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            EcoTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                icon = Icons.Rounded.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(16.dp))

            EcoTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                icon = Icons.Rounded.Lock,
                isPassword = true
            )

            if (!isRegister) {
                TextButton(
                    onClick = { /* Forgot Password logic could go here */ },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Forgot Password?", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Auth Button
            Button(
                onClick = { 
                    val cleanEmail = email.trim()
                    val cleanPassword = password.trim()
                    val cleanName = name.trim()
                    
                    if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
                         onError("Please enter both email and password.")
                         return@Button
                    }
                    
                    if (cleanPassword.length < 6) {
                        onError("Password must be at least 6 characters.")
                        return@Button
                    }
                    
                    if (isRegister && cleanName.isEmpty()) {
                        onError("Please enter your name for registration.")
                        return@Button
                    }

                    if (isRegister) onSignUp(cleanName, cleanEmail, cleanPassword) 
                    else onLogin(cleanEmail, cleanPassword) 
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, shape = RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF2563EB), Color(0xFF4F46E5))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            if (isRegister) "Sign Up" else "Sign In",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Divider
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(" OR ", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                HorizontalDivider(modifier = Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Guest Button
            OutlinedButton(
                onClick = onGuest,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !isLoading
            ) {
                Text("Continue as Guest")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Toggle Mode
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isRegister) "Already have an account?" else "Don't have an account?",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                TextButton(onClick = { isRegister = !isRegister }) {
                    Text(
                        if (isRegister) "Sign In" else "Sign Up",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun LoginBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "blobs")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Blob 1 - Blue (Top Right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-50).dp)
                .size(300.dp)
                .scale(scale)
                .background(Color(0xFF60A5FA).copy(alpha = 0.2f), CircleShape)
                .blur(50.dp)
        )

        // Blob 2 - Green (Bottom Left)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-50).dp, y = 50.dp)
                .size(250.dp)
                .scale(scale)
                .background(Color(0xFF4ADE80).copy(alpha = 0.2f), CircleShape)
                .blur(50.dp)
        )
    }
}

@Composable
fun LoginHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(bottom = 32.dp)
    ) {
        // Rotated Icon Container
        Box(
            modifier = Modifier
                .size(80.dp)
                .graphicsLayer { rotationZ = 3f }
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(24.dp),
                    spotColor = Color(0xFF22C55E)
                )
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF4ADE80), Color(0xFF3B82F6))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Recycling,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Eco-Facts",
            style = MaterialTheme.typography.displayMedium, // Larger
            fontWeight = FontWeight.Black, // Bolder
            color = MaterialTheme.colorScheme.onBackground,
            letterSpacing = (-1).sp
        )
        Text(
            text = "Your Daily Recycling Guide",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun AuthForm(
    isLoading: Boolean,
    onLogin: (String) -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(40.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Decorative Gradient Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF4ADE80), Color(0xFF3B82F6))
                        )
                    )
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isRegister) "Create Account" else "Welcome Back",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Guest login hint
            Text(
                text = "Leave fields empty for guest access",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Inputs
            EcoTextField(
                value = name,
                onValueChange = { name = it },
                label = "Username",
                icon = Icons.Rounded.Person
            )

            Spacer(modifier = Modifier.height(16.dp))

            EcoTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                icon = Icons.Rounded.Lock,
                isPassword = true
            )

            if (!isRegister) {
                TextButton(
                    onClick = { /* Forgot Password */ },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Forgot Password?", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gradient Button (always enabled, even with empty fields)
            Button(
                onClick = { onLogin(name.trim()) },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, shape = RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF2563EB), Color(0xFF4F46E5))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (name.isBlank()) "Continue as Guest" else (if (isRegister) "Get Started" else "Sign In"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Rounded.ArrowForward, null, tint = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Toggle Mode
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isRegister) "Already have an account?" else "Don't have an account?",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                TextButton(onClick = { isRegister = !isRegister }) {
                    Text(
                        if (isRegister) "Sign In" else "Sign Up",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EcoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = Color.Gray
        ),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType
        ),
        singleLine = true
    )
}
