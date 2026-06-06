package com.example.data

import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

class RotliRepository(private val dao: RotliDao) {

    // --- Users / Auth ---
    suspend fun getUserByUsername(username: String): UserEntity? {
        return dao.getUserByUsername(username)
    }

    suspend fun insertUser(user: UserEntity) {
        dao.insertUser(user)
    }

    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()

    suspend fun deleteUserByUsername(username: String) {
        dao.deleteUserByUsername(username)
    }

    // A simple hashing algorithm for storage protection
    fun hashPassword(password: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
            hash.joinToString("") { String.format("%02x", it) }
        } catch (e: Exception) {
            password // Fallback to raw string if hash fails
        }
    }

    // --- Menu Items ---
    val allMenuItems: Flow<List<MenuItemEntity>> = dao.getAllMenuItems()

    suspend fun insertMenuItem(item: MenuItemEntity) {
        dao.insertMenuItem(item)
    }

    suspend fun updateMenuItem(item: MenuItemEntity) {
        dao.updateMenuItem(item)
    }

    suspend fun deleteMenuItem(item: MenuItemEntity) {
        dao.deleteMenuItem(item)
    }

    // --- Reservations ---
    val allReservations: Flow<List<ReservationEntity>> = dao.getAllReservations()

    fun getReservationsByUser(username: String): Flow<List<ReservationEntity>> {
        return dao.getReservationsByUser(username)
    }

    suspend fun insertReservation(res: ReservationEntity) {
        dao.insertReservation(res)
    }

    suspend fun updateReservation(res: ReservationEntity) {
        dao.updateReservation(res)
    }

    suspend fun updateReservationStatusAndTable(id: Int, status: String, tableNumber: String) {
        dao.updateReservationStatusAndTable(id, status, tableNumber)
    }

    suspend fun deleteReservationById(id: Int) {
        dao.deleteReservationById(id)
    }

    // --- Messages ---
    val allMessages: Flow<List<ContactMessageEntity>> = dao.getAllMessages()

    suspend fun insertMessage(message: ContactMessageEntity) {
        dao.insertMessage(message)
    }

    suspend fun deleteMessage(message: ContactMessageEntity) {
        dao.deleteMessage(message)
    }

    // --- User Reviews ---
    val allReviews: Flow<List<UserReviewEntity>> = dao.getAllReviews()

    suspend fun insertReview(review: UserReviewEntity) {
        dao.insertReview(review)
    }

    suspend fun deleteReview(review: UserReviewEntity) {
        dao.deleteReview(review)
    }

    // --- Orders ---
    val allOrders: Flow<List<OrderEntity>> = dao.getAllOrders()

    suspend fun insertOrder(order: OrderEntity) {
        dao.insertOrder(order)
    }

    suspend fun deleteOrder(order: OrderEntity) {
        dao.deleteOrder(order)
    }

    // --- Bootstrapping initial state ---
    suspend fun prepopulatingIfNeeded() {
        // Bootstrapping admin & guest logins
        if (getUserByUsername("admin") == null) {
            dao.insertUser(
                UserEntity(
                    username = "admin",
                    passwordHash = hashPassword("admin"),
                    fullName = "Chef Manager",
                    phone = "9876543210",
                    email = "admin@rotli.com",
                    isAdmin = true,
                    isApproved = true,
                    isManager = true,
                    status = "Approved"
                )
            )
        }
        if (getUserByUsername("owner") == null) {
            dao.insertUser(
                UserEntity(
                    username = "owner",
                    passwordHash = hashPassword("owner"),
                    fullName = "Restaurant Owner",
                    phone = "9876543211",
                    email = "owner@rotli.com",
                    isAdmin = true,
                    isApproved = true,
                    isManager = false,
                    status = "Approved"
                )
            )
        }
        if (getUserByUsername("guest") == null) {
            dao.insertUser(
                UserEntity(
                    username = "guest",
                    passwordHash = hashPassword("guest"),
                    fullName = "Guest Resident",
                    phone = "Not Registered",
                    email = "guest@rotli.com",
                    isAdmin = false,
                    isApproved = true,
                    isManager = false,
                    status = "Approved"
                )
            )
        }

        // Bootstrapping Menu Items
        if (dao.getMenuItemCount() == 0) {
            val initialItems = listOf(
                // ---- SOUPS ----
                MenuItemEntity(
                    name = "Roasted Tomato Basil",
                    category = "Soups",
                    price = 245.0,
                    description = "Slow-roasted vine tomatoes blended with fresh basil leaves and finished with a float of smoked garlic cream.",
                    imageUrl = "https://images.unsplash.com/photo-1547592180-85f173990554?q=80&w=600",
                    isVeg = true,
                    kcal = 145,
                    isBestSeller = true
                ),
                MenuItemEntity(
                    name = "Lemon Coriander Soup",
                    category = "Soups",
                    price = 195.0,
                    description = "A refreshing, zesty clear broth infused with fresh steam cilantro, hand-zested lemon peel, and crisp shredded vegetables.",
                    imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?q=80&w=600",
                    isVeg = true,
                    kcal = 98,
                    isBestSeller = false
                ),
                MenuItemEntity(
                    name = "Wild Mushroom Truffle",
                    category = "Soups",
                    price = 325.0,
                    description = "Earthy forest mushrooms simmered slowly with wild thyme sprigs and drizzled with luxury white truffle oil.",
                    imageUrl = "https://images.unsplash.com/photo-1541832676-9b763b0239ab?q=80&w=600",
                    isVeg = true,
                    kcal = 210,
                    isBestSeller = false
                ),

                // ---- STARTERS ----
                MenuItemEntity(
                    name = "Paneer Tikka Angara",
                    category = "Starters",
                    price = 385.0,
                    description = "Succulent cottage cheese cubes marinated in our chef's signature fiery tandoori spices and smoked to perfection in a clay oven.",
                    imageUrl = "https://images.unsplash.com/photo-1565557623262-b51c2513a641?q=80&w=600",
                    isVeg = true,
                    kcal = 310,
                    isBestSeller = true
                ),
                MenuItemEntity(
                    name = "Hara Bhara Kebab",
                    category = "Starters",
                    price = 325.0,
                    description = "Spiced spinach and green pea patties blended with mashed potatoes, roasted cashews, and fresh ground mint roots.",
                    imageUrl = "https://images.unsplash.com/photo-1541832676-9b763b0239ab?q=80&w=600",
                    isVeg = true,
                    kcal = 180,
                    isBestSeller = false
                ),

                // ---- PUNJABI ----
                MenuItemEntity(
                    name = "Royal Gujarati Thali",
                    category = "Punjabi",
                    price = 499.0,
                    description = "A grand culinary journey including 3 custom curries, buttery warm rotli, aromatic ghee khichdi, sweet shrikhand, and buttermilk.",
                    imageUrl = "https://images.unsplash.com/photo-1546833951-a08ef48dcc82?q=80&w=600",
                    isVeg = true,
                    kcal = 850,
                    isBestSeller = true
                ),
                MenuItemEntity(
                    name = "Paneer Butter Masala",
                    category = "Punjabi",
                    price = 395.0,
                    description = "Rich cottage cheese pieces stewed in our premium sweet tomato gravy with slow-simmered butter, cashews, and dry fenugreek.",
                    imageUrl = "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?q=80&w=600",
                    isVeg = true,
                    kcal = 420,
                    isBestSeller = true
                ),
                MenuItemEntity(
                    name = "Dal Makhani & Butter Roti",
                    category = "Punjabi",
                    price = 350.0,
                    description = "Classic black lentils simmered on ashes for 24 hours, enriched with fresh white butter, and served with 2 warm buttery rotis.",
                    imageUrl = "https://images.unsplash.com/photo-1626132647523-66f5bf380027?q=80&w=600",
                    isVeg = true,
                    kcal = 530,
                    isBestSeller = false
                ),

                // ---- CHINESE ----
                MenuItemEntity(
                    name = "Veg Manchurian Dry",
                    category = "Chinese",
                    price = 295.0,
                    description = "Stuffed crispy vegetable dumplings tossed with green scallions, fresh garlic cloves, ginger roots, and high-quality dark soy glaze.",
                    imageUrl = "https://images.unsplash.com/photo-1512058564366-18510be2db19?q=80&w=600",
                    isVeg = true,
                    kcal = 280,
                    isBestSeller = false
                ),
                MenuItemEntity(
                    name = "Schezwan Fried Rice",
                    category = "Chinese",
                    price = 315.0,
                    description = "Fiery wok-fried basmati grains with spring onions, bell peppers, and our in-house hand-crushed dry red chili pepper paste.",
                    imageUrl = "https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?q=80&w=600",
                    isVeg = true,
                    kcal = 390,
                    isBestSeller = false
                ),

                // ---- SOUTH INDIAN ----
                MenuItemEntity(
                    name = "Masan Ghee Roast Dosa",
                    category = "South Indian",
                    price = 285.0,
                    description = "Super crispy, paper-thin golden crepe glazed with pure clarified butter, and stuffed with tempered spicy mustard potato mash.",
                    imageUrl = "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?q=80&w=600",
                    isVeg = true,
                    kcal = 330,
                    isBestSeller = true
                ),

                // ---- BIRYANI ----
                MenuItemEntity(
                    name = "Nawabi Dum Biryani",
                    category = "Biryani",
                    price = 425.0,
                    description = "Layered royal basmati rice cooked on slow dum under charcoal heat, infused with rich saffron milk, roasted dry fruits, and spices.",
                    imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?q=80&w=600",
                    isVeg = true,
                    kcal = 490,
                    isBestSeller = true
                )
            )
            for (item in initialItems) {
                dao.insertMenuItem(item)
            }
        }

        // Bootstrapping User Reviews
        if (dao.getReviewCount() == 0) {
            val initialReviews = listOf(
                UserReviewEntity(
                    name = "Anjali Sharma",
                    rating = 5,
                    reviewText = "Rotli's Bajra Rotlas are so authentic! Tastes exactly like home, very healthy and rustic. Will order again!"
                ),
                UserReviewEntity(
                    name = "Pranav Vyas",
                    rating = 4,
                    reviewText = "Loved the Nawabi Dum Biryani. Saffron fragrance is amazing. Highly recommend booking a table in advance on weekends!"
                ),
                UserReviewEntity(
                    name = "Riya Patel",
                    rating = 5,
                    reviewText = "Beautiful fine dining environment. The Chef Manager was super welcoming, and the tables are spaced nicely."
                )
            )
            for (rev in initialReviews) {
                dao.insertReview(rev)
            }
        }

        // Bootstrapping Orders
        if (dao.getOrderCount() == 0) {
            val initialOrders = listOf(
                OrderEntity(
                    customerName = "Mr. Animesh Roy",
                    tableNumber = "4",
                    itemsSummary = "Roasted Tomato Basil x1, Nawabi Dum Biryani x1",
                    totalPrice = 670.0,
                    status = "Kitchen Preparing",
                    notes = "Extra basil in tomato soup"
                ),
                OrderEntity(
                    customerName = "Sneha Mehta",
                    tableNumber = "12",
                    itemsSummary = "Masan Ghee Roast Dosa x2",
                    totalPrice = 570.0,
                    status = "Pending",
                    notes = "Ghee to be light"
                )
            )
            for (ord in initialOrders) {
                dao.insertOrder(ord)
            }
        }
    }
}
