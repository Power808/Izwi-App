package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Model Data Classes for Request/Response ---

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

// --- Message Translation Output Schema ---

@JsonClass(generateAdapter = true)
data class TranslationItem(
    val lang: String,
    val text: String,
    val tone: String,
    val reading_level: String,
    val predicted_sentiment: String
)

@JsonClass(generateAdapter = true)
data class TranslationResponse(
    val translations: List<TranslationItem>
)

// --- Retrofit API Interface ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    val jsonMoshy: Moshi get() = moshi
}

// --- High-Level Call Class ---

class GeminiService {

    private val api: GeminiApiService = GeminiClient.service

    /**
     * Determines whether the current configured key is a fallback placeholder.
     */
    fun isKeyAvailable(customKey: String?): Boolean {
        val key = customKey?.trim()?.ifEmpty { null } ?: BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && !key.contains("MY_GEMINI") && !key.contains("API_KEY")
    }

    /**
     * Call prompt for "Ask Izwi" Q&A
     */
    suspend fun askIzwi(
        clientLabel: String,
        sector: String,
        question: String,
        contextJson: String,
        customKey: String? = null
    ): String {
        val activeKey = customKey?.trim()?.ifEmpty { null } ?: BuildConfig.GEMINI_API_KEY

        val systemPrompt = """
            You are Izwi, a highly specialized South African customer and citizen voice analyst. 
            You must reply in three short, crisp paragraphs using plain, professional South African English.
            Never use em dashes or hyphens under any circumstances.
            Do not use words like leverage, unlock, harness, streamline, robust, seamless, or navigate. 
            Do not invent figures outside the context. Summarize concisely for business/public sector owners.
            
            Structure of response:
            1. Paragraph 1: What is happening and what the data shows.
            2. Paragraph 2: Why it matters commercially (or for public trust if a municipal client).
            3. Paragraph 3: What to do next, in one or two practical, immediate steps.
        """.trimIndent()

        val userPrompt = """
            Client: $clientLabel. Sector: $sector.
            Here is this week's customer listening data represented as a JSON block:
            $contextJson
            
            User Question: "$question"
            
            Analyze the question strictly based on the provided JSON data. Write your response now:
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(userPrompt)))
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.4f),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(systemPrompt)))
        )

        return try {
            val response = api.generateContent(activeKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response from Gemini API."
        } catch (e: Exception) {
            Log.e("GeminiService", "API Error: ${e.message}", e)
            throw e
        }
    }

    /**
     * Call translation and rewrite for "Message Writer"
     */
    suspend fun translateMessage(
        messageText: String,
        purpose: String,
        audience: String,
        channel: String,
        targetLanguages: List<String>,
        customKey: String? = null
    ): List<TranslationItem> {
        val activeKey = customKey?.trim()?.ifEmpty { null } ?: BuildConfig.GEMINI_API_KEY

        val targetLangsString = targetLanguages.joinToString(", ")

        val systemPrompt = """
            You are Izwi, a South African multilingual translation and notice writer. 
            The user wants to write a communication message. You must translate, adapt, and rewrite their input text into the following requested South African languages: $targetLangsString.
            
            Requirements:
            - Keep the adapted text appropriate for the selected channel ($channel), tone purpose ($purpose), and audience ($audience).
            - Always return the translations in raw JSON format, strictly following the JSON schema provided.
            - Do not include any markdown formatting wrappers or preamble, return ONLY the raw string matching:
              {"translations": [{"lang": "Language Name", "text": "Translated and rewritten content", "tone": "warm|neutral|firm|urgent", "reading_level": "basic|intermediate|advanced", "predicted_sentiment": "positive|neutral|negative"}]}
            - Avoid em dashes. Avoid clichés.
        """.trimIndent()

        val userPrompt = """
            Adapt the following text:
            "$messageText"
            
            Requested Languages: $targetLangsString
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(userPrompt)))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.5f,
                responseMimeType = "application/json"
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(systemPrompt)))
        )

        try {
            val response = api.generateContent(activeKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("Empty model response")

            // Parse response
            val adapter = GeminiClient.jsonMoshy.adapter(TranslationResponse::class.java)
            val parsed = adapter.fromJson(jsonText)
            return parsed?.translations ?: throw Exception("Failed to deserialize translations JSON")
        } catch (e: Exception) {
            Log.e("GeminiService", "Moshi Translation Error: ${e.message}", e)
            throw e
        }
    }

    /**
     * Standard high-fidelity local fallbacks for Ask Izwi
     */
    fun getLocalAskFallback(clientId: String, question: String): String {
        val isTopComplaint = question.contains("complaint", ignoreCase = true) ||
                question.contains("issue", ignoreCase = true) ||
                question.contains("problem", ignoreCase = true)
        
        val isLang = question.contains("language", ignoreCase = true) ||
                question.contains("zulu", ignoreCase = true) ||
                question.contains("xhosa", ignoreCase = true) ||
                question.contains("afrikaans", ignoreCase = true) ||
                question.contains("sotho", ignoreCase = true)

        val isDraft = question.contains("draft", ignoreCase = true) ||
                question.contains("write", ignoreCase = true) ||
                question.contains("notice", ignoreCase = true) ||
                question.contains("reply", ignoreCase = true)

        return when (clientId) {
            "kwanda" -> {
                when {
                    isTopComplaint -> {
                        "The clearest signal this week is Queue times at checkout. It shows up 412 times in recent logs, mostly concentrated in Midrand, Johannesburg CBD, and Polokwane. A typical customer note mentions waiting 35+ minutes during peak lunch hours with only two tills open.\n\nThis matters commercially because checkouts represent the final impression of the store experience. Long checkouts lead to shopping basket abandonment and immediately trigger negative reviews on Hellopeter.\n\nWe recommend named store managers be assigned to peak-hour checkout schedules over the next 24 hours. A short acknowledgement should be posted in English and isiZulu, followed by a monitor on the volume over the next 48 hours."
                    }
                    isLang -> {
                        "English leads customer conversations at 38%, followed closely by isiZulu at 22% and Afrikaans at 14%. Together with isiXhosa (11%), non-English languages represent close to 60% of all customer feedback.\n\nIf corporate communication is delivered only in English, we fail to directly reach some 62% of our customers’ home languages. This is why customer trust in rural or township branches often drifts down.\n\nNext steps: Route checkout notices through the Message Writer to verify phrasing in isiZulu and Afrikaans, and compare the customer sentiment response in those zones next week."
                    }
                    isDraft -> {
                        "For checkout notices, the two languages to prioritize are isiZulu and English, plus Afrikaans depending on the target region.\n\nThis is essential because a direct, warm greeting in a customer's registered home tongue decreases friction, particularly during queue outages.\n\nNext step: Draft a brief 2-sentence notice, run it through Message Writer, and ask a native-speaking staff member at our Gqeberha branch to verify the tone."
                    }
                    else -> {
                        "Based on customer listening data for Kwanda Retail, general sentiment stands at 62% positive and 15% negative, with Queue times at checkout as the primary topic (412 mentions).\n\nThis indicates strong fundamental customer loyalty with specific operational pain points. Conversational trends show major participation across KwaZulu-Natal and Gauteng.\n\nWe recommend using Ask Izwi to query detailed topics, such as 'loyalty app issues' or 'draft a staff greeting'."
                    }
                }
            }
            "khaya" -> {
                when {
                    isTopComplaint -> {
                        "The dominant complaint of the week is App crashes on transfer, accounting for 1,204 critical mentions. This is highly concentrated among customers using Android 13 since the patch on Tuesday.\n\nThis matters for customer trust because transaction security is a brand-defining service. Customers experiencing app freezes are highly susceptible to banking churn.\n\nNext step: Release a quick technical update to the Android store. Simultaneously, place an alert banner on the app portal in English, isiZulu, and Sesotho reassuring users of automatic refunds."
                    }
                    isLang -> {
                        "Khaya Bank's conversations occur in English (44%), isiZulu (18%), isiXhosa (12%), and Afrikaans (11%). 11 total languages are currently active, including requests for South African Sign Language (SASL support).\n\nDelivering critical banking and fraud alerts only in English creates user anxiety and reduces response rates for core anti-fraud alerts.\n\nNext step: Ensure that emergency fraud messages are generated in Afrikaans, isiXhosa, and isiZulu concurrently to enable rapid comprehension."
                    }
                    isDraft -> {
                        "For banking services, security and clarity are crucial. Tone should be firm but warm to foster safety and avoid confusion.\n\nThis matches banking regulations where communication clarity is vital to minimize compliance liabilities.\n\nNext steps: Draft a direct fraud caution notice, convert to multiple target languages in the Message Writer, and save the versions for branch deployment."
                    }
                    else -> {
                        "Based on listening archives for Khaya Bank, sentiment this week is 54% positive and 22% negative. The top spike is 'app crashes' with 1,204 mentions, followed by 'high charges' with 876 mentions.\n\nThis indicates an immediate need for tech reassurance alongside banking charge reviews for low-income accounts.\n\nWe encourage specific queries, for example 'summarise isiZulu feedback' or 'app crash details'."
                    }
                }
            }
            "mthatha" -> {
                when {
                    isTopComplaint -> {
                        "The priority citizen issue is the Water outage in Ngangelizwe, where taps have run completely dry for three days, leading to school closures and severe community distress (1,621 mentions).\n\nThis is critical for public trust because basic water services are a constitutional right. Continued silence or English-only generic advisories can increase service delivery protest risks.\n\nImmediate steps: Dispatch municipal tankers to designated ward zones immediately. Publish a localized public notice in isiXhosa explaining the pipe burst, timeline, and delivery locations."
                    }
                    isLang -> {
                        "The overwhelming home language in Mthatha conversation is isiXhosa at 51%, followed by English at 31% and isiZulu at 8%. Together, African languages represent 63% of the community.\n\nPublic service notices published entirely in English exclude a large portion of the constituency, especially when discussing dry water grids or prepayment metrics.\n\nNext step: Run the district water notice through Message Writer to generate a polite, clear isiXhosa version and syndicate immediately via radio."
                    }
                    isDraft -> {
                        "Public sector communications must be polite, transparent, and direct. Avoid technical municipal jargon. isiXhosa is the primary language to prioritize.\n\nThis is key to building mutual trust and demonstrating responsive, community-centered governance.\n\nNext step: Generate the water notice, save the translation in the Izwi log, and send to the communication officer for local broadcast."
                    }
                    else -> {
                        "Citizen sentiment for the City of Mthatha is currently 40% negative and 31% positive. Service issues like 'water outages' (1,621) and 'R61 potholes' (904) dominate conversation.\n\nThis shows high citizen frustration that requires proactive, direct public communications in local languages to manage expectations.\n\nPlease ask distinct questions to drill down, such as 'draft public notice' or 'summarise potholes'."
                    }
                }
            }
            else -> { // mazulu
                when {
                    isTopComplaint -> {
                        "The primary concern for MaZulu is WhatsApp reply speed, which resulted in 9 lost orders this week from customers trying to order dinner around 5 PM but only getting responses after 8 PM.\n\nThis is a critical commercial leak because township food delivery is based on instant gratification. Slow replies mean customers immediately buy elsewhere.\n\nImmediate step: Configure a simple automated reply in isiZulu and English on WhatsApp Business stating that receipt is acknowledged and food prep is starting."
                    }
                    isLang -> {
                        "isiZulu dominates the kitchen's conversation at 58%, followed by English at 32% and Afrikaans at 6%. \n\nWriting social media responses or menu titles in warm, colloquial isiZulu immediately sets a friendly township kitchen vibe.\n\nNext step: Write your weekend specials in isiZulu and English, and use the Message Writer to verify they feel appetizing."
                    }
                    else -> {
                        "MaZulu's Kitchen has excellent sentiment at 78% positive and 9% negative. Customers absolutely love the Tripe and Pap (94 mentions), but Friday delivery lags slightly.\n\nThis shows strong organic success. Focusing on reply speeds on Friday nights will lock in maximum revenue.\n\nQuery specific township trends or ask for menu recommendations."
                    }
                }
            }
        }
    }

    /**
     * Standard local translation fallbacks for the Message Writer
     */
    fun getLocalTranslationFallback(
        originalText: String,
        purpose: String,
        audience: String,
        channel: String,
        targetLanguages: List<String>
    ): List<TranslationItem> {
        val tone = when {
            purpose.contains("apolog", true) -> "warm"
            purpose.contains("warn", true) || purpose.contains("safety", true) -> "firm"
            else -> "neutral"
        }
        val sentiment = if (purpose.contains("apolog", true) || purpose.contains("warn", true)) "neutral" else "positive"

        val samples = mapOf(
            "English" to originalText,
            "isiZulu" to "Sawubona. Siyakwamukela ku-Nkqubela Izwi. $originalText Siyabonga kakhulu ngokuxhaswa kwenu.",
            "isiXhosa" to "Molo. Siyakwamukela ku-Nkqubela Izwi. $originalText Enkosi kakhulu ngenkxaso yenu.",
            "Afrikaans" to "Hallo. Welkom by Nkqubela Izwi. $originalText Baie dankie vir u ondersteuning.",
            "Sesotho" to "Dumela. Re a u amohela ho Nkqubela Izwi. $originalText Re leboha tšehetso ea hau haholo.",
            "Sepedi" to "Dumela. Re a u amogela go Nkqubela Izwi. $originalText Re leboga thekgo ya gago kudu.",
            "Setswana" to "Dumela. Re a go amogela ko Nkqubela Izwi. $originalText Re leboga tshegetso ya gago thata.",
            "Xitsonga" to "Avuxeni. $originalText Inkomu.",
            "Tshivenda" to "Ndaa / Mphephu. $originalText Ndo livhuha vhukuma.",
            "siSwati" to "Sawubona. $originalText Siyabonga.",
            "isiNdebele" to "Lotjhani. $originalText Ngiyathokoza."
        )

        return targetLanguages.map { lang ->
            TranslationItem(
                lang = lang,
                text = samples[lang] ?: "Draft in $lang: $originalText",
                tone = tone,
                reading_level = "basic",
                predicted_sentiment = sentiment
            )
        }
    }
}
