@file:Suppress("RestrictedApi")

package com.custom.datawidget.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.custom.datawidget.R
import com.custom.datawidget.SimInfo
import com.custom.datawidget.SimRepository
import java.util.Locale

class DataWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: android.content.Context,
        id: GlanceId
    ) {

        val sims =
            SimRepository.getActiveSims(context)

        provideContent {

            GlanceTheme {

                DataWidgetContent(
                    sims = sims
                )
            }
        }
    }
}

@Composable
private fun DataWidgetContent(
    sims: List<SimInfo>
) {

    val backgroundRes =
        if (
            sims.any {
                it.dataUsageBytes >
                        it.dataLimitBytes
            }
        ) {

            R.drawable.widget_bg_exceeded

        } else {

            R.drawable.widget_bg_normal
        }

    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .background(
                    ImageProvider(
                        backgroundRes
                    )
                )
                .padding(14.dp),

        horizontalAlignment =
            Alignment.Start,

        verticalAlignment =
            Alignment.Top
    ) {

        if (sims.isEmpty()) {

            Text(
                text =
                    "Grant permissions in app",

                style =
                    TextStyle(
                        fontSize = 12.sp,
                        color =
                            ColorProvider(
                                R.color.widget_white_text
                            )
                    )
            )

        } else {

            sims.forEach { sim ->

                SimUsageItem(
                    sim = sim
                )
            }
        }
    }
}

