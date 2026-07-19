package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.RewardHistory
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AdActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val packageName = intent.getStringExtra("reward_package") ?: ""
        val appName = intent.getStringExtra("reward_app_name") ?: ""

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    AdScreen(
                        appName = appName,
                        onClose = {
                            // Add coins to DB and close
                            lifecycleScope.launch {
                                val db = AppDatabase.getDatabase(this@AdActivity)
                                val currentWallet = db.walletDao().getWallet()
                                if (currentWallet != null) {
                                    db.walletDao().updateWallet(
                                        currentWallet.copy(
                                            currentCoins = currentWallet.currentCoins + 10,
                                            lifetimeCoins = currentWallet.lifetimeCoins + 10,
                                            todaysCoins = currentWallet.todaysCoins + 10
                                        )
                                    )
                                } else {
                                    db.walletDao().updateWallet(
                                        com.example.data.Wallet(currentCoins = 10, lifetimeCoins = 10, todaysCoins = 10)
                                    )
                                }
                                
                                db.rewardHistoryDao().insertReward(
                                    RewardHistory(
                                        packageName = packageName,
                                        appName = appName,
                                        amount = 10,
                                        timestamp = System.currentTimeMillis()
                                    )
                                )
                                
                                finish()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AdScreen(appName: String, onClose: () -> Unit) {
    var timer by remember { mutableIntStateOf(5) }
    var adCompleted by remember { mutableStateOf(false) }

    LaunchedEffect(timer) {
        if (timer > 0) {
            delay(1000)
            timer -= 1
        } else {
            adCompleted = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // "Ad" Label
            Box(modifier = Modifier
                .background(Color.Yellow, shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(
                    text = "ADVERTISEMENT",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Ad Content
            Image(
                painter = painterResource(id = R.drawable.img_app_icon_1784372914319),
                contentDescription = "Ad Logo",
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Sponsored Content",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Thank you for using $appName.\nRewards will be added to your wallet shortly.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
        }
        
        // Skip/Close Button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 24.dp)
        ) {
            if (adCompleted) {
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Close & Get Reward")
                }
            } else {
                Box(
                    modifier = Modifier
                        .background(Color.DarkGray.copy(alpha = 0.8f), shape = CircleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Skip in $timer",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
