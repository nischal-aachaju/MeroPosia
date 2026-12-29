package com.example.meropoisa.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.meropoisa.R
import com.example.meropoisa.ui.theme.primary_color

data class NavItem(
    val title: String,
    val icon: Int
)

class MeropoisaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var selectedIndex by remember { mutableIntStateOf(0) }
            val items = listOf(
                NavItem("Home", R.drawable.ic_launcher_foreground),
                NavItem("Friends", R.drawable.add_friend),
                NavItem("Groups", R.drawable.qr_scanner)
            )

            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = Color.White
                    ) {
                        items.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = selectedIndex == index,
                                onClick = { selectedIndex = index },
                                icon = {
                                    Icon(
                                        painter = painterResource(item.icon),
                                        contentDescription = item.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text(item.title) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(primary_color)
                        .padding(padding)
                ) {
                    when (selectedIndex) {
                        0 -> HomeScreen()
                        1 -> FriendsScreen()
                        2 -> GroupsScreen()
                    }
                }
            }
        }
    }
}
