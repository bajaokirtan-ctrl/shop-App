package com.example.data.mock

import com.example.R
import com.example.data.model.*

object MockServices {

    val promotionalBanners: List<PromoBanner> = listOf(
        PromoBanner(
            id = "banner_1",
            badge = "SACRED ESSENTIALS",
            title = "Everything for Your Puja",
            subtitle = "Handcrafted brass thalis, copper kalash, pure camphor & daily samagri delivered Pan India.",
            ctaText = "Shop Puja Samagri",
            targetCategory = MainCategoryType.PUJA_SAMAGRI,
            imageRes = R.drawable.img_puja_samagri
        ),
        PromoBanner(
            id = "banner_2",
            badge = "PAN INDIA VEDIC PRIESTS",
            title = "Book Pandit Ji Online",
            subtitle = "Experienced Acharyas for Griha Pravesh, Satyanarayan Katha, Rudrabhishek & Sanskars.",
            ctaText = "Explore Pandits",
            targetCategory = MainCategoryType.PANDIT_BOOKING,
            imageRes = R.drawable.img_pandit_puja
        ),
        PromoBanner(
            id = "banner_3",
            badge = "COMPLETE ARRANGEMENTS",
            title = "Puja & Katha Booking",
            subtitle = "End-to-end Bhagwat Katha, Sundarkand Path, Navgraha Shanti & Havan with samagri.",
            ctaText = "Book Puja & Katha",
            targetCategory = MainCategoryType.PUJA_KATHA,
            imageRes = R.drawable.img_havan_ceremony
        ),
        PromoBanner(
            id = "banner_4",
            badge = "AUSPICIOUS GIFTING",
            title = "Spiritual Gifts & Hampers",
            subtitle = "Royal velvet hampers, wedding & housewarming trunks curated for blessed occasions.",
            ctaText = "Explore Gifts",
            targetCategory = MainCategoryType.SPIRITUAL_GIFTS,
            imageRes = R.drawable.img_spiritual_gifts
        ),
        PromoBanner(
            id = "banner_5",
            badge = "VEDIC WISDOM",
            title = "Astrology & Expert Consultancy",
            subtitle = "Personalised Kundli reading, Numerology, Vastu Shastra & Tarot sessions on call or video.",
            ctaText = "Book Consultation",
            targetCategory = MainCategoryType.EXPERT_CONSULTANCY,
            imageRes = R.drawable.img_consultancy_astrology,
            sortOrder = 5
        ),
        PromoBanner(
            id = "banner_6",
            badge = "CELEBRATION SPECIAL",
            title = "Birthday & Party Decoration",
            subtitle = "Balloon arch kits, Happy Birthday foil banners, curtains, party poppers & celebration combos.",
            ctaText = "Shop Party Decor",
            targetCategory = MainCategoryType.PARTY_DECORATION,
            imageRes = R.drawable.prod_party_red_gold_crown_kit,
            sortOrder = 6
        ),
        PromoBanner(
            id = "banner_7",
            badge = "PARTY SERVEWARE",
            title = "Party Disposables & Serveware",
            subtitle = "Disposable glasses, dinner plates, wooden spoons, dona bowls, eco leaf thalis & party combos.",
            ctaText = "Shop Disposables",
            targetCategory = MainCategoryType.PARTY_DISPOSABLES,
            imageRes = R.drawable.img_party_disposables,
            sortOrder = 7
        )
    )

    val mainCategories: List<CategoryCatalog> = listOf(
        CategoryCatalog(
            type = MainCategoryType.PUJA_SAMAGRI,
            imageRes = R.drawable.prod_brass_kalash_set,
            subcategories = listOf(
                "Puja Thali & Utensils",
                "Diya & Cotton Wicks",
                "Dhoop & Incense",
                "Puja Aasan & Cloth",
                "Diyas, Bells & Lamps",
                "Chandan, Kumkum & Tilak",
                "Puja Utensil Care",
                "Idol Shringar & Decor",
                "Puja Accessories",
                "Daily Puja Essentials",
                "Festival Puja Kits",
                "Havan Samagri"
            )
        ),
        CategoryCatalog(
            type = MainCategoryType.SPIRITUAL_PRODUCTS,
            imageRes = R.drawable.prod_ram_darbar_marble_idol,
            subcategories = listOf(
                "Laddu Gopal Poshak & Shringar",
                "Deity Idols & Murtis",
                "Deity Poshak & Shringar",
                "Vastu & Yantra",
                "Vastu & Protection",
                "Rudraksha & Mala",
                "Spiritual Decor",
                "Rudraksha",
                "Crystal Bracelets",
                "Holy Books"
            )
        ),
        CategoryCatalog(
            type = MainCategoryType.SPIRITUAL_GIFTS,
            imageRes = R.drawable.prod_saraswati_lakshmi_ganesh_box,
            subcategories = listOf(
                "Festival & Temple Gift Sets",
                "Deity Gift Idols",
                "Auspicious Return Gifts",
                "Religious Gift Hampers",
                "Festival Gifts",
                "Corporate Spiritual Gifts",
                "Wedding & Housewarming Gifts"
            )
        ),
        CategoryCatalog(
            type = MainCategoryType.PANDIT_BOOKING,
            imageRes = R.drawable.img_pandit_puja,
            subcategories = listOf(
                "Griha Pravesh Puja",
                "Satyanarayan Katha",
                "Rudrabhishek",
                "Ganesh Puja",
                "Lakshmi Puja",
                "Navgraha Shanti",
                "Vastu Shanti",
                "Marriage Puja",
                "Mundan Sanskar",
                "Namkaran Sanskar",
                "Havan & Yagya",
                "Other Religious Ceremonies"
            )
        ),
        CategoryCatalog(
            type = MainCategoryType.PUJA_KATHA,
            imageRes = R.drawable.img_havan_ceremony,
            subcategories = listOf(
                "Bhagwat Katha",
                "Ram Katha",
                "Sundarkand Path",
                "Durga Saptashati Path",
                "Hanuman Chalisa Path",
                "Akhand Ramayan Path",
                "Shiv Mahapuran Katha",
                "Special Festival Pujas",
                "Customized Puja Arrangements"
            )
        ),
        CategoryCatalog(
            type = MainCategoryType.EXPERT_CONSULTANCY,
            imageRes = R.drawable.img_consultancy_astrology,
            subcategories = listOf(
                "Vedic Astrology",
                "Numerology",
                "Tarot Reading",
                "Vastu Consultation",
                "Kundli Reading",
                "Horoscope Matching",
                "Name Correction",
                "Mobile Number Consultancy",
                "Spiritual Guidance"
            ),
            sortOrder = 6
        ),
        CategoryCatalog(
            type = MainCategoryType.PARTY_DECORATION,
            imageRes = R.drawable.prod_party_red_gold_crown_kit,
            subcategories = listOf(
                "Birthday Decoration Kits",
                "Balloon Arch & Garland Sets",
                "Latex & Metallic Balloons",
                "Party Poppers & Confetti",
                "Water & Splash Balloons",
                "Foil Banners & Curtains"
            ),
            sortOrder = 7
        ),
        CategoryCatalog(
            type = MainCategoryType.PARTY_DISPOSABLES,
            imageRes = R.drawable.img_party_disposables,
            subcategories = listOf(
                "Disposable Glasses & Cups",
                "Disposable Plates & Thalis",
                "Disposable Spoons & Forks",
                "Donas, Bowls & Containers",
                "Eco Areca Leaf Serveware",
                "Tissue Napkins & Party Combos"
            ),
            sortOrder = 8
        )
    )

