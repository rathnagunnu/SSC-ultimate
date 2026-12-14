package com.example.data.content

import com.example.data.model.CareerPostItem
import com.example.data.model.CurrentAffairItem
import com.example.data.model.Difficulty
import com.example.data.model.DestPassage
import com.example.data.model.FlashcardCategory
import com.example.data.model.FlashcardItem
import com.example.data.model.LocalizedText
import com.example.data.model.OfficialNotificationItem
import com.example.data.model.VerificationStatus
import com.example.data.model.VocabCategory
import com.example.data.model.VocabItem

object SscStudyContent {

    val flashcards: List<FlashcardItem> = listOf(
        FlashcardItem(
            id = "fc_pol_1",
            category = FlashcardCategory.POLITY,
            difficulty = Difficulty.EASY,
            front = LocalizedText(
                "Which Article abolishes Untouchability and forbids its practice in any form?",
                "అంటరానితనాన్ని నిర్మూలించే భారత రాజ్యాంగ అధికరణ ఏది?",
                "भारतीय संविधान का कौन सा अनुच्छेद अस्पृश्यता का उन्मूलन करता है?"
            ),
            back = LocalizedText(
                "Article 17 (Part III — Right to Equality). It is an absolute Fundamental Right with no exceptions.",
                "అధికరణ 17 (భాగం III — సమానత్వ హక్కు). దీనికి ఎటువంటి మినహాయింపులు లేవు.",
                "अनुच्छेद 17 (भाग III — समता का अधिकार)। यह एक पूर्ण मौलिक अधिकार है।"
            ),
            examTip = LocalizedText("Asked 6+ times in SSC CGL Tier I.", "SSC CGL లో 6 సార్లకు పైగా అడిగారు.", "SSC CGL में 6+ बार पूछा गया।")
        ),
        FlashcardItem(
            id = "fc_hist_1",
            category = FlashcardCategory.HISTORY,
            difficulty = Difficulty.MEDIUM,
            front = LocalizedText(
                "Who founded the Satyashodhak Samaj in 1873 in Pune?",
                "1873 లో పూణేలో సత్యశోధక్ సమాజ్‌ను స్థాపించినది ఎవరు?",
                "1873 में पुणे में सत्यशोधक समाज की स्थापना किसने की थी?"
            ),
            back = LocalizedText(
                "Jyotirao Phule (Mahatma Jyotiba Phule), author of 'Gulamgiri' (1873).",
                "జ్యోతిరావు ఫూలే (మహాత్మా జ్యోతిబా ఫూలే), 'గులాంగిరి' గ్రంథ రచయిత.",
                "ज्योतिराव फुले (महात्मा ज्योतिबा फुले), 'गुलामगिरी' (1873) के लेखक।"
            ),
            examTip = LocalizedText("Frequently paired with Brahmo Samaj (1828) & Arya Samaj (1875).", "బ్రహ్మ సమాజ్ (1828), ఆర్య సమాజ్ (1875) లతో పాటు ముఖ్యమైనది.", "ब्रह्म समाज व आर्य समाज के साथ अक्सर पूछा जाता है।")
        ),
        FlashcardItem(
            id = "fc_geo_1",
            category = FlashcardCategory.GEOGRAPHY,
            difficulty = Difficulty.MEDIUM,
            front = LocalizedText(
                "Which two peninsular rivers of India flow westwards through rift valleys into the Arabian Sea?",
                "రిఫ్ట్ లోయల గుండా పశ్చిమంగా ప్రవహించి అరేబియా సముద్రంలో కలిసే రెండు ద్వీపకల్ప నదులు ఏవి?",
                "भारत की कौन सी दो प्रायद्वीपीय नदियां भ्रंश घाटी से पश्चिम की ओर बहकर अरब सागर में गिरती हैं?"
            ),
            back = LocalizedText(
                "Narmada and Tapi (Tapti). They form estuaries rather than deltas.",
                "నర్మదా మరియు తపతి నదులు. ఇవి డెల్టాలకు బదులుగా ఈస్ట్యూరీలను ఏర్పరుస్తాయి.",
                "नर्मदा और ताप्ती। ये डेल्टा की बजाय ज्वारनदमुख (Estuary) बनाती हैं।"
            ),
            examTip = LocalizedText("Narmada originates at Amarkantak Plateau (MP).", "నర్మదా నది అమర్‌కంటక్ పీఠభూమిలో పుడుతుంది.", "नर्मदा का उद्गम अमरकंटक पठार (म.प्र.) से होता है।")
        ),
        FlashcardItem(
            id = "fc_sci_1",
            category = FlashcardCategory.SCIENCE,
            difficulty = Difficulty.EASY,
            front = LocalizedText(
                "What is the chemical name of Vitamin B12 and which metal ion does it contain?",
                "విటమిన్ B12 రసాయన నామం ఏమిటి? ఇందులో ఉండే లోహ అయాన్ ఏది?",
                "विटामिन B12 का रासायनिक नाम क्या है और इसमें कौन सी धातु पाई जाती है?"
            ),
            back = LocalizedText(
                "Cyanocobalamin — contains Cobalt (Co). Essential for RBC formation and nervous system health.",
                "సయనోకోబాలమిన్ — కోబాల్ట్ (Co) కలిగి ఉంటుంది.",
                "सायनोकोबालामिन — इसमें कोबाल्ट (Co) होता है।"
            ),
            examTip = LocalizedText("Memorize Vitamins A (Retinol), B1 (Thiamine), C (Ascorbic Acid), D (Calciferol), K (Phylloquinone).", "విటమిన్ల రసాయన నామాలు SSC లో తరచూ అడుగుతారు.", "विटामिनों के रासायनिक नाम SSC में बार-बार आते हैं।")
        ),
        FlashcardItem(
            id = "fc_eco_1",
            category = FlashcardCategory.ECONOMICS,
            difficulty = Difficulty.MEDIUM,
            front = LocalizedText(
                "Which Five-Year Plan was based on the Mahalanobis Model prioritizing heavy industry?",
                "భారీ పరిశ్రమలకు ప్రాధాన్యత ఇచ్చిన మహలనోబిస్ నమూనాపై ఆధారపడిన పంచవర్ష ప్రణాళిక ఏది?",
                "भारी उद्योगों पर केंद्रित महालनोबिस मॉडल पर कौन सी पंचवर्षीय योजना आधारित थी?"
            ),
            back = LocalizedText(
                "Second Five-Year Plan (1956–1961). Steel plants at Bhilai, Durgapur & Rourkela were set up.",
                "రెండవ పంచవర్ష ప్రణాళిక (1956–1961). భిలాయ్, దుర్గాపూర్, రూర్కెలా ఉక్కు కర్మాగారాలు స్థాపించబడ్డాయి.",
                "द्वितीय पंचवर्षीय योजना (1956–1961)। भिलाई, दुर्गापुर व राउरकेला इस्पात संयंत्र बने।"
            ),
            examTip = LocalizedText("1st Plan (1951–56) = Harrod-Domar Model (Agriculture).", "మొదటి ప్రణాళిక = హారోడ్-డోమర్ నమూనా.", "प्रथम योजना = हैरोड-डोमर मॉडल (कृषि)।")
        ),
        FlashcardItem(
            id = "fc_math_1",
            category = FlashcardCategory.MATH_FORMULA,
            difficulty = Difficulty.MEDIUM,
            front = LocalizedText(
                "In a triangle, what is the relation between Inradius (r), Area (Δ), and Semi-perimeter (s)?",
                "త్రిభుజంలో అంతర్‌వ్యాసార్థం (r), వైశాల్యం (Δ), మరియు అర్ధ-చుట్టుకొలత (s) మధ్య సంబంధం ఏమిటి?",
                "त्रिभुज में अंतःत्रिज्या (r), क्षेत्रफल (Δ) और अर्ध-परिमाप (s) में क्या संबंध है?"
            ),
            back = LocalizedText(
                "r = Δ / s (for any triangle). For a right triangle: r = (p + b − h) / 2, and Circumradius R = h / 2.",
                "r = Δ / s. లంబకోణ త్రిభుజంలో r = (p + b − h) / 2 మరియు R = h / 2.",
                "r = Δ / s। समकोण त्रिभुज में r = (p + b − h) / 2 तथा परित्रिज्या R = h / 2।"
            ),
            examTip = LocalizedText("Saves 40 seconds in Tier II Mensuration & Geometry.", "టైర్ II జ్యామితిలో 40 సెకన్లు ఆదా చేస్తుంది.", "टियर II ज्यामिति में 40 सेकंड बचाता है।")
        ),
        FlashcardItem(
            id = "fc_reas_1",
            category = FlashcardCategory.REASONING_TRICK,
            difficulty = Difficulty.EASY,
            front = LocalizedText(
                "What is the angle between the hour hand and minute hand of a clock at H hours M minutes?",
                "గడియారంలో H గంటల M నిమిషాల వద్ద గంటల ముల్లు మరియు నిమిషాల ముల్లు మధ్య కోణం సూత్రం ఏమిటి?",
                "घड़ी में H बजकर M मिनट पर घंटे और मिनट की सुई के बीच कोण का सूत्र क्या है?"
            ),
            back = LocalizedText(
                "Angle θ = |30H − 5.5M| degrees (take 360° − θ if reflex angle is asked).",
                "కోణం θ = |30H − 5.5M| డిగ్రీలు.",
                "कोण θ = |30H − 5.5M| डिग्री।"
            ),
            examTip = LocalizedText("Example at 3:30 → |90 − 165| = 75°.", "ఉదాహరణ 3:30 → |90 − 165| = 75°.", "उदाहरण 3:30 → |90 − 165| = 75°।")
        ),
        FlashcardItem(
            id = "fc_eng_1",
            category = FlashcardCategory.ENGLISH_IDIOM,
            difficulty = Difficulty.EASY,
            front = LocalizedText(
                "What does the SSC favourite idiom 'Burn the midnight oil' mean?",
                "'Burn the midnight oil' అనే ఇడియమ్ అర్థం ఏమిటి?",
                "'Burn the midnight oil' मुहावरे का अर्थ क्या है?"
            ),
            back = LocalizedText(
                "To work or study late into the night with great dedication.",
                "రాత్రి పొద్దుపోయే వరకు ఎంతో శ్రద్ధతో చదవడం లేదా పని చేయడం.",
                "देर रात तक कड़ी मेहनत या पढ़ाई करना।"
            ),
            examTip = LocalizedText("Also know: 'Spill the beans' = reveal a secret.", "'Spill the beans' = రహస్యం బయటపెట్టడం.", "'Spill the beans' = रहस्य उजागर करना।")
        ),
        FlashcardItem(
            id = "fc_gk_1",
            category = FlashcardCategory.DAILY_GK,
            difficulty = Difficulty.EASY,
            front = LocalizedText(
                "Which Classical Dance form of India belongs to Andhra Pradesh?",
                "ఆంధ్రప్రదేశ్ రాష్ట్రానికి చెందిన భారతీయ శాస్త్రీయ నృత్యం ఏది?",
                "भारत का कौन सा शास्त्रीय नृत्य आंध्र प्रदेश राज्य से संबंधित है?"
            ),
            back = LocalizedText(
                "Kuchipudi (named after Kuchelapuram village, Krishna district). Key exponent: Vempati Chinna Satyam.",
                "కూచిపూడి (కృష్ణా జిల్లాలోని కూచిపూడి గ్రామం). ప్రముఖ గురువు: వెంపటి చినసత్యం.",
                "कुचिपुड़ी (आंध्र प्रदेश)। प्रमुख गुरु: वेम्पति चिन्ना सत्यम।"
            ),
            examTip = LocalizedText("Static GK Art & Culture contributes 2–3 questions per Tier I shift.", "స్టాటిక్ GK నుండి ప్రతి షిఫ్ట్‌లో 2–3 ప్రశ్నలు వస్తాయి.", "स्टैटिक GK कला व संस्कृति से प्रति शिफ्ट 2–3 प्रश्न आते हैं।")
        ),
        FlashcardItem(
            id = "fc_ca_1",
            category = FlashcardCategory.CURRENT_AFFAIRS,
            difficulty = Difficulty.MEDIUM,
            front = LocalizedText(
                "What is the constitutional body that recommends tax devolution between the Union and States in India?",
                "కేంద్రం మరియు రాష్ట్రాల మధ్య పన్నుల పంపిణీని సిఫార్సు చేసే రాజ్యాంగ సంస్థ ఏది?",
                "केंद्र और राज्यों के बीच कर बंटवारे की सिफारिश करने वाला संवैधानिक निकाय कौन सा है?"
            ),
            back = LocalizedText(
                "Finance Commission of India (Article 280). The 16th Finance Commission is chaired by Dr. Arvind Panagariya (2026–31 award period).",
                "భారత ఆర్థిక సంఘం (అధికరణ 280). 16వ ఆర్థిక సంఘం చైర్మన్: డా. అరవింద్ పనగారియా.",
                "भारत का वित्त आयोग (अनुच्छेद 280)। 16वें वित्त आयोग के अध्यक्ष डॉ. अरविंद पनगढ़िया हैं।"
            ),
            examTip = LocalizedText("16th Finance Commission terms & Article 280 are top Polity + CA overlap questions.", "16వ ఆర్థిక సంఘం & అధికరణ 280 అత్యంత ముఖ్యమైనవి.", "16वां वित्त आयोग और अनुच्छेद 280 प्रमुख संभावित प्रश्न हैं।")
        )
    )

