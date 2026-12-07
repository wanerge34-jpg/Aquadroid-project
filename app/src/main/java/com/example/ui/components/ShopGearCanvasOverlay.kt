package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.ShopCatalog
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawEquippedDecor(
    decorId: String?,
    cx: Float,
    cy: Float,
    r: Float,
    breath: Float
) {
    if (decorId == null) return
    val bob = sin(breath * 1.1f) * r * 0.1f
    val item = ShopCatalog.byId(decorId)
    val pCol = item?.primaryColor ?: Color(0xFF48CAE4)
    val aCol = item?.accentColor ?: Color.White

    when (decorId) {
        "decor_jelly_lamp" -> {
            val jx = cx - r * 1.75f
            val jy = cy - r * 0.85f + bob
            drawArc(
                brush = Brush.radialGradient(listOf(Color(0xFFFFC2D1), Color(0xFFFF6B8B).copy(alpha = 0.78f))),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(jx - r * 0.35f, jy - r * 0.35f),
                size = Size(r * 0.7f, r * 0.65f)
            )
            for (t in -1..1) {
                drawLine(
                    color = Color(0xFF9BF6FF).copy(alpha = 0.8f),
                    start = Offset(jx + t * r * 0.14f, jy),
                    end = Offset(jx + t * r * 0.16f + sin(breath + t) * 6f, jy + r * 0.45f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
        "decor_lotus_bloom" -> {
            val lx = cx + r * 1.65f
            val ly = cy + r * 0.95f
            drawOval(Color(0xFF38B000).copy(alpha = 0.75f), Offset(lx - r * 0.45f, ly), Size(r * 0.9f, r * 0.3f))
            for (p in -1..1) {
                drawOval(
                    Color(0xFFFF8FAB).copy(alpha = 0.9f),
                    Offset(lx + p * r * 0.14f - r * 0.14f, ly - r * 0.25f),
                    Size(r * 0.28f, r * 0.34f)
                )
            }
        }
        "decor_aero_rainbow", "baby_decor_coral_arch" -> {
            val colors = if (decorId == "baby_decor_coral_arch") {
                listOf(Color(0xFFFF8FAB), Color(0xFFFFEA9F), Color(0xFF9BF6FF))
            } else {
                listOf(Color(0xFFFF6B8B), Color(0xFFFFD166), Color(0xFF70E000), Color(0xFF48CAE4))
            }
            colors.forEachIndexed { idx, col ->
                val pad = idx * r * 0.1f
                drawArc(
                    color = col.copy(alpha = 0.52f),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 2.15f + pad, cy - r * 1.95f + pad),
                    size = Size(r * 4.3f - pad * 2f, r * 3.2f - pad * 2f),
                    style = Stroke(width = r * 0.08f, cap = StrokeCap.Round)
                )
            }
        }
        "decor_treasure_chest" -> {
            val tx = cx - r * 1.65f
            val ty = cy + r * 0.82f
            drawRoundRect(Color(0xFF9E5A14), Offset(tx - r * 0.38f, ty - r * 0.22f), Size(r * 0.76f, r * 0.46f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFFFFB703), Offset(tx - r * 0.38f, ty - r * 0.22f), Size(r * 0.76f, r * 0.46f), CornerRadius(6f, 6f), style = Stroke(width = 3f))
            drawCircle(Color.White, r * 0.1f, Offset(tx, ty - r * 0.24f))
        }
        "decor_disco_orb" -> {
            val dx = cx + r * 1.62f
            val dy = cy - r * 1.12f + bob * 0.5f
            drawLine(Color.White.copy(alpha = 0.6f), Offset(dx, dy - r * 0.5f), Offset(dx, dy), strokeWidth = 2f)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF56E2FF), Color(0xFF7B61FF))), r * 0.3f, Offset(dx, dy))
            for (s in 0..3) {
                val a = breath * 1.5f + s * 1.57f
                drawCircle(Color.White.copy(alpha = 0.75f), 4f, Offset(dx + cos(a) * r * 0.45f, dy + sin(a) * r * 0.45f))
            }
        }
        "decor_aurora_crystal" -> {
            val ax = cx + r * 1.65f
            val ay = cy + r * 0.75f
            val shard = Path().apply {
                moveTo(ax, ay - r * 0.65f)
                lineTo(ax + r * 0.24f, ay)
                lineTo(ax, ay + r * 0.25f)
                lineTo(ax - r * 0.24f, ay)
                close()
            }
            drawPath(shard, Brush.verticalGradient(listOf(Color(0xFFE0FAFF), Color(0xFF2EC4B6))))
            drawPath(shard, Color.White, style = Stroke(width = 2f))
        }
        "baby_decor_bubble_crib", "baby_decor_mini_pool" -> {
            drawOval(
                brush = Brush.verticalGradient(listOf(pCol.copy(alpha = 0.38f), aCol.copy(alpha = 0.55f))),
                topLeft = Offset(cx - r * 1.75f, cy + r * 0.62f),
                size = Size(r * 3.5f, r * 0.92f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(cx - r * 1.75f, cy + r * 0.62f),
                size = Size(r * 3.5f, r * 0.92f),
                style = Stroke(width = 3f)
            )
        }
        "baby_decor_cloud_mat", "baby_decor_rainbow_blanket" -> {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(pCol.copy(alpha = 0.55f), aCol.copy(alpha = 0.65f), pCol.copy(alpha = 0.55f))),
                topLeft = Offset(cx - r * 1.85f, cy + r * 0.92f),
                size = Size(r * 3.7f, r * 0.44f),
                cornerRadius = CornerRadius(24f, 24f)
            )
        }
        "baby_decor_star_mobile" -> {
            val mx = cx - r * 1.45f
            val my = cy - r * 1.25f + bob * 0.5f
            drawLine(Color.White.copy(alpha = 0.7f), Offset(mx - r * 0.35f, my), Offset(mx + r * 0.35f, my), strokeWidth = 3f)
            for (s in -1..1) {
                val sx = mx + s * r * 0.28f
                val sy = my + r * 0.32f + sin(breath * 1.8f + s) * 6f
                drawLine(Color.White.copy(alpha = 0.5f), Offset(sx, my), Offset(sx, sy), strokeWidth = 1.5f)
                drawCircle(if (s == 0) pCol else aCol, r * 0.11f, Offset(sx, sy))
            }
        }
        "baby_decor_moon_nightlight" -> {
            val lx = cx + r * 1.55f
            val ly = cy - r * 0.95f + bob * 0.5f
            drawCircle(pCol.copy(alpha = 0.32f), r * 0.44f, Offset(lx, ly))
            drawCircle(pCol, r * 0.26f, Offset(lx, ly))
            drawCircle(aCol.copy(alpha = 0.9f), r * 0.18f, Offset(lx + r * 0.08f, ly - r * 0.05f))
        }
        "teen_decor_synth_desk" -> {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(pCol.copy(alpha = 0.75f), aCol.copy(alpha = 0.75f))),
                topLeft = Offset(cx - r * 1.9f, cy + r * 0.72f),
                size = Size(r * 3.8f, r * 0.38f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(Color(0xFF0A1D38), Offset(cx + r * 1.15f, cy + r * 0.1f), Size(r * 0.58f, r * 0.48f), CornerRadius(8f, 8f))
            drawRoundRect(aCol, Offset(cx + r * 1.2f, cy + r * 0.15f), Size(r * 0.48f, r * 0.36f), CornerRadius(6f, 6f))
        }
        "adult_decor_palace_fountain" -> {
            drawOval(pCol.copy(alpha = 0.55f), Offset(cx - r * 1.85f, cy + r * 0.72f), Size(r * 3.7f, r * 0.66f))
            drawOval(Color.White.copy(alpha = 0.85f), Offset(cx - r * 1.85f, cy + r * 0.72f), Size(r * 3.7f, r * 0.66f), style = Stroke(3f))
            for (s in -1..1) {
                drawCircle(aCol.copy(alpha = 0.85f), r * 0.12f, Offset(cx + s * r * 1.4f, cy + r * 0.25f + bob))
            }
        }
    }
}

