package com.example.meropoisa.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.meropoisa.R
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

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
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
import com.example.meropoisa.repo.UserRepoImpl
import com.example.meropoisa.ui.theme.border_color
import com.example.meropoisa.ui.theme.box_color
import com.example.meropoisa.ui.theme.green_color
import com.example.meropoisa.ui.theme.primary_color
import com.example.meropoisa.ui.theme.text_color
import com.example.meropoisa.ui.theme.yellow_color
import com.example.meropoisa.utils.AuthManager
import com.example.meropoisa.viewmodel.UserViewModel


class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val userViewModel = UserViewModel(userRepo = UserRepoImpl())
        if (userViewModel.isUserLoggedIn()) {
            startActivity(Intent(this, HomeDashboardActivity::class.java))
            finish()
            return
        }
        setContent {
            Scaffold {
                padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(primary_color)
                        .padding(padding)
                ){
                    LoginBody()
                }

            }

        }
    }
}


@Composable
fun LoginBody(){
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val userViewModel = remember { UserViewModel(userRepo = UserRepoImpl()) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }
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
        Spacer(modifier = Modifier.height(50.dp))
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = "Logo",
            modifier=Modifier
                .size(80.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),

        )
        Row(
            modifier =Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Mero",modifier=Modifier
                .align(Alignment.CenterVertically),
                fontFamily = poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = green_color)
            Text("Poisa",modifier =Modifier
                .align(Alignment.CenterVertically),
                fontFamily = poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = yellow_color)
        }
        Text(text = "Login Here",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp),
            fontFamily = poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 28.sp,
            color = text_color.copy(0.9f)
        )
        Text(text = "We are happy to see you again!",
            modifier = Modifier
                .align(Alignment.CenterHorizontally),
            fontFamily = poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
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
                    text = "Email",
                    fontFamily = poppins,
                    fontWeight = FontWeight.W700,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 2.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = email,
                    placeholder = { Text("abc@gmail.com") },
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
                    placeholder = { Text("********") },
                    onValueChange = { password = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    visualTransformation = if(visibility) VisualTransformation.None else PasswordVisualTransformation(),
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
                        IconButton(onClick = { visibility = !visibility }) {
                            Icon(
                                painter = painterResource(
                                    id = if(visibility)
                                        R.drawable.eye_open
                                    else R.drawable.eye_close),
                                contentDescription = "Show/Hide Password",
                                modifier = Modifier.size(24.dp)
                                    .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    visibility = !visibility
                                },)
                        }}
                        )
                Text(
                    "Forgot Password?",
                    fontFamily = poppins,
                    fontSize = 14.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* TO DO */}
                        .align(Alignment.End)
                        .padding(top = 6.dp), color = Color(0xFF2196F3)

                )
                Spacer(modifier = Modifier.height(12.dp))
                ElevatedButton(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                        } else {
                            isLoading = true
                            userViewModel.login(email, password) { success, message ->
                                isLoading = false
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                if (success) {
                                    val intent = Intent(context, HomeDashboardActivity::class.java)
                                    activity?.startActivity(intent)
                                    activity?.finish()
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, border_color, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = green_color,
                        contentColor = Color.White
                    )
                )
                {
                    Text(
                        text = if (isLoading) "Logging in..." else "Login",
                        fontFamily = poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f).padding(end = 12.dp))
                    Text("Or", fontFamily = poppins, fontWeight = FontWeight.Medium)
                    HorizontalDivider(modifier = Modifier.weight(1f).padding(start = 12.dp))
                }
                OutlinedButton (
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
                    Image(painterResource(R.drawable.google), contentDescription = "sign in with google", modifier = Modifier.size(20.dp))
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
            Text("Don't have an account?",
                fontFamily = poppins,
                fontSize = 14.sp,)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                "Register",
                fontFamily = poppins,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val intent = Intent(context, RegisterActivity::class.java)
                        context.startActivity(intent)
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
fun LoginPreview() {
   LoginBody()
}