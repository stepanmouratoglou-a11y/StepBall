package com.stepan.stepball.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.QuizReportRepository
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import kotlinx.coroutines.launch

private val REPORT_CATEGORIES = listOf(
    "Wrong answer",
    "Outdated info",
    "UI / Bug",
    "Other"
)

/**
 * Small discreet flag button placed in quiz headers that opens a dialog
 * letting players report wrong answers, outdated stats, or bugs directly to Firestore.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportProblemButton(
    modeId: String,
    modeTitle: String,
    questionSummary: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(REPORT_CATEGORIES.first()) }
    var message by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable {
                errorText = null
                showDialog = true
            },
        shape = CircleShape,
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Flag,
                contentDescription = "Report a problem",
                tint = OnSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isSubmitting) {
                    showDialog = false
                }
            },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Report a problem",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = modeTitle,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Primary
                            )
                            Text(
                                text = questionSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        REPORT_CATEGORIES.forEach { category ->
                            val selected = selectedCategory == category
                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable(enabled = !isSubmitting) {
                                        selectedCategory = category
                                    },
                                shape = FullRoundedShape,
                                color = if (selected) Primary95 else SurfaceContainerLow,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) Primary else OutlineVariant
                                )
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Primary10 else OnSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = message,
                        onValueChange = {
                            message = it.take(500)
                            errorText = null
                        },
                        enabled = !isSubmitting,
                        placeholder = {
                            Text(
                                text = "Describe what's wrong with this question...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant,
                            focusedTextColor = OnSurface,
                            unfocusedTextColor = OnSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = Error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting && message.trim().isNotEmpty(),
                    onClick = {
                        isSubmitting = true
                        errorText = null
                        scope.launch {
                            QuizReportRepository.submitReport(
                                modeId = modeId,
                                modeTitle = modeTitle,
                                questionSummary = questionSummary,
                                category = selectedCategory,
                                message = message
                            ).onSuccess {
                                isSubmitting = false
                                message = ""
                                showDialog = false
                                Toast.makeText(
                                    context,
                                    "Thanks! Problem reported.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.onFailure { err ->
                                isSubmitting = false
                                errorText = err.localizedMessage
                                    ?: "Could not send report. Check your connection."
                            }
                        }
                    },
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = "Submit",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSubmitting,
                    onClick = { showDialog = false }
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurfaceVariant
                    )
                }
            }
        )
    }
}
