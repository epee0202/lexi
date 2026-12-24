package com.epee0202.lexi.data.assets

import android.content.Context
import com.epee0202.lexi.data.model.GrammarUnit
import com.epee0202.lexi.data.model.Part5Question
import com.epee0202.lexi.data.model.VocabCard
import kotlinx.serialization.json.Json

class AssetContentLoader(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun loadGrammarUnits(): List<GrammarUnit> {
        val raw = readAssetText(GRAMMAR_ASSET_PATH)
        return json.decodeFromString<List<GrammarUnit>>(raw).sortedBy { it.order }
    }

    fun loadVocabCards(): List<VocabCard> {
        val raw = readAssetText(VOCAB_ASSET_PATH)
        return json.decodeFromString(raw)
    }

    fun loadPart5Questions(): List<Part5Question> {
        val raw = readAssetText(PART5_ASSET_PATH)
        return json.decodeFromString(raw)
    }

    private fun readAssetText(path: String): String {
        return context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    companion object {
        const val GRAMMAR_ASSET_PATH = "content/grammar_units.json"
        const val VOCAB_ASSET_PATH = "content/vocabulary_cards.json"
        const val PART5_ASSET_PATH = "content/part5_questions.json"
    }
}
