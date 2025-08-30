package com.example.camheight.utils

import androidx.annotation.DrawableRes
import com.example.camheight.R


data class Page(
    val title:String,
    val description:String,
    @DrawableRes val image:Int
)
val pages=listOf<Page>(
    Page(
        title = "Place A4 paper on the wall",
        description = "Stick an A4 paper vertically on a plain wall at your height level.\n" +
                "This will be used as the reference size for calculating your height.",
        image = R.drawable.onboarding1
    ),
    Page(
        title = "Stand straight with feet on the floor",
        description = "Stand upright against the wall with both feet flat on the floor.\n" +
                "Keep your posture natural and straight for accurate measurement.",
        image = R.drawable.onboarding2
    ),
    Page(
        title = "Align yourself in frame and capture",
        description = "Ensure your full body and the A4 paper are clearly visible in the camera frame.\n" +
                "Take the picture for the app to process your height.",
        image = R.drawable.onboarding3
    )
)