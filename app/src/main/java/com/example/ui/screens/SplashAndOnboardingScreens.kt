package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinish: () -> Unit
) {
    val scale = remember { Animatable(0.88f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(700))
        }
        delay(1750)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(IvoryWhite, WarmCream, IvoryWhite)
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Subtle sacred golden geometric halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            drawCircle(
                color = GoldenAccent.copy(alpha = 0.14f),
                radius = size.minDimension * 0.42f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = PremiumSaffron.copy(alpha = 0.09f),
                radius = size.minDimension * 0.48f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = PureWhite,
                border = BorderStroke(1.5.dp, GoldenBorder),
                shadowElevation = 6.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_brand_logo),
                    contentDescription = "The Spiritual Shop Official Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1.42f)
                        .padding(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = stringResource(id = R.string.app_tagline),
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = DeepMaroon,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SaffronSoft,
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Text(
                    text = "PAN INDIA SPIRITUAL MARKETPLACE",
                    style = MaterialTheme.typography.labelSmall,
                    color = PremiumSaffron,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private data class OnboardingPageData(
    val eyebrow: String,
    val heading: String,
    val hindiDescription: String,
    @DrawableRes val imageRes: Int
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPageData(
                eyebrow = "SPIRITUAL SHOPPING",
                heading = "Everything for Your Puja",
                hindiDescription = "पूजा-पाठ और धार्मिक अनुष्ठानों के लिए सभी आवश्यक सामग्री अब एक ही जगह।",
                imageRes = R.drawable.img_puja_samagri
            ),
            OnboardingPageData(
                eyebrow = "PANDIT JI BOOKING",
                heading = "Book Experienced Pandits",
                hindiDescription = "घर, मंदिर या किसी विशेष अवसर पर पूजा और कथा कराने के लिए अनुभवी पंडित जी बुक करें।",
                imageRes = R.drawable.img_pandit_puja
            ),
            OnboardingPageData(
                eyebrow = "EXPERT CONSULTANCY",
                heading = "Spiritual Guidance & Consultancy",
                hindiDescription = "ज्योतिष, न्यूमरोलॉजी और अन्य आध्यात्मिक सेवाओं के लिए विशेषज्ञों से परामर्श प्राप्त करें।",
                imageRes = R.drawable.img_consultancy_astrology
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = IvoryWhite
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_brand_logo),
                    contentDescription = "The Spiritual Shop Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(42.dp)
                )
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { index ->
                val page = pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.1f),
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.5.dp, GoldenBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = page.imageRes),
                            contentDescription = page.heading,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SaffronSoft,
                        border = BorderStroke(1.dp, GoldenBorder)
                    ) {
                        Text(
                            text = page.eyebrow,
                            style = MaterialTheme.typography.labelSmall,
                            color = PremiumSaffron,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = page.heading,
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepMaroon,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = page.hindiDescription,
                        fontFamily = DevanagariFontFamily,
                        fontSize = 15.5.sp,
                        lineHeight = 25.sp,
                        color = MutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            // Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                repeat(pages.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) DeepMaroon else GoldenBorder)
                    )
                }
            }

            val isLastPage = pagerState.currentPage == pages.lastIndex
            Button(
                onClick = {
                    if (isLastPage) {
                        onFinished()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag(if (isLastPage) "onboarding_get_started_button" else "onboarding_next_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLastPage) DeepMaroon else PremiumSaffron
                )
            ) {
                Text(
                    text = if (isLastPage) stringResource(R.string.onboarding_get_started) else stringResource(R.string.onboarding_next),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