    private fun panditReviews(name: String): List<ProductReview> = listOf(
        ProductReview(
            id = "prev_1",
            reviewerName = "Siddharth Verma",
            city = "Gurugram",
            rating = 4.9f,
            date = "18 Nov 2026",
            comment = "$name conducted our Griha Pravesh with extraordinary devotion and explained every Vedic mantra clearly to the whole family."
        ),
        ProductReview(
            id = "prev_2",
            reviewerName = "Kavita Joshi",
            city = "Jaipur",
            rating = 4.8f,
            date = "07 Nov 2026",
            comment = "Punctual, calm, and deeply knowledgeable. Arrived with well-organized guidance and created a divine atmosphere at home."
        )
    )

    // ==================== 10 SAMPLE PANDIT PROFILES ====================
    val panditProfiles: List<PanditProfile> = listOf(
        PanditProfile(
            id = "pandit_01",
            name = "Acharya Raghavendra Shastri",
            experienceYears = 22,
            city = "Varanasi",
            state = "Uttar Pradesh",
            languages = listOf("Hindi", "Sanskrit", "English"),
            specializations = listOf("Griha Pravesh Puja", "Rudrabhishek", "Satyanarayan Katha", "Navgraha Shanti", "Havan & Yagya"),
            rating = 4.9f,
            reviewCount = 318,
            startingPrice = 3100,
            availabilityText = "Available This Week",
            biography = "Trained in traditional Shukla Yajurveda at Sampurnanand Sanskrit Vishwavidyalaya, Acharya Raghavendra Shastri has guided over 2,400 family ceremonies across North India with clarity and authentic Vedic pronunciation.",
            qualifications = listOf("Acharya in Shukla Yajurveda", "Karmakand Visharad, Kashi", "Jyotish Praveen Certification"),
            serviceLocations = listOf("Varanasi", "Lucknow", "Prayagraj", "Delhi NCR"),
            availableDates = listOf("28 Nov", "29 Nov", "01 Dec", "03 Dec", "05 Dec", "08 Dec"),
            imageRes = R.drawable.img_pandit_portrait,
            reviews = panditReviews("Acharya Raghavendra Shastri")
        ),
        PanditProfile(
            id = "pandit_02",
            name = "Pandit Devansh Trivedi",
            experienceYears = 15,
            city = "New Delhi",
            state = "Delhi",
            languages = listOf("Hindi", "English", "Sanskrit"),
            specializations = listOf("Griha Pravesh Puja", "Vastu Shanti", "Ganesh Puja", "Lakshmi Puja", "Namkaran Sanskar"),
            rating = 4.8f,
            reviewCount = 245,
            startingPrice = 2500,
            availabilityText = "Available Tomorrow",
            biography = "Known for conducting serene, bilingual home pujas where younger family members also understand the meaning behind each ritual and sankalp.",
            qualifications = listOf("Shastri in Vedic Karmakand", "Vastu Shastra Diploma, Delhi"),
            serviceLocations = listOf("New Delhi", "Noida", "Gurugram", "Faridabad", "Ghaziabad"),
            availableDates = listOf("27 Nov", "29 Nov", "30 Nov", "02 Dec", "04 Dec", "07 Dec"),
            imageRes = R.drawable.img_pandit_puja,
            reviews = panditReviews("Pandit Devansh Trivedi")
        ),
        PanditProfile(
            id = "pandit_03",
            name = "Shastri Maheshwar Kulkarni",
            experienceYears = 19,
            city = "Mumbai",
            state = "Maharashtra",
            languages = listOf("Marathi", "Hindi", "Sanskrit", "English"),
            specializations = listOf("Satyanarayan Katha", "Ganesh Puja", "Vastu Shanti", "Marriage Puja", "Mundan Sanskar"),
            rating = 4.9f,
            reviewCount = 289,
            startingPrice = 3500,
            availabilityText = "Available This Weekend",
            biography = "Senior Rigvedic Guruji serving families across Mumbai and Navi Mumbai for auspicious Marathi and North Indian ceremonies with traditional precision.",
            qualifications = listOf("Rigveda Pathshala Snatak, Pune", "Purohit Ratna Honour"),
            serviceLocations = listOf("Mumbai", "Navi Mumbai", "Thane", "Pune"),
            availableDates = listOf("28 Nov", "30 Nov", "01 Dec", "04 Dec", "06 Dec", "09 Dec"),
            imageRes = R.drawable.img_pandit_portrait,
            reviews = panditReviews("Shastri Maheshwar Kulkarni")
        ),
        PanditProfile(
            id = "pandit_04",
            name = "Pandit Suryakant Sharma",
            experienceYears = 17,
            city = "Jaipur",
            state = "Rajasthan",
            languages = listOf("Hindi", "Rajasthani", "Sanskrit"),
            specializations = listOf("Marriage Puja", "Griha Pravesh Puja", "Havan & Yagya", "Navgraha Shanti", "Lakshmi Puja"),
            rating = 4.8f,
            reviewCount = 198,
            startingPrice = 2800,
            availabilityText = "Available Next 5 Days",
            biography = "Third-generation Vedic Acharya from Jaipur specializing in grand Vivah Sanskars, Griha Pravesh havans, and Navgraha peace rituals.",
            qualifications = listOf("Acharya in Dharmashastra, Jaipur", "17+ Years Traditional Ritual Practice"),
            serviceLocations = listOf("Jaipur", "Udaipur", "Ajmer", "Jodhpur"),
            availableDates = listOf("27 Nov", "28 Nov", "01 Dec", "02 Dec", "05 Dec"),
            imageRes = R.drawable.img_pandit_puja,
            reviews = panditReviews("Pandit Suryakant Sharma")
        ),
        PanditProfile(
            id = "pandit_05",
            name = "Acharya Vishwanath Joshi",
            experienceYears = 14,
            city = "Pune",
            state = "Maharashtra",
            languages = listOf("Marathi", "Hindi", "English", "Sanskrit"),
            specializations = listOf("Vastu Shanti", "Rudrabhishek", "Ganesh Puja", "Namkaran Sanskar", "Satyanarayan Katha"),
            rating = 4.7f,
            reviewCount = 172,
            startingPrice = 2600,
            availabilityText = "Available This Week",
            biography = "Dedicated Vedic scholar admired by modern households in Pune for punctual, authentic, and well-explained rituals accompanied by complete samagri checklists.",
            qualifications = listOf("Krishna Yajurveda Adhyayan", "M.A. in Sanskrit Literature"),
            serviceLocations = listOf("Pune", "Pimpri-Chinchwad", "Lonavala"),
            availableDates = listOf("28 Nov", "29 Nov", "02 Dec", "03 Dec", "06 Dec"),
            imageRes = R.drawable.img_pandit_portrait,
            reviews = panditReviews("Acharya Vishwanath Joshi")
        ),
        PanditProfile(
            id = "pandit_06",
            name = "Pandit Narasimha Bhat",
            experienceYears = 21,
            city = "Bengaluru",
            state = "Karnataka",
            languages = listOf("Kannada", "Hindi", "English", "Sanskrit", "Tamil"),
            specializations = listOf("Griha Pravesh Puja", "Ganesh Puja", "Navgraha Shanti", "Lakshmi Puja", "Havan & Yagya"),
            rating = 4.9f,
            reviewCount = 304,
            startingPrice = 3200,
            availabilityText = "Available This Week",
            biography = "Multilingual South & North Indian Vedic Purohit serving Bengaluru families for Griha Pravesh, Ganapathi Homam, Ayushya Homam, and festive pujas.",
            qualifications = listOf("Vedic Agama & Smarta Vidwan, Udupi", "21 Years Temple & Household Service"),
            serviceLocations = listOf("Bengaluru", "Mysuru", "Hosur"),
            availableDates = listOf("27 Nov", "29 Nov", "01 Dec", "04 Dec", "07 Dec"),
            imageRes = R.drawable.img_pandit_puja,
            reviews = panditReviews("Pandit Narasimha Bhat")
        ),
        PanditProfile(
            id = "pandit_07",
            name = "Acharya Ramakant Mishra",
            experienceYears = 25,
            city = "Ayodhya",
            state = "Uttar Pradesh",
            languages = listOf("Hindi", "Sanskrit"),
            specializations = listOf("Satyanarayan Katha", "Havan & Yagya", "Mundan Sanskar", "Namkaran Sanskar", "Other Religious Ceremonies"),
            rating = 4.9f,
            reviewCount = 360,
            startingPrice = 3500,
            availabilityText = "Limited Slots",
            biography = "Revered Kathavachak and Vedic Acharya from Ayodhya Dham with 25 years of experience leading sacred Ramayan Paths, Sundarkand, and Vedic Sanskars.",
            qualifications = listOf("Vedacharya, Ayodhya Gurukul", "Ramcharitmanas Pravachan Scholar"),
            serviceLocations = listOf("Ayodhya", "Lucknow", "Varanasi", "Pan India Travel"),
            availableDates = listOf("30 Nov", "02 Dec", "05 Dec", "08 Dec", "11 Dec"),
            imageRes = R.drawable.img_pandit_portrait,
            reviews = panditReviews("Acharya Ramakant Mishra")
        ),
        PanditProfile(
            id = "pandit_08",
            name = "Pandit Omkar Nath Dubey",
            experienceYears = 18,
            city = "Ujjain",
            state = "Madhya Pradesh",
            languages = listOf("Hindi", "Sanskrit"),
            specializations = listOf("Rudrabhishek", "Navgraha Shanti", "Havan & Yagya", "Vastu Shanti"),
            rating = 4.9f,
            reviewCount = 276,
            startingPrice = 2900,
            availabilityText = "Available Tomorrow",
            biography = "Specializes in Mahakal-tradition Rudrabhishek, Maha Mrityunjaya Jaap, Kaal Sarp & Navgraha Shanti pujas following classical Ujjain Vedic paddhati.",
            qualifications = listOf("Maharshi Sandipani Ved Vidya Pratishthan Alumnus", "Shaiva Agama Karmakand"),
            serviceLocations = listOf("Ujjain", "Indore", "Bhopal", "Pan India Online Sankalp"),
            availableDates = listOf("27 Nov", "28 Nov", "30 Nov", "03 Dec", "06 Dec"),
            imageRes = R.drawable.img_pandit_puja,
            reviews = panditReviews("Pandit Omkar Nath Dubey")
        ),
        PanditProfile(
            id = "pandit_09",
            name = "Pandit Harishankar Nautiyal",
            experienceYears = 16,
            city = "Haridwar",
            state = "Uttarakhand",
            languages = listOf("Hindi", "Sanskrit", "English"),
            specializations = listOf("Griha Pravesh Puja", "Rudrabhishek", "Mundan Sanskar", "Satyanarayan Katha", "Havan & Yagya"),
            rating = 4.8f,
            reviewCount = 205,
            startingPrice = 2400,
            availabilityText = "Available This Week",
            biography = "Himalayan Gurukul-educated Pandit Ji renowned for tranquil chanting, Ganga-tradition Sanskars, and authentic Gayatri Yagya ceremonies.",
            qualifications = listOf("Gurukul Kangri Vedic Shastri", "16 Years Karmakand Experience"),
            serviceLocations = listOf("Haridwar", "Rishikesh", "Dehradun", "Delhi NCR"),
            availableDates = listOf("28 Nov", "29 Nov", "01 Dec", "04 Dec", "07 Dec"),
            imageRes = R.drawable.img_pandit_portrait,
            reviews = panditReviews("Pandit Harishankar Nautiyal")
        ),
        PanditProfile(
            id = "pandit_10",
            name = "Acharya Subhashish Chatterjee",
            experienceYears = 13,
            city = "Kolkata",
            state = "West Bengal",
            languages = listOf("Bengali", "Hindi", "English", "Sanskrit"),
            specializations = listOf("Lakshmi Puja", "Ganesh Puja", "Marriage Puja", "Griha Pravesh Puja", "Other Religious Ceremonies"),
            rating = 4.7f,
            reviewCount = 158,
            startingPrice = 2700,
            availabilityText = "Available This Weekend",
            biography = "Accomplished Shakta & Smarta Purohit specializing in Durga Puja, Kali Puja, Lakshmi Puja, Griha Pravesh, and Bengali & North Indian weddings.",
            qualifications = listOf("Sanskrit Sahitya & Smriti Tirtha, Kolkata", "13 Years Ritual Guidance"),
            serviceLocations = listOf("Kolkata", "Howrah", "Salt Lake", "Durgapur"),
            availableDates = listOf("29 Nov", "30 Nov", "02 Dec", "05 Dec", "08 Dec"),
            imageRes = R.drawable.img_pandit_puja,
            reviews = panditReviews("Acharya Subhashish Chatterjee")
        )
    )

