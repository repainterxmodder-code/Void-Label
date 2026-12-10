package com.example.model

import androidx.annotation.DrawableRes
import com.example.R
import java.util.Locale

data class ResolvedGalleryItem(
    val imageUrl: String? = null,
    @DrawableRes val drawableRes: Int? = null,
    val caption: String = ""
)

data class ResolvedProductMedia(
    val galleryItems: List<ResolvedGalleryItem>,
    val primaryPhotographedColor: String,
    val matchesSelectedColor: Boolean,
    val hasVerifiedImage: Boolean
)

data class ProductSizeGuide(
    val fitType: String,
    val category: String,
    val measurementHeaders: List<String>,
    val rows: List<SizeMeasurementRow>,
    val specSourceLabel: String,
    val fitGuidanceNote: String,
    val howToMeasureNote: String,
    val isSupplierSpecAvailable: Boolean
)

enum class QikinkSizePreset(
    val label: String,
    val fitType: String,
    val fitNote: String,
    val sourceLabel: String,
    val rows: List<SizeMeasurementRow>
) {
    REGULAR_TEE(
        label = "Qikink Regular T-shirt",
        fitType = "Regular Fit",
        fitNote = "Classic Indian round-neck cut. Take your true size for a clean shoulder line, or size up one for a looser drape.",
        sourceLabel = "Source: Qikink Official Unisex T-shirt Spec (±0.5\" tolerance)",
        rows = listOf(
            SizeMeasurementRow(size = "XS", chestIn = "36\"", shoulderIn = "16\"", lengthIn = "25\""),
            SizeMeasurementRow(size = "S", chestIn = "38\"", shoulderIn = "17\"", lengthIn = "26\"", sleeveIn = "7.5\""),
            SizeMeasurementRow(size = "M", chestIn = "40\"", shoulderIn = "18\"", lengthIn = "26.5\"", sleeveIn = "8\""),
            SizeMeasurementRow(size = "L", chestIn = "42\"", shoulderIn = "19\"", lengthIn = "27\"", sleeveIn = "8.5\""),
            SizeMeasurementRow(size = "XL", chestIn = "44\"", shoulderIn = "20\"", lengthIn = "27.5\"", sleeveIn = "9\""),
            SizeMeasurementRow(size = "XXL", chestIn = "46\"", shoulderIn = "21\"", lengthIn = "28\"", sleeveIn = "9.5\""),
            SizeMeasurementRow(size = "3XL", chestIn = "48\"", lengthIn = "28.5\"", sleeveIn = "10\"")
        )
    ),
    OVERSIZED_TEE(
        label = "Qikink Oversized T-shirt",
        fitType = "Oversized Fit",
        fitNote = "Dropped-shoulder boxy streetwear cut with generous chest width and elongated half-sleeves. Take your true size for the intended oversized silhouette.",
        sourceLabel = "Source: Qikink Official Unisex Oversized T-shirt Spec (±0.5\" tolerance)",
        rows = listOf(
            SizeMeasurementRow(size = "XS", chestIn = "40\"", shoulderIn = "18\"", lengthIn = "27\""),
            SizeMeasurementRow(size = "S", chestIn = "42\"", shoulderIn = "19\"", lengthIn = "28\""),
            SizeMeasurementRow(size = "M", chestIn = "44\"", shoulderIn = "20\"", lengthIn = "29\""),
            SizeMeasurementRow(size = "L", chestIn = "46\"", shoulderIn = "21\"", lengthIn = "30\""),
            SizeMeasurementRow(size = "XL", chestIn = "48\"", shoulderIn = "22\"", lengthIn = "31\""),
            SizeMeasurementRow(size = "XXL", chestIn = "50\"", shoulderIn = "23\"", lengthIn = "32\"")
        )
    ),
    OVERSIZED_HOODIE(
        label = "Qikink Oversized Hoodie",
        fitType = "Oversized Fit",
        fitNote = "Heavyweight drop-shoulder hoodie cut for a roomy torso and structured hood drape. Shoulder width is integrated into the drop-shoulder pattern.",
        sourceLabel = "Source: Qikink Official Oversized Hoodie Spec (±0.5\" tolerance)",
        rows = listOf(
            SizeMeasurementRow(size = "S", chestIn = "40\"", lengthIn = "27\""),
            SizeMeasurementRow(size = "M", chestIn = "42\"", lengthIn = "28\""),
            SizeMeasurementRow(size = "L", chestIn = "44\"", lengthIn = "29\""),
            SizeMeasurementRow(size = "XL", chestIn = "46\"", lengthIn = "30\""),
            SizeMeasurementRow(size = "XXL", chestIn = "48\"", lengthIn = "31\""),
            SizeMeasurementRow(size = "3XL", chestIn = "50\"", lengthIn = "32\"")
        )
    ),
    UNISEX_SWEATSHIRT(
        label = "Qikink Unisex Sweatshirt",
        fitType = "Relaxed Fit",
        fitNote = "Structured crewneck fleece sweatshirt with ribbed cuffs and hem. True to size for a relaxed everyday silhouette; size up for a boxier layer.",
        sourceLabel = "Source: Qikink Official Unisex Sweatshirt Spec (±0.5\" tolerance)",
        rows = listOf(
            SizeMeasurementRow(size = "XS", chestIn = "38\"", lengthIn = "25\""),
            SizeMeasurementRow(size = "S", chestIn = "40\"", lengthIn = "26\""),
            SizeMeasurementRow(size = "M", chestIn = "42\"", lengthIn = "27\""),
            SizeMeasurementRow(size = "L", chestIn = "44\"", lengthIn = "28\""),
            SizeMeasurementRow(size = "XL", chestIn = "46\"", lengthIn = "29\""),
            SizeMeasurementRow(size = "XXL", chestIn = "48\"", lengthIn = "30\""),
            SizeMeasurementRow(size = "3XL", chestIn = "50\"", lengthIn = "31\"")
        )
    ),
    JOGGERS_PANTS(
        label = "Qikink Unisex Joggers / Bottoms",
        fitType = "Relaxed Fit",
        fitNote = "Sized by relaxed garment waist and full outseam length. Drawcord waistband accommodates subtle waist adjustment.",
        sourceLabel = "Source: Qikink Official Unisex Joggers Spec (±0.5\" tolerance)",
        rows = listOf(
            SizeMeasurementRow(size = "S", waistIn = "30\"", outseamIn = "38\""),
            SizeMeasurementRow(size = "M", waistIn = "32\"", outseamIn = "38\""),
            SizeMeasurementRow(size = "L", waistIn = "34\"", outseamIn = "40\""),
            SizeMeasurementRow(size = "XL", waistIn = "36\"", outseamIn = "41\""),
            SizeMeasurementRow(size = "XXL", waistIn = "38\"", outseamIn = "42\"")
        )
    ),
    VARSITY_JACKET(
        label = "Qikink Varsity Outerwear Jacket",
        fitType = "Relaxed Layering Fit",
        fitNote = "Cut with room across the chest and sleeves for layering over tees or midweight sweatshirts.",
        sourceLabel = "Source: Qikink Official Varsity Jacket Spec (±0.5\" tolerance)",
        rows = listOf(
            SizeMeasurementRow(size = "XS", chestIn = "38\"", shoulderIn = "17\"", lengthIn = "25\"", sleeveIn = "21.5\""),
            SizeMeasurementRow(size = "S", chestIn = "40\"", shoulderIn = "18\"", lengthIn = "26\"", sleeveIn = "22.5\""),
            SizeMeasurementRow(size = "M", chestIn = "42\"", shoulderIn = "19\"", lengthIn = "27\"", sleeveIn = "23.5\""),
            SizeMeasurementRow(size = "L", chestIn = "44\"", shoulderIn = "20\"", lengthIn = "28\"", sleeveIn = "24.5\""),
            SizeMeasurementRow(size = "XL", chestIn = "46\"", shoulderIn = "21\"", lengthIn = "29\"", sleeveIn = "25.5\""),
            SizeMeasurementRow(size = "XXL", chestIn = "48\"", shoulderIn = "22\"", lengthIn = "30\"", sleeveIn = "26.5\""),
            SizeMeasurementRow(size = "3XL", chestIn = "50\"", shoulderIn = "23\"", lengthIn = "31\"", sleeveIn = "27.5\"")
        )
    )
}

