package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.MenuItemEntity
import com.example.data.ReservationEntity
import com.example.data.ContactMessageEntity
import com.example.data.UserEntity

// --- COLOR PALETTE ---
val RotliAmber = Color(0xFF8D4B00)
val RotliClay = Color(0xFF74584E)
val RotliOffWhite = Color(0xFFFCF9F8)
val RotliDarkChocolate = Color(0xFF2C1810)
val RotliGreen = Color(0xFF2E7D32)
val RotliRed = Color(0xFFC62828)

// --- ROTLI APPLICATION ENTRY SCREEN SWITCHER ---
@Composable
fun RotliAppScreen(viewModel: RotliViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
        },
        label = "screen_root"
    ) { screen ->
        when (screen) {
            RotliScreen.Splash -> RotliSplashScreen()
            RotliScreen.Onboarding -> RotliOnboardingScreen(
                onSkip = { viewModel.setScreen(RotliScreen.Auth) }
            )
            RotliScreen.Auth -> RotliAuthScreen(viewModel)
            RotliScreen.Main -> RotliMainFrame(viewModel)
        }
    }
}

// --- SCREEN 1: SPLASH SCREEN ---
@Composable
fun RotliSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RotliDarkChocolate),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Rotli",
                fontSize = 54.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = RotliAmber,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "MODERN CULINARY HERITAGE",
                fontSize = 12.sp,
                color = Color(0xFFE5C09B),
                fontWeight = FontWeight.Medium,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(color = RotliAmber, strokeWidth = 3.dp)
        }
    }
}

// --- SCREEN 2: ONBOARDING VIEW ---
@Composable
fun RotliOnboardingScreen(onSkip: () -> Unit) {
    var step by remember { mutableStateOf(1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RotliOffWhite)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.55f)
            ) {
                AsyncImage(
                    model = if (step == 1) {
                        "https://images.unsplash.com/photo-1544025162-d76694265947?q=80&w=800"
                    } else {
                        "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?q=80&w=800"
                    },
                    contentDescription = "Dining Experience",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, RotliDarkChocolate.copy(alpha = 0.85f)),
                                startY = 400f
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (step == 1) "Premium Family Dining" else "Seamless Reservations",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = RotliDarkChocolate,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (step == 1) {
                            "Indulge in a fine blend of Rajkot's rich culinary traditions and contemporary recipes. Carefully sourced organic ingredients crafted for family gatherings."
                        } else {
                            "Book an exquisite private table in seconds. Choose your gourmet occasion, select date parameters and customize your seating instantly."
                        },
                        fontSize = 14.sp,
                        color = RotliClay,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onSkip) {
                        Text("SKIP", color = RotliClay, fontWeight = FontWeight.SemiBold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (step == 1) RotliAmber else RotliClay.copy(alpha = 0.3f))
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (step == 2) RotliAmber else RotliClay.copy(alpha = 0.3f))
                        )
                    }

                    Button(
                        onClick = {
                            if (step == 1) step = 2 else onSkip()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(if (step == 1) "NEXT" else "GET STARTED", color = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Forward"
                        )
                    }
                }
            }
        }
    }
}