    // ==================== 14 PUJA & KATHA SERVICES ====================
    val pujaKathaServices: List<PujaKathaService> = listOf(
        PujaKathaService(
            id = "puja_01",
            name = "Shrimad Bhagwat Katha",
            categoryTag = "Katha",
            shortDescription = "Sacred 7-day devotional narration of Shrimad Bhagwat Mahapuran with Vedic Acharyas & music.",
            fullDescription = "Experience the divine grace of Lord Shri Krishna through a complete 7-day Shrimad Bhagwat Katha Saptah. Includes Kalash Yatra guidance, Vyas Peeth setup, soulful bhajans, and Purnahuti Havan.",
            importance = "Listening to Shrimad Bhagwat Katha with family purifies the heart, brings ancestral peace, and fills the home or community with enduring spiritual harmony.",
            duration = "7 Days (3–4 Hours Daily)",
            samagriRequirements = listOf("Bhagwat Pothi & Vyas Peeth Cloth", "Brass Kalash, Coconut & Mango Leaves", "Havan Samagri, Pure Cow Ghee & Flowers", "Prasad & Aarti Thali"),
            startingPrice = 31000,
            rating = 4.9f,
            reviewCount = 142,
            imageRes = R.drawable.img_pandit_puja
        ),
        PujaKathaService(
            id = "puja_02",
            name = "Shri Ram Katha",
            categoryTag = "Katha",
            shortDescription = "Inspiring multi-day narration of Shri Ramcharitmanas celebrating dharma, devotion & family unity.",
            fullDescription = "Led by eloquent Ayodhya-trained Kathavachaks, our Shri Ram Katha brings the noble teachings of Prabhu Shri Ram to life with traditional chaupais, bhajans, and daily aarti.",
            importance = "Instills righteousness, patience, and unity across generations while creating an atmosphere of serene devotion.",
            duration = "5 to 9 Days (Flexible)",
            samagriRequirements = listOf("Ramcharitmanas Granth", "Ram Darbar Picture/Idol", "Flowers, Tulsi Dal & Incense", "Havan Samagri for Purnahuti"),
            startingPrice = 25000,
            rating = 4.9f,
            reviewCount = 118,
            imageRes = R.drawable.img_havan_ceremony
        ),
        PujaKathaService(
            id = "puja_03",
            name = "Sundarkand Path",
            categoryTag = "Path",
            shortDescription = "Collective musical recitation of Sundarkand invoking Lord Hanuman's courage and protection.",
            fullDescription = "An uplifting 3-hour devotional recitation of the fifth chapter of Ramcharitmanas accompanied by traditional dholak, harmonium, and concluding Hanuman Aarti.",
            importance = "Traditionally arranged on Tuesdays, Saturdays, housewarmings, or before major milestones to remove obstacles and fill the home with positive vigor.",
            duration = "2.5 – 3 Hours",
            samagriRequirements = listOf("Sundarkand Booklets", "Sindoor, Jasmine Oil & Marigold Garland", "Boondi / Besan Ladoo Prasad", "Ghee Diya & Camphor"),
            startingPrice = 5100,
            rating = 4.9f,
            reviewCount = 294,
            imageRes = R.drawable.img_puja_samagri
        ),
        PujaKathaService(
            id = "puja_04",
            name = "Shri Satyanarayan Katha",
            categoryTag = "Puja & Katha",
            shortDescription = "Auspicious family worship of Lord Vishnu with all 5 sacred katha chapters & Panjiri prasad.",
            fullDescription = "One of the most cherished Indian household pujas performed on Purnima, Ekadashi, new beginnings, or thanksgiving occasions. Includes Kalash Sthapana, Navgraha Puja, and complete 5-chapter Katha.",
            importance = "Invokes truth, gratitude, prosperity, and household peace through devotion to Shri Satyanarayan Bhagwan.",
            duration = "2 – 2.5 Hours",
            samagriRequirements = listOf("Copper Kalash, Mango Leaves & Coconut", "Panchamrit, Tulsi Leaves & Banana", "Roli, Akshat, Supari, Paan & Dhoop", "Atta Panjiri & Charnamrit Prasad"),
            startingPrice = 3100,
            rating = 4.9f,
            reviewCount = 412,
            imageRes = R.drawable.img_kalash_thali
        ),
        PujaKathaService(
            id = "puja_05",
            name = "Vedic Rudrabhishek Puja",
            categoryTag = "Puja",
            shortDescription = "Sacred Panchamrit & Gangajal abhishek of Lord Shiva accompanied by Rudrashtadhyayi chanting.",
            fullDescription = "Performed by trained Shukla Yajurvedic Pandits chanting the powerful Rudra Suktam while offering milk, honey, curd, sugarcane juice, belpatra, and pure water to the Shivling.",
            importance = "Seeks Lord Shiva's blessings for good health, inner peace, emotional resilience, and removal of planetary afflictions.",
            duration = "2 – 3 Hours",
            samagriRequirements = listOf("Narmadeshwar / Brass Shivling", "Raw Milk, Curd, Honey, Ghee & Gangajal", "Fresh Belpatra, Dhatura & White Flowers", "Bhasma, Chandan & Havan Samagri"),
            startingPrice = 4100,
            rating = 4.9f,
            reviewCount = 326,
            imageRes = R.drawable.img_pandit_puja
        ),
        PujaKathaService(
            id = "puja_06",
            name = "Maha Mrityunjaya Jaap & Havan",
            categoryTag = "Jaap & Havan",
            shortDescription = "Dedicated Vedic chanting of the Maha Mrityunjaya Mantra for longevity, recovery & protection.",
            fullDescription = "Conducted by a team of seasoned Vedic Pandits with strict sankalp, counted Rudraksha mala japa (11,000 to 1,25,000 chants), Dashansh Havan, Tarpan, and Marjan.",
            importance = "Revered across scriptures as a supreme healing and protective prayer for family well-being and spiritual strength.",
            duration = "1 to 5 Days (Based on Jaap Count)",
            samagriRequirements = listOf("Shivling & Belpatra", "Sesame Seeds, Cow Ghee & Havan Samagri", "Rudraksha Mala & Kalash", "Fruits & Sweets for Sankalp"),
            startingPrice = 11000,
            rating = 4.8f,
            reviewCount = 164,
            imageRes = R.drawable.img_havan_ceremony
        ),
        PujaKathaService(
            id = "puja_07",
            name = "Navgraha Shanti Puja & Havan",
            categoryTag = "Shanti Puja",
            shortDescription = "Vedic appeasement of all nine celestial planets using sacred Navgraha samidha & mantras.",
            fullDescription = "A comprehensive planetary harmonization ceremony invoking Surya, Chandra, Mangal, Budh, Guru, Shukra, Shani, Rahu, and Ketu with nine distinct sacred woods and offerings.",
            importance = "Helps align planetary influences for smoother progress in career, health, education, and domestic harmony.",
            duration = "3 Hours",
            samagriRequirements = listOf("Navgraha 9-Wood Samidha Bundle", "9-Colour Cloth Pieces & Navdhanya Grains", "Copper Kalash, Cow Ghee & Havan Kund", "Fruits & Seasonal Flowers"),
            startingPrice = 5500,
            rating = 4.8f,
            reviewCount = 189,
            imageRes = R.drawable.img_havan_ceremony
        ),
        PujaKathaService(
            id = "puja_08",
            name = "Griha Pravesh Complete Puja",
            categoryTag = "Sanskar & Home",
            shortDescription = "Auspicious new-home entry ritual with Dwar Puja, Kalash Sthapana, Vastu & Ganesh-Lakshmi Havan.",
            fullDescription = "Bless your new residence with traditional Vedic rituals including Toran & Threshold worship, boiling milk ceremony, Vastu Purush Puja, Navgraha Shanti, and purifying Havan.",
            importance = "Sanctifies your new home, welcomes auspicious energies, and sets a joyful spiritual foundation for family life.",
            duration = "3.5 – 4 Hours",
            samagriRequirements = listOf("Copper Kalash, Coconut & Mango Toran", "Brass Vessel for Milk Boiling", "Vastu Yantra, Navdhanya & Havan Samagri", "Roli, Haldi, Flowers & Sweets"),
            startingPrice = 6500,
            rating = 4.9f,
            reviewCount = 458,
            imageRes = R.drawable.img_puja_samagri
        ),
        PujaKathaService(
            id = "puja_09",
            name = "Vastu Shanti Puja",
            categoryTag = "Shanti Puja",
            shortDescription = "Sacred Vastu Purush Mandala worship & Havan to harmonize home or office directional energies.",
            fullDescription = "Recommended after home renovation, office setup, or moving into an existing space to balance the five elements (Panchamahabhuta) and directional deities.",
            importance = "Promotes peaceful coexistence, mental clarity, and prosperity within residential and commercial spaces.",
            duration = "3 Hours",
            samagriRequirements = listOf("Vastu Purush Yantra & Copper Kalash", "Navratna / Panchratna Pack", "Havan Kund, Mango Wood & Pure Ghee", "Flowers, Incense & Camphor"),
            startingPrice = 5100,
            rating = 4.8f,
            reviewCount = 211,
            imageRes = R.drawable.img_vastu_pyramid
        ),
        PujaKathaService(
            id = "puja_10",
            name = "Vedic Marriage Ceremony (Vivah Sanskar)",
            categoryTag = "Sanskar",
            shortDescription = "Authentic Hindu wedding rituals including Ganesh Puja, Kanyadaan, Mangal Pheras & Saptapadi.",
            fullDescription = "Conducted with warmth, dignity, and clear explanations of every sacred vow so the bride, groom, and guests deeply appreciate the meaning of the Saptapadi.",
            importance = "Unites two souls and families in a lifelong bond blessed by Agni Dev and Vedic mantras.",
            duration = "4 – 5 Hours",
            samagriRequirements = listOf("Vivah Mandap Samagri Kit", "Havan Kund, Samidha & Pure Ghee", "Varmala, Gathbandhan Cloth & Sindoor", "Kalash, Coconuts & Dry Fruits"),
            startingPrice = 15100,
            rating = 4.9f,
            reviewCount = 176,
            imageRes = R.drawable.img_havan_ceremony
        ),
        PujaKathaService(
            id = "puja_11",
            name = "Mundan & Namkaran Sanskar Ceremony",
            categoryTag = "Sanskar",
            shortDescription = "Joyful Vedic childhood sanskars for newborn naming or auspicious first haircut blessings.",
            fullDescription = "Gentle, child-friendly Vedic ceremony invoking longevity, intellect, and protective blessings from Kuldevta and Lord Ganesha.",
            importance = "Marks cherished early milestones in a child's spiritual and cultural journey with family elders.",
            duration = "1.5 – 2 Hours",
            samagriRequirements = listOf("Brass Thali & Rice for Name Writing", "Kalash, Turmeric, Sandalwood & Honey", "Havan Samagri & Fresh Flowers", "Sweets & Blessing Gifts"),
            startingPrice = 3500,
            rating = 4.8f,
            reviewCount = 149,
            imageRes = R.drawable.img_kalash_thali
        ),
        PujaKathaService(
            id = "puja_12",
            name = "Durga Saptashati & Akhand Ramayan Path",
            categoryTag = "Path",
            shortDescription = "Devotional Navratri Chandi Path or continuous 24-hour Akhand Ramcharitmanas recitation.",
            fullDescription = "Choose either the powerful 13-chapter Durga Saptashati Path with Kanya Pujan guidance or a serene 24-hour relay recitation of Akhand Ramayan led by dedicated scholars.",
            importance = "Invokes Maa Shakti's protective grace and Prabhu Shri Ram's blessings for courage, vitality, and abundance.",
            duration = "4 Hours (Saptashati) / 24 Hours (Akhand Path)",
            samagriRequirements = listOf("Durga Saptashati / Ramcharitmanas Granth", "Red Chunri, Kumkum & Hibiscus Flowers", "Akhand Brass Diya & Pure Ghee", "Havan Samagri for Concluding Aarti"),
            startingPrice = 7500,
            rating = 4.9f,
            reviewCount = 183,
            imageRes = R.drawable.img_pandit_puja
        ),
        PujaKathaService(
            id = "puja_13",
            name = "Gayatri Havan & Vedic Yagya",
            categoryTag = "Havan & Yagya",
            shortDescription = "Purifying Vedic fire offering with 108 or 1,008 Gayatri Mantra ahutis for clarity & peace.",
            fullDescription = "An energizing family havan combining herbal samagri, pure cow ghee, and collective Gayatri Mantra chanting suitable for birthdays, anniversaries, and new ventures.",
            importance = "Purifies the surrounding atmosphere and fosters intellect, health, and inner stillness.",
            duration = "2 Hours",
            samagriRequirements = listOf("Copper Hawan Kund & Mango Wood", "36-Herb Vedic Havan Samagri", "Pure Cow Ghee & Brass Spoon", "Kalash & Flowers"),
            startingPrice = 3500,
            rating = 4.8f,
            reviewCount = 204,
            imageRes = R.drawable.img_havan_ceremony
        ),
        PujaKathaService(
            id = "puja_14",
            name = "Customized Festival & Religious Event Arrangement",
            categoryTag = "Custom Service",
            shortDescription = "Tailored arrangement for Shiv Mahapuran, Hanuman Chalisa Path, office inaugurations & temple pujas.",
            fullDescription = "Share your specific spiritual occasion and family traditions—our coordination desk arranges experienced Pandits, authentic samagri kits, floral decor checklists, and scheduling.",
            importance = "Ensures complete peace of mind for bespoke family, housing-society, or corporate spiritual gatherings.",
            duration = "Customized to Event",
            samagriRequirements = listOf("Tailored Samagri List Shared After Booking", "Optional Complete Puja Kit Delivery"),
            startingPrice = 4500,
            rating = 4.8f,
            reviewCount = 127,
            imageRes = R.drawable.img_spiritual_gifts
        )
    )

