package com.example.agenticlender

import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.agenticlender.data.Broker
import com.example.agenticlender.data.MortgageRecord
import com.example.agenticlender.data.PropertySpec
import com.example.agenticlender.data.Screen
import com.example.agenticlender.ui.theme.AgenticLenderTheme
import com.example.agenticlender.viewModel.ALViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.firestore
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgenticLenderTheme() {
                val auth = FirebaseAuth.getInstance()
                val user = Firebase.auth.currentUser
                var destination by remember { mutableStateOf("") }
                val viewModel: ALViewModel = viewModel()
                val navController = rememberNavController()
                if (user != null) {
                    destination = "record"
                    viewModel.updateLoggedIn(true)
                } else {
                    destination = "start"
                }
                NavHost(navController = navController, startDestination = destination) {
                    composable("start") { Start(navController) }
                    composable("register") { Registering(navController, auth, viewModel) }
                    composable("log") { LogIn(navController, auth, viewModel) }
                    composable("record") { LoadRecord(navController, viewModel) }
                    composable("brokers") { LoadBrokers(navController, viewModel) }
                    composable("main") { Main(navController, viewModel) }
                }
            }
        }
    }
}

@Composable
fun Start(navController: NavController) {
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Agentic Lender",
            color = MaterialTheme.colorScheme.tertiary,
            fontSize = 50.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = {navController.navigate("register")},
            modifier = Modifier.width(300.dp).height(50.dp)) {
            Text(text = "Register",
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onPrimary)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = {navController.navigate("log")},
            modifier = Modifier.width(300.dp).height(50.dp)) {
            Text(text = "Log In",
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Composable
fun Registering(navController: NavController, auth: FirebaseAuth, viewModel: ALViewModel) {
    var email by remember {mutableStateOf("") }
    var password by remember {mutableStateOf("") }
    var confirmPassword by remember {mutableStateOf("") }
    var name by remember{mutableStateOf("")}
    var samePasswords by remember{mutableStateOf(true)}
    var passwordLength by remember{mutableStateOf(true)}
    var existingAccount by remember{mutableStateOf(false)}
    if (password != confirmPassword) {
        samePasswords = false
    } else {
        samePasswords = true
    }
    if (password.length < 6 && password.length != 0) {
        passwordLength = false
    } else if (password.length > 6) {
        passwordLength = true
    }
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (existingAccount) {
            Text(text = "Email has already been used",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSecondary)
        }
        OutlinedTextField(
            value = email,
            onValueChange = {email = it},
            label = {Text("Email")},
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        if (!samePasswords) {
            Text(text = "Passwords must be the same",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSecondary)
        }
        if (!passwordLength) {
            Text(text = "Password is too short",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSecondary)
        }
        OutlinedTextField(
            value = password,
            onValueChange = {password = it},
            label = {Text("Password")},
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {confirmPassword = it},
            label = {Text("Confirm Password")},
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = name,
            onValueChange = {name = it},
            label = {Text("Full Name")},
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = {
            if (password == confirmPassword) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        viewModel.updateNewUser(true)
                        viewModel.updateLoggedIn(true)
                        updateProfile(name)
                        navController.navigate("record")
                    } else {
                        existingAccount = true
                    }
                }
            }
        },
            modifier = Modifier.width(270.dp).height(50.dp)) {
            Text(text = "Register",
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onPrimary)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Already have an account? Log in!",
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.clickable(onClick = {navController.navigate("log")}))
    }
}

@Composable
fun LogIn(navController: NavController, auth: FirebaseAuth, viewModel: ALViewModel) {
    var email by remember{mutableStateOf("")}
    var password by remember{mutableStateOf("")}
    var incorrectInfo by remember{mutableStateOf(false)}
    var blankInfo by remember{mutableStateOf(false)}
    if (email != "" && password != "") {
        blankInfo = false
    }
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (incorrectInfo) {
            Text(text = "Wrong email or password",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSecondary)
        }
        if (blankInfo) {
            Text(text = "Please enter an email or password",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSecondary)
        }
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            ))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            ))
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = {
            if (email != "" && password != "") {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            viewModel.updateLoggedIn(true)
                            navController.navigate("record")
                        } else {
                            incorrectInfo = true
                        }
                    }
            } else {
                incorrectInfo = false
                blankInfo = true
            }
        },
            modifier = Modifier.width(270.dp).height(50.dp)) {
            Text(text = "Log In",
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onPrimary)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Don't have an account? Create one!",
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.clickable(onClick = {navController.navigate("register")}))
    }
}