fun DrawScope.drawEquippedClothingBack(
    clothingId: String?,
    cx: Float,
    bodyTop: Float,
    bodyW: Float,
    bodyH: Float,
    r: Float,
    breath: Float
) {
    if (clothingId == "cloth_star_cape" || clothingId == "baby_cloth_foam_cape" || clothingId == "adult_cloth_sovereign_coat") {
        val wave = sin(breath * 1.5f) * r * 0.1f
        val isBaby = clothingId == "baby_cloth_foam_cape"
        val isAdult = clothingId == "adult_cloth_sovereign_coat"
        val cape = Path().apply {
            moveTo(cx - bodyW * 0.44f, bodyTop)
            lineTo(cx + bodyW * 0.44f, bodyTop)
            lineTo(cx + bodyW * (if (isBaby) 0.58f else if (isAdult) 0.72f else 0.66f) + wave, bodyTop + bodyH * (if (isBaby) 0.98f else 1.2f))
            lineTo(cx - bodyW * (if (isBaby) 0.58f else if (isAdult) 0.72f else 0.66f) + wave, bodyTop + bodyH * (if (isBaby) 0.98f else 1.2f))
            close()
        }
        val grad = when {
            isBaby -> listOf(Color(0xFFBDE0FE), Color(0xFFFFFFFF))
            isAdult -> listOf(Color(0xFF0F4C81), Color(0xFF4CC9F0))
            else -> listOf(Color(0xFF6C5CE7), Color(0xFFA29BFE))
        }
        drawPath(cape, Brush.verticalGradient(grad))
        drawCircle(Color(0xFFFFD166), r * 0.09f, Offset(cx + r * 0.3f, bodyTop + bodyH * 0.85f))
        drawCircle(Color.White, r * 0.06f, Offset(cx - r * 0.25f, bodyTop + bodyH * 0.95f))
    }
}