    private fun consultancyReviews(serviceName: String): List<ProductReview> = listOf(
        ProductReview(
            id = "crev_1",
            reviewerName = "Priyanka Malhotra",
            city = "Bengaluru",
            rating = 4.9f,
            date = "16 Nov 2026",
            comment = "The $serviceName session was remarkably calm, practical, and insightful. Remedies suggested were simple and easy to follow."
        ),
        ProductReview(
            id = "crev_2",
            reviewerName = "Nikhil Agarwal",
            city = "Ahmedabad",
            rating = 4.7f,
            date = "02 Nov 2026",
            comment = "Very detailed explanation without creating any fear. Got great clarity on timing for my new business venture."
        )
    )

    // ==================== 11 EXPERT CONSULTANCY SERVICES ====================
    val consultancyServices: List<ConsultancyService> = listOf(
        ConsultancyService(
            id = "cons_01",
            name = "Vedic Astrology",
            expertName = "Acharya Madhavendra Jyotishi",
            shortDescription = "Comprehensive Parashari Janam Kundli reading covering life milestones, dashas & simple Vedic remedies.",
            fullDescription = "Receive an in-depth, compassionate Vedic astrology consultation analyzing your Lagna, Navamsa, current Mahadasha-Antardasha, and planetary transits to guide important life decisions.",
            benefits = listOf(
                "Clear analysis of upcoming 24-month planetary transits",
                "Practical, non-fear-based Vedic remedies & mantra suggestions",
                "Interactive Q&A for career, family, health & finance"
            ),
            processSteps = listOf(
                "Share your birth date, time & birthplace in the booking form",
                "Expert prepares your detailed Kundli chart before the call",
                "Join your 30-min Phone, Video or Online consultation",
                "Receive concise summary notes & auspicious dates"
            ),
            modes = listOf(ConsultationMode.PHONE, ConsultationMode.VIDEO, ConsultationMode.ONLINE),
            duration = "30 Minutes",
            fee = 999,
            rating = 4.9f,
            reviewCount = 412,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_kundli_chart,
            reviews = consultancyReviews("Vedic Astrology")
        ),
        ConsultancyService(
            id = "cons_02",
            name = "Numerology",
            expertName = "Dr. Nandini Bhatia",
            shortDescription = "Chaldean & Lo Shu Grid numerology analysis for lucky numbers, life path & personal year trends.",
            fullDescription = "Unlock the vibrational patterns behind your birth date and name numbers. Understand personal strengths, favorable dates for launches, and gentle balancing adjustments.",
            benefits = listOf(
                "Complete Life Path, Destiny & Lo Shu Grid chart interpretation",
                "Lucky colours, dates, and auspicious launch timelines",
                "Actionable guidance for personal and professional harmony"
            ),
            processSteps = listOf(
                "Provide full birth date and current spelling of your name",
                "Numerologist calculates Chaldean & Pythagorean grids",
                "1-on-1 live explanation over Phone or Video call"
            ),
            modes = listOf(ConsultationMode.PHONE, ConsultationMode.VIDEO, ConsultationMode.ONLINE),
            duration = "25 Minutes",
            fee = 799,
            rating = 4.8f,
            reviewCount = 287,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_consultancy_astrology,
            reviews = consultancyReviews("Numerology")
        ),
        ConsultancyService(
            id = "cons_03",
            name = "Tarot Reading",
            expertName = "Rhea Sen — Intuitive Reader",
            shortDescription = "Intuitive 7-card Tarot guidance for immediate clarity on relationships, career shifts & choices.",
            fullDescription = "A grounded, empathetic Tarot consultation designed to illuminate hidden perspectives, current emotional blocks, and constructive next steps over the coming 6 months.",
            benefits = listOf(
                "No birth time required—ideal for immediate life questions",
                "Empathetic, confidential space for relationship & career clarity",
                "Includes 3 focused follow-up card draws during the session"
            ),
            processSteps = listOf(
                "List up to 3 core questions in your booking note",
                "Join live Video or Phone session for interactive card spread",
                "Walk away with clear reflection points and timelines"
            ),
            modes = listOf(ConsultationMode.VIDEO, ConsultationMode.PHONE, ConsultationMode.ONLINE),
            duration = "30 Minutes",
            fee = 899,
            rating = 4.8f,
            reviewCount = 234,
            requiresBirthDetails = false,
            imageRes = R.drawable.img_vastu_pyramid,
            reviews = consultancyReviews("Tarot Reading")
        ),
        ConsultancyService(
            id = "cons_04",
            name = "Vastu Shastra Consultation",
            expertName = "Pt. Arvind Bhardwaj",
            shortDescription = "Non-demolition Vastu evaluation for homes, apartments, offices & commercial shops.",
            fullDescription = "Harmonize the five elements in your living or working space without structural demolition. Covers entrance orientation, mandir placement, kitchen, bedrooms, and wealth zones.",
            benefits = listOf(
                "Practical zero-demolition corrections using colours, brass & copper",
                "Ideal before purchasing, renting, or renovating a property",
                "Zone-by-zone guidance for peace and financial flow"
            ),
            processSteps = listOf(
                "Share your space type, facing direction & key concerns",
                "Expert reviews directional energy balance on Video/Online call",
                "Receive room-wise Vastu placement recommendations"
            ),
            modes = listOf(ConsultationMode.VIDEO, ConsultationMode.ONLINE, ConsultationMode.PHONE),
            duration = "40 Minutes",
            fee = 1499,
            rating = 4.9f,
            reviewCount = 198,
            requiresBirthDetails = false,
            imageRes = R.drawable.img_vastu_pyramid,
            reviews = consultancyReviews("Vastu Shastra")
        ),
        ConsultancyService(
            id = "cons_05",
            name = "Kundli Analysis",
            expertName = "Acharya Madhavendra Jyotishi",
            shortDescription = "Deep-dive Janam Patrika analysis of Yogas, Doshas, Strengths & Gemstone suitability.",
            fullDescription = "Thorough evaluation of all 12 houses, Ashtakavarga strength, Manglik/Kaal Sarp checks, and personalized recommendation on whether gemstones or Rudraksha truly suit your chart.",
            benefits = listOf(
                "Accurate birth-chart strength mapping across 12 houses",
                "Honest verification of doshas without unnecessary rituals",
                "Clear guidance on favorable Rudraksha & gemstones"
            ),
            processSteps = listOf(
                "Submit accurate Date, Time & Place of Birth",
                "Senior Jyotishi prepares Divisional Charts (D1, D9, D10)",
                "Detailed 35-min walkthrough with Q&A"
            ),
            modes = listOf(ConsultationMode.VIDEO, ConsultationMode.PHONE, ConsultationMode.ONLINE),
            duration = "35 Minutes",
            fee = 1199,
            rating = 4.9f,
            reviewCount = 341,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_kundli_chart,
            reviews = consultancyReviews("Kundli Analysis")
        ),
        ConsultancyService(
            id = "cons_06",
            name = "Horoscope Matching (Kundli Milan)",
            expertName = "Acharya Girish Shastri",
            shortDescription = "Ashtakoota Guna Milan & emotional/longevity compatibility review for prospective marriage partners.",
            fullDescription = "Goes far beyond basic 36-point software scores to evaluate mental harmony, Manglik balance, Navamsa compatibility, and shared family prosperity for both charts.",
            benefits = listOf(
                "Detailed 36-Guna Ashtakoota + Navamsa compatibility analysis",
                "Balanced evaluation of Nadi, Bhakoot & Manglik factors",
                "Auspicious wedding muhurat window suggestions"
            ),
            processSteps = listOf(
                "Enter bride & groom birth details in Additional Info",
                "Scholar manually verifies both charts",
                "Private family consultation on Phone or Video"
            ),
            modes = listOf(ConsultationMode.PHONE, ConsultationMode.VIDEO, ConsultationMode.ONLINE),
            duration = "30 Minutes",
            fee = 1099,
            rating = 4.9f,
            reviewCount = 265,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_kundli_chart,
            reviews = consultancyReviews("Horoscope Matching")
        ),
        ConsultancyService(
            id = "cons_07",
            name = "Name Correction & Baby Naming",
            expertName = "Dr. Nandini Bhatia",
            shortDescription = "Vedic Nakshatra & Numerology aligned spelling balance for personal, baby, or brand names.",
            fullDescription = "Align your personal name, newborn's name, or business brand spelling with harmonious planetary and numerological vibrations for smoother recognition.",
            benefits = listOf(
                "Curated list of 5–7 auspicious name/spelling options",
                "Combines Vedic Janma Nakshatra syllables with Chaldean balance",
                "Practical guidance on gradual name adoption"
            ),
            processSteps = listOf(
                "Share birth details & existing or preferred names",
                "Expert prepares harmonized spelling options",
                "Discussion call to finalize your best choice"
            ),
            modes = listOf(ConsultationMode.ONLINE, ConsultationMode.PHONE, ConsultationMode.VIDEO),
            duration = "25 Minutes",
            fee = 899,
            rating = 4.8f,
            reviewCount = 174,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_consultancy_astrology,
            reviews = consultancyReviews("Name Correction")
        ),
        ConsultancyService(
            id = "cons_08",
            name = "Mobile Number Consultancy",
            expertName = "Dr. Nandini Bhatia",
            shortDescription = "Numerological audit of your existing mobile number & lucky digit combinations for growth.",
            fullDescription = "Analyze the daily vibrational impact of your mobile number digits against your birth chart and profession, with suggestions for favorable digit totals if upgrading.",
            benefits = listOf(
                "Complete pair-wise digit analysis of your current number",
                "Recommended total & ending digits tailored to your profession",
                "Simple wallpaper & mantra remedies if keeping the same number"
            ),
            processSteps = listOf(
                "Share your birth date and current mobile number",
                "Numerologist audits compound totals & digit pairs",
                "20-min consultation with personalized recommendations"
            ),
            modes = listOf(ConsultationMode.PHONE, ConsultationMode.ONLINE, ConsultationMode.VIDEO),
            duration = "20 Minutes",
            fee = 599,
            rating = 4.7f,
            reviewCount = 192,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_consultancy_astrology,
            reviews = consultancyReviews("Mobile Number Consultancy")
        ),
        ConsultancyService(
            id = "cons_09",
            name = "Career Guidance",
            expertName = "Acharya Girish Shastri",
            shortDescription = "Dashamsha (D-10) career chart reading for job switches, promotions, abroad study & stream choice.",
            fullDescription = "Gain clarity on the industries, roles, and timing most aligned with your 10th house and Dashamsha chart—ideal for professionals, graduates, and career transitions.",
            benefits = listOf(
                "Identifies high-growth windows for switching jobs or exams",
                "Clarifies job vs. entrepreneurship suitability",
                "Focused Vedic remedies for workplace stability"
            ),
            processSteps = listOf(
                "Submit birth details & current career crossroads",
                "Astrologer studies D-10 Dashamsha & Saturn/Jupiter transits",
                "30-min structured strategy consultation"
            ),
            modes = listOf(ConsultationMode.VIDEO, ConsultationMode.PHONE, ConsultationMode.ONLINE),
            duration = "30 Minutes",
            fee = 949,
            rating = 4.8f,
            reviewCount = 228,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_kundli_chart,
            reviews = consultancyReviews("Career Guidance")
        ),
        ConsultancyService(
            id = "cons_10",
            name = "Marriage & Relationship Guidance",
            expertName = "Acharya Madhavendra Jyotishi",
            shortDescription = "Sensitive 7th-house & Venus analysis for marriage timing, partner harmony & conflict resolution.",
            fullDescription = "Compassionate spiritual and astrological counsel for singles seeking clarity on marriage timing as well as couples wishing to strengthen mutual understanding.",
            benefits = listOf(
                "Clear insight into marriage timing & favorable periods",
                "Confidential, empathetic relationship harmony guidance",
                "Simple daily prayers & practical communication remedies"
            ),
            processSteps = listOf(
                "Share birth details & relationship questions securely",
                "Detailed 7th house & Navamsa evaluation",
                "Private 30-min Video or Phone consultation"
            ),
            modes = listOf(ConsultationMode.PHONE, ConsultationMode.VIDEO, ConsultationMode.ONLINE),
            duration = "30 Minutes",
            fee = 999,
            rating = 4.9f,
            reviewCount = 251,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_consultancy_astrology,
            reviews = consultancyReviews("Marriage & Relationship Guidance")
        ),
        ConsultancyService(
            id = "cons_11",
            name = "Business Consultancy & Muhurat",
            expertName = "Pt. Arvind Bhardwaj",
            shortDescription = "Strategic Vedic astrology, partnership synergy, brand numerology & auspicious launch muhurats.",
            fullDescription = "Tailored for founders, family businesses, and investors seeking auspicious timing for company incorporation, store openings, partnerships, and financial expansion.",
            benefits = listOf(
                "Auspicious Muhurat selection for launches & agreements",
                "Partner compatibility & cash-flow cycle assessment",
                "Combined Astrology + Workplace Vastu insights"
            ),
            processSteps = listOf(
                "Share founder birth details & business objectives",
                "Expert prepares timeline & expansion roadmap",
                "45-min executive Video or Phone consultation"
            ),
            modes = listOf(ConsultationMode.VIDEO, ConsultationMode.PHONE, ConsultationMode.ONLINE),
            duration = "45 Minutes",
            fee = 1999,
            rating = 4.9f,
            reviewCount = 163,
            requiresBirthDetails = true,
            imageRes = R.drawable.img_vastu_pyramid,
            reviews = consultancyReviews("Business Consultancy")
        )
    )

