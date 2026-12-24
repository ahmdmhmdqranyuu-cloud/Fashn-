package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cloud.CloudProductReview
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandGoldAccent
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProductReviewsSection(
    productTitle: String,
    reviews: List<CloudProductReview>,
    currentUserId: String,
    fallbackRating: Double,
    isSubmitting: Boolean,
    onSubmitReview: (rating: Int, comment: String, onDone: () -> Unit) -> Unit,
    onDeleteReview: (reviewId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val myReview = remember(reviews, currentUserId) {
        reviews.firstOrNull { it.userId == currentUserId }
    }

    var showEditor by remember(myReview?.id) { mutableStateOf(false) }
    var draftRating by remember(myReview?.rating, showEditor) {
        mutableIntStateOf((myReview?.rating ?: 5L).toInt().coerceIn(1, 5))
    }
    var draftComment by remember(myReview?.comment, showEditor) {
        mutableStateOf(myReview?.comment.orEmpty())
    }
    var commentError by remember { mutableStateOf<String?>(null) }

    val averageRating = remember(reviews, fallbackRating) {
        if (reviews.isNotEmpty()) {
            ((reviews.map { it.rating }.average()) * 10.0).roundToInt() / 10.0
        } else {
            fallbackRating
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تقييمات وتعليقات العملاء",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
            TextButton(
                onClick = { showEditor = !showEditor },
                modifier = Modifier.testTag("toggle_review_editor_button")
            ) {
                Icon(
                    imageVector = if (myReview != null) Icons.Rounded.Edit else Icons.Rounded.RateReview,
                    contentDescription = null,
                    tint = BrandOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = when {
                        showEditor -> "إغلاق"
                        myReview != null -> "تعديل تقييمك"
                        else -> "أضف تقييمك"
                    },
                    color = BrandOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Average Rating Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.width(88.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f", averageRating),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp
                        ),
                        color = BrandOrangeDeep
                    )
                    StarRow(rating = averageRating, starSize = 15.dp)
                    Text(
                        text = if (reviews.isEmpty()) "لا توجد تعليقات" else "${reviews.size} تقييم",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (star in 5 downTo 1) {
                        val count = reviews.count { it.rating.toInt() == star }
                        val progress = if (reviews.isEmpty()) 0f else count.toFloat() / reviews.size.toFloat()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$star",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(12.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = BrandGoldAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = BrandGoldAccent,
                                trackColor = MaterialTheme.colorScheme.outline,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Add / Edit Review Form
        if (showEditor) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ما تقييمك لـ \"$productTitle\"؟",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..5) {
                            val filled = star <= draftRating
                            IconButton(
                                onClick = { draftRating = star },
                                modifier = Modifier.testTag("review_star_$star")
                            ) {
                                Icon(
                                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "تقييم $star نجوم",
                                    tint = if (filled) BrandGoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = draftComment,
                        onValueChange = {
                            draftComment = it
                            commentError = null
                        },
                        label = { Text("اكتب رأيك وتعليقك") },
                        placeholder = { Text("شارك تجربتك مع الخامة والمقاس وسرعة التوصيل...") },
                        isError = commentError != null,
                        supportingText = commentError?.let { err -> { Text(err) } },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandOrange,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_comment_input")
                    )
                    Button(
                        onClick = {
                            if (draftComment.trim().isEmpty()) {
                                commentError = "يرجى كتابة تعليق قبل الإرسال"
                            } else {
                                onSubmitReview(draftRating, draftComment.trim()) {
                                    showEditor = false
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_review_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(Modifier.size(20.dp), com.example.ui.theme.BeigeOnAccent, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (myReview != null) "حفظ التعديل" else "نشر التقييم",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Reviews List
        if (reviews.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "لا توجد تعليقات عملاء بعد. كن أول من يقيّم هذا المنتج ويساعد الآخرين في الاختيار!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            reviews.forEach { review ->
                CustomerReviewCard(
                    review = review,
                    isOwnReview = review.userId == currentUserId,
                    onEdit = { showEditor = true },
                    onDelete = { onDeleteReview(review.id) }
                )
            }
        }
    }
}

@Composable
private fun CustomerReviewCard(
    review: CloudProductReview,
    isOwnReview: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(review.createdAt) {
        review.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("d MMM yyyy", Locale("ar")).format(date)
        } ?: "الآن"
    }
    val initial = remember(review.authorName) {
        review.authorName.trim().firstOrNull()?.toString() ?: "ع"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BrandOrange.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = BrandOrangeDeep
                        )
                    }
                    Column {
                        Text(
                            text = if (isOwnReview) "${review.authorName} (أنت)" else review.authorName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StarRow(rating = review.rating.toDouble(), starSize = 13.dp)
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isOwnReview) {
                    Row {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("edit_my_review_button")
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "تعديل تعليقك",
                                tint = BrandOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_my_review_button")
                        ) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "حذف تعليقك",
                                tint = BadgeRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StarRow(
    rating: Double,
    starSize: androidx.compose.ui.unit.Dp
) {
    val filledCount = rating.roundToInt().coerceIn(0, 5)
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= filledCount) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = BrandGoldAccent,
                modifier = Modifier.size(starSize)
            )
        }
    }
}