    val vocabularyList: List<VocabItem> = listOf(
        VocabItem(
            id = "v_1",
            term = "Ubiquitous",
            pronunciation = "yoo-BIK-wi-tuhs",
            partOfSpeech = "Adjective",
            category = VocabCategory.DAILY_WORD,
            meaning = LocalizedText(
                "Present, appearing, or found everywhere at the same time.",
                "సర్వత్రా వ్యాపించి ఉన్న; ప్రతి చోటా కనిపించే.",
                "सर्वव्यापी; हर जगह उपस्थित।"
            ),
            synonyms = listOf("Omnipresent", "Pervasive", "Universal"),
            antonyms = listOf("Rare", "Scarce", "Sporadic"),
            example = "Digital payment QR codes have become ubiquitous across Indian markets."
        ),
        VocabItem(
            id = "v_2",
            term = "Ephemeral",
            pronunciation = "ih-FEM-er-uhl",
            partOfSpeech = "Adjective",
            category = VocabCategory.DAILY_WORD,
            meaning = LocalizedText(
                "Lasting for a very short period of time; transient.",
                "క్షణికమైన; చాలా తక్కువ కాలం ఉండే.",
                "क्षणभंगुर; अल्पकालिक।"
            ),
            synonyms = listOf("Transient", "Fleeting", "Evanescent"),
            antonyms = listOf("Permanent", "Enduring", "Perennial"),
            example = "Fame on social media is often ephemeral without sustained substance."
        ),
        VocabItem(
            id = "v_3",
            term = "Altruist",
            pronunciation = "AL-troo-ist",
            partOfSpeech = "Noun",
            category = VocabCategory.ONE_WORD,
            meaning = LocalizedText(
                "A person who is unselfishly concerned for the welfare of others (One-Word Substitution).",
                "ఇతరుల శ్రేయస్సు కోసం నిస్వార్థంగా కృషి చేసే వ్యక్తి (పరోపకారి).",
                "दूसरों के कल्याण के लिए निःस्वार्थ कार्य करने वाला व्यक्ति (परोपकारी)।"
            ),
            synonyms = listOf("Philanthropist", "Benefactor", "Humanitarian"),
            antonyms = listOf("Egoist", "Misanthrope", "Narcissist"),
            example = "She was revered as a true altruist who funded rural scholarships."
        ),
        VocabItem(
            id = "v_4",
            term = "Panacea",
            pronunciation = "pan-uh-SEE-uh",
            partOfSpeech = "Noun",
            category = VocabCategory.ONE_WORD,
            meaning = LocalizedText(
                "A universal remedy or cure for all diseases or difficulties (One-Word Substitution).",
                "అన్ని వ్యాధులు లేదా సమస్యలకు సర్వరోగ నివారిణి.",
                "सभी रोगों या समस्याओं का रामबाण इलाज।"
            ),
            synonyms = listOf("Cure-all", "Elixir", "Nostrum"),
            antonyms = listOf("Poison", "Bane"),
            example = "Technology alone is not a panacea for structural educational gaps."
        ),
        VocabItem(
            id = "v_5",
            term = "A Bolt from the Blue",
            pronunciation = "Idiom",
            partOfSpeech = "Idiom",
            category = VocabCategory.IDIOM,
            meaning = LocalizedText(
                "A sudden, completely unexpected and shocking event.",
                "ఊహించని విధంగా అకస్మాత్తుగా జరిగే షాకింగ్ సంఘటన.",
                "अचानक और पूरी तरह अप्रत्याशित घटना (आकस्मिक आघात)।"
            ),
            synonyms = listOf("Unexpected shock", "Sudden surprise"),
            antonyms = listOf("Foreseen event", "Expected outcome"),
            example = "The sudden resignation of the director came as a bolt from the blue."
        ),
        VocabItem(
            id = "v_6",
            term = "Call off",
            pronunciation = "kawl awf",
            partOfSpeech = "Phrasal Verb",
            category = VocabCategory.PHRASAL_VERB,
            meaning = LocalizedText(
                "To cancel a planned event or activity.",
                "ముందుగా నిర్ణయించిన కార్యక్రమాన్ని రద్దు చేయడం.",
                "किसी निर्धारित कार्यक्रम को रद्द करना।"
            ),
            synonyms = listOf("Cancel", "Abort", "Scrap"),
            antonyms = listOf("Continue", "Proceed", "Carry on"),
            example = "The outdoor athletics meet was called off due to torrential rain."
        ),
        VocabItem(
            id = "v_7",
            term = "Accommodate",
            pronunciation = "uh-KOM-uh-dayt",
            partOfSpeech = "Spelling Trap",
            category = VocabCategory.SPELLING,
            meaning = LocalizedText(
                "Double 'C' and Double 'M' — Frequently tested SSC CGL spelling correction word.",
                "రెండు 'C' లు మరియు రెండు 'M' లు — SSC స్పెల్లింగ్ ప్రశ్నల్లో తరచూ వస్తుంది.",
                "दो 'C' और दो 'M' — SSC वर्तनी सुधार में बार-बार पूछा जाता है।"
            ),
            synonyms = listOf("House", "Lodge", "Adapt"),
            antonyms = listOf("Displace", "Refuse"),
            example = "Watch out for double letters: A-C-C-O-M-M-O-D-A-T-E (also Committee, Millennium, Bureaucracy)."
        ),
        VocabItem(
            id = "v_8",
            term = "Meticulous",
            pronunciation = "muh-TIK-yoo-luhs",
            partOfSpeech = "Adjective",
            category = VocabCategory.DAILY_WORD,
            meaning = LocalizedText(
                "Showing great attention to detail; very careful and precise.",
                "ప్రతి సూక్ష్మ విషయాన్ని ఎంతో జాగ్రత్తగా మరియు ఖచ్చితంగా పరిశీలించే.",
                "अति सावधान और सूक्ष्म विवरणों पर ध्यान देने वाला।"
            ),
            synonyms = listOf("Scrupulous", "Fastidious", "Thorough"),
            antonyms = listOf("Careless", "Sloppy", "Negligent"),
            example = "Meticulous revision of previous-year papers builds unshakable accuracy."
        )
    )

