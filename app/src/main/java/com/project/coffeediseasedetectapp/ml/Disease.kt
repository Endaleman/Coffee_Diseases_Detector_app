package com.project.coffeediseasedetectapp.ml

enum class Disease(
    val label: String,
    val symptoms: Map<String, String>,
    val diagnosis: Map<String, String>,
    val treatment: Map<String, String>,
    val preventiveMeasures: Map<String, String>,
    val iconRes: Int = android.R.drawable.ic_menu_info_details,
    val colorRes: Int = android.R.color.holo_blue_dark
) {
    CERCOSPORA(
        "Cercospora",
        mapOf(
            "en" to "Small, round to irregular brown or gray spots with reddish or purple borders on leaves.\nSpots may enlarge and merge.\nLeaves may yellow and fall prematurely.",
            "am" to "በአፍ ጥቁር ወይም ጠቃሚ ሰማያት ላይ የሚገኙ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Visual inspection of characteristic spots.\nMicroscopic examination reveals Cercospora spores.\nLaboratory culture for confirmation.",
            "am" to "የማለት ምልክት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Remove and destroy infected leaves.\nApply fungicides (e.g., chlorothalonil, mancozeb, or copper-based products).\nAvoid overhead irrigation to reduce leaf wetness.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Practice crop rotation.\nUse disease-resistant varieties if available.\nMaintain proper plant spacing for airflow.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        iconRes = android.R.drawable.ic_menu_report_image,
        colorRes = android.R.color.holo_red_dark
    ),
    LEAF_RUST(
        "Leaf Rust",
        mapOf(
            "en" to "Orange or yellow-orange powdery spots on leaves.\nSpots may appear on both upper and lower leaf surfaces.\nSevere infections can cause leaf yellowing and premature leaf drop.",
            "am" to "በአፍ ጥቁር ወይም ጠቃሚ ሰማያት ላይ የሚገኙ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Visual inspection of orange powdery spots.\nMicroscopic examination reveals rust spores.\nLaboratory culture for confirmation.",
            "am" to "የማለት ምልክት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Remove and destroy infected leaves.\nApply fungicides (e.g., mancozeb, triadimefon).\nPractice good sanitation and remove plant debris.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Practice crop rotation.\nUse disease-resistant varieties.\nMaintain good air circulation and avoid overwatering.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        iconRes = android.R.drawable.ic_menu_gallery,
        colorRes = android.R.color.holo_orange_dark
    ),
    PHOMA(
        "Phoma",
        mapOf(
            "en" to "Circular or irregular black spots on leaves.\nSpots may have concentric rings.\nLeaves may develop yellow halos around spots.",
            "am" to "በአፍ ጥቁር ወይም ጠቃሚ ሰማያት ላይ የሚገኙ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Visual inspection of black spots.\nMicroscopic examination reveals Phoma spores.\nLaboratory culture for confirmation.",
            "am" to "የማለት ምልክት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Remove and destroy infected leaves.\nApply fungicides (e.g., mancozeb, chlorothalonil).\nPractice good garden hygiene.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Practice crop rotation.\nUse disease-resistant varieties.\nMaintain good air circulation and avoid overhead watering.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        iconRes = android.R.drawable.ic_menu_mapmode,
        colorRes = android.R.color.holo_red_dark
    ),
    HEALTHY(
        "Healthy",
        mapOf(
            "en" to "Uniform green color.\nNo visible lesions, discoloration, or spots.\nFirm texture with no signs of wilting or abnormal growth.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት",
            "ga" to "Dath glas conspóideach.\nGan léineachtaí, dathchánachtaí nó spotaí a lúthú.\nTéacsúr láidir gan saincheim ar an úchtar nó fás éagsúil.",
            "om" to "Kanfachisaan Cercospora: ማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Visual confirmation.\nNo pathogens or abnormalities under microscopic inspection.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት",
            "ga" to "Seiceáil conspóideach.\nGan pathógení nó éachtaí éagsúla faoi seiceáil meiscóideach.",
            "om" to "Kanfachisaan Cercospora: ማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Maintain optimal nutrient, water, and light conditions.\nMonitor regularly for early signs of disease.",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት",
            "ga" to "Fan go maith na n-úsáid, uisce agus solas.\nGlac faoi ríomh go minic ar na saincheim éagsúla den héacht.",
            "om" to "Kanfachisaan Cercospora: ማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        mapOf(
            "en" to "Use clean tools and equipment.\nMonitor and manage environmental conditions (humidity, airflow).",
            "am" to "የማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት",
            "ga" to "Úsáid uirlisí agus tionscail ghlan.\nGlac faoi ríomh agus bain úsáid as na codanna timpeallach (tromchúlacht, aeráid).",
            "om" to "Kanfachisaan Cercospora: ማለት ምልክት እና አይነት የሚያደርጉ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት ምልክት እንደ ማለት"
        ),
        iconRes = android.R.drawable.ic_menu_gallery,
        colorRes = android.R.color.holo_green_dark
    )
}

data class DiseaseResult(
    val disease: Disease,
    val probability: Float, // 0-1 probability score
    val symptoms: String,
    val diagnosis: String,
    val treatment: String,
    val preventiveMeasures: String
) {
    constructor(disease: Disease, probability: Float, language: String) : this(
        disease,
        probability,
        disease.symptoms[language] ?: disease.symptoms["en"] ?: "",
        disease.diagnosis[language] ?: disease.diagnosis["en"] ?: "",
        disease.treatment[language] ?: disease.treatment["en"] ?: "",
        disease.preventiveMeasures[language] ?: disease.preventiveMeasures["en"] ?: ""
    )
}
