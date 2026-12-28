package com.example.meropoisa.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.meropoisa.R
import com.example.meropoisa.repo.UserRepoImpl
import com.example.meropoisa.ui.theme.border_color
import com.example.meropoisa.ui.theme.green_color
import com.example.meropoisa.ui.theme.primary_color
import com.example.meropoisa.ui.theme.text_color
import com.example.meropoisa.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

data class LedgerItem(
    val name: String,
    val handle: String,
    val amount: String,
    val status: String,
    val isPositive: Boolean? // true = green, false = red, null = neutral/settled
)

class HomeDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scaffold { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(primary_color)
                        .padding(padding)
                ) {
                    HomeDashboardBody()
                }
            }
        }
    }
}

@Composable
fun HomeDashboardBody() {
    val context = LocalContext.current
    val userViewModel = remember { UserViewModel(userRepo = UserRepoImpl()) }
    val userState by userViewModel.users.observeAsState()

    val poppins = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_medium, FontWeight.Medium),
        Font(R.font.poppins_bold, FontWeight.Bold)
    )

    var selectedTab by remember { mutableStateOf("Friends") }
    var selectedBottomNav by remember { mutableStateOf("Home") }

    val auth = FirebaseAuth.getInstance()
    DisposableEffect(Unit) {
        val uid = auth.currentUser?.uid
        if (!uid.isNullOrEmpty()) {
            userViewModel.getUserById(uid)
        }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val activeUid = firebaseAuth.currentUser?.uid
            if (!activeUid.isNullOrEmpty()) {
                userViewModel.getUserById(activeUid)
            }
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val ledgerList = remember {
        listOf(
            LedgerItem("Aarav Sharma", "@aarav_s", "+₹850.00", "owes you", true),
            LedgerItem("Meera Nair", "@meera.n", "-₹300.00", "you owe", false),
            LedgerItem("Rohan Verma", "@rohanv", "Settled ₹0.00", "all clear", null),
            LedgerItem("Ananya Gupta", "@ananya_g", "+₹1,250.00", "owes you", true),
            LedgerItem("Kabir Mehta", "@kabir_m", "-₹350.00", "you owe", false)
        )
    }

    val boxShape = RoundedCornerShape(20.dp)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(bottom = 70.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE2E8F0))
                                .clickable {
                                    val intent = Intent(context, ProfileActivity::class.java)
                                    context.startActivity(intent)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            val userPhoto = userState?.imageUrl
                            if (!userPhoto.isNullOrBlank()) {
                                AsyncImage(
                                    model = userPhoto,
                                    contentDescription = "Profile Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = "👤",
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Ledger",
                            fontFamily = poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = text_color
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.qr_scanner),
                            contentDescription = "QR Scanner",
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { }
                        )
                        Box(modifier = Modifier.clickable { }) {
                            Image(
                                painter = painterResource(id = R.drawable.add_friend),
                                contentDescription = "Add Friend",
                                modifier = Modifier.size(24.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.Red, CircleShape)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Net Balance Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, boxShape)
                        .border(1.dp, border_color, boxShape)
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Overall Net Balance",
                                fontFamily = poppins,
                                fontSize = 13.sp,
                                color = text_color.copy(0.7f)
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFDCFCE7), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "📈 All settled up soon",
                                    fontFamily = poppins,
                                    fontSize = 11.sp,
                                    color = green_color
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "+₹1,450.00",
                            fontFamily = poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = green_color
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Sub Balance Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Total You Will Get
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFF3F0FF), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "↓", color = green_color, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Total You Will Get",
                                            fontFamily = poppins,
                                            fontSize = 11.sp,
                                            color = text_color.copy(0.7f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+₹2,100.00",
                                        fontFamily = poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = green_color
                                    )
                                }
                            }

                            // Total You Need to Pay
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFF3F0FF), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "↑", color = Color(0xFFDC2626), fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Total You Need to Pay",
                                            fontFamily = poppins,
                                            fontSize = 11.sp,
                                            color = text_color.copy(0.7f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "-₹650.00",
                                        fontFamily = poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFFDC2626)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Switcher (Friends / Groups)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(
                                    if (selectedTab == "Friends") green_color else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedTab = "Friends" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Friends",
                                fontFamily = poppins,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == "Friends") Color.White else text_color.copy(0.7f),
                                fontSize = 14.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(
                                    if (selectedTab == "Groups") green_color else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedTab = "Groups" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Groups",
                                fontFamily = poppins,
                                fontWeight = FontWeight.Medium,
                                color = if (selectedTab == "Groups") Color.White else text_color.copy(0.7f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Ledger Items Container Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, boxShape)
                        .border(1.dp, border_color, boxShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column {
                        ledgerList.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE2E8F0)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.name.take(1),
                                            fontFamily = poppins,
                                            fontWeight = FontWeight.Bold,
                                            color = text_color
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = item.name,
                                            fontFamily = poppins,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = text_color
                                        )
                                        Text(
                                            text = item.handle,
                                            fontFamily = poppins,
                                            fontSize = 12.sp,
                                            color = text_color.copy(0.6f)
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = item.amount,
                                        fontFamily = poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = when (item.isPositive) {
                                            true -> green_color
                                            false -> Color(0xFFDC2626)
                                            else -> text_color
                                        }
                                    )
                                    Text(
                                        text = item.status,
                                        fontFamily = poppins,
                                        fontSize = 11.sp,
                                        color = text_color.copy(0.5f)
                                    )
                                }
                            }

                            if (index < ledgerList.size - 1) {
                                HorizontalDivider(color = border_color.copy(0.4f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Floating Action Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 75.dp, end = 16.dp)
                .background(green_color, RoundedCornerShape(24.dp))
                .clickable { }
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "+ ",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "New Expense / Group",
                    fontFamily = poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        // Bottom Navigation Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, border_color.copy(0.4f))
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Nav Item
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selectedBottomNav == "Home") Color(0xFF86EFAC) else Color.Transparent
                        )
                        .clickable { selectedBottomNav = "Home" }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(text = "📱", fontSize = 16.sp)
                    Text(
                        text = "Home",
                        fontFamily = poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = text_color
                    )
                }

                // Friends Nav Item
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedBottomNav = "Friends" }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(text = "👥", fontSize = 16.sp)
                    Text(
                        text = "Friends",
                        fontFamily = poppins,
                        fontSize = 11.sp,
                        color = text_color.copy(0.7f)
                    )
                }

                // Groups Nav Item
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedBottomNav = "Groups" }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(text = "🛈", fontSize = 16.sp)
                    Text(
                        text = "Groups",
                        fontFamily = poppins,
                        fontSize = 11.sp,
                        color = text_color.copy(0.7f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeDashboardPreview() {
    HomeDashboardBody()
}