@Composable
fun LoadRecord(navController: NavController, viewModel: ALViewModel) {
    val db = Firebase.firestore
    val user = Firebase.auth.currentUser
    db.collection("mortgage_records")
        .whereEqualTo("borrower_id", user!!.uid)
        .get()
        .addOnSuccessListener { result ->
            for (document in result) {
                if (document != null) {
                    val record = MortgageRecord(
                        income = document.data["income"].toString().toInt(),
                        debt = document.data["debt"].toString().toInt(),
                        loan = document.data["loan_amount"].toString().toInt(),
                        propertyValue = document.data["asking_price"].toString().toInt(),
                        status = document.data["status"].toString()
                    )
                    Log.d(TAG, "${document.id} => ${document.data}")
                    viewModel.updateRecord(record)
                } else {
                    Log.w(TAG, "Document doesn't exist.")
                }
            }
            navController.navigate("brokers")
        }
        .addOnFailureListener { exception ->
            Log.w(TAG, "Error getting documents.", exception)
            navController.navigate("brokers")
        }
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Agentic Lender",
            color = MaterialTheme.colorScheme.tertiary,
            fontSize = 50.sp)
        Text(text = "Please wait while we load some data",
            color = MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
fun LoadBrokers(navController: NavController, viewModel: ALViewModel) {
    val db = Firebase.firestore
    db.collection("web_users")
        .whereEqualTo("type", "broker")
        .get()
        .addOnSuccessListener { result ->
            val brokers = ArrayList<Broker>()
            for (document in result) {
                val broker = Broker(
                    name = "${document.data["title"]} ${document.data["fname"]} ${document.data["lname"]} ",
                    id = "${document.data["id"]}"
                )
                brokers.add(broker)
                Log.d(TAG, "${document.id} => ${document.data}")
            }
            viewModel.updateBrokers(brokers)
            navController.navigate("main")
        }
        .addOnFailureListener { exception ->
            Log.w(TAG, "Error getting documents.", exception)
        }
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Agentic Lender",
            color = MaterialTheme.colorScheme.tertiary,
            fontSize = 50.sp)
        Text(text = "Please wait while we load some data",
            color = MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
fun HomeScreen(navController: NavController, viewModel: ALViewModel) {
    val record by viewModel.mortgageRecord.collectAsState()
    val newUser by viewModel.newUser.collectAsState()
    Column(Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (record == null) {
            Card(shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )) {
                Text(text = "You haven't made an application yet.",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().absolutePadding(left = 0.dp, top = 10.dp, right = 0.dp, bottom = 10.dp),
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary)
                Button(onClick = { navController.navigate("property") },
                    modifier = Modifier.fillMaxWidth().height(60.dp).absolutePadding(left = 100.dp, top = 0.dp, right = 100.dp, bottom = 10.dp),
                    colors = ButtonColors
                        (
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = Color.Unspecified,
                        disabledContentColor = Color.Unspecified
                    )) {
                    Text(text = "Do so here!",
                        fontSize = 20.sp)
                }
            }
        } else {
            var status by remember{mutableStateOf(record!!.status)}
            if (status == "AI DELIBERATED") {
                status = "APPLIED"
            }
            val dtiValue = (record!!.debt.toDouble() / record!!.income.toDouble() * 100).toInt()
            val ltvValue = (record!!.loan.toDouble() / record!!.propertyValue.toDouble() * 100).toInt()
            var approvalLikelihood by remember{mutableStateOf(100 - ((dtiValue + ltvValue) / 2))}
            if (approvalLikelihood < 0) {
                approvalLikelihood = 0
            }
            val dtiColor = ratingColours(dtiValue)
            val ltvColor = ratingColours(ltvValue)
            val approvalColor = ratingColours(100 - approvalLikelihood)
            val statusColor = statusColours(status)
            Card(shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )) {
                Text(text = "Application Status",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().absolutePadding(left = 0.dp, top = 10.dp, right = 0.dp, bottom = 10.dp),
                    fontSize = 25.sp,
                    color = MaterialTheme.colorScheme.onPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(200.dp)) {
                        Text(text = "Your Debt-to-Income\nratio is:",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimary)
                        Text(text = "${dtiValue}%",
                            textAlign = TextAlign.Center,
                            fontSize = 40.sp,
                            color = dtiColor)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(200.dp)) {
                        Text(text = "Your Loan-to-Value\nratio is:",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimary)
                        Text(text = "${ltvValue}%",
                            textAlign = TextAlign.Center,
                            fontSize = 40.sp,
                            color = ltvColor)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.absolutePadding(left = 0.dp, top = 10.dp, right = 0.dp, bottom = 10.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(200.dp)) {
                        Text(text = "Current\nApplication Status:",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimary)
                        Text(text = status,
                            textAlign = TextAlign.Center,
                            fontSize = 25.sp,
                            color = statusColor)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(200.dp)) {
                        Text(text = "Your Approval\nLikelihood is:",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimary)
                        Text(text = "${approvalLikelihood}%",
                            textAlign = TextAlign.Center,
                            fontSize = 40.sp,
                            color = approvalColor)
                    }
                }
            }
        }
        if (newUser == false || record != null) {
            Card(shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )) {
                Text(text = "Like the app?\nWant to leave a review?",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().absolutePadding(left = 0.dp, top = 10.dp, right = 0.dp, bottom = 10.dp),
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary)
                Button(onClick = { navController.navigate("review") },
                    modifier = Modifier.fillMaxWidth().height(60.dp).absolutePadding(left = 100.dp, top = 0.dp, right = 100.dp, bottom = 10.dp),
                    colors = ButtonColors
                        (
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = Color.Unspecified,
                        disabledContentColor = Color.Unspecified
                    )) {
                    Text(text = "Do so here!",
                        fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable
fun PropertyScreen(navController: NavController, viewModel: ALViewModel) {
    var propertyName by remember { mutableStateOf("") }
    var askingPrice by remember { mutableStateOf("") }
    var bedroomCount by remember { mutableStateOf("") }
    var bathroomCount by remember { mutableStateOf("") }
    var squareFootage by remember { mutableStateOf("") }
    var propertyType by remember { mutableStateOf("") }
    var berRating by remember { mutableStateOf("") }
    var county by remember { mutableStateOf("") }
    val propertyTypes = listOf("Detached", "Semi-D", "Apartment", "Terrace", "Bungalow", "End of Terrace", "Houses", "House", "Townhouse", "Duplex", "Studio", "New Homes")
    val berRatings = listOf("A1", "A2", "A3", "B1", "B2", "B3", "C1", "C2", "C3", "D1", "D2", "E1", "E2", "F", "G")
    val counties = listOf("Carlow", "Cavan", "Clare", "Cork", "Donegal", "Dublin", "Galway", "Kerry", "Kildare", "Kilkenny", "Laois", "Leitrim", "Longford", "Louth", "Mayo", "Meath", "Monaghan", "Offaly", "Roscommon", "Sligo", "Tipperary", "Waterford", "Westmeath", "Wexford", "Wicklow")
    var propertyMenu by remember { mutableStateOf(false) }
    var countyMenu by remember { mutableStateOf(false) }
    var berMenu by remember { mutableStateOf(false) }
    val numericRegex = Regex("[^0-9]")
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = propertyName,
            onValueChange = {propertyName = it},
            label = { Text("Property Address") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = askingPrice,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                askingPrice = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Asking Price") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = bedroomCount,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                bedroomCount = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Bedroom Count") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = bathroomCount,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                bathroomCount = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Bathroom Count") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = squareFootage,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                squareFootage = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Square Footage") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Property Type: ${propertyType}",
                color = MaterialTheme.colorScheme.secondary)
            IconButton(onClick = { propertyMenu = !propertyMenu }) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            DropdownMenu(
                expanded = propertyMenu,
                onDismissRequest = { propertyMenu = false }
            ) {
                for (i in 0..propertyTypes.size - 1) {

                    DropdownMenuItem(
                        text = { Text(propertyTypes[i]) },
                        onClick = {
                            propertyType = propertyTypes[i]
                            propertyMenu = false
                        }
                    )
                }
            }

        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "BER Rating: ${berRating}",
                color = MaterialTheme.colorScheme.secondary)
            IconButton(onClick = { berMenu = !berMenu }) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            DropdownMenu(
                expanded = berMenu,
                onDismissRequest = { berMenu = false }
            ) {
                for (i in 0..berRatings.size - 1) {

                    DropdownMenuItem(
                        text = { Text(berRatings[i]) },
                        onClick = {
                            berRating = berRatings[i]
                            berMenu = false
                        }
                    )
                }
            }

        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "County: ${county}",
                color = MaterialTheme.colorScheme.secondary)
            IconButton(onClick = { countyMenu = !countyMenu }) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            DropdownMenu(
                expanded = countyMenu,
                onDismissRequest = { countyMenu = false }
            ) {
                for (i in 0..counties.size - 1) {

                    DropdownMenuItem(
                        text = { Text(counties[i]) },
                        onClick = {
                            county = counties[i]
                            countyMenu = false
                        }
                    )
                }
            }

        }
        Button(
            onClick = {
                val propertySpec = PropertySpec(
                    propertyName = propertyName, askingPrice =
                        askingPrice.toInt(), bedroomCount = bedroomCount.toInt(), bathroomCount =
                        bathroomCount.toInt(), squareFootage = squareFootage.toInt(), propertyType =
                        propertyType, berRating = berRating, county = county
                )
                viewModel.updateSpec(propertySpec)
                navController.navigate("mortgage")
            },
            enabled = (propertyType.isNotBlank() && propertyName.isNotBlank() && askingPrice.isNotBlank()
                    && bedroomCount.isNotBlank() && bathroomCount.isNotBlank() &&
                    squareFootage.isNotBlank() && berRating.isNotBlank() && county.isNotBlank()),
            colors = ButtonColors
                (
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.onTertiary,
                disabledContentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(text = "Enter Property Specification")
        }
    }
}