fun DrawScope.drawEquippedClothingFront(
    clothingId: String?,
    cx: Float,
    bodyTop: Float,
    bodyW: Float,
    bodyH: Float,
    r: Float
) {
    if (clothingId == null) return
    val item = ShopCatalog.byId(clothingId)
    val pCol = item?.primaryColor ?: Color(0xFF48CAE4)
    val aCol = item?.accentColor ?: Color.White

    when (clothingId) {
        "cloth_aqua_jacket", "teen_cloth_varsity_jacket" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(pCol, aCol.copy(alpha = 0.85f))),
                topLeft = Offset(cx - bodyW * 0.51f, bodyTop + bodyH * 0.05f),
                size = Size(bodyW * 1.02f, bodyH * 0.78f),
                cornerRadius = CornerRadius(r * 0.35f, r * 0.35f)
            )
            drawLine(Color.White, Offset(cx, bodyTop + bodyH * 0.08f), Offset(cx, bodyTop + bodyH * 0.8f), strokeWidth = 3.5f)
            if (clothingId == "teen_cloth_varsity_jacket") {
                drawCircle(Color(0xFFFFD166), r * 0.13f, Offset(cx + r * 0.35f, bodyTop + bodyH * 0.35f))
            }
        }
        "teen_cloth_skate_hoodie", "adult_cloth_sovereign_coat" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(pCol, aCol)),
                topLeft = Offset(cx - bodyW * 0.52f, bodyTop + bodyH * 0.04f),
                size = Size(bodyW * 1.04f, bodyH * 0.82f),
                cornerRadius = CornerRadius(r * 0.36f, r * 0.36f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.75f),
                topLeft = Offset(cx - bodyW * 0.28f, bodyTop + bodyH * 0.45f),
                size = Size(bodyW * 0.56f, bodyH * 0.26f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(2.2f)
            )
        }
        "cloth_coral_poncho", "baby_cloth_duck_poncho" -> {
            val poncho = Path().apply {
                moveTo(cx - bodyW * 0.52f, bodyTop)
                lineTo(cx + bodyW * 0.52f, bodyTop)
                lineTo(cx + bodyW * 0.6f, bodyTop + bodyH * 0.72f)
                lineTo(cx, bodyTop + bodyH * 0.88f)
                lineTo(cx - bodyW * 0.6f, bodyTop + bodyH * 0.72f)
                close()
            }
            drawPath(poncho, Brush.verticalGradient(listOf(aCol, pCol)))
            drawPath(poncho, Color.White.copy(alpha = 0.75f), style = Stroke(width = 2.2f))
        }
        "cloth_retro_diver" -> {
            drawRoundRect(
                color = Color(0xFF0077B6),
                topLeft = Offset(cx - bodyW * 0.5f, bodyTop + bodyH * 0.2f),
                size = Size(bodyW, bodyH * 0.58f),
                cornerRadius = CornerRadius(r * 0.25f, r * 0.25f)
            )
            drawRect(Color(0xFFFFB703), Offset(cx - bodyW * 0.51f, bodyTop + bodyH * 0.45f), Size(bodyW * 1.02f, bodyH * 0.14f))
            drawCircle(Color.White, r * 0.18f, Offset(cx, bodyTop + bodyH * 0.52f))
            drawCircle(Color(0xFF00B4D8), r * 0.11f, Offset(cx, bodyTop + bodyH * 0.52f))
        }
        "cloth_cloud_sweater", "baby_cloth_drop_bodysuit", "baby_cloth_mint_onesie", "baby_cloth_coral_romper" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(aCol, pCol)),
                topLeft = Offset(cx - bodyW * 0.51f, bodyTop + bodyH * 0.08f),
                size = Size(bodyW * 1.02f, bodyH * 0.74f),
                cornerRadius = CornerRadius(r * 0.35f, r * 0.35f)
            )
            drawCircle(Color.White.copy(alpha = 0.85f), r * 0.12f, Offset(cx, bodyTop + bodyH * 0.42f))
        }
        "baby_cloth_bubble_bib" -> {
            drawArc(
                brush = Brush.verticalGradient(listOf(Color.White, pCol)),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - bodyW * 0.34f, bodyTop - bodyH * 0.1f),
                size = Size(bodyW * 0.68f, bodyH * 0.68f)
            )
            drawCircle(Color(0xFFFF8FAB), r * 0.08f, Offset(cx, bodyTop + bodyH * 0.28f))
        }
        "baby_cloth_cloud_diaper" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, pCol)),
                topLeft = Offset(cx - bodyW * 0.48f, bodyTop + bodyH * 0.46f),
                size = Size(bodyW * 0.96f, bodyH * 0.48f),
                cornerRadius = CornerRadius(r * 0.32f, r * 0.32f)
            )
            drawCircle(aCol, r * 0.07f, Offset(cx - bodyW * 0.25f, bodyTop + bodyH * 0.62f))
            drawCircle(aCol, r * 0.07f, Offset(cx + bodyW * 0.25f, bodyTop + bodyH * 0.62f))
        }
        "baby_cloth_star_pajama", "baby_cloth_bear_hoodie" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(pCol, aCol)),
                topLeft = Offset(cx - bodyW * 0.52f, bodyTop + bodyH * 0.06f),
                size = Size(bodyW * 1.04f, bodyH * 0.78f),
                cornerRadius = CornerRadius(r * 0.38f, r * 0.38f)
            )
            drawCircle(Color(0xFFFFD166), r * 0.1f, Offset(cx - r * 0.22f, bodyTop + bodyH * 0.36f))
            drawCircle(Color.White, r * 0.08f, Offset(cx + r * 0.22f, bodyTop + bodyH * 0.56f))
        }
        "cloth_glacier_armor" -> {
            val plate = Path().apply {
                moveTo(cx - bodyW * 0.48f, bodyTop + bodyH * 0.05f)
                lineTo(cx + bodyW * 0.48f, bodyTop + bodyH * 0.05f)
                lineTo(cx + bodyW * 0.36f, bodyTop + bodyH * 0.76f)
                lineTo(cx, bodyTop + bodyH * 0.88f)
                lineTo(cx - bodyW * 0.36f, bodyTop + bodyH * 0.76f)
                close()
            }
            drawPath(plate, Brush.verticalGradient(listOf(Color(0xFFDFF8FF), Color(0xFF4CC9F0))))
            drawPath(plate, Color.White, style = Stroke(width = 2.6f))
        }
        "cloth_star_cape", "baby_cloth_foam_cape" -> {
            drawCircle(Color(0xFFFFD166), r * 0.14f, Offset(cx, bodyTop + bodyH * 0.12f))
        }
    }
}

