package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull

enum class RotliScreen { Splash, Onboarding, Auth, Main }
enum class MainTab { Home, Menu, Book, Profile, Admin, AdminMessages }

data class MockEmailNotification(
    val id: String = java.util.UUID.randomUUID().toString(),
    val toEmail: String,
    val subject: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Mock Sent (Awaiting SMTP/OAuth token)",
    val isRealGmailSent: Boolean = false,
    val errorMessage: String? = null
)

class RotliViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RotliDatabase.getDatabase(application)
    private val repository = RotliRepository(database.rotliDao())

    // --- Gmail / Email Notification Flow States ---
    private val sharedPrefs = application.getSharedPreferences("rotli_gmail_prefs", android.content.Context.MODE_PRIVATE)

    private val _gmailAccessToken = MutableStateFlow(sharedPrefs.getString("access_token", "") ?: "")
    val gmailAccessToken: StateFlow<String> = _gmailAccessToken.asStateFlow()

    private val _gmailRecipient = MutableStateFlow(sharedPrefs.getString("recipient_email", "krishivkatariya8116@gmail.com") ?: "krishivkatariya8116@gmail.com")
    val gmailRecipient: StateFlow<String> = _gmailRecipient.asStateFlow()

    private val _notifications = MutableStateFlow<List<MockEmailNotification>>(emptyList())
    val notifications: StateFlow<List<MockEmailNotification>> = _notifications.asStateFlow()

    fun updateGmailCredentials(token: String, recipient: String) {
        _gmailAccessToken.value = token
        _gmailRecipient.value = recipient
        sharedPrefs.edit().apply {
            putString("access_token", token)
            putString("recipient_email", recipient)
            apply()
        }
    }

    private fun updateNotificationStatus(
        id: String,
        status: String,
        isRealGmailSent: Boolean,
        errorMessage: String? = null
    ) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) {
                it.copy(
                    status = status,
                    isRealGmailSent = isRealGmailSent,
                    errorMessage = errorMessage
                )
            } else {
                it
            }
        }
    }

    fun sendEmailNotification(
        managerName: String,
        managerUsername: String,
        managerEmail: String,
        managerPhone: String
    ) {
        viewModelScope.launch {
            val recipient = _gmailRecipient.value.ifEmpty { "krishivkatariya8116@gmail.com" }
            val subject = "[Rotli Alert] New Manager Pending Approval: @$managerUsername"
            val body = """
                Hello Restaurant Owner,

                A new manager account has registered and is pending your security approval.

                Manager Details:
                ----------------------------
                - Name: $managerName
                - Username: @$managerUsername
                - Email: $managerEmail
                - Phone: $managerPhone
                - Registered At: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}

                Please log in to the Owner Dashboard, navigate to 'Staff Management', and approve or reject this request.

                Best regards,
                Rotli Automated Security Dispatch
            """.trimIndent()

            val initialNotification = MockEmailNotification(
                toEmail = recipient,
                subject = subject,
                body = body,
                status = "Sending..."
            )

            // Add to list
            _notifications.value = listOf(initialNotification) + _notifications.value

            // Try Gmail API send if OAuth token is provided
            val token = _gmailAccessToken.value.trim()
            if (token.isNotEmpty()) {
                try {
                    val mimeMessage = """
                        From: me
                        To: $recipient
                        Subject: $subject
                        Content-Type: text/plain; charset="utf-8"

                        $body
                    """.trimIndent()

                    val base64Mime = android.util.Base64.encodeToString(
                        mimeMessage.toByteArray(Charsets.UTF_8),
                        android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
                    )

                    val jsonPayload = "{\"raw\":\"$base64Mime\"}"

                    val mediaType = "application/json".toMediaTypeOrNull()
                    val requestBody = okhttp3.RequestBody.create(
                        mediaType,
                        jsonPayload
                    )

                    val request = okhttp3.Request.Builder()
                        .url("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
                        .addHeader("Authorization", "Bearer $token")
                        .post(requestBody)
                        .build()

                    val client = okhttp3.OkHttpClient()
                    kotlinx.coroutines.Dispatchers.IO.let { dispatcher ->
                        kotlinx.coroutines.withContext(dispatcher) {
                            client.newCall(request).execute().use { response ->
                                if (response.isSuccessful) {
                                    updateNotificationStatus(
                                        initialNotification.id,
                                        status = "Delivered (Real Gmail API)",
                                        isRealGmailSent = true
                                    )
                                } else {
                                    val errBody = response.body?.string() ?: ""
                                    updateNotificationStatus(
                                        initialNotification.id,
                                        status = "Delivery Failed via Gmail API",
                                        isRealGmailSent = false,
                                        errorMessage = "HTTP ${response.code}: $errBody"
                                    )
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    updateNotificationStatus(
                        initialNotification.id,
                        status = "Failed: ${e.localizedMessage}",
                        isRealGmailSent = false,
                        errorMessage = e.stackTraceToString()
                    )
                }
            } else {
                // Mock notify
                updateNotificationStatus(
                    initialNotification.id,
                    status = "Mock Saved (Enter OAuth token for real deliverability)",
                    isRealGmailSent = false
                )
            }
        }
    }

    // --- Screen Control States ---
    private val _currentScreen = MutableStateFlow(RotliScreen.Splash)
    val currentScreen: StateFlow<RotliScreen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.Home)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    // --- Authentication States ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    fun clearAuthError() {
        _authError.value = null
    }

    // --- Menu Selection States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _vegOnlyFilter = MutableStateFlow(false)
    val vegOnlyFilter: StateFlow<Boolean> = _vegOnlyFilter.asStateFlow()

    // Database Menu Items
    val allMenuItemsState: StateFlow<List<MenuItemEntity>> = repository.allMenuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Menu Items
    val filteredMenuItems: StateFlow<List<MenuItemEntity>> = combine(
        allMenuItemsState, _selectedCategory, _searchQuery, _vegOnlyFilter
    ) { items, category, query, vegOnly ->
        items.filter { item ->
            val matchesCategory = category == "All" || item.category.lowercase() == category.lowercase()
            val matchesQuery = item.name.contains(query, ignoreCase = true) || item.description.contains(query, ignoreCase = true)
            val matchesVeg = !vegOnly || item.isVeg
            matchesCategory && matchesQuery && matchesVeg
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Basket/Cart System ---
    private val _basketItems = MutableStateFlow<Map<MenuItemEntity, Int>>(emptyMap())
    val basketItems: StateFlow<Map<MenuItemEntity, Int>> = _basketItems.asStateFlow()

    val basketTotalPrice: StateFlow<Double> = _basketItems.map { basketMap ->
        basketMap.entries.sumOf { it.key.price * it.value }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val basketTotalQty: StateFlow<Int> = _basketItems.map { basketMap ->
        basketMap.values.sumOf { it }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Reservations ---
    val allReservationsState: StateFlow<List<ReservationEntity>> = repository.allReservations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filter local bookings for current logged-in user
    val userReservationsState: StateFlow<List<ReservationEntity>> = combine(
        allReservationsState, _currentUser
    ) { reservations, user ->
        val username = user?.username ?: ""
        reservations.filter { it.username == username }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Messages Feed (Admin) ---
    val allMessagesState: StateFlow<List<ContactMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Reviews State Flow ---
    val allReviewsState: StateFlow<List<UserReviewEntity>> = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Kitchen & Table Orders ---
    val allOrdersState: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun placeOrder(
        customerName: String,
        tableNumber: String,
        itemsSummary: String,
        totalPrice: Double,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val order = OrderEntity(
                customerName = customerName,
                tableNumber = tableNumber,
                itemsSummary = itemsSummary,
                totalPrice = totalPrice,
                notes = notes,
                status = "Pending"
            )
            repository.insertOrder(order)
            onSuccess()
        }
    }

    fun updateOrderStatus(orderId: Int, status: String) {
        viewModelScope.launch {
            val orderList = allOrdersState.value
            val found = orderList.firstOrNull { it.id == orderId }
            if (found != null) {
                repository.insertOrder(found.copy(status = status))
            }
        }
    }

    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.deleteOrder(order)
        }
    }

    init {
        viewModelScope.launch {
            // Seed database models on launch
            repository.prepopulatingIfNeeded()
            
            // Advance from Splash to Onboarding after 2.5 seconds
            kotlinx.coroutines.delay(2500)
            _currentScreen.value = RotliScreen.Onboarding
        }
    }

    // --- Users and Staff Approval ---
    val allUsersState: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun approveUser(username: String) {
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null) {
                repository.insertUser(user.copy(
                    isApproved = true,
                    isAdmin = true,
                    status = "Approved",
                    updatedAt = System.currentTimeMillis()
                ))
            }
        }
    }

    fun rejectUser(username: String) {
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null) {
                repository.insertUser(user.copy(
                    isApproved = false,
                    isAdmin = false,
                    status = "Rejected",
                    updatedAt = System.currentTimeMillis()
                ))
            }
        }
    }

    fun deleteUser(username: String) {
        viewModelScope.launch {
            repository.deleteUserByUsername(username)
            if (_currentUser.value?.username == username) {
                logout()
            }
        }
    }

    // --- Authenticate logic ---
    fun login(usernameInput: String, passwordInput: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val trimUsername = usernameInput.lowercase().trim()
            if (trimUsername.isEmpty()) {
                _authError.value = "Username cannot be empty."
                return@launch
            }
            if (passwordInput.isEmpty()) {
                _authError.value = "Password cannot be empty."
                return@launch
            }
            
            // Step 1: Verify that the account exists in the database.
            val user = repository.getUserByUsername(trimUsername)
            if (user == null) {
                _authError.value = "Account not found. Please register first."
                return@launch
            }
            
            // Step 2: Verify the entered credentials.
            val hashedInput = repository.hashPassword(passwordInput)
            if (user.passwordHash != hashedInput) {
                _authError.value = "Invalid username or password. Try again."
                return@launch
            }
            
            // Step 3: Check the account approval status.
            if (user.isManager) {
                when (user.status) {
                    "Pending" -> {
                        _authError.value = "Your account is awaiting owner approval."
                        return@launch
                    }
                    "Rejected" -> {
                        _authError.value = "Your account has been rejected. Please contact the owner."
                        return@launch
                    }
                    "Approved" -> {
                        // Allow login & redirect
                    }
                    else -> {
                        if (!user.isApproved) {
                            _authError.value = "Your account is awaiting owner approval."
                            return@launch
                        }
                    }
                }
            }

            _currentUser.value = user
            _currentScreen.value = RotliScreen.Main
            _currentTab.value = if (user.isAdmin) MainTab.Admin else MainTab.Home
            onSuccess()
        }
    }

    fun register(
        usernameInput: String,
        passwordInput: String,
        fullName: String,
        phone: String,
        email: String,
        isManager: Boolean = false,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authError.value = null
            val trimUsername = usernameInput.lowercase().trim()
            val trimFullName = fullName.trim()
            val trimPhone = phone.trim()
            val trimEmail = email.trim()

            if (trimUsername.isEmpty() || passwordInput.isEmpty() || trimFullName.isEmpty() || trimPhone.isEmpty() || trimEmail.isEmpty()) {
                _authError.value = "All fields are required. Please fill in all information."
                return@launch
            }
            if (trimUsername.length < 3) {
                _authError.value = "Username must be at least 3 characters long."
                return@launch
            }
            if (passwordInput.length < 4) {
                _authError.value = "Password must be at least 4 characters long."
                return@launch
            }
            val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
            if (!trimEmail.matches(emailRegex)) {
                _authError.value = "Please enter a valid email address."
                return@launch
            }
            if (trimPhone.length < 10) {
                _authError.value = "Please enter a valid 10-digit phone number."
                return@launch
            }

            val existing = repository.getUserByUsername(trimUsername)
            if (existing != null) {
                _authError.value = "Username already exists. Choose another one."
                return@launch
            }

            val newUser = UserEntity(
                username = trimUsername,
                passwordHash = repository.hashPassword(passwordInput),
                fullName = trimFullName,
                phone = trimPhone,
                email = trimEmail,
                isAdmin = isManager || trimUsername == "admin" || trimUsername == "owner",
                isApproved = !isManager, // Managers must be approved. Customers are approved automatically!
                isManager = isManager,
                status = if (isManager) "Pending" else "Approved",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.insertUser(newUser)
            
            if (isManager) {
                // Send email warning alert to Owner via Mock & Real Gmail
                sendEmailNotification(
                    managerName = trimFullName,
                    managerUsername = trimUsername,
                    managerEmail = trimEmail,
                    managerPhone = trimPhone
                )
                _authError.value = "SUCCESS: Your manager registration has been successfully filed with the Owner for safety verification! Once the Owner approves your account from their dashboard, you will be able to log in."
                // Give a success callback but do not log them in
                onSuccess()
            } else {
                _currentUser.value = newUser
                _currentScreen.value = RotliScreen.Main
                _currentTab.value = MainTab.Home
                onSuccess()
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _basketItems.value = emptyMap()
        _currentScreen.value = RotliScreen.Auth
        logoutFirebase()
    }

    // --- Firebase Auth States & Methods ---
    private val _firebaseUser = MutableStateFlow<com.google.firebase.auth.FirebaseUser?>(null)
    val firebaseUser: StateFlow<com.google.firebase.auth.FirebaseUser?> = _firebaseUser.asStateFlow()

    private val _firebaseRole = MutableStateFlow<String?>(null)
    val firebaseRole: StateFlow<String?> = _firebaseRole.asStateFlow()

    private val _firebaseAuthError = MutableStateFlow<String?>(null)
    val firebaseAuthError: StateFlow<String?> = _firebaseAuthError.asStateFlow()

    private val _firebaseLoading = MutableStateFlow(false)
    val firebaseLoading: StateFlow<Boolean> = _firebaseLoading.asStateFlow()

    private var firebaseAuthInstance: com.google.firebase.auth.FirebaseAuth? = null

    fun initFirebase(context: android.content.Context) {
        if (firebaseAuthInstance != null) return
        try {
            if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
                val options = com.google.firebase.FirebaseOptions.Builder()
                    .setApiKey("mock-key-if-not-set")
                    .setApplicationId("1:1111:android:1111")
                    .setProjectId("rotli-restaurant")
                    .build()
                com.google.firebase.FirebaseApp.initializeApp(context, options)
            }
            val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
            firebaseAuthInstance = auth
            _firebaseUser.value = auth.currentUser
            if (auth.currentUser != null) {
                val user = auth.currentUser!!
                val userRole = if (user.displayName?.contains("restaurant-staff") == true || user.email?.endsWith("@staff.rotli") == true) "restaurant-staff" else null
                _firebaseRole.value = userRole
            }
        } catch (e: Exception) {
            android.util.Log.e("RotliViewModel", "Firebase Auth init failing gracefully: ${e.message}")
        }
    }

    fun loginFirebaseStaff(emailInput: String, passwordInput: String, onSuccess: () -> Unit) {
        val auth = firebaseAuthInstance ?: return
        _firebaseLoading.value = true
        _firebaseAuthError.value = null
        auth.signInWithEmailAndPassword(emailInput, passwordInput)
            .addOnCompleteListener { task ->
                _firebaseLoading.value = false
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    _firebaseUser.value = user
                    if (user != null) {
                        val isStaff = user.displayName?.contains("restaurant-staff") == true || user.email?.endsWith("@staff.rotli") == true || user.email == "owner@rotli.com" || user.email == "manager@rotli.com"
                        if (isStaff) {
                            _firebaseRole.value = "restaurant-staff"
                            onSuccess()
                        } else {
                            auth.signOut()
                            _firebaseUser.value = null
                            _firebaseRole.value = null
                            _firebaseAuthError.value = "Access Denied: This account does not possess the 'restaurant-staff' role."
                        }
                    }
                } else {
                    _firebaseAuthError.value = task.exception?.localizedMessage ?: "Failed to log in with Firebase"
                }
            }
    }

    fun registerFirebaseStaff(
        emailInput: String,
        passwordInput: String,
        fullName: String,
        staffPasscode: String,
        onSuccess: () -> Unit
    ) {
        val auth = firebaseAuthInstance ?: return
        _firebaseLoading.value = true
        _firebaseAuthError.value = null

        val trimmedPasscode = staffPasscode.trim()
        if (trimmedPasscode != "ROTLI_STAFF_2026" && trimmedPasscode != "restaurant-staff" && trimmedPasscode != "staff123") {
            _firebaseLoading.value = false
            _firebaseAuthError.value = "Invalid Restaurant Staff Passcode."
            return
        }

        auth.createUserWithEmailAndPassword(emailInput, passwordInput)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null) {
                        val profileUpdates = com.google.firebase.auth.userProfileChangeRequest {
                            this.displayName = "$fullName | restaurant-staff"
                        }
                        user.updateProfile(profileUpdates)
                            .addOnCompleteListener { profileTask ->
                                _firebaseLoading.value = false
                                if (profileTask.isSuccessful) {
                                    _firebaseUser.value = auth.currentUser
                                    _firebaseRole.value = "restaurant-staff"
                                    onSuccess()
                                } else {
                                    _firebaseAuthError.value = profileTask.exception?.localizedMessage ?: "Failed to set staff profile updates."
                                }
                            }
                    } else {
                        _firebaseLoading.value = false
                    }
                } else {
                    _firebaseLoading.value = false
                    _firebaseAuthError.value = task.exception?.localizedMessage ?: "Failed to register new Firebase staff user."
                }
            }
    }

    fun logoutFirebase() {
        firebaseAuthInstance?.signOut()
        _firebaseUser.value = null
        _firebaseRole.value = null
        _firebaseAuthError.value = null
    }

    // --- Tab / Navigation control ---
    fun setScreen(screen: RotliScreen) {
        _currentScreen.value = screen
    }

    fun setTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleVegFilter() {
        _vegOnlyFilter.value = !_vegOnlyFilter.value
    }

    // --- Cart Actions ---
    fun addItemToBasket(item: MenuItemEntity) {
        val currentBasket = _basketItems.value.toMutableMap()
        val currentCount = currentBasket[item] ?: 0
        currentBasket[item] = currentCount + 1
        _basketItems.value = currentBasket
    }

    fun removeItemFromBasket(item: MenuItemEntity) {
        val currentBasket = _basketItems.value.toMutableMap()
        val currentCount = currentBasket[item] ?: 0
        if (currentCount <= 1) {
            currentBasket.remove(item)
        } else {
            currentBasket[item] = currentCount - 1
        }
        _basketItems.value = currentBasket
    }

    fun clearBasket() {
        _basketItems.value = emptyMap()
    }

    // --- Bookings Action ---
    fun submitReservation(
        guestCount: String,
        date: String,
        timeSlot: String,
        occasion: String,
        fullName: String,
        phone: String,
        email: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val user = _currentUser.value
            val username = user?.username ?: "anonymous"
            val reservation = ReservationEntity(
                username = username,
                fullName = fullName,
                phone = phone,
                email = email,
                guestCount = guestCount,
                date = date,
                timeSlot = timeSlot,
                occasion = occasion,
                status = "Pending"
            )
            repository.insertReservation(reservation)
            onSuccess()
        }
    }

    fun updateReservationStatus(id: Int, status: String, tableNumber: String) {
        viewModelScope.launch {
            repository.updateReservationStatusAndTable(id, status, tableNumber)
        }
    }

    fun deleteReservation(id: Int) {
        viewModelScope.launch {
            repository.deleteReservationById(id)
        }
    }

    // --- Message inquiries action ---
    fun submitContactMessage(
        name: String,
        email: String,
        phone: String,
        message: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val msgEntity = ContactMessageEntity(
                name = name,
                email = email,
                phone = phone,
                message = message
            )
            repository.insertMessage(msgEntity)
            onSuccess()
        }
    }

    fun deleteContactMessage(message: ContactMessageEntity) {
        viewModelScope.launch {
            repository.deleteMessage(message)
        }
    }

    // --- Reviews actions ---
    fun submitUserReview(
        name: String,
        rating: Int,
        reviewText: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val reviewEntity = UserReviewEntity(
                name = if (name.isBlank()) "Anonymous Guest" else name,
                rating = rating.coerceIn(1, 5),
                reviewText = reviewText
            )
            repository.insertReview(reviewEntity)
            onSuccess()
        }
    }

    fun deleteUserReview(review: UserReviewEntity) {
        viewModelScope.launch {
            repository.deleteReview(review)
        }
    }

    // --- Admin Menu Management actions ---
    fun addNewMenuItem(
        name: String,
        category: String,
        price: Double,
        description: String,
        imageUrl: String,
        isVeg: Boolean,
        kcal: Int,
        isBestSeller: Boolean
    ) {
        viewModelScope.launch {
            val newItem = MenuItemEntity(
                name = name,
                category = category,
                price = price,
                description = description,
                imageUrl = if (imageUrl.isBlank()) "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?q=80&w=600" else imageUrl,
                isVeg = isVeg,
                kcal = kcal,
                isBestSeller = isBestSeller
            )
            repository.insertMenuItem(newItem)
        }
    }

    fun updateMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.updateMenuItem(item)
        }
    }

    fun deleteMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.deleteMenuItem(item)
        }
    }
}

class RotliViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RotliViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RotliViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
