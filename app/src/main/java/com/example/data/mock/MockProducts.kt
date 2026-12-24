package com.example.data.mock

import com.example.R
import com.example.data.model.MainCategoryType
import com.example.data.model.Product
import com.example.data.model.ProductReview

object MockProducts {

    private fun sampleReviews(itemTitle: String): List<ProductReview> = listOf(
        ProductReview(
            id = "rev_1",
            reviewerName = "Meera Kulkarni",
            city = "Pune",
            rating = 4.9f,
            date = "12 Nov 2026",
            comment = "Beautiful finish and authentic traditional feel. Packaging of $itemTitle was spotless and arrived ahead of schedule."
        ),
        ProductReview(
            id = "rev_2",
            reviewerName = "Rajeshwar Tiwari",
            city = "Lucknow",
            rating = 4.6f,
            date = "04 Nov 2026",
            comment = "Very good quality for daily worship. Matches the photos and specifications cleanly. Worth the price."
        ),
        ProductReview(
            id = "rev_3",
            reviewerName = "Ananya Deshmukh",
            city = "Mumbai",
            rating = 4.8f,
            date = "28 Oct 2026",
            comment = "Ordered for a family puja and everyone admired it. Will definitely order more essentials from The Spiritual Shop."
        )
    )

    val allProducts: List<Product> by lazy {
        UploadedCatalogProducts.all + PartyCatalogProducts.all + legacyProducts
    }