object ProductCatalogResolver {
    // Legacy duplicated template URLs that previously reused the same stock images across unrelated SKUs
    private val LEGACY_DUPLICATED_URLS = setOf(
        "https://lh3.googleusercontent.com/aida/ALJJyrCASipl3ixyuD98bUbIKNUF_hxIEfpD1JtNtTYum10pYZ0arSAATJo1gM3yYymlTchwaEZpU_-JswDf8jkYr98S8vWwAVoZwyR0y4zIiHUnevpMBY5YQbVXXPtplYuIWUi1Am7TldhAucE4-9gVWaJbKK2gBs5Gu61LIhaldHUBKaZ8xK9wvY8kqfiTxKHzQ5JQnyeZxDcOZUWQNuvukR7FvDpsCNM8bRtZHlmj-pLoWMaiHZV_is37akw",
        "https://lh3.googleusercontent.com/aida/ALJJyrAB0IqG1Q0WjnJXIiOZ9VOxmFNAUqZlu39pzs2ypy8nvlnIFAXpP7TshllEdiEwP1fVHXV0wuyWZTSpDoyC6JI3o-6mKWO3zzl1os44Y4RZt0gdZytbFhfVkoni7QwvdBd0L0eq__lBGi49MNflNMMVjzIHyWc57VW1gePu_TNNnNltI3Gt54pcdZvwmYkTmgTTibHIh1o61iSVV1stJVOtv7oKfL8DGEWCKwFBxDTO3xzY4XBt01pF6qb7RUXM"
    )