    val currentAffairs: List<CurrentAffairItem> = listOf(
        CurrentAffairItem(
            id = "ca_1",
            category = "Economy & Polity",
            publicationDate = "2026 Briefing",
            title = LocalizedText(
                "16th Finance Commission Recommendations (2026–2031 Award Period)",
                "16వ ఆర్థిక సంఘం సిఫార్సులు (2026–2031 కాలం)",
                "16वें वित्त आयोग की सिफारिशें (2026–2031 अवधि)"
            ),
            summary = LocalizedText(
                "Constituted under Article 280 and chaired by Dr. Arvind Panagariya, the 16th Finance Commission governs vertical and horizontal tax devolution between the Union and States for the five-year cycle starting April 1, 2026.",
                "అధికరణ 280 కింద డా. అరవింద్ పనగారియా అధ్యక్షతన ఏర్పడిన 16వ ఆర్థిక సంఘం 2026–31 కాలానికి కేంద్ర-రాష్ట్ర పన్నుల పంపిణీని నిర్దేశిస్తుంది.",
                "अनुच्छेद 280 के तहत डॉ. अरविंद पनगढ़िया की अध्यक्षता में गठित 16वां वित्त आयोग 2026–31 के लिए कर बंटवारे की रूपरेखा तय करता है।"
            ),
            sscRelevance = LocalizedText(
                "High Yield: Article 280, Chairman name, Disaster Management financing & Finance Commission composition.",
                "పరీక్ష ప్రాముఖ్యత: అధికరణ 280, చైర్మన్ పేరు మరియు పన్నుల పంపిణీ సూత్రాలు.",
                "परीक्षा महत्व: अनुच्छेद 280, अध्यक्ष का नाम और कर वितरण मानदंड।"
            ),
            sourceName = "Press Information Bureau (PIB)",
            sourceUrl = "https://pib.gov.in"
        ),
        CurrentAffairItem(
            id = "ca_2",
            category = "Science & Space",
            publicationDate = "2026 Briefing",
            title = LocalizedText(
                "ISRO Gaganyaan Human Spaceflight & Bharatiya Antariksh Station Roadmap",
                "ఇస్రో గగన్‌యాన్ మానవ సహిత అంతరిక్ష యాత్ర & భారతీయ అంతరిక్ష కేంద్రం",
                "इसरो गगनयान मानव अंतरिक्ष उड़ान और भारतीय अंतरिक्ष स्टेशन रोडमैप"
            ),
            summary = LocalizedText(
                "India's Gaganyaan programme advances crewed orbital capabilities using the human-rated LVM3 (HLVM3) launch vehicle, alongside long-term milestones for the Bharatiya Antariksh Station (first module targeted 2028) and Chandrayaan-4 sample return.",
                "HLVM3 రాకెట్‌తో గగన్‌యాన్ మిషన్, 2028 నాటికి భారతీయ అంతరిక్ష కేంద్రం తొలి మాడ్యూల్ మరియు చంద్రయాన్-4 లక్ష్యాలతో ఇస్రో ముందుకు సాగుతోంది.",
                "HLVM3 प्रक्षेपण यान के साथ गगनयान मिशन, भारतीय अंतरिक्ष स्टेशन और चंद्रयान-4 इसरो के प्रमुख आगामी मील के पत्थर हैं।"
            ),
            sscRelevance = LocalizedText(
                "High Yield: Launch vehicles (LVM3, PSLV, SSLV), ISRO centres (VSSC, SDSC Sriharikota) & mission objectives.",
                "పరీక్ష ప్రాముఖ్యత: LVM3 రాకెట్, శ్రీహరికోట SDSC & మిషన్ లక్ష్యాలు.",
                "परीक्षा महत्व: प्रक्षेपण यान (LVM3, SSLV) और इसरो केंद्र।"
            ),
            sourceName = "ISRO Official Portal",
            sourceUrl = "https://www.isro.gov.in"
        ),
        CurrentAffairItem(
            id = "ca_3",
            category = "Government Schemes",
            publicationDate = "2026 Briefing",
            title = LocalizedText(
                "PM Surya Ghar: Muft Bijli Yojana & Renewable Energy Expansion",
                "పిఎం సూర్య ఘర్: ఉచిత విద్యుత్ యోజన & పునరుత్పాదక ఇంధనం",
                "पीएम सूर्य घर: मुफ्त बिजली योजना और नवीकरणीय ऊर्जा विस्तार"
            ),
            summary = LocalizedText(
                "Aims to install rooftop solar systems across 1 crore households with up to 300 units of free electricity per month and direct bank subsidies via the Ministry of New and Renewable Energy (MNRE).",
                "కోటి గృహాలకు రూఫ్‌టాప్ సోలార్ ద్వారా నెలకు 300 యూనిట్ల వరకు ఉచిత విద్యుత్ మరియు సబ్సిడీ అందించే MNRE పథకం.",
                "1 करोड़ घरों में रूफटॉप सोलर लगाकर प्रति माह 300 यूनिट तक मुफ्त बिजली प्रदान करने की MNRE योजना।"
            ),
            sscRelevance = LocalizedText(
                "High Yield: Implementing Ministry (MNRE), target households (1 crore) & subsidy slabs.",
                "పరీక్ష ప్రాముఖ్యత: అమలు చేసే మంత్రిత్వ శాఖ (MNRE) & లక్ష్య గృహాల సంఖ్య.",
                "परीक्षा महत्व: नोडल मंत्रालय (MNRE) और लक्ष्य संख्या।"
            ),
            sourceName = "MyGov / MNRE Official",
            sourceUrl = "https://pmsuryaghar.gov.in"
        ),
        CurrentAffairItem(
            id = "ca_4",
            category = "Awards & Sports",
            publicationDate = "2026 Briefing",
            title = LocalizedText(
                "Major Dhyan Chand Khel Ratna & National Sports Awards Revision",
                "మేజర్ ధ్యాన్ చంద్ ఖేల్ రత్న & జాతీయ క్రీడా పురస్కారాలు",
                "मेजर ध्यानचंद खेल रत्न और राष्ट्रीय खेल पुरस्कार"
            ),
            summary = LocalizedText(
                "India's highest sporting honour, renamed after hockey legend Major Dhyan Chand in 2021, is presented annually by the Ministry of Youth Affairs and Sports alongside Arjuna and Dronacharya Awards.",
                "భారతదేశ అత్యున్నత క్రీడా పురస్కారం మేజర్ ధ్యాన్ చంద్ ఖేల్ రత్న, అర్జున మరియు ద్రోణాచార్య పురస్కారాలను కేంద్ర క్రీడా మంత్రిత్వ శాఖ ప్రదానం చేస్తుంది.",
                "भारत का सर्वोच्च खेल सम्मान मेजर ध्यानचंद खेल रत्न युवा कार्यक्रम और खेल मंत्रालय द्वारा प्रतिवर्ष प्रदान किया जाता है।"
            ),
            sscRelevance = LocalizedText(
                "High Yield: Awardee-Sport matching, Arjuna Award inception year (1961) & Dronacharya Award (1985).",
                "పరీక్ష ప్రాముఖ్యత: విజేతలు-క్రీడలు, అర్జున అవార్డు (1961), ద్రోణాచార్య అవార్డు (1985).",
                "परीक्षा महत्व: विजेता-खेल मिलान, अर्जुन पुरस्कार (1961) व द्रोणाचार्य (1985)।"
            ),
            sourceName = "Ministry of Youth Affairs & Sports",
            sourceUrl = "https://yas.nic.in"
        )
    )

