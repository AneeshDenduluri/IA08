package com.example.ia08technical

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DrawnStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
)

private val colors = listOf(
    Color(0xFF202124),
    Color(0xFFE53935),
    Color(0xFFFB8C00),
    Color(0xFFFDD835),
    Color(0xFF43A047),
    Color(0xFF1E88E5),
    Color(0xFF8E24AA),
    Color(0xFFD81B60),
    Color.White,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DoodleTheme {
                DoodleScreen()
            }
        }
    }
}

@Composable
fun DoodleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF5367D5),
            secondary = Color(0xFF65758B),
            background = Color(0xFFF5F6FA),
            surface = Color.White
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoodleScreen() {

    // Drawing state
    val strokes = remember {
        mutableStateListOf<DrawnStroke>()
    }

    // Brush settings
    var brushSize by remember { mutableFloatStateOf(8f) }
    var selectedColor by remember {
        mutableStateOf(colors.first())
    }
    var isEraser by remember {
        mutableStateOf(value = false)
    }

    val brushSizePx = with(LocalDensity.current) {
        brushSize.dp.toPx()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Doodle",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Your little digital sketchbook",
                            fontSize = 12.sp
                        )
                    }
                },
                actions = {

                    // Bonus: Undo
                    IconButton(
                        onClick = {
                            if (strokes.isNotEmpty()) {
                                strokes.removeAt(strokes.lastIndex)
                            }
                        },
                        enabled = strokes.isNotEmpty()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo last stroke"
                        )
                    }

                    // Required: Clear canvas
                    IconButton(
                        onClick = {
                            strokes.clear()
                        },
                        enabled = strokes.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Clear canvas"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Brush controls
            ToolPanel(
                brushSize = brushSize,
                onBrushSizeChange = {
                    brushSize = it
                },
                selectedColor = selectedColor,
                onColorSelected = {
                    selectedColor = it
                    isEraser = false
                },
                isEraser = isEraser,
                onEraserToggle = {
                    isEraser = it
                }
            )

            // Drawing surface
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(20.dp)
                    )
            ) {

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))

                        // Handle dragging
                        .pointerInput(
                            selectedColor,
                            brushSizePx,
                            isEraser
                        ) {
                            detectDragGestures(
                                onDragStart = { start ->

                                    strokes.add(
                                        DrawnStroke(
                                            points = listOf(start),
                                            color = if (isEraser) {
                                                Color.White
                                            } else {
                                                selectedColor
                                            },
                                            width = if (isEraser) {
                                                brushSizePx * 2.4f
                                            } else {
                                                brushSizePx
                                            }
                                        )
                                    )
                                },

                                onDrag = { change, _ ->

                                    change.consume()

                                    val index = strokes.lastIndex

                                    if (index >= 0) {
                                        val current = strokes[index]

                                        strokes[index] = current.copy(
                                            points = current.points +
                                                    change.position
                                        )
                                    }
                                }
                            )
                        }

                        // Handle single taps
                        .pointerInput(
                            selectedColor,
                            brushSizePx,
                            isEraser
                        ) {
                            detectTapGestures { position ->

                                strokes.add(
                                    DrawnStroke(
                                        points = listOf(position),
                                        color = if (isEraser) {
                                            Color.White
                                        } else {
                                            selectedColor
                                        },
                                        width = if (isEraser) {
                                            brushSizePx * 2.4f
                                        } else {
                                            brushSizePx
                                        }
                                    )
                                )
                            }
                        }
                ) {

                    // Redraw all recorded strokes
                    strokes.forEach { stroke ->

                        if (stroke.points.size == 1) {

                            // Draw a dot for a single point
                            drawCircle(
                                color = stroke.color,
                                radius = stroke.width / 2f,
                                center = stroke.points.first()
                            )

                        } else {

                            // Construct a path from recorded points
                            val path = Path().apply {

                                moveTo(
                                    stroke.points.first().x,
                                    stroke.points.first().y
                                )

                                stroke.points.drop(1).forEach { point ->
                                    lineTo(point.x, point.y)
                                }
                            }

                            drawPath(
                                path = path,
                                color = stroke.color,
                                style = Stroke(
                                    width = stroke.width,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }

                // Empty canvas hint
                if (strokes.isEmpty()) {
                    Text(
                        text = "Start drawing here",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFFADB3C2),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Text(
                text = "${strokes.size} strokes  •  Draw with your finger or mouse",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun ToolPanel(
    brushSize: Float,
    onBrushSizeChange: (Float) -> Unit,
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    isEraser: Boolean,
    onEraserToggle: (Boolean) -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Brush size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Brush size",
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    "${brushSize.toInt()} dp",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Slider(
                value = brushSize,
                onValueChange = onBrushSizeChange,
                valueRange = 2f..36f
            )

            // Color selection and eraser
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Brush color",
                    fontWeight = FontWeight.SemiBold
                )

                FilterChip(
                    selected = isEraser,
                    onClick = {
                        onEraserToggle(!isEraser)
                    },
                    label = {
                        Text(if (isEraser) "Eraser on" else "Eraser")
                    },
                    leadingIcon = {
                        Icon(
                            if (isEraser) {
                                Icons.Default.AutoFixHigh
                            } else {
                                Icons.Default.Brush
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            // Color palette
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                colors.forEach { color ->

                    val selected =
                        !isEraser && (selectedColor == color)

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = CircleShape
                            )
                            .clickable {
                                onColorSelected(color)
                            },
                        contentAlignment = Alignment.Center
                    ) {

                        if (selected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Selected color",
                                tint = if (color.luminance() > 0.55f) {
                                    Color.Black
                                } else {
                                    Color.White
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