    private val LEGACY_GENERIC_KEYS = setOf("tee", "hoodie", "sweatshirt", "trouser", "overshirt")

    /**
     * Resolves an exact category-matched drawable resource ONLY when the asset key matches
     * the garment category/product. Never returns an unrelated hero banner or wrong garment.
     */
    @DrawableRes
    fun matchedDrawableForKey(key: String, category: String = "", productId: String = ""): Int? {
        val normKey = key.trim().lowercase(Locale.US)
        val normCat = category.trim().lowercase(Locale.US)
        val normId = productId.trim().lowercase(Locale.US)

        // Exact product-specific studio asset keys
        return when (normKey) {
            "hoodie_obsidian" -> R.drawable.img_hoodie_obsidian_1796746515576
            "graphic_tee_obsidian" -> R.drawable.img_graphic_tee_obsidian_front_1796749933336
            "oversized_tee_stone" -> R.drawable.img_oversized_tee_stone_1796746517251
            "basic_tee_ivory" -> R.drawable.img_basic_tee_ivory_1796746515669
            "sweatshirt_charcoal" -> R.drawable.img_void_sweatshirt_charcoal_1796744167405
            "trouser_obsidian" -> R.drawable.img_trouser_obsidian_1796657968055
            "overshirt_stone" -> R.drawable.img_overshirt_stone_1796657968746
            "sweater_charcoal" -> R.drawable.img_sweater_charcoal_1796746517202
            // Legacy key upgrade strictly guarded by seeded productId so custom SKUs never show a wrong garment photo
            "hoodie" -> if (normId == "unseen-heavy-hoodie") R.drawable.img_hoodie_obsidian_1796746515576 else null
            "tee" -> when (normId) {
                "monolith-graphic-tee" -> R.drawable.img_graphic_tee_obsidian_front_1796749933336
                "void-oversized-drop-tee" -> R.drawable.img_oversized_tee_stone_1796746517251
                "core-heavy-basic-tee" -> R.drawable.img_basic_tee_ivory_1796746515669
                else -> null
            }
            "sweatshirt" -> when (normId) {
                "core-heavy-basic-tee" -> R.drawable.img_basic_tee_ivory_1796746515669
                "ribbed-merino-knit" -> R.drawable.img_sweater_charcoal_1796746517202
                "charcoal-atelier-crewneck" -> R.drawable.img_void_sweatshirt_charcoal_1796744167405
                else -> null
            }
            "trouser", "pants" -> if (normId == "pleated-wide-trouser") R.drawable.img_trouser_obsidian_1796657968055 else null
            "overshirt", "jacket" -> if (normId == "brushed-wool-overshirt") R.drawable.img_overshirt_stone_1796657968746 else null
            "sweater" -> if (normId == "ribbed-merino-knit") R.drawable.img_sweater_charcoal_1796746517202 else null
            else -> null
        }
    }