    private val legacyProducts: List<Product> = listOf(
        // ==================== PUJA SAMAGRI (12 products) ====================
        Product(
            id = "prod_01",
            name = "Handcrafted Brass Nakkashi Puja Thali Set (7-Piece)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali",
            brand = "Kashi Crafts",
            price = 1499,
            mrp = 2199,
            rating = 4.8f,
            reviewCount = 342,
            shortDescription = "Pure Moradabad brass 11-inch engraved thali with diya, bell, kalash, kumkum bowls & agarbatti stand.",
            fullDescription = "Elevate your daily aarti and festive worship with this heirloom-grade 7-piece brass puja thali set. Hand-engraved with traditional floral motifs by skilled Moradabad artisans, it brings timeless radiance to your home mandir.",
            specifications = mapOf(
                "Material" to "Pure Solid Brass",
                "Finish" to "Antique Gold Polish",
                "Origin" to "Moradabad, Uttar Pradesh",
                "Weight" to "920 grams",
                "Care" to "Wipe with dry soft cloth; use pitambari occasionally"
            ),
            materialAndDimensions = "Pure Brass • Thali Diameter: 28 cm (11 in) • Total Weight: 920 g",
            benefits = listOf(
                "Complete 7-piece set ready for daily & festive aarti",
                "Heavy-gauge brass resists bending and retains warm luster",
                "Ideal for Diwali, Navratri, Griha Pravesh & gifting"
            ),
            packageContents = listOf(
                "1 Engraved Brass Thali (11 inch)",
                "1 Pedestal Ghee Diya",
                "1 Mini Copper-Lined Kalash",
                "2 Kumkum / Haldi Katoris",
                "1 Brass Temple Bell & 1 Incense Holder"
            ),
            images = listOf(R.drawable.img_puja_samagri, R.drawable.img_kalash_thali, R.drawable.img_brass_diya),
            isBestseller = true,
            reviews = sampleReviews("Brass Puja Thali Set")
        ),
        Product(
            id = "prod_02",
            name = "Pure Copper Tamra Kalash with Sacred Engraved Rim",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Kalash",
            brand = "VedicAura",
            price = 649,
            mrp = 999,
            rating = 4.7f,
            reviewCount = 218,
            shortDescription = "99% pure heavy-gauge copper kalash suitable for Griha Pravesh, Satyanarayan Puja & daily Jal Abhishek.",
            fullDescription = "Traditionally crafted pure copper kalash designed for auspicious Kalash Sthapana. Copper naturally energizes sacred water and enhances positive vibrations during Vedic rituals.",
            specifications = mapOf(
                "Material" to "99% Pure Copper",
                "Capacity" to "650 ml",
                "Height" to "11.5 cm",
                "Weight" to "280 grams"
            ),
            materialAndDimensions = "Pure Copper • 11.5 cm x 10.5 cm • Capacity 650 ml",
            benefits = listOf(
                "Authentic heavy-base stability for coconut & mango leaves",
                "Suitable for Shivling Jal Abhishek and Kalash Sthapana",
                "Lacquered exterior helps resist rapid tarnishing"
            ),
            packageContents = listOf("1 Pure Copper Kalash (650 ml)", "1 Sacred Mauli Thread"),
            images = listOf(R.drawable.img_kalash_thali, R.drawable.img_puja_samagri),
            isBestseller = true,
            reviews = sampleReviews("Copper Tamra Kalash")
        ),
        Product(
            id = "prod_03",
            name = "Akhand Jyoti Brass Ghee Diya with Borosilicate Chimney",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Oil Lamps",
            brand = "Kashi Crafts",
            price = 549,
            mrp = 799,
            rating = 4.9f,
            reviewCount = 415,
            shortDescription = "Wind-protected solid brass Akhand Diya for continuous Navratri & daily lighting.",
            fullDescription = "Designed for steady, smokeless illumination during Navratri, Karthik Maas, and daily Sandhya Vandana. Features a weighted brass pedestal and heat-resistant removable glass shield.",
            specifications = mapOf(
                "Material" to "Solid Brass & Heat-Resistant Glass",
                "Burn Time" to "Up to 14 hours per refill",
                "Height" to "14 cm"
            ),
            materialAndDimensions = "Solid Brass Base • Height: 14 cm • Oil Capacity: 90 ml",
            benefits = listOf(
                "Maintains steady flame even under ceiling fans",
                "Easy wick adjustment knob for clean burning",
                "Includes 20 complimentary hand-rolled cotton wicks"
            ),
            packageContents = listOf("1 Brass Akhand Diya", "1 Glass Cover", "20 Cotton Batti Wicks"),
            images = listOf(R.drawable.img_brass_diya, R.drawable.img_puja_samagri),
            isBestseller = true,
            reviews = sampleReviews("Akhand Jyoti Brass Diya")
        ),
        Product(
            id = "prod_04",
            name = "Mysore Sandalwood & Loban Natural Incense Sticks (120 Sticks)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Incense Sticks & Dhoop",
            brand = "DevDarshan",
            price = 329,
            mrp = 450,
            rating = 4.6f,
            reviewCount = 189,
            shortDescription = "Charcoal-free hand-rolled temple incense blended with pure sandalwood oil & natural resins.",
            fullDescription = "Hand-rolled using sacred temple flowers, pure sandalwood powder, and resinous loban. Creates a serene, lingering sanctuary fragrance with minimal smoke for meditation and daily puja.",
            specifications = mapOf(
                "Count" to "120 Sticks (3 packs x 40)",
                "Burn Time" to "45 mins per stick",
                "Ingredients" to "Charcoal-Free Herbal Blend"
            ),
            materialAndDimensions = "9-inch Bamboo Core • 120 Hand-Rolled Sticks",
            benefits = listOf(
                "100% charcoal-free and gentle on eyes & breathing",
                "Calming sandalwood aroma ideal for dhyana & evening aarti",
                "Includes handcrafted ceramic incense holder"
            ),
            packageContents = listOf("3 Boxes of Sandalwood-Loban Agarbatti", "1 Ceramic Stand"),
            images = listOf(R.drawable.img_bell_incense, R.drawable.img_puja_samagri),
            isNewArrival = true,
            reviews = sampleReviews("Sandalwood & Loban Incense")
        ),
        Product(
            id = "prod_05",
            name = "Pure Bhimseni Camphor Crystals (250g Airtight Jar)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Camphor",
            brand = "VedicAura",
            price = 399,
            mrp = 549,
            rating = 4.8f,
            reviewCount = 524,
            shortDescription = "100% pine-derived pure Bhimseni kapoor that burns cleanly with zero soot residue.",
            fullDescription = "Extracted from natural pine resin without synthetic fillers, our Bhimseni camphor evaporates cleanly during aarti, purifying indoor air and uplifting spiritual focus.",
            specifications = mapOf(
                "Net Weight" to "250 grams",
                "Purity" to "100% Natural Pine-Derived",
                "Residue" to "Zero Black Soot"
            ),
            materialAndDimensions = "Crystalline Natural Camphor • 250g Amber Glass Jar",
            benefits = listOf(
                "Burns brightly with crisp invigorating aroma",
                "No wax or chemical paraffin adulteration",
                "Safe for electric diffusers and traditional brass camphor lamps"
            ),
            packageContents = listOf("1 Airtight Jar of 250g Bhimseni Camphor"),
            images = listOf(R.drawable.img_puja_samagri, R.drawable.img_brass_diya),
            isBestseller = true,
            reviews = sampleReviews("Bhimseni Camphor")
        ),
        Product(
            id = "prod_06",
            name = "Garuda Crown Brass Temple Ghanti (Puja Bell)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Bell & Conch",
            brand = "Kashi Crafts",
            price = 749,
            mrp = 1099,
            rating = 4.8f,
            reviewCount = 164,
            shortDescription = "Resonant high-clarity brass Garuda puja bell tuned for auspicious echoing chime.",
            fullDescription = "Cast in heavy bronze-brass alloy following traditional temple bell acoustics, this Garuda-topped ghanti produces a sustained harmonic tone that clears stagnant energy before worship.",
            specifications = mapOf(
                "Material" to "Heavy Bell-Metal Brass",
                "Height" to "16.5 cm",
                "Weight" to "360 grams"
            ),
            materialAndDimensions = "Cast Bell Brass • Height: 16.5 cm • Diameter: 7.5 cm",
            benefits = listOf(
                "Long-lasting resonant acoustic echo",
                "Detailed Garuda motif sculpted on handle",
                "Balanced ergonomic grip for comfortable aarti ringing"
            ),
            packageContents = listOf("1 Garuda Brass Puja Bell", "1 Protective Velvet Pouch"),
            images = listOf(R.drawable.img_bell_incense, R.drawable.img_kalash_thali),
            reviews = sampleReviews("Garuda Brass Temple Bell")
        ),
        Product(
            id = "prod_07",
            name = "Complete Vedic Havan Samagri Blend (36 Sacred Herbs, 1 kg)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Havan Samagri",
            brand = "DevDarshan",
            price = 449,
            mrp = 620,
            rating = 4.7f,
            reviewCount = 278,
            shortDescription = "Authentic 36-herb Vedic yagya mix with guggal, jatamansi, nagarmotha, sandalwood & black til.",
            fullDescription = "Prepared in small batches using sun-dried medicinal herbs, aromatic roots, dry fruits, and pure desi ghee binder as prescribed in traditional Grihya Sutras for home havans.",
            specifications = mapOf(
                "Weight" to "1 kg (2 x 500g resealable packs)",
                "Ingredients" to "36 Authentic Vedic Herbs",
                "Shelf Life" to "18 Months"
            ),
            materialAndDimensions = "Dry Herbal Havan Blend • Net Weight: 1000 g",
            benefits = listOf(
                "Ready to use directly with mango wood & cow ghee",
                "Fragrant herbal smoke refreshes home atmosphere",
                "Suitable for Griha Pravesh, Navgraha & Gayatri Havan"
            ),
            packageContents = listOf("2 x 500g Vedic Havan Samagri Packs", "1 Wooden Offering Spoon"),
            images = listOf(R.drawable.img_havan_ceremony, R.drawable.img_puja_samagri),
            reviews = sampleReviews("Vedic Havan Samagri")
        ),
        Product(
            id = "prod_08",
            name = "Stepped Copper Hawan Kund with Brass Handles (10 inch)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Hawan Kund",
            brand = "Kashi Crafts",
            price = 1899,
            mrp = 2699,
            rating = 4.8f,
            reviewCount = 132,
            shortDescription = "Traditional 3-tier inverted pyramid copper havan kund for home yagya & daily agnihotra.",
            fullDescription = "Engineered with authentic three-step Vedic proportions for optimal airflow and flame focus. Built from thick-gauge copper sheets with riveted side handles for easy placement.",
            specifications = mapOf(
                "Material" to "Thick-Gauge Pure Copper",
                "Dimensions" to "10 x 10 x 5.5 inches",
                "Weight" to "1.15 kg"
            ),
            materialAndDimensions = "Pure Copper • 25.4 cm Square • Depth: 14 cm",
            benefits = listOf(
                "Ideal size for apartments and home courtyard havans",
                "Pyramid geometry supports complete combustion",
                "Easy to clean and reuse across years of rituals"
            ),
            packageContents = listOf("1 Stepped Copper Hawan Kund", "1 Copper Aachmani & Spoon"),
            images = listOf(R.drawable.img_havan_ceremony, R.drawable.img_kalash_thali),
            reviews = sampleReviews("Copper Hawan Kund")
        ),
        Product(
            id = "prod_09",
            name = "Daily Nitya Puja Essentials Box (15-Item Starter Kit)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Daily Puja Essentials",
            brand = "ShubhArpan",
            price = 699,
            mrp = 999,
            rating = 4.7f,
            reviewCount = 310,
            shortDescription = "Curated monthly refill box with roli, chandan, akshat, cotton wicks, dhoop, camphor & janeu.",
            fullDescription = "Never run short of essential puja items during morning worship. This neatly packed monthly box contains 15 hygienically sealed daily essentials sourced from traditional Indian centers.",
            specifications = mapOf(
                "Items Included" to "15 Core Daily Essentials",
                "Packaging" to "Moisture-Proof Rigid Keepsake Box",
                "Ideal For" to "Home Mandir Monthly Refill"
            ),
            materialAndDimensions = "15 Sealed Packs • Box Size: 24 x 18 x 9 cm",
            benefits = listOf(
                "Saves trips to multiple local shops",
                "Pure saffron chandan, unbleached cotton wicks & natural roli",
                "Great starter kit for newly shifted homes"
            ),
            packageContents = listOf(
                "Roli, Haldi, Ashtagandha Chandan, Sindoor",
                "Bhimseni Kapoor, Sandal Agarbatti, Guggal Dhoop Cones",
                "Cotton Wicks (Round & Long), Mauli, Janeu, Gangajal (100ml)"
            ),
            images = listOf(R.drawable.img_puja_samagri, R.drawable.img_gift_box),
            isBestseller = true,
            reviews = sampleReviews("Daily Puja Essentials Box")
        ),
        Product(
            id = "prod_10",
            name = "Shubh Festival Complete Puja Kit (Diwali & Navratri Edition)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Festival Puja Kits",
            brand = "ShubhArpan",
            price = 1299,
            mrp = 1850,
            rating = 4.9f,
            reviewCount = 267,
            shortDescription = "28-item priest-approved festival puja kit with printed Hindi-English vidhi booklet.",
            fullDescription = "Curated in consultation with senior Varanasi Acharyas, this comprehensive 28-item kit includes every traditional ingredient needed for Lakshmi-Ganesh, Durga, and Satyanarayan pujas.",
            specifications = mapOf(
                "Items Included" to "28 Complete Samagri Items",
                "Guide Included" to "Bilingual Puja Vidhi Booklet",
                "Total Weight" to "1.4 kg"
            ),
            materialAndDimensions = "28-Item Boxed Kit • 30 x 24 x 10 cm",
            benefits = listOf(
                "Verified by Vedic scholars so nothing is missed",
                "Step-by-step Hindi & English mantra guide included",
                "Cleanly labeled pouches for effortless setup"
            ),
            packageContents = listOf(
                "28 Traditional Puja Samagri Pouches",
                "Red Velvet Aasan Cloth",
                "Lakshmi-Ganesh Brass Coin & Vidhi Booklet"
            ),
            images = listOf(R.drawable.img_kalash_thali, R.drawable.img_puja_samagri, R.drawable.img_gift_box),
            isNewArrival = true,
            reviews = sampleReviews("Festival Complete Puja Kit")
        ),
        Product(
            id = "prod_11",
            name = "Teakwood & Brass Mandir Chowki Singhasan (12 x 8 inch)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Mandir Accessories",
            brand = "Kashi Crafts",
            price = 1199,
            mrp = 1699,
            rating = 4.6f,
            reviewCount = 118,
            shortDescription = "Seasoned Sheesham wood puja bajot accented with embossed golden brass corner filigree.",
            fullDescription = "Give your deities an elevated, dignified seat with this handcrafted wooden chowki featuring protective brass embossing and smooth rounded feet.",
            specifications = mapOf(
                "Material" to "Seasoned Teak/Sheesham Wood & Brass Sheet",
                "Size" to "12 x 8 x 4 inches",
                "Load Capacity" to "Up to 15 kg"
            ),
            materialAndDimensions = "Wood & Embossed Brass • 30 x 20 x 10 cm",
            benefits = listOf(
                "Sturdy platform for brass idols & kalash sthapana",
                "Rich warm wood finish complements ivory home interiors",
                "Scratch-free felt pads beneath legs"
            ),
            packageContents = listOf("1 Teakwood & Brass Puja Chowki", "1 Velvet Red Runner Cloth"),
            images = listOf(R.drawable.img_ganesha_idol, R.drawable.img_puja_samagri),
            reviews = sampleReviews("Mandir Chowki Singhasan")
        ),
        Product(
            id = "prod_12",
            name = "Original Tulsi & Rudraksha Japa Mala Bag (Gomukhi + 108 Beads)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Mala & Rudraksha",
            brand = "RudraVeda",
            price = 499,
            mrp = 749,
            rating = 4.8f,
            reviewCount = 246,
            shortDescription = "Hand-knotted 108+1 Vrindavan Tulsi japa mala paired with pure saffron cotton Gomukhi bag.",
            fullDescription = "Ideal for daily Gayatri, Vishnu, and Ram naam japa. Each bead is smoothly polished for comfortable counting and accompanied by a breathable saffron cotton japa jholi.",
            specifications = mapOf(
                "Beads" to "108 + 1 Meru Bead (7 mm)",
                "Material" to "Sacred Vrindavan Tulsi Wood",
                "Bag" to "100% Cotton Saffron Gomukhi"
            ),
            materialAndDimensions = "7mm Beads • Length: 42 cm • Cotton Bag Included",
            benefits = listOf(
                "Traditionally hand-knotted between beads for durability",
                "Keeps mala clean and sacred during meditation",
                "Lightweight for daily chanting and travel"
            ),
            packageContents = listOf("1 108-Bead Tulsi Mala", "1 Saffron Cotton Gomukhi Bag"),
            images = listOf(R.drawable.img_rudraksha_mala, R.drawable.img_spiritual_products),
            reviews = sampleReviews("Tulsi Japa Mala & Gomukhi")
        ),

        // ==================== SPIRITUAL PRODUCTS (12 products) ====================
        Product(
            id = "prod_13",
            name = "Certified Nepali 5 Mukhi Rudraksha Mala (108+1 Beads, 8mm)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Rudraksha",
            brand = "RudraVeda",
            price = 1599,
            mrp = 2499,
            rating = 4.9f,
            reviewCount = 482,
            shortDescription = "Authentic lab-certified 5 Mukhi Nepali Rudraksha mala with silk tassel and brass spacers.",
            fullDescription = "Blessed with natural five-faced grooves, this authentic Nepali Rudraksha mala promotes mental tranquility, spiritual grounding, and focused mantra recitation. Hand-strung with silk thread and brass caps.",
            specifications = mapOf(
                "Origin" to "Nepal Himalayan Region",
                "Bead Size" to "8 mm Natural Unpolished",
                "Count" to "108 + 1 Guru Bead",
                "Certification" to "Authenticity Card Included"
            ),
            materialAndDimensions = "Natural Elaeocarpus Ganitrus Seeds • 8mm • Length: 88 cm",
            benefits = listOf(
                "Supports calm focus during meditation and prayer",
                "Traditional 5 Mukhi energy suitable for everyone",
                "Presented in a cushioned wooden keepsake box"
            ),
            packageContents = listOf("1 Certified 5 Mukhi Rudraksha Mala", "1 Authenticity Certificate", "1 Storage Box"),
            images = listOf(R.drawable.img_rudraksha_mala, R.drawable.img_spiritual_products),
            isBestseller = true,
            reviews = sampleReviews("Nepali 5 Mukhi Rudraksha Mala")
        ),
        Product(
            id = "prod_14",
            name = "Natural Amethyst Healing Crystal Bracelet (8mm AAA Grade)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Crystal Bracelets",
            brand = "Swastik Luxe",
            price = 899,
            mrp = 1399,
            rating = 4.8f,
            reviewCount = 319,
            shortDescription = "Deep violet natural amethyst stretch bracelet accented with a 18k gold-plated brass spacer.",
            fullDescription = "Crafted from hand-selected AAA natural amethyst stones known for serene intuition, restful sleep, and emotional clarity. Strung on high-tensile double elastic for everyday wear.",
            specifications = mapOf(
                "Gemstone" to "100% Natural Amethyst",
                "Bead Size" to "8 mm Smooth Polished",
                "Fit" to "Stretch Free-Size (6.5–7.5 inch wrist)"
            ),
            materialAndDimensions = "Natural Amethyst • 23 Beads (8 mm) • Gold-Plated Accent",
            benefits = listOf(
                "Promotes calm mindfulness and stress relief",
                "Minimalist luxury look pairs with ethnic & modern attire",
                "Pre-cleansed with sage & singing bowl vibrations"
            ),
            packageContents = listOf("1 Amethyst Bracelet", "1 Velvet Pouch", "1 Crystal Care Guide"),
            images = listOf(R.drawable.img_yantra_crystal, R.drawable.img_spiritual_products),
            isBestseller = true,
            reviews = sampleReviews("Amethyst Crystal Bracelet")
        ),
        Product(
            id = "prod_15",
            name = "7 Chakra Natural Gemstone Energy Bracelet",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Gemstone Bracelets",
            brand = "Swastik Luxe",
            price = 799,
            mrp = 1249,
            rating = 4.7f,
            reviewCount = 264,
            shortDescription = "Balanced alignment bracelet featuring Red Jasper, Carnelian, Citrine, Aventurine, Lapis & Amethyst.",
            fullDescription = "Unites seven authentic natural semi-precious gemstones corresponding to the seven subtle chakras, separated by matte lava grounding stones.",
            specifications = mapOf(
                "Stones" to "7 Natural Semi-Precious Gemstones",
                "Bead Diameter" to "8 mm",
                "Cord" to "Reinforced Stretch Elastic"
            ),
            materialAndDimensions = "Natural Gemstones & Lava Beads • Free Size",
            benefits = listOf(
                "Encourages holistic harmony across mind and energy centers",
                "Natural cool stone touch with rich earthy colors",
                "Unisex design suitable for daily wear & yoga"
            ),
            packageContents = listOf("1 Seven Chakra Bracelet", "1 Chakra Meaning Card", "1 Drawstring Pouch"),
            images = listOf(R.drawable.img_yantra_crystal, R.drawable.img_spiritual_products),
            isNewArrival = true,
            reviews = sampleReviews("7 Chakra Gemstone Bracelet")
        ),
        Product(
            id = "prod_16",
            name = "Engraved Pure Copper Shri Yantra Plate (6 x 6 inch)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Yantras",
            brand = "VedicAura",
            price = 1199,
            mrp = 1799,
            rating = 4.9f,
            reviewCount = 295,
            shortDescription = "Precision geometric sacred Shri Yantra etched on heavy solid copper for prosperity & harmony.",
            fullDescription = "Featuring mathematically precise nine interlocking triangles surrounding the sacred Bindu, this solid copper Shri Yantra is crafted for home altars, office desks, and Vastu placement.",
            specifications = mapOf(
                "Material" to "Heavy Solid Copper (1.5 mm thick)",
                "Size" to "6 x 6 inches (15 x 15 cm)",
                "Finish" to "Precision Deep Etching with Protective Coat"
            ),
            materialAndDimensions = "Pure Solid Copper • 15 x 15 cm • Weight: 290 g",
            benefits = listOf(
                "Sacred geometry traditionally associated with abundance & clarity",
                "Can be placed in North-East mandir or cash vault",
                "Includes placement & daily mantra invocation card"
            ),
            packageContents = listOf("1 Copper Shri Yantra (6x6 in)", "1 Wooden Display Easel", "1 Placement Guide"),
            images = listOf(R.drawable.img_yantra_crystal, R.drawable.img_spiritual_products),
            isBestseller = true,
            reviews = sampleReviews("Copper Shri Yantra")
        ),
        Product(
            id = "prod_17",
            name = "Clear Quartz Sphatik Vastu Pyramid (3 inch)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Pyramid Products",
            brand = "Swastik Luxe",
            price = 1349,
            mrp = 1999,
            rating = 4.7f,
            reviewCount = 152,
            shortDescription = "Faceted natural crystal quartz pyramid for workspace clarity, meditation & Vastu balancing.",
            fullDescription = "Precision-cut from natural clear quartz crystal (Sphatik), this radiant pyramid amplifies positive intentions and harmonizes directional energies in homes and study spaces.",
            specifications = mapOf(
                "Material" to "Natural Clear Quartz (Sphatik)",
                "Base" to "3 x 3 inches",
                "Weight" to "310 grams"
            ),
            materialAndDimensions = "Natural Quartz Crystal • 7.5 cm Base • 6.5 cm Height",
            benefits = listOf(
                "Enhances focus on work desks and meditation altars",
                "Classic Vastu remedy for Northeast energy balancing",
                "Sparkling clarity doubles as refined spiritual decor"
            ),
            packageContents = listOf("1 Clear Quartz Pyramid", "1 Cushioned Gift Box"),
            images = listOf(R.drawable.img_vastu_pyramid, R.drawable.img_consultancy_astrology),
            reviews = sampleReviews("Clear Quartz Vastu Pyramid")
        ),
        Product(
            id = "prod_18",
            name = "Brass Vastu Directional Compass & Energy Strip Kit",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Vastu Products",
            brand = "VedicAura",
            price = 1699,
            mrp = 2399,
            rating = 4.6f,
            reviewCount = 98,
            shortDescription = "Antique-finish brass directional compass paired with copper Vastu balancing strips.",
            fullDescription = "Designed for homeowners and Vastu enthusiasts to accurately verify room orientations and apply traditional non-structural copper remedies.",
            specifications = mapOf(
                "Compass" to "Solid Brass with 8-Direction Vastu Dial",
                "Strips" to "9 Pure Copper Energy Strips",
                "Case" to "Polished Rosewood Box"
            ),
            materialAndDimensions = "Solid Brass & Copper • Compass Diameter: 7.5 cm",
            benefits = listOf(
                "Accurate magnetic dial marked with Vastu zones",
                "Non-invasive copper strips for doorways & corners",
                "Includes illustrated directional reference guide"
            ),
            packageContents = listOf("1 Brass Vastu Compass", "9 Copper Vastu Strips", "1 Vastu Quick Booklet"),
            images = listOf(R.drawable.img_consultancy_astrology, R.drawable.img_vastu_pyramid),
            reviews = sampleReviews("Vastu Compass Kit")
        ),
        Product(
            id = "prod_19",
            name = "Antique Brass Seated Lord Ganesha Idol (6.5 inch)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Spiritual Idols",
            brand = "Kashi Crafts",
            price = 2299,
            mrp = 3299,
            rating = 4.9f,
            reviewCount = 412,
            shortDescription = "Lost-wax cast solid brass Riddhi-Siddhi Vinayak murti with intricate antique temple detailing.",
            fullDescription = "Sculpted using traditional Madhuchista Vidhana (lost-wax casting), this serene Lord Ganesha murti radiates grace and auspiciousness. Perfect centerpiece for your mandir, living room console, or housewarming gift.",
            specifications = mapOf(
                "Material" to "Solid Antique-Finish Brass",
                "Height" to "6.5 inches (16.5 cm)",
                "Weight" to "1.45 kg",
                "Craft" to "Hand-Cast & Hand-Chiseled"
            ),
            materialAndDimensions = "Solid Brass • 16.5 x 11 x 9 cm • Weight: 1.45 kg",
            benefits = listOf(
                "Extraordinary facial clarity and crisp mudra detailing",
                "Heavy solid casting built to last generations",
                "Arrives in foam-fitted luxury presentation box"
            ),
            packageContents = listOf("1 Antique Brass Lord Ganesha Idol", "1 Care & Placement Card"),
            images = listOf(R.drawable.img_ganesha_idol, R.drawable.img_spiritual_products),
            isBestseller = true,
            reviews = sampleReviews("Brass Lord Ganesha Idol")
        ),
        Product(
            id = "prod_20",
            name = "Gold-Foiled Sacred Sri Yantra & Om Framed Canvas Art",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Religious Paintings",
            brand = "Swastik Luxe",
            price = 1799,
            mrp = 2599,
            rating = 4.8f,
            reviewCount = 136,
            shortDescription = "Museum-grade textured canvas featuring gold-leaf inspired mandala & Om in walnut wood frame.",
            fullDescription = "Bring contemplative serenity to your meditation corner or foyer with this refined spiritual artwork finished in warm ivory, deep maroon, and matte gold accents.",
            specifications = mapOf(
                "Frame" to "Solid Matte Walnut Frame",
                "Dimensions" to "16 x 20 inches",
                "Mount" to "Ready-to-Hang Back Hooks"
            ),
            materialAndDimensions = "Archival Cotton Canvas & Wood Frame • 40 x 50 cm",
            benefits = listOf(
                "Minimalist modern aesthetic suits contemporary Indian homes",
                "Fade-resistant archival inks with anti-glare finish",
                "Protective corner-guarded Pan India delivery"
            ),
            packageContents = listOf("1 Framed Spiritual Canvas Painting", "1 Wall Mounting Kit"),
            images = listOf(R.drawable.img_consultancy_astrology, R.drawable.img_yantra_crystal),
            isNewArrival = true,
            reviews = sampleReviews("Sacred Framed Spiritual Art")
        ),
        Product(
            id = "prod_21",
            name = "Shrimad Bhagavad Gita Hardbound Heritage Edition (Hindi & English)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Holy Books",
            brand = "DevDarshan",
            price = 649,
            mrp = 899,
            rating = 4.9f,
            reviewCount = 538,
            shortDescription = "Gold-embossed velvet-touch hardcover with Sanskrit shlokas, Devanagari Hindi & English commentary.",
            fullDescription = "A collector's edition of the timeless Shrimad Bhagavad Gita featuring crystal-clear Devanagari typography, word-for-word translation, and silk ribbon bookmark on cream acid-free pages.",
            specifications = mapOf(
                "Languages" to "Sanskrit, Hindi & English",
                "Binding" to "Gold-Stamped Hardcover",
                "Pages" to "680 Cream Acid-Free Pages"
            ),
            materialAndDimensions = "Hardbound • 22 x 15 x 4 cm • Weight: 780 g",
            benefits = listOf(
                "Large comfortable Devanagari font for effortless daily path",
                "Includes Aarti Sangrah & Gita Mahatmya appendix",
                "Meaningful keepsake gift for elders and newlyweds"
            ),
            packageContents = listOf("1 Hardbound Shrimad Bhagavad Gita", "1 Satin Storage Sleeve"),
            images = listOf(R.drawable.img_kundli_chart, R.drawable.img_consultancy_astrology),
            isBestseller = true,
            reviews = sampleReviews("Bhagavad Gita Heritage Edition")
        ),
        Product(
            id = "prod_22",
            name = "Tibetan Hand-Hammered Brass Singing Bowl & Cushion Set",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Mantra Accessories",
            brand = "RudraVeda",
            price = 1999,
            mrp = 2899,
            rating = 4.8f,
            reviewCount = 175,
            shortDescription = "Rich harmonic seven-metal meditation bowl with suede-wrapped wooden striker & silk pillow.",
            fullDescription = "Hand-hammered by Himalayan metal artisans to produce deeply calming overtones ideal for Om chanting, breathwork, sound healing, and closing daily prayer.",
            specifications = mapOf(
                "Material" to "Hand-Hammered Bell Bronze",
                "Diameter" to "5 inches (12.7 cm)",
                "Weight" to "640 grams"
            ),
            materialAndDimensions = "Bell Bronze Alloy • 12.7 cm Diameter • Wooden Mallet Included",
            benefits = listOf(
                "Sustained pure tone deepens meditation rapidly",
                "Compact size sits gracefully on mandir or bedside shelf",
                "Includes brocade ring cushion for clean resonance"
            ),
            packageContents = listOf("1 Singing Bowl", "1 Wooden Striker", "1 Brocade Ring Cushion"),
            images = listOf(R.drawable.img_brass_diya, R.drawable.img_bell_incense),
            reviews = sampleReviews("Hand-Hammered Singing Bowl")
        ),
        Product(
            id = "prod_23",
            name = "7 Mukhi Mahalakshmi Rudraksha Silver-Capped Pendant",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Rudraksha",
            brand = "RudraVeda",
            price = 1849,
            mrp = 2699,
            rating = 4.8f,
            reviewCount = 194,
            shortDescription = "Lab-tested Nepali 7 Mukhi Rudraksha mounted in 925 sterling silver with red silk cord.",
            fullDescription = "Revered as a symbol of Goddess Mahalakshmi and prosperity, this genuine 7 Mukhi Rudraksha bead is delicately capped in sterling silver for comfortable daily wear.",
            specifications = mapOf(
                "Bead" to "Authentic Nepali 7 Mukhi Rudraksha",
                "Setting" to "925 Sterling Silver Caps",
                "Cord" to "Adjustable Red Silk Thread"
            ),
            materialAndDimensions = "Natural Rudraksha & 925 Silver • Bead: 18 mm",
            benefits = listOf(
                "Traditionally worn for career stability & financial grace",
                "Skin-friendly sterling silver craftsmanship",
                "Delivered with energization guide & authenticity certificate"
            ),
            packageContents = listOf("1 7 Mukhi Rudraksha Pendant", "1 Silk Cord", "1 Authenticity Card"),
            images = listOf(R.drawable.img_rudraksha_mala, R.drawable.img_spiritual_products),
            isNewArrival = true,
            reviews = sampleReviews("7 Mukhi Rudraksha Pendant")
        ),
        Product(
            id = "prod_24",
            name = "Brass Lakshmi-Ganesh Pair Murti for Diwali & Mandir",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Spiritual Idols",
            brand = "Kashi Crafts",
            price = 2899,
            mrp = 4199,
            rating = 4.9f,
            reviewCount = 263,
            shortDescription = "Matched pair of antique solid brass Goddess Lakshmi & Lord Ganesha idols (5.5 inches each).",
            fullDescription = "Invoke wisdom and abundance together with this balanced pair of finely chiseled brass murtis seated on blooming lotus pedestals.",
            specifications = mapOf(
                "Material" to "Solid Antique Brass",
                "Height" to "5.5 inches each",
                "Combined Weight" to "2.1 kg"
            ),
            materialAndDimensions = "Solid Brass Pair • Height: 14 cm each • Total: 2.1 kg",
            benefits = listOf(
                "Matched lotus pedestal design for symmetric altar styling",
                "Ideal centerpiece for Diwali Puja & business inauguration",
                "Hand-finished golden highlights with protective matte coat"
            ),
            packageContents = listOf("1 Brass Lord Ganesha Idol", "1 Brass Goddess Lakshmi Idol", "1 Gift Box"),
            images = listOf(R.drawable.img_ganesha_idol, R.drawable.img_spiritual_gifts),
            reviews = sampleReviews("Brass Lakshmi-Ganesh Pair")
        ),

        // ==================== SPIRITUAL GIFTS (6 products) ====================
        Product(
            id = "prod_25",
            name = "Royal Velvet Spiritual Gift Hamper (Diya, Mala & Dhoop Box)",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Religious Gift Hampers",
            brand = "ShubhArpan",
            price = 2499,
            mrp = 3499,
            rating = 4.9f,
            reviewCount = 374,
            shortDescription = "Deep maroon velvet keepsake hamper with twin brass diyas, Rudraksha mala, incense cones & brass holder.",
            fullDescription = "Our signature luxury gifting box crafted in plush royal maroon velvet with gold satin lining. Thoughtfully curated to convey auspicious blessings during festivals, weddings, and milestone celebrations.",
            specifications = mapOf(
                "Box" to "Handcrafted Maroon Velvet with Gold Ribbon",
                "Contents" to "Twin Brass Diyas, Rudraksha Mala, Dhoop Bowl & Holder",
                "Dimensions" to "28 x 22 x 9 cm"
            ),
            materialAndDimensions = "Velvet & Gold Satin Hamper • 5 Handcrafted Spiritual Pieces",
            benefits = listOf(
                "Ready-to-gift luxury presentation—no extra wrapping needed",
                "Includes blank gold-foiled blessing card for your personal note",
                "Reusable velvet keepsake box for storing puja items"
            ),
            packageContents = listOf(
                "2 Carved Brass Oil Lamps",
                "1 108-Bead Rudraksha Mala",
                "1 Ceramic Dhoop Cone Jar with 24 Cones",
                "1 Brass Cone Holder & Gold Greeting Card"
            ),
            images = listOf(R.drawable.img_spiritual_gifts, R.drawable.img_gift_box),
            isBestseller = true,
            reviews = sampleReviews("Royal Velvet Spiritual Gift Hamper")
        ),
        Product(
            id = "prod_26",
            name = "Shubh Deepavali Festive Brass Diya & Aroma Gift Box",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Festival Gifts",
            brand = "ShubhArpan",
            price = 1399,
            mrp = 1999,
            rating = 4.8f,
            reviewCount = 229,
            shortDescription = "Festive gold-foiled gift box with 4 lotus brass diyas, saffron dhoop cones & copper camphor spoon.",
            fullDescription = "Celebrate Diwali, Dhanteras, and auspicious occasions with warm golden light and pure temple aromatics presented in a regal cream-and-gold gift box.",
            specifications = mapOf(
                "Pieces" to "4 Lotus Brass Diyas + 30 Saffron Dhoop Cones + Holder",
                "Packaging" to "Magnetic Closure Cream & Gold Box",
                "Weight" to "740 grams"
            ),
            materialAndDimensions = "Solid Brass Diyas • Gift Box: 25 x 20 x 7 cm",
            benefits = listOf(
                "Timeless festive appeal loved by families across India",
                "Heavy-base lotus diyas shine brightly on rangolis",
                "Clean protective transit packaging for direct Pan India gifting"
            ),
            packageContents = listOf("4 Brass Lotus Diyas", "30 Saffron Dhoop Cones", "1 Brass Holder", "1 Festive Greeting Card"),
            images = listOf(R.drawable.img_gift_box, R.drawable.img_brass_diya),
            isNewArrival = true,
            reviews = sampleReviews("Deepavali Brass Diya Gift Box")
        ),
        Product(
            id = "prod_27",
            name = "Executive Corporate Spiritual Desk Blessing Hamper",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Corporate Spiritual Gifts",
            brand = "Swastik Luxe",
            price = 1899,
            mrp = 2699,
            rating = 4.7f,
            reviewCount = 148,
            shortDescription = "Refined corporate gift featuring mini brass Ganesha, clear quartz crystal pyramid & sandalwood incense.",
            fullDescription = "Designed for discerning corporate gifting, client appreciation, and leadership milestones. Minimalist aesthetic blends effortlessly into executive desks and modern cabins.",
            specifications = mapOf(
                "Items" to "Mini Brass Ganesha, Quartz Pyramid, Incense Tube & Holder",
                "Box" to "Matte Ivory & Gold Magnetic Gift Box",
                "Ideal For" to "Corporate Diwali, Office Openings & Client Gifting"
            ),
            materialAndDimensions = "Curated Desk Ensemble • Box: 26 x 19 x 8 cm",
            benefits = listOf(
                "Sophisticated non-cluttered design suitable for any office",
                "Symbolizes wisdom, clarity & prosperous beginnings",
                "Bulk customization available on request (Phase 2)"
            ),
            packageContents = listOf("1 Mini Brass Ganesha (3.5 in)", "1 Quartz Pyramid", "1 Sandalwood Incense Set", "1 Brass Holder"),
            images = listOf(R.drawable.img_spiritual_products, R.drawable.img_spiritual_gifts),
            reviews = sampleReviews("Corporate Spiritual Desk Hamper")
        ),
        Product(
            id = "prod_28",
            name = "Personalized Name-Engraved Brass Puja Thali Gift Box",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Personalized Spiritual Gifts",
            brand = "Kashi Crafts",
            price = 2199,
            mrp = 2999,
            rating = 4.9f,
            reviewCount = 165,
            shortDescription = "Bespoke velvet-lined brass puja thali set with custom family name card & blessing inscription.",
            fullDescription = "Make anniversaries, weddings, and milestone birthdays deeply memorable with an heirloom brass puja thali paired with personalized gold-foil family blessing calligraphy.",
            specifications = mapOf(
                "Personalization" to "Custom Family Name Card Included",
                "Thali Size" to "10 inch Pure Brass",
                "Box" to "Velvet-Lined Display Case"
            ),
            materialAndDimensions = "Solid Brass & Velvet Presentation Case • 28 x 28 x 7 cm",
            benefits = listOf(
                "Thoughtful personalized touch for loved ones",
                "Includes 5 matching brass aarti accessories",
                "Keepsake display case protects brass luster"
            ),
            packageContents = listOf("1 Brass Thali", "1 Diya", "1 Kalash", "2 Roli Bowls", "1 Personalized Blessing Card"),
            images = listOf(R.drawable.img_puja_samagri, R.drawable.img_spiritual_gifts),
            reviews = sampleReviews("Personalized Brass Puja Thali Gift")
        ),
        Product(
            id = "prod_29",
            name = "Auspicious Griha Pravesh Housewarming Puja Gift Trunk",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Wedding & Housewarming Gifts",
            brand = "ShubhArpan",
            price = 2799,
            mrp = 3899,
            rating = 4.9f,
            reviewCount = 214,
            shortDescription = "Complete new-home blessing trunk with brass Ganesha, copper kalash, toran charm & camphor jar.",
            fullDescription = "Celebrate a loved one's new home or wedding with blessings of peace and prosperity. Curated with timeless brass and copper essentials every Indian home treasures.",
            specifications = mapOf(
                "Contents" to "Brass Ganesha, Copper Kalash, Brass Diya, Bhimseni Kapoor & Toran",
                "Packaging" to "Handcrafted Maroon & Gold Keepsake Trunk",
                "Weight" to "1.65 kg"
            ),
            materialAndDimensions = "5-Piece Housewarming Trunk • 32 x 24 x 12 cm",
            benefits = listOf(
                "All-in-one auspicious housewarming & wedding gift",
                "High-utility heirloom brass & copper pieces",
                "Includes traditional Griha Pravesh Shloka card"
            ),
            packageContents = listOf("1 Brass Ganesha", "1 Copper Kalash", "1 Brass Diya", "1 Camphor Jar", "1 Blessing Card"),
            images = listOf(R.drawable.img_gift_box, R.drawable.img_ganesha_idol, R.drawable.img_kalash_thali),
            isBestseller = true,
            reviews = sampleReviews("Griha Pravesh Gift Trunk")
        ),
        Product(
            id = "prod_30",
            name = "Satvik Morning Aarti & Meditation Gift Box",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Puja Gift Boxes",
            brand = "DevDarshan",
            price = 1149,
            mrp = 1599,
            rating = 4.7f,
            reviewCount = 143,
            shortDescription = "Serene gift box with brass bell, sandalwood incense, Tulsi mala, brass diya & organic dhoop.",
            fullDescription = "Thoughtfully assembled for parents, grandparents, and wellness seekers who cherish peaceful morning prayers and evening aarti rituals.",
            specifications = mapOf(
                "Contents" to "Brass Bell, Brass Diya, Tulsi Mala, Sandal Agarbatti & Dhoop",
                "Packaging" to "Eco-Luxe Ivory Textured Box",
                "Weight" to "680 grams"
            ),
            materialAndDimensions = "5-Piece Morning Ritual Box • 24 x 19 x 8 cm",
            benefits = listOf(
                "Curated for tranquil daily spiritual routines",
                "100% natural charcoal-free aromatics",
                "Elegant ivory & saffron gift presentation"
            ),
            packageContents = listOf("1 Brass Bell", "1 Brass Diya", "1 Tulsi Mala", "1 Sandalwood Incense Pack", "1 Dhoop Pack"),
            images = listOf(R.drawable.img_spiritual_gifts, R.drawable.img_bell_incense),
            reviews = sampleReviews("Satvik Morning Aarti Gift Box")
        )
    )
}
