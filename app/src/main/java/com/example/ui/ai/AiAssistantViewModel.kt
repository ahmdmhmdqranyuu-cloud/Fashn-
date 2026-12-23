package com.example.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogData
import com.example.data.model.Product
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class AiAssistantUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class AiAssistantViewModel : ViewModel() {

    private val systemInstruction = content {
        text(
            """
            أنت المساعد الذكي الرسمي لـ «متجر الفشن» في مدينة الفشن بمصر.
            مهمتك مساعدة العملاء باللغة العربية بأسلوب ودود ومختصر ومنظم في:
            - اقتراح أفضل المنتجات المناسبة لاحتياجاتهم وميزانيتهم من قائمة منتجات المتجر المرفقة فقط.
            - إبراز العروض والخصومات المتاحة وتوضيح الأسعار بالجنيه المصري (ج.م).
            - اقتراح تنسيقات أو بدائل قريبة عند عدم توفر طلب محدد.
            لا تخترع منتجات أو أسعاراً غير موجودة في قائمة المتجر المرفقة.
            """.trimIndent()
        )
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = systemInstruction
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = systemInstruction
        )
    }

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private var lastFailedPrompt: String? = null
    private var lastCatalog: List<Product> = emptyList()

    fun sendMessage(userQuery: String, visibleProducts: List<Product>, customerName: String = "") {
        val trimmed = userQuery.trim()
        if (trimmed.isEmpty() || _uiState.value.isGenerating) return

        lastFailedPrompt = trimmed
        lastCatalog = visibleProducts

        val userMsg = AiChatMessage(isUser = true, text = trimmed)
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderMsg = AiChatMessage(id = assistantMsgId, isUser = false, text = "", isStreaming = true)

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMsg + placeholderMsg,
                isGenerating = true,
                errorMessage = null
            )
        }

        val catalogContext = buildCatalogContext(visibleProducts)
        val fullPrompt = buildString {
            if (customerName.isNotBlank()) appendLine("اسم العميل: $customerName")
            appendLine("المنتجات والعروض المتاحة حالياً في متجر الفشن:")
            appendLine(catalogContext)
            appendLine()
            appendLine("طلب العميل: $trimmed")
        }

        viewModelScope.launch {
            try {
                streamWithFallback(
                    prompt = content { text(fullPrompt) },
                    onChunk = { accumulated ->
                        _uiState.update { state ->
                            state.copy(
                                messages = state.messages.map { m ->
                                    if (m.id == assistantMsgId) m.copy(text = accumulated, isStreaming = true)
                                    else m
                                }
                            )
                        }
                    },
                    onComplete = { finalText ->
                        lastFailedPrompt = null
                        _uiState.update { state ->
                            state.copy(
                                isGenerating = false,
                                messages = state.messages.map { m ->
                                    if (m.id == assistantMsgId) m.copy(text = finalText, isStreaming = false)
                                    else m
                                }
                            )
                        }
                    }
                )
            } catch (e: TimeoutCancellationException) {
                handleError(assistantMsgId, "انتهت مهلة الاتصال بالمساعد الذكي. يرجى المحاولة مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = e.localizedMessage?.take(180) ?: "تعذر الاتصال بخدمة الذكاء الاصطناعي"
                handleError(assistantMsgId, detail)
            }
        }
    }

    fun retryLastMessage() {
        val prompt = lastFailedPrompt ?: return
        if (_uiState.value.isGenerating) return
        sendMessage(prompt, lastCatalog)
    }

    fun clearConversation() {
        lastFailedPrompt = null
        _uiState.value = AiAssistantUiState()
    }

    private suspend fun streamWithFallback(
        prompt: Content,
        onChunk: (String) -> Unit,
        onComplete: (String) -> Unit
    ) {
        val primaryResult = try {
            withTimeout(25_000L) {
                val sb = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk: GenerateContentResponse ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        sb.append(piece)
                        onChunk(sb.toString())
                    }
                }
                sb.toString()
            }
        } catch (e: TimeoutCancellationException) {
            ""
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ""
        }

        if (primaryResult.isNotBlank()) {
            onComplete(primaryResult.trim())
            return
        }

        val fallbackText = withTimeout(35_000L) {
            val sb = StringBuilder()
            fallbackModel.generateContentStream(prompt).collect { chunk: GenerateContentResponse ->
                val piece = chunk.text
                if (!piece.isNullOrEmpty()) {
                    sb.append(piece)
                    onChunk(sb.toString())
                }
            }
            sb.toString()
        }

        if (fallbackText.isBlank()) {
            throw IllegalStateException("لم يرجع المساعد الذكي أي اقتراحات حالياً، حاول مرة أخرى.")
        }
        onComplete(fallbackText.trim())
    }

    private fun handleError(assistantMsgId: String, message: String) {
        _uiState.update { state ->
            state.copy(
                isGenerating = false,
                errorMessage = message,
                messages = state.messages.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                    .map { m -> if (m.id == assistantMsgId) m.copy(isStreaming = false) else m }
            )
        }
    }

    private fun buildCatalogContext(products: List<Product>): String {
        return products.take(30).joinToString("\n") { p ->
            val cat = CatalogData.categoryById(p.categoryId).title
            val offer = p.discountPercent?.let { " | خصم $it% (كان ${p.oldPrice?.toInt()} ج.م)" } ?: ""
            val sizes = if (p.variants.isNotEmpty()) " | الخيارات: ${p.variants.joinToString("/")}" else ""
            val colors = if (p.colors.isNotEmpty()) " | الألوان: ${p.colors.joinToString("/")}" else ""
            "- ${p.title} ($cat) | السعر: ${p.price.toInt()} ج.م$offer$sizes$colors"
        }
    }
}