    /**
     * Resolves verified studio gallery views (front, back, fabric/tailoring detail) for a garment
     * strictly matching its product/category and primary photographed colourway.
     */
    fun matchedGalleryForKey(
        key: String,
        category: String = "",
        productId: String = "",
        colorLabel: String = ""
    ): List<ResolvedGalleryItem> {
        val normKey = key.trim().lowercase(Locale.US)
        val normId = productId.trim().lowercase(Locale.US)
        val colorPrefix = colorLabel.ifBlank { "STUDIO" }.uppercase(Locale.US)

        return when {
            normKey == "hoodie_obsidian" || (normKey == "hoodie" && normId == "unseen-heavy-hoodie") -> listOf(
                ResolvedGalleryItem(
                    drawableRes = R.drawable.img_hoodie_obsidian_1796746515576,
                    caption = "$colorPrefix · FRONT VIEW"
                ),
                ResolvedGalleryItem(
                    drawableRes = R.drawable.img_hoodie_obsidian_back_1796749930742,
                    caption = "$colorPrefix · BACK VIEW"
                ),
                ResolvedGalleryItem(
                    drawableRes = R.drawable.img_hoodie_obsidian_detail_1796749932701,
                    caption = "$colorPrefix · 520 GSM FABRIC DETAIL"
                )
            )
            normKey == "graphic_tee_obsidian" || (normKey == "tee" && normId == "monolith-graphic-tee") -> listOf(
                ResolvedGalleryItem(
                    drawableRes = R.drawable.img_graphic_tee_obsidian_front_1796749933336,
                    caption = "$colorPrefix · FRONT VIEW"
                ),
                ResolvedGalleryItem(
                    drawableRes = R.drawable.img_graphic_tee_obsidian_1796746517149,
                    caption = "$colorPrefix · BACK PRINT DETAIL"
                )
            )
            normKey == "trouser_obsidian" || ((normKey == "trouser" || normKey == "pants") && normId == "pleated-wide-trouser") -> listOf(
                ResolvedGalleryItem(
                    drawableRes = R.drawable.img_trouser_obsidian_1796657968055,
                    caption = "$colorPrefix · FULL LENGTH VIEW"
                ),
                ResolvedGalleryItem(
                    drawableRes = R.drawable.img_trouser_obsidian_detail_1796749933445,
                    caption = "$colorPrefix · PLEAT & DRAPE DETAIL"
                )
            )
            else -> {
                val single = matchedDrawableForKey(key = key, category = category, productId = productId)
                if (single != null) {
                    listOf(
                        ResolvedGalleryItem(
                            drawableRes = single,
                            caption = "$colorPrefix · STUDIO VIEW"
                        )
                    )
                } else {
                    emptyList()
                }
            }
        }
    }

