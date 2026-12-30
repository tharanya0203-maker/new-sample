package com.foodprep.readiness.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.R
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FuelRequirement
import com.foodprep.readiness.ui.theme.FreshGreenBright
import com.foodprep.readiness.ui.theme.WarmCream

/**
 * Juicy, studio-lit FoodPrep brand logo rendered from crisp bundled artwork
 * inside a glossy rounded squircle with forest-green glow and glass sheen.
 */
@Composable
fun FoodPrepBrandLogo(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val corner = size * 0.30f
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(corner),
                ambientColor = Color(0xFF1E4D32).copy(alpha = 0.38f),
                spotColor = Color(0xFF1E4D32).copy(alpha = 0.44f)
            )
            .clip(RoundedCornerShape(corner))
            .background(Color(0xFF163D27))
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.60f), Color.White.copy(alpha = 0.14f))
                ),
                shape = RoundedCornerShape(corner)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.art_foodprep_logo),
            contentDescription = "FoodPrep logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle glossy top rim reflection
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                ),
                topLeft = Offset(this.size.width * 0.08f, -this.size.height * 0.20f),
                size = Size(this.size.width * 0.84f, this.size.height * 0.46f)
            )
        }
    }
}

/**
 * Editorial botanical hero backdrop drawn purely with Compose Canvas.
 */
@Composable
fun PantryBotanicalBackdrop(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(FreshGreenBright.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.90f, h * 0.16f),
                radius = h * 0.85f
            ),
            radius = h * 0.85f,
            center = Offset(w * 0.90f, h * 0.16f)
        )
        drawCircle(
            color = WarmCream.copy(alpha = 0.08f),
            radius = h * 0.45f,
            center = Offset(w * 0.72f, h * 0.94f)
        )

        val stem = Path().apply {
            moveTo(w * 0.89f, h * 1.00f)
            quadraticTo(w * 0.80f, h * 0.52f, w * 0.95f, h * 0.08f)
        }
        drawPath(
            path = stem,
            color = FreshGreenBright.copy(alpha = 0.28f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        val leaf1 = Path().apply {
            moveTo(w * 0.86f, h * 0.66f)
            quadraticTo(w * 0.73f, h * 0.54f, w * 0.77f, h * 0.40f)
            quadraticTo(w * 0.89f, h * 0.47f, w * 0.86f, h * 0.66f)
        }
        val leaf2 = Path().apply {
            moveTo(w * 0.88f, h * 0.43f)
            quadraticTo(w * 0.99f, h * 0.34f, w * 0.96f, h * 0.18f)
            quadraticTo(w * 0.85f, h * 0.27f, w * 0.88f, h * 0.43f)
        }
        drawPath(leaf1, color = FreshGreenBright.copy(alpha = 0.22f))
        drawPath(leaf2, color = FreshGreenBright.copy(alpha = 0.20f))
    }
}

/**
 * Mouth-watering, studio-lit 3D food illustration badge for every FoodCategory.
 */
@Composable
fun FoodCategoryIllustration(
    category: FoodCategory,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (category) {
        FoodCategory.GRAINS -> R.drawable.art_cat_grains
        FoodCategory.PROTEIN -> R.drawable.art_cat_protein
        FoodCategory.CANNED -> R.drawable.art_cat_canned
        FoodCategory.FREEZE_DRIED -> R.drawable.art_cat_freeze_dried
        FoodCategory.FATS_OILS -> R.drawable.art_cat_fats_oils
        FoodCategory.PRODUCE -> R.drawable.art_cat_produce
        FoodCategory.DAIRY -> R.drawable.art_cat_dairy
        FoodCategory.SNACKS -> R.drawable.art_cat_snacks
        FoodCategory.ESSENTIALS -> R.drawable.art_cat_essentials
    }

    val corner = size * 0.28f

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(corner),
                ambientColor = Color(0xFF1E4D32).copy(alpha = 0.16f),
                spotColor = Color(0xFF1E4D32).copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(corner))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.72f),
                shape = RoundedCornerShape(corner)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = category.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Mouth-watering studio-lit recipe cooking badge.
 */
@Composable
fun RecipeFuelIllustration(
    fuel: FuelRequirement,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (fuel) {
        FuelRequirement.NO_COOK -> R.drawable.art_cat_produce
        FuelRequirement.COLD_SOAK -> R.drawable.art_cat_dairy
        FuelRequirement.SINGLE_BURNER -> R.drawable.art_cat_protein
        FuelRequirement.BOIL_ONLY -> R.drawable.art_cat_freeze_dried
    }

    val corner = size * 0.28f

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(corner),
                ambientColor = Color(0xFF1E4D32).copy(alpha = 0.16f),
                spotColor = Color(0xFF1E4D32).copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(corner))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.72f),
                shape = RoundedCornerShape(corner)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = fuel.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Glossy translucent water drop ripple illustration.
 */
@Composable
fun WaterDropHeroIllustration(
    size: Dp = 70.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawCircle(Color.White.copy(alpha = 0.28f), w * 0.48f, Offset(w * 0.50f, h * 0.54f))
        drawCircle(Color(0xFF1E7B84).copy(alpha = 0.16f), w * 0.38f, Offset(w * 0.50f, h * 0.54f))
        val drop = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            cubicTo(w * 0.80f, h * 0.48f, w * 0.82f, h * 0.84f, w * 0.50f, h * 0.86f)
            cubicTo(w * 0.18f, h * 0.84f, w * 0.20f, h * 0.48f, w * 0.50f, h * 0.12f)
        }
        drawPath(
            drop,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF8BEAF2), Color(0xFF2196A1), Color(0xFF0E535C)),
                center = Offset(w * 0.40f, h * 0.44f),
                radius = w * 0.55f
            )
        )
        drawOval(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.34f, h * 0.44f),
            size = Size(w * 0.12f, h * 0.22f)
        )
        drawCircle(Color.White.copy(alpha = 0.85f), w * 0.045f, Offset(w * 0.44f, h * 0.36f))
    }
}
