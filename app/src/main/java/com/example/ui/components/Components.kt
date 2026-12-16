package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccentFlagStyle
import com.example.ui.theme.BorderLavender
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import kotlin.math.cos
import kotlin.math.sin

enum class BottomTab {
    HOME, STUDIO, VOICES, PROFILE
}

val PurpleGradientBrush = Brush.horizontalGradient(
    colors = listOf(BrandPurple, BrandViolet)
)

val VerticalPurpleGradientBrush = Brush.verticalGradient(
    colors = listOf(BrandViolet, BrandPurpleDark)
)

@Composable
fun ProBadgePill(
    isPro: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = GoldBadgeBg,
        shadowElevation = 2.dp,
        modifier = modifier
            .height(34.dp)
            .testTag("pro_badge_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "Pro",
                tint = InkPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isPro) "Pro" else "Pro",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = InkPrimary
            )
        }
    }
}

@Composable
fun AccentTopBar(
    title: String? = null,
    showMenu: Boolean = false,
    showBack: Boolean = false,
    showProBadge: Boolean = false,
    trailingIcon: (@Composable () -> Unit)? = null,
    onMenuClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onProClick: () -> Unit = {},
    isDarkBackground: Boolean = false
) {
    val contentTint = if (isDarkBackground) Color.White else InkPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(56.dp), contentAlignment = Alignment.CenterStart) {
            when {
                showMenu -> IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("top_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open menu",
                        tint = contentTint,
                        modifier = Modifier.size(26.dp)
                    )
                }
                showBack -> IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Go back",
                        tint = contentTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = contentTint,
                    textAlign = TextAlign.Center
                )
            }
        }

        Box(modifier = Modifier.width(76.dp), contentAlignment = Alignment.CenterEnd) {
            when {
                showProBadge -> ProBadgePill(onClick = onProClick)
                trailingIcon != null -> trailingIcon()
            }
        }
    }
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    showPlayTriangle: Boolean = true,
    enabled: Boolean = true,
    testTag: String = "primary_gradient_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(50),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(50), spotColor = BrandPurple)
            .clip(RoundedCornerShape(50))
            .background(PurpleGradientBrush)
            .testTag(testTag)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Generating Speech...",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                if (showPlayTriangle) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PurpleCirclePlayButton(
    isPlaying: Boolean,
    isLoading: Boolean = false,
    size: Dp = 40.dp,
    onClick: () -> Unit,
    testTag: String = "circle_play_button",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(VerticalPurpleGradientBrush)
            .clickable(enabled = !isLoading, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(size * 0.48f)
            )
        } else {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                tint = Color.White,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@Composable
fun AccentBottomBar(
    activeTab: BottomTab?,
    onSelectHome: () -> Unit,
    onSelectStudio: () -> Unit,
    onCenterCreate: () -> Unit,
    onSelectVoices: () -> Unit,
    onSelectProfile: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 12.dp,
        border = BorderStroke(0.5.dp, BorderLavender),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "Home",
                selected = activeTab == BottomTab.HOME,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                onClick = onSelectHome,
                testTag = "nav_home"
            )
            BottomNavItem(
                label = "Studio",
                selected = activeTab == BottomTab.STUDIO,
                selectedIcon = Icons.Rounded.Mic,
                unselectedIcon = Icons.Outlined.Mic,
                onClick = onSelectStudio,
                testTag = "nav_studio"
            )
            // Center elevated-look purple "+" button
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(6.dp, CircleShape, spotColor = BrandPurple)
                    .clip(CircleShape)
                    .background(VerticalPurpleGradientBrush)
                    .clickable(onClick = onCenterCreate)
                    .testTag("nav_center_add"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "New voice generation",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            BottomNavItem(
                label = "Voices",
                selected = activeTab == BottomTab.VOICES,
                selectedIcon = Icons.Rounded.Group,
                unselectedIcon = Icons.Outlined.Group,
                onClick = onSelectVoices,
                testTag = "nav_voices"
            )
            BottomNavItem(
                label = "Profile",
                selected = activeTab == BottomTab.PROFILE,
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                onClick = onSelectProfile,
                testTag = "nav_profile"
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val tint = if (selected) BrandPurple else InkSecondary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = tint
        )
    }
}

