package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.mock.MockServices
import com.example.data.model.PanditApplication
import com.example.ui.components.CatalogImage
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private val defaultPujaAndKathaSkills = listOf(
    "Griha Pravesh",
    "Satyanarayan Katha",
    "Rudrabhishek",
    "Bhagwat Katha",
    "Sundarkand Path",
    "Vastu Shanti",
    "Vivah Sanskar",
    "Mundan Sanskar",
    "Namkaran",
    "Navgraha Shanti",
    "Maha Mrityunjaya Jaap",
    "Gayatri Havan",
    "Lakshmi Puja",
    "Durga Saptashati",
    "Hanuman Chalisa Path"
)

private val defaultPanditLanguages = listOf(
    "Hindi",
    "Sanskrit",
    "English",
    "Marathi",
    "Gujarati",
    "Punjabi",
    "Bengali",
    "Rajasthani",
    "Bhojpuri",
    "Tamil",
    "Telugu",
    "Kannada"
)

private val timeSlotOptions = listOf(
    "05:00 AM", "06:00 AM", "07:00 AM", "08:00 AM", "09:00 AM",
    "10:00 AM", "11:00 AM", "12:00 PM", "02:00 PM", "04:00 PM",
    "06:00 PM", "07:00 PM", "08:00 PM", "09:00 PM", "10:00 PM"
)

private val dobDays = (1..31).map { it.toString().padStart(2, '0') }
private val dobMonths = listOf(
    "01" to "Jan", "02" to "Feb", "03" to "Mar", "04" to "Apr",
    "05" to "May", "06" to "Jun", "07" to "Jul", "08" to "Aug",
    "09" to "Sep", "10" to "Oct", "11" to "Nov", "12" to "Dec"
)
private val dobYears = (2006 downTo 1945).map { it.toString() }

