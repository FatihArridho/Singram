package top.nkbe.singram.llm

import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import top.nkbe.singram.config.ConfigItem
import top.nkbe.singram.llm.net.GeminiNativeClient
import top.nkbe.singram.llm.preset.PresetRegistry
import top.nkbe.singram.llm.utils.UrlNormalizer
import top.nkbe.singram.translate.Translator
import top.nkbe.singram.config.SinConfig

object LlmConfig {

    @JvmStatic
    fun isGeminiNative(preset: Int): Boolean {
        return preset == PresetRegistry.GOOGLE_AGENT_PLATFORM || preset == PresetRegistry.GOOGLE_AI_STUDIO
    }

    @JvmStatic
    fun getDefaultModelName(preset: Int): String {
        if (isGeminiNative(preset)) {
            return GeminiNativeClient.MODELS[0]
        }
        return getString(PresetRegistry.getDefaultModelResId(preset))
    }

    @JvmStatic
    fun getSavedModelName(preset: Int): String {
        val value = when (preset) {
            PresetRegistry.OPENAI -> SinConfig.llmProviderOpenAIModel.String()
            PresetRegistry.GOOGLE_AI_STUDIO -> SinConfig.llmProviderGeminiModel.String()
            PresetRegistry.GROQ -> SinConfig.llmProviderGroqModel.String()
            PresetRegistry.DEEPSEEK -> SinConfig.llmProviderDeepSeekModel.String()
            PresetRegistry.XAI -> SinConfig.llmProviderXAIModel.String()
            PresetRegistry.CEREBRAS -> SinConfig.llmProviderCerebrasModel.String()
            PresetRegistry.OLLAMA_CLOUD -> SinConfig.llmProviderOllamaCloudModel.String()
            PresetRegistry.OPENROUTER -> SinConfig.llmProviderOpenRouterModel.String()
            PresetRegistry.VERCEL_AI_GATEWAY -> SinConfig.llmProviderVercelAIGatewayModel.String()
            PresetRegistry.GOOGLE_AGENT_PLATFORM -> SinConfig.llmProviderVertexModel.String()
            else -> SinConfig.llmModelName.String()
        }
        return value?.trim() ?: ""
    }

    @JvmStatic
    fun setSavedModelName(preset: Int, model: String?) {
        val value = model?.trim() ?: ""
        when (preset) {
            PresetRegistry.OPENAI -> SinConfig.llmProviderOpenAIModel.setConfigString(value)
            PresetRegistry.GOOGLE_AI_STUDIO -> SinConfig.llmProviderGeminiModel.setConfigString(value)
            PresetRegistry.GROQ -> SinConfig.llmProviderGroqModel.setConfigString(value)
            PresetRegistry.DEEPSEEK -> SinConfig.llmProviderDeepSeekModel.setConfigString(value)
            PresetRegistry.XAI -> SinConfig.llmProviderXAIModel.setConfigString(value)
            PresetRegistry.CEREBRAS -> SinConfig.llmProviderCerebrasModel.setConfigString(value)
            PresetRegistry.OLLAMA_CLOUD -> SinConfig.llmProviderOllamaCloudModel.setConfigString(value)
            PresetRegistry.OPENROUTER -> SinConfig.llmProviderOpenRouterModel.setConfigString(value)
            PresetRegistry.VERCEL_AI_GATEWAY -> SinConfig.llmProviderVercelAIGatewayModel.setConfigString(value)
            PresetRegistry.GOOGLE_AGENT_PLATFORM -> SinConfig.llmProviderVertexModel.setConfigString(value)
            else -> SinConfig.llmModelName.setConfigString(value)
        }
    }

    @JvmStatic
    fun getEffectiveModelName(preset: Int): String {
        val saved = getSavedModelName(preset)
        return saved.ifBlank {
            getDefaultModelName(preset)
        }
    }

    @JvmStatic
    fun getEffectiveBaseUrl(preset: Int): String {
        return if (preset == PresetRegistry.CUSTOM) {
            val userUrl = SinConfig.llmApiUrl.String().trim()
            userUrl.ifEmpty {
                getString(R.string.LlmApiUrlDefault)
            }
        } else {
            PresetRegistry.getPresetBaseUrl(preset).orEmpty()
        }
    }

    @JvmStatic
    fun setSavedCustomBaseUrl(baseUrl: String?) {
        val value = UrlNormalizer.normalizeBaseUrl(baseUrl)
        SinConfig.llmApiUrl.setConfigString(value)
    }

    @JvmStatic
    fun getApiKeyConfigItem(preset: Int): ConfigItem {
        return when (preset) {
            PresetRegistry.OPENAI -> SinConfig.llmProviderOpenAIKey
            PresetRegistry.GOOGLE_AI_STUDIO -> SinConfig.llmProviderGeminiKey
            PresetRegistry.GROQ -> SinConfig.llmProviderGroqKey
            PresetRegistry.DEEPSEEK -> SinConfig.llmProviderDeepSeekKey
            PresetRegistry.XAI -> SinConfig.llmProviderXAIKey
            PresetRegistry.CEREBRAS -> SinConfig.llmProviderCerebrasKey
            PresetRegistry.OLLAMA_CLOUD -> SinConfig.llmProviderOllamaCloudKey
            PresetRegistry.OPENROUTER -> SinConfig.llmProviderOpenRouterKey
            PresetRegistry.VERCEL_AI_GATEWAY -> SinConfig.llmProviderVercelAIGatewayKey
            PresetRegistry.GOOGLE_AGENT_PLATFORM -> SinConfig.llmProviderVertexKey
            else -> SinConfig.llmApiKey
        }
    }

    @JvmStatic
    fun getFirstApiKey(preset: Int): String? {
        val raw = getApiKeyConfigItem(preset).String()?.trim()
        if (raw.isNullOrBlank()) {
            return null
        }
        return raw.split(",")
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
    }

    @JvmStatic
    fun isLLMTranslatorAvailable(): Boolean {
        val llmProvider = SinConfig.llmProviderPreset.Int()
        val keyConfig = when (llmProvider) {
            PresetRegistry.OPENAI -> SinConfig.llmProviderOpenAIKey
            PresetRegistry.GOOGLE_AI_STUDIO -> SinConfig.llmProviderGeminiKey
            PresetRegistry.GROQ -> SinConfig.llmProviderGroqKey
            PresetRegistry.DEEPSEEK -> SinConfig.llmProviderDeepSeekKey
            PresetRegistry.XAI -> SinConfig.llmProviderXAIKey
            PresetRegistry.CEREBRAS -> SinConfig.llmProviderCerebrasKey
            PresetRegistry.OLLAMA_CLOUD -> SinConfig.llmProviderOllamaCloudKey
            PresetRegistry.OPENROUTER -> SinConfig.llmProviderOpenRouterKey
            PresetRegistry.VERCEL_AI_GATEWAY -> SinConfig.llmProviderVercelAIGatewayKey
            PresetRegistry.GOOGLE_AGENT_PLATFORM -> SinConfig.llmProviderVertexKey
            else -> SinConfig.llmApiKey
        }
        return keyConfig.String().isNotEmpty()
    }

    @JvmStatic
    fun llmIsDefaultProvider(): Boolean {
        return SinConfig.translationProvider.Int() == Translator.providerLLMTranslator
    }
}
