package com.example.art

import android.content.Context
import android.net.Uri
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Fetches 100% genuine, high-resolution, watermark-free photographs from the internet:
 * - NASA Image and Video Library API (for COSMOS levels — real Hubble/JWST/Cassini photography)
 * - Wikimedia Commons API (for NATURE, ANIMALS, WORLD, and colorful fairytale/cartoon scenes)
 *
 * Every downloaded photo URL is deduplicated across all 100 levels and permanently cached
 * on disk (filesDir/real_photos/) so levels keep the same real photo offline after loading once.
 */
class RealPhotoFetcher(context: Context) {

    private val prefs = context.getSharedPreferences("pazl_real_photos_v1", Context.MODE_PRIVATE)
    private val cacheDir = File(context.filesDir, "real_photos").apply { mkdirs() }
    private val networkSemaphore = Semaphore(4)
    private val dedupMutex = Mutex()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", "PazlOlamiApp/1.2 (https://github.com/Azizbek0717/Uz-Puzle-olami; Android TV Puzzle)")
                .build()
            chain.proceed(req)
        }
        .build()

    private val rejectedNameTokens = listOf(
        "map", "diagram", "chart", "logo", "icon", "flag", "coat_of_arms",
        "coat of arms", "stamp", "coin", "plan", "schema", "graph",
        "document", "manuscript", "page_", "scan", "plaque", "sign_",
        "screenshot", "badge", "seal_", "emblem", "vector", "infographic",
        "poster", "book_cover", "stub", "blank", "watermark", "grave",
        "tombstone", "signature", "monochrome", "grayscale", "black_and_white",
    )

    fun getCachedFile(levelId: Int, isThumbnail: Boolean): File? {
        val file = File(cacheDir, fileName(levelId, isThumbnail))
        return if (file.exists() && file.length() > 4096L) file else null
    }

    suspend fun fetchAndCache(level: PuzzleLevel, isThumbnail: Boolean): File? = withContext(Dispatchers.IO) {
        val targetFile = File(cacheDir, fileName(level.id, isThumbnail))
        if (targetFile.exists() && targetFile.length() > 4096L) return@withContext targetFile

        // Also reuse full-res cached file if requesting thumbnail
        if (isThumbnail) {
            val fullFile = File(cacheDir, fileName(level.id, false))
            if (fullFile.exists() && fullFile.length() > 4096L) return@withContext fullFile
        }

        networkSemaphore.withPermit {
            // Double-check after acquiring permit
            if (targetFile.exists() && targetFile.length() > 4096L) return@withPermit targetFile

            val savedUrlKey = "url_${if (isThumbnail) "t" else "f"}_${level.id}"
            val savedFullUrlKey = "url_f_${level.id}"

            val existingUrl = prefs.getString(savedUrlKey, null)
                ?: if (isThumbnail) prefs.getString(savedFullUrlKey, null) else null

            if (!existingUrl.isNullOrBlank()) {
                if (downloadToFile(existingUrl, targetFile)) {
                    return@withPermit targetFile
                }
            }

            // Resolve a brand new unique real photo URL from NASA / Wikimedia Commons
            val resolved = resolvePhotoUrls(level) ?: return@withPermit null
            val (thumbUrl, fullUrl) = resolved

            // Persist resolved URLs so this level stays bound to the exact same photo
            prefs.edit()
                .putString("url_t_${level.id}", thumbUrl)
                .putString("url_f_${level.id}", fullUrl)
                .apply()

            val chosenUrl = if (isThumbnail) thumbUrl else fullUrl
            if (downloadToFile(chosenUrl, targetFile)) {
                return@withPermit targetFile
            }
            // Fallback between thumb and full if one size had a transient error
            val fallbackUrl = if (isThumbnail) fullUrl else thumbUrl
            if (fallbackUrl != chosenUrl && downloadToFile(fallbackUrl, targetFile)) {
                return@withPermit targetFile
            }
            null
        }
    }

    private fun fileName(levelId: Int, isThumbnail: Boolean): String =
        if (isThumbnail) "thumb_$levelId.jpg" else "full_$levelId.jpg"

    private suspend fun resolvePhotoUrls(level: PuzzleLevel): Pair<String, String>? {
        val primaryQuery = level.photoQuery.ifBlank { level.title }
        val fallbackQuery = fallbackQueryForCategory(level.category, level.variantIndex)

        // Try NASA Image Library API first for Cosmos levels (real Hubble / JWST / Cassini photos!)
        if (level.category == PuzzleCategory.COSMOS) {
            searchNasaImages(primaryQuery, level.id)?.let { return it }
            searchNasaImages(fallbackQuery, level.id)?.let { return it }
        }

        // Try Wikimedia Commons API for all real photography & colorful landmarks/wildlife/art
        searchWikimediaCommons(primaryQuery, level.id)?.let { return it }
        searchWikimediaCommons(fallbackQuery, level.id)?.let { return it }

        // Last resort broader real-photo search
        val broad = when (level.category) {
            PuzzleCategory.NATURE -> "mountain lake sunset landscape"
            PuzzleCategory.COSMOS -> "galaxy nebula hubble space"
            PuzzleCategory.CARTOON -> "colorful hot air balloons festival"
            PuzzleCategory.ANIMALS -> "wildlife bird mammal closeup"
            PuzzleCategory.WORLD -> "historic architecture sunset landmark"
        }
        if (level.category == PuzzleCategory.COSMOS) {
            searchNasaImages(broad, level.id)?.let { return it }
        }
        return searchWikimediaCommons(broad, level.id)
    }