@Composable
fun MortgageScreen(navController: NavController, viewModel: ALViewModel) {
    val user = Firebase.auth.currentUser
    val db = Firebase.firestore
    val mortgageID = mortgageID()
    var showMenu by remember { mutableStateOf(false) }
    var assignedBroker by remember{mutableStateOf("")}
    var brokerID by remember{mutableStateOf("")}
    var debt by remember{mutableStateOf("")}
    var income by remember{mutableStateOf("")}
    var mortgageTerm by remember{mutableStateOf("")}
    var livingExpenses by remember{mutableStateOf("")}
    var loan by remember{mutableStateOf("")}
    val date = Date()
    val brokers by viewModel.brokers.collectAsState()
    val spec by viewModel.propertySpec.collectAsState()
    val numericRegex = Regex("[^0-9]")
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Assigned Broker: ${assignedBroker}",
                color = MaterialTheme.colorScheme.secondary)
            IconButton(onClick = { showMenu = !showMenu }) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                for (i in 0..brokers!!.size - 1) {

                    DropdownMenuItem(
                        text = { Text(brokers!![i].name) },
                        onClick = {
                            assignedBroker = brokers!![i].name
                            brokerID = brokers!![i].id
                            showMenu = false
                        }
                    )
                }
            }

        }
        OutlinedTextField(
            value = income,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                income = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Income Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = debt,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                debt = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Debt Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = livingExpenses,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                livingExpenses = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Current Living Expenses") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = loan,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                loan = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Loan Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        OutlinedTextField(
            value = mortgageTerm,
            onValueChange = {
                val stripped = numericRegex.replace(it, "")
                mortgageTerm = if (stripped.length >= 10) {
                    stripped.substring(0..9)
                } else {
                    stripped
                }
            },
            label = { Text("Request a Mortgage Term") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        Button(onClick = {
            val propertyInfo = hashMapOf(
                "property_name" to spec!!.propertyName,
                "asking_price" to spec!!.askingPrice,
                "bedroom_count" to spec!!.bedroomCount,
                "bathroom_count" to spec!!.bathroomCount,
                "square_footage" to spec!!.squareFootage,
                "property_type" to spec!!.propertyType,
                "ber_rating" to spec!!.berRating,
                "county" to "County ${spec!!.county}"
            )
            val mortgageApplication = hashMapOf(
                "id" to mortgageID,
                "status" to "APPLIED",
                "name" to user!!.displayName,
                "borrower_id" to user!!.uid,
                "property" to propertyInfo,
                "assigned_broker" to brokerID,
                "debt" to debt.toInt(),
                "income" to income.toInt(),
                "date_filed" to "20${date.year.toString().get(1)}${date.year.toString().get(2)}-${date.month + 1}-${date.date}",
                "mortgage_term" to mortgageTerm.toInt(),
                "living_expenses" to livingExpenses.toInt(),
                "loan_amount" to loan.toInt(),
                "asking_price" to spec!!.askingPrice
            )
            viewModel.postSpec(spec!!)
            db.collection("mortgage_records")
                .add(mortgageApplication)
                .addOnSuccessListener { documentReference ->
                    Log.d(TAG, "DocumentSnapshot added with ID: ${documentReference.id}")
                    val record = MortgageRecord(
                        income = income.toInt(),
                        debt = debt.toInt(),
                        loan = loan.toInt(),
                        propertyValue = spec!!.askingPrice,
                        status = "APPLIED"
                    )
                    viewModel.updateRecord(record)
                    navController.popBackStack()
                    navController.popBackStack()
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Error adding document", e)
                }
        },
            enabled = (assignedBroker.isNotBlank() && debt.isNotBlank() && income.isNotBlank() &&
                    loan.isNotBlank() && mortgageTerm.isNotBlank() && livingExpenses.isNotBlank()),
            colors = ButtonColors
                (
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.onTertiary,
                disabledContentColor = MaterialTheme.colorScheme.onPrimary
            )) {
            Text(text = "Apply for Mortgage")
        }
    }
}

