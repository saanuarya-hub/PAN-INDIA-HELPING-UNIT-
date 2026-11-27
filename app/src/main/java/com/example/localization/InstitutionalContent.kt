package com.example.localization

data class InstitutionalPage(
    val id: String,
    val groupEn: String,
    val groupHi: String,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val pointsEn: List<String>,
    val pointsHi: List<String>,
    val statusBadgeEn: String = "Proposed Initiative",
    val statusBadgeHi: String = "प्रस्तावित पहल"
)

object InstitutionalContent {
    val pages: List<InstitutionalPage> = listOf(
        InstitutionalPage(
            id = "home",
            groupEn = "Overview",
            groupHi = "परिचय",
            titleEn = "Home — PIHU Rural Ecosystem",
            titleHi = "होम — PIHU ग्रामीण इकोसिस्टम",
            summaryEn = "PIHU – Pan India Helping Unit is a proposed rural development ecosystem initiating in Hazaribagh district, Jharkhand to connect villages, women SHGs, farmers, entrepreneurs, and partners.",
            summaryHi = "PIHU – पैन इंडिया हेल्पिंग यूनिट हजारीबाग जिला, झारखंड से प्रारंभ होने वाली एक प्रस्तावित ग्रामीण विकास पहल है, जो गाँवों, महिला स्वयं सहायता समूहों, किसानों, उद्यमियों और सहयोगियों को जोड़ती है।",
            pointsEn = listOf(
                "Current Stage: Concept-development & community planning (not yet a registered NGO or Section 8 entity).",
                "Focus Region: Hazaribagh District blocks including Barhi, Chauparan, Katkamsandi, Ichak, and Sadar.",
                "Core Pillars: Member enrolment, Village Mother Groups (VMGs), village enterprise, and transparent market access."
            ),
            pointsHi = listOf(
                "वर्तमान चरण: अवधारणा-विकास एवं सामुदायिक योजना (अभी पंजीकृत NGO या सेक्शन 8 संस्था नहीं)।",
                "प्रारंभिक क्षेत्र: हजारीबाग जिले के प्रखंड — बरही, चौपारण, कटकमसांडी, इचाक और सदर।",
                "मुख्य स्तंभ: सदस्य पंजीकरण, ग्राम मातृ समूह (VMG), ग्रामीण उद्यम और पारदर्शी बाज़ार जुड़ाव।"
            ),
            statusBadgeEn = "Concept Stage",
            statusBadgeHi = "अवधारणा चरण"
        ),
        InstitutionalPage(
            id = "about",
            groupEn = "Overview",
            groupHi = "परिचय",
            titleEn = "About PIHU",
            titleHi = "PIHU के बारे में",
            summaryEn = "Pan India Helping Unit (PIHU) is conceived as a grassroots bridge linking village producers, women collectives, and ethical buyers without middleman exploitation.",
            summaryHi = "पैन इंडिया हेल्पिंग यूनिट (PIHU) को ग्राम स्तर के उत्पादकों, महिला समूहों और उपभोक्ताओं के बीच बिना बिचौलियों के सीधा सेतु बनाने हेतु परिकल्पित किया गया है।",
            pointsEn = listOf(
                "Initiated for Hazaribagh, Jharkhand with a long-term scalable Pan-India blueprint.",
                "Built on transparency: clearly separates concept-stage planning from future registered operations.",
                "Designed for non-technical rural stakeholders with bilingual English & Hindi access."
            ),
            pointsHi = listOf(
                "हजारीबाग, झारखंड से प्रारंभ कर चरणबद्ध रूप से पूरे भारत में विस्तार की परिकल्पना।",
                "पूर्ण पारदर्शिता: प्रस्तावित योजनाओं और वास्तविक संचालित गतिविधियों में स्पष्ट अंतर।",
                "ग्रामीण उपयोगकर्ताओं के लिए सरल द्विभाषी (अंग्रेजी एवं हिन्दी) डिजिटल प्रणाली।"
            )
        ),
        InstitutionalPage(
            id = "vision_mission",
            groupEn = "Overview",
            groupHi = "परिचय",
            titleEn = "Vision and Mission",
            titleHi = "दृष्टि और लक्ष्य (Vision & Mission)",
            summaryEn = "Empowering Villages. Strengthening Women. Building Sustainable Rural Economies.",
            summaryHi = "गाँवों का सशक्तिकरण। महिलाओं को मज़बूती। टिकाऊ ग्रामीण अर्थव्यवस्था का निर्माण।",
            pointsEn = listOf(
                "Vision: Self-reliant villages where rural women, farmers, and artisans retain fair value from local resources.",
                "Mission: Organise Village Mother Groups, foster skill-led micro-manufacturing, and establish compliant village-to-market linkages.",
                "Commitment: Ethical data stewardship, food safety compliance, and community participation."
            ),
            pointsHi = listOf(
                "दृष्टि: आत्मनिर्भर गाँव जहाँ ग्रामीण महिलाएँ, किसान और कारीगर स्थानीय संसाधनों का उचित मूल्य प्राप्त करें।",
                "लक्ष्य: ग्राम मातृ समूहों का गठन, कौशल आधारित लघु उद्योग और नियम-सम्मत बाज़ार संपर्क।",
                "प्रतिबद्धता: सुरक्षित डेटा प्रबंधन, खाद्य सुरक्षा अनुपालन और सामुदायिक भागीदारी।"
            )
        ),
        InstitutionalPage(
            id = "objectives",
            groupEn = "Overview",
            groupHi = "परिचय",
            titleEn = "Objectives and Activities",
            titleHi = "उद्देश्य और प्रस्तावित गतिविधियाँ",
            summaryEn = "Structured community mobilization, livelihood clustering, quality awareness, and digital record-keeping.",
            summaryHi = "संगठित सामुदायिक भागीदारी, आजीविका क्लस्टर, गुणवत्ता जागरूकता और डिजिटल रिकॉर्ड प्रबंधन।",
            pointsEn = listOf(
                "Proposed: Digital enrolment of rural members, SHGs, artisans, and youth coordinators.",
                "Proposed: Formation of Village Mother Groups (VMGs) at Panchayat and village levels.",
                "Proposed: Pilot cataloguing of village products subject to FSSAI and legal compliance before live sales."
            ),
            pointsHi = listOf(
                "प्रस्तावित: ग्रामीण सदस्यों, SHG दीदियों, कारीगरों और युवा समन्वयकों का डिजिटल पंजीकरण।",
                "प्रस्तावित: पंचायत व ग्राम स्तर पर ग्राम मातृ समूहों (VMG) का गठन और बैठक अभिलेखीकरण।",
                "प्रस्तावित: FSSAI व कानूनी अनुपालन के उपरांत ग्राम उत्पादों की सुरक्षित सूचीकरण व्यवस्था।"
            )
        ),
        InstitutionalPage(
            id = "project_profile",
            groupEn = "Overview",
            groupHi = "परिचय",
            titleEn = "PIHU Project Profile",
            titleHi = "PIHU परियोजना प्रोफ़ाइल",
            summaryEn = "Pilot district profile centered on Hazaribagh, Jharkhand combining institutional coordination, VMG governance, and marketplace readiness.",
            summaryHi = "हजारीबाग, झारखंड पर केंद्रित पायलट परियोजना प्रोफ़ाइल जिसमें संस्थागत समन्वय, VMG प्रबंधन और बाज़ार तैयारी शामिल है।",
            pointsEn = listOf(
                "Pilot Geography: 16 Blocks of Hazaribagh District, Jharkhand.",
                "Stage: Pre-registration concept & software readiness phase.",
                "Coordination Contact: +91 9308686273 | panindiahelpingunit@gmail.com."
            ),
            pointsHi = listOf(
                "प्रारंभिक क्षेत्र: हजारीबाग जिले के 16 प्रखंड, झारखंड।",
                "वर्तमान स्तर: पंजीकरण-पूर्व अवधारणा एवं डिजिटल प्लेटफ़ॉर्म तैयारी चरण।",
                "संपर्क सूत्र: +91 9308686273 | panindiahelpingunit@gmail.com"
            )
        ),
        InstitutionalPage(
            id = "integrated_model",
            groupEn = "Model & Institutions",
            groupHi = "मॉडल व संस्थाएँ",
            titleEn = "Integrated Rural Development Model",
            titleHi = "एकीकृत ग्रामीण विकास मॉडल",
            summaryEn = "A unified 5-stage loop: Mobilise -> Train & Organise (VMG) -> Produce with Quality -> Connect Logistics -> Return Value to Village.",
            summaryHi = "एक समन्वित 5-चरणीय चक्र: सामुदायिक जुड़ाव -> VMG संगठन -> गुणवत्तापूर्ण उत्पादन -> लॉजिस्टिक्स -> गाँव में आर्थिक लाभ।",
            pointsEn = listOf(
                "Connects raw material banking, seed preservation, local processing, and consumer trust.",
                "Eliminates fragmented data by maintaining centralised records and verifiable member/VMG IDs.",
                "Builds institutional readiness prior to formal legal registration and CSR collaborations."
            ),
            pointsHi = listOf(
                "कच्चा माल बैंकिंग, बीज संरक्षण, स्थानीय प्रसंस्करण और उपभोक्ता विश्वास को एक सूत्र में जोड़ता है।",
                "सदस्य एवं VMG आईडी के साथ केंद्रीकृत और पारदर्शी डेटाबेस।",
                "औपचारिक पंजीकरण और CSR साझेदारी से पूर्व संस्थागत ढाँचे का निर्माण।"
            )
        ),
        InstitutionalPage(
            id = "women_shg",
            groupEn = "Model & Institutions",
            groupHi = "मॉडल व संस्थाएँ",
            titleEn = "Women and SHG Entrepreneurship",
            titleHi = "महिला एवं स्वयं सहायता समूह (SHG) उद्यमिता",
            summaryEn = "Supporting rural women and Self-Help Groups to transition from subsistence work to organised micro-enterprises.",
            summaryHi = "ग्रामीण महिलाओं और स्वयं सहायता समूहों को पारंपरिक कार्य से संगठित सूक्ष्म-उद्यमों की ओर आगे बढ़ाना।",
            pointsEn = listOf(
                "Proposed training in food processing, cold-pressed oils, spice blending, tailoring, and Sohrai craft.",
                "Dedicated Seller / Entrepreneur onboarding workflow with transparent stock and enquiry tracking.",
                "Skill mapping collected during member registration to match women with enterprise clusters."
            ),
            pointsHi = listOf(
                "खाद्य प्रसंस्करण, कच्ची घानी तेल, मसाला पैकेजिंग, सिलाई और सोहराय कला में प्रस्तावित प्रशिक्षण।",
                "पारदर्शी स्टॉक और पूछताछ प्रबंधन के साथ विक्रेता/उद्यमी पंजीकरण।",
                "सदस्य पंजीकरण के दौरान कौशल पहचान कर महिलाओं को उद्यम क्लस्टर से जोड़ना।"
            )
        ),
        InstitutionalPage(
            id = "vmg",
            groupEn = "Model & Institutions",
            groupHi = "मॉडल व संस्थाएँ",
            titleEn = "Village Mother Group (VMG)",
            titleHi = "ग्राम मातृ समूह (VMG)",
            summaryEn = "Village-level women & community collectives proposed by PIHU to coordinate production, savings discipline, and local welfare.",
            summaryHi = "उत्पादन, स्थानीय समन्वय और सामुदायिक कल्याण हेतु PIHU द्वारा प्रस्तावित ग्राम-स्तरीय मातृ समूह।",
            pointsEn = listOf(
                "Proposed PIHU Roles (not government-approved positions): President, Secretary, Treasurer, Production, Marketing & Logistics Coordinators.",
                "Maintains digital meeting dates, attendance counts, minutes, and group resolutions.",
                "Receives a unique VMG ID upon review and approval by an authorised PIHU administrator."
            ),
            pointsHi = listOf(
                "प्रस्तावित PIHU भूमिकाएँ (सरकारी पद नहीं): अध्यक्ष, सचिव, कोषाध्यक्ष, उत्पादन, विपणन व लॉजिस्टिक्स समन्वयक।",
                "बैठक की तिथि, उपस्थिति, कार्यवृत्त और प्रस्तावों का डिजिटल अभिलेख।",
                "प्रशासक की स्वीकृति के बाद विशिष्ट VMG आईडी जारी की जाती है।"
            )
        ),
        InstitutionalPage(
            id = "ovop",
            groupEn = "Enterprise & Agriculture",
            groupHi = "उद्यम एवं कृषि",
            titleEn = "One Village One Product (OVOP)",
            titleHi = "एक गाँव एक उत्पाद (OVOP)",
            summaryEn = "Encouraging each village cluster in Hazaribagh to specialise in its signature ecological or craft heritage.",
            summaryHi = "हजारीबाग के प्रत्येक ग्राम क्लस्टर को अपनी विशिष्ट स्थानीय कृषि या हस्तशिल्प पहचान विकसित करने हेतु प्रोत्साहन।",
            pointsEn = listOf(
                "Examples of regional heritage focus: Kacchi Ghani mustard oil (Barhi), Sohrai handloom art (Katkamsandi), Madua/ragi & wild forest produce.",
                "Shared branding guidance, packaging standards, and collective bargaining for raw materials.",
                "All GI/origin descriptions remain factual and verified against producer declarations."
            ),
            pointsHi = listOf(
                "क्षेत्रीय उत्पाद उदाहरण: कच्ची घानी सरसों तेल (बरही), सोहराय वस्त्र कला (कटकमसांडी), मड़ुआ व वनोपज।",
                "साझा पैकेजिंग मानक और कच्चे माल की सामूहिक खरीद का प्रस्तावित मॉडल।",
                "उत्पाद विवरण पूर्णतः तथ्यात्मक और उत्पादक घोषणा पर आधारित रखे जाते हैं।"
            )
        ),
        InstitutionalPage(
            id = "rural_manufacturing",
            groupEn = "Enterprise & Agriculture",
            groupHi = "उद्यम एवं कृषि",
            titleEn = "Rural Manufacturing & Enterprise",
            titleHi = "ग्रामीण विनिर्माण एवं उद्यम विकास",
            summaryEn = "Building small-scale, low-capital village processing units for oils, spices, flours, leaf plates, and household goods.",
            summaryHi = "तेल, मसाले, आटा, दोना-पत्तल और घरेलू उत्पादों की लघु ग्रामीण विनिर्माण इकाइयों का विकास।",
            pointsEn = listOf(
                "Focus on value addition inside the village rather than selling raw harvest at distress prices.",
                "Tracks unit capacity, batch manufacturing/expiry dates, and licence readiness.",
                "Connects rural manufacturers with district buyers and institutional bulk enquiries."
            ),
            pointsHi = listOf(
                "कच्ची उपज सस्ते में बेचने के बजाय गाँव में ही मूल्य-संवर्धन पर ज़ोर।",
                "उत्पादन क्षमता, निर्माण/समाप्ति तिथि और लाइसेंस स्थिति का रिकॉर्ड।",
                "ग्रामीण निर्माताओं को जिला खरीदारों और संस्थागत पूछताछ से जोड़ना।"
            )
        ),
        InstitutionalPage(
            id = "agriculture_banking",
            groupEn = "Enterprise & Agriculture",
            groupHi = "उद्यम एवं कृषि",
            titleEn = "Agriculture & Raw Material Banking",
            titleHi = "कृषि एवं कच्चा माल बैंकिंग",
            summaryEn = "Proposed village-level aggregation of mustard, pulses, millets, and craft raw materials to stabilise year-round SHG production.",
            summaryHi = "साल भर SHG उत्पादन सुनिश्चित करने हेतु सरसों, दलहन, मोटे अनाज और शिल्प कच्चे माल का ग्राम-स्तरीय संग्रहण।",
            pointsEn = listOf(
                "Helps small farmers store harvest safely and supply local processing VMGs.",
                "Reduces seasonal raw-material price shocks for rural micro-enterprises.",
                "Currently at pilot planning stage pending storage infrastructure partnerships."
            ),
            pointsHi = listOf(
                "छोटे किसानों की उपज का सुरक्षित भंडारण और स्थानीय प्रसंस्करण समूहों को आपूर्ति।",
                "ग्रामीण लघु उद्योगों के लिए मौसमी मूल्य उतार-चढ़ाव में कमी।",
                "भंडारण सहयोग स्थापित होने तक वर्तमान में योजना चरण में।"
            )
        ),
        InstitutionalPage(
            id = "seed_bank",
            groupEn = "Enterprise & Agriculture",
            groupHi = "उद्यम एवं कृषि",
            titleEn = "Seed Bank and Beej Bhandaran",
            titleHi = "बीज बैंक एवं बीज भंडारण",
            summaryEn = "Community conservation of indigenous Jharkhand crop varieties, millets (Madua/Gondli), and heirloom vegetable seeds.",
            summaryHi = "झारखंड की पारंपरिक फसलों, मोटे अनाज (मड़ुआ/गोंदली) और देशी सब्ज़ी बीजों का सामुदायिक संरक्षण।",
            pointsEn = listOf(
                "Proposed seed exchange model: farmers borrow indigenous seeds pre-monsoon and return 1.5x post-harvest.",
                "Preserves biodiversity, drought resilience, and low-input farming practices.",
                "Facilitated through village coordinators and participating VMGs."
            ),
            pointsHi = listOf(
                "प्रस्तावित बीज विनिमय मॉडल: बुवाई के समय देशी बीज प्राप्त कर फसल कटाई पर 1.5 गुना वापसी।",
                "जैव-विविधता, सूखा-सहिष्णु खेती और कम लागत वाली कृषि का संरक्षण।",
                "ग्राम समन्वयकों और सहभागी VMG के माध्यम से संचालन प्रस्तावित।"
            )
        ),
        InstitutionalPage(
            id = "quality_assurance",
            groupEn = "Market & Compliance",
            groupHi = "बाज़ार व गुणवत्ता",
            titleEn = "Quality Assurance & Consumer Awareness",
            titleHi = "गुणवत्ता आश्वासन एवं उपभोक्ता जागरूकता",
            summaryEn = "Strict commitment to truthful labelling, FSSAI compliance for food items, and zero unverified claims.",
            summaryHi = "सत्य लेबलिंग, खाद्य उत्पादों हेतु FSSAI अनुपालन और बिना प्रमाणित दावों से बचने की सख्त नीति।",
            pointsEn = listOf(
                "Food products (oils, spices, flours, honey, processed foods) require FSSAI registration/labelling verification before commercial approval.",
                "Mandatory display of unit weight, manufacturing/expiry dates where applicable, and producer identity.",
                "No unverified '100% pure' or medical claims are permitted on listings."
            ),
            pointsHi = listOf(
                "खाद्य उत्पादों (तेल, मसाले, आटा, शहद आदि) की व्यावसायिक स्वीकृति से पूर्व FSSAI पंजीकरण व लेबलिंग अनिवार्य।",
                "इकाई वज़न, निर्माण/समाप्ति तिथि और उत्पादक विवरण का स्पष्ट प्रदर्शन।",
                "किसी भी अप्रमाणित शुद्धता या औषधीय दावे की अनुमति नहीं।"
            )
        ),
        InstitutionalPage(
            id = "marketplace_info",
            groupEn = "Market & Compliance",
            groupHi = "बाज़ार व गुणवत्ता",
            titleEn = "Village Marketplace & E-commerce",
            titleHi = "ग्रामीण बाज़ार एवं ई-कॉमर्स",
            summaryEn = "An integrated showcase and order-enquiry platform for verified SHGs and rural artisans.",
            summaryHi = "सत्यापित महिला समूहों और ग्रामीण कारीगरों के उत्पादों के प्रदर्शन व ऑर्डर पूछताछ हेतु एकीकृत मंच।",
            pointsEn = listOf(
                "Currently operates in Enquiry / Order-Request mode (online payments and courier commitments are intentionally paused until legal agreements and refund policies are finalised).",
                "Supports filtering by 9 rural product categories, village, and district.",
                "All seller profiles and product listings require administrator moderation."
            ),
            pointsHi = listOf(
                "वर्तमान में केवल पूछताछ / ऑर्डर-अनुरोध मोड में संचालित (भुगतान गेटवे व रिफंड नीति पूर्ण होने तक ऑनलाइन भुगतान बंद है)।",
                "9 ग्रामीण श्रेणियों, गाँव और जिले के अनुसार खोज व फ़िल्टर सुविधा।",
                "सभी विक्रेता और उत्पाद सूचीकरण प्रशासक अनुमोदन के अधीन हैं।"
            )
        ),
        InstitutionalPage(
            id = "logistics",
            groupEn = "Market & Compliance",
            groupHi = "बाज़ार व गुणवत्ता",
            titleEn = "Logistics and Market Connectivity",
            titleHi = "लॉजिस्टिक्स एवं बाज़ार संपर्क",
            summaryEn = "Proposed block-level collection hubs in Hazaribagh to consolidate small village batches into viable market dispatches.",
            summaryHi = "छोटे ग्रामीण उत्पादों को एकत्रित कर बाज़ार तक पहुँचाने हेतु हजारीबाग में प्रखंड-स्तरीय संग्रहण केंद्रों का प्रस्ताव।",
            pointsEn = listOf(
                "Proposed VMG Logistics Coordinator role tracks dispatch readiness at the village level.",
                "Reduces per-unit transport costs for remote Gram Panchayats.",
                "Live delivery SLAs will only be activated once formal logistics partnerships are signed."
            ),
            pointsHi = listOf(
                "प्रस्तावित VMG लॉजिस्टिक्स समन्वयक ग्राम स्तर पर प्रेषण तैयारी का समन्वय करते हैं।",
                "दूरदराज़ पंचायतों के लिए प्रति-इकाई परिवहन लागत में कमी।",
                "औपचारिक लॉजिस्टिक्स अनुबंध पूर्ण होने के बाद ही डिलीवरी समय-सीमा सक्रिय की जाएगी।"
            )
        ),
        InstitutionalPage(
            id = "education_welfare",
            groupEn = "Social Impact",
            groupHi = "सामाजिक कल्याण",
            titleEn = "Education and Social Welfare",
            titleHi = "शिक्षा एवं सामाजिक कल्याण",
            summaryEn = "Proposed community literacy, digital awareness, nutrition dialogue, and women's financial literacy initiatives.",
            summaryHi = "प्रस्तावित सामुदायिक साक्षरता, डिजिटल जागरूकता, पोषण संवाद और महिला वित्तीय साक्षरता कार्यक्रम।",
            pointsEn = listOf(
                "Digital onboarding camps proposed to help rural members understand safe mobile payments and data consent.",
                "Community nutrition awareness aligned with local millets and kitchen gardens.",
                "Planned youth volunteer coordination across Panchayats."
            ),
            pointsHi = listOf(
                "ग्रामीण सदस्यों को सुरक्षित मोबाइल उपयोग व डेटा सहमति समझाने हेतु डिजिटल शिविर प्रस्तावित।",
                "स्थानीय मोटे अनाज और पोषण वाटिका के माध्यम से पोषण जागरूकता।",
                "पंचायत स्तर पर युवा स्वयंसेवक समन्वय की योजना।"
            )
        ),
        InstitutionalPage(
            id = "govt_schemes",
            groupEn = "Social Impact",
            groupHi = "सामाजिक कल्याण",
            titleEn = "Government Scheme Awareness & Facilitation",
            titleHi = "सरकारी योजना जागरूकता एवं मार्गदर्शन",
            summaryEn = "Informational guidance on rural livelihood, SHG, MSME, and agricultural welfare schemes — subject to eligibility and official guidelines.",
            summaryHi = "ग्रामीण आजीविका, SHG, MSME और कृषि कल्याण योजनाओं की जानकारी — पात्रता एवं नवीनतम सरकारी दिशानिर्देशों के अधीन।",
            pointsEn = listOf(
                "Disclaimer: PIHU is not a government body. All scheme benefits depend strictly on official eligibility criteria and current government portals.",
                "Awareness areas: DAY-NRLM / JSLPS SHG support, PMFME food micro-enterprises, Mudra / PMEGP, and Kisan Credit awareness.",
                "Coordinators may guide applicants to official Common Service Centres (CSCs) or department portals."
            ),
            pointsHi = listOf(
                "अस्वीकरण: PIHU कोई सरकारी संस्था नहीं है। सभी योजनाओं का लाभ पूर्णतः आधिकारिक पात्रता और सरकारी नियमों के अधीन है।",
                "जागरूकता विषय: DAY-NRLM / JSLPS समूह सहायता, PMFME खाद्य उद्यम, मुद्रा / PMEGP व किसान योजनाएँ।",
                "समन्वयक आवेदकों को अधिकृत प्रज्ञा केंद्र (CSC) व आधिकारिक पोर्टल की जानकारी दे सकते हैं।"
            ),
            statusBadgeEn = "Subject to Official Guidelines",
            statusBadgeHi = "आधिकारिक नियमों के अधीन"
        ),
        InstitutionalPage(
            id = "partnership_csr",
            groupEn = "Connect",
            groupHi = "सहयोग एवं संपर्क",
            titleEn = "Partnership and CSR Collaboration",
            titleHi = "साझेदारी एवं CSR सहयोग",
            summaryEn = "Inviting academic institutions, technical mentors, development bodies, and institutional observers to explore concept-stage collaboration.",
            summaryHi = "अवधारणा-विकास चरण में तकनीकी सलाहकारों, शैक्षणिक संस्थानों और विकास सहयोगियों से संवाद का आमंत्रण।",
            pointsEn = listOf(
                "Transparency Note: PIHU is currently pre-registration and is NOT yet an approved CSR implementing agency.",
                "Collaboration Focus: Pilot feasibility studies, rural product testing, packaging design, and digital literacy.",
                "Use the Partnership Enquiry form below to submit institutional interest directly to the PIHU team."
            ),
            pointsHi = listOf(
                "पारदर्शिता सूचना: PIHU अभी पंजीकरण-पूर्व चरण में है और अभी स्वीकृत CSR क्रियान्वयन एजेंसी नहीं है।",
                "सहयोग क्षेत्र: पायलट अध्ययन, उत्पाद गुणवत्ता परीक्षण, पैकेजिंग और डिजिटल साक्षरता।",
                "सहयोग प्रस्ताव भेजने हेतु नीचे दिए गए साझेदारी पूछताछ फॉर्म का उपयोग करें।"
            )
        ),
        InstitutionalPage(
            id = "contact",
            groupEn = "Connect",
            groupHi = "सहयोग एवं संपर्क",
            titleEn = "Contact Us",
            titleHi = "संपर्क करें",
            summaryEn = "Reach the PIHU – Pan India Helping Unit coordination desk in Hazaribagh, Jharkhand.",
            summaryHi = "हजारीबाग, झारखंड स्थित PIHU – पैन इंडिया हेल्पिंग यूनिट समन्वय केंद्र से संपर्क करें।",
            pointsEn = listOf(
                "Phone / WhatsApp Coordination: +91 9308686273",
                "Official Email: panindiahelpingunit@gmail.com",
                "Initial Project Location: Hazaribagh District, Jharkhand, India."
            ),
            pointsHi = listOf(
                "फ़ोन संपर्क: +91 9308686273",
                "आधिकारिक ईमेल: panindiahelpingunit@gmail.com",
                "प्रारंभिक परियोजना स्थान: हजारीबाग जिला, झारखंड, भारत।"
            )
        )
    )
}