    // ==================== INITIAL DEMO USER DATA ====================
    val initialAddresses: List<Address> = listOf(
        Address(
            id = "addr_01",
            fullName = "Aarav Sharma",
            mobile = "9876543210",
            alternateMobile = "9811223344",
            email = "aarav.sharma@example.com",
            houseFlat = "Flat 402, Lotus Residency",
            streetArea = "Sector 50, Golf Course Extension",
            landmark = "Near Shiv Mandir Chowk",
            city = "Gurugram",
            state = "Haryana",
            pinCode = "122018",
            type = AddressType.HOME,
            isDefault = true
        ),
        Address(
            id = "addr_02",
            fullName = "Aarav Sharma",
            mobile = "9876543210",
            email = "aarav.sharma@example.com",
            houseFlat = "Tower B, 7th Floor, Cyber Greens",
            streetArea = "DLF Phase 3",
            landmark = "Opposite Metro Gate 2",
            city = "Gurugram",
            state = "Haryana",
            pinCode = "122002",
            type = AddressType.OFFICE,
            isDefault = false
        )
    )

    val initialOrders: List<Order> = listOf(
        Order(
            id = "TSS-ORD-20261118",
            orderDate = "22 Nov 2026",
            expectedDeliveryDate = "29 Nov 2026",
            items = listOf(
                CartItem(MockProducts.allProducts[0], 1),
                CartItem(MockProducts.allProducts[4], 1)
            ),
            address = initialAddresses[0],
            subtotal = 2748,
            discount = 850,
            deliveryCharge = 0,
            totalAmount = 1898,
            paymentMethod = "Cash on Delivery (COD)",
            currentStep = OrderStep.SHIPPED,
            status = OrderCategoryStatus.ACTIVE
        ),
        Order(
            id = "TSS-ORD-20261009",
            orderDate = "09 Nov 2026",
            expectedDeliveryDate = "14 Nov 2026",
            items = listOf(
                CartItem(MockProducts.allProducts[12], 1)
            ),
            address = initialAddresses[0],
            subtotal = 2499,
            discount = 900,
            deliveryCharge = 0,
            totalAmount = 1599,
            paymentMethod = "Cash on Delivery (COD)",
            currentStep = OrderStep.DELIVERED,
            status = OrderCategoryStatus.DELIVERED
        )
    )