@Composable
private fun SimUsageItem(
    sim: SimInfo
) {

    val usageFormatted =
        formatUsage(
            sim.dataUsageBytes
        )

    val percentageValue =
        if (
            sim.dataLimitBytes > 0
        ) {

            sim.dataUsageBytes.toDouble() /
                    sim.dataLimitBytes

        } else {

            0.0
        }

    val isExceeded =
        percentageValue > 1.0

    val usageColor =
        getUsageColor(
            percentageValue
        )

    // ---------------------------------
    // TEXT SIZES
    // ---------------------------------

    val titleSize = 16.sp
    val numberSize = 42.sp
    val unitSize = 19.sp
    val todaySize = 14.sp
    val percentageSize = 16.sp
    val statusSize = 13.sp

    // ---------------------------------
    // PILL DIMENSIONS
    // ---------------------------------

    // Outer pill is intentionally taller.
    val barHeight = 32.dp

    // Fill remains exactly 18dp.
    val fillHeight = 18.dp

    // EXACT SAME PADDING ON ALL FOUR SIDES.
    val pillPadding = 7.dp

    Column(
        modifier =
            GlanceModifier
                .fillMaxWidth()
    ) {

        // ---------------------------------
        // TOP ROW
        // ---------------------------------

        Row(
            modifier =
                GlanceModifier
                    .fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text =
                    "Mobile Data",

                style =
                    TextStyle(
                        fontSize =
                            titleSize,

                        fontWeight =
                            FontWeight.Medium,

                        color =
                            ColorProvider(
                                Color.White
                            )
                    ),

                modifier =
                    GlanceModifier
                        .defaultWeight()
            )

            SignalBars(
                color =
                    usageColor
            )
        }

        Spacer(
            GlanceModifier
                .height(2.dp)
        )

        // ---------------------------------
        // USAGE
        // ---------------------------------

        Row(
            verticalAlignment =
                Alignment.Bottom
        ) {

            Text(
                text =
                    usageFormatted.first,

                style =
                    TextStyle(
                        fontSize =
                            numberSize,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            ColorProvider(
                                usageColor
                            )
                    )
            )

            Spacer(
                GlanceModifier
                    .width(4.dp)
            )

            Text(
                text =
                    usageFormatted.second,

                style =
                    TextStyle(
                        fontSize =
                            unitSize,

                        fontWeight =
                            FontWeight.Medium,

                        color =
                            ColorProvider(
                                usageColor
                            )
                    ),

                modifier =
                    GlanceModifier
                        .padding(
                            bottom = 7.dp
                        )
            )
        }

        // ---------------------------------
        // TODAY
        // ---------------------------------

        Text(
            text =
                "Today",

            style =
                TextStyle(
                    fontSize =
                        todaySize,

                    color =
                        ColorProvider(
                            R.color.widget_gray_text
                        )
                )
        )

        Spacer(
            GlanceModifier
                .height(14.dp)
        )

        // ---------------------------------
        // PROGRESS AREA
        // ---------------------------------

        Row(
            modifier =
                GlanceModifier
                    .fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            val widgetWidth =
                LocalSize.current.width

            val percentageTextWidth =
                48.dp

            val percentageGap =
                8.dp

            // Width available for the outer pill.
            val barMaxWidth =
                (
                        widgetWidth -
                                28.dp -
                                percentageTextWidth -
                                percentageGap
                        ).coerceAtLeast(
                        40.dp
                    )

            // Visual fill is capped at 100%.
            // Percentage text can still show 235%.
            val visualProgress =
                percentageValue.coerceIn(
                    0.001,
                    1.0
                )

            // ---------------------------------
            // INNER BAR WIDTH
            // ---------------------------------

            // Remove exactly 7dp from left
            // and 7dp from right.
            val innerBarWidth =
                (
                        barMaxWidth -
                                (pillPadding * 2) -
                                1.dp
                        ).coerceAtLeast(0.dp)

            val fillWidth =
                innerBarWidth *
                        visualProgress.toFloat()

            // ---------------------------------
            // GLOW
            // ---------------------------------

            Box(
                modifier =
                    GlanceModifier
                        .width(
                            barMaxWidth
                        )
                        .height(
                            barHeight + 10.dp
                        )
                        .background(
                            ImageProvider(
                                if (isExceeded) {

                                    R.drawable
                                        .widget_capsule_glow_red

                                } else {

                                    R.drawable
                                        .widget_capsule_glow_green
                                }
                            )
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                // ---------------------------------
                // OUTER PILL
                // ---------------------------------

                Box(
                    modifier =
                        GlanceModifier
                            .fillMaxWidth()
                            .height(
                                barHeight
                            )
                            .background(
                                ImageProvider(
                                    R.drawable
                                        .widget_progress_track
                                )
                            ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    // ---------------------------------
                    // INNER FILL CONTAINER
                    //
                    // 7dp left
                    // 7dp right
                    // 7dp top
                    // 7dp bottom
                    // ---------------------------------

                    Box(
                        modifier =
                            GlanceModifier
                                .fillMaxWidth()
                                .height(
                                    fillHeight +
                                            (
                                                    pillPadding * 2
                                                    )
                                )
                                .padding(
                                    start = pillPadding,
                                    end = pillPadding
                                ),

                        contentAlignment =
                            Alignment.CenterStart
                    ) {

                        // ---------------------------------
                        // COLORED FILL
                        // ---------------------------------

                        if (
                            fillWidth > 0.dp
                        ) {

                            Box(
                                modifier =
                                    GlanceModifier
                                        .width(
                                            fillWidth
                                        )
                                        .height(
                                            fillHeight
                                        )
                                        .background(
                                            imageProvider =
                                                ImageProvider(
                                                    R.drawable
                                                        .widget_progress_fill_rounded
                                                ),

                                            colorFilter =
                                                ColorFilter.tint(
                                                    ColorProvider(
                                                        usageColor
                                                    )
                                                )
                                        )
                            ) {}
                        }
                    }

                    // ---------------------------------
                    // OUTER RIM
                    // ---------------------------------

                    Box(
                        modifier =
                            GlanceModifier
                                .fillMaxSize()
                                .background(
                                    ImageProvider(
                                        R.drawable
                                            .widget_progress_rim
                                    )
                                )
                    ) {}
                }
            }

            Spacer(
                GlanceModifier
                    .width(
                        percentageGap
                    )
            )

            // ---------------------------------
            // PERCENTAGE
            // ---------------------------------

            Text(
                text =
                    "${(percentageValue * 100).toInt()}%",

                style =
                    TextStyle(
                        fontSize =
                            percentageSize,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            ColorProvider(
                                usageColor
                            )
                    )
            )
        }

        Spacer(
            GlanceModifier
                .height(6.dp)
        )

        // ---------------------------------
        // LIMIT STATUS
        // ---------------------------------

        if (
            percentageValue >= 1.0
        ) {

            val labelText =
                if (isExceeded) {

                    "Limit Exceeded"

                } else {

                    "Limit Reached"
                }

            val labelIcon =
                if (isExceeded) {

                    android.R.drawable
                        .stat_sys_warning

                } else {

                    android.R.drawable
                        .checkbox_on_background
                }

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Image(
                    provider =
                        ImageProvider(
                            labelIcon
                        ),

                    contentDescription =
                        null,

                    modifier =
                        GlanceModifier
                            .width(15.dp)
                            .height(15.dp),

                    colorFilter =
                        ColorFilter.tint(
                            ColorProvider(
                                usageColor
                            )
                        )
                )

                Spacer(
                    GlanceModifier
                        .width(6.dp)
                )

                Text(
                    text =
                        labelText,

                    style =
                        TextStyle(
                            fontSize =
                                statusSize,

                            fontWeight =
                                FontWeight.Medium,

                            color =
                                ColorProvider(
                                    usageColor
                                )
                        )
                )
            }
        }
    }
}

