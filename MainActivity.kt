package com.dailyearnbd.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DailyEarnApp() }
    }
}

@Composable
fun DailyEarnApp() {
    val auth = remember { FirebaseAuth.getInstance() }\n    val activity = LocalContext.current as Activity
    var phone by remember { mutableStateOf("+880") }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("মোবাইল নম্বর দিয়ে লগইন করুন") }
    var english by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Daily Earn BD", style = MaterialTheme.typography.headlineMedium)
                    TextButton(onClick = { english = !english }) { Text(if (english) "বাংলা" else "English") }
                }
                Text(if (english) "Earn daily. Track your balance." else "প্রতিদিন আয় করুন, হিসাব দেখুন।")
                if (auth.currentUser == null) {
                    Text(if (english) "Phone number" else "মোবাইল নম্বর", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (english) "Example: +8801XXXXXXXXX" else "উদাহরণ: +8801XXXXXXXXX") })
                    Button(enabled = !busy && verificationId == null, onClick = {
                        busy = true
                        message = if (english) "Sending OTP..." else "OTP পাঠানো হচ্ছে..."
                        val options = PhoneAuthOptions.newBuilder(auth)
                            .setPhoneNumber(phone.trim())
                            .setTimeout(60L, TimeUnit.SECONDS)
                            .setActivity(activity)
                            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                                    auth.signInWithCredential(credential).addOnCompleteListener {
                                        busy = false
                                        message = if (it.isSuccessful) "লগইন সফল" else "লগইন ব্যর্থ"
                                    }
                                }
                                override fun onVerificationFailed(e: FirebaseException) {
                                    busy = false; message = e.localizedMessage ?: "OTP পাঠানো যায়নি"
                                }
                                override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                                    verificationId = id; busy = false
                                    message = if (english) "OTP sent. Enter the code below." else "OTP পাঠানো হয়েছে। নিচে কোড দিন।"
                                }
                            }).build()
                        PhoneAuthProvider.verifyPhoneNumber(options)
                    }) { Text(if (english) "Send OTP" else "OTP পাঠান") }
                    if (verificationId != null) {
                        OutlinedTextField(value = otp, onValueChange = { otp = it }, label = { Text(if (english) "OTP code" else "OTP কোড") })
                        Button(onClick = {
                            val credential = PhoneAuthProvider.getCredential(verificationId!!, otp.trim())
                            auth.signInWithCredential(credential).addOnCompleteListener {
                                message = if (it.isSuccessful) "লগইন সফল" else (it.exception?.localizedMessage ?: "OTP ভুল")
                            }
                        }) { Text(if (english) "Verify & Login" else "যাচাই করে লগইন") }
                    }
                } else {
                    Text(if (english) "Welcome!" else "স্বাগতম!", style = MaterialTheme.typography.headlineSmall)
                    Text(if (english) "Wallet: Demo only — no real balance or payout is enabled." else "ওয়ালেট: এটি ডেমো। বাস্তব ব্যালেন্স বা টাকা উত্তোলন চালু নেই।")
                    Button(onClick = { auth.signOut(); verificationId = null; otp = ""; message = "লগআউট হয়েছে" }) {
                        Text(if (english) "Log out" else "লগআউট")
                    }
                }
                HorizontalDivider()
                Text(message)
                Text(if (english) "Setup note: Enable Phone sign-in in Firebase Authentication and add your app SHA-1/SHA-256 fingerprints." else "সেটআপ: Firebase Authentication থেকে Phone sign-in চালু করুন এবং অ্যাপের SHA-1/SHA-256 যোগ করুন।",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// Holds the current Activity so Firebase Phone Auth can use it.
object DailyEarnAppActivityHolder { var current: android.app.Activity? = null }