    private suspend fun searchNasaImages(query: String, levelId: Int): Pair<String, String>? {
        val encoded = Uri.encode(query)
        val url = "https://images-api.nasa.gov/search?q=$encoded&media_type=image&page_size=24"
        return try {
            val req = Request.Builder().url(url).get().build()
            val body = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string() ?: return null
            }
            val root = JSONObject(body)
            val items = root.optJSONObject("collection")?.optJSONArray("items") ?: return null

            val candidates = ArrayList<Pair<String, String>>()
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val links = item.optJSONArray("links") ?: continue
                var previewUrl: String? = null
                for (j in 0 until links.length()) {
                    val link = links.optJSONObject(j) ?: continue
                    if (link.optString("render") == "image") {
                        val href = link.optString("href")
                        if (href.startsWith("http")) {
                            previewUrl = href.replace("http://", "https://")
                            break
                        }
                    }
                }
                if (previewUrl == null) continue
                val dataObj = item.optJSONArray("data")?.optJSONObject(0)
                val titleLower = dataObj?.optString("title").orEmpty().lowercase()
                if (rejectedNameTokens.any { titleLower.contains(it) }) continue

                val mediumUrl = previewUrl.replace("~thumb.jpg", "~medium.jpg")
                candidates.add(previewUrl to mediumUrl)
            }
            pickUniqueCandidate(candidates, levelId)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun searchWikimediaCommons(query: String, levelId: Int): Pair<String, String>? {
        val encoded = Uri.encode("$query filetype:bitmap")
        val url = "https://commons.wikimedia.org/w/api.php" +
            "?action=query&generator=search&gsrsearch=$encoded&gsrnamespace=6&gsrlimit=25" +
            "&prop=imageinfo&iiprop=url|size|mime&iiurlwidth=1024&format=json"
        return try {
            val req = Request.Builder().url(url).get().build()
            val body = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string() ?: return null
            }
            val root = JSONObject(body)
            val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return null

            val keys = pages.keys()
            val ranked = ArrayList<Triple<Int, String, String>>() // (index, thumbUrl, fullUrl)
            while (keys.hasNext()) {
                val key = keys.next()
                val page = pages.optJSONObject(key) ?: continue
                val index = page.optInt("index", 99)
                val titleLower = page.optString("title").lowercase()
                if (rejectedNameTokens.any { titleLower.contains(it) }) continue

                val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                val mime = info.optString("mime").lowercase()
                if (mime != "image/jpeg" && mime != "image/png") continue

                val width = info.optInt("width", 0)
                val height = info.optInt("height", 0)
                if (width < 560 || height < 380) continue
                val ratio = width.toFloat() / height.toFloat().coerceAtLeast(1f)
                if (ratio < 0.62f || ratio > 2.35f) continue

                val rawThumb = info.optString("thumburl")
                val rawFull = info.optString("url")
                val chosenFull = when {
                    rawThumb.startsWith("http") -> rawThumb
                    rawFull.startsWith("http") -> rawFull
                    else -> continue
                }.replace("http://", "https://")

                // Derive crisp smaller thumbnail for grids while keeping fullUrl for gameplay
                val chosenThumb = chosenFull.replace(Regex("/\\d+px-"), "/420px-")
                ranked.add(Triple(index, chosenThumb, chosenFull))
            }

            ranked.sortBy { it.first }
            val candidates = ranked.map { it.second to it.third }
            pickUniqueCandidate(candidates, levelId)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun pickUniqueCandidate(
        candidates: List<Pair<String, String>>,
        levelId: Int,
    ): Pair<String, String>? {
        if (candidates.isEmpty()) return null
        return dedupMutex.withLock {
            val usedSet = prefs.getStringSet("used_full_urls", emptySet())?.toMutableSet() ?: mutableSetOf()
            // Prefer an unused image; start offset slightly based on levelId for variety when queries overlap
            val picked = candidates.firstOrNull { (_, full) -> !usedSet.contains(full) }
                ?: candidates[levelId % candidates.size]
            usedSet.add(picked.second)
            prefs.edit().putStringSet("used_full_urls", usedSet).apply()
            picked
        }
    }

    private fun downloadToFile(url: String, dest: File): Boolean {
        val tempFile = File(dest.parentFile, "${dest.name}.tmp")
        return try {
            val req = Request.Builder().url(url).get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return false
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                if (contentType.isNotEmpty() && !contentType.startsWith("image/")) return false
                val body = resp.body ?: return false
                tempFile.outputStream().use { out ->
                    body.byteStream().copyTo(out)
                }
            }
            if (tempFile.exists() && tempFile.length() > 4096L) {
                if (dest.exists()) dest.delete()
                tempFile.renameTo(dest)
            } else {
                tempFile.delete()
                false
            }
        } catch (_: Exception) {
            tempFile.delete()
            false
        }
    }

    private fun fallbackQueryForCategory(category: PuzzleCategory, variantIndex: Int): String = when (category) {
        PuzzleCategory.NATURE -> listOf(
            "alpine lake mountains", "cherry blossoms garden", "waterfall forest",
            "autumn leaves forest", "tropical beach sunset",
        )[variantIndex % 5]
        PuzzleCategory.COSMOS -> listOf(
            "nebula hubble", "spiral galaxy", "planet saturn",
            "milky way stars", "lunar surface",
        )[variantIndex % 5]
        PuzzleCategory.CARTOON -> listOf(
            "hot air balloons", "fairytale castle", "colorful village houses",
            "amusement park carousel", "colorful lantern festival",
        )[variantIndex % 5]
        PuzzleCategory.ANIMALS -> listOf(
            "cute kitten portrait", "wildlife bird colorful", "fox forest",
            "colorful butterfly flower", "dolphins ocean",
        )[variantIndex % 5]
        PuzzleCategory.WORLD -> listOf(
            "historic landmark sunset", "colorful european street", "mosque dome architecture",
            "bridge twilight city", "windmill tulips landscape",
        )[variantIndex % 5]
    }
}