    val initialPanditBookings: List<PanditBooking> = listOf(
        PanditBooking(
            id = "TSS-PND-8841",
            panditId = "pandit_02",
            panditName = "Pandit Devansh Trivedi",
            panditImageRes = R.drawable.img_pandit_puja,
            customerName = "Aarav Sharma",
            mobile = "9876543210",
            email = "aarav.sharma@example.com",
            pujaType = "Satyanarayan Katha",
            preferredDate = "04 Dec 2026",
            preferredTime = "09:30 AM",
            city = "Gurugram",
            state = "Haryana",
            pinCode = "122018",
            address = "Flat 402, Lotus Residency, Sector 50",
            participants = "12",
            languagePreference = "Hindi & English",
            specialRequirements = "Please explain Sankalp in Hindi and English.",
            locationPreference = PujaLocationPreference.HOME,
            samagriOption = SamagriOption.PANDIT_PLUS_SAMAGRI,
            panditCharges = 2500,
            samagriCharges = 1499,
            serviceCharges = 200,
            totalAmount = 4199,
            bookingDate = "24 Nov 2026",
            status = BookingStatus.UPCOMING
        )
    )

    val initialPujaBookings: List<PujaBooking> = listOf(
        PujaBooking(
            id = "TSS-PUJ-5219",
            serviceId = "puja_08",
            serviceName = "Griha Pravesh Complete Puja",
            serviceImageRes = R.drawable.img_puja_samagri,
            customerName = "Aarav Sharma",
            mobile = "9876543210",
            email = "aarav.sharma@example.com",
            preferredDate = "12 Dec 2026",
            preferredTime = "08:00 AM",
            city = "Gurugram",
            state = "Haryana",
            pinCode = "122018",
            address = "Flat 402, Lotus Residency, Sector 50",
            participants = "25",
            specialInstructions = "Morning Shubh Muhurat preferred.",
            samagriOption = SamagriOption.COMPLETE_ARRANGEMENT,
            totalEstimatedAmount = 9999,
            bookingDate = "23 Nov 2026",
            status = BookingStatus.UPCOMING
        )
    )

