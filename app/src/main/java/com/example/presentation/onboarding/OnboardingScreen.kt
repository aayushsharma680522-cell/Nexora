package com.example.presentation.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.NexoraBackdrop
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraGradientButton
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val imageRes: Int,
    val badge: String,
    val title: String,
    val description: String
)

private val pages = listOf(
    OnboardingPage(
        imageRes = R.drawable.img_onboarding_universe,
        badge = "WELCOME TO NEXORA",
        title = "Your Digital Universe in One Place",
        description = "Replace cluttered apps with one sleek obsidian hub for notes, tasks, discovery, and daily clarity."
    ),
    OnboardingPage(
        imageRes = R.drawable.img_onboarding_ai,
        badge = "GEMINI AI ASSISTANT",
        title = "Think Faster with Real AI",
        description = "Stream intelligent answers for coding, studying, writing, and brainstorming — with full Markdown formatting and history."
    ),
    OnboardingPage(
        imageRes = R.drawable.img_onboarding_tools,
        badge = "15 SMART TOOLS",
        title = "Built for Everyday Momentum",
        description = "Scientific calculator, live QR scanner & generator, unit converter, password fortress, stopwatch, timer, voice tools, and more."
    )
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    NexoraBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NEXORA",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan
                )
                if (!isLast) {
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                val page = pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    NexoraGlassCard(
                        cornerRadius = 28.dp,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val previewPainter = if (LocalInspectionMode.current) painterResource(page.imageRes) else null
                        AsyncImage(
                            model = page.imageRes,
                            contentDescription = page.title,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = page.badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { idx ->
                    val width by animateDpAsState(
                        targetValue = if (pagerState.currentPage == idx) 28.dp else 8.dp,
                        animationSpec = spring(dampingRatio = 0.7f),
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == idx) ElectricCyan
                                else CosmicViolet.copy(alpha = 0.35f)
                            )
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            NexoraGradientButton(
                text = if (isLast) "Get Started" else "Next",
                onClick = {
                    if (isLast) {
                        onFinish()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = if (isLast) "onboarding_get_started" else "onboarding_next"
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