private suspend fun encodePanditProfilePhotoToDataUri(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@runCatching null
            val original = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                ?: return@runCatching null
            val maxDim = 480
            val scale = minOf(
                maxDim.toFloat() / original.width.coerceAtLeast(1),
                maxDim.toFloat() / original.height.coerceAtLeast(1),
                1f
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }
            val out = ByteArrayOutputStream()
            var quality = 76
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            while (out.size() > 160_000 && quality > 35) {
                out.reset()
                quality -= 12
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            }
            if (scaled !== original) scaled.recycle()
            original.recycle()
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        }.getOrNull()
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PanditRegistrationFormCard(
    existingApplication: PanditApplication?,
    isSignedIn: Boolean,
    defaultEmail: String,
    defaultMobile: String,
    isSubmitting: Boolean,
    serverError: String? = null,
    onSubmit: (application: PanditApplication, newPassword: String?) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var firstName by remember(existingApplication) { mutableStateOf(existingApplication?.firstName.orEmpty()) }
    var lastName by remember(existingApplication) { mutableStateOf(existingApplication?.lastName.orEmpty()) }
    var dobDay by remember(existingApplication) { mutableStateOf(existingApplication?.dobDay?.ifBlank { "01" } ?: "01") }
    var dobMonth by remember(existingApplication) { mutableStateOf(existingApplication?.dobMonth?.ifBlank { "01" } ?: "01") }
    var dobYear by remember(existingApplication) { mutableStateOf(existingApplication?.dobYear?.ifBlank { "1990" } ?: "1990") }
    var gender by remember(existingApplication) { mutableStateOf(existingApplication?.gender?.ifBlank { "Male" } ?: "Male") }
    var mobile by remember(existingApplication, defaultMobile) {
        val raw = existingApplication?.mobile?.ifBlank { defaultMobile } ?: defaultMobile
        mutableStateOf(raw.filter(Char::isDigit).takeLast(10))
    }
    var whatsappNumber by remember(existingApplication) {
        mutableStateOf(existingApplication?.whatsappNumber.orEmpty().filter(Char::isDigit).takeLast(10))
    }
    var sameAsMobile by remember { mutableStateOf(existingApplication?.whatsappNumber.isNullOrBlank()) }
    var email by remember(existingApplication, defaultEmail) {
        mutableStateOf(existingApplication?.email?.ifBlank { defaultEmail } ?: defaultEmail)
    }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var qualification by remember(existingApplication) { mutableStateOf(existingApplication?.qualification.orEmpty()) }
    var experienceYearsText by remember(existingApplication) {
        mutableStateOf((existingApplication?.experienceYears ?: 5).toString())
    }
    var startingPriceText by remember(existingApplication) {
        mutableStateOf((existingApplication?.startingPrice ?: 2100).toString())
    }

    var selectedSkills by remember(existingApplication) {
        mutableStateOf(existingApplication?.skills?.ifEmpty { listOf("Griha Pravesh", "Satyanarayan Katha") }
            ?: listOf("Griha Pravesh", "Satyanarayan Katha"))
    }
    var customSkillInput by remember { mutableStateOf("") }

    var selectedLanguages by remember(existingApplication) {
        mutableStateOf(existingApplication?.languages?.ifEmpty { listOf("Hindi", "Sanskrit") }
            ?: listOf("Hindi", "Sanskrit"))
    }
    var customLanguageInput by remember { mutableStateOf("") }

    var currentLocation by remember(existingApplication) { mutableStateOf(existingApplication?.currentLocation.orEmpty()) }
    var hasManuallyEditedLocation by remember(existingApplication) {
        mutableStateOf(!existingApplication?.currentLocation.isNullOrBlank())
    }
    var city by remember(existingApplication) { mutableStateOf(existingApplication?.city.orEmpty()) }
    var stateName by remember(existingApplication) {
        mutableStateOf(existingApplication?.state?.ifBlank { "Uttar Pradesh" } ?: "Uttar Pradesh")
    }
    var fullAddress by remember(existingApplication) { mutableStateOf(existingApplication?.address.orEmpty()) }

    var availableFrom by remember(existingApplication) {
        mutableStateOf(existingApplication?.availableFromTime?.ifBlank { "06:00 AM" } ?: "06:00 AM")
    }
    var availableTo by remember(existingApplication) {
        mutableStateOf(existingApplication?.availableToTime?.ifBlank { "09:00 PM" } ?: "09:00 PM")
    }
    var availabilityNote by remember(existingApplication) {
        mutableStateOf(existingApplication?.availabilityTimeFrame?.ifBlank { "All Days • Morning & Evening Muhurat" } ?: "All Days • Morning & Evening Muhurat")
    }

    var bio by remember(existingApplication) { mutableStateOf(existingApplication?.bio.orEmpty()) }
    var profileImageUrl by remember(existingApplication) { mutableStateOf(existingApplication?.profileImageUrl.orEmpty()) }
    var isEncodingPhoto by remember { mutableStateOf(false) }

    // Optional Bank & UPI section (Admin can also add/edit/verify from Backend Panel)
    var showBankSection by remember { mutableStateOf(false) }
    var bankHolderName by remember(existingApplication) { mutableStateOf(existingApplication?.bankAccountHolderName.orEmpty()) }
    var bankName by remember(existingApplication) { mutableStateOf(existingApplication?.bankName.orEmpty()) }
    var bankAccountNumber by remember(existingApplication) { mutableStateOf(existingApplication?.bankAccountNumber.orEmpty()) }
    var bankIfscCode by remember(existingApplication) { mutableStateOf(existingApplication?.bankIfscCode.orEmpty()) }
    var upiId by remember(existingApplication) { mutableStateOf(existingApplication?.upiId.orEmpty()) }

    var dayExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }
    var stateExpanded by remember { mutableStateOf(false) }
    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }

    var validationError by remember { mutableStateOf<String?>(null) }

    val bioWordCount = remember(bio) {
        bio.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isEncodingPhoto = true
                val encoded = encodePanditProfilePhotoToDataUri(context, uri)
                if (encoded != null) {
                    profileImageUrl = encoded
                    validationError = null
                } else {
                    validationError = "Could not load selected image. Please try another photo."
                }
                isEncodingPhoto = false
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pandit_registration_form_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.2.dp, GoldenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (existingApplication != null) "Update Pandit Ji Profile" else "New Pandit Ji Registration",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fill your real Vedic details — Admin will verify and publish you LIVE",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
                if (onCancel != null) {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Registration Form", tint = MutedText)
                    }
                }
            }

            HorizontalDivider(color = DividerWarm)

            // 1. PROFILE IMAGE UPLOAD
            Text("Profile Photo (Upload Image)", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarmCream)
                    .border(1.dp, GoldenBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SaffronSoft)
                        .border(2.dp, GoldenAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (profileImageUrl.isNotBlank()) {
                        CatalogImage(
                            imageUrl = profileImageUrl,
                            fallbackRes = R.drawable.img_pandit_portrait,
                            contentDescription = "Pandit Ji Profile Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Icon(Icons.Outlined.AddAPhoto, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(28.dp))
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (profileImageUrl.isNotBlank()) "Photo Selected & Ready" else "Upload Your Clear Photo",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isEncodingPhoto && !isSubmitting,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("pandit_upload_photo_button")
                        ) {
                            if (isEncodingPhoto) {
                                CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = PureWhite)
                            } else {
                                Icon(Icons.Filled.Upload, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(if (profileImageUrl.isNotBlank()) "Change Photo" else "Upload Photo", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (profileImageUrl.isNotBlank()) {
                            TextButton(onClick = { profileImageUrl = "" }) {
                                Text("Remove", color = WishlistRed, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // 2. PERSONAL DETAILS (First Name, Last Name, DOB, Gender)
            Text("Personal Information", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; validationError = null },
                    label = { Text("First Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("pandit_reg_first_name")
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; validationError = null },
                    label = { Text("Last Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("pandit_reg_last_name")
                )
            }

            // Date of Birth (Day / Month / Year)
            Text("Date of Birth (Date / Month / Year) *", style = MaterialTheme.typography.labelLarge, color = DarkText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = dayExpanded,
                    onExpandedChange = { dayExpanded = it },
                    modifier = Modifier.weight(0.9f)
                ) {
                    OutlinedTextField(
                        value = dobDay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Date") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = dayExpanded, onDismissRequest = { dayExpanded = false }) {
                        dobDays.forEach { d ->
                            DropdownMenuItem(text = { Text(d) }, onClick = { dobDay = d; dayExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = monthExpanded,
                    onExpandedChange = { monthExpanded = it },
                    modifier = Modifier.weight(1.05f)
                ) {
                    val monthLabel = dobMonths.find { it.first == dobMonth }?.second ?: dobMonth
                    OutlinedTextField(
                        value = monthLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Month") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = monthExpanded, onDismissRequest = { monthExpanded = false }) {
                        dobMonths.forEach { (code, label) ->
                            DropdownMenuItem(text = { Text("$code - $label") }, onClick = { dobMonth = code; monthExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = yearExpanded,
                    onExpandedChange = { yearExpanded = it },
                    modifier = Modifier.weight(1.1f)
                ) {
                    OutlinedTextField(
                        value = dobYear,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Year") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = yearExpanded, onDismissRequest = { yearExpanded = false }) {
                        dobYears.forEach { y ->
                            DropdownMenuItem(text = { Text(y) }, onClick = { dobYear = y; yearExpanded = false })
                        }
                    }
                }
            }

            // Gender
            Text("Gender *", style = MaterialTheme.typography.labelLarge, color = DarkText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Male", "Female", "Other").forEach { g ->
                    FilterChip(
                        selected = gender == g,
                        onClick = { gender = g },
                        label = { Text(g) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            // 3. CONTACT & LOGIN CREDENTIALS
            Text("Contact & Login Details", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = mobile,
                onValueChange = {
                    if (it.length <= 10 && it.all(Char::isDigit)) {
                        mobile = it
                        if (sameAsMobile) whatsappNumber = it
                        validationError = null
                    }
                },
                label = { Text("Mobile Number *") },
                prefix = { Text("+91 ") },
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = DeepMaroon) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_reg_mobile")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = sameAsMobile,
                    onCheckedChange = {
                        sameAsMobile = it
                        if (it) whatsappNumber = mobile
                    },
                    colors = CheckboxDefaults.colors(checkedColor = DeepMaroon)
                )
                Text("WhatsApp Number is same as Mobile Number", style = MaterialTheme.typography.bodySmall, color = DarkText)
            }

            OutlinedTextField(
                value = if (sameAsMobile) mobile else whatsappNumber,
                onValueChange = {
                    if (it.length <= 10 && it.all(Char::isDigit)) {
                        sameAsMobile = false
                        whatsappNumber = it
                        validationError = null
                    }
                },
                label = { Text("WhatsApp Number *") },
                prefix = { Text("+91 ") },
                leadingIcon = { Icon(Icons.Outlined.Chat, contentDescription = null, tint = SuccessGreen) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_reg_whatsapp")
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; validationError = null },
                label = { Text("Gmail / Email ID *") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = DeepMaroon) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_reg_email")
            )

            if (!isSignedIn) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; validationError = null },
                    label = { Text("Create Password for Pandit Login *") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = DeepMaroon) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Toggle password")
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pandit_reg_password")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; validationError = null },
                    label = { Text("Confirm Password *") },
                    leadingIcon = { Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = DeepMaroon) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pandit_reg_confirm_password")
                )
            }

            // 4. VEDIC QUALIFICATION, EXPERIENCE, SKILLS & PUJAS/KATHAS
            Text("Vedic Qualification, Experience & Pujas", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = qualification,
                onValueChange = { qualification = it; validationError = null },
                label = { Text("Vedic Qualification (e.g., Acharya, Shastri, Jyotish) *") },
                leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null, tint = DeepMaroon) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_reg_qualification")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = experienceYearsText,
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) experienceYearsText = it },
                    label = { Text("Experience (Years) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("pandit_reg_experience")
                )
                OutlinedTextField(
                    value = startingPriceText,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) startingPriceText = it },
                    label = { Text("Starting Dakshina (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Pujas, Kathas & Skills You Perform *", style = MaterialTheme.typography.labelLarge, color = DarkText)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (defaultPujaAndKathaSkills + selectedSkills).distinct().forEach { skill ->
                    val active = skill in selectedSkills
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedSkills = if (active) selectedSkills - skill else selectedSkills + skill
                        },
                        label = { Text(skill, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customSkillInput,
                    onValueChange = { customSkillInput = it },
                    label = { Text("Add Custom Puja / Katha / Skill") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = {
                        val trimmed = customSkillInput.trim()
                        if (trimmed.isNotBlank() && trimmed !in selectedSkills) {
                            selectedSkills = selectedSkills + trimmed
                            customSkillInput = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = SaffronSoft, contentColor = DeepMaroon)
                ) {
                    Text("+ Add", fontWeight = FontWeight.Bold)
                }
            }

            // Languages
            Text("Languages Spoken *", style = MaterialTheme.typography.labelLarge, color = DarkText)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (defaultPanditLanguages + selectedLanguages).distinct().forEach { lang ->
                    val active = lang in selectedLanguages
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedLanguages = if (active) selectedLanguages - lang else selectedLanguages + lang
                        },
                        label = { Text(lang, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PremiumSaffron,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customLanguageInput,
                    onValueChange = { customLanguageInput = it },
                    label = { Text("Add Other Language") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = {
                        val trimmed = customLanguageInput.trim()
                        if (trimmed.isNotBlank() && trimmed !in selectedLanguages) {
                            selectedLanguages = selectedLanguages + trimmed
                            customLanguageInput = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = SaffronSoft, contentColor = DeepMaroon)
                ) {
                    Text("+ Add", fontWeight = FontWeight.Bold)
                }
            }

            // 5. LOCATION, ADDRESS & AVAILABILITY TIME FRAME
            Text("Location, Address & Availability Time Frame", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = {
                        city = it
                        if (!hasManuallyEditedLocation) {
                            currentLocation = it
                        }
                        validationError = null
                    },
                    label = { Text("City *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("pandit_reg_city")
                )
                ExposedDropdownMenuBox(
                    expanded = stateExpanded,
                    onExpandedChange = { stateExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = stateName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("State *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }) {
                        MockServices.indianStates.forEach { st ->
                            DropdownMenuItem(text = { Text(st) }, onClick = { stateName = st; stateExpanded = false })
                        }
                    }
                }
            }

            OutlinedTextField(
                value = currentLocation,
                onValueChange = {
                    currentLocation = it
                    hasManuallyEditedLocation = it.isNotBlank()
                    validationError = null
                },
                label = { Text("Current Location / Service Area (Shown to Devotees) *") },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = DeepMaroon) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_reg_location")
            )

            OutlinedTextField(
                value = fullAddress,
                onValueChange = { fullAddress = it; validationError = null },
                label = { Text("Complete Address *") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_reg_address")
            )

            Text("Daily Availability Time Frame *", style = MaterialTheme.typography.labelLarge, color = DarkText)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = fromExpanded,
                    onExpandedChange = { fromExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = availableFrom,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Available From") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fromExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = fromExpanded, onDismissRequest = { fromExpanded = false }) {
                        timeSlotOptions.forEach { t ->
                            DropdownMenuItem(text = { Text(t) }, onClick = { availableFrom = t; fromExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = toExpanded,
                    onExpandedChange = { toExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = availableTo,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Available Until") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = toExpanded, onDismissRequest = { toExpanded = false }) {
                        timeSlotOptions.forEach { t ->
                            DropdownMenuItem(text = { Text(t) }, onClick = { availableTo = t; toExpanded = false })
                        }
                    }
                }
            }

            OutlinedTextField(
                value = availabilityNote,
                onValueChange = { availabilityNote = it },
                label = { Text("Availability Days / Time Note (e.g., Mon–Sun, Morning & Evening)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // 6. BIO (Optional, supports 1,000+ words with NO restrictive cap)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Bio / About Yourself (Optional)", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                Text("$bioWordCount words (1000+ words supported)", style = MaterialTheme.typography.labelSmall, color = MutedText)
            }
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Write about your Gurukul lineage, pujas, kathas & experience (Optional)") },
                minLines = 4,
                maxLines = 12,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("pandit_reg_bio")
            )

            // 7. OPTIONAL BANK / UPI DETAILS (Private — Admin can also add/verify from Backend)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarmCream,
                border = BorderStroke(1.dp, GoldenBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showBankSection = !showBankSection }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Bank Account & UPI Details (Optional)", style = MaterialTheme.typography.titleSmall, color = DeepMaroon, fontWeight = FontWeight.Bold)
                            Text("Private — only Admin sees this. Admin can also add or verify your Bank/UPI after approval.", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                    }
                    Icon(if (showBankSection) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = DeepMaroon)
                }
            }

            if (showBankSection) {
                OutlinedTextField(
                    value = bankHolderName,
                    onValueChange = { bankHolderName = it },
                    label = { Text("Account Holder Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankAccountNumber,
                    onValueChange = { if (it.length <= 24 && it.all(Char::isDigit)) bankAccountNumber = it },
                    label = { Text("Bank Account Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bankIfscCode,
                        onValueChange = { if (it.length <= 11) bankIfscCode = it.uppercase() },
                        label = { Text("IFSC Code") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("UPI ID (Optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val displayError = validationError ?: serverError
            if (!displayError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WishlistRed.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, WishlistRed.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = displayError,
                        style = MaterialTheme.typography.bodySmall,
                        color = WishlistRed,
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val cleanFirst = firstName.trim()
                    val cleanLast = lastName.trim()
                    val cleanEmail = email.trim()
                    val cleanMobile = mobile.filter(Char::isDigit).takeLast(10)
                    val cleanWhatsapp = if (sameAsMobile) cleanMobile else whatsappNumber.filter(Char::isDigit).takeLast(10)
                    val cleanCity = city.trim()
                    val rawLoc = currentLocation.trim()
                    val cleanLoc = if (rawLoc.length >= 2) rawLoc else listOf(cleanCity, stateName).filter { it.isNotBlank() }.joinToString(", ")
                    val cleanIfsc = bankIfscCode.trim().uppercase()

                    when {
                        cleanFirst.isBlank() -> validationError = "Please enter your First Name."
                        cleanLast.isBlank() -> validationError = "Please enter your Last Name."
                        cleanMobile.length != 10 -> validationError = "Please enter a valid 10-digit Mobile Number."
                        cleanWhatsapp.length != 10 -> validationError = "Please enter a valid 10-digit WhatsApp Number."
                        !cleanEmail.contains("@") -> validationError = "Please enter a valid Gmail / Email ID."
                        !isSignedIn && password.length < 6 -> validationError = "Please create a password (at least 6 characters)."
                        !isSignedIn && password != confirmPassword -> validationError = "Passwords do not match."
                        qualification.trim().isBlank() -> validationError = "Please enter your Vedic Qualification."
                        selectedSkills.isEmpty() -> validationError = "Please select at least one Puja / Katha / Skill."
                        selectedLanguages.isEmpty() -> validationError = "Please select at least one Language."
                        cleanCity.isBlank() -> validationError = "Please enter your City."
                        fullAddress.trim().isBlank() -> validationError = "Please enter your complete Address."
                        cleanIfsc.isNotBlank() && !cleanIfsc.matches(Regex("^[A-Z]{4}0[A-Z0-9]{6}$")) ->
                            validationError = "Please enter a valid 11-character IFSC Code (e.g., SBIN0001234)."
                        else -> {
                            validationError = null
                            val timeFrameText = "$availableFrom to $availableTo" +
                                if (availabilityNote.isNotBlank()) " • ${availabilityNote.trim()}" else ""
                            val app = PanditApplication(
                                firstName = cleanFirst,
                                lastName = cleanLast,
                                dateOfBirth = "$dobDay/$dobMonth/$dobYear",
                                dobDay = dobDay,
                                dobMonth = dobMonth,
                                dobYear = dobYear,
                                gender = gender,
                                mobile = cleanMobile,
                                whatsappNumber = cleanWhatsapp,
                                email = cleanEmail,
                                qualification = qualification.trim(),
                                experienceYears = experienceYearsText.toIntOrNull() ?: 5,
                                skills = selectedSkills,
                                languages = selectedLanguages,
                                currentLocation = cleanLoc,
                                city = cleanCity,
                                state = stateName,
                                address = fullAddress.trim(),
                                availableFromTime = availableFrom,
                                availableToTime = availableTo,
                                availabilityTimeFrame = timeFrameText,
                                bio = bio.trim(),
                                profileImageUrl = profileImageUrl,
                                startingPrice = startingPriceText.toIntOrNull() ?: 2100,
                                bankAccountHolderName = bankHolderName.trim().ifBlank { "$cleanFirst $cleanLast" },
                                bankName = bankName.trim(),
                                bankAccountNumber = bankAccountNumber.trim(),
                                bankIfscCode = cleanIfsc,
                                upiId = upiId.trim()
                            )
                            onSubmit(app, if (!isSignedIn) password else null)
                        }
                    }
                },
                enabled = !isSubmitting && !isEncodingPhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("pandit_reg_submit_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.4.dp, color = PureWhite)
                } else {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = GoldenAccent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Submit Pandit Ji Registration", color = PureWhite, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