    val officialNotifications: List<OfficialNotificationItem> = listOf(
        OfficialNotificationItem(
            id = "not_1",
            category = "Official Portal",
            title = LocalizedText(
                "SSC New Official Website & One-Time Registration (OTR) Mandatory",
                "SSC కొత్త అధికారిక వెబ్‌సైట్ & వన్-టైమ్ రిజిస్ట్రేషన్ (OTR) తప్పనిసరి",
                "SSC नई आधिकारिक वेबसाइट और वन-टाइम रजिस्ट्रेशन (OTR) अनिवार्य"
            ),
            summary = LocalizedText(
                "All SSC CGL applications, admit cards, answer keys, and official notices are published exclusively on the new Staff Selection Commission portal (ssc.gov.in). Candidates must complete OTR on ssc.gov.in before applying.",
                "అన్ని SSC CGL దరఖాస్తులు, అడ్మిట్ కార్డులు మరియు నోటీసులు కొత్త ssc.gov.in పోర్టల్‌లో మాత్రమే విడుదల అవుతాయి. దరఖాస్తుకు ముందు OTR పూర్తి చేయాలి.",
                "सभी SSC CGL आवेदन, प्रवेश पत्र और आधिकारिक सूचनाएं केवल नए पोर्टल ssc.gov.in पर प्रकाशित होती हैं। आवेदन से पहले OTR अनिवार्य है।"
            ),
            publicationDate = "Active Policy • Verify live dates on ssc.gov.in",
            sourceName = "Staff Selection Commission (ssc.gov.in)",
            sourceUrl = "https://ssc.gov.in",
            verificationStatus = VerificationStatus.VERIFIED_OFFICIAL,
            examCycle = "SSC CGL Current Pattern"
        ),
        OfficialNotificationItem(
            id = "not_2",
            category = "Exam Pattern",
            title = LocalizedText(
                "Revised Two-Tier SSC CGL Selection Scheme (Tier I Qualifying, Merit on Tier II)",
                "సవరించిన రెండు-దశల SSC CGL ఎంపిక విధానం (టైర్ II ఆధారంగా మెరిట్)",
                "संशोधित दो-स्तरीय SSC CGL चयन योजना (टियर II के आधार पर मेरिट)"
            ),
            summary = LocalizedText(
                "Tier I (100 Q, 200 Marks, 60 mins, −0.50 negative) is strictly qualifying. Final merit is determined purely by Tier II Paper I (Section I: Math + Reasoning 180M; Section II: English + GA 210M = 390 Marks total) plus qualifying Computer Knowledge (60M) and DEST.",
                "టైర్ I (200 మార్కులు) కేవలం క్వాలిఫైయింగ్ మాత్రమే. తుది మెరిట్ పూర్తిగా టైర్ II పేపర్ I (390 మార్కులు) మరియు కంప్యూటర్ + DEST అర్హతపై ఆధారపడుతుంది.",
                "टियर I (200 अंक) केवल अर्हक है। अंतिम मेरिट पूर्णतः टियर II पेपर I (390 अंक) तथा कंप्यूटर व DEST अर्हता पर आधारित है।"
            ),
            publicationDate = "Verified Official Scheme",
            sourceName = "SSC CGL Official Examination Notice",
            sourceUrl = "https://ssc.gov.in",
            verificationStatus = VerificationStatus.VERIFIED_OFFICIAL,
            examCycle = "Revised Tier I & II"
        ),
        OfficialNotificationItem(
            id = "not_3",
            category = "Calendar Check",
            title = LocalizedText(
                "Live Examination Calendar, Admit Cards & Cut-off Releases",
                "తాజా పరీక్ష క్యాలెండర్, అడ్మిట్ కార్డులు & కటాఫ్ వివరాలు",
                "नवीनतम परीक्षा कैलेंडर, प्रवेश पत्र और कटऑफ अपडेट"
            ),
            summary = LocalizedText(
                "Note: This offline-first app never fabricates unannounced exam dates. Always confirm active application windows, shift timings, and final vacancies directly on ssc.gov.in → Notice Board.",
                "గమనిక: ఈ యాప్ ఎప్పుడూ ఊహాజనిత పరీక్ష తేదీలను చూపదు. ఖచ్చితమైన తేదీల కోసం ఎల్లప్పుడూ ssc.gov.in నోటీసు బోర్డును తనిఖీ చేయండి.",
                "नोट: यह ऐप कभी भी काल्पनिक परीक्षा तिथियां नहीं दिखाता। सटीक तिथियों के लिए सदैव ssc.gov.in नोटिस बोर्ड की जांच करें।"
            ),
            publicationDate = "Transparency Notice",
            sourceName = "SSC Notice Board",
            sourceUrl = "https://ssc.gov.in",
            verificationStatus = VerificationStatus.REFERENCE_SUMMARY,
            examCycle = "Verify Directly"
        )
    )