    fun effectiveFallbackKey(product: Product): String {
        val current = product.fallbackKey.trim()
        if (current.equals("none", ignoreCase = true) || current.isBlank()) {
            return when (product.id) {
                "unseen-heavy-hoodie" -> "hoodie_obsidian"
                "monolith-graphic-tee" -> "graphic_tee_obsidian"
                "void-oversized-drop-tee" -> "oversized_tee_stone"
                "core-heavy-basic-tee" -> "basic_tee_ivory"
                "charcoal-atelier-crewneck" -> "sweatshirt_charcoal"
                "pleated-wide-trouser" -> "trouser_obsidian"
                "brushed-wool-overshirt" -> "overshirt_stone"
                "ribbed-merino-knit" -> "sweater_charcoal"
                else -> current.ifBlank { "none" }
            }
        }
        if (current.lowercase(Locale.US) in LEGACY_GENERIC_KEYS) {
            return when (product.id) {
                "unseen-heavy-hoodie" -> "hoodie_obsidian"
                "monolith-graphic-tee" -> "graphic_tee_obsidian"
                "void-oversized-drop-tee" -> "oversized_tee_stone"
                "core-heavy-basic-tee" -> "basic_tee_ivory"
                "charcoal-atelier-crewneck" -> "sweatshirt_charcoal"
                "pleated-wide-trouser" -> "trouser_obsidian"
                "brushed-wool-overshirt" -> "overshirt_stone"
                "ribbed-merino-knit" -> "sweater_charcoal"
                else -> current
            }
        }
        return current
    }

    fun primaryStudioColor(product: Product): String {
        return when (product.id) {
            "unseen-heavy-hoodie" -> "Obsidian"
            "monolith-graphic-tee" -> "Obsidian"
            "void-oversized-drop-tee" -> "Stone"
            "core-heavy-basic-tee" -> "Ivory"
            "charcoal-atelier-crewneck" -> "Charcoal"
            "pleated-wide-trouser" -> "Obsidian"
            "brushed-wool-overshirt" -> "Stone"
            "ribbed-merino-knit" -> "Charcoal"
            else -> product.colors.firstOrNull() ?: ""
        }
    }

    fun orderedColorsForProduct(product: Product): List<String> {
        val raw = product.colors.ifEmpty { return emptyList() }
        val primary = primaryStudioColor(product)
        if (primary.isBlank() || !raw.any { it.equals(primary, ignoreCase = true) }) return raw
        val matched = raw.first { it.equals(primary, ignoreCase = true) }
        return listOf(matched) + raw.filterNot { it.equals(primary, ignoreCase = true) }
    }

    fun resolveMedia(
        product: Product,
        selectedColor: String = orderedColorsForProduct(product).firstOrNull().orEmpty(),
        allowReferenceFallbackForAlternateColor: Boolean = false
    ): ResolvedProductMedia {
        val cleanCustomUrls = product.imageUrls
            .map { it.trim() }
            .filter { it.isNotBlank() && it !in LEGACY_DUPLICATED_URLS }

        val effectiveKey = effectiveFallbackKey(product)
        val matchedDrawable = matchedDrawableForKey(
            key = effectiveKey,
            category = product.category,
            productId = product.id
        )
        val primaryColor = primaryStudioColor(product)
        val matchedGallery = matchedGalleryForKey(
            key = effectiveKey,
            category = product.category,
            productId = product.id,
            colorLabel = primaryColor
        )

        // Check if admin provided dedicated image(s) for the selected colour
        val colorSpecificUrls = product.colorImages.entries
            .firstOrNull { it.key.equals(selectedColor, ignoreCase = true) }
            ?.value
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() && it !in LEGACY_DUPLICATED_URLS }
            .orEmpty()

        if (colorSpecificUrls.isNotEmpty()) {
            val items = colorSpecificUrls.mapIndexed { idx, url ->
                ResolvedGalleryItem(
                    imageUrl = url,
                    caption = "${selectedColor.uppercase(Locale.US)} · VIEW 0${idx + 1}"
                )
            }
            return ResolvedProductMedia(
                galleryItems = items,
                primaryPhotographedColor = selectedColor,
                matchesSelectedColor = true,
                hasVerifiedImage = true
            )
        }

        val isPrimaryColorSelected = selectedColor.isBlank() ||
            primaryColor.isBlank() ||
            selectedColor.equals(primaryColor, ignoreCase = true)

        if (!isPrimaryColorSelected && !allowReferenceFallbackForAlternateColor) {
            return ResolvedProductMedia(
                galleryItems = emptyList(),
                primaryPhotographedColor = primaryColor,
                matchesSelectedColor = false,
                hasVerifiedImage = false
            )
        }