    val initialConsultancyBookings: List<ConsultancyBooking> = listOf(
        ConsultancyBooking(
            id = "TSS-CON-3104",
            serviceId = "cons_01",
            serviceName = "Vedic Astrology",
            expertName = "Acharya Madhavendra Jyotishi",
            serviceImageRes = R.drawable.img_kundli_chart,
            fullName = "Aarav Sharma",
            mobile = "9876543210",
            email = "aarav.sharma@example.com",
            dateOfBirth = "14/08/1994",
            birthTime = "06:45 AM",
            birthPlace = "Jaipur, Rajasthan",
            consultationMode = ConsultationMode.VIDEO,
            preferredDate = "01 Dec 2026",
            preferredTime = "06:00 PM",
            additionalInfo = "Career growth and home purchase timing for 2027.",
            fee = 999,
            bookingDate = "25 Nov 2026",
            status = BookingStatus.UPCOMING
        )
    )

    val initialNotifications: List<AppNotification> = listOf(
        AppNotification(
            id = "notif_1",
            title = "Your order has been shipped",
            message = "Order #TSS-ORD-20261118 (Brass Puja Thali Set & Bhimseni Camphor) is on its way. Expected by 29 Nov.",
            timeAgo = "2h ago",
            category = "Order",
            isRead = false
        ),
        AppNotification(
            id = "notif_2",
            title = "Your Pandit booking request has been received",
            message = "Pandit Devansh Trivedi for Satyanarayan Katha on 04 Dec 2026 (Booking #TSS-PND-8841).",
            timeAgo = "Yesterday",
            category = "Pandit Ji",
            isRead = false
        ),
        AppNotification(
            id = "notif_3",
            title = "Your Puja booking has been confirmed",
            message = "Griha Pravesh Complete Puja scheduled for 12 Dec 2026 (#TSS-PUJ-5219).",
            timeAgo = "2 days ago",
            category = "Puja & Katha",
            isRead = true
        ),
        AppNotification(
            id = "notif_4",
            title = "Your consultation booking has been received",
            message = "Vedic Astrology Video Consultation scheduled for 01 Dec 2026 at 06:00 PM (#TSS-CON-3104).",
            timeAgo = "3 days ago",
            category = "Consultancy",
            isRead = true
        ),
        AppNotification(
            id = "notif_5",
            title = "Your order has been confirmed",
            message = "Order #TSS-ORD-20261009 was delivered successfully. Thank you for shopping with The Spiritual Shop!",
            timeAgo = "1 week ago",
            category = "Order",
            isRead = true
        )
    )

