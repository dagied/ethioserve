package com.example.ethioserve.feature_customer.data.repository

import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.core.util.Constants
import com.example.ethioserve.feature_customer.domain.model.Booking
import com.example.ethioserve.feature_customer.domain.model.BookingStatus
import com.example.ethioserve.feature_customer.domain.model.Category
import com.example.ethioserve.feature_customer.domain.model.ProviderProfile
import com.example.ethioserve.feature_customer.domain.model.Review
import com.example.ethioserve.feature_customer.domain.repository.CustomerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeCustomerRepositoryImpl @Inject constructor(
    private val userPreferences: UserPreferences
) : CustomerRepository {

    private val categories = listOf(
        Category("cat_1", "Electrician", "Home wiring, circuit breakers, lighting, appliance installation", "Electrician"),
        Category("cat_2", "Plumber", "Pipe repairs, water tank installation, leak fixes, sink maintenance", "Plumber"),
        Category("cat_3", "Carpenter", "Custom furniture, door & window framing, wooden structure repair", "Carpenter"),
        Category("cat_4", "Mechanic", "Engine diagnostics, brake service, auto electrical repairs", "Mechanic"),
        Category("cat_5", "Cleaner", "Residential deep cleaning, office sanitization, carpet washing", "Cleaner"),
        Category("cat_6", "Painter", "Interior & exterior wall painting, decorative finishings", "Painter"),
        Category("cat_7", "Mason", "Concrete work, tile fitting, bricklaying & structural repairs", "Mason"),
        Category("cat_8", "Appliance Repair", "Washing machine, refrigerator, stove & TV repair", "Appliance Repair")
    )

    private val sampleProviders = mutableListOf(
        ProviderProfile(
            id = "prov_1",
            userId = "usr_prov_1",
            name = "Tadesse Alemu",
            phone = "+251912345678",
            town = "Addis Ababa",
            category = "Electrician",
            skills = listOf("Residential Wiring", "Generator Setup", "Circuit Breakers", "Solar Panel Fitting"),
            bio = "Certified electrician with over 7 years of experience serving residential and commercial clients across Bole, CMC, and Kazanchis in Addis Ababa.",
            rating = 4.8,
            reviewCount = 28,
            priceRange = "400 - 800 ETB",
            hourlyRate = 500.0,
            avatarUrl = "https://images.unsplash.com/photo-1540569014015-19a7be504e3a?w=400",
            workPhotos = listOf(
                "https://images.unsplash.com/photo-1621905251189-08b45d6a269e?w=600",
                "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=600"
            )
        ),
        ProviderProfile(
            id = "prov_2",
            userId = "usr_prov_2",
            name = "Chala Bekele",
            phone = "+251911987654",
            town = "Adama",
            category = "Plumber",
            skills = listOf("Leak Repairs", "Water Pump Installation", "Drain Unclogging", "Pipe Replacement"),
            bio = "Master plumber operating in Adama town. Specializing in emergency water pipe repairs and bathroom sanitary installations.",
            rating = 4.9,
            reviewCount = 35,
            priceRange = "350 - 700 ETB",
            hourlyRate = 450.0,
            avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
            workPhotos = listOf(
                "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?w=600"
            )
        ),
        ProviderProfile(
            id = "prov_3",
            userId = "usr_prov_3",
            name = "Hiwot Tesfaye",
            phone = "+251922334455",
            town = "Hawassa",
            category = "Cleaner",
            skills = listOf("Deep House Cleaning", "Carpet Washing", "Post-Construction Clean", "Sofa Care"),
            bio = "Professional home and office cleaner in Hawassa. Reliable team equipped with eco-friendly cleaning materials.",
            rating = 4.7,
            reviewCount = 19,
            priceRange = "300 - 600 ETB",
            hourlyRate = 350.0,
            avatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=400",
            workPhotos = listOf(
                "https://images.unsplash.com/photo-1581578731548-c64695cc6952?w=600"
            )
        ),
        ProviderProfile(
            id = "prov_4",
            userId = "usr_prov_4",
            name = "Dawit Mamo",
            phone = "+251933445566",
            town = "Bahir Dar",
            category = "Mechanic",
            skills = listOf("Engine Overhaul", "Brake Replacement", "Auto Diagnostics", "Oil Change"),
            bio = "Automotive technician in Bahir Dar with 10+ years diagnosing Toyota, Nissan, and Hyundai vehicles.",
            rating = 4.9,
            reviewCount = 42,
            priceRange = "500 - 1200 ETB",
            hourlyRate = 600.0,
            avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=400",
            workPhotos = listOf(
                "https://images.unsplash.com/photo-1486006920555-c77dce18193b?w=600"
            )
        ),
        ProviderProfile(
            id = "prov_5",
            userId = "usr_prov_5",
            name = "Tigist Haile",
            phone = "+251944556677",
            town = "Bishoftu",
            category = "Painter",
            skills = listOf("Interior Painting", "Wall Texturing", "Waterproof Coating", "Color Consultation"),
            bio = "Interior and exterior painter based in Bishoftu. Clean work guaranteed with premium quality paints.",
            rating = 4.6,
            reviewCount = 14,
            priceRange = "400 - 900 ETB",
            hourlyRate = 400.0,
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
            workPhotos = listOf(
                "https://images.unsplash.com/photo-1562259949-e8e7689d7828?w=600"
            )
        ),
        ProviderProfile(
            id = "prov_6",
            userId = "usr_prov_6",
            name = "Yohannes Worku",
            phone = "+251955667788",
            town = "Mekelle",
            category = "Carpenter",
            skills = listOf("Kitchen Cabinets", "Door Fitting", "Custom Shelving", "Furniture Repair"),
            bio = "Craftsman carpenter in Mekelle. Designing durable wood fixtures for home and office.",
            rating = 4.8,
            reviewCount = 22,
            priceRange = "450 - 1000 ETB",
            hourlyRate = 500.0,
            avatarUrl = "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=400",
            workPhotos = listOf(
                "https://images.unsplash.com/photo-1538688525198-9b88f6f53126?w=600"
            )
        ),
        ProviderProfile(
            id = "prov_7",
            userId = "usr_prov_7",
            name = "Kebede Zewde",
            phone = "+251966778899",
            town = "Dire Dawa",
            category = "Appliance Repair",
            skills = listOf("Refrigerator Repair", "Washing Machines", "Microwave Fix", "AC Maintenance"),
            bio = "Appliance technician in Dire Dawa servicing all major household brands with quick turnaround times.",
            rating = 4.5,
            reviewCount = 17,
            priceRange = "350 - 800 ETB",
            hourlyRate = 400.0,
            avatarUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=400",
            workPhotos = listOf(
                "https://images.unsplash.com/photo-1581092335397-9583fe92d232?w=600"
            )
        )
    )

    private val sampleBookings = mutableListOf(
        Booking(
            id = "bk_101",
            customerId = "usr_cust_1",
            customerName = "Abebe Bikila",
            customerPhone = "+251911234567",
            providerId = "prov_1",
            providerName = "Tadesse Alemu",
            providerCategory = "Electrician",
            providerTown = "Addis Ababa",
            providerPhone = "+251912345678",
            serviceDate = "2025-03-20 at 10:00 AM",
            address = "Bole Medhanialem, Near Atlas Hotel, Addis Ababa",
            description = "Fix main circuit breaker tripping constantly and install new kitchen LED lights.",
            status = BookingStatus.PENDING,
            createdAt = "2025-03-15"
        ),
        Booking(
            id = "bk_102",
            customerId = "usr_cust_1",
            customerName = "Abebe Bikila",
            customerPhone = "+251911234567",
            providerId = "prov_2",
            providerName = "Chala Bekele",
            providerCategory = "Plumber",
            providerTown = "Adama",
            providerPhone = "+251911987654",
            serviceDate = "2025-03-10 at 02:30 PM",
            address = "Kebele 04, Adama",
            description = "Water tank overflow pipe leakage fix.",
            status = BookingStatus.COMPLETED,
            hasReview = true,
            createdAt = "2025-03-08"
        )
    )

    private val sampleReviews = mutableListOf(
        Review(
            id = "rev_1",
            bookingId = "bk_102",
            providerId = "prov_2",
            customerId = "usr_cust_1",
            customerName = "Abebe Bikila",
            rating = 5,
            comment = "Chala arrived on time in Adama and fixed our water leakage very quickly. Highly recommended plumber!",
            createdAt = "2025-03-11"
        ),
        Review(
            id = "rev_2",
            bookingId = "bk_999",
            providerId = "prov_1",
            customerId = "usr_cust_2",
            customerName = "Marta Kebede",
            rating = 5,
            comment = "Tadesse did an excellent job rewiring our living room lights. Professional work!",
            createdAt = "2025-03-01"
        )
    )

    override suspend fun getCategories(): Resource<List<Category>> {
        delay(400)
        return Resource.Success(categories)
    }

    override suspend fun getTowns(): List<String> {
        return Constants.ETHIOPIAN_TOWNS
    }

    override suspend fun getTopProviders(limit: Int): Resource<List<ProviderProfile>> {
        delay(600)
        val sorted = sampleProviders.sortedByDescending { it.rating }.take(limit)
        return Resource.Success(sorted)
    }

    override suspend fun searchProviders(
        query: String?,
        town: String?,
        category: String?,
        page: Int,
        pageSize: Int
    ): Resource<List<ProviderProfile>> {
        delay(600)
        var filtered = sampleProviders.toList()

        if (!query.isNullOrBlank()) {
            val q = query.trim().lowercase()
            filtered = filtered.filter {
                it.name.lowercase().contains(q) ||
                        it.category.lowercase().contains(q) ||
                        it.skills.any { s -> s.lowercase().contains(q) } ||
                        it.bio.lowercase().contains(q)
            }
        }

        if (!town.isNullOrBlank() && town != "All Towns") {
            filtered = filtered.filter { it.town.equals(town, ignoreCase = true) }
        }

        if (!category.isNullOrBlank() && category != "All Categories") {
            filtered = filtered.filter { it.category.equals(category, ignoreCase = true) }
        }

        val startIndex = (page - 1) * pageSize
        if (startIndex >= filtered.size) {
            return Resource.Success(emptyList())
        }
        val pagedList = filtered.subList(startIndex, minOf(startIndex + pageSize, filtered.size))
        return Resource.Success(pagedList)
    }

    override suspend fun getProviderDetails(providerId: String): Resource<ProviderProfile> {
        delay(400)
        val provider = sampleProviders.find { it.id == providerId }
            ?: return Resource.Error("Provider not found")
        return Resource.Success(provider)
    }

    override suspend fun getProviderReviews(providerId: String): Resource<List<Review>> {
        delay(300)
        val reviews = sampleReviews.filter { it.providerId == providerId }
        return Resource.Success(reviews)
    }

    override suspend fun createBooking(
        providerId: String,
        serviceDate: String,
        address: String,
        description: String
    ): Resource<Booking> {
        delay(700)
        val provider = sampleProviders.find { it.id == providerId }
            ?: return Resource.Error("Provider not found")

        val currentUserId = userPreferences.loggedInUserId.firstOrNull() ?: "usr_cust_1"
        val currentUserName = userPreferences.loggedInUserName.firstOrNull() ?: "Abebe Bikila"
        val currentUserPhone = userPreferences.loggedInUserPhone.firstOrNull() ?: "+251911234567"

        val newBooking = Booking(
            id = "bk_${System.currentTimeMillis()}",
            customerId = currentUserId,
            customerName = currentUserName,
            customerPhone = currentUserPhone,
            providerId = provider.id,
            providerName = provider.name,
            providerCategory = provider.category,
            providerTown = provider.town,
            providerPhone = provider.phone,
            serviceDate = serviceDate,
            address = address,
            description = description,
            status = BookingStatus.PENDING,
            createdAt = "Today"
        )
        sampleBookings.add(0, newBooking)
        return Resource.Success(newBooking)
    }

    override suspend fun getCustomerBookings(customerId: String): Resource<List<Booking>> {
        delay(500)
        val currentUserId = userPreferences.loggedInUserId.firstOrNull() ?: customerId
        val bookings = sampleBookings.filter { it.customerId == currentUserId || customerId.isBlank() }
        return Resource.Success(bookings)
    }

    override suspend fun cancelBooking(bookingId: String): Resource<Booking> {
        delay(500)
        val index = sampleBookings.indexOfFirst { it.id == bookingId }
        if (index == -1) return Resource.Error("Booking not found")

        val existing = sampleBookings[index]
        if (existing.status != BookingStatus.PENDING) {
            return Resource.Error("Only PENDING bookings can be cancelled")
        }

        val updated = existing.copy(status = BookingStatus.CANCELLED)
        sampleBookings[index] = updated
        return Resource.Success(updated)
    }

    override suspend fun submitReview(
        bookingId: String,
        providerId: String,
        rating: Int,
        comment: String
    ): Resource<Review> {
        delay(600)
        val bookingIndex = sampleBookings.indexOfFirst { it.id == bookingId }
        if (bookingIndex == -1) return Resource.Error("Booking not found")

        val booking = sampleBookings[bookingIndex]
        if (booking.status != BookingStatus.COMPLETED) {
            return Resource.Error("Reviews can only be submitted for COMPLETED bookings")
        }
        if (booking.hasReview) {
            return Resource.Error("You have already submitted a review for this booking")
        }

        val newReview = Review(
            id = "rev_${System.currentTimeMillis()}",
            bookingId = bookingId,
            providerId = providerId,
            customerId = booking.customerId,
            customerName = booking.customerName,
            rating = rating,
            comment = comment.trim(),
            createdAt = "Today"
        )
        sampleReviews.add(0, newReview)
        sampleBookings[bookingIndex] = booking.copy(hasReview = true)

        val providerIndex = sampleProviders.indexOfFirst { it.id == providerId }
        if (providerIndex != -1) {
            val p = sampleProviders[providerIndex]
            val allRev = sampleReviews.filter { it.providerId == providerId }
            val newAvg = allRev.map { it.rating }.average()
            sampleProviders[providerIndex] = p.copy(
                rating = (Math.round(newAvg * 10.0) / 10.0),
                reviewCount = allRev.size
            )
        }

        return Resource.Success(newReview)
    }
}