@Composable
fun InteractiveWaveformBars(
    bars: List<Float>,
    progressFraction: Float,
    activeColor: Color = BrandPurple,
    inactiveColor: Color = Color(0xFFD6CCFA),
    onSeek: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .then(
                if (onSeek != null) {
                    Modifier.pointerInput(bars.size) {
                        detectTapGestures { offset ->
                            if (size.width > 0) {
                                onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        val count = bars.size.coerceAtLeast(1)
        val totalW = size.width
        val totalH = size.height
        val slotW = totalW / count
        val barW = (slotW * 0.56f).coerceAtLeast(2.dp.toPx())
        val corner = CornerRadius(barW / 2f, barW / 2f)

        bars.forEachIndexed { index, amp ->
            val fraction = (index + 0.5f) / count.toFloat()
            val color = if (fraction <= progressFraction) activeColor else inactiveColor
            val barH = (totalH * amp.coerceIn(0.14f, 1f)).coerceAtLeast(4.dp.toPx())
            val x = index * slotW + (slotW - barW) / 2f
            val y = (totalH - barH) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = corner
            )
        }
    }
}

@Composable
fun AccentFlagCircle(
    flagStyle: AccentFlagStyle,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .border(1.5.dp, Color.White, CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val circlePath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
            }
            clipPath(circlePath) {
                when (flagStyle) {
                    AccentFlagStyle.UK -> {
                        drawRect(Color(0xFF012169))
                        // White diagonals
                        drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.2f)
                        drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.2f)
                        // Red diagonals
                        drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.09f)
                        drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.09f)
                        // White cross
                        drawRect(Color.White, topLeft = Offset(w * 0.37f, 0f), size = Size(w * 0.26f, h))
                        drawRect(Color.White, topLeft = Offset(0f, h * 0.37f), size = Size(w, h * 0.26f))
                        // Red cross
                        drawRect(Color(0xFFC8102E), topLeft = Offset(w * 0.42f, 0f), size = Size(w * 0.16f, h))
                        drawRect(Color(0xFFC8102E), topLeft = Offset(0f, h * 0.42f), size = Size(w, h * 0.16f))
                    }
                    AccentFlagStyle.US -> {
                        val stripeH = h / 7f
                        for (i in 0 until 7) {
                            drawRect(
                                color = if (i % 2 == 0) Color(0xFFB22234) else Color.White,
                                topLeft = Offset(0f, i * stripeH),
                                size = Size(w, stripeH + 1f)
                            )
                        }
                        drawRect(
                            color = Color(0xFF3C3B6E),
                            topLeft = Offset(0f, 0f),
                            size = Size(w * 0.52f, h * 0.56f)
                        )
                        val dotR = w * 0.025f
                        for (row in 0..2) {
                            for (col in 0..2) {
                                drawCircle(
                                    color = Color.White,
                                    radius = dotR,
                                    center = Offset(w * (0.14f + col * 0.12f), h * (0.14f + row * 0.13f))
                                )
                            }
                        }
                    }
                    AccentFlagStyle.NIGERIA -> {
                        val third = w / 3f
                        drawRect(Color(0xFF008751), Offset(0f, 0f), Size(third + 1f, h))
                        drawRect(Color.White, Offset(third, 0f), Size(third + 1f, h))
                        drawRect(Color(0xFF008751), Offset(third * 2f, 0f), Size(third + 1f, h))
                    }
                    AccentFlagStyle.GHANA -> {
                        val third = h / 3f
                        drawRect(Color(0xFFCF0921), Offset(0f, 0f), Size(w, third + 1f))
                        drawRect(Color(0xFFFCD20F), Offset(0f, third), Size(w, third + 1f))
                        drawRect(Color(0xFF006B3F), Offset(0f, third * 2f), Size(w, third + 1f))
                        drawStar(Offset(w / 2f, h / 2f), w * 0.14f, Color.Black)
                    }
                    AccentFlagStyle.KENYA -> {
                        val third = h / 3f
                        drawRect(Color.Black, Offset(0f, 0f), Size(w, third))
                        drawRect(Color(0xFFBB0000), Offset(0f, third), Size(w, third))
                        drawRect(Color(0xFF006600), Offset(0f, third * 2f), Size(w, third))
                        drawRect(Color.White, Offset(0f, third - 2f), Size(w, 4f))
                        drawRect(Color.White, Offset(0f, third * 2f - 2f), Size(w, 4f))
                        drawOval(Color(0xFFBB0000), Offset(w * 0.38f, h * 0.28f), Size(w * 0.24f, h * 0.44f))
                    }
                    AccentFlagStyle.SOUTH_AFRICA -> {
                        drawRect(Color(0xFFE03C31), Offset(0f, 0f), Size(w, h * 0.5f))
                        drawRect(Color(0xFF001489), Offset(0f, h * 0.5f), Size(w, h * 0.5f))
                        drawRect(Color(0xFF007749), Offset(0f, h * 0.38f), Size(w, h * 0.24f))
                        val triangle = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.48f, h * 0.5f)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(triangle, Color(0xFF007749))
                        val inner = Path().apply {
                            moveTo(0f, h * 0.18f)
                            lineTo(w * 0.30f, h * 0.5f)
                            lineTo(0f, h * 0.82f)
                            close()
                        }
                        drawPath(inner, Color.Black)
                    }
                    AccentFlagStyle.INDIA -> {
                        val third = h / 3f
                        drawRect(Color(0xFFFF9933), Offset(0f, 0f), Size(w, third + 1f))
                        drawRect(Color.White, Offset(0f, third), Size(w, third + 1f))
                        drawRect(Color(0xFF138808), Offset(0f, third * 2f), Size(w, third + 1f))
                        drawCircle(Color(0xFF000080), radius = w * 0.12f, center = Offset(w / 2f, h / 2f))
                    }
                    AccentFlagStyle.AUSTRALIA -> {
                        drawRect(Color(0xFF00008B))
                        drawStar(Offset(w * 0.28f, h * 0.65f), w * 0.12f, Color.White)
                        drawStar(Offset(w * 0.72f, h * 0.30f), w * 0.08f, Color.White)
                        drawStar(Offset(w * 0.78f, h * 0.60f), w * 0.08f, Color.White)
                    }
                    AccentFlagStyle.CANADA -> {
                        val third = w / 3f
                        drawRect(Color(0xFFFF0000), Offset(0f, 0f), Size(third + 1f, h))
                        drawRect(Color.White, Offset(third, 0f), Size(third + 1f, h))
                        drawRect(Color(0xFFFF0000), Offset(third * 2f, 0f), Size(third + 1f, h))
                        drawCircle(Color(0xFFFF0000), radius = w * 0.14f, center = Offset(w / 2f, h / 2f))
                    }
                    AccentFlagStyle.FRANCE -> {
                        val third = w / 3f
                        drawRect(Color(0xFF002395), Offset(0f, 0f), Size(third + 1f, h))
                        drawRect(Color.White, Offset(third, 0f), Size(third + 1f, h))
                        drawRect(Color(0xFFED2939), Offset(third * 2f, 0f), Size(third + 1f, h))
                    }
                    AccentFlagStyle.GLOBE -> {
                        drawRect(BrandPurple)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.24f),
                            radius = w * 0.34f,
                            center = Offset(w / 2f, h / 2f)
                        )
                        drawLine(Color.White, Offset(w * 0.16f, h * 0.5f), Offset(w * 0.84f, h * 0.5f), strokeWidth = 2.dp.toPx())
                        drawLine(Color.White, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.84f), strokeWidth = 2.dp.toPx())
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.42f
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36.0) - 90.0)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}
