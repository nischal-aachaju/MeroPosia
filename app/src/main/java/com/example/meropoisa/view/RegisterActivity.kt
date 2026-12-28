package com.example.meropoisa.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.meropoisa.R
import com.example.meropoisa.model.UserModel
import com.example.meropoisa.repo.UserRepoImpl
import com.example.meropoisa.ui.theme.border_color
import com.example.meropoisa.ui.theme.box_color
import com.example.meropoisa.ui.theme.green_color
import com.example.meropoisa.ui.theme.primary_color
import com.example.meropoisa.ui.theme.text_color
import com.example.meropoisa.utils.AuthManager
import com.example.meropoisa.viewmodel.UserViewModel

class RegisterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scaffold { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(primary_color)
                        .padding(padding)
                ) {
                    RegisterBody()
                }
            }
        }
    }
}

@Composable
fun RegisterBody() {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val userViewModel = remember { UserViewModel(userRepo = UserRepoImpl()) }
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisibility by remember { mutableStateOf(false) }
    var confirmPasswordVisibility by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val boxShape = RoundedCornerShape(26.dp)
    val poppins = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_medium, FontWeight.Medium),
        Font(R.font.poppins_bold, FontWeight.Bold)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(primary_color)
            .padding(horizontal = 18.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                IconButton(
                    onClick = {
                        if (context is ComponentActivity) {
                            context.finish()
                        } else {
                            val intent = Intent(context, LoginActivity::class.java)
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_arrow),
                        contentDescription = "Back",
                        tint = text_color
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Create Account",
                    fontFamily = poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = text_color.copy(0.9f)
                )

                Text(
                    text = "Start splitting bills and tracking IOUs with friends",
                    modifier = Modifier.padding(top = 4.dp),
                    fontFamily = poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    color = text_color.copy(0.7f)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, boxShape)
                        .border(1.dp, border_color, boxShape)
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Full Name",
                            fontFamily = poppins,
                            fontWeight = FontWeight.W700,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = fullName,
                            placeholder = { Text("Alex Rivera") },
                            onValueChange = { fullName = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                errorBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(box_color, RoundedCornerShape(12.dp))
                                .border(1.dp, border_color, RoundedCornerShape(12.dp))
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Username (@handle)",
                            fontFamily = poppins,
                            fontWeight = FontWeight.W700,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = if (username.startsWith("@")) username else if (username.isNotEmpty()) "@$username" else username,
                            placeholder = { Text("@alex_rivera") },
                            onValueChange = { input ->
                                val clean = input.removePrefix("@").trim()
                                username = if (clean.isEmpty()) "" else "@$clean"
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                errorBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(box_color, RoundedCornerShape(12.dp))
                                .border(1.dp, border_color, RoundedCornerShape(12.dp))
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Email",
                            fontFamily = poppins,
                            fontWeight = FontWeight.W700,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = email,
                            placeholder = { Text("alex.rivera@university.edu") },
                            onValueChange = { email = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                errorBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(box_color, RoundedCornerShape(12.dp))
                                .border(1.dp, border_color, RoundedCornerShape(12.dp))
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Password",
                            fontFamily = poppins,
                            fontWeight = FontWeight.W700,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = password,
                            placeholder = { Text("Create a password") },
                            onValueChange = { password = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                            visualTransformation = if (passwordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                errorBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(box_color, RoundedCornerShape(12.dp))
                                .border(1.dp, border_color, RoundedCornerShape(12.dp)),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                                    Icon(
                                        painter = painterResource(
                                            id = if (passwordVisibility) R.drawable.eye_open else R.drawable.eye_close
                                        ),
                                        contentDescription = "Show/Hide Password",
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                passwordVisibility = !passwordVisibility
                                            }
                                    )
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Confirm Password",
                            fontFamily = poppins,
                            fontWeight = FontWeight.W700,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            placeholder = { Text("Re-enter your password") },
                            onValueChange = { confirmPassword = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            visualTransformation = if (confirmPasswordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                errorBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(box_color, RoundedCornerShape(12.dp))
                                .border(1.dp, border_color, RoundedCornerShape(12.dp)),
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisibility = !confirmPasswordVisibility }) {
                                    Icon(
                                        painter = painterResource(
                                            id = if (confirmPasswordVisibility) R.drawable.eye_open else R.drawable.eye_close
                                        ),
                                        contentDescription = "Show/Hide Password",
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                confirmPasswordVisibility = !confirmPasswordVisibility
                                            }
                                    )
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        ElevatedButton(
                            onClick = {
                                val cleanHandle = username.removePrefix("@").trim()
                                when {
                                    fullName.isBlank() || cleanHandle.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                                        Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                                    }
                                    password != confirmPassword -> {
                                        Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                                    }
                                    password.length < 6 -> {
                                        Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {
                                        isLoading = true
                                        userViewModel.checkUsernameUnique(cleanHandle, "") { isUnique ->
                                            if (!isUnique) {
                                                isLoading = false
                                                Toast.makeText(context, "Username @$cleanHandle is already taken", Toast.LENGTH_SHORT).show()
                                                return@checkUsernameUnique
                                            }
                                            userViewModel.register(email, password) { success, message, userId ->
                                                if (success) {
                                                    if (userId.isEmpty()) {
                                                        isLoading = false
                                                        Toast.makeText(context, "Failed to retrieve user ID", Toast.LENGTH_SHORT).show()
                                                        return@register
                                                    }
                                                    val model = UserModel(
                                                        id = userId,
                                                        name = fullName.trim(),
                                                        email = email.trim(),
                                                        username = "@$cleanHandle"
                                                    )
                                                    userViewModel.addUserToDatabase(userId, model) { dbSuccess, dbMessage ->
                                                        isLoading = false
                                                        if (dbSuccess) {
                                                            Toast.makeText(context, "Registration Successful!", Toast.LENGTH_SHORT).show()
                                                            val intent = Intent(context, HomeDashboardActivity::class.java)
                                                            activity?.startActivity(intent)
                                                            activity?.finish()
                                                        } else {
                                                            Toast.makeText(context, dbMessage, Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                } else {
                                                    isLoading = false
                                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .border(1.dp, border_color, RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = green_color,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (isLoading) "Creating Account..." else "Create Account",
                                fontFamily = poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f).padding(end = 12.dp))
                            Text("or", fontFamily = poppins, fontWeight = FontWeight.Medium)
                            HorizontalDivider(modifier = Modifier.weight(1f).padding(start = 12.dp))
                        }

                        OutlinedButton(
                            onClick = {
                                AuthManager.signInWithGoogle(
                                    context = context,
                                    scope = scope,
                                    onSuccess = {
                                        Toast.makeText(context, "Google Sign-In Successful!", Toast.LENGTH_SHORT).show()
                                        val intent = Intent(context, HomeDashboardActivity::class.java)
                                        context.startActivity(intent)
                                        if (context is ComponentActivity) context.finish()
                                    },
                                    onError = { err ->
                                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painterResource(R.drawable.google),
                                contentDescription = "sign in with google",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Continue with Google", fontFamily = poppins, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Already have an account?",
                        fontFamily = poppins,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Sign In",
                        fontFamily = poppins,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (context is ComponentActivity) {
                                    context.finish()
                                } else {
                                    val intent = Intent(context, LoginActivity::class.java)
                                    context.startActivity(intent)
                                }
                            },
                        color = green_color
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterPreview() {
    RegisterBody()
}
