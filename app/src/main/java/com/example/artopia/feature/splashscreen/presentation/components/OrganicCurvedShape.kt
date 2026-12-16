package com.example.artopia.feature.splashscreen.presentation.components

import androidx.compose.foundation.shape.GenericShape

val OrganicGalleryShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height

    reset()

    // Start at top-left curve
    moveTo(0f, h * 0.16f)

    // Smooth wave across top
    cubicTo(
        w * 0.25f, h * 0.02f,
        w * 0.65f, h * 0.22f,
        w, h * 0.02f
    )

    // Down to bottom-right
    lineTo(w, h * 0.85f)

    // Bottom organic curve waving smoothly
    cubicTo(
        w * 0.72f, h * 0.98f,
        w * 0.32f, h * 0.80f,
        0f, h * 0.92f
    )

    close()
}
