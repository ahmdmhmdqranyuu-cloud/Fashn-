package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.StoreBrandBagIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBright
import com.example.ui.theme.BrandOrangeDeep
import com.example.util.LegalPolicies

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimpleAuthScreen(
    onCreateAccount: (name: String, age: Int, address: String, policyVersion: String) -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenTermsOfUse: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var ageText by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var acceptedPolicies by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    StoreBrandBagIcon(modifier = Modifier.size(50.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "أهلاً بك في متجر الفشن",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "أنشئ حسابك السريع لبدء التسوق وتسهيل إرسال طلباتك",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            errorMessage = null
                        },
                        label = { Text("الاسم") },
                        placeholder = { Text("اكتب اسمك الكامل") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = BrandOrange)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandOrange,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_name_input")
                    )

                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { input ->
                            ageText = input.filter { it.isDigit() }.take(3)
                            errorMessage = null
                        },
                        label = { Text("السن") },
                        placeholder = { Text("مثال: 25") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Cake, contentDescription = null, tint = BrandOrange)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandOrange,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_age_input")
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = {
                            address = it
                            errorMessage = null
                        },
                        label = { Text("العنوان") },
                        placeholder = { Text("المدينة - الشارع - علامة مميزة") },
                        leadingIcon = {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = BrandOrange)
                        },
                        minLines = 2,
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandOrange,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_address_input")
                    )

                    // Explicit unchecked-by-default policy consent row with clickable links
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = acceptedPolicies,
                            onCheckedChange = {
                                acceptedPolicies = it
                                errorMessage = null
                            },
                            colors = CheckboxDefaults.colors(checkedColor = BrandOrange),
                            modifier = Modifier.testTag("consent_checkbox")
                        )
                        FlowRow(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "أوافق على ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "سياسة الخصوصية",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    textDecoration = TextDecoration.Underline
                                ),
                                color = BrandOrangeDeep,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenPrivacyPolicy)
                                    .padding(horizontal = 2.dp, vertical = 2.dp)
                                    .testTag("register_privacy_link")
                            )
                            Text(
                                text = " و",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "شروط الاستخدام",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    textDecoration = TextDecoration.Underline
                                ),
                                color = BrandOrangeDeep,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenTermsOfUse)
                                    .padding(horizontal = 2.dp, vertical = 2.dp)
                                    .testTag("register_terms_link")
                            )
                        }
                    }

                    errorMessage?.let { err ->
                        Text(
                            text = err,
                            color = BadgeRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("register_error_text")
                        )
                    }

                    Button(
                        onClick = {
                            val cleanName = name.trim()
                            val parsedAge = ageText.trim().toIntOrNull()
                            val cleanAddress = address.trim()
                            when {
                                cleanName.length < 2 -> {
                                    errorMessage = "يرجى إدخال الاسم بشكل صحيح"
                                }
                                parsedAge == null || parsedAge !in 10..120 -> {
                                    errorMessage = "يرجى إدخال سن صحيح بين 10 و 120"
                                }
                                cleanAddress.length < 5 -> {
                                    errorMessage = "يرجى إدخال العنوان بالتفصيل"
                                }
                                !acceptedPolicies -> {
                                    errorMessage = "يرجى الموافقة على سياسة الخصوصية وشروط الاستخدام للمتابعة"
                                }
                                else -> {
                                    onCreateAccount(
                                        cleanName,
                                        parsedAge,
                                        cleanAddress,
                                        LegalPolicies.CURRENT_POLICY_VERSION
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(
                                Brush.horizontalGradient(
                                    if (acceptedPolicies) {
                                        listOf(BrandOrangeDeep, BrandOrangeBright)
                                    } else {
                                        listOf(
                                            BrandOrangeDeep.copy(alpha = 0.55f),
                                            BrandOrangeBright.copy(alpha = 0.55f)
                                        )
                                    }
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .testTag("create_account_button")
                    ) {
                        Text(
                            text = "إنشاء حساب",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            color = com.example.ui.theme.BeigeOnAccent
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PolicyReconsentScreen(
    currentVersion: String,
    onAcceptUpdatedPolicy: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfUse: () -> Unit,
    onDeleteAccountAndExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var accepted by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .testTag("policy_reconsent_screen")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "تحديث سياسة الخصوصية",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "تم تحديث سياسة الخصوصية وشروط الاستخدام إلى الإصدار ($currentVersion). يرجى مراجعتها والموافقة الصريحة للاستمرار في استخدام حسابك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = accepted,
                        onCheckedChange = { accepted = it; error = null },
                        colors = CheckboxDefaults.colors(checkedColor = BrandOrange),
                        modifier = Modifier.testTag("reconsent_checkbox")
                    )
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("أوافق على ", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "سياسة الخصوصية",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                textDecoration = TextDecoration.Underline
                            ),
                            color = BrandOrangeDeep,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenPrivacyPolicy)
                        )
                        Text(" و", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "شروط الاستخدام",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                textDecoration = TextDecoration.Underline
                            ),
                            color = BrandOrangeDeep,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenTermsOfUse)
                        )
                    }
                }
                error?.let {
                    Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        if (!accepted) {
                            error = "يرجى تحديد مربع الموافقة للمتابعة"
                        } else {
                            onAcceptUpdatedPolicy()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reconsent_accept_button")
                ) {
                    Text("موافقة ومتابعة", fontWeight = FontWeight.Bold, color = com.example.ui.theme.BeigeOnAccent)
                }
                Text(
                    text = "رفض وحذف الحساب المحلي",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = BadgeRed,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onDeleteAccountAndExit)
                        .padding(vertical = 6.dp)
                )
            }
        }
    }
}