fun DrawScope.drawEquippedAccessory(
    accessoryId: String?,
    cx: Float,
    headCenterY: Float,
    headTop: Float,
    eyeY: Float,
    eyeOffsetX: Float,
    r: Float
) {
    if (accessoryId == null) return
    val item = ShopCatalog.byId(accessoryId)
    val pCol = item?.primaryColor ?: Color(0xFF48CAE4)
    val aCol = item?.accentColor ?: Color.White

    when (accessoryId) {
        "acc_frutiger_shades", "baby_acc_tiny_sunglasses" -> {
            val lw = r * 0.54f
            val lh = r * 0.3f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(pCol, aCol)),
                topLeft = Offset(cx - eyeOffsetX - lw / 2f, eyeY - lh / 2f),
                size = Size(lw, lh),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(pCol, aCol)),
                topLeft = Offset(cx + eyeOffsetX - lw / 2f, eyeY - lh / 2f),
                size = Size(lw, lh),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawLine(Color.White, Offset(cx - eyeOffsetX + lw / 2f, eyeY), Offset(cx + eyeOffsetX - lw / 2f, eyeY), strokeWidth = 4f)
            drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(cx - eyeOffsetX - lw / 2f, eyeY - lh / 2f), Size(lw, lh), CornerRadius(10f, 10f), style = Stroke(2.2f))
            drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(cx + eyeOffsetX - lw / 2f, eyeY - lh / 2f), Size(lw, lh), CornerRadius(10f, 10f), style = Stroke(2.2f))
        }
        "acc_royal_crown", "baby_acc_milk_crown" -> {
            val crownBaseY = headTop + r * 0.08f
            val crown = Path().apply {
                moveTo(cx - r * 0.42f, crownBaseY)
                lineTo(cx - r * 0.48f, crownBaseY - r * 0.42f)
                lineTo(cx - r * 0.18f, crownBaseY - r * 0.18f)
                lineTo(cx, crownBaseY - r * 0.52f)
                lineTo(cx + r * 0.18f, crownBaseY - r * 0.18f)
                lineTo(cx + r * 0.48f, crownBaseY - r * 0.42f)
                lineTo(cx + r * 0.42f, crownBaseY)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(aCol, pCol)))
            drawPath(crown, Color.White, style = Stroke(2f))
            drawCircle(Color(0xFF00B4D8), r * 0.08f, Offset(cx, crownBaseY - r * 0.16f))
        }
        "acc_neon_phones" -> {
            drawArc(
                color = Color(0xFF2EC4B6),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.05f, headTop - r * 0.08f),
                size = Size(r * 2.1f, r * 1.65f),
                style = Stroke(width = r * 0.13f, cap = StrokeCap.Round)
            )
            drawRoundRect(Color(0xFFA8FFF4), Offset(cx - r * 1.18f, headCenterY - r * 0.48f), Size(r * 0.26f, r * 0.55f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFFA8FFF4), Offset(cx + r * 0.92f, headCenterY - r * 0.48f), Size(r * 0.26f, r * 0.55f), CornerRadius(12f, 12f))
        }
        "acc_bubble_bow", "baby_acc_mini_antennae_bow", "baby_acc_star_clip" -> {
            val bx = cx - r * 0.48f
            val by = headTop + r * 0.16f
            drawOval(pCol, Offset(bx - r * 0.34f, by - r * 0.16f), Size(r * 0.34f, r * 0.28f))
            drawOval(pCol, Offset(bx, by - r * 0.16f), Size(r * 0.34f, r * 0.28f))
            drawCircle(aCol, r * 0.11f, Offset(bx, by))
        }
        "acc_prism_monocle" -> {
            val mx = cx + eyeOffsetX
            drawCircle(Color(0xFF70E000).copy(alpha = 0.26f), r * 0.26f, Offset(mx, eyeY))
            drawCircle(Color(0xFF70E000), r * 0.26f, Offset(mx, eyeY), style = Stroke(3.5f))
            drawLine(Color(0xFFE9FF70), Offset(mx + r * 0.26f, eyeY), Offset(mx + r * 0.42f, eyeY + r * 0.48f), strokeWidth = 2f)
        }
        "acc_cyber_visor", "baby_acc_cloud_sleepmask" -> {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(pCol.copy(alpha = 0.85f), aCol.copy(alpha = 0.88f), pCol.copy(alpha = 0.85f))),
                topLeft = Offset(cx - r * 0.85f, eyeY - r * 0.2f),
                size = Size(r * 1.7f, r * 0.4f),
                cornerRadius = CornerRadius(16f, 16f)
            )
            drawRoundRect(Color.White, Offset(cx - r * 0.85f, eyeY - r * 0.2f), Size(r * 1.7f, r * 0.4f), CornerRadius(16f, 16f), style = Stroke(2f))
        }
        "baby_acc_crystal_pacifier" -> {
            val py = eyeY + r * 0.24f
            drawCircle(pCol.copy(alpha = 0.88f), r * 0.17f, Offset(cx, py))
            drawCircle(Color.White, r * 0.17f, Offset(cx, py), style = Stroke(2.2f))
            drawCircle(aCol, r * 0.11f, Offset(cx, py + r * 0.12f), style = Stroke(3.5f))
        }
        "baby_acc_propeller_cap", "baby_acc_bubble_bonnet", "teen_acc_retro_beanie" -> {
            drawArc(
                brush = Brush.verticalGradient(listOf(aCol, pCol)),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.56f, headTop - r * 0.2f),
                size = Size(r * 1.12f, r * 0.62f)
            )
            if (accessoryId == "baby_acc_propeller_cap") {
                drawLine(Color(0xFFFFD166), Offset(cx - r * 0.45f, headTop - r * 0.24f), Offset(cx + r * 0.45f, headTop - r * 0.24f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawCircle(Color.White, r * 0.08f, Offset(cx, headTop - r * 0.22f))
            }
        }
        "baby_acc_bell_collar" -> {
            val by = headCenterY + r * 0.42f
            drawLine(aCol, Offset(cx - r * 0.65f, by), Offset(cx + r * 0.65f, by), strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(pCol, r * 0.14f, Offset(cx, by + r * 0.1f))
            drawCircle(Color.White, r * 0.14f, Offset(cx, by + r * 0.1f), style = Stroke(1.8f))
        }
        "adult_acc_aurora_halo" -> {
            drawOval(
                brush = Brush.horizontalGradient(listOf(pCol, aCol, pCol)),
                topLeft = Offset(cx - r * 0.68f, headTop - r * 0.55f),
                size = Size(r * 1.36f, r * 0.28f),
                style = Stroke(width = r * 0.1f)
            )
        }
    }
}

