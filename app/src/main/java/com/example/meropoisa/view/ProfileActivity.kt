package com.example.meropoisa.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.meropoisa.R
import com.example.meropoisa.model.UserModel
import com.example.meropoisa.repo.ImageRepoImpl
import com.example.meropoisa.repo.UserRepoImpl
import com.example.meropoisa.ui.theme.border_color
import com.example.meropoisa.ui.theme.box_color
import com.example.meropoisa.ui.theme.green_color
import com.example.meropoisa.ui.theme.primary_color
import com.example.meropoisa.ui.theme.text_color
import com.example.meropoisa.utils.ImageUtils
import com.example.meropoisa.viewmodel.ImageViewModel
import com.example.meropoisa.viewmodel.UserViewModel

class ProfileActivity : ComponentActivity() {

    private lateinit var imageUtils: ImageUtils
    private val imageViewModel by lazy { ImageViewModel(ImageRepoImpl()) }
    private val userViewModel by lazy { UserViewModel(UserRepoImpl()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        imageUtils = ImageUtils(this, this)
        imageUtils.registerLaunchers { uri ->
            if (uri != null) {
                imageViewModel.uploadImage(this, uri) { url ->
                    if (url != null) {
                        val uid = userViewModel.getCurrentUserId().orEmpty()
                        if (uid.isNotEmpty()) {
                            userViewModel.editProfile(uid, UserModel(id = uid, imageUrl = url)) { _, _ -> }
                        }
                        Toast.makeText(this, "Profile image uploaded!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        setContent {
            Scaffold { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(primary_color)
                        .padding(padding)
                ) {
                    ProfileScreen(
                        userViewModel = userViewModel,
                        imageViewModel = imageViewModel,
                        onUploadPhotoClick = { imageUtils.launchImagePicker() },
                        onBackClick = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    userViewModel: UserViewModel,
    imageViewModel: ImageViewModel,
    onUploadPhotoClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val currentUserId = userViewModel.getCurrentUserId().orEmpty()

    val userState by userViewModel.users.observeAsState()
    val isUploading by imageViewModel.isUploading.observeAsState(false)
    val uploadedImageUrl by imageViewModel.imageUrl.observeAsState(null)

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var initialUsername by remember { mutableStateOf("") }
    var currentImageUrl by remember { mutableStateOf("") }

    var isUsernameAvailable by remember { mutableStateOf<Boolean?>(null) }
    var isCheckingUsername by remember { mutableStateOf(false) }

    var isPasswordDropdownOpen by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var currentPasswordVisibility by remember { mutableStateOf(false) }
    var newPasswordVisibility by remember { mutableStateOf(false) }
    var isUpdatingPassword by remember { mutableStateOf(false) }
    var isSavingProfile by remember { mutableStateOf(false) }

    val poppins = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_medium, FontWeight.Medium),
        Font(R.font.poppins_bold, FontWeight.Bold)
    )

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            userViewModel.getUserById(currentUserId)
        }
    }

    LaunchedEffect(userState) {
        userState?.let { user ->
            if (fullName.isEmpty()) fullName = user.name
            if (username.isEmpty()) {
                username = user.username
                initialUsername = user.username
            }
            if (currentImageUrl.isEmpty()) currentImageUrl = user.imageUrl
        }
    }

    LaunchedEffect(uploadedImageUrl) {
        uploadedImageUrl?.let { url ->
            if (url.isNotEmpty()) {
                currentImageUrl = url
            }
        }
    }

    val isUsernameAlreadySet = initialUsername.isNotBlank()

    // Check username uniqueness if editable
    LaunchedEffect(username) {
        val cleanHandle = username.trim().lowercase().removePrefix("@")
        if (isUsernameAlreadySet || cleanHandle.isEmpty()) {
            isUsernameAvailable = null
            isCheckingUsername = false
        } else {
            isCheckingUsername = true
            userViewModel.checkUsernameUnique(cleanHandle, currentUserId) { unique ->
                isCheckingUsername = false
                isUsernameAvailable = unique
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            // Back button and header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_arrow),
                        contentDescription = "Back",
                        tint = text_color
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Profile Setup",
                    fontFamily = poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = text_color
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(1.dp, border_color, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Set up your profile",
                        fontFamily = poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = text_color
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add your name and a unique handle so friends can easily split bills and settle IOUs with you.",
                        fontFamily = poppins,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Profile Photo Upload Section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.BottomEnd,
                            modifier = Modifier.size(100.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(box_color)
                                    .border(1.dp, border_color, CircleShape)
                                    .clickable { onUploadPhotoClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentImageUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = currentImageUrl,
                                        contentDescription = "Profile Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = "👤",
                                        fontSize = 42.sp
                                    )
                                }
                                if (isUploading) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.4f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(28.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    }
                                }
                            }

                            // Camera Icon Button Overlay
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(green_color)
                                    .clickable { onUploadPhotoClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "📷", fontSize = 14.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isUploading) "Uploading Photo..." else "Upload Profile Photo",
                            fontFamily = poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = green_color,
                            modifier = Modifier.clickable { if (!isUploading) onUploadPhotoClick() }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Nick Name Field
                    Text(
                        text = "Nick Name",
                        fontFamily = poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = text_color
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = { Text("Kabir Mehta", color = Color.Gray) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = green_color,
                            unfocusedBorderColor = border_color
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(box_color, RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Unique @handle Field
                    Text(
                        text = "Unique @handle",
                        fontFamily = poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = text_color
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = if (username.startsWith("@")) username else if (username.isNotEmpty()) "@ $username" else username,
                        onValueChange = { input ->
                            if (!isUsernameAlreadySet) {
                                val clean = input.removePrefix("@").trimStart()
                                username = if (clean.isEmpty()) "" else "@ $clean"
                            }
                        },
                        enabled = !isUsernameAlreadySet,
                        placeholder = { Text("@ kabir_m", color = Color.Gray) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            if (isCheckingUsername) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else if (isUsernameAlreadySet) {
                                Text("🔒", fontSize = 14.sp)
                            } else if (isUsernameAvailable == true) {
                                Text("✔", color = green_color, fontWeight = FontWeight.Bold)
                            } else if (isUsernameAvailable == false && username.isNotBlank()) {
                                Text("✖", color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = green_color,
                            unfocusedBorderColor = border_color,
                            disabledBorderColor = border_color.copy(alpha = 0.5f),
                            disabledTextColor = Color.DarkGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isUsernameAlreadySet) Color(0xFFF1F5F9) else box_color, RoundedCornerShape(12.dp))
                    )

                    // Subtext under handle
                    Spacer(modifier = Modifier.height(4.dp))
                    val cleanDisplayHandle = username.replace(" ", "").ifBlank { "@handle" }
                    if (isUsernameAlreadySet) {
                        Text(
                            text = "$cleanDisplayHandle is set (one-time handle set)",
                            fontFamily = poppins,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    } else if (isUsernameAvailable == true) {
                        Text(
                            text = "$cleanDisplayHandle is available",
                            fontFamily = poppins,
                            fontSize = 12.sp,
                            color = green_color,
                            fontWeight = FontWeight.Medium
                        )
                    } else if (isUsernameAvailable == false && username.isNotBlank()) {
                        Text(
                            text = "$cleanDisplayHandle is already taken",
                            fontFamily = poppins,
                            fontSize = 12.sp,
                            color = Color.Red,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Change Password Expandable Dropdown Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(box_color, RoundedCornerShape(16.dp))
                            .border(1.dp, border_color, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isPasswordDropdownOpen = !isPasswordDropdownOpen },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🔒", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Change Password",
                                        fontFamily = poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = green_color
                                    )
                                }
                                Text(
                                    text = if (isPasswordDropdownOpen) "▲" else "▼",
                                    fontSize = 12.sp,
                                    color = green_color
                                )
                            }

                            AnimatedVisibility(
                                visible = isPasswordDropdownOpen,
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                Column(modifier = Modifier.padding(top = 16.dp)) {
                                    HorizontalDivider(color = border_color)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Current Password",
                                        fontFamily = poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = currentPassword,
                                        onValueChange = { currentPassword = it },
                                        placeholder = { Text("Enter current password") },
                                        singleLine = true,
                                        visualTransformation = if (currentPasswordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
                                        trailingIcon = {
                                            IconButton(onClick = { currentPasswordVisibility = !currentPasswordVisibility }) {
                                                Icon(
                                                    painter = painterResource(
                                                        id = if (currentPasswordVisibility) R.drawable.eye_open else R.drawable.eye_close
                                                    ),
                                                    contentDescription = "Toggle password",
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "New Password",
                                        fontFamily = poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = newPassword,
                                        onValueChange = { newPassword = it },
                                        placeholder = { Text("Enter new password") },
                                        singleLine = true,
                                        visualTransformation = if (newPasswordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
                                        trailingIcon = {
                                            IconButton(onClick = { newPasswordVisibility = !newPasswordVisibility }) {
                                                Icon(
                                                    painter = painterResource(
                                                        id = if (newPasswordVisibility) R.drawable.eye_open else R.drawable.eye_close
                                                    ),
                                                    contentDescription = "Toggle password",
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedButton(
                                        onClick = {
                                            if (currentPassword.isBlank() || newPassword.isBlank()) {
                                                Toast.makeText(context, "Please enter both passwords", Toast.LENGTH_SHORT).show()
                                                return@OutlinedButton
                                            }
                                            if (newPassword.length < 6) {
                                                Toast.makeText(context, "New password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                                                return@OutlinedButton
                                            }
                                            isUpdatingPassword = true
                                            userViewModel.updatePassword(currentPassword, newPassword) { success, msg ->
                                                isUpdatingPassword = false
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                if (success) {
                                                    currentPassword = ""
                                                    newPassword = ""
                                                    isPasswordDropdownOpen = false
                                                }
                                            }
                                        },
                                        enabled = !isUpdatingPassword,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = if (isUpdatingPassword) "Updating..." else "Update Password",
                                            fontFamily = poppins,
                                            fontWeight = FontWeight.Bold,
                                            color = green_color
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Save Profile Button
                    ElevatedButton(
                        onClick = {
                            if (fullName.isBlank()) {
                                Toast.makeText(context, "Display name cannot be blank", Toast.LENGTH_SHORT).show()
                                return@ElevatedButton
                            }
                            val cleanHandle = username.replace(" ", "").removePrefix("@").trim()
                            if (!isUsernameAlreadySet && cleanHandle.isBlank()) {
                                Toast.makeText(context, "Please set a unique @handle", Toast.LENGTH_SHORT).show()
                                return@ElevatedButton
                            }
                            if (!isUsernameAlreadySet && isUsernameAvailable == false) {
                                Toast.makeText(context, "Handle is already taken", Toast.LENGTH_SHORT).show()
                                return@ElevatedButton
                            }

                            val finalHandle = if (isUsernameAlreadySet) initialUsername else "@$cleanHandle"

                            isSavingProfile = true
                            val updatedUser = UserModel(
                                id = currentUserId,
                                name = fullName.trim(),
                                email = userState?.email.orEmpty(),
                                username = finalHandle,
                                imageUrl = currentImageUrl
                            )
                            userViewModel.editProfile(currentUserId, updatedUser) { success, msg ->
                                isSavingProfile = false
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                if (success) {
                                    initialUsername = finalHandle
                                }
                            }
                        },
                        enabled = !isSavingProfile,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = green_color,
                            contentColor = Color.White
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isSavingProfile) "Saving..." else "Save & Continue",
                                fontFamily = poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "→", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logout Button at Bottom
            OutlinedButton(
                onClick = {
                    userViewModel.logout { success, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (success) {
                            val intent = Intent(context, LoginActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            context.startActivity(intent)
                            activity?.finish()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🚪", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Logout",
                        fontFamily = poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Red
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