// --- SCREEN 3: AUTHENTICATION (LOGIN / REGISTER) ---
@Composable
fun RotliAuthScreen(viewModel: RotliViewModel) {
    var isLoginMode by remember { mutableStateOf(true) }
    var registerAsManager by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    val authError by viewModel.authError.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RotliOffWhite)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Rotli",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = RotliAmber
            )
            Text(
                text = "MULTICUISINE FAMILY RESTAURANT",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                color = RotliClay
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = if (isLoginMode) "Welcome Back" else "Create Account",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = RotliDarkChocolate
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (authError != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            color = if (authError?.contains("SUCCESS") == true) RotliGreen.copy(alpha = 0.12f) else RotliRed.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = authError ?: "",
                                color = if (authError?.contains("SUCCESS") == true) RotliGreen else RotliRed,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!isLoginMode && registerAsManager) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            color = RotliAmber.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, RotliAmber.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Info",
                                    tint = RotliAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "💼 Registering as a Restaurant Manager requires security verification & approval from the Owner ('owner') before you can login.",
                                    color = RotliDarkChocolate,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = RotliAmber,
                            focusedLabelColor = RotliAmber
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = RotliAmber,
                            focusedLabelColor = RotliAmber
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!isLoginMode) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { registerAsManager = !registerAsManager }
                                .background(RotliOffWhite, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Checkbox(
                                checked = registerAsManager,
                                onCheckedChange = { registerAsManager = it },
                                colors = CheckboxDefaults.colors(checkedColor = RotliAmber)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Register as Restaurant Manager",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = RotliDarkChocolate
                                )
                                Text(
                                    text = "Required owner approval to activate.",
                                    fontSize = 10.sp,
                                    color = RotliClay
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (isLoginMode) {
                                viewModel.login(username, password) {}
                            } else {
                                viewModel.register(username, password, fullName, phone, email, registerAsManager) {
                                    if (registerAsManager) {
                                        // Reset register state & go back to login mode so they can try logging in once approved!
                                        isLoginMode = true
                                        registerAsManager = false
                                        username = ""
                                        password = ""
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = if (isLoginMode) "LOG IN" else "REGISTER",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = { 
                            isLoginMode = !isLoginMode
                            if (isLoginMode) registerAsManager = false
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = if (isLoginMode) "New to Rotli? Register here" else "Already have an account? Log in",
                            color = RotliAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Prefilled Demonstration shortcuts for swift prototyping review
            Text(
                text = "SWIFT PROTOTYPE CHECKS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = RotliClay,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistButton(
                    text = "Demo Guest",
                    icon = Icons.Default.Person,
                    onClick = {
                        isLoginMode = true
                        registerAsManager = false
                        username = "guest"
                        password = "guest"
                        viewModel.login("guest", "guest") {}
                    },
                    modifier = Modifier.weight(1f)
                )
                AssistButton(
                    text = "Demo Owner",
                    icon = Icons.Default.AdminPanelSettings,
                    onClick = {
                        isLoginMode = true
                        registerAsManager = false
                        username = "owner"
                        password = "owner"
                        viewModel.login("owner", "owner") {}
                    },
                    modifier = Modifier.weight(1f)
                )
                AssistButton(
                    text = "Demo Manager",
                    icon = Icons.Default.AdminPanelSettings,
                    onClick = {
                        isLoginMode = false
                        registerAsManager = true
                        username = ""
                        password = ""
                        fullName = ""
                        phone = ""
                        email = ""
                    },
                    modifier = Modifier.weight(1.1f)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "💡 Tip: Pre-approved profiles: owner / owner, manager / manager",
                fontSize = 11.sp,
                color = RotliClay,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun AssistButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = RotliDarkChocolate),
        border = BorderStroke(1.dp, RotliClay.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Icon(imageVector = icon, contentDescription = text, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// --- SCREEN 4: ROTLI APPLICATION MAIN NAV FRAME ---
@Composable
fun RotliMainFrame(viewModel: RotliViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val basketTotalQty by viewModel.basketTotalQty.collectAsStateWithLifecycle()
    val basketTotalPrice by viewModel.basketTotalPrice.collectAsStateWithLifecycle()
    var showBasketDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            RotliTopBar(
                currentUser = currentUser,
                onLogout = { viewModel.logout() },
                onAdminDashboard = { viewModel.setTab(MainTab.Admin) },
                onFeedbackFeed = { viewModel.setTab(MainTab.AdminMessages) }
            )
        },
        bottomBar = {
            RotliBottomNavigation(
                currentTab = currentTab,
                isAdmin = currentUser?.isAdmin == true,
                onTabSelected = { viewModel.setTab(it) }
            )
        },
        floatingActionButton = {
            if (basketTotalQty > 0 && currentTab != MainTab.Admin && currentTab != MainTab.AdminMessages) {
                FloatingActionButton(
                    onClick = { showBasketDialog = true },
                    containerColor = RotliAmber,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(32)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.ShoppingBasket, contentDescription = "Basket")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "(${basketTotalQty}) ₹${basketTotalPrice.toInt()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        },
        containerColor = RotliOffWhite
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainTab.Home -> RotliHomeTab(viewModel)
                MainTab.Menu -> RotliMenuTab(viewModel)
                MainTab.Book -> RotliBookTab(viewModel)
                MainTab.Profile -> RotliProfileTab(viewModel)
                MainTab.Admin -> if (currentUser?.isAdmin == true) {
                    FirebaseAuthGate(viewModel = viewModel) {
                        RotliAdminTab(viewModel = viewModel)
                    }
                } else {
                    RotliHomeTab(viewModel = viewModel)
                }
                MainTab.AdminMessages -> if (currentUser?.isAdmin == true) {
                    FirebaseAuthGate(viewModel = viewModel) {
                        RotliAdminMessagesTab(viewModel = viewModel)
                    }
                } else {
                    RotliHomeTab(viewModel = viewModel)
                }
            }
        }
    }

    if (showBasketDialog) {
        RotliBasketDialog(
            viewModel = viewModel,
            onDismiss = { showBasketDialog = false }
        )
    }
}

@Composable
fun FirebaseAuthGate(
    viewModel: RotliViewModel,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val firebaseUser by viewModel.firebaseUser.collectAsStateWithLifecycle()
    val firebaseRole by viewModel.firebaseRole.collectAsStateWithLifecycle()
    val firebaseLoading by viewModel.firebaseLoading.collectAsStateWithLifecycle()
    val firebaseAuthError by viewModel.firebaseAuthError.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.initFirebase(context)
    }

    val bypassGate = currentUser != null && (currentUser?.isAdmin == true || currentUser?.isManager == true)
    val hasAccess = bypassGate || (firebaseUser != null && firebaseRole == "restaurant-staff")

    if (hasAccess) {
        content()
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RotliOffWhite)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .testTag("firebase_auth_gate_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, RotliAmber.copy(alpha = 0.2f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(RotliAmber.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Staff Gate",
                            tint = RotliAmber,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Staff Authentication Required",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif,
                        color = RotliDarkChocolate,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "To access the reservations and kitchen management dispatch, please log in with your restaurant-staff credentials.",
                        fontSize = 12.sp,
                        color = RotliClay,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    var isRegisterMode by remember { mutableStateOf(false) }

                    TabRow(
                        selectedTabIndex = if (isRegisterMode) 1 else 0,
                        containerColor = RotliOffWhite,
                        contentColor = RotliAmber,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Tab(
                            selected = !isRegisterMode,
                            onClick = { isRegisterMode = false },
                            text = { Text("MEMBER LOGIN", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                        )
                        Tab(
                            selected = isRegisterMode,
                            onClick = { isRegisterMode = true },
                            text = { Text("STAFF REGISTRATION", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    var email by remember { mutableStateOf("") }
                    var password by remember { mutableStateOf("") }
                    var fullName by remember { mutableStateOf("") }
                    var staffPasscode by remember { mutableStateOf("") }

                    if (!isRegisterMode) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Staff Email Address") },
                            placeholder = { Text("E.g. rachel@rotli.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().testTag("firebase_email_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth().testTag("firebase_password_input")
                        )
                    } else {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            placeholder = { Text("E.g. Rachel Green") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("firebase_name_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Staff Email Address") },
                            placeholder = { Text("E.g. rachel@rotli.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().testTag("firebase_email_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password (min 6 characters)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth().testTag("firebase_password_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = staffPasscode,
                            onValueChange = { staffPasscode = it },
                            label = { Text("Restaurant Staff Passcode") },
                            placeholder = { Text("Passcode required for role mapping") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("firebase_passcode_input")
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Use 'ROTLI_STAFF_2026' or 'staff123' as passcode to receive authorized clearance.",
                            fontSize = 10.sp,
                            color = RotliClay,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }

                    if (firebaseAuthError != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RotliRed.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, RotliRed.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = firebaseAuthError ?: "",
                                color = RotliRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (firebaseLoading) {
                        CircularProgressIndicator(color = RotliAmber, modifier = Modifier.size(28.dp))
                    } else {
                        Button(
                            onClick = {
                                if (!isRegisterMode) {
                                    viewModel.loginFirebaseStaff(email.trim(), password) {}
                                } else {
                                    viewModel.registerFirebaseStaff(
                                        emailInput = email.trim(),
                                        passwordInput = password,
                                        fullName = fullName.trim(),
                                        staffPasscode = staffPasscode
                                    ) {}
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                            shape = RoundedCornerShape(10.dp),
                            enabled = email.isNotBlank() && password.isNotBlank() && (!isRegisterMode || (fullName.isNotBlank() && staffPasscode.isNotBlank())),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("firebase_auth_submit_btn")
                        ) {
                            Text(
                                text = if (!isRegisterMode) "CONFIRM STAFF AUTHENTICATION" else "GENERATE STAFF CREDENTIALS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TOP APPLICATION BAR ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RotliTopBar(
    currentUser: UserEntity?,
    onLogout: () -> Unit,
    onAdminDashboard: () -> Unit,
    onFeedbackFeed: () -> Unit
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Rotli",
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = RotliAmber
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (currentUser?.isAdmin == true) {
                    Surface(
                        color = RotliAmber.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Chef Admin",
                            color = RotliAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        actions = {
            if (currentUser?.isAdmin == true) {
                IconButton(onClick = onAdminDashboard) {
                    Icon(
                        imageVector = Icons.Default.Dashboard,
                        contentDescription = "Admin Dashboard",
                        tint = RotliDarkChocolate
                    )
                }
                IconButton(onClick = onFeedbackFeed) {
                    Icon(
                        imageVector = Icons.Default.MailOutline,
                        contentDescription = "Guest Inquiries",
                        tint = RotliDarkChocolate
                    )
                }
            }
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Log Out",
                    tint = RotliRed
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
        modifier = Modifier.shadow(2.dp)
    )
}

// --- BOTTOM NAVIGATION COMPOSABLE ---
@Composable
fun RotliBottomNavigation(
    currentTab: MainTab,
    isAdmin: Boolean,
    onTabSelected: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentTab == MainTab.Home,
            onClick = { onTabSelected(MainTab.Home) },
            icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RotliAmber,
                selectedTextColor = RotliAmber,
                indicatorColor = RotliAmber.copy(alpha = 0.12f)
            )
        )
        NavigationBarItem(
            selected = currentTab == MainTab.Menu,
            onClick = { onTabSelected(MainTab.Menu) },
            icon = { Icon(imageVector = Icons.Default.RestaurantMenu, contentDescription = "Menu") },
            label = { Text("Menu", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RotliAmber,
                selectedTextColor = RotliAmber,
                indicatorColor = RotliAmber.copy(alpha = 0.12f)
            )
        )
        NavigationBarItem(
            selected = currentTab == MainTab.Book,
            onClick = { onTabSelected(MainTab.Book) },
            icon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Book") },
            label = { Text("Reserve", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RotliAmber,
                selectedTextColor = RotliAmber,
                indicatorColor = RotliAmber.copy(alpha = 0.12f)
            )
        )
        NavigationBarItem(
            selected = currentTab == MainTab.Profile,
            onClick = { onTabSelected(MainTab.Profile) },
            icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RotliAmber,
                selectedTextColor = RotliAmber,
                indicatorColor = RotliAmber.copy(alpha = 0.12f)
            )
        )
        if (isAdmin) {
            NavigationBarItem(
                selected = currentTab == MainTab.Admin || currentTab == MainTab.AdminMessages,
                onClick = { onTabSelected(MainTab.Admin) },
                icon = { Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
                label = { Text("Manager", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RotliAmber,
                    selectedTextColor = RotliAmber,
                    indicatorColor = RotliAmber.copy(alpha = 0.12f)
                )
            )
        }
    }
}

// --- TAB 1: HOME SCREEN DESIGN ---
@Composable
fun RotliHomeTab(viewModel: RotliViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allMenu by viewModel.allMenuItemsState.collectAsStateWithLifecycle()
    val reviews by viewModel.allReviewsState.collectAsStateWithLifecycle()

    val bestSellers = remember(allMenu) {
        allMenu.filter { it.isBestSeller }
    }

    val avgRating = remember(reviews) {
        if (reviews.isEmpty()) 5.0 else reviews.map { it.rating }.average()
    }

    var showContactDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 0.dp, top = 0.dp, end = 0.dp, bottom = 24.dp)
    ) {
        // Hero Section Spot
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1544025162-d76694265947?q=80&w=800",
                    contentDescription = "Rotli Ambiance",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, RotliDarkChocolate.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Hello, ${if (currentUser?.username == "guest") "Guest" else (currentUser?.fullName ?: "Guest")}!",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Authentic Flavors.\nMemorable Family Times.",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        lineHeight = 32.sp
                    )
                }
            }
        }

        // Quick Actions Row
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ActionIconBtn(
                        icon = Icons.Default.RestaurantMenu,
                        label = "Browse Menu",
                        color = RotliAmber,
                        onClick = { viewModel.setTab(MainTab.Menu) }
                    )
                    ActionIconBtn(
                        icon = Icons.Default.TableBar,
                        label = "Book Table",
                        color = RotliClay,
                        onClick = { viewModel.setTab(MainTab.Book) }
                    )
                    ActionIconBtn(
                        icon = Icons.Default.ChatBubbleOutline,
                        label = "Send Message",
                        color = Color(0xFF0F9D58),
                        onClick = { showContactDialog = true }
                    )
                }
            }
        }

        // Why Choose Us Info
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Why Choose Rotli",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = RotliDarkChocolate
                )
                Spacer(modifier = Modifier.height(12.dp))

                WhyChooseCard(
                    icon = Icons.Default.Restaurant,
                    title = "Multicuisine Excellence",
                    desc = "A grand curated path through authentic Indian, spicy Asian, and Continental specialties engineered by top gourmet chefs."
                )
                WhyChooseCard(
                    icon = Icons.Default.FamilyRestroom,
                    title = "Family Ambience focus",
                    desc = "Warm hospitality and carefully detailed, comfortable spaces designed strictly for memorable family celebrations and clean casual dining."
                )
                WhyChooseCard(
                    icon = Icons.Default.Eco,
                    title = "Farm-fresh Ingredients",
                    desc = "100% pure butter, local vegetables, clean hand-ground spices ensuring nutrient-rich wellness in every platter."
                )
            }
        }

        // Best Sellers Carousel
        if (bestSellers.isNotEmpty()) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Chef's Best Sellers",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = RotliDarkChocolate,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(bestSellers) { item ->
                            FeaturedDishCard(item = item, onAdd = { viewModel.addItemToBasket(item) })
                        }
                    }
                }
            }
        }

        // Customer Reviews Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Customer Reviews",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = RotliDarkChocolate
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = String.format("%.1f", avgRating),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = RotliAmber
                            )
                            StarRatingDisplay(rating = avgRating.toInt(), starSize = 14.dp)
                            Text(
                                text = "(${reviews.size})",
                                fontSize = 12.sp,
                                color = RotliClay
                            )
                        }
                    }

                    Button(
                        onClick = { showReviewDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("WRITE A REVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (reviews.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No reviews yet. Be the first to leave a feedback!", color = RotliClay, fontSize = 13.sp)
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(reviews) { r ->
                            Card(
                                modifier = Modifier
                                    .width(260.dp)
                                    .height(110.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, RotliClay.copy(alpha = 0.15f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = r.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = RotliDarkChocolate,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StarRatingDisplay(rating = r.rating, starSize = 12.dp)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = r.reviewText,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        color = RotliClay,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showContactDialog) {
        RotliContactDialog(
            viewModel = viewModel,
            onDismiss = { showContactDialog = false }
        )
    }

    if (showReviewDialog) {
        RotliReviewDialog(
            viewModel = viewModel,
            onDismiss = { showReviewDialog = false }
        )
    }
}

@Composable
fun ActionIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = RotliDarkChocolate)
    }
}

@Composable
fun WhyChooseCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RotliAmber.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = RotliAmber)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RotliDarkChocolate)
            Spacer(modifier = Modifier.height(2.dp))
            Text(desc, fontSize = 12.sp, color = RotliClay, lineHeight = 18.sp)
        }
    }
}

@Composable
fun FeaturedDishCard(
    item: MenuItemEntity,
    onAdd: () -> Unit
) {
    var checkmarkVisible by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .width(200.dp)
            .height(240.dp)
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    color = if (item.isVeg) RotliGreen else RotliRed,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Text(
                        text = if (item.isVeg) "VEG" else "NON-VEG",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        item.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = RotliDarkChocolate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "₹${item.price.toInt()} • ${item.kcal} kcal",
                        fontSize = 12.sp,
                        color = RotliAmber,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        onAdd()
                        checkmarkVisible = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (checkmarkVisible) RotliGreen else RotliAmber
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    if (checkmarkVisible) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Added", modifier = Modifier.size(16.dp), tint = Color.White)
                        LaunchedEffect(Unit) {
                            kotlinx.coroutines.delay(1200)
                            checkmarkVisible = false
                        }
                    } else {
                        Text("ADD +", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// --- TAB 2: CATAGORIZED MENU SCREEN ---
@Composable
fun RotliMenuTab(viewModel: RotliViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val isVegOnly by viewModel.vegOnlyFilter.collectAsStateWithLifecycle()
    val menuList by viewModel.filteredMenuItems.collectAsStateWithLifecycle()

    val categories = listOf("All", "Soups", "Starters", "Punjabi", "Chinese", "South Indian", "Biryani")

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Filter Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(0.dp, 0.dp, 16.dp, 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search delicious rotli & curries...") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = RotliOffWhite,
                        unfocusedContainerColor = RotliOffWhite,
                        focusedIndicatorColor = RotliAmber
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Veg Only", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = isVegOnly,
                        onCheckedChange = { viewModel.toggleVegFilter() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = RotliGreen,
                            checkedTrackColor = RotliGreen.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }

        // Horizontal Category Tab Slider
        LazyRow(
            modifier = Modifier.padding(vertical = 12.dp),
            contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                Surface(
                    color = if (isSelected) RotliAmber else Color.White,
                    border = BorderStroke(1.dp, if (isSelected) RotliAmber else RotliClay.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.clickable { viewModel.setCategory(cat) }
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else RotliDarkChocolate,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Vertical Categorized Dish Item Grid list
        if (menuList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.HourglassEmpty, contentDescription = "No Food", modifier = Modifier.size(48.dp), tint = RotliClay)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No matched culinary found", color = RotliClay, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(menuList) { item ->
                    DishRowCard(item = item, onAdd = { viewModel.addItemToBasket(item) })
                }
            }
        }
    }
}

@Composable
fun DishRowCard(
    item: MenuItemEntity,
    onAdd: () -> Unit
) {
    var checkmarkVisible by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    color = if (item.isVeg) RotliGreen else RotliRed,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .padding(4.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Text(
                        text = if (item.isVeg) "V" else "NV",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RotliDarkChocolate,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "₹${item.price.toInt()}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RotliAmber
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    fontSize = 12.sp,
                    color = RotliClay,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = RotliAmber.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "${item.kcal} kcal",
                            color = RotliAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Button(
                        onClick = {
                            onAdd()
                            checkmarkVisible = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (checkmarkVisible) RotliGreen else RotliAmber
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        if (checkmarkVisible) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Added", modifier = Modifier.size(16.dp), tint = Color.White)
                            LaunchedEffect(Unit) {
                                kotlinx.coroutines.delay(1200)
                                checkmarkVisible = false
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 3: RESERVATIONS ENGINE COMPOSABLE ---
@Composable
fun RotliBookTab(viewModel: RotliViewModel) {
    var successMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(start = 0.dp, top = 0.dp, end = 0.dp, bottom = 80.dp)
    ) {
        item {
            Text(
                text = "Reserve a Table",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = RotliDarkChocolate
            )
            Text(
                text = "Secure your perfect fine dining spot and we'll save your reservation in Room.",
                fontSize = 13.sp,
                color = RotliClay
            )
        }

        if (successMessage != null) {
            item {
                Surface(
                    color = RotliGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RotliGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Reservation Confirmed!", color = RotliGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(successMessage ?: "", color = RotliClay, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            ReservationFormComponent(
                viewModel = viewModel,
                onSuccess = { msg ->
                    successMessage = msg
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            SavedReservationsListSection(viewModel = viewModel)
        }
    }
}

@Composable
fun SavedReservationsListSection(viewModel: RotliViewModel) {
    val reservations by viewModel.userReservationsState.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_reservations_list_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Your Saved Reservations",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = RotliDarkChocolate,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(top = 8.dp)
        )
        
        if (reservations.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, RotliClay.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No saved table reservations found in Room. Book your slot above!",
                        color = RotliClay,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            reservations.forEach { res ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("saved_reservation_item_${res.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, RotliClay.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = res.fullName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = RotliDarkChocolate
                            )
                            Surface(
                                color = when (res.status) {
                                    "Confirmed" -> RotliGreen.copy(alpha = 0.12f)
                                    "Seated" -> Color(0xFF0F9D58).copy(alpha = 0.12f)
                                    else -> RotliAmber.copy(alpha = 0.12f)
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = res.status.uppercase(),
                                    color = when (res.status) {
                                        "Confirmed" -> RotliGreen
                                        "Seated" -> Color(0xFF0F9D58)
                                        else -> RotliAmber
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "PARTY SIZE",
                                    fontSize = 9.sp,
                                    color = RotliClay,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${res.guestCount} Guests",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RotliDarkChocolate
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "DATE & TIME",
                                    fontSize = 9.sp,
                                    color = RotliClay,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${res.date} at ${res.timeSlot}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RotliDarkChocolate
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 4: PROFILE & HISTORY ---
@Composable
fun RotliProfileTab(viewModel: RotliViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val myBookings by viewModel.userReservationsState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Guest Demo Awareness Banner
        if (currentUser?.username == "guest") {
            item {
                Surface(
                    color = RotliAmber.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RotliAmber.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Guest Mode", tint = RotliAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Temporary Guest Session",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = RotliDarkChocolate
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You are currently exploring as a demo guest. To access customizable table reservations, place orders, and save your personal dining profile, please register or sign in.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = RotliClay
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("SIGN IN / REGISTER", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // User primary profile card
        item {
            val isGuestMode = currentUser == null || currentUser?.username == "guest"
            Card(
                colors = CardDefaults.cardColors(containerColor = RotliDarkChocolate),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(RotliAmber),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isGuestMode) "G" else (currentUser?.fullName?.take(2) ?: "GU").uppercase(),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = if (isGuestMode) "Not Logged In" else (currentUser?.fullName ?: ""),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = if (isGuestMode) "Guest Session (Unregistered)" else "Email: ${currentUser?.email ?: ""}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = if (isGuestMode) "Please sign in to save your bookings & details" else "Phone: ${currentUser?.phone ?: ""}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Reservation history logs
        item {
            Text(
                text = "My Table Bookings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = RotliDarkChocolate,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (myBookings.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.EventBusy, contentDescription = "No Reservations", modifier = Modifier.size(36.dp), tint = RotliClay)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("No table bookings requested yet", color = RotliClay, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(myBookings) { res ->
                GuestBookingLogCard(res = res)
            }
        }
    }
}

@Composable
fun GuestBookingLogCard(res: ReservationEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dinner for ${res.guestCount} pax",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = RotliDarkChocolate
                )

                val (badgeBg, badgeFg) = when (res.status) {
                    "Confirmed" -> RotliGreen.copy(alpha = 0.12f) to RotliGreen
                    "Seated" -> Color(0xFF0F9D58).copy(alpha = 0.12f) to Color(0xFF0F9D58)
                    "Cancelled" -> RotliRed.copy(alpha = 0.12f) to RotliRed
                    else -> RotliAmber.copy(alpha = 0.12f) to RotliAmber
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = res.status.uppercase(),
                        color = badgeFg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = RotliOffWhite, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("DATE & TIME", color = RotliClay, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("${res.date} at ${res.timeSlot}", fontSize = 13.sp, color = RotliDarkChocolate, fontWeight = FontWeight.SemiBold)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("TABLE REFERENCE", color = RotliClay, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (res.tableNumber.isNotBlank()) "Table ${res.tableNumber}" else "Awaiting Room Assignment",
                        fontSize = 13.sp,
                        color = if (res.tableNumber.isNotBlank()) RotliAmber else RotliClay,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- ADMIN 1: RESERVATION & DATABASE MENU MANAGEMENT ---
@Composable
fun RotliAdminTab(viewModel: RotliViewModel) {
    val reservations by viewModel.allReservationsState.collectAsStateWithLifecycle()
    val menuItems by viewModel.allMenuItemsState.collectAsStateWithLifecycle()
    val orders by viewModel.allOrdersState.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("Bookings") } // Bookings, Orders, or Database
    var adminEditDialogItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var showAddMenuItemDialog by remember { mutableStateOf(false) }
    var showManagerOrderDialog by remember { mutableStateOf(false) }
    var managerToDelete by remember { mutableStateOf<UserEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Staff details active session banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = RotliOffWhite),
            border = BorderStroke(1.dp, RotliAmber.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(RotliAmber),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Staff Role", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = currentUser?.fullName ?: "Restaurant Staff Member",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = RotliDarkChocolate
                        )
                        Text(
                            text = "Portal Session • ${if (currentUser?.username == "owner") "Restaurant Owner" else "Restaurant Manager"}",
                            fontSize = 11.sp,
                            color = RotliClay
                        )
                    }
                }
                
                Surface(
                    color = RotliAmber,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (currentUser?.username == "owner") "OWNER PASS" else "MANAGER PASS",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        val showStaffTab = currentUser?.username == "owner"
        TabRow(
            selectedTabIndex = when (activeSubTab) {
                "Bookings" -> 0
                "Order Behalf" -> 1
                "Kitchen View" -> 2
                "Database" -> 3
                else -> 4
            },
            containerColor = Color.White,
            contentColor = RotliAmber
        ) {
            Tab(
                selected = activeSubTab == "Bookings",
                onClick = { activeSubTab = "Bookings" },
                text = { Text("Bookings", fontWeight = FontWeight.Bold, fontSize = 10.sp) }
            )
            Tab(
                selected = activeSubTab == "Order Behalf",
                onClick = { activeSubTab = "Order Behalf" },
                text = { Text("Order Behalf", fontWeight = FontWeight.Bold, fontSize = 10.sp) }
            )
            Tab(
                selected = activeSubTab == "Kitchen View",
                onClick = { activeSubTab = "Kitchen View" },
                text = { Text("Kitchen (${orders.count { it.status == "Pending" || it.status == "Kitchen Preparing" }})", fontWeight = FontWeight.Bold, fontSize = 10.sp) }
            )
            Tab(
                selected = activeSubTab == "Database",
                onClick = { activeSubTab = "Database" },
                text = { Text("Menu DB", fontWeight = FontWeight.Bold, fontSize = 10.sp) }
            )
            if (showStaffTab) {
                Tab(
                    selected = activeSubTab == "Staff",
                    onClick = { activeSubTab = "Staff" },
                    text = { Text("Managers", fontWeight = FontWeight.Bold, fontSize = 10.sp) }
                )
            }
        }

        when (activeSubTab) {
            "Bookings" -> {
                // Summary Dashboard Header KPIs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KPIBadge(label = "Total", count = reservations.size.toString(), color = RotliAmber, modifier = Modifier.weight(1f))
                    KPIBadge(label = "Pending", count = reservations.count { it.status == "Pending" }.toString(), color = RotliAmber, modifier = Modifier.weight(1f))
                    KPIBadge(label = "Seated", count = reservations.count { it.status == "Seated" }.toString(), color = RotliGreen, modifier = Modifier.weight(1f))
                    KPIBadge(label = "Confirmed", count = reservations.count { it.status == "Confirmed" }.toString(), color = Color(0xFF0F9D58), modifier = Modifier.weight(1f))
                }

                if (reservations.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No guest table reservations found in database", color = RotliClay)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(reservations) { res ->
                            AdminBookingCard(
                                res = res,
                                onUpdate = { status, table -> viewModel.updateReservationStatus(res.id, status, table) },
                                onDelete = { viewModel.deleteReservation(res.id) }
                            )
                        }
                    }
                }
            }
            "Order Behalf" -> {
                RotliOrderOnBehalfView(viewModel = viewModel)
            }
            "Kitchen View" -> {
                RotliKitchenView(viewModel = viewModel)
            }
            "Database" -> {
                // DATABASE MANAGER SUBTAB
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dynamic Food Database", fontWeight = FontWeight.Bold, color = RotliDarkChocolate, fontSize = 16.sp)
                            Button(
                                onClick = { showAddMenuItemDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("ADD NEW ITEM", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(menuItems) { item ->
                                AdminMenuItemRow(
                                    item = item,
                                    onEdit = { adminEditDialogItem = item },
                                    onDelete = { viewModel.deleteMenuItem(item) }
                                )
                            }
                        }
                    }
                }
            }
            "Staff" -> {
                val users by viewModel.allUsersState.collectAsStateWithLifecycle()
                val managers = users.filter { it.isManager }
                val sdf = remember { java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault()) }
                var staffSubTab by remember { mutableStateOf("Directory") }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Title and toggle tabs
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Security & Staff Directory",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = RotliDarkChocolate
                        )
                        
                        Row(
                            modifier = Modifier
                                .background(RotliOffWhite, RoundedCornerShape(8.dp))
                                .padding(2.dp)
                        ) {
                            listOf("Directory", "Gmail Console").forEach { tabName ->
                                val isSelected = staffSubTab == tabName
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) Color.White else Color.Transparent,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { staffSubTab = tabName }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = tabName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) RotliDarkChocolate else RotliClay
                                    )
                                }
                            }
                        }
                    }

                    if (staffSubTab == "Directory") {
                        Text(
                            text = "Review and approve/reject newly registered manager requests or delete/remove them from the system safely.",
                            fontSize = 11.sp,
                            color = RotliClay,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (managers.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No staff manager accounts found.", color = RotliClay, fontSize = 13.sp)
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 80.dp)
                            ) {
                                items(managers) { mgr ->
                                    val regDateStr = try {
                                        sdf.format(java.util.Date(mgr.createdAt))
                                    } catch (e: Exception) {
                                        "N/A"
                                    }

                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = when (mgr.status) {
                                                "Approved" -> Color(0xFF2E7D32).copy(alpha = 0.3f)
                                                "Rejected" -> Color(0xFFC62828).copy(alpha = 0.3f)
                                                else -> RotliAmber.copy(alpha = 0.3f)
                                            }
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = mgr.fullName,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        color = RotliDarkChocolate
                                                    )
                                                    Text(
                                                        text = "ID: @${mgr.username}",
                                                        fontSize = 12.sp,
                                                        color = RotliClay,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }

                                                val (badgeBg, badgeText, badgeLabel) = when (mgr.status) {
                                                    "Approved" -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "APPROVED")
                                                    "Rejected" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "REJECTED")
                                                    else -> Triple(Color(0xFFFFF8E1), Color(0xFFFFB300), "PENDING")
                                                }

                                                Surface(
                                                    color = badgeBg,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = badgeLabel,
                                                        color = badgeText,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))
                                            HorizontalDivider(color = RotliOffWhite, thickness = 1.dp)
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text(text = "📞 Phone: ${mgr.phone}", fontSize = 12.sp, color = RotliDarkChocolate)
                                            Text(text = "✉️ Email: ${mgr.email}", fontSize = 12.sp, color = RotliDarkChocolate)
                                            Text(text = "📅 Registered: $regDateStr", fontSize = 11.sp, color = RotliClay)

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(
                                                    onClick = { managerToDelete = mgr },
                                                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFFC62828))
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete manager"
                                                    )
                                                }
                                                
                                                if (mgr.status != "Rejected") {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    OutlinedButton(
                                                        onClick = { viewModel.rejectUser(mgr.username) },
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                                        border = BorderStroke(1.dp, Color(0xFFC62828)),
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        modifier = Modifier.height(36.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Reject",
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Reject", fontSize = 11.sp)
                                                    }
                                                }

                                                if (mgr.status != "Approved") {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Button(
                                                        onClick = { viewModel.approveUser(mgr.username) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        modifier = Modifier.height(36.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Approve",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Approve", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val gmailToken by viewModel.gmailAccessToken.collectAsStateWithLifecycle()
                        val gmailDest by viewModel.gmailRecipient.collectAsStateWithLifecycle()
                        val mailLogs by viewModel.notifications.collectAsStateWithLifecycle()

                        var tokenInput by remember { mutableStateOf(gmailToken) }
                        var destInput by remember { mutableStateOf(gmailDest) }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, RotliOffWhite),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Gmail Live Alert Relay Settings",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = RotliDarkChocolate
                                        )
                                        Text(
                                            text = "Configure Gmail API to pass raw MIME alerts to the owner whenever a new manager signs up.",
                                            fontSize = 11.sp,
                                            color = RotliClay,
                                            modifier = Modifier.padding(bottom = 12.dp)
                                        )

                                        OutlinedTextField(
                                            value = destInput,
                                            onValueChange = { destInput = it },
                                            label = { Text("Owner Alert Recipient Email", fontSize = 12.sp) },
                                            modifier = Modifier.fillMaxWidth(),
                                            textStyle = TextStyle(fontSize = 13.sp),
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp)
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = tokenInput,
                                            onValueChange = { tokenInput = it },
                                            label = { Text("Gmail OAuth Access Token (Optional)", fontSize = 12.sp) },
                                            placeholder = { Text("ya29.a0Ac...", fontSize = 12.sp) },
                                            modifier = Modifier.fillMaxWidth(),
                                            textStyle = TextStyle(fontSize = 13.sp),
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp)
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Button(
                                            onClick = {
                                                viewModel.updateGmailCredentials(tokenInput, destInput)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = RotliDarkChocolate),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Save Gateway Configuration", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }

                                        if (gmailToken.isEmpty()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "ℹ️ Standard Mode: When token is empty, registrations are logged inside the Mock Dispatch history below. To route emails directly to gmail, paste a Google OAuth token.",
                                                fontSize = 10.sp,
                                                color = RotliClay,
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "Automated Security Logs (${mailLogs.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = RotliDarkChocolate,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                                )
                            }

                            if (mailLogs.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(12.dp)
                                        ) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "No manager registrations have been triggered yet. Mock emails will be recorded here once a Manager signs up.",
                                                color = RotliClay,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(mailLogs) { mail ->
                                    var isExpanded by remember { mutableStateOf(false) }
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, RotliOffWhite),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = mail.subject,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = RotliDarkChocolate
                                                    )
                                                    Text(
                                                        text = "Target: ${mail.toEmail}",
                                                        fontSize = 11.sp,
                                                        color = RotliClay
                                                    )
                                                }
                                                Surface(
                                                    color = if (mail.isRealGmailSent) Color(0xFFE8F5E9) else Color(0xFFF5F5F5),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (mail.isRealGmailSent) "GMAIL RELAYED" else "MOCK RECORDED",
                                                        color = if (mail.isRealGmailSent) Color(0xFF2E7D32) else RotliClay,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Status: ${mail.status}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (mail.isRealGmailSent) Color(0xFF2E7D32) else Color(0xFFE65100)
                                            )

                                            if (mail.errorMessage != null) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Response: ${mail.errorMessage}",
                                                    fontSize = 10.sp,
                                                    color = Color(0xFFC62828),
                                                    lineHeight = 13.sp
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            HorizontalDivider(color = RotliOffWhite, thickness = 1.dp)
                                            Spacer(modifier = Modifier.height(4.dp))

                                            TextButton(
                                                onClick = { isExpanded = !isExpanded },
                                                contentPadding = PaddingValues(0.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = if (isExpanded) "Hide MIME Content" else "Show Full MIME Message",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = RotliDarkChocolate
                                                    )
                                                    Icon(
                                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                        contentDescription = "Toggle info",
                                                        modifier = Modifier.size(16.dp),
                                                        tint = RotliDarkChocolate
                                                    )
                                                }
                                            }

                                            if (isExpanded) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(RotliOffWhite, RoundedCornerShape(6.dp))
                                                        .padding(10.dp)
                                                ) {
                                                    Text(
                                                        text = mail.body,
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = RotliDarkChocolate,
                                                        lineHeight = 14.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (adminEditDialogItem != null) {
        AdminEditMenuItemDialog(
            item = adminEditDialogItem!!,
            onDismiss = { adminEditDialogItem = null },
            onSave = { updated ->
                viewModel.updateMenuItem(updated)
                adminEditDialogItem = null
            }
        )
    }

    if (showAddMenuItemDialog) {
        AdminAddMenuItemDialog(
            onDismiss = { showAddMenuItemDialog = false },
            onSave = { name, cat, price, desc, url, isVeg, kcal, bestSeller ->
                viewModel.addNewMenuItem(name, cat, price, desc, url, isVeg, kcal, bestSeller)
                showAddMenuItemDialog = false
            }
        )
    }

    if (showManagerOrderDialog) {
         ManagerPlaceOrderDialog(
             viewModel = viewModel,
             onDismiss = { showManagerOrderDialog = false }
         )
    }

    if (managerToDelete != null) {
        AlertDialog(
            onDismissRequest = { managerToDelete = null },
            title = {
                Text(
                    text = "Confirm Deletion",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = RotliDarkChocolate
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete manager @${managerToDelete?.username} (${managerToDelete?.fullName})? This action cannot be undone and will immediately revoke their access.",
                    fontSize = 13.sp,
                    color = RotliClay
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        managerToDelete?.username?.let { username ->
                            viewModel.deleteUser(username)
                        }
                        managerToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Delete Manager", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { managerToDelete = null }) {
                    Text("Cancel", color = RotliClay, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun AdminOrderCard(
    order: com.example.data.OrderEntity,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("admin_order_card_${order.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = RotliAmber.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = order.tableNumber,
                            color = RotliAmber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = order.customerName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = RotliDarkChocolate
                        )
                        Text(
                            text = "Direct order to kitchen",
                            fontSize = 11.sp,
                            color = RotliClay
                        )
                    }
                }

                val statusColor = when (order.status) {
                    "Pending" -> RotliAmber
                    "Kitchen Preparing" -> Color(0xFF2196F3)
                    "In Transit" -> Color(0xFF9C27B0)
                    "Served" -> RotliGreen
                    else -> RotliClay
                }

                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = order.status.uppercase(),
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = RotliOffWhite, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ITEMS SUMMARY",
                fontSize = 9.sp,
                color = RotliClay,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = order.itemsSummary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = RotliDarkChocolate,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            if (order.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "KITCHEN INSTRUCTIONS: \"${order.notes}\"",
                    fontSize = 11.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = RotliClay
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("BILL AMOUNT", fontSize = 9.sp, color = RotliClay, fontWeight = FontWeight.Bold)
                    Text("₹${order.totalPrice.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RotliAmber)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (order.status) {
                        "Pending" -> {
                            Button(
                                onClick = { onUpdateStatus("Kitchen Preparing") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("PREPARE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        "Kitchen Preparing" -> {
                            Button(
                                onClick = { onUpdateStatus("Served") },
                                colors = ButtonDefaults.buttonColors(containerColor = RotliGreen),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("SERVE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        "Served" -> {
                            Button(
                                onClick = { onUpdateStatus("Completed") },
                                colors = ButtonDefaults.buttonColors(containerColor = RotliDarkChocolate),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("COMPLETE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Order", tint = RotliRed)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerPlaceOrderDialog(
    viewModel: RotliViewModel,
    onDismiss: () -> Unit
) {
    val menuItems by viewModel.allMenuItemsState.collectAsStateWithLifecycle()
    
    var customerName by remember { mutableStateOf("") }
    var tableNumber by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    
    val selectedQuantities = remember { mutableStateMapOf<MenuItemEntity, Int>() }
    
    val totalBill = remember(selectedQuantities.size) {
        selectedQuantities.entries.sumOf { it.key.price * it.value }
    }
    
    val isFormValid = customerName.isNotBlank() && selectedQuantities.any { it.value > 0 }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Floor Direct Service Order",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                    color = RotliDarkChocolate,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Customer Name / Table Guest") },
                        placeholder = { Text("E.g. Mr. Patel") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("mgr_cust_name")
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Table:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RotliClay)
                        val tables = listOf("1", "2", "3", "4", "5", "6", "12", "15")
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(tables) { t ->
                                val isSelected = tableNumber == t
                                Surface(
                                    modifier = Modifier.clickable { tableNumber = t },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) RotliAmber else RotliOffWhite,
                                ) {
                                    Text(
                                        text = "T$t",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else RotliDarkChocolate,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    Text(
                        text = "ADD MENU ITEMS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = RotliClay,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(menuItems) { item ->
                            val qty = selectedQuantities[item] ?: 0
                            Card(
                                colors = CardDefaults.cardColors(containerColor = RotliOffWhite),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = RotliDarkChocolate)
                                        Text("₹${item.price.toInt()}", fontSize = 11.sp, color = RotliAmber)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (qty > 0) {
                                            IconButton(
                                                onClick = {
                                                    if (qty == 1) {
                                                        selectedQuantities.remove(item)
                                                    } else {
                                                        selectedQuantities[item] = qty - 1
                                                    }
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Decrease", tint = RotliRed, modifier = Modifier.size(16.dp))
                                            }
                                            Text(text = qty.toString(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        IconButton(
                                            onClick = { selectedQuantities[item] = qty + 1 },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = RotliGreen, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Kitchen instructions") },
                        placeholder = { Text("E.g. Extra hot, no garnish") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("mgr_notes")
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = RotliOffWhite, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total billing estimate:", fontSize = 11.sp, color = RotliClay)
                    Text("₹${totalBill.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RotliAmber)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("CANCEL", fontSize = 10.sp)
                    }
                    Button(
                        onClick = {
                            if (isFormValid) {
                                val summary = selectedQuantities.entries
                                    .filter { it.value > 0 }
                                    .joinToString(", ") { "${it.key.name} x${it.value}" }
                                viewModel.placeOrder(
                                    customerName = customerName,
                                    tableNumber = "Table $tableNumber",
                                    itemsSummary = summary,
                                    totalPrice = totalBill,
                                    notes = notes.ifBlank { "Floor Service" }
                                ) {
                                    onDismiss()
                                }
                            }
                        },
                        enabled = isFormValid,
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        modifier = Modifier.weight(1.5f).testTag("mgr_submit_order")
                    ) {
                        Text("DIRECT SEND KITCHEN", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun KPIBadge(
    label: String,
    count: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label.uppercase(), fontSize = 9.sp, color = color, fontWeight = FontWeight.Bold)
            Text(count, fontSize = 18.sp, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminBookingCard(
    res: ReservationEntity,
    onUpdate: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    var tableInput by remember { mutableStateOf(res.tableNumber) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = res.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RotliDarkChocolate)
                    Text(text = "${res.phone} • Occasion: ${res.occasion}", fontSize = 12.sp, color = RotliClay)
                }

                Surface(
                    color = when (res.status) {
                        "Confirmed" -> RotliGreen.copy(alpha = 0.12f)
                        "Seated" -> Color(0xFF0F9D58).copy(alpha = 0.12f)
                        "Cancelled" -> RotliRed.copy(alpha = 0.12f)
                        else -> RotliAmber.copy(alpha = 0.12f)
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = res.status.uppercase(),
                        color = when (res.status) {
                            "Confirmed" -> RotliGreen
                            "Seated" -> Color(0xFF0F9D58)
                            "Cancelled" -> RotliRed
                            else -> RotliAmber
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = RotliOffWhite)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("DATE & TIME SLOT", fontSize = 10.sp, color = RotliClay, fontWeight = FontWeight.Bold)
                    Text("${res.date} at ${res.timeSlot} (${res.guestCount} pax)", fontSize = 13.sp, color = RotliDarkChocolate, fontWeight = FontWeight.SemiBold)
                }

                // Table Assign Input
                OutlinedTextField(
                    value = tableInput,
                    onValueChange = { tableInput = it },
                    placeholder = { Text("Table No.") },
                    singleLine = true,
                    modifier = Modifier.width(100.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (res.status == "Pending") {
                    Button(
                        onClick = { onUpdate("Confirmed", tableInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Confirm", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (res.status == "Confirmed") {
                    Button(
                        onClick = { onUpdate("Seated", tableInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Seat Guest", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (res.status != "Cancelled" && res.status != "Checked-in") {
                    OutlinedButton(
                        onClick = { onUpdate("Cancelled", tableInput) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RotliRed),
                        border = BorderStroke(1.dp, RotliRed),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .background(RotliRed.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                        .size(40.dp)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Booking", tint = RotliRed)
                }
            }
        }
    }
}

@Composable
fun AdminMenuItemRow(
    item: MenuItemEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RotliDarkChocolate)
                Text("Category: ${item.category} • Price: ₹${item.price.toInt()}", fontSize = 12.sp, color = RotliClay)
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Item", tint = RotliAmber)
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Item", tint = RotliRed)
                }
            }
        }
    }
}

// --- ADMIN 2: CUSTOM MESSAGES FEED ---
@Composable
fun RotliAdminMessagesTab(viewModel: RotliViewModel) {
    val messages by viewModel.allMessagesState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Guest Messages",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = RotliDarkChocolate
        )
        Text(
            text = "Direct reviews, suggestions, or table booking inquiries posted by guests.",
            fontSize = 13.sp,
            color = RotliClay
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (messages.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No contact messages from guests found", color = RotliClay)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 0.dp, top = 0.dp, end = 0.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(messages) { msg ->
                    AdminMessageCard(msg = msg, onDelete = { viewModel.deleteContactMessage(msg) })
                }
            }
        }
    }
}

@Composable
fun AdminMessageCard(
    msg: ContactMessageEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = msg.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RotliDarkChocolate)
                    Text(text = "Email: ${msg.email} | Phone: ${msg.phone}", fontSize = 12.sp, color = RotliClay)
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.background(RotliRed.copy(alpha = 0.08f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Msg", tint = RotliRed)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = RotliOffWhite)
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = RotliOffWhite,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = msg.message,
                    fontSize = 13.sp,
                    color = RotliDarkChocolate,
                    modifier = Modifier.padding(16.dp),
                    lineHeight = 20.sp
                )
            }
        }
    }
}

// --- DIALOGS: CONTACT, BASKET, ADD/EDIT MENU ---

@Composable
fun RotliContactDialog(
    viewModel: RotliViewModel,
    onDismiss: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var name by remember(currentUser) { 
        mutableStateOf(if (currentUser?.username == "guest") "" else (currentUser?.fullName ?: "")) 
    }
    var email by remember(currentUser) { 
        mutableStateOf(if (currentUser?.username == "guest" || currentUser?.email == "guest@rotli.com") "" else (currentUser?.email ?: "")) 
    }
    var phone by remember(currentUser) { 
        mutableStateOf(if (currentUser?.username == "guest" || currentUser?.phone == "Not Registered") "" else (currentUser?.phone ?: "")) 
    }
    var message by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isSubmitted) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = RotliGreen, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Message Sent Successfully!", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RotliDarkChocolate)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Rotli's culinary concierge will verify your inquiry.", textAlign = TextAlign.Center, fontSize = 13.sp, color = RotliClay)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("CLOSE")
                    }
                } else {
                    Text("Send Message / Review", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = RotliDarkChocolate)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Your Message / Food Review") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RotliClay),
                            border = BorderStroke(1.dp, RotliClay),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CANCEL")
                        }
                        Button(
                            onClick = {
                                if (name.isNotBlank() && message.isNotBlank()) {
                                    viewModel.submitContactMessage(name, email, phone, message) {
                                        isSubmitted = true
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("SEND MESSAGE", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
   
@Composable
fun RestaurantQRCode(
    amount: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE2D6D2), RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .size(140.dp)
                    .background(Color.White)
            ) {
                val sizePx = size.width
                val blocksCount = 21
                val blockSize = sizePx / blocksCount

                drawRect(color = Color.White)

                // Finder Pattern helper
                fun drawFinderPattern(row: Int, col: Int) {
                    val x = col * blockSize
                    val y = row * blockSize
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(blockSize * 7, blockSize * 7)
                    )
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(x + blockSize, y + blockSize),
                        size = androidx.compose.ui.geometry.Size(blockSize * 5, blockSize * 5)
                    )
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(x + blockSize * 2, y + blockSize * 2),
                        size = androidx.compose.ui.geometry.Size(blockSize * 3, blockSize * 3)
                    )
                }

                drawFinderPattern(0, 0)
                drawFinderPattern(0, blocksCount - 7)
                drawFinderPattern(blocksCount - 7, 0)

                for (i in 8 until blocksCount - 8) {
                    if (i % 2 == 0) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(i * blockSize, 6 * blockSize),
                            size = androidx.compose.ui.geometry.Size(blockSize, blockSize)
                        )
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(6 * blockSize, i * blockSize),
                            size = androidx.compose.ui.geometry.Size(blockSize, blockSize)
                        )
                    }
                }

                val r = java.util.Random(42L)
                for (row in 0 until blocksCount) {
                    for (col in 0 until blocksCount) {
                        val insideTopLeft = row < 8 && col < 8
                        val insideTopRight = row < 8 && col >= blocksCount - 8
                        val insideBottomLeft = row >= blocksCount - 8 && col < 8
                        val isTimingLine = row == 6 || col == 6

                        if (!insideTopLeft && !insideTopRight && !insideBottomLeft && !isTimingLine) {
                            if (r.nextBoolean()) {
                                drawRect(
                                    color = Color.Black,
                                    topLeft = Offset(col * blockSize, row * blockSize),
                                    size = androidx.compose.ui.geometry.Size(blockSize, blockSize)
                                )
                            }
                        }
                    }
                }

                val centerOffset = (blocksCount / 2 - 1) * blockSize
                drawRect(
                    color = Color.White,
                    topLeft = Offset(centerOffset - blockSize, centerOffset - blockSize),
                    size = androidx.compose.ui.geometry.Size(blockSize * 4, blockSize * 4)
                )
                drawRect(
                    color = Color(0xFF8D4B00),
                    topLeft = Offset(centerOffset, centerOffset),
                    size = androidx.compose.ui.geometry.Size(blockSize * 2, blockSize * 2)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "UPI: rotlimulticuisine@okaxis",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF2C1810)
            )
            Text(
                text = "Payable Amount: ₹${amount.toInt()}",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ROTLI MULTICUISINE BANK A/C\nA/C No: 50200088192734\nIFSC: HDFC0001212",
                fontSize = 10.sp,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF74584E),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun RotliBasketDialog(
    viewModel: RotliViewModel,
    onDismiss: () -> Unit
) {
    val basketMap by viewModel.basketItems.collectAsStateWithLifecycle()
    val totalPrice by viewModel.basketTotalPrice.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    
    var currentStep by remember { mutableStateOf(1) } // 1: Basket Selection, 2: Payment Customization, 3: Order Received
    var paymentType by remember { mutableStateOf("Payment after order") }
    var paymentMethod by remember { mutableStateOf("Cash") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                if (currentStep == 3) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Order Sent", tint = RotliGreen, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Order Received!", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = RotliDarkChocolate)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val confirmationTxt = if (paymentType == "Payment to reception") {
                            "Order has been placed and payment is scheduled at the front hospitality reception."
                        } else {
                            "Order has been confirmed! Please make the payment below using any bank or UPI application."
                        }
                        
                        Text(confirmationTxt, textAlign = TextAlign.Center, fontSize = 13.sp, color = RotliClay)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // QR Code specifically if "Payment after order" is selected
                        if (paymentType == "Payment after order") {
                            RestaurantQRCode(
                                amount = totalPrice,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Payment Details Summary Box
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RotliOffWhite,
                            border = BorderStroke(1.dp, RotliClay.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "ORDER SUMMARY",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RotliClay,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total Amount:", fontSize = 13.sp, color = RotliClay)
                                    Text("₹${totalPrice.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RotliAmber)
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(color = RotliClay.copy(alpha = 0.1f))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Flow Type:", fontSize = 13.sp, color = RotliClay)
                                    Text(paymentType, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RotliDarkChocolate)
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Method Selected:", fontSize = 13.sp, color = RotliClay)
                                    Text(paymentMethod, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RotliDarkChocolate)
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Est. Prep Time:", fontSize = 13.sp, color = RotliClay)
                                    Text("15 - 20 mins", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = RotliDarkChocolate)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                viewModel.clearBasket()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("DONE", fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (currentStep == 2) {
                    // Payment Setup Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { currentStep = 1 }) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = RotliDarkChocolate)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Payment Setup", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = RotliDarkChocolate)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("CHOOSE PAYMENT FLOW TYPE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RotliClay, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val pTypes = listOf(
                        Triple("Payment after order", "Pay at delivery/table once service is complete.", Icons.Default.Restaurant),
                        Triple("Payment to reception", "Pay at front cash counter/reception.", Icons.Default.Home)
                    )

                    pTypes.forEach { (type, desc, icon) ->
                        val isSelected = paymentType == type
                        Surface(
                            onClick = { paymentType = type },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) RotliAmber.copy(alpha = 0.08f) else RotliOffWhite,
                            border = BorderStroke(1.5.dp, if (isSelected) RotliAmber else Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = type,
                                    tint = if (isSelected) RotliAmber else RotliClay,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = type, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RotliDarkChocolate)
                                    Text(text = desc, fontSize = 11.sp, color = RotliClay)
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { paymentType = type },
                                    colors = RadioButtonDefaults.colors(selectedColor = RotliAmber, unselectedColor = RotliClay)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("SELECT PAYMENT METHOD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RotliClay, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val pMethods = listOf(
                        Triple("Cash", "Bills & Coins", Icons.Default.Home),
                        Triple("UPI", "Scan QR Code", Icons.Default.CheckCircle),
                        Triple("Card", "Tap or Swipe", Icons.Default.Person)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pMethods.forEach { (method, subtitle, icon) ->
                            val isSelected = paymentMethod == method
                            Surface(
                                onClick = { paymentMethod = method },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) RotliAmber.copy(alpha = 0.08f) else RotliOffWhite,
                                border = BorderStroke(1.5.dp, if (isSelected) RotliAmber else Color.Transparent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(80.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = method,
                                        tint = if (isSelected) RotliAmber else RotliClay,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = method, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RotliDarkChocolate)
                                    Text(text = subtitle, fontSize = 9.sp, color = RotliClay)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val basketDetails = basketMap.entries.joinToString("\n") { "• ${it.key.name} (Qty: ${it.value}, Subtotal: ₹${(it.key.price * it.value).toInt()})" }
                            val notificationMessage = if (paymentType == "Payment to reception") {
                                "Order has been placed and payment is at reception. Items selected for preparation:\n$basketDetails\nTotal Billing amount: ₹${totalPrice.toInt()}"
                            } else {
                                "Order has been placed with payment after order. Items selected for preparation:\n$basketDetails\nTotal Billing amount: ₹${totalPrice.toInt()}"
                            }
                            
                            viewModel.submitContactMessage(
                                name = currentUser?.fullName ?: "Resident Guest",
                                email = currentUser?.email ?: "guest@rotli.com",
                                phone = currentUser?.phone ?: "9876543210",
                                message = notificationMessage
                            ) {
                                // successful database insertion trigger 
                            }

                            val summary = basketMap.entries.joinToString(", ") { "${it.key.name} x${it.value}" }
                            viewModel.placeOrder(
                                customerName = currentUser?.fullName ?: "Customer Order",
                                tableNumber = "Table 5",
                                itemsSummary = summary,
                                totalPrice = totalPrice,
                                notes = "Online Checkout: $paymentType",
                                onSuccess = {}
                            )

                            currentStep = 3
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("COMPLETE ORDER (₹${totalPrice.toInt()})", fontWeight = FontWeight.Bold)
                    }
                } else if (currentStep == 4) {
                    var subIsLoginMode by remember { mutableStateOf(true) }
                    var subUsername by remember { mutableStateOf("") }
                    var subPassword by remember { mutableStateOf("") }
                    var subFullName by remember { mutableStateOf("") }
                    var subPhone by remember { mutableStateOf("") }
                    var subEmail by remember { mutableStateOf("") }
                    val authError by viewModel.authError.collectAsStateWithLifecycle()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { currentStep = 1 }) {
                                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = RotliDarkChocolate)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (subIsLoginMode) "Sign In Required" else "Register Account", 
                                    fontSize = 18.sp, 
                                    fontWeight = FontWeight.Bold, 
                                    fontFamily = FontFamily.Serif, 
                                    color = RotliDarkChocolate
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "To complete your order, please log in or register a real account first. Your selected basket items will be safely preserved!", 
                            fontSize = 12.sp, 
                            color = RotliClay,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (authError != null) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                color = RotliRed.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = authError ?: "",
                                    color = RotliRed,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = subUsername,
                            onValueChange = { subUsername = it },
                            label = { Text("Username", fontSize = 12.sp) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = RotliAmber,
                                focusedLabelColor = RotliAmber
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = subPassword,
                            onValueChange = { subPassword = it },
                            label = { Text("Password", fontSize = 12.sp) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = RotliAmber,
                                focusedLabelColor = RotliAmber
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!subIsLoginMode) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = subFullName,
                                onValueChange = { subFullName = it },
                                label = { Text("Full Name", fontSize = 12.sp) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = subPhone,
                                onValueChange = { subPhone = it },
                                label = { Text("Phone Number", fontSize = 12.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = subEmail,
                                onValueChange = { subEmail = it },
                                label = { Text("Email Address", fontSize = 12.sp) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (subIsLoginMode) {
                                    viewModel.login(subUsername, subPassword) {
                                        currentStep = 2
                                    }
                                } else {
                                    viewModel.register(subUsername, subPassword, subFullName, subPhone, subEmail) {
                                        currentStep = 2
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = if (subIsLoginMode) "LOG IN & PROCEED" else "REGISTER & PROCEED",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = { 
                                subIsLoginMode = !subIsLoginMode 
                                viewModel.clearAuthError()
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = if (subIsLoginMode) "New customer? Register here" else "Already have an account? Log in",
                                color = RotliAmber,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("My Basket Selection", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = RotliDarkChocolate)
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close Basket")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = 350.dp)
                    ) {
                        items(basketMap.entries.toList()) { entry ->
                            val item = entry.key
                            val qty = entry.value
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("₹${item.price.toInt()} each", fontSize = 11.sp, color = RotliClay)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { viewModel.removeItemFromBasket(item) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .border(1.dp, RotliClay, CircleShape)
                                    ) {
                                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Minus", modifier = Modifier.size(16.dp))
                                    }
                                    Text(qty.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    IconButton(
                                        onClick = { viewModel.addItemToBasket(item) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(RotliAmber, CircleShape)
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = RotliOffWhite)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL BILL", fontWeight = FontWeight.Bold, color = RotliClay, fontSize = 12.sp)
                        Text("₹${totalPrice.toInt()}", fontWeight = FontWeight.Bold, color = RotliAmber, fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (currentUser == null || currentUser?.username == "guest") {
                                viewModel.clearAuthError()
                                currentStep = 4
                            } else {
                                currentStep = 2
                            }
                        },
                        enabled = basketMap.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("CONFIRM DISPATCH PLAN", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Dialog to edit menu items in database
@Composable
fun AdminEditMenuItemDialog(
    item: MenuItemEntity,
    onDismiss: () -> Unit,
    onSave: (MenuItemEntity) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var category by remember { mutableStateOf(item.category) }
    var priceText by remember { mutableStateOf(item.price.toString()) }
    var desc by remember { mutableStateOf(item.description) }
    var imgUrl by remember { mutableStateOf(item.imageUrl) }
    var isVeg by remember { mutableStateOf(item.isVeg) }
    var kcalText by remember { mutableStateOf(item.kcal.toString()) }
    var isBestSeller by remember { mutableStateOf(item.isBestSeller) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit Menu Database Item", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RotliDarkChocolate)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (e.g., Soups, Punjabi)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imgUrl, onValueChange = { imgUrl = it }, label = { Text("Image URL link") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = kcalText, onValueChange = { kcalText = it }, label = { Text("Calories (kcal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Is Vegeterian", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = isVeg, onCheckedChange = { isVeg = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Make Best Seller Badge", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = isBestSeller, onCheckedChange = { isBestSeller = it })
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("CANCEL")
                    }
                    Button(
                        onClick = {
                            val priceVal = priceText.toDoubleOrNull() ?: item.price
                            val kcalVal = kcalText.toIntOrNull() ?: item.kcal
                            onSave(item.copy(name = name, category = category, price = priceVal, description = desc, imageUrl = imgUrl, isVeg = isVeg, kcal = kcalVal, isBestSeller = isBestSeller))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SAVE")
                    }
                }
            }
        }
    }
}

// Dialog to add menu item
@Composable
fun AdminAddMenuItemDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String, String, Boolean, Int, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Punjabi") }
    var priceText by remember { mutableStateOf("300") }
    var desc by remember { mutableStateOf("") }
    var imgUrl by remember { mutableStateOf("") }
    var isVeg by remember { mutableStateOf(true) }
    var kcalText by remember { mutableStateOf("150") }
    var isBestSeller by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add New Database Item", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RotliDarkChocolate)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (e.g., Soups, Starters, Chinese)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imgUrl, onValueChange = { imgUrl = it }, label = { Text("Image URL link") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = kcalText, onValueChange = { kcalText = it }, label = { Text("Calories (kcal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Is Vegeterian", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = isVeg, onCheckedChange = { isVeg = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Make Best Seller Badge", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = isBestSeller, onCheckedChange = { isBestSeller = it })
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("CANCEL")
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val priceVal = priceText.toDoubleOrNull() ?: 250.0
                                val kcalVal = kcalText.toIntOrNull() ?: 180
                                onSave(name, category, priceVal, desc, imgUrl, isVeg, kcalVal, isBestSeller)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("ADD FOOD")
                    }
                }
            }
        }
    }
}

// =========================================================================
// --- CUSTOM STAR-RATING & VEHICLE/RESERVATION FORM COMPONENTS ---
// =========================================================================

@Composable
fun StarRatingInput(
    rating: Int,
    onRatingChanged: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            val isSelected = i <= rating
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "$i Stars",
                tint = if (isSelected) RotliAmber else Color.LightGray,
                modifier = Modifier
                    .size(36.dp)
                    .clickable { onRatingChanged(i) }
            )
        }
    }
}

@Composable
fun StarRatingDisplay(
    rating: Int,
    starSize: androidx.compose.ui.unit.Dp = 16.dp,
    tint: Color = RotliAmber
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (i <= rating) tint else Color.LightGray,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RotliReviewDialog(
    viewModel: RotliViewModel,
    onDismiss: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    var name by remember(currentUser) {
        mutableStateOf(if (currentUser?.username == "guest") "" else (currentUser?.fullName ?: ""))
    }
    var rating by remember { mutableStateOf(5) }
    var reviewText by remember { mutableStateOf("") }
    
    var isSubmitted by remember { mutableStateOf(false) }

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("review_dialog")
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!isSubmitted) {
                    Text(
                        text = "Share Your Dining Experience",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = RotliDarkChocolate,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Text(
                        text = "Tap stars to rate and leave a detailed feedback comment.",
                        fontSize = 12.sp,
                        color = RotliClay,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Star Selector
                    StarRatingInput(rating = rating, onRatingChanged = { rating = it })

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        placeholder = { Text("E.g., Animesh Roy") },
                        modifier = Modifier.fillMaxWidth().testTag("review_name_input")
                    )

                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Review Comments") },
                        minLines = 3,
                        maxLines = 5,
                        placeholder = { Text("How was the food flavor, quality, and hospitality?") },
                        modifier = Modifier.fillMaxWidth().testTag("review_text_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CANCEL")
                        }
                        Button(
                            onClick = {
                                if (reviewText.isNotBlank()) {
                                    viewModel.submitUserReview(
                                        name = name,
                                        rating = rating,
                                        reviewText = reviewText
                                    ) {
                                        isSubmitted = true
                                    }
                                }
                            },
                            enabled = reviewText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                            modifier = Modifier.weight(1.2f).testTag("review_submit_button")
                        ) {
                            Text("SUBMIT")
                        }
                    }
                } else {
                    // Success state
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = RotliGreen,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Thank you!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = RotliDarkChocolate,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "Your genuine review has been recorded on the database server.",
                        fontSize = 13.sp,
                        color = RotliClay,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("CLOSE")
                    }
                }
            }
        }
    }
}

@Composable
fun ReservationFormComponent(
    viewModel: RotliViewModel,
    onSuccess: (String) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var customerName by remember(currentUser) {
        mutableStateOf(if (currentUser?.username == "guest") "" else (currentUser?.fullName ?: ""))
    }
    var partySize by remember { mutableStateOf("2") }
    var reservationDate by remember { mutableStateOf("2026-06-03") }
    var reservationTime by remember { mutableStateOf("19:00") }
    var occasion by remember { mutableStateOf("Casual Dining") }
    
    // Derived values for validation
    val isFormValid = customerName.isNotBlank() && reservationDate.isNotBlank() && reservationTime.isNotBlank()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reservation_form_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Table Reservation",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RotliDarkChocolate,
                fontFamily = FontFamily.Serif
            )
            
            // Customer Name
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer Name") },
                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reservation_name_input")
            )

            // Party Size Selector
            Column {
                Text(
                    text = "Party Size (Guests)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RotliClay
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sizes = listOf("1", "2", "3", "4", "5", "6+")
                    sizes.forEach { size ->
                        val isSelected = partySize == size
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable { partySize = size },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) RotliAmber else Color.White,
                            border = BorderStroke(1.dp, if (isSelected) RotliAmber else RotliClay.copy(alpha = 0.3f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = size,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else RotliDarkChocolate
                                )
                            }
                        }
                    }
                }
            }

            // Date Selection
            OutlinedTextField(
                value = reservationDate,
                onValueChange = { reservationDate = it },
                label = { Text("Date (YYYY-MM-DD)") },
                leadingIcon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Date") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reservation_date_input")
            )

            // Pre-selected Time Slots Slider / Selectors
            Column {
                Text(
                    text = "Preferred Time Slot",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RotliClay
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val times = listOf("18:30", "19:00", "19:30", "20:00", "20:30", "21:00")
                    items(times) { t ->
                        val isSelected = reservationTime == t
                        Surface(
                            modifier = Modifier
                                .clickable { reservationTime = t },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) RotliAmber else Color.White,
                            border = BorderStroke(1.dp, if (isSelected) RotliAmber else RotliClay.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = t,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else RotliDarkChocolate,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Book Now Button
            Button(
                onClick = {
                    if (isFormValid) {
                        viewModel.submitReservation(
                            guestCount = partySize,
                            date = reservationDate,
                            timeSlot = reservationTime,
                            occasion = occasion,
                            fullName = customerName,
                            phone = currentUser?.phone ?: "Not Registered",
                            email = currentUser?.email ?: "guest@rotli.com"
                        ) {
                            onSuccess("Successfully reserved a table for $partySize guests on $reservationDate at $reservationTime for $customerName.")
                        }
                    }
                },
                enabled = isFormValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RotliAmber,
                    disabledContainerColor = RotliAmber.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reservation_submit_button")
            ) {
                Text(
                    text = "CONFIRM TABLE RESERVATION",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// ==========================================
// KITCHEN QUEUE & POINT-OF-SALE (POS) ON-BEHALF VIEWS
// ==========================================

@Composable
fun RotliOrderOnBehalfView(viewModel: RotliViewModel) {
    val menuItems by viewModel.allMenuItemsState.collectAsStateWithLifecycle()
    
    var customerName by remember { mutableStateOf("") }
    var selectedTable by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    val selectedQuantities = remember { mutableStateMapOf<MenuItemEntity, Int>() }
    
    var showSuccessToast by remember { mutableStateOf(false) }
    var successOrderDetails by remember { mutableStateOf("") }
    
    val totalBill = remember(selectedQuantities.size, selectedQuantities.values.sum()) {
        selectedQuantities.entries.sumOf { it.key.price * it.value }
    }
    
    val isFormValid = customerName.isNotBlank() && selectedQuantities.any { it.value > 0 }
    
    // Quick search & category filtering for POS on behalf
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Soups", "Starters", "Punjabi", "Chinese", "Biryani")
    
    val filteredItems = remember(menuItems, searchQuery, selectedCategory) {
        menuItems.filter { item ->
            val matchesCategory = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = item.name.contains(searchQuery, ignoreCase = true) || item.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("order_on_behalf_view")
            .background(RotliOffWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showSuccessToast) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RotliGreen.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, RotliGreen.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pos_success_banner")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = RotliGreen, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Order Transmitted Successfully!",
                                fontWeight = FontWeight.Bold,
                                color = RotliGreen,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dispatched $successOrderDetails directly to active kitchen queue.",
                            fontSize = 12.sp,
                            color = RotliClay
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "DISMISS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RotliGreen,
                            modifier = Modifier
                                .clickable { showSuccessToast = false }
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Table & Guest Credentials",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = RotliDarkChocolate,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { 
                            customerName = it 
                            if (showSuccessToast) showSuccessToast = false
                        },
                        label = { Text("Guest Identifier / Customer Name") },
                        placeholder = { Text("E.g. Mr. Sharma") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onbehalf_cust_name")
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "SELECT TABLE NUMBER:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = RotliClay,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    
                    val tables = listOf("1", "2", "3", "4", "5", "6", "12", "15")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(tables) { t ->
                            val isSelected = selectedTable == t
                            Surface(
                                modifier = Modifier
                                    .clickable { selectedTable = t }
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSelected) RotliAmber else RotliClay.copy(alpha = 0.2f)),
                                color = if (isSelected) RotliAmber else Color.White
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Table $t",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else RotliDarkChocolate
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2. Catalog Picker & POS Basket",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = RotliDarkChocolate,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Find foods (e.g. Soup, Paneer)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat
                            Surface(
                                modifier = Modifier.clickable { selectedCategory = cat },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) RotliAmber.copy(alpha = 0.12f) else Color.Transparent,
                                border = BorderStroke(1.dp, if (isSelected) RotliAmber else RotliClay.copy(alpha = 0.15f))
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) RotliAmber else RotliClay,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RotliOffWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        if (filteredItems.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp), 
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No menu matches found.", color = RotliClay, fontSize = 12.sp)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.padding(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(filteredItems) { item ->
                                    val qty = selectedQuantities[item] ?: 0
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White, shape = RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(if (item.isVeg) RotliGreen else RotliRed, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = RotliDarkChocolate)
                                            }
                                            Text("₹${item.price.toInt()} • ${item.category}", fontSize = 10.sp, color = RotliClay)
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (qty > 0) {
                                                IconButton(
                                                    onClick = { 
                                                        if (qty == 1) selectedQuantities.remove(item) else selectedQuantities[item] = qty - 1 
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Remove, "Less", tint = RotliClay, modifier = Modifier.size(16.dp))
                                                }
                                                Text(qty.toString(), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RotliDarkChocolate)
                                            }
                                            IconButton(
                                                onClick = { selectedQuantities[item] = qty + 1 },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(Icons.Default.Add, "More", tint = RotliAmber, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "3. Check & Submit Ticket",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = RotliDarkChocolate,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Kitchen instructions (Hot, mild, etc.)") },
                        placeholder = { Text("Write extra directions for chefs...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onbehalf_notes")
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Selected Items Total:", fontSize = 12.sp, color = RotliClay, fontWeight = FontWeight.Medium)
                        Text("₹${totalBill.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RotliAmber)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            if (isFormValid) {
                                val summary = selectedQuantities.entries
                                    .filter { it.value > 0 }
                                    .joinToString(", ") { "${it.key.name} x${it.value}" }
                                viewModel.placeOrder(
                                    customerName = customerName.trim(),
                                    tableNumber = "Table $selectedTable",
                                    itemsSummary = summary,
                                    totalPrice = totalBill,
                                    notes = notes.trim().ifBlank { "Floor Service" }
                                ) {
                                    successOrderDetails = "Table $selectedTable ($customerName)"
                                    showSuccessToast = true
                                    customerName = ""
                                    notes = ""
                                    selectedQuantities.clear()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RotliAmber),
                        enabled = isFormValid,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("onbehalf_dispatch_btn")
                    ) {
                        Text(
                            text = "DISPATCH TICKET TO KITCHEN QUEUE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RotliKitchenView(viewModel: RotliViewModel) {
    val orders by viewModel.allOrdersState.collectAsStateWithLifecycle()
    
    // Kitchen state toggles
    var viewMode by remember { mutableStateOf("Active") } // Active vs All
    
    // Checked items memory for chefs
    val checkedItems = remember { mutableStateMapOf<String, Boolean>() }
    
    val activeOrders = remember(orders) {
        orders.filter { it.status == "Pending" || it.status == "Kitchen Preparing" }
            .sortedBy { it.timestamp } // Oldest tickets first to ensure FIFO order service!
    }
    
    val displayedOrders = if (viewMode == "Active") activeOrders else orders.sortedByDescending { it.timestamp }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RotliOffWhite)
            .testTag("kitchen_view")
    ) {
        // Upper stats banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, RotliAmber.copy(alpha = 0.15f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CHEF'S KITCHEN MONITOR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = RotliAmber
                    )
                    Text(
                        text = "Real-time Cooking Queue",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RotliDarkChocolate
                    )
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("PENDING", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = RotliClay)
                        Text(
                            text = orders.count { it.status == "Pending" }.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = RotliAmber
                        )
                    }
                    Divider(
                        modifier = Modifier
                            .height(28.dp)
                            .width(1.dp),
                        color = RotliClay.copy(alpha = 0.2f)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text("PREPARING", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = RotliClay)
                        Text(
                            text = orders.count { it.status == "Kitchen Preparing" }.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2196F3)
                        )
                    }
                }
            }
        }
        
        // Mode Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isOption1 = viewMode == "Active"
            Surface(
                modifier = Modifier.clickable { viewMode = "Active" },
                shape = RoundedCornerShape(50),
                color = if (isOption1) RotliAmber.copy(alpha = 0.12f) else Color.Transparent,
                border = BorderStroke(1.dp, if (isOption1) RotliAmber else RotliClay.copy(alpha = 0.2f))
            ) {
                Text(
                    text = "Active Queue (${activeOrders.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOption1) RotliAmber else RotliClay,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            
            val isOption2 = viewMode == "All"
            Surface(
                modifier = Modifier.clickable { viewMode = "All" },
                shape = RoundedCornerShape(50),
                color = if (isOption2) RotliAmber.copy(alpha = 0.12f) else Color.Transparent,
                border = BorderStroke(1.dp, if (isOption2) RotliAmber else RotliClay.copy(alpha = 0.2f))
            ) {
                Text(
                    text = "All Dispatch History",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOption2) RotliAmber else RotliClay,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        
        if (displayedOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "Empty Queue",
                        modifier = Modifier.size(56.dp),
                        tint = RotliClay.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (viewMode == "Active") "No active items being cooked! Nice job." else "No order records found in database.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RotliClay,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(displayedOrders) { ord ->
                    ChefTicketCard(
                        order = ord,
                        checkedItems = checkedItems,
                        onUpdateStatus = { newStatus -> viewModel.updateOrderStatus(ord.id, newStatus) },
                        onDelete = { viewModel.deleteOrder(ord) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChefTicketCard(
    order: com.example.data.OrderEntity,
    checkedItems: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Boolean>,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    val durationMin = remember(order.timestamp) {
        val seconds = (System.currentTimeMillis() - order.timestamp) / 1000
        seconds / 60
    }
    
    val badgeColor = when (order.status) {
        "Pending" -> RotliAmber
        "Kitchen Preparing" -> Color(0xFF2196F3)
        "Served" -> RotliGreen
        "Completed" -> RotliGreen
        else -> RotliClay
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chef_ticket_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(badgeColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = order.tableNumber.uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = badgeColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = order.customerName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = RotliDarkChocolate
                        )
                        Text(
                            text = "Ticket #${order.id} • ${if (durationMin <= 0) "Just now" else "${durationMin}m ago"}",
                            fontSize = 11.sp,
                            color = RotliClay
                        )
                    }
                }
                
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = badgeColor.copy(alpha = 0.1f),
                ) {
                    Text(
                        text = order.status.uppercase(),
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = RotliOffWhite, thickness = 1.5.dp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "ORDERED DISHES:",
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                color = RotliClay
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            val itemsList = remember(order.itemsSummary) {
                order.itemsSummary.split(", ").filter { it.isNotBlank() }
            }
            
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsList.forEach { rawItem ->
                    val isChecked = checkedItems["${order.id}_$rawItem"] ?: false
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { checkedItems["${order.id}_$rawItem"] = !isChecked }
                            .background(
                                if (isChecked) RotliGreen.copy(alpha = 0.04f) else Color.Transparent,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .background(
                                    if (isChecked) RotliGreen else Color.Transparent,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isChecked) RotliGreen else RotliClay.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isChecked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Text(
                            text = rawItem,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (isChecked) RotliClay.copy(alpha = 0.6f) else RotliDarkChocolate,
                            style = if (isChecked) TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else TextStyle.Default
                        )
                    }
                }
            }
            
            if (order.notes.isNotBlank() && order.notes.lowercase() != "floor service") {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = RotliAmber.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, RotliAmber.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Instruction",
                            tint = RotliAmber,
                            modifier = Modifier
                                .size(14.dp)
                                .offset(y = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "KITCHEN DIRECTION:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                letterSpacing = 0.5.sp,
                                color = RotliAmber
                            )
                            Text(
                                text = "\"${order.notes}\"",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = RotliDarkChocolate
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = RotliOffWhite, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Void Ticket",
                        tint = RotliRed.copy(alpha = 0.7f)
                    )
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (order.status == "Pending") {
                        Button(
                            onClick = { onUpdateStatus("Kitchen Preparing") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("chef_start_prep_${order.id}")
                        ) {
                            Text("START PREPARING 👨‍🍳", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (order.status == "Kitchen Preparing") {
                        Button(
                            onClick = { onUpdateStatus("Completed") },
                            colors = ButtonDefaults.buttonColors(containerColor = RotliGreen),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("chef_complete_${order.id}")
                        ) {
                            Text("MARK COMPLETED ✅", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onUpdateStatus("Pending") },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("RESET TO QUEUE", fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}