fun DrawScope.drawActiveToy(
    toyId: String?,
    cx: Float,
    cy: Float,
    r: Float,
    breath: Float
) {
    if (toyId == null) return
    val bounce = abs(sin(breath * 2.2f)) * r * 0.36f
    val tx = cx + r * 1.52f
    val ty = cy + r * 0.55f - bounce
    val item = ShopCatalog.byId(toyId)
    val pCol = item?.primaryColor ?: Color(0xFF48CAE4)
    val aCol = item?.accentColor ?: Color.White

    when (toyId) {
        "toy_beach_ball" -> {
            drawCircle(Color.White, r * 0.34f, Offset(tx, ty))
            drawArc(Color(0xFFFF6B8B), 0f, 120f, true, Offset(tx - r * 0.34f, ty - r * 0.34f), Size(r * 0.68f, r * 0.68f))
            drawArc(Color(0xFFFFD166), 120f, 120f, true, Offset(tx - r * 0.34f, ty - r * 0.34f), Size(r * 0.68f, r * 0.68f))
            drawArc(Color(0xFF00B4D8), 240f, 120f, true, Offset(tx - r * 0.34f, ty - r * 0.34f), Size(r * 0.68f, r * 0.68f))
            drawCircle(Color.White, r * 0.34f, Offset(tx, ty), style = Stroke(2f))
        }
        "toy_rubber_duck" -> {
            drawOval(Color(0xFFFFD166), Offset(tx - r * 0.28f, ty - r * 0.16f), Size(r * 0.56f, r * 0.38f))
            drawCircle(Color(0xFFFFD166), r * 0.2f, Offset(tx - r * 0.14f, ty - r * 0.26f))
            drawOval(Color(0xFFFF8C00), Offset(tx - r * 0.38f, ty - r * 0.27f), Size(r * 0.2f, r * 0.11f))
            drawCircle(Color(0xFF062038), 3.5f, Offset(tx - r * 0.18f, ty - r * 0.3f))
        }
        "toy_bubble_wand", "baby_toy_bubble_mobile" -> {
            drawLine(pCol, Offset(tx, ty + r * 0.35f), Offset(tx, ty - r * 0.12f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(aCol, r * 0.18f, Offset(tx, ty - r * 0.26f), style = Stroke(4f))
            val bOff = (breath / (2f * PI.toFloat()))
            drawCircle(Color.White.copy(alpha = 0.7f), r * 0.12f, Offset(tx - r * 0.25f, ty - r * 0.45f - bOff * r * 0.35f), style = Stroke(2f))
            drawCircle(Color(0xFF9BF6FF).copy(alpha = 0.7f), r * 0.09f, Offset(tx + r * 0.15f, ty - r * 0.65f - bOff * r * 0.25f), style = Stroke(2f))
        }
        "toy_sea_ocarina" -> {
            rotate(degrees = sin(breath * 2f) * 12f, pivot = Offset(tx, ty)) {
                drawOval(Brush.radialGradient(listOf(Color(0xFFD8FFF7), Color(0xFF2EC4B6))), Offset(tx - r * 0.28f, ty - r * 0.18f), Size(r * 0.56f, r * 0.36f))
            }
            drawCircle(Color.White, r * 0.07f, Offset(tx - r * 0.1f, ty - r * 0.42f - bounce * 0.5f))
            drawLine(Color.White, Offset(tx - r * 0.04f, ty - r * 0.42f - bounce * 0.5f), Offset(tx - r * 0.04f, ty - r * 0.65f - bounce * 0.5f), strokeWidth = 3f)
        }
        "toy_crystal_yoyo" -> {
            val yLen = r * 0.35f + bounce * 1.1f
            drawLine(Color.White.copy(alpha = 0.85f), Offset(tx, cy - r * 0.25f), Offset(tx, cy - r * 0.25f + yLen), strokeWidth = 2.5f)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF7B61FF))), r * 0.22f, Offset(tx, cy - r * 0.25f + yLen))
        }
        "toy_fish_drone", "baby_toy_windup_fish" -> {
            val angle = breath * 1.8f
            val fx = cx + cos(angle) * r * 1.55f
            val fy = cy - r * 0.65f + sin(angle * 2f) * r * 0.22f
            drawOval(Brush.horizontalGradient(listOf(pCol, aCol)), Offset(fx - r * 0.24f, fy - r * 0.14f), Size(r * 0.48f, r * 0.28f))
            drawCircle(Color.White, 3.5f, Offset(fx + r * 0.1f, fy - r * 0.04f))
        }
        "teen_toy_hydro_skate" -> {
            drawRoundRect(Brush.horizontalGradient(listOf(pCol, aCol)), Offset(cx - r * 0.9f, cy + r * 1.25f), Size(r * 1.8f, r * 0.22f), CornerRadius(12f, 12f))
            drawCircle(Color.White, r * 0.14f, Offset(cx - r * 0.52f, cy + r * 1.48f))
            drawCircle(Color.White, r * 0.14f, Offset(cx + r * 0.52f, cy + r * 1.48f))
        }
        "baby_toy_coral_rattle", "baby_toy_star_teether" -> {
            rotate(degrees = sin(breath * 4f) * 18f, pivot = Offset(tx, ty)) {
                drawLine(Color.White, Offset(tx, ty + r * 0.32f), Offset(tx, ty - r * 0.06f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawCircle(Brush.radialGradient(listOf(aCol, pCol)), r * 0.22f, Offset(tx, ty - r * 0.14f))
                drawCircle(Color.White, r * 0.22f, Offset(tx, ty - r * 0.14f), style = Stroke(2f))
            }
        }
        "baby_toy_water_blocks", "baby_toy_foam_train" -> {
            drawRoundRect(pCol, Offset(tx - r * 0.24f, ty - r * 0.12f), Size(r * 0.44f, r * 0.38f), CornerRadius(8f, 8f))
            drawRoundRect(aCol, Offset(tx - r * 0.14f, ty - r * 0.42f), Size(r * 0.34f, r * 0.32f), CornerRadius(8f, 8f))
            drawRoundRect(Color.White, Offset(tx - r * 0.24f, ty - r * 0.12f), Size(r * 0.44f, r * 0.38f), CornerRadius(8f, 8f), style = Stroke(2f))
        }
        "baby_toy_octo_plush" -> {
            drawCircle(Brush.radialGradient(listOf(aCol, pCol)), r * 0.26f, Offset(tx, ty - r * 0.08f))
            for (leg in -1..1) {
                drawOval(pCol, Offset(tx + leg * r * 0.16f - r * 0.07f, ty + r * 0.1f), Size(r * 0.14f, r * 0.22f))
            }
            drawCircle(Color(0xFF062038), 3f, Offset(tx - r * 0.08f, ty - r * 0.1f))
            drawCircle(Color(0xFF062038), 3f, Offset(tx + r * 0.08f, ty - r * 0.1f))
        }
        "baby_toy_rainbow_bottle", "baby_toy_drop_drum" -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(aCol, pCol)),
                topLeft = Offset(tx - r * 0.18f, ty - r * 0.26f),
                size = Size(r * 0.36f, r * 0.56f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(Color.White, Offset(tx - r * 0.18f, ty - r * 0.26f), Size(r * 0.36f, r * 0.56f), CornerRadius(12f, 12f), style = Stroke(2f))
            drawCircle(Color(0xFFFFD166), r * 0.09f, Offset(tx, ty - r * 0.33f))
        }
    }
}