    val careerPosts: List<CareerPostItem> = listOf(
        CareerPostItem(
            id = "post_aso_css",
            postName = "Assistant Section Officer (ASO)",
            department = "Central Secretariat Service (CSS)",
            groupClassification = "Group 'B' Non-Gazetted",
            payLevel = "Level 7",
            payScale = "₹44,900 – ₹1,42,400 (GP ₹4600)",
            ageLimit = "20 – 30 Years (Relaxation as per rules)",
            physicalStandard = "No physical test; CPT Higher Standard required",
            postingProfile = "Lifelong posting in New Delhi (Central Ministries)",
            promotionPath = "ASO → Section Officer (Gazetted) → Under Secretary → Deputy Secretary",
            workProfile = "Policy drafting, parliamentary questions, inter-ministerial coordination, 5-day work week.",
            recruitmentCycle = "SSC CGL Standard Eligibility (Verify annual notice)"
        ),
        CareerPostItem(
            id = "post_iti",
            postName = "Inspector of Income Tax",
            department = "CBDT (Ministry of Finance)",
            groupClassification = "Group 'C' (Level 7 Pay)",
            payLevel = "Level 7",
            payScale = "₹44,900 – ₹1,42,400 (GP ₹4600)",
            ageLimit = "18 – 30 Years",
            physicalStandard = "No physical test required",
            postingProfile = "Zone-based all-India posting (Assessment & Non-Assessment wings)",
            promotionPath = "Income Tax Inspector → Income Tax Officer (ITO, Gazetted) → ACIT → DCIT",
            workProfile = "Tax assessment, scrutiny, TDS monitoring, investigation raids, and revenue recovery.",
            recruitmentCycle = "SSC CGL Standard Eligibility"
        ),
        CareerPostItem(
            id = "post_gst",
            postName = "Inspector (CGST & Central Excise)",
            department = "CBIC (Ministry of Finance)",
            groupClassification = "Group 'B' Non-Gazetted",
            payLevel = "Level 7",
            payScale = "₹44,900 – ₹1,42,400 (GP ₹4600)",
            ageLimit = "18 – 30 Years",
            physicalStandard = "Height: 157.5 cm (M) / 152 cm (F); Walking 1600m (15m) & Cycling 8km (30m); CPT mandatory",
            postingProfile = "All-India Commissionerates (Urban & Industrial hubs); Khaki uniform with 3 stars",
            promotionPath = "Inspector → Superintendent (Gazetted) → Assistant Commissioner → Deputy Commissioner",
            workProfile = "GST compliance, anti-evasion intelligence, audit, and preventive enforcement.",
            recruitmentCycle = "SSC CGL Standard Eligibility"
        ),
        CareerPostItem(
            id = "post_mea",
            postName = "Assistant Section Officer (MEA)",
            department = "Ministry of External Affairs",
            groupClassification = "Group 'B' Non-Gazetted",
            payLevel = "Level 7",
            payScale = "₹44,900 – ₹1,42,400 + Foreign Allowances abroad",
            ageLimit = "20 – 30 Years",
            physicalStandard = "No physical test; CPT Higher Standard required",
            postingProfile = "Rotational postings in New Delhi HQ and Indian Embassies / Missions worldwide",
            promotionPath = "ASO → Section Officer → Under Secretary (IFS B) → Counsellor",
            workProfile = "Diplomatic correspondence, consular operations, international delegations, and embassy administration.",
            recruitmentCycle = "SSC CGL Standard Eligibility"
        ),
        CareerPostItem(
            id = "post_cbi",
            postName = "Sub-Inspector (CBI)",
            department = "Central Bureau of Investigation",
            groupClassification = "Group 'B' Non-Gazetted",
            payLevel = "Level 7",
            payScale = "₹44,900 – ₹1,42,400 + Special Incentive Allowance",
            ageLimit = "20 – 30 Years",
            physicalStandard = "Height: 165 cm (M) / 150 cm (F); Vision & Medical fitness strictly evaluated",
            postingProfile = "All-India field & headquarters postings with dynamic travel",
            promotionPath = "Sub-Inspector → Inspector → DSP → Additional SP",
            workProfile = "High-profile anti-corruption, economic offences, and special crime investigations.",
            recruitmentCycle = "SSC CGL Standard Eligibility"
        ),
        CareerPostItem(
            id = "post_auditor",
            postName = "Auditor (CAG / CGDA)",
            department = "Comptroller & Auditor General of India",
            groupClassification = "Group 'C'",
            payLevel = "Level 5",
            payScale = "₹29,200 – ₹92,300 (GP ₹2800)",
            ageLimit = "18 – 27 Years",
            physicalStandard = "No physical test",
            postingProfile = "State capitals & major district audit offices; strong work-life balance",
            promotionPath = "Auditor → Senior Auditor (Level 6) → Assistant Audit Officer (Level 8 via SAS exam)",
            workProfile = "Auditing government departments, public sector expenditure, and preparing compliance reports.",
            recruitmentCycle = "SSC CGL Standard Eligibility"
        ),
        CareerPostItem(
            id = "post_ta",
            postName = "Tax Assistant (CBDT / CBIC)",
            department = "CBDT / CBIC (Ministry of Finance)",
            groupClassification = "Group 'C'",
            payLevel = "Level 4",
            payScale = "₹25,500 – ₹81,100 (GP ₹2400)",
            ageLimit = "18 – 27 Years",
            physicalStandard = "Higher DEST typing accuracy required (5% error max UR)",
            postingProfile = "All-India Income Tax / GST offices with fast internal promotion scope",
            promotionPath = "Tax Assistant → Senior Tax Assistant → Office Superintendent / Inspector (via Departmental Exam)",
            workProfile = "Tax data processing, assessment support, digital records, and taxpayer grievance handling.",
            recruitmentCycle = "SSC CGL Standard Eligibility"
        )
    )