        val items = mutableListOf<ResolvedGalleryItem>()
        cleanCustomUrls.forEachIndexed { idx, url ->
            items.add(
                ResolvedGalleryItem(
                    imageUrl = url,
                    drawableRes = matchedDrawable,
                    caption = "${primaryColor.ifBlank { "STUDIO" }.uppercase(Locale.US)} · VIEW 0${idx + 1}"
                )
            )
        }
        if (items.isEmpty() && matchedGallery.isNotEmpty()) {
            items.addAll(matchedGallery)
        }

        return ResolvedProductMedia(
            galleryItems = items,
            primaryPhotographedColor = primaryColor,
            matchesSelectedColor = isPrimaryColorSelected,
            hasVerifiedImage = items.isNotEmpty()
        )
    }

    fun resolveFitType(product: Product): String {
        if (product.fitType.isNotBlank()) return product.fitType.trim()
        val cat = product.category.lowercase(Locale.US)
        val name = product.name.lowercase(Locale.US)
        return when {
            cat.contains("oversized") || name.contains("oversized") -> "Oversized Fit"
            cat.contains("hoodie") -> "Oversized Fit"
            cat.contains("basic") -> "Regular Fit"
            cat.contains("graphic") || cat.contains("sweatshirt") -> "Relaxed Fit"
            cat.contains("pant") || cat.contains("trouser") -> if (name.contains("pleated") || name.contains("wide")) "Tailored Wide Fit" else "Relaxed Fit"
            cat.contains("jogger") -> "Relaxed Fit"
            cat.contains("sweater") || cat.contains("knit") -> "Boxy Cropped Fit"
            cat.contains("jacket") || cat.contains("overshirt") -> "Relaxed Layering Fit"
            else -> "Regular Fit"
        }
    }

    fun resolveSizeGuide(product: Product): ProductSizeGuide {
        val fitType = resolveFitType(product)
        val cat = product.category.trim().ifBlank { "Apparel" }
        val normCat = cat.lowercase(Locale.US)
        val normName = product.name.lowercase(Locale.US)

        val headers: List<String> = when {
            normCat.contains("pant") || normCat.contains("jogger") || normCat.contains("trouser") ->
                listOf("SIZE", "WAIST", "OUTSEAM")
            normCat.contains("hoodie") || normCat.contains("sweatshirt") ->
                listOf("SIZE", "CHEST", "LENGTH")
            normCat.contains("oversized") || normCat.contains("graphic") ->
                listOf("SIZE", "CHEST", "SHOULDER", "LENGTH")
            else ->
                listOf("SIZE", "CHEST", "SHOULDER", "LENGTH", "SLEEVE")
        }

        // Priority 1: Use explicit supplier/admin measurements saved on the product
        val productSizes = product.sizes.map { it.trim() }.filter { it.isNotEmpty() }
        if (product.sizeMeasurements.isNotEmpty()) {
            val filteredRows = if (productSizes.isNotEmpty()) {
                val filtered = product.sizeMeasurements.filter { row ->
                    productSizes.any { it.equals(row.size, ignoreCase = true) }
                }
                filtered.ifEmpty { product.sizeMeasurements }
            } else {
                product.sizeMeasurements
            }
            val dynamicHeaders = computeHeadersForRows(headers, filteredRows)
            return ProductSizeGuide(
                fitType = fitType,
                category = cat,
                measurementHeaders = dynamicHeaders,
                rows = filteredRows,
                specSourceLabel = product.sizeChartSource.ifBlank { "Source: Supplier / Studio Garment Spec" },
                fitGuidanceNote = product.fitNote.ifBlank { defaultFitNoteForCategory(normCat, fitType) },
                howToMeasureNote = defaultMeasureNoteForCategory(normCat),
                isSupplierSpecAvailable = true
            )
        }

        // Priority 2: Verified Qikink supplier specifications by category
        val preset: QikinkSizePreset? = when {
            normCat.contains("basic") -> QikinkSizePreset.REGULAR_TEE
            normCat.contains("oversized") -> QikinkSizePreset.OVERSIZED_TEE
            normCat.contains("graphic") -> QikinkSizePreset.OVERSIZED_TEE
            normCat.contains("hoodie") -> QikinkSizePreset.OVERSIZED_HOODIE
            normCat.contains("sweatshirt") -> QikinkSizePreset.UNISEX_SWEATSHIRT
            normCat.contains("jogger") || normCat.contains("pant") -> QikinkSizePreset.JOGGERS_PANTS
            normCat.contains("jacket") && normName.contains("varsity") -> QikinkSizePreset.VARSITY_JACKET
            else -> null // Custom knitwear / wool overshirts must not invent supplier numbers
        }

        if (preset != null) {
            val filteredRows = if (productSizes.isNotEmpty()) {
                val filtered = preset.rows.filter { row ->
                    productSizes.any { it.equals(row.size, ignoreCase = true) }
                }
                filtered.ifEmpty { preset.rows }
            } else {
                preset.rows
            }
            val dynamicHeaders = computeHeadersForRows(headers, filteredRows)
            val notePrefix = if (product.id == "pleated-wide-trouser") {
                "Reference Indian waist & outseam sizing; cut with deep front pleats and a wide leg drape. "
            } else {
                ""
            }
            return ProductSizeGuide(
                fitType = fitType,
                category = cat,
                measurementHeaders = dynamicHeaders,
                rows = filteredRows,
                specSourceLabel = product.sizeChartSource.ifBlank { preset.sourceLabel },
                fitGuidanceNote = product.fitNote.ifBlank { notePrefix + preset.fitNote },
                howToMeasureNote = defaultMeasureNoteForCategory(normCat),
                isSupplierSpecAvailable = true
            )
        }

        // Priority 3: Supplier mill sheet not yet uploaded -> show category sizing metadata cleanly without fabricated numbers
        return ProductSizeGuide(
            fitType = fitType,
            category = cat,
            measurementHeaders = headers,
            rows = emptyList(),
            specSourceLabel = "Supplier/manufacturer measurement sheet pending upload",
            fitGuidanceNote = product.fitNote.ifBlank { defaultFitNoteForCategory(normCat, fitType) },
            howToMeasureNote = defaultMeasureNoteForCategory(normCat),
            isSupplierSpecAvailable = false
        )
    }

    private fun computeHeadersForRows(defaultHeaders: List<String>, rows: List<SizeMeasurementRow>): List<String> {
        val cols = mutableListOf("SIZE")
        if (rows.any { it.chestIn.isNotBlank() }) cols.add("CHEST")
        if (rows.any { it.shoulderIn.isNotBlank() }) cols.add("SHOULDER")
        if (rows.any { it.lengthIn.isNotBlank() }) cols.add("LENGTH")
        if (rows.any { it.sleeveIn.isNotBlank() }) cols.add("SLEEVE")
        if (rows.any { it.waistIn.isNotBlank() }) cols.add("WAIST")
        if (rows.any { it.outseamIn.isNotBlank() }) cols.add("OUTSEAM")
        return if (cols.size > 1) cols else defaultHeaders
    }

    private fun defaultFitNoteForCategory(normCat: String, fitType: String): String {
        return when {
            normCat.contains("sweater") || normCat.contains("knit") ->
                "$fitType knitwear with natural yarn give across the chest and dropped shoulder seams. Order your usual size for a boxy cropped drape."
            normCat.contains("jacket") || normCat.contains("overshirt") ->
                "$fitType outerwear tailored for layering over tees and midweight crewnecks."
            normCat.contains("pant") || normCat.contains("jogger") ->
                "$fitType bottomwear measured by waist and outseam."
            else ->
                "$fitType garment cut to THE VOID LABEL Indian streetwear specifications."
        }
    }

    private fun defaultMeasureNoteForCategory(normCat: String): String {
        return when {
            normCat.contains("pant") || normCat.contains("jogger") ->
                "Garment laid flat: Waist measured across top waistband edge (x2); Outseam measured from top of waistband to bottom hem."
            else ->
                "Garment laid flat in inches: Chest measured 1\" below armholes (x2); Shoulder seam-to-seam; Length from high shoulder point to hem; Sleeve from shoulder seam to cuff."
        }
    }
}