fun DrawScope.drawEquippedElectronic(
    electronicId: String?,
    cx: Float,
    cy: Float,
    r: Float,
    breath: Float
) {
    if (electronicId == null) return
    val item = ShopCatalog.byId(electronicId) ?: return
    val gx = cx - r * 1.48f
    val gy = cy + r * 0.32f + sin(breath * 2f) * r * 0.06f
    val glowPulse = 0.65f + 0.35f * sin(breath * 3.5f)

    // Handheld/Screen aura
    drawCircle(item.accentColor.copy(alpha = 0.35f * glowPulse), r * 0.45f, Offset(gx, gy))

    when (electronicId) {
        "elec_pearpod_phone", "elec_bubble_mp3" -> {
            drawRoundRect(item.primaryColor, Offset(gx - r * 0.2f, gy - r * 0.3f), Size(r * 0.4f, r * 0.6f), CornerRadius(9f, 9f))
            drawRoundRect(Color(0xFF8BF6FF), Offset(gx - r * 0.15f, gy - r * 0.24f), Size(r * 0.3f, r * 0.42f), CornerRadius(5f, 5f))
        }
        "elec_aquaswitch", "elec_aquaboy", "elec_aeropad" -> {
            drawRoundRect(Color(0xFF0A1D38), Offset(gx - r * 0.38f, gy - r * 0.22f), Size(r * 0.76f, r * 0.44f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFFF4D6D), Offset(gx - r * 0.38f, gy - r * 0.22f), Size(r * 0.14f, r * 0.44f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF00B4D8), Offset(gx + r * 0.24f, gy - r * 0.22f), Size(r * 0.14f, r * 0.44f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF9BF6FF), Offset(gx - r * 0.2f, gy - r * 0.16f), Size(r * 0.4f, r * 0.32f), CornerRadius(4f, 4f))
        }
        "elec_vr_abyss" -> {
            drawRoundRect(item.primaryColor, Offset(gx - r * 0.3f, gy - r * 0.2f), Size(r * 0.6f, r * 0.36f), CornerRadius(10f, 10f))
            drawCircle(item.accentColor, r * 0.08f, Offset(gx - r * 0.12f, gy))
            drawCircle(item.accentColor, r * 0.08f, Offset(gx + r * 0.12f, gy))
        }
        else -> {
            // PlayOcean Station / Prisma PC
            drawRoundRect(item.primaryColor, Offset(gx - r * 0.32f, gy - r * 0.28f), Size(r * 0.64f, r * 0.56f), CornerRadius(8f, 8f))
            drawRoundRect(item.accentColor, Offset(gx - r * 0.24f, gy - r * 0.2f), Size(r * 0.48f, r * 0.32f), CornerRadius(5f, 5f))
            drawLine(Color(0xFF56E2FF), Offset(gx - r * 0.2f, gy + r * 0.18f), Offset(gx + r * 0.2f, gy + r * 0.18f), strokeWidth = 3f)
        }
    }
}