    val destPassages: List<DestPassage> = listOf(
        DestPassage(
            id = "dest_1",
            title = "Digital Governance & Public Infrastructure (Easy)",
            difficulty = Difficulty.EASY,
            targetMinutes = 3,
            targetKeystrokes = 420,
            text = "India has built a robust digital public infrastructure that empowers citizens across urban and rural regions. Transparent online services reduce delays, strengthen accountability, and improve access to education, banking, and healthcare. Consistent daily typing practice builds steady rhythm, finger accuracy, and calm focus during the Tier II examination."
        ),
        DestPassage(
            id = "dest_2",
            title = "Constitutional Democracy & Federal Balance (Moderate)",
            difficulty = Difficulty.MEDIUM,
            targetMinutes = 4,
            targetKeystrokes = 540,
            text = "The Constitution of India establishes a sovereign, socialist, secular, and democratic republic with a delicate balance between Union authority and State autonomy. Independent institutions such as the Election Commission, the Supreme Court, and the Comptroller and Auditor General uphold institutional integrity. Careful reading of punctuation, capitalization, and spacing helps candidates maintain an error rate below five percent."
        ),
        DestPassage(
            id = "dest_3",
            title = "Economic Growth, Fiscal Discipline & Taxation (Advanced)",
            difficulty = Difficulty.HARD,
            targetMinutes = 5,
            targetKeystrokes = 620,
            text = "Sustainable macroeconomic expansion depends on disciplined fiscal policy, resilient manufacturing supply chains, and broad-based tax compliance. Following the introduction of the Goods and Services Tax in July 2017, interstate logistics gained remarkable efficiency by replacing fragmented indirect levies with a unified national market. Data entry officers must verify numerical figures, hyphenated terms, and exact spelling without sacrificing typing speed."
        )
    )
}
