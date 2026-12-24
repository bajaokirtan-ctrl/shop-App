package com.example.data.mock

import com.example.R
import com.example.data.model.MainCategoryType
import com.example.data.model.Product
import com.example.data.model.ProductReview

/**
 * Curated high-resolution spiritual product catalog organized strictly by category & subcategory.
 * Covers Puja Samagri (30), Spiritual Products (19), and Spiritual Gifts (6) = 55 verified items.
 */
object UploadedCatalogProducts {

    private fun reviewsFor(title: String): List<ProductReview> = listOf(
        ProductReview(
            id = "urev_1_${title.hashCode()}",
            reviewerName = "Sunita Sharma",
            city = "Jaipur",
            rating = 4.9f,
            date = "28 Nov 2026",
            comment = "Authentic quality and exact match with the photos. Very nicely packed and ideal for daily mandir use."
        ),
        ProductReview(
            id = "urev_2_${title.hashCode()}",
            reviewerName = "Pradeep Verma",
            city = "Varanasi",
            rating = 4.8f,
            date = "19 Nov 2026",
            comment = "Excellent finishing on $title. Arrived safely on time with good temple-grade quality."
        )
    )

    private fun item(
        id: String,
        name: String,
        category: MainCategoryType,
        subcategory: String,
        brand: String,
        price: Int,
        mrp: Int,
        rating: Float,
        reviewCount: Int,
        shortDesc: String,
        fullDesc: String,
        specs: Map<String, String>,
        materialAndDimensions: String,
        benefits: List<String>,
        packageContents: List<String>,
        imageRes: Int,
        isBestseller: Boolean = false,
        isNewArrival: Boolean = true
    ): Product = Product(
        id = id,
        name = name,
        category = category,
        subcategory = subcategory,
        brand = brand,
        price = price,
        mrp = mrp,
        rating = rating,
        reviewCount = reviewCount,
        shortDescription = shortDesc,
        fullDescription = fullDesc,
        specifications = specs,
        materialAndDimensions = materialAndDimensions,
        benefits = benefits,
        packageContents = packageContents,
        images = listOf(imageRes),
        isBestseller = isBestseller,
        isNewArrival = isNewArrival,
        reviews = reviewsFor(name),
        categoryId = category.name
    )