    val defaultMantras: List<SpiritualMantra> = listOf(
        SpiritualMantra(
            id = "mnt_gayatri",
            title = "Gayatri Mantra",
            deity = "Maa Gayatri",
            category = "Morning",
            sanskritText = "ॐ भूर्भुवः स्वः\nतत्सवितुर्वरेण्यं\nभर्गो देवस्य धीमहि\nधियो यो नः प्रचोदयात्॥",
            transliteration = "Om Bhur Bhuvah Svah, Tat Savitur Varenyam, Bhargo Devasya Dhimahi, Dhiyo Yo Nah Prachodayat.",
            meaning = "We meditate upon the supreme divine radiance of Savitur; may that sacred light illuminate and guide our intellect.",
            benefits = "Enhances clarity, wisdom, positive energy, spiritual peace, and mental focus.",
            bestTime = "Brahma Muhurta & Sunrise",
            recommendedCount = 108,
            imageRes = R.drawable.img_puja_samagri,
            sortOrder = 1,
            featured = true,
            active = true
        ),
        SpiritualMantra(
            id = "mnt_mahamrityunjaya",
            title = "Mahamrityunjaya Mantra",
            deity = "Lord Shiva",
            category = "Peace & Healing",
            sanskritText = "ॐ त्र्यम्बकं यजामहे\nसुगन्धिं पुष्टिवर्धनम्।\nउर्वारुकमिव बन्धनान्\nमृत्योर्मुक्षीय मामृतात्॥",
            transliteration = "Om Tryambakam Yajamahe, Sugandhim Pushtivardhanam, Urvarukamiva Bandhanan, Mrityor Mukshiya Maamritat.",
            meaning = "We worship the three-eyed Lord Shiva, who is fragrant and nourishes all beings; may He liberate us from fear and suffering for immortality.",
            benefits = "Bestows inner strength, health, longevity, protection from fear, and deep healing.",
            bestTime = "Early Morning & Monday",
            recommendedCount = 108,
            imageRes = R.drawable.img_pandit_puja,
            sortOrder = 2,
            featured = false,
            active = true
        ),
        SpiritualMantra(
            id = "mnt_ganesh",
            title = "Vakratunda Mahakaya",
            deity = "Lord Ganesha",
            category = "Auspicious Start",
            sanskritText = "वक्रतुण्ड महाकाय\nसूर्यकोटि समप्रभ।\nनिर्विघ्नं कुरु मे देव\nसर्वकार्येषु सर्वदा॥",
            transliteration = "Vakratunda Mahakaya, Suryakoti Samaprabha, Nirvighnam Kuru Me Deva, Sarvakaryeshu Sarvada.",
            meaning = "O Lord Ganesha of curved trunk and mighty form, radiant like ten million suns, please remove all obstacles from my noble endeavours always.",
            benefits = "Removes obstacles before starting any new work, puja, journey, or business.",
            bestTime = "Before Any New Beginning & Wednesday",
            recommendedCount = 21,
            imageRes = R.drawable.img_spiritual_products,
            sortOrder = 3,
            featured = false,
            active = true
        ),
        SpiritualMantra(
            id = "mnt_hanuman",
            title = "Hanuman Mool Mantra",
            deity = "Lord Hanuman",
            category = "Protection",
            sanskritText = "ॐ श्री हनुमते नमः॥\nमनोजवं मारुततुल्यवेगं\nजितेन्द्रियं बुद्धिमतां वरिष्ठम्।",
            transliteration = "Om Shri Hanumate Namah. Manojavam Marutatulyavegam, Jitendriyam Buddhimatam Varishtham.",
            meaning = "Salutations to Lord Hanuman, swift as the mind and wind, master of the senses and foremost among the wise.",
            benefits = "Builds courage, devotion, protection from negativity, and steadfast confidence.",
            bestTime = "Tuesday & Saturday Morning/Evening",
            recommendedCount = 108,
            imageRes = R.drawable.img_spiritual_gifts,
            sortOrder = 4,
            featured = false,
            active = true
        ),
        SpiritualMantra(
            id = "mnt_lakshmi",
            title = "Mahalakshmi Beej Mantra",
            deity = "Maa Lakshmi",
            category = "Prosperity",
            sanskritText = "ॐ श्रीं ह्रीं श्रीं कमले कमलालये\nप्रसीद प्रसीद श्रीं ह्रीं श्रीं\nॐ महालक्ष्म्यै नमः॥",
            transliteration = "Om Shreem Hreem Shreem Kamale Kamalalaye Praseed Praseed, Shreem Hreem Shreem Om Mahalakshmyai Namah.",
            meaning = "O Goddess Mahalakshmi residing in the sacred lotus, shower Your grace, abundance, and auspiciousness upon our home.",
            benefits = "Attracts harmony, prosperity, gratitude, and auspicious abundance.",
            bestTime = "Friday Evening & Diwali Puja",
            recommendedCount = 108,
            imageRes = R.drawable.img_puja_samagri,
            sortOrder = 5,
            featured = false,
            active = true
        ),
        SpiritualMantra(
            id = "mnt_shiva_panchakshari",
            title = "Om Namah Shivaya",
            deity = "Lord Shiva",
            category = "Devotion",
            sanskritText = "ॐ नमः शिवाय॥",
            transliteration = "Om Namah Shivaya.",
            meaning = "I bow with deep reverence to Lord Shiva, the auspicious and supreme inner consciousness.",
            benefits = "Calms the restless mind, deepens meditation, and awakens spiritual devotion.",
            bestTime = "Anytime • Pradosh & Monday",
            recommendedCount = 108,
            imageRes = R.drawable.img_pandit_puja,
            sortOrder = 6,
            featured = false,
            active = true
        ),
        SpiritualMantra(
            id = "mnt_vishnu",
            title = "Vishnu Dwadashakshari Mantra",
            deity = "Lord Vishnu",
            category = "Devotion",
            sanskritText = "ॐ नमो भगवते वासुदेवाय॥",
            transliteration = "Om Namo Bhagavate Vasudevaya.",
            meaning = "I surrender with devotion to Lord Vasudeva, the supreme indwelling preserver of the universe.",
            benefits = "Brings peace of heart, clarity, spiritual elevation, and divine grace.",
            bestTime = "Thursday & Ekadashi",
            recommendedCount = 108,
            imageRes = R.drawable.img_consultancy_astrology,
            sortOrder = 7,
            featured = false,
            active = true
        ),
        SpiritualMantra(
            id = "mnt_shanti",
            title = "Sarve Bhavantu Sukhinah",
            deity = "Universal Peace",
            category = "Peace & Healing",
            sanskritText = "ॐ सर्वे भवन्तु सुखिनः\nसर्वे सन्तु निरामयाः।\nसर्वे भद्राणि पश्यन्तु\nमा कश्चिद्दुःखभाग्भवेत्।\nॐ शान्तिः शान्तिः शान्तिः॥",
            transliteration = "Om Sarve Bhavantu Sukhinah, Sarve Santu Niramayah, Sarve Bhadrani Pashyantu, Ma Kashchid Duhkhabhag Bhavet. Om Shantih Shantih Shantih.",
            meaning = "May all beings be happy, may all be healthy, may all witness auspiciousness, and may none suffer sorrow. Peace, Peace, Peace.",
            benefits = "Cultivates universal compassion, family harmony, and serene evening closure.",
            bestTime = "After Puja & Before Sleep",
            recommendedCount = 11,
            imageRes = R.drawable.img_spiritual_gifts,
            sortOrder = 8,
            featured = false,
            active = true
        )
    )

    val indianStates: List<String> = listOf(
        "Andhra Pradesh", "Assam", "Bihar", "Chhattisgarh", "Delhi", "Goa",
        "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka",
        "Kerala", "Madhya Pradesh", "Maharashtra", "Odisha", "Punjab",
        "Rajasthan", "Tamil Nadu", "Telangana", "Uttar Pradesh",
        "Uttarakhand", "West Bengal"
    )
}