@Composable
private fun SignalBars(
    color: Color
) {

    Row(
        modifier =
            GlanceModifier
                .width(20.dp)
                .height(20.dp),

        verticalAlignment =
            Alignment.Bottom,

        horizontalAlignment =
            Alignment.End
    ) {

        val barColor =
            ColorProvider(
                color
            )

        Box(
            modifier =
                GlanceModifier
                    .width(3.dp)
                    .height(6.dp)
                    .background(
                        barColor
                    )
        ) {}

        Spacer(
            GlanceModifier
                .width(2.dp)
        )

        Box(
            modifier =
                GlanceModifier
                    .width(3.dp)
                    .height(11.dp)
                    .background(
                        barColor
                    )
        ) {}

        Spacer(
            GlanceModifier
                .width(2.dp)
        )

        Box(
            modifier =
                GlanceModifier
                    .width(3.dp)
                    .height(16.dp)
                    .background(
                        barColor
                    )
        ) {}
    }
}

private fun getUsageColor(
    percentage: Double
): Color {

    return when {

        percentage < 0.7 -> {

            Color(
                0xFF42D96B
            )
        }

        percentage < 0.9 -> {

            val factor =
                (
                        (percentage - 0.7) /
                                0.2
                        ).toFloat()

            interpolate(
                start =
                    Color(
                        0xFF42D96B
                    ),

                end =
                    Color(
                        0xFFFFEB3B
                    ),

                factor =
                    factor
            )
        }

        percentage < 1.0 -> {

            val factor =
                (
                        (percentage - 0.9) /
                                0.1
                        ).toFloat()

            interpolate(
                start =
                    Color(
                        0xFFFFEB3B
                    ),

                end =
                    Color(
                        0xFFFF4D4D
                    ),

                factor =
                    factor
            )
        }

        else -> {

            Color(
                0xFFFF4D4D
            )
        }
    }
}

private fun interpolate(
    start: Color,
    end: Color,
    factor: Float
): Color {

    val r =
        start.red +
                (
                        end.red -
                                start.red
                        ) * factor

    val g =
        start.green +
                (
                        end.green -
                                start.green
                        ) * factor

    val b =
        start.blue +
                (
                        end.blue -
                                start.blue
                        ) * factor

    return Color(
        r,
        g,
        b,
        1.0f
    )
}

private fun formatUsage(
    bytes: Long
): Pair<String, String> {

    return when {

        bytes < 1024 -> {

            "${bytes}" to "B"
        }

        bytes <
                1024 * 1024 -> {

            String.format(
                Locale.getDefault(),
                "%.1f",
                bytes / 1024.0
            ) to "KB"
        }

        bytes <
                1024 * 1024 * 1024 -> {

            String.format(
                Locale.getDefault(),
                "%.1f",
                bytes /
                        (
                                1024.0 *
                                        1024.0
                                )
            ) to "MB"
        }

        else -> {

            String.format(
                Locale.getDefault(),
                "%.2f",
                bytes /
                        (
                                1024.0 *
                                        1024.0 *
                                        1024.0
                                )
            ) to "GB"
        }
    }
}