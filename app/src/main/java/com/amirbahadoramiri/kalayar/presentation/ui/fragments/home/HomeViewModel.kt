package com.amirbahadoramiri.kalayar.presentation.ui.fragments.home

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amirbahadoramiri.kalayar.domain.models.PriceItem
import com.amirbahadoramiri.kalayar.domain.models.TasnimResponse
import com.amirbahadoramiri.kalayar.tools.network.Network
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel : ViewModel() {

    val pricesLiveData = MutableLiveData<List<PriceItem>>()
    val errorLiveData = MutableLiveData<String>()

    private var fetchJob: Job? = null

    fun fetchPrices() {
        // Prices are fetched once per app session; every later visit to this
        // screen shows the cached list instantly instead of hitting the network.
        val cached = cachedPrices
        if (cached != null) {
            pricesLiveData.value = cached
            return
        }
        if (fetchJob?.isActive == true) return

        fetchJob = viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) { loadPrices() }
                cachedPrices = items
                pricesLiveData.value = items
            } catch (e: Exception) {
                val fallback = cachedPrices
                if (fallback != null) {
                    pricesLiveData.value = fallback
                } else {
                    errorLiveData.value = e.message ?: "خطای شبکه"
                }
            }
        }
    }

    private fun loadPrices(): List<PriceItem> {
        val response = Network.getNetworkInterface().latestPrices.execute()
        if (!response.isSuccessful) throw IllegalStateException("response not successful")

        val bodyString = response.body()?.use { it.string() }
            ?: throw IllegalStateException("empty response")

        var rawJson = bodyString.trim()
        if (rawJson.startsWith("\"") && rawJson.endsWith("\"")) {
            rawJson = rawJson.substring(1, rawJson.length - 1)
                .replace("\\\"", "\"")
                .replace("\\n", "")
        }

        val tasnimData = gson.fromJson(rawJson, TasnimResponse::class.java)
        val currenciesByTitle = tasnimData.currency.associateBy { it.title }

        val items = ArrayList<PriceItem>(PRICE_MAPPINGS.size)
        val addedNames = HashSet<String>(PRICE_MAPPINGS.size)

        PRICE_MAPPINGS.forEach { (key, name) ->
            // Skip duplicates, but only mark a name as used once a matching
            // currency was found, so fallback keys still get a chance.
            if (name in addedNames) return@forEach
            val currency = currenciesByTitle[key] ?: return@forEach
            val direction = if (currency.dt == "low") "-" else "+"
            items.add(
                PriceItem(
                    key,
                    name,
                    currency.p,
                    "$direction${currency.d} (${currency.dp}%)",
                    currency.dt != "low"
                )
            )
            addedNames.add(name)
        }
        return items
    }

    companion object {

        private val gson = Gson()

        @Volatile
        private var cachedPrices: List<PriceItem>? = null

        private val PRICE_MAPPINGS = linkedMapOf(
            "geram18" to "طلای ۱۸ عیار",
            "geram24" to "طلای ۲۴ عیار",
            "ons" to "انس طلا",
            "retail_sekee" to "سکه امامی",
            "retail_sekeb" to "سکه بهار آزادی",
            "retail_nim" to "نیم سکه",
            "retail_rob" to "ربع سکه",
            "retail_gerami" to "سکه گرمی",
            "price_usd_rl" to "دلار آمریکا",
            "price_dollar_rl" to "دلار آمریکا",
            "price_usd" to "دلار آمریکا",
            "price_eur_rl" to "یورو",
            "price_eur" to "یورو",
            "price_gbp" to "پوند انگلیس",
            "price_aed" to "درهم امارات",
            "price_try" to "لیر ترکیه",
            "price_cad" to "دلار کانادا",
            "price_aud" to "دلار استرالیا",
            "price_cny" to "یوان چین"
        )
    }
}