@Composable
fun ReviewScreen(navController: NavController, viewModel: ALViewModel) {
    val db = Firebase.firestore
    val user = Firebase.auth.currentUser
    var reviewScore by remember{mutableStateOf(0)}
    var reviewText by remember{mutableStateOf("")}
    val date = Date()
    Column(Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.Center) {
            for (i in 0..4) {
                IconButton(onClick = {reviewScore = i + 1}) {
                    Icon(
                        imageVector = if (reviewScore >= i + 1) {
                            Icons.Default.Star

                        } else {
                            Icons.Default.StarBorder
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
        OutlinedTextField(
            value = reviewText,
            onValueChange = {reviewText = it },
            label = { Text("Leave a Review!") },
            modifier = Modifier.fillMaxWidth().height(200.dp).absolutePadding(left = 20.dp, top = 10.dp, right = 20.dp, bottom = 10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )
        Button(onClick = {
            val review = hashMapOf(
                "used_id" to user!!.uid,
                "date" to "20${date.year.toString().get(1)}${date.year.toString().get(2)}-${date.month + 1}-${date.date}",
                "score" to reviewScore,
                "review" to reviewText
            )
            db.collection("reviews")
                .add(review)
                .addOnSuccessListener { documentReference ->
                    Log.d(TAG, "DocumentSnapshot added with ID: ${documentReference.id}")
                    navController.popBackStack()
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Error adding document", e)
                }
        },
            enabled = (reviewText.isNotBlank() && reviewScore != 0),
            colors = ButtonColors
                (
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.onTertiary,
                disabledContentColor = MaterialTheme.colorScheme.onPrimary
            )) {
            Text(text = "Leave your Review")
        }
    }
}

@Composable
fun SettingsScreen(viewModel: ALViewModel) {
    Column(Modifier.fillMaxSize()) {
        Text(text = "Settings",
            fontSize = 40.sp,
            modifier = Modifier.absolutePadding(left = 20.dp, top = 20.dp, right = 0.dp, bottom = 20.dp),
            color = MaterialTheme.colorScheme.tertiary)
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.secondary
        )
        Row(modifier = Modifier.clickable(onClick = {
            Firebase.auth.signOut()
            viewModel.updateLoggedIn(false)
        })) {
            Text(text = "Log Out",
                fontSize = 20.sp,
                modifier = Modifier.fillMaxWidth().absolutePadding(left = 20.dp, top = 20.dp, right = 0.dp, bottom = 20.dp),
                color = MaterialTheme.colorScheme.secondary)
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.secondary
        )
        Row(modifier = Modifier.clickable(onClick = {
            Firebase.auth.currentUser!!.delete()
            viewModel.updateLoggedIn(false)
        })) {
            Text(text = "Delete Account",
                fontSize = 20.sp,
                modifier = Modifier.fillMaxWidth().absolutePadding(left = 20.dp, top = 20.dp, right = 0.dp, bottom = 20.dp),
                color = MaterialTheme.colorScheme.secondary)
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Main(navController: NavController, viewModel: ALViewModel) {
    val loggedIn by viewModel.loggedIn.collectAsState()
    val navController2 = rememberNavController()
    if (!loggedIn) {
        navController.navigate("start")
    }
    AgenticLenderTheme() {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    colors = topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                    title = { Text(text = "Agentic Lender",
                        color = MaterialTheme.colorScheme.tertiary) },
                    navigationIcon = {
                        IconButton(onClick = { navController2.popBackStack() }) {
                            Icon(imageVector = Icons.Filled.ArrowBack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary)
                        }
                    },
                    actions = {
                        IconButton(onClick = {navController2.navigate("settings")}) {
                            Icon(imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController2,
                startDestination = Screen.HomeScreen.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.HomeScreen.route) {HomeScreen(navController2, viewModel)}
                composable(Screen.PropertyScreen.route) {PropertyScreen(navController2, viewModel)}
                composable(Screen.MortgageScreen.route) {MortgageScreen(navController2, viewModel)}
                composable(Screen.ReviewScreen.route) {ReviewScreen(navController2, viewModel)}
                composable(Screen.SettingsScreen.route) {SettingsScreen(viewModel)}
            }
        }
    }
}

fun updateProfile(name: String) {
    val user = Firebase.auth.currentUser

    val profileUpdates = userProfileChangeRequest {
        displayName = name

    }

    user!!.updateProfile(profileUpdates)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d(TAG, "User profile updated.")
            }
            else {
                Log.w(TAG, "User profile not updated")
            }
        }
}

fun mortgageID(): String {
    val date = Date()
    val year = date.year
    val month = date.month
    val idStart = "${year.toString().get(1)}${year.toString().get(2)}${month+1}AL-"
    val allowedChars = ('A'..'Z') + ('0'..'9')
    val idEnd = (7..10)
        .map { allowedChars.random() }
        .joinToString("")
    val id = idStart + idEnd
    return id
}

fun ratingColours(value: Int): Color {
    if (value < 25) {
        return Color(0xFF00FF00)
    } else if (value < 35) {
        return Color(0xFF55FF00)
    } else if (value < 40) {
        return Color(0xFFAAFF00)
    } else if (value < 45) {
        return Color(0xFFFFFF00)
    } else if (value < 50) {
        return Color(0xFFFFAA00)
    } else if (value < 55) {
        return Color(0xFFFF5500)
    } else {
        return Color(0xFFFF0000)
    }
}

fun statusColours(status: String): Color {
    if (status == "APPROVED") {
        return Color(0xFF00FF00)
    }  else if (status == "APPLIED" || status == "APPROVED CONDITIONALLY") {
        return Color(0xFFFFFF00)
    } else {
        return Color(0xFFFF0000)
    }
}