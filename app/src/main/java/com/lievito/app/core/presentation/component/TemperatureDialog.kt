package com.lievito.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lievito.app.R
import com.lievito.app.core.domain.model.TemperatureResult
import com.lievito.app.core.domain.usecase.GetTemperatureUseCase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemperatureDialog(
    onDismissRequest: (TemperatureResult) -> Unit
) {
    val context = LocalContext.current
    val getTemperatureUseCase = remember { GetTemperatureUseCase(context) }
    
    var isAutodetectOn by remember { mutableStateOf(true) }
    var currentTemperature by remember { mutableFloatStateOf(0f) }
    var manualTemperature by remember { mutableStateOf("22") }
    var sensorStatus by remember { mutableStateOf<TemperatureResult?>(null) }

    LaunchedEffect(isAutodetectOn) {
        if (isAutodetectOn) {
            getTemperatureUseCase().collect { result ->
                sensorStatus = result
                when (result) {
                    is TemperatureResult.Success -> {
                        currentTemperature = result.temperature
                        manualTemperature = "%.1f".format(result.temperature)
                    }
                    is TemperatureResult.Battery -> {
                        currentTemperature = result.temperature
                        manualTemperature = "%.1f".format(result.temperature)
                    }
                    else -> { /* Handle other cases if needed */ }
                }
            }
        }
    }

    BasicAlertDialog(
        onDismissRequest = { onDismissRequest(TemperatureResult.Cancelled) },
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .width(312.dp)
                .height(403.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title and Description
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Get temperature",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Measuring temperature. For optimal results take off the case and stop charging.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Temperature Value Box (White Pill)
                Surface(
                    color = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isAutodetectOn) {
                                Text(
                                    text = "%.1f".format(currentTemperature),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier.width(100.dp)
                                )
                            } else {
                                BasicTextField(
                                    value = manualTemperature,
                                    onValueChange = { manualTemperature = it },
                                    textStyle = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.width(100.dp)
                                )
                            }
                            Text(
                                text = "°C",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Normal
                                )
                            )
                        }
                        
                        // Edit icon
                        if (!isAutodetectOn) {
                            Icon(
                                painter = painterResource(R.drawable.ic_edit),
                                contentDescription = "Manual Entry",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 16.dp)
                                    .size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Autodetect Status Toggle (Badge Style)
                Box(
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .background(
                            color = if (isAutodetectOn) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.errorContainer,
                            shape = CircleShape
                        )
                        .clickable { isAutodetectOn = !isAutodetectOn }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isAutodetectOn) "Autodetect on" else "Autodetect off",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isAutodetectOn) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onErrorContainer
                        )
                    )
                }

                // Action Button
                Button(
                    onClick = {
                        if (sensorStatus is TemperatureResult.SensorNotAvailable && isAutodetectOn) {
                            onDismissRequest(TemperatureResult.SensorNotAvailable)
                            return@Button
                        }
                        
                        val temp = when (val res = sensorStatus) {
                            is TemperatureResult.Success -> res.temperature
                            is TemperatureResult.Battery -> res.temperature
                            else -> currentTemperature
                        }
                        
                        if (!isAutodetectOn) {
                            val manualTemp = manualTemperature.toFloatOrNull() ?: temp
                            onDismissRequest(TemperatureResult.Success(manualTemp))
                        } else {
                            onDismissRequest(sensorStatus ?: TemperatureResult.Success(temp))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star_outlined),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Use temperature",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun TemperatureDialogPreview() {
    com.lievito.app.core.util.Preview {
        TemperatureDialog(onDismissRequest = {})
    }
}
