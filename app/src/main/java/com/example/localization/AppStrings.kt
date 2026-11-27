package com.example.localization

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    HI("HI", "हिन्दी")
}

fun AppLanguage.t(en: String, hi: String): String =
    if (this == AppLanguage.HI) hi else en

object PihuConstants {
    const val CONTACT_PHONE = "+91 9308686273"
    const val CONTACT_EMAIL = "panindiahelpingunit@gmail.com"
    const val INITIAL_LOCATION_EN = "Hazaribagh, Jharkhand, India"
    const val INITIAL_LOCATION_HI = "हजारीबाग, झारखंड, भारत"
    const val TAGLINE_EN = "Empowering Villages. Strengthening Women. Building Sustainable Rural Economies."
    const val TAGLINE_HI = "गाँवों का सशक्तिकरण। महिलाओं को मज़बूती। टिकाऊ ग्रामीण अर्थव्यवस्था का निर्माण।"

    val HAZARIBAGH_BLOCKS = listOf(
        "Barhi",
        "Barkagaon",
        "Barkatha",
        "Bishnugarh",
        "Chalkusa",
        "Chauparan",
        "Churchu",
        "Dadi",
        "Daru",
        "Hazaribagh Sadar",
        "Ichak",
        "Katkamdag",
        "Katkamsandi",
        "Keredari",
        "Padma",
        "Tati Jhariya"
    )

    val MEMBERSHIP_CATEGORIES = listOf(
        "Rural Community Member" to "ग्रामीण समुदाय सदस्य",
        "Women SHG Member" to "महिला स्वयं सहायता समूह (SHG) सदस्य",
        "Farmer / Cultivator" to "किसान / कृषक",
        "Rural Artisan / Entrepreneur" to "ग्रामीण कारीगर / उद्यमी",
        "Youth Volunteer / Coordinator" to "युवा स्वयंसेवक / समन्वयक",
        "Institutional / CSR Partner" to "संस्थागत / CSR सहयोगी"
    )

    data class CategorySpec(
        val id: String,
        val nameEn: String,
        val nameHi: String,
        val requiresFssai: Boolean
    )

    val PRODUCT_CATEGORIES = listOf(
        CategorySpec("ALL", "All Products", "सभी उत्पाद", false),
        CategorySpec("Food Processing Products", "Food Processing Products", "खाद्य प्रसंस्करण उत्पाद", true),
        CategorySpec("Mustard Oil and Edible Oils", "Mustard Oil & Edible Oils", "सरसों व खाद्य तेल", true),
        CategorySpec("Spices and Masala", "Spices & Masala", "मसाले व हर्बल उत्पाद", true),
        CategorySpec("Flour and Grain Products", "Flour & Grain Products", "आटा, मड़ुआ व अनाज", true),
        CategorySpec("Agricultural Products", "Agricultural Products", "कृषि उत्पाद व बीज", false),
        CategorySpec("Handicrafts", "Handicrafts & Sohrai Art", "हस्तशिल्प व सोहराय कला", false),
        CategorySpec("Household Products", "Household Products", "घरेलू उपयोगी उत्पाद", false),
        CategorySpec("Rural Manufacturing Products", "Rural Manufacturing Products", "ग्रामीण विनिर्माण उत्पाद", false),
        CategorySpec("Other Village-Made Products", "Other Village-Made Products", "अन्य ग्राम-निर्मित उत्पाद", false)
    )

    fun legalDisclaimer(lang: AppLanguage): String = lang.t(
        "Institutional Notice: PIHU – Pan India Helping Unit is currently at the concept-development stage and is not yet registered as a legal NGO, Section 8 company, or approved CSR implementing agency. All figures, roles, and workflows represent proposed initiative design.",
        "संस्थागत सूचना: PIHU – पैन इंडिया हेल्पिंग यूनिट वर्तमान में अवधारणा-विकास (concept-development) चरण में है और अभी तक कानूनी NGO, सेक्शन 8 कंपनी या स्वीकृत CSR एजेंसी के रूप में पंजीकृत नहीं है। सभी प्रस्तावित गतिविधियाँ योजनागत हैं।"
    )

    fun privacySummary(lang: AppLanguage): String = lang.t(
        "Privacy & Data Protection: Personal details are collected only with explicit applicant consent and are never exposed on public screens. Aadhaar and bank details are optional and restricted strictly to approved compliance workflows. You may request record updates or corrections via +91 9308686273 or panindiahelpingunit@gmail.com.",
        "गोपनीयता एवं डेटा सुरक्षा: व्यक्तिगत विवरण केवल आवेदक की स्पष्ट सहमति से एकत्र किए जाते हैं और सार्वजनिक पृष्ठों पर कभी नहीं दिखाए जाते। आधार व बैंक विवरण अनिवार्य नहीं हैं और केवल स्वीकृत उद्देश्य हेतु सुरक्षित रखे जाते हैं।"
    )
}