    val all: List<Product> = listOf(
        // =========================================================================
        // A. PUJA SAMAGRI (30 Items)
        // =========================================================================
        item(
            id = "prod_up_01",
            name = "Pure Brass Kalash with Coconut, Mango Leaves & Achamani Spoon Set",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali & Utensils",
            brand = "Kashi Crafts",
            price = 799,
            mrp = 1199,
            rating = 4.9f,
            reviewCount = 318,
            shortDesc = "Traditional solid brass kalash complete with brass nariyal, mango leaf crown & achamani spoon.",
            fullDesc = "Bring auspicious temple elegance to your home mandir with this complete brass Kalash Sthapana set. Features a mirror-finished engraved brass lota topped with sculpted brass mango leaves, a gleaming brass coconut, and a long achamani spoon.",
            specs = mapOf(
                "Material" to "Pure Solid Brass",
                "Finish" to "Mirror Temple Gold Polish",
                "Includes" to "Kalash, Brass Coconut, Leaves Plate & Spoon"
            ),
            materialAndDimensions = "Pure Solid Brass • Height: 16 cm • Weight: 420 g",
            benefits = listOf(
                "Ready-to-place auspicious Kalash Sthapana centerpiece",
                "Ideal for Griha Pravesh, Navratri, Diwali & daily worship",
                "Durable heirloom brass retains golden shine for years"
            ),
            packageContents = listOf("1 Brass Kalash", "1 Brass Coconut", "1 Brass Mango Leaf Plate", "1 Brass Achamani Spoon"),
            imageRes = R.drawable.prod_brass_kalash_set,
            isBestseller = true
        ),
        item(
            id = "prod_up_02",
            name = "Pure Brass Garuda Hand Pooja Bell (Swastik Engraved Ghanti)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diyas, Bells & Lamps",
            brand = "Kashi Crafts",
            price = 449,
            mrp = 699,
            rating = 4.9f,
            reviewCount = 264,
            shortDesc = "Heavy cast brass temple aarti bell featuring sacred Garuda finial and engraved Swastik motifs.",
            fullDesc = "Produces a deep, lingering sacred chime that purifies the puja atmosphere during morning and evening aarti. Crafted in solid bell-metal brass with detailed Garuda crest and embossed Swastik symbols.",
            specs = mapOf(
                "Material" to "Heavy Bell-Metal Brass",
                "Height" to "15 cm",
                "Weight" to "290 grams"
            ),
            materialAndDimensions = "Solid Cast Brass • Height: 15 cm • Base Diameter: 6.5 cm",
            benefits = listOf(
                "Resonant, clear temple chime for focused aarti",
                "Auspicious Swastik & Garuda hand-engraving",
                "Comfortable balanced handle grip"
            ),
            packageContents = listOf("1 Pure Brass Garuda Pooja Bell"),
            imageRes = R.drawable.prod_brass_garuda_bell,
            isBestseller = true
        ),
        item(
            id = "prod_up_03",
            name = "Pure Brass Shivling Abhishek Tripod Stand (Jaladhari) with Damru Trishul",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali & Utensils",
            brand = "Kashi Crafts",
            price = 649,
            mrp = 949,
            rating = 4.8f,
            reviewCount = 192,
            shortDesc = "Traditional brass tripod abhishek lota stand with continuous-drip nozzle & sacred Trishul-Damru.",
            fullDesc = "Designed for serene Shravan, Mahashivratri, and daily Rudrabhishek rituals. Holds Gangajal or raw milk steadily above your Shivling for gentle uninterrupted jaladhara abhishek.",
            specs = mapOf(
                "Material" to "Pure Solid Brass",
                "Style" to "3-Leg Tripod with Hanging Water Pot",
                "Height" to "20 cm"
            ),
            materialAndDimensions = "Pure Brass • Tripod Height: 20 cm • Includes Drip Pot",
            benefits = listOf(
                "Smooth controlled water drip over home Shivling",
                "Includes traditional mini Damru & Trishul accent",
                "Stable anti-tip tripod feet for marble or wooden mandirs"
            ),
            packageContents = listOf("1 Brass Tripod Stand", "1 Brass Abhishek Drip Lota", "1 Trishul-Damru Attachment"),
            imageRes = R.drawable.prod_brass_shivling_stand,
            isBestseller = true
        ),
        item(
            id = "prod_up_04",
            name = "Pure Brass Shankh Stand (Conch Holder Tripod)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali & Utensils",
            brand = "Kashi Crafts",
            price = 299,
            mrp = 449,
            rating = 4.8f,
            reviewCount = 148,
            shortDesc = "Sculpted solid brass tripod cradle to hold Dakshinavarti or Vamavarti Shankh securely on your altar.",
            fullDesc = "Keep your sacred puja conch elevated and respectfully displayed on your home mandir with this traditional three-legged solid brass Shankh stand.",
            specs = mapOf(
                "Material" to "Solid Cast Brass",
                "Fit" to "Fits Small to Large Conch Shells",
                "Weight" to "145 grams"
            ),
            materialAndDimensions = "Pure Solid Brass • Width: 9.5 cm • Height: 6.5 cm",
            benefits = listOf(
                "Prevents conch from rolling or touching mandir floor",
                "Compact footprint fits neatly beside puja thali",
                "Easy to polish and lasts for decades"
            ),
            packageContents = listOf("1 Solid Brass Shankh Stand"),
            imageRes = R.drawable.prod_brass_shankh_stand
        ),
        item(
            id = "prod_up_05",
            name = "Brass Embossed Mini Bhog & Prasad Plates (Set of 3)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali & Utensils",
            brand = "Kashi Crafts",
            price = 349,
            mrp = 549,
            rating = 4.8f,
            reviewCount = 214,
            shortDesc = "Floral-embossed golden brass mini plates ideal for offering Naivedyam, Laddu Gopal bhog & prasad.",
            fullDesc = "Delicately embossed with lotus petals and scalloped rims, this set of three golden brass bhog plates adds traditional grace to daily prasad and dry-fruit offerings.",
            specs = mapOf(
                "Material" to "Pure Brass",
                "Set Size" to "3 Embossed Plates",
                "Diameter" to "10 cm each"
            ),
            materialAndDimensions = "Pure Brass • Diameter: 4 inch (10 cm) • Pack of 3",
            benefits = listOf(
                "Intricate floral nakkashi embossing",
                "Perfect size for Laddu Gopal & daily Naivedyam",
                "Easy to clean and stack neatly"
            ),
            packageContents = listOf("3 Brass Embossed Mini Bhog Plates"),
            imageRes = R.drawable.prod_brass_bhog_plates_3
        ),
        item(
            id = "prod_up_06",
            name = "Brass Embossed Bhog & Laddu Prasad Plates (Set of 2)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali & Utensils",
            brand = "Kashi Crafts",
            price = 269,
            mrp = 399,
            rating = 4.7f,
            reviewCount = 136,
            shortDesc = "Pair of gleaming floral-carved brass prasad plates for daily deity bhog, flowers & kumkum.",
            fullDesc = "Matched pair of intricately embossed pure brass plates crafted for offering sweets, fruits, panchamrit, or festive tika during daily home worship.",
            specs = mapOf(
                "Material" to "Pure Brass",
                "Set Size" to "2 Embossed Plates",
                "Finish" to "Bright Golden Polish"
            ),
            materialAndDimensions = "Pure Brass • Diameter: 4.5 inch • Pack of 2",
            benefits = listOf(
                "Ideal pair for separate sweet & fruit offerings",
                "Raised scalloped rim keeps prasad secure",
                "Traditional temple-grade gleaming finish"
            ),
            packageContents = listOf("2 Brass Embossed Bhog Plates"),
            imageRes = R.drawable.prod_brass_bhog_plates_2
        ),
        item(
            id = "prod_up_07",
            name = "Stainless Steel Hanging 4-Katori Bhog & Prasad Holder Stand",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali & Utensils",
            brand = "ShubhArpan",
            price = 329,
            mrp = 499,
            rating = 4.7f,
            reviewCount = 175,
            shortDesc = "Mirror-polished stainless steel 4-bowl carrier with ergonomic handle for serving deity bhog & charnamrit.",
            fullDesc = "Serve four separate prasad or bhog items neatly at once with this rust-proof stainless steel 4-katori stand. Features sturdy hooked handles for effortless carrying from kitchen to mandir.",
            specs = mapOf(
                "Material" to "Food-Grade Mirror Stainless Steel",
                "Bowls" to "4 Deep Prasad Katoris",
                "Design" to "Integrated Carry Handle"
            ),
            materialAndDimensions = "Stainless Steel • 4 Katoris (120 ml each)",
            benefits = listOf(
                "Carry dal, sabzi, kheer & halwa bhog together cleanly",
                "Rust-proof, hygienic and effortless to wash",
                "Compact stand saves space inside home temple"
            ),
            packageContents = listOf("1 Stainless Steel 4-Katori Bhog Holder Stand"),
            imageRes = R.drawable.prod_steel_bhog_katori_stand
        ),
        item(
            id = "prod_up_08",
            name = "Stainless Steel Coconut Breaker Plate & Opener Tool Set",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Thali & Utensils",
            brand = "ShubhArpan",
            price = 249,
            mrp = 399,
            rating = 4.6f,
            reviewCount = 128,
            shortDesc = "Heavy-duty steel puja coconut breaker stand with wooden-grip opener for clean, safe prasad cracking.",
            fullDesc = "Crack puja coconuts cleanly without mess or water spillage. Includes a sturdy curved stainless-steel coconut rest plate and a solid wooden-handle breaker tool.",
            specs = mapOf(
                "Material" to "Heavy-Gauge Stainless Steel & Wood Handle",
                "Use" to "Puja Nariyal Cracking & Kitchen Prep",
                "Care" to "Wash & Wipe Dry"
            ),
            materialAndDimensions = "Stainless Steel Plate + Opener Tool • Weight: 320 g",
            benefits = listOf(
                "Safe and effortless coconut breaking during pujas",
                "Keeps coconut water & pieces neatly contained",
                "Durable rust-resistant heavy steel construction"
            ),
            packageContents = listOf("1 Steel Coconut Breaker Plate", "1 Wooden-Handle Coconut Opener"),
            imageRes = R.drawable.prod_steel_coconut_breaker
        ),
        item(
            id = "prod_up_09",
            name = "Brass Temple Hanging Mini Bells (Pack of 10)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diyas, Bells & Lamps",
            brand = "Kashi Crafts",
            price = 299,
            mrp = 499,
            rating = 4.8f,
            reviewCount = 203,
            shortDesc = "Set of 10 gleaming miniature solid brass hanging bells for home mandir doors, torans & jhulas.",
            fullDesc = "Decorate your home temple doors, bandhanwar torans, or Laddu Gopal jhula with these 10 sweet-chiming solid brass mini bells featuring sturdy top hanging rings.",
            specs = mapOf(
                "Material" to "Pure Brass",
                "Quantity" to "10 Hanging Bells",
                "Height" to "3.5 cm each"
            ),
            materialAndDimensions = "Solid Brass • 10 Mini Bells • Built-in Hanging Loops",
            benefits = listOf(
                "Creates soft auspicious chimes on mandir doors & torans",
                "Bright polished golden tone resists dulling",
                "Versatile for festive decor, temple bells & crafts"
            ),
            packageContents = listOf("10 Pure Brass Hanging Mini Bells"),
            imageRes = R.drawable.prod_brass_mini_bells_10
        ),
        item(
            id = "prod_up_10",
            name = "Blumery Pitambari Shining Powder (1 kg + 1 kg Free Combo)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Utensil Care",
            brand = "Blumery",
            price = 279,
            mrp = 440,
            rating = 4.8f,
            reviewCount = 412,
            shortDesc = "Value 2 kg (1 kg + 1 kg Free) extra-power shining powder for brass, copper, silver & steel puja ware.",
            fullDesc = "Restore temple-like golden luster to your brass diyas, copper kalash, puja thalis, and idols within seconds. Gentle on hands with a pleasant fragrance and zero harsh scratching.",
            specs = mapOf(
                "Net Weight" to "2 kg (1 kg + 1 kg Free)",
                "Suitable Metals" to "Copper, Brass, Silver, Steel, Iron & Aluminium",
                "Fragrance" to "Pleasant Mild Floral"
            ),
            materialAndDimensions = "2 x 1 kg Pouches • Extra-Power 6-Metal Formula",
            benefits = listOf(
                "Instantly removes oxidation and oil stains from brass diyas",
                "Super value 2 kg family combo lasts months",
                "Gentle formula safe on daily-use puja utensils"
            ),
            packageContents = listOf("2 x 1 kg Blumery Pitambari Shining Powder Packs"),
            imageRes = R.drawable.prod_pitambari_blumery,
            isBestseller = true
        ),
        item(
            id = "prod_up_11",
            name = "Pitambari Original Shining Powder (Copper, Brass, Silver & Steel)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Utensil Care",
            brand = "Pitambari",
            price = 149,
            mrp = 199,
            rating = 4.9f,
            reviewCount = 520,
            shortDesc = "Trusted original Pitambari shining powder for sparkling brass lamps, copper lotas & silver idols.",
            fullDesc = "India's most trusted puja-utensil cleaner. Effortlessly lifts dark tarnish from copper, brass, bronze, and silver items without dulling fine traditional engravings.",
            specs = mapOf(
                "Brand" to "Original Pitambari",
                "Use On" to "Copper, Brass, Silver, Aluminium, Iron & Steel",
                "Net Weight" to "200g x 2 Value Pack"
            ),
            materialAndDimensions = "Original Pitambari Powder • 400g Pack",
            benefits = listOf(
                "Fast-acting shine without harsh scrubbing",
                "Safe for intricate deity idols and kalash",
                "Leaves fresh clean fragrance after rinse"
            ),
            packageContents = listOf("2 Packs of Pitambari Original Shining Powder"),
            imageRes = R.drawable.prod_pitambari_original
        ),
        item(
            id = "prod_up_12",
            name = "Velvet Red & Gold Puja Aasan Mats (4 Inch, Pack of 10)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Aasan & Cloth",
            brand = "ShubhArpan",
            price = 229,
            mrp = 350,
            rating = 4.8f,
            reviewCount = 248,
            shortDesc = "Pack of 10 plush red velvet mini deity aasans bordered with shimmering golden brocade lace.",
            fullDesc = "Give every deity idol, kalash, and diya in your home mandir a respectful royal seat. Crafted in rich vermilion-red velvet with bright golden decorative borders.",
            specs = mapOf(
                "Size" to "4 x 4 inches each",
                "Quantity" to "Pack of 10 Mats",
                "Material" to "Soft Velvet with Golden Brocade Trim"
            ),
            materialAndDimensions = "Velvet & Golden Lace • 4 Inch Square • Pack of 10",
            benefits = listOf(
                "Perfect mini seating for idols, kalash & shivling",
                "Vibrant auspicious red and gold festive look",
                "Value pack of 10 for entire home temple & gifting"
            ),
            packageContents = listOf("10 Velvet Red & Gold Mini Puja Aasan Mats (4 Inch)"),
            imageRes = R.drawable.prod_velvet_puja_aasan_10,
            isBestseller = true
        ),
        item(
            id = "prod_up_13",
            name = "Red Swastik Gold-Border Puja Chowki Cloth / Chunri (20\"×20\", Pack of 2)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Aasan & Cloth",
            brand = "ShubhArpan",
            price = 219,
            mrp = 349,
            rating = 4.8f,
            reviewCount = 194,
            shortDesc = "Pair of auspicious red puja chowki aasan cloths with golden Swastik print & ornate zari border.",
            fullDesc = "Elevate your puja chowki, Mata ki Chowki, or festive mandir table with these rich red 20×20 inch ritual cloths embossed with auspicious golden Swastik motifs and wide brocade trim.",
            specs = mapOf(
                "Dimensions" to "20 x 20 inches each",
                "Quantity" to "Pack of 2 Cloths",
                "Motif" to "Auspicious Golden Swastik & Lace Border"
            ),
            materialAndDimensions = "Silky Satin-Velvet Blend • 20\" x 20\" • Pack of 2",
            benefits = listOf(
                "Generous size covers standard puja chowkis & bajots",
                "Ideal for Navratri, Diwali, Karwa Chauth & Satyanarayan Puja",
                "Neat stitched zari edges prevent fraying"
            ),
            packageContents = listOf("2 Red Swastik Gold-Border Puja Chowki Cloths"),
            imageRes = R.drawable.prod_swastik_puja_cloth_2
        ),
        item(
            id = "prod_up_14",
            name = "Pure Red Cotton Puja Vastra / Mata Cloth (1.25 Meter)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Aasan & Cloth",
            brand = "ShubhArpan",
            price = 119,
            mrp = 180,
            rating = 4.7f,
            reviewCount = 276,
            shortDesc = "Auspicious 1.25-meter pure red cotton ritual cloth for Kalash Sthapana, Mata Chunri & havan.",
            fullDesc = "Essential unstarched pure red cotton puja vastra traditionally used for covering puja chowkis, wrapping sacred coconuts, tying kalash, and offering vastra during Vedic rituals.",
            specs = mapOf(
                "Material" to "100% Pure Cotton",
                "Length" to "1.25 Meter",
                "Color" to "Auspicious Vermilion Red"
            ),
            materialAndDimensions = "Pure Cotton Cloth • Length: 1.25 Meter",
            benefits = listOf(
                "Must-have item for every Griha Pravesh & festival puja",
                "Soft natural breathable cotton fabric",
                "Hygienically folded and sealed"
            ),
            packageContents = listOf("1 Pure Red Cotton Puja Vastra (1.25 m)"),
            imageRes = R.drawable.prod_red_cotton_puja_vastra
        ),
        item(
            id = "prod_up_15",
            name = "Maroon Velvet Gold-Border Round Puja Thali Cover & Aasan (Pack of 2)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Aasan & Cloth",
            brand = "ShubhArpan",
            price = 259,
            mrp = 399,
            rating = 4.8f,
            reviewCount = 162,
            shortDesc = "Luxurious deep maroon velvet round aasan & thali cover pair trimmed with shimmering golden gota lace.",
            fullDesc = "Add royal elegance to your puja thali or deity singhasan with this plush maroon velvet circular cloth set adorned with intricate golden brocade lace borders.",
            specs = mapOf(
                "Material" to "Plush Maroon Velvet & Golden Lace",
                "Shape" to "Round (12 inch diameter)",
                "Quantity" to "Pack of 2"
            ),
            materialAndDimensions = "Maroon Velvet • Round 12 inch • Pack of 2",
            benefits = listOf(
                "Doubles as Karwa Chauth / festive thali cover or round aasan",
                "Rich maroon tone complements brass & silver puja ware",
                "Reusable and easy to fold cleanly"
            ),
            packageContents = listOf("2 Maroon Velvet Gold-Border Round Puja Cloths"),
            imageRes = R.drawable.prod_maroon_velvet_thali_cover
        ),
        item(
            id = "prod_up_16",
            name = "Kasturi, Rose & Mogra Natural Dhoop Cones (3-Pack Combo)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Dhoop & Incense",
            brand = "DevDarshan",
            price = 249,
            mrp = 360,
            rating = 4.8f,
            reviewCount = 310,
            shortDesc = "Aromatic 3-fragrance natural dhoop cones combo — Kasturi Musk, Fresh Rose & Blooming Mogra.",
            fullDesc = "Fill your home temple with uplifting natural temple fragrances every morning and evening. Includes three individually packed boxes of Kasturi, Rose, and Mogra charcoal-free dhoop cones with holder discs.",
            specs = mapOf(
                "Fragrances" to "Kasturi, Rose & Mogra",
                "Pack" to "3 Boxes Combo",
                "Burn Time" to "25–30 mins per cone"
            ),
            materialAndDimensions = "3 Aromatic Dhoop Boxes • Includes Metal Cone Holders",
            benefits = listOf(
                "Three soothing traditional temple scents in one combo",
                "Low-smoke aromatic blend ideal for daily aarti & meditation",
                "Long-lasting lingering fragrance refreshes living spaces"
            ),
            packageContents = listOf("1 Box Kasturi Dhoop", "1 Box Rose Dhoop", "1 Box Mogra Dhoop", "3 Cone Holder Discs"),
            imageRes = R.drawable.prod_dhoop_cones_3pack,
            isBestseller = true
        ),
        item(
            id = "prod_up_17",
            name = "5-in-1 Aromatic Incense Agarbatti Sticks (Mogra, Loban, Kewda, Sandal & Kasturi)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Dhoop & Incense",
            brand = "DevDarshan",
            price = 299,
            mrp = 450,
            rating = 4.8f,
            reviewCount = 285,
            shortDesc = "Assorted 5-fragrance premium agarbatti value bundle featuring Mogra, Loban, Kewda, Sandal & Kasturi.",
            fullDesc = "Experience a fresh sacred scent every day of the week with this 5-pack temple agarbatti collection. Hand-rolled for smooth steady burning and calming spiritual ambiance.",
            specs = mapOf(
                "Fragrances" to "Mogra, Loban, Kewda, Sandalwood & Kasturi",
                "Pack Size" to "5 Full Packs Combo",
                "Burn Time" to "40 mins per stick"
            ),
            materialAndDimensions = "5-in-1 Assorted Agarbatti Combo • 9-Inch Sticks",
            benefits = listOf(
                "5 classic devotional aromas for morning & evening puja",
                "Smooth clean burn with authentic Indian resin & floral notes",
                "Great monthly mandir refill pack"
            ),
            packageContents = listOf("5 Packs of Premium Agarbatti (Mogra, Loban, Kewda, Sandal, Kasturi)"),
            imageRes = R.drawable.prod_agarbatti_5in1
        ),
        item(
            id = "prod_up_18",
            name = "Natural Stone Chandan Patta & Pure Sandalwood Stick Set",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Chandan, Kumkum & Tilak",
            brand = "VedicAura",
            price = 349,
            mrp = 520,
            rating = 4.9f,
            reviewCount = 224,
            shortDesc = "Hand-carved natural circular grinding stone (Chandan Pata) paired with aromatic Mysore sandalwood stick.",
            fullDesc = "Prepare fresh, cooling, fragrant chandan paste daily for deity abhishek and forehead tilak. Includes a finely textured natural rubbing stone board and an authentic sandalwood log.",
            specs = mapOf(
                "Stone" to "Natural Fine-Grain Grinding Stone (Chandan Pata)",
                "Wood" to "Aromatic Natural Sandalwood Stick",
                "Diameter" to "4.5 inches"
            ),
            materialAndDimensions = "Natural Stone (11.5 cm) + Pure Sandalwood Stick",
            benefits = listOf(
                "Produces silky-smooth pure chandan paste in seconds",
                "Authentic cooling sandalwood aroma for Lord Shiva & Vishnu puja",
                "Heavy flat stone base stays steady while rubbing"
            ),
            packageContents = listOf("1 Natural Stone Chandan Patta", "1 Pure Sandalwood Stick"),
            imageRes = R.drawable.prod_chandan_patta_stick,
            isBestseller = true
        ),
        item(
            id = "prod_up_19",
            name = "Sandalwood, Vibhuti & Javadhu Sacred Tilak Powder Combo (4-Piece Set)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Chandan, Kumkum & Tilak",
            brand = "VedicAura",
            price = 269,
            mrp = 399,
            rating = 4.8f,
            reviewCount = 178,
            shortDesc = "Complete 4-jar sacred tilak set with pure Chandan, Vibhuti Bhasma, Kumkum & fragrant Javadhu powder.",
            fullDesc = "Keep your daily tilak and deity shringar essentials neatly organized in airtight jars. Contains authentic fragrant Chandan, pure temple Vibhuti, traditional Kumkum, and divine Javadhu powder.",
            specs = mapOf(
                "Contents" to "Chandan, Vibhuti, Kumkum & Javadhu (4 Jars)",
                "Skin Safe" to "100% Natural Herbal & Mineral Blend",
                "Packaging" to "4 Airtight Travel-Friendly Jars"
            ),
            materialAndDimensions = "4 Sealed Jars • Sacred Tilak & Abhishek Combo",
            benefits = listOf(
                "Complete daily tilak essentials for Shaiva & Vaishnava worship",
                "Pure cooling natural ingredients gentle on skin",
                "Airtight jars preserve authentic temple fragrance"
            ),
            packageContents = listOf("1 Jar Chandan", "1 Jar Vibhuti", "1 Jar Kumkum", "1 Jar Javadhu Powder"),
            imageRes = R.drawable.prod_tilak_powder_combo_4
        ),
        item(
            id = "prod_up_20",
            name = "Long Cotton Diya Wicks / Lambi Rui Batti (Pack of 1000)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "ShubhArpan",
            price = 149,
            mrp = 249,
            rating = 4.8f,
            reviewCount = 390,
            shortDesc = "Hand-rolled pure white 100% natural cotton long wicks (1000 pcs) for steady, bright oil & ghee diyas.",
            fullDesc = "Crafted from virgin unbleached Indian cotton for consistent oil absorption and a tall, steady, soot-free flame during daily morning-evening aarti and festive lighting.",
            specs = mapOf(
                "Count" to "1000 Long Cotton Wicks",
                "Material" to "100% Pure Natural Cotton",
                "Type" to "Lambi Batti for Brass & Earthen Diyas"
            ),
            materialAndDimensions = "1000 Hand-Rolled Cotton Wicks • Resealable Pouch",
            benefits = listOf(
                "Long-lasting yearly supply of 1000 hand-rolled wicks",
                "Absorbs oil & ghee evenly for a steady golden flame",
                "Suitable for Akhand Jyoti, clay diyas & brass lamps"
            ),
            packageContents = listOf("1000 Long Cotton Diya Wicks (Lambi Batti)"),
            imageRes = R.drawable.prod_long_cotton_wicks_1000
        ),
        item(
            id = "prod_up_21",
            name = "Round Cotton Phool Batti Diya Wicks (Pack of 1000)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "ShubhArpan",
            price = 159,
            mrp = 260,
            rating = 4.8f,
            reviewCount = 342,
            shortDesc = "1000 pure cotton upright flower-shaped Phool Batti wicks with pointed tips for instant ghee lighting.",
            fullDesc = "Finely hand-twisted round Phool Battis that stand upright inside brass or clay diyas, giving a crisp focused flame ideal for daily puja and Navratri jyoti.",
            specs = mapOf(
                "Count" to "1000 Round Phool Battis",
                "Material" to "100% Pure Virgin Cotton",
                "Shape" to "Upright Flower Base (Phool Batti)"
            ),
            materialAndDimensions = "1000 Pure Cotton Round Wicks • Hygienic Pack",
            benefits = listOf(
                "Stands upright cleanly inside ghee & til oil diyas",
                "Pointed tip catches flame instantly",
                "Soft pure cotton burns cleanly with minimal ash"
            ),
            packageContents = listOf("1000 Round Cotton Phool Batti Wicks"),
            imageRes = R.drawable.prod_round_cotton_wicks_1000
        ),
        item(
            id = "prod_up_22",
            name = "Round Cotton Phool Batti Diya Wicks (Jumbo Pack of 2000)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "ShubhArpan",
            price = 259,
            mrp = 420,
            rating = 4.9f,
            reviewCount = 268,
            shortDesc = "Super-saver 2000-piece family & temple pack of pure white hand-rolled round cotton Phool Batti.",
            fullDesc = "Economy temple-size pack of 2000 uniformly rolled pure cotton Phool Battis. Perfect for joint families, daily mandirs, Diwali illumination, and community pujas.",
            specs = mapOf(
                "Count" to "2000 Round Phool Battis",
                "Material" to "100% Pure Natural Cotton",
                "Pack" to "Jumbo Family Saver Pack"
            ),
            materialAndDimensions = "2000 Pure Cotton Phool Battis",
            benefits = listOf(
                "Extra-value 2000 pcs pack saves frequent reorders",
                "Uniformly shaped for clean upright burning",
                "Ideal for Diwali, Kartik Maas & daily worship"
            ),
            packageContents = listOf("2000 Round Cotton Phool Batti Wicks"),
            imageRes = R.drawable.prod_round_cotton_wicks_2000
        ),
        item(
            id = "prod_up_23",
            name = "Pure Cow Ghee Ready-to-Light Diya Batti Jar (100 Pcs)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "VedicAura",
            price = 249,
            mrp = 360,
            rating = 4.9f,
            reviewCount = 415,
            shortDesc = "100 mess-free ready-to-light pure cow ghee soaked cotton wicks in an airtight storage jar.",
            fullDesc = "Simply place a ready-made ghee batti in your diya and light it—no messy pouring or sticky fingers. Infused with pure cow ghee and subtle camphor essence for a serene 30-minute golden flame.",
            specs = mapOf(
                "Count" to "100 Ready-to-Light Ghee Battis",
                "Ingredients" to "Pure Cow Ghee & Natural Cotton",
                "Burn Time" to "Approx. 30 minutes each"
            ),
            materialAndDimensions = "100 Wax-Free Ghee Battis • Reusable Airtight Jar",
            benefits = listOf(
                "100% wax-free pure cow ghee formulation",
                "Saves time during busy morning & evening aarti",
                "Hygienic screw-top jar keeps wicks fresh"
            ),
            packageContents = listOf("1 Airtight Jar with 100 Pure Cow Ghee Diya Battis"),
            imageRes = R.drawable.prod_cow_ghee_batti_jar_100,
            isBestseller = true
        ),
        item(
            id = "prod_up_24",
            name = "OGU Pure Ghee Diya Batti Twin Pack (100 Pcs)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "OGU Devotional",
            price = 269,
            mrp = 399,
            rating = 4.8f,
            reviewCount = 219,
            shortDesc = "Twin box pack of 100 pure aromatic ghee wicks with steady bright flame and zero paraffin wax.",
            fullDesc = "OGU Pure Ghee Diya Battis are crafted for clean, fragrant, effortless temple lighting at home or office altars. Comes in two compact hygienic containers totaling 100 ready-to-light wicks.",
            specs = mapOf(
                "Brand" to "OGU Devotional",
                "Count" to "100 Pcs (2 x 50 Twin Pack)",
                "Burn Time" to "25–30 mins per batti"
            ),
            materialAndDimensions = "Twin Pack • 100 Pure Ghee Cotton Battis",
            benefits = listOf(
                "Zero mess, zero spillage—ready in one second",
                "Pure golden ghee flame ideal for daily sandhya aarti",
                "Two separate packs keep second box sealed & fresh"
            ),
            packageContents = listOf("2 Boxes x 50 Pcs OGU Pure Ghee Diya Battis (100 Total)"),
            imageRes = R.drawable.prod_ogu_ghee_batti_100
        ),
        item(
            id = "prod_up_25",
            name = "Dflora Pure Ghee Diya Batti Twin Pack (100 Pcs)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "Dflora",
            price = 259,
            mrp = 380,
            rating = 4.8f,
            reviewCount = 186,
            shortDesc = "Dflora 100-piece twin pack of wax-free cow ghee cotton diya wicks for clean smokeless puja aarti.",
            fullDesc = "Enjoy effortless devotional lighting with Dflora Pure Ghee Diya Battis. Each wick is soaked in aromatic cow ghee and shaped for clean burning in brass, silver, or clay diyas.",
            specs = mapOf(
                "Brand" to "Dflora",
                "Count" to "100 Pcs (Twin Box)",
                "Formula" to "Wax-Free Pure Cow Ghee"
            ),
            materialAndDimensions = "Twin Pack • 100 Ready-to-Light Ghee Wicks",
            benefits = listOf(
                "Warm sacred ghee aroma without black soot",
                "Convenient for travel, office temples & daily home puja",
                "Clean molded cups fit any standard diya"
            ),
            packageContents = listOf("2 Packs x 50 Dflora Pure Ghee Diya Battis (100 Pcs)"),
            imageRes = R.drawable.prod_dflora_ghee_batti_100
        ),
        item(
            id = "prod_up_26",
            name = "Home Made 100% Pure Cow Ghee Diya Batti Pack",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "VedicAura",
            price = 199,
            mrp = 299,
            rating = 4.9f,
            reviewCount = 247,
            shortDesc = "Traditional small-batch homemade 100% pure desi cow ghee cotton wicks for authentic satvik jyoti.",
            fullDesc = "Prepared in traditional small batches using pure desi cow ghee and natural cotton wicks without synthetic binders. Delivers a bright, peaceful satvik flame for morning and evening worship.",
            specs = mapOf(
                "Type" to "Small-Batch Homemade Cow Ghee Wicks",
                "Purity" to "100% Pure Desi Cow Ghee",
                "Burn Time" to "Approx. 30 mins per wick"
            ),
            materialAndDimensions = "Homemade Pure Cow Ghee Diya Battis • Sealed Container",
            benefits = listOf(
                "Authentic homemade purity with zero synthetic wax",
                "Calming traditional ghee fragrance during aarti",
                "Easy to store and light instantly"
            ),
            packageContents = listOf("1 Container of Homemade 100% Pure Cow Ghee Diya Battis"),
            imageRes = R.drawable.prod_homemade_ghee_batti
        ),
        item(
            id = "prod_up_27",
            name = "Pure Cow Ghee Diya Batti Tub (Pack of 50 Pcs)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Diya & Cotton Wicks",
            brand = "VedicAura",
            price = 149,
            mrp = 220,
            rating = 4.7f,
            reviewCount = 164,
            shortDesc = "Compact 50-piece airtight tub of ready-to-light cow ghee cotton diya wicks for home & travel.",
            fullDesc = "Handy 50-piece tub of pure cow ghee wicks ideal for compact home altars, office desks, or pilgrimage travel. Lights effortlessly with a crisp warm golden flame.",
            specs = mapOf(
                "Count" to "50 Ready-to-Light Battis",
                "Container" to "Compact Airtight Tub",
                "Burn Time" to "25–30 mins each"
            ),
            materialAndDimensions = "50 Cow Ghee Battis • Travel-Friendly Tub",
            benefits = listOf(
                "Convenient trial or travel-size 50-piece tub",
                "Clean mess-free lighting every single day",
                "Fits neatly inside puja drawers"
            ),
            packageContents = listOf("1 Tub of 50 Pure Cow Ghee Diya Battis"),
            imageRes = R.drawable.prod_cow_ghee_batti_tub_50
        ),
        item(
            id = "prod_up_28",
            name = "Sacred Idol Shringar Pearl & Velvet Mala Haar (Set of 3)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Idol Shringar & Decor",
            brand = "ShubhArpan",
            price = 199,
            mrp = 320,
            rating = 4.8f,
            reviewCount = 183,
            shortDesc = "Set of 3 handcrafted pearl, golden bead & velvet floral garlands for deity idols & photo frames.",
            fullDesc = "Adorn your home mandir deities and framed divine portraits with these reusable handcrafted pearl-and-velvet haar malas that stay fresh and radiant throughout every festival.",
            specs = mapOf(
                "Quantity" to "Set of 3 Handcrafted Malas",
                "Materials" to "Faux Pearls, Golden Beads & Velvet Flowers",
                "Fit" to "Idols 4 to 10 inches & Medium Frames"
            ),
            materialAndDimensions = "Handcrafted Pearl & Velvet Haar • Set of 3",
            benefits = listOf(
                "Evergreen beauty—never wilts like fresh flowers",
                "Intricate pearl & festive velvet accents",
                "Suitable for Ganesha, Lakshmi, Radha-Krishna & Laddu Gopal"
            ),
            packageContents = listOf("3 Handcrafted Deity Shringar Mala Haars"),
            imageRes = R.drawable.prod_idol_shringar_mala_3
        ),
        item(
            id = "prod_up_29",
            name = "Gold & Silver Decorative Pooja Shringar Pins & Flower Clips Combo",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Idol Shringar & Decor",
            brand = "ShubhArpan",
            price = 169,
            mrp = 260,
            rating = 4.7f,
            reviewCount = 112,
            shortDesc = "Assorted gold & silver stone-studded mini shringar pins & floral clips for deity chunri & poshak styling.",
            fullDesc = "Secure Mata Rani's chunri, Laddu Gopal's pagdi, and mandir curtains gracefully with this sparkling assortment of gold and silver decorative shringar pins and mini clips.",
            specs = mapOf(
                "Finish" to "Gold & Silver Metallic with Stone Accents",
                "Use" to "Deity Chunri, Poshak & Mandir Draping",
                "Pack" to "Multi-Piece Shringar Combo"
            ),
            materialAndDimensions = "Assorted Gold & Silver Decorative Pins & Clips",
            benefits = listOf(
                "Holds deity chunri and mukut neatly in place",
                "Adds delicate sparkling detail to festive shringar",
                "Reusable rust-resistant metallic clasps"
            ),
            packageContents = listOf("1 Assorted Gold & Silver Pooja Shringar Pins & Clips Combo"),
            imageRes = R.drawable.prod_shringar_pins_clips
        ),
        item(
            id = "prod_up_30",
            name = "Multicolor Pooja Kalash & Diya Ring Stands (Red, Green, Yellow — Pack of 3)",
            category = MainCategoryType.PUJA_SAMAGRI,
            subcategory = "Puja Accessories",
            brand = "ShubhArpan",
            price = 179,
            mrp = 280,
            rating = 4.7f,
            reviewCount = 142,
            shortDesc = "Vibrant auspicious red, green & yellow ring stands ideal for stabilizing kalash, bowls, diyas & festive decor.",
            fullDesc = "Multi-utility pack of bright festive red, green, and yellow rings widely used in traditional puja arrangements, toran crafting, kalash bases, and temple decoration.",
            specs = mapOf(
                "Colors" to "Auspicious Red, Green & Yellow",
                "Pack" to "3 Color Pouches Combo",
                "Material" to "Durable Glossy Finish Rings"
            ),
            materialAndDimensions = "3 Separate Color Packs (Red, Green, Yellow)",
            benefits = listOf(
                "Bright traditional festive hues for Navratri & Diwali",
                "Ideal for puja craft, torans, kalash decor & mandir setups",
                "Lightweight, washable and reusable"
            ),
            packageContents = listOf("1 Pack Red Rings", "1 Pack Green Rings", "1 Pack Yellow Rings"),
            imageRes = R.drawable.prod_pooja_ring_stands_3,
            isNewArrival = false
        ),

        // =========================================================================
        // B. SPIRITUAL PRODUCTS (19 Items — Mala, Vastu, Idols & Laddu Gopal Poshak)
        // =========================================================================
        item(
            id = "prod_up_31",
            name = "Natural Kamal Gatta Mala (Pack of 2 — 108 Lotus Seed Beads)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Rudraksha & Mala",
            brand = "RudraVeda",
            price = 299,
            mrp = 499,
            rating = 4.9f,
            reviewCount = 312,
            shortDesc = "Authentic twin pack of 108-bead natural dried lotus seed (Kamal Gatta) malas for Maa Lakshmi jaap.",
            fullDesc = "Sacred to Goddess Mahalakshmi, these genuine natural Kamal Gatta (lotus seed) 108-bead japa malas are traditionally used for Lakshmi Beej Mantra chanting, Diwali puja, and attracting abundance.",
            specs = mapOf(
                "Material" to "100% Natural Dried Lotus Seeds",
                "Beads" to "108 + 1 Guru Bead per Mala",
                "Quantity" to "Pack of 2 Malas"
            ),
            materialAndDimensions = "Natural Kamal Gatta Seeds • 108 Beads • Pack of 2",
            benefits = listOf(
                "Traditionally revered for Mahalakshmi sadhana & prosperity",
                "Smoothly strung on strong sacred thread for comfortable jaap",
                "Value pack of 2 — one for chanting, one for deity altar"
            ),
            packageContents = listOf("2 Natural 108-Bead Kamal Gatta Malas"),
            imageRes = R.drawable.prod_kamal_gatta_mala_2,
            isBestseller = true
        ),
        item(
            id = "prod_up_32",
            name = "Antique Copper Surya Dev Wall Hanging (Vastu Sun Face)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Vastu & Yantra",
            brand = "VedicAura",
            price = 549,
            mrp = 899,
            rating = 4.9f,
            reviewCount = 287,
            shortDesc = "Radiant antique copper-finish Vastu Surya Dev wall sculpture for East wall vitality, name & positivity.",
            fullDesc = "Invoke the radiant warmth, authority, and clarity of Lord Surya in your home or office. Crafted in sculpted antique copper finish with detailed sunbeams, ready to hang on the East wall per Vastu Shastra.",
            specs = mapOf(
                "Material" to "Antique Copper-Finish Metal",
                "Vastu Zone" to "East Wall / Entrance / Office Cabin",
                "Mount" to "Built-in Rear Hanging Hook"
            ),
            materialAndDimensions = "Antique Copper Metal • Diameter: 20 cm (8 inch)",
            benefits = listOf(
                "Classic Vastu remedy for East-wall energy enhancement",
                "Symbolizes vitality, leadership, health & recognition",
                "Striking handcrafted wall decor for foyer or workspace"
            ),
            packageContents = listOf("1 Antique Copper Surya Dev Vastu Wall Hanging"),
            imageRes = R.drawable.prod_copper_surya_dev,
            isBestseller = true
        ),
        item(
            id = "prod_up_33",
            name = "Vastu Crystal Tortoise (Kachua) with Cut-Glass Water Plate Set",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Vastu & Yantra",
            brand = "Swastik Luxe",
            price = 349,
            mrp = 599,
            rating = 4.8f,
            reviewCount = 264,
            shortDesc = "Sparkling faceted Vastu crystal tortoise resting on a matching lotus-cut glass plate for North zone harmony.",
            fullDesc = "Revered in Vastu Shastra and Feng Shui for stability, career longevity, and peaceful wealth flow. Place this radiant crystal kachua in a shallow layer of clean water in the North direction of your home or office.",
            specs = mapOf(
                "Material" to "Faceted Clear Crystal Glass",
                "Includes" to "1 Crystal Tortoise + 1 Cut-Glass Plate",
                "Placement" to "North Direction / Living Room / Work Desk"
            ),
            materialAndDimensions = "Clear Cut Crystal • Plate Diameter: 11 cm • Tortoise: 7.5 cm",
            benefits = listOf(
                "Promotes stability, positive chi & steady career growth",
                "Crystal facets catch light beautifully on desks & shelves",
                "Auspicious housewarming & office opening gift"
            ),
            packageContents = listOf("1 Faceted Crystal Tortoise", "1 Matching Crystal Water Plate"),
            imageRes = R.drawable.prod_vastu_crystal_tortoise,
            isBestseller = true
        ),
        item(
            id = "prod_up_34",
            name = "Ashta Lakshmi Shri Yantram 24K Gold-Plated Vastu Frame",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Vastu & Yantra",
            brand = "VedicAura",
            price = 499,
            mrp = 799,
            rating = 4.9f,
            reviewCount = 231,
            shortDesc = "24K gold-plated sacred Shri Yantra surrounded by all eight forms of Goddess Ashta Lakshmi in wooden frame.",
            fullDesc = "Unites the supreme sacred geometry of Sampoorna Shri Yantra with the blessings of Adi, Dhanya, Dhairya, Gaja, Santana, Vijaya, Vidya, and Dhana Lakshmi inside a ready-to-display temple frame.",
            specs = mapOf(
                "Finish" to "24K Gold-Plated Embossed Foil",
                "Frame" to "Classic Brown Wall & Table Frame",
                "Vastu Zone" to "North-East Mandir / Cash Counter"
            ),
            materialAndDimensions = "Gold-Plated Yantra in Glass Frame • 18 x 18 cm",
            benefits = listOf(
                "Invokes eightfold abundance, wisdom & household harmony",
                "Protective glass front keeps gold finish radiant",
                "Suitable for home temple, shop counter & office desk"
            ),
            packageContents = listOf("1 Framed 24K Gold-Plated Ashta Lakshmi Shri Yantram"),
            imageRes = R.drawable.prod_ashta_lakshmi_yantra_frame,
            isBestseller = true
        ),
        item(
            id = "prod_up_35",
            name = "Traditional Nazar Battu with Nimbu Mirchi Wall Hanging (Pack of 2)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Vastu & Protection",
            brand = "ShubhArpan",
            price = 199,
            mrp = 320,
            rating = 4.7f,
            reviewCount = 294,
            shortDesc = "Pack of 2 traditional doorway Nazar Battu masks with lemon, 7 green chillies & black protective beads.",
            fullDesc = "Protect your home entrance, shopfront, or workplace from negative drishti with this timeless reusable Indian Nazar Battu and Nimbu Mirchi hanging pair.",
            specs = mapOf(
                "Quantity" to "Pack of 2 Door Hangings",
                "Design" to "Nazar Suraksha Face + Nimbu & 7 Chillies",
                "Placement" to "Main Entrance, Shop Door or Vehicle"
            ),
            materialAndDimensions = "Handcrafted Washable Door Hanging • Pack of 2",
            benefits = listOf(
                "Traditional Vastu protection for home & business entrances",
                "Reusable evergreen look—no weekly fresh replacement needed",
                "Value pack of 2 for front door & shop/office"
            ),
            packageContents = listOf("2 Traditional Nazar Battu & Nimbu Mirchi Hangings"),
            imageRes = R.drawable.prod_nazar_battu_nimbu_mirchi
        ),
        item(
            id = "prod_up_36",
            name = "Handcrafted Sheesham Wood Pyramid Dhoop & Loban Burner Box",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Spiritual Decor",
            brand = "Kashi Crafts",
            price = 349,
            mrp = 549,
            rating = 4.8f,
            reviewCount = 216,
            shortDesc = "Carved Sheesham wood pyramid incense & dhoop cone holder with brass inlay & hidden ash tray.",
            fullDesc = "Let fragrant dhoop smoke drift gracefully through the intricate lattice cutouts of this handcrafted Sheesham wood pyramid burner. Built-in metal cup safely holds dhoop cones, bakhoor, or agarbatti with zero ash mess.",
            specs = mapOf(
                "Material" to "Seasoned Sheesham Wood & Brass Inlay",
                "Design" to "Jali-Carved Pyramid with Ash Catcher",
                "Use" to "Dhoop Cones, Sambrani Cups & Incense Sticks"
            ),
            materialAndDimensions = "Sheesham Wood • 10 x 10 x 13 cm",
            benefits = listOf(
                "Pyramid jali disperses soothing aromatic smoke evenly",
                "Keeps mandir & shelves completely clean of fallen ash",
                "Artisanal Saharanpur woodcraft elevates home decor"
            ),
            packageContents = listOf("1 Handcrafted Sheesham Wood Pyramid Dhoop Box"),
            imageRes = R.drawable.prod_sheesham_pyramid_dhoop_box
        ),
        item(
            id = "prod_up_37",
            name = "Antique Brass Panchmukhi Hanuman Ji Idol (Vastu Protection Murti)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Deity Idols & Murtis",
            brand = "Kashi Crafts",
            price = 849,
            mrp = 1299,
            rating = 4.9f,
            reviewCount = 248,
            shortDesc = "Finely sculpted antique-finish brass Panchmukhi Hanuman murti symbolizing courage, protection & devotion.",
            fullDesc = "Depicting the five sacred faces of Lord Hanuman (Hanuman, Narasimha, Garuda, Varaha, and Hayagriva) with gada and sacred weapons, this solid brass murti brings steadfast Vastu protection and fearlessness to your home.",
            specs = mapOf(
                "Material" to "Solid Antique Brass",
                "Height" to "4.5 inches (11.5 cm)",
                "Vastu Placement" to "South-West / Entrance / Home Mandir"
            ),
            materialAndDimensions = "Solid Brass • Height: 11.5 cm • Weight: 410 g",
            benefits = listOf(
                "Revered for removing fear, negativity & Vastu dosha",
                "Crisp artisanal carving across all five sacred faces",
                "Ideal for Tuesday/Saturday worship & Hanuman Jayanti"
            ),
            packageContents = listOf("1 Antique Brass Panchmukhi Hanuman Ji Idol"),
            imageRes = R.drawable.prod_panchmukhi_hanuman_brass,
            isBestseller = true
        ),
        item(
            id = "prod_up_38",
            name = "Ram Darbar Hand-Painted Marble-Finish Idol (Ram, Sita, Lakshman & Hanuman)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Deity Idols & Murtis",
            brand = "DevDarshan",
            price = 699,
            mrp = 1099,
            rating = 4.9f,
            reviewCount = 295,
            shortDesc = "Serene hand-painted marble-finish Shri Ram Darbar murti depicting Prabhu Ram, Maa Sita, Lakshman & Hanuman Ji.",
            fullDesc = "Invite harmony, dharma, and family unity into your home mandir with this finely hand-painted Shri Ram Darbar statue accented with delicate saffron, emerald, and golden detailing.",
            specs = mapOf(
                "Material" to "Marble Dust Polyresin (Marble Finish)",
                "Height" to "6.5 inches (16.5 cm)",
                "Finish" to "Hand-Painted Glossy Temple Detailing"
            ),
            materialAndDimensions = "Marble-Finish Polyresin • 16.5 x 12 cm",
            benefits = listOf(
                "Radiant peaceful expressions painted by Jaipur artisans",
                "Ideal for daily worship, Ram Navami & Griha Pravesh gifting",
                "Easy to dust and retains vibrant colors"
            ),
            packageContents = listOf("1 Hand-Painted Shri Ram Darbar Idol"),
            imageRes = R.drawable.prod_ram_darbar_marble_idol,
            isBestseller = true
        ),
        item(
            id = "prod_up_39",
            name = "Hand-Painted Marble Kamdhenu Cow & Calf Prosperity Idol",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Deity Idols & Murtis",
            brand = "DevDarshan",
            price = 499,
            mrp = 799,
            rating = 4.8f,
            reviewCount = 212,
            shortDesc = "Auspicious white marble-finish Kamdhenu Gai with calf adorned with traditional red, green & gold painting.",
            fullDesc = "Revered in Vastu and Vedic scriptures as the wish-fulfilling sacred cow symbolizing abundance, maternal grace, and household prosperity. Beautifully hand-painted for home mandirs and living room showcases.",
            specs = mapOf(
                "Material" to "Marble Dust Composite",
                "Vastu Zone" to "East / North-East / Home Mandir",
                "Finish" to "Traditional Meenakari-Style Hand Painting"
            ),
            materialAndDimensions = "Marble-Finish Statue • Length: 14 cm • Height: 11 cm",
            benefits = listOf(
                "Symbol of nourishment, harmony & fulfilled wishes",
                "Timeless Vastu gift for new homes, weddings & Diwali",
                "Intricate hand-painted ornaments & tilak detailing"
            ),
            packageContents = listOf("1 Hand-Painted Kamdhenu Cow & Calf Idol"),
            imageRes = R.drawable.prod_kamdhenu_cow_calf_idol
        ),
        item(
            id = "prod_up_40",
            name = "Laddu Gopal Woolen Winter Poshak Dress (Pack of 4 — Multicolor)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 299,
            mrp = 499,
            rating = 4.9f,
            reviewCount = 368,
            shortDesc = "Cozy hand-knitted multicolor woolen winter dress combo (Pack of 4) for Bal Gopal / Kanha Ji.",
            fullDesc = "Keep your beloved Laddu Gopal warm and radiant all winter with these four vibrant hand-crocheted woolen poshak dresses in auspicious red, royal blue, pink-green, and white-crimson patterns.",
            specs = mapOf(
                "Material" to "Soft Warm Hand-Knitted Wool",
                "Quantity" to "Combo of 4 Multicolor Winter Dresses",
                "Fit" to "Laddu Gopal Size 2–4"
            ),
            materialAndDimensions = "Soft Acrylic Wool • Pack of 4 Hand-Knitted Dresses",
            benefits = listOf(
                "4 joyful festive colors for daily winter shringar",
                "Soft stretchable knit slips comfortably onto idol",
                "Handcrafted by Mathura-Vrindavan artisans"
            ),
            packageContents = listOf("4 Hand-Knitted Laddu Gopal Woolen Winter Poshaks"),
            imageRes = R.drawable.prod_laddu_gopal_woolen_4,
            isBestseller = true
        ),
        item(
            id = "prod_up_41",
            name = "Laddu Gopal Pearl-Lace Woolen Winter Poshak (Size 2–3, Pack of 4)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 349,
            mrp = 549,
            rating = 4.9f,
            reviewCount = 244,
            shortDesc = "Designer hand-knitted winter poshaks bordered with delicate white pearl lace for Size 2–3 Kanha Ji.",
            fullDesc = "Exquisite scalloped winter dresses handcrafted in warm wool and accented with fine pearl-bead trimmings, giving your Thakur Ji a regal festive winter appearance.",
            specs = mapOf(
                "Size" to "No. 2 & No. 3 Laddu Gopal",
                "Quantity" to "Pack of 4 Designer Dresses",
                "Detailing" to "Hand-Knitted Wool with Pearl Edging"
            ),
            materialAndDimensions = "Warm Wool & Mini Pearl Trim • Size 2–3 • Pack of 4",
            benefits = listOf(
                "Festive pearl-bordered frills look gorgeous in home mandir",
                "Warm cozy weave tailored for winter seva",
                "Easy to hand-wash gently and reuse across seasons"
            ),
            packageContents = listOf("4 Pearl-Bordered Woolen Laddu Gopal Poshaks (Size 2–3)"),
            imageRes = R.drawable.prod_laddu_gopal_pearl_woolen_4
        ),
        item(
            id = "prod_up_42",
            name = "Laddu Gopal Woolen Winter Poshak Dress (Size 0, Pack of 4)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 249,
            mrp = 399,
            rating = 4.8f,
            reviewCount = 192,
            shortDesc = "Cute miniature hand-knitted winter woolen dress combo (Pack of 4) tailored specifically for Size 0 Bal Gopal.",
            fullDesc = "Specially sized for petite Size 0 Laddu Gopal idols so the ghera sits gracefully without bulk. Includes four bright winter color combinations crafted in soft baby wool.",
            specs = mapOf(
                "Size" to "No. 0 (Miniature Laddu Gopal)",
                "Quantity" to "Pack of 4 Multicolor Dresses",
                "Material" to "Soft Baby Wool"
            ),
            materialAndDimensions = "Soft Baby Wool • Size 0 Fit • Pack of 4",
            benefits = listOf(
                "Exact snug fit for small Size 0 Bal Gopal murtis",
                "Vibrant auspicious winter hues",
                "Soft cozy hand-crocheted texture"
            ),
            packageContents = listOf("4 Size-0 Laddu Gopal Woolen Winter Dresses"),
            imageRes = R.drawable.prod_laddu_gopal_woolen_size0_4
        ),
        item(
            id = "prod_up_43",
            name = "Laddu Gopal Designer Cotton Regular Poshak Dress (Size 0, Combo of 12)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 349,
            mrp = 599,
            rating = 4.8f,
            reviewCount = 276,
            shortDesc = "Value combo of 12 colorful printed cotton & lace daily-wear poshaks for Size 0 Thakur Ji.",
            fullDesc = "Dress your Bal Gopal in a fresh cheerful shade every single day! This 12-piece combo features breathable soft cotton printed dresses finished with gleaming golden gota borders.",
            specs = mapOf(
                "Size" to "No. 0 Laddu Gopal",
                "Quantity" to "Combo of 12 Assorted Dresses",
                "Fabric" to "Breathable Soft Cotton with Gota Trim"
            ),
            materialAndDimensions = "Soft Printed Cotton • Size 0 • Pack of 12",
            benefits = listOf(
                "12 assorted festive shades for daily morning shringar",
                "Lightweight breathable cotton ideal for summer & all-season seva",
                "Neatly stitched pleated ghera with golden edging"
            ),
            packageContents = listOf("12 Assorted Designer Cotton Laddu Gopal Poshaks (Size 0)"),
            imageRes = R.drawable.prod_laddu_gopal_cotton_12,
            isBestseller = true
        ),
        item(
            id = "prod_up_44",
            name = "Laddu Gopal Cotton Night Suit / Kurta Pajama (Size 2, Pack of 12)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 329,
            mrp = 549,
            rating = 4.8f,
            reviewCount = 208,
            shortDesc = "Adorable combo of 12 soft printed cotton night-suit kurta pajama sets for Size 2 Kanha Ji shayan seva.",
            fullDesc = "Complete your evening Shayan Aarti ritual with these ultra-soft printed cotton night suits designed for Laddu Gopal Size 2. Twelve cheerful prints keep nighttime seva joyful and comfortable.",
            specs = mapOf(
                "Size" to "No. 2 Laddu Gopal",
                "Quantity" to "Pack of 12 Night Suits",
                "Material" to "100% Soft Printed Cotton"
            ),
            materialAndDimensions = "Soft Cotton Kurta-Pajama Sets • Size 2 • Pack of 12",
            benefits = listOf(
                "Gentle breathable cotton tailored for nightly Shayan seva",
                "12 playful colorful prints in one value pack",
                "Easy to slip on and wash cleanly"
            ),
            packageContents = listOf("12 Laddu Gopal Cotton Night Suit Sets (Size 2)"),
            imageRes = R.drawable.prod_laddu_gopal_nightsuit_12
        ),
        item(
            id = "prod_up_45",
            name = "Laddu Gopal Soft Cotton Nappy / Panty Set (Size 3, Pack of 12)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 199,
            mrp = 320,
            rating = 4.7f,
            reviewCount = 174,
            shortDesc = "Pack of 12 colorful printed soft cotton inner nappies / langoties for Size 3 Laddu Gopal daily seva.",
            fullDesc = "Soft, lightweight pure cotton innerwear nappies stitched with gentle tie strings for Size 3 Laddu Gopal. Essential daily wear beneath festive poshaks or for summer comfort.",
            specs = mapOf(
                "Size" to "No. 3 Laddu Gopal",
                "Quantity" to "Pack of 12 Assorted Prints",
                "Fabric" to "100% Pure Soft Cotton"
            ),
            materialAndDimensions = "Pure Cotton • Size 3 • Pack of 12",
            benefits = listOf(
                "12 vibrant assorted colors for daily post-snan dressing",
                "Breathable pure cotton ideal for warm Indian summers",
                "Easy tie-on comfort fit"
            ),
            packageContents = listOf("12 Printed Soft Cotton Laddu Gopal Nappies (Size 3)"),
            imageRes = R.drawable.prod_laddu_gopal_nappy_12
        ),
        item(
            id = "prod_up_46",
            name = "Laddu Gopal Blue Polka-Dot Mosquito Net Jhula Bed with Pillows",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 299,
            mrp = 499,
            rating = 4.9f,
            reviewCount = 238,
            shortDesc = "Charming sky-blue polka-dot cushioned shayan bed with zippered sheer mosquito net & mini bolster pillows.",
            fullDesc = "Create a peaceful, cozy resting sanctuary for your Bal Gopal every night. Features a cushioned sky-blue polka-dot mattress, soft matching pillow & bolsters, and a breathable fold-over net canopy.",
            specs = mapOf(
                "Color" to "Sky Blue & White Polka Dot",
                "Includes" to "Cushioned Bed, Canopy Net & Mini Pillows",
                "Fit" to "Laddu Gopal Size 0 to 4"
            ),
            materialAndDimensions = "Soft Cotton-Satin Cushion & Mesh Net • 22 x 16 cm",
            benefits = listOf(
                "Complete Shayan Seva bed with protective mosquito canopy",
                "Includes matching head pillow & twin side bolsters",
                "Foldable lightweight frame fits neatly inside home mandir"
            ),
            packageContents = listOf("1 Blue Polka-Dot Net Bed", "1 Mini Pillow", "2 Side Bolsters"),
            imageRes = R.drawable.prod_laddu_gopal_blue_net_bed
        ),
        item(
            id = "prod_up_47",
            name = "Laddu Gopal Pink Polka-Dot Mosquito Net Bed with Pillows & Bell",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 319,
            mrp = 520,
            rating = 4.9f,
            reviewCount = 252,
            shortDesc = "Sweet baby-pink polka-dot foldable resting bed with protective net dome, hanging toy bell & bolster set.",
            fullDesc = "Thoughtfully crafted resting palna bed for Laddu Gopal in cheerful pink polka-dot fabric, complete with sheer zip-front mosquito net, soft cushion mattress, pillows, and a cute hanging bell.",
            specs = mapOf(
                "Color" to "Baby Pink Polka Dot",
                "Includes" to "Net Canopy Bed, Pillows & Hanging Mini Bell",
                "Fit" to "Laddu Gopal Size 0 to 4"
            ),
            materialAndDimensions = "Cushioned Cotton Bed & Breathable Net • 22 x 16 cm",
            benefits = listOf(
                "Keeps your Bal Gopal cozy and dust-free at night",
                "Charming hanging bell & bolster cushions included",
                "Easy to fold and carry during family travel"
            ),
            packageContents = listOf("1 Pink Polka-Dot Mosquito Net Bed", "1 Pillow", "2 Bolsters"),
            imageRes = R.drawable.prod_laddu_gopal_pink_net_bed
        ),
        item(
            id = "prod_up_48",
            name = "Laddu Gopal Maroon Velvet Pearl-Work Winter Bed with Razai & Pillow",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Laddu Gopal Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 399,
            mrp = 649,
            rating = 4.9f,
            reviewCount = 289,
            shortDesc = "Royal maroon velvet winter bed set adorned with pearl lace, matching quilted razai blanket & bolster pillows.",
            fullDesc = "Indulge your Thakur Ji with royal winter warmth. This plush maroon velvet shayan bed features pearl-and-golden lace trim, a cozy matching quilted razai (blanket), head pillow, and twin bolsters.",
            specs = mapOf(
                "Material" to "Plush Maroon Velvet & Pearl Lace",
                "Season" to "Winter Special with Quilted Razai",
                "Fit" to "Laddu Gopal Size 1 to 5"
            ),
            materialAndDimensions = "Plush Velvet Bed + Quilted Blanket + 3 Pillows",
            benefits = listOf(
                "Complete luxury winter bedding set with warm razai",
                "Elegant pearl & golden border enhances mandir beauty",
                "Soft plush cushion keeps deity comfortably seated"
            ),
            packageContents = listOf("1 Maroon Velvet Pearl Bed", "1 Quilted Razai", "1 Pillow", "2 Side Bolsters"),
            imageRes = R.drawable.prod_laddu_gopal_velvet_winter_bed,
            isBestseller = true
        ),
        item(
            id = "prod_up_49",
            name = "Mata Rani / Devi Lehenga Chunri Poshak (Multicolor Pack of 12 Sets)",
            category = MainCategoryType.SPIRITUAL_PRODUCTS,
            subcategory = "Deity Poshak & Shringar",
            brand = "Vrindavan Shringar",
            price = 349,
            mrp = 599,
            rating = 4.9f,
            reviewCount = 264,
            shortDesc = "Festive combo of 12 glittering gota-trimmed lehenga & chunri poshak sets for Maa Durga, Lakshmi & Radha Rani.",
            fullDesc = "Celebrate Navratri, Fridays, and daily Devi worship with 12 resplendent multicolor lehenga-chunri poshak sets finished with gleaming golden zari lace for Devi idols.",
            specs = mapOf(
                "Quantity" to "Pack of 12 Lehenga + Chunri Sets",
                "Colors" to "12 Auspicious Multicolor Festive Shades",
                "Ideal For" to "Maa Durga, Maa Lakshmi, Saraswati & Radha Rani"
            ),
            materialAndDimensions = "Satin-Cotton with Golden Gota Border • Pack of 12 Sets",
            benefits = listOf(
                "Fresh vibrant Devi poshak for every day of Navratri & festivals",
                "Matching chunri paired with each pleated lehenga",
                "Rich golden gota detailing shines under diya light"
            ),
            packageContents = listOf("12 Mata Rani Lehengas", "12 Matching Chunris"),
            imageRes = R.drawable.prod_mata_rani_lehenga_12
        ),

        // =========================================================================
        // C. SPIRITUAL GIFTS (6 Items)
        // =========================================================================
        item(
            id = "prod_up_50",
            name = "Gold-Plated Saraswati, Lakshmi & Ganesh Idol Showcase Box",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Festival & Temple Gift Sets",
            brand = "ShubhArpan",
            price = 799,
            mrp = 1299,
            rating = 4.9f,
            reviewCount = 342,
            shortDesc = "Radiant gold-plated Maa Saraswati, Maa Lakshmi & Lord Ganesha idols encased in a curved acrylic & velvet showcase.",
            fullDesc = "Bestow blessings of wisdom, wealth, and auspicious beginnings together. Three intricately detailed gold-plated murtis rest against royal crimson velvet inside a dust-proof curved golden showcase box.",
            specs = mapOf(
                "Deities" to "Maa Saraswati, Maa Lakshmi & Lord Ganesha",
                "Finish" to "24K Gold-Plated on Crimson Velvet Base",
                "Case" to "Dust-Proof Curved Transparent Dome"
            ),
            materialAndDimensions = "Gold-Plated Idols in Acrylic Showcase • 18 x 11 x 12 cm",
            benefits = listOf(
                "Dust-proof enclosed showcase ideal for car dashboards, desks & mandirs",
                "Ready-to-present luxury festive & corporate Diwali gift",
                "Invokes knowledge, prosperity & obstacle-free success"
            ),
            packageContents = listOf("1 Gold-Plated Saraswati-Lakshmi-Ganesh Showcase Box"),
            imageRes = R.drawable.prod_saraswati_lakshmi_ganesh_box,
            isBestseller = true
        ),
        item(
            id = "prod_up_51",
            name = "Kuber Dhan Laxmi Ganesh Velvet Puja Gift Box (with Charan Paduka, Coin & Yantra)",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Festival & Temple Gift Sets",
            brand = "ShubhArpan",
            price = 899,
            mrp = 1499,
            rating = 4.9f,
            reviewCount = 389,
            shortDesc = "Grand red velvet Kuber Dhan Laxmi box featuring 4 gold-plated deities, Charan Paduka, Shri Yantra, Kuber Coin & Shankh.",
            fullDesc = "Our bestselling Diwali and Dhanteras luxury blessing box! Housed in a clasped royal red velvet jewelry-style case containing gold-plated Lakshmi-Ganesh-Saraswati-Kuber idols, Lakshmi Charan Paduka, Meru Shri Yantra, sacred coins, cowrie shells, and Rudraksha.",
            specs = mapOf(
                "Box" to "Royal Red Velvet Clasp Presentation Case",
                "Contents" to "4 Gold-Plated Deities, Charan Paduka, Yantra, Coins & Shankh",
                "Occasion" to "Diwali, Dhanteras, Griha Pravesh & Corporate Gifting"
            ),
            materialAndDimensions = "Velvet Gift Box • Complete 11-Element Dhan Laxmi Kit",
            benefits = listOf(
                "Complete auspicious Dhanteras & Diwali prosperity gift box",
                "Zero extra wrapping needed—stunning velvet unboxing",
                "Can be kept directly in home locker, office safe or mandir"
            ),
            packageContents = listOf(
                "1 Royal Red Velvet Clasp Box",
                "4 Gold-Plated Deity Idols",
                "Lakshmi Charan Paduka, Meru Yantra, Sacred Coins & Gomti Chakra"
            ),
            imageRes = R.drawable.prod_kuber_laxmi_gift_box,
            isBestseller = true
        ),
        item(
            id = "prod_up_52",
            name = "Gold-Plated Jai Lakshmi Maa & Ganesh Ji Swastik Idol Murti",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Deity Gift Idols",
            brand = "Kashi Crafts",
            price = 549,
            mrp = 899,
            rating = 4.8f,
            reviewCount = 248,
            shortDesc = "Gleaming gold-plated seated Lakshmi-Ganesh twin idol with ornate Swastik arch backdrop for gifting & desks.",
            fullDesc = "Auspicious paired murti of Goddess Lakshmi and Lord Ganesha framed by a sacred golden Swastik backdrop. Compact yet striking, making it an unforgettable wedding, Diwali, or housewarming blessing gift.",
            specs = mapOf(
                "Material" to "Gold-Plated Metal Alloy",
                "Design" to "Seated Lakshmi-Ganesh with Swastik Arch",
                "Ideal For" to "Diwali Gifting, Home Mandir & Office Desk"
            ),
            materialAndDimensions = "Gold-Plated Metal • 12 x 10 cm",
            benefits = listOf(
                "Mirror-bright festive gold finish catches ambient light",
                "Sacred Swastik halo symbolizes continuous auspiciousness",
                "Arrives safely cushioned for gifting"
            ),
            packageContents = listOf("1 Gold-Plated Lakshmi-Ganesh Swastik Murti"),
            imageRes = R.drawable.prod_gold_lakshmi_ganesh_swastik
        ),
        item(
            id = "prod_up_53",
            name = "Antique Brass Lakshmi Ganesh Idol with Attached Akhand Diya",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Festival & Temple Gift Sets",
            brand = "Kashi Crafts",
            price = 699,
            mrp = 1099,
            rating = 4.9f,
            reviewCount = 276,
            shortDesc = "Handcrafted antique brass Goddess Lakshmi & Lord Ganesha pair seated behind a traditional oil diya.",
            fullDesc = "Timeless artisanal brass masterpiece combining seated idols of Goddess Lakshmi and Lord Ganesha with an integrated front ghee diya—ready to illuminate your entrance console or gift box.",
            specs = mapOf(
                "Material" to "Solid Antique-Finish Brass",
                "Feature" to "Integrated Front Oil / Ghee Diya",
                "Weight" to "380 grams"
            ),
            materialAndDimensions = "Solid Brass • 14 x 11 x 9 cm",
            benefits = listOf(
                "All-in-one idol and functional brass diya",
                "Heirloom antique Moradabad craftsmanship",
                "Cherished gift for Diwali, weddings & Griha Pravesh"
            ),
            packageContents = listOf("1 Antique Brass Lakshmi-Ganesh Diya Idol"),
            imageRes = R.drawable.prod_brass_lakshmi_ganesh_diya,
            isBestseller = true
        ),
        item(
            id = "prod_up_54",
            name = "Marble-Finish Radha Krishna with Kamdhenu Cow Gift Idol",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Deity Gift Idols",
            brand = "DevDarshan",
            price = 649,
            mrp = 999,
            rating = 4.9f,
            reviewCount = 234,
            shortDesc = "Graceful hand-painted marble-finish Radha Krishna flute idol accompanied by sacred Kamdhenu cow.",
            fullDesc = "Celebrate eternal love, devotion, and household serenity with this exquisitely hand-painted Radha Krishna murti with sacred cow. A deeply meaningful gift for weddings, anniversaries, and Janmashtami.",
            specs = mapOf(
                "Material" to "Marble-Finish Hand-Painted Polyresin",
                "Height" to "7 inches (18 cm)",
                "Occasion" to "Weddings, Anniversaries, Housewarming & Mandir"
            ),
            materialAndDimensions = "Marble-Finish Polyresin • Height: 18 cm",
            benefits = listOf(
                "Radiant pastel & gold hand-painted artistic detailing",
                "Symbolizes harmonious relationships & divine joy",
                "Makes a heartwarming centerpiece for living rooms & altars"
            ),
            packageContents = listOf("1 Hand-Painted Radha Krishna with Cow Idol"),
            imageRes = R.drawable.prod_radha_krishna_kamdhenu_idol
        ),
        item(
            id = "prod_up_55",
            name = "Shri Ganeshay Namah 24K Gold-Plated Pocket Yantra & Mantra Card",
            category = MainCategoryType.SPIRITUAL_GIFTS,
            subcategory = "Auspicious Return Gifts",
            brand = "VedicAura",
            price = 129,
            mrp = 249,
            rating = 4.8f,
            reviewCount = 315,
            shortDesc = "Wallet-sized 24K gold-plated Shri Ganesh Yantra & Mantra blessing card for pockets, lockers & return gifts.",
            fullDesc = "Carry Lord Ganesha's auspicious blessings wherever you go. Precision-embossed 24K gold-plated pocket yantra card sealed in a clear protective sleeve—ideal for wallets, cash registers, and wedding/puja return favors.",
            specs = mapOf(
                "Finish" to "24K Gold-Plated Embossed Metal Foil",
                "Size" to "Standard Wallet Card (8.5 x 5.5 cm)",
                "Use" to "Wallet, Cash Box, Study Desk & Return Gifting"
            ),
            materialAndDimensions = "24K Gold-Plated Card • 8.5 x 5.5 cm • Protective Sleeve",
            benefits = listOf(
                "Fits effortlessly in any wallet, purse or cash locker",
                "Thoughtful, budget-friendly auspicious return gift",
                "Protective laminated cover prevents scratches"
            ),
            packageContents = listOf("1 24K Gold-Plated Shri Ganeshay Namah Pocket Yantra Card"),
            imageRes = R.drawable.prod_ganesh_gold_pocket_yantra
        )
    )
}
