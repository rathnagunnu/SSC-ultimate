package com.example.data.content

import com.example.data.model.Difficulty
import com.example.data.model.ExamQuestion
import com.example.data.model.ExamTier
import com.example.data.model.LocalizedText
import com.example.data.model.MockTestTemplate
import com.example.data.model.QuestionFormat
import com.example.data.model.VerificationStatus

object SscQuestionBank {

    val questions: List<ExamQuestion> = listOf(
        // --- QUANTITATIVE APTITUDE ---
        ExamQuestion(
            id = "q_quant_1",
            subjectId = "quant",
            chapterName = "Number System",
            topicId = "quant_num_div",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "If an 8-digit number 789x531y is divisible by 72, what is the value of (5x − 3y)?",
                "8-అంకెల సంఖ్య 789x531y అనేది 72 చే భాగించబడితే, (5x − 3y) విలువ ఎంత?",
                "यदि 8-अंकीय संख्या 789x531y, 72 से विभाज्य है, तो (5x − 3y) का मान क्या है?"
            ),
            options = listOf(
                LocalizedText("−1", "−1", "−1"),
                LocalizedText("1", "1", "1"),
                LocalizedText("2", "2", "2"),
                LocalizedText("−2", "−2", "−2")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "72 = 8 × 9. Last 3 digits '31y' divisible by 8 gives y = 2 (312 ÷ 8 = 39). Digit sum = 35 + x must be divisible by 9 → x = 1. Hence 5(1) − 3(2) = −1.",
                "72 = 8 × 9. చివరి 3 అంకెలు 312, 8 చే భాగించబడతాయి (y = 2). అంకెల మొత్తం 35 + x = 36 (x = 1). 5(1) − 3(2) = −1.",
                "72 = 8 × 9। अंतिम 3 अंक 312, 8 से विभाज्य हैं (y = 2)। अंकों का योग 35 + x = 36 (x = 1)। अतः 5(1) − 3(2) = −1।"
            ),
            isPyq = true,
            examYear = 2023,
            shift = "Shift 2 (July 2023)",
            source = "SSC CGL Tier I Official Answer Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_quant_2",
            subjectId = "quant",
            chapterName = "Profit & Loss",
            topicId = "quant_pct_pl",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "A shopkeeper marks his goods 25% above cost price and allows a 10% discount. What is his net profit percentage?",
                "ఒక దుకాణదారుడు కొన్న ధర కంటే 25% ఎక్కువగా ప్రకటిత ధరను ఉంచి 10% డిస్కౌంట్ ఇస్తే, అతని నికర లాభం శాతం ఎంత?",
                "एक दुकानदार क्रय मूल्य से 25% अधिक अंकित करता है और 10% की छूट देता है। उसका शुद्ध लाभ प्रतिशत क्या है?"
            ),
            options = listOf(
                LocalizedText("12.5%", "12.5%", "12.5%"),
                LocalizedText("15%", "15%", "15%"),
                LocalizedText("10.5%", "10.5%", "10.5%"),
                LocalizedText("13.5%", "13.5%", "13.5%")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "Successive change = +25 − 10 − (25 × 10)/100 = 15 − 2.5 = 12.5% profit.",
                "వరుస మార్పు = 25 − 10 − (25×10)/100 = 12.5% లాభం.",
                "क्रमागत परिवर्तन = 25 − 10 − (25×10)/100 = 12.5% लाभ।"
            ),
            isPyq = true,
            examYear = 2024,
            shift = "Shift 1 (Sept 2024)",
            source = "SSC CGL Tier I Official Answer Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_quant_3",
            subjectId = "quant",
            chapterName = "Algebra",
            topicId = "quant_alg_trig",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "If x + 1/x = 5, what is the value of x³ + 1/x³?",
                "x + 1/x = 5 అయితే, x³ + 1/x³ విలువ ఎంత?",
                "यदि x + 1/x = 5 है, तो x³ + 1/x³ का मान क्या होगा?"
            ),
            options = listOf(
                LocalizedText("125", "125", "125"),
                LocalizedText("110", "110", "110"),
                LocalizedText("115", "115", "115"),
                LocalizedText("140", "140", "140")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "Using identity x³ + 1/x³ = k³ − 3k = 5³ − 3(5) = 125 − 15 = 110.",
                "సూత్రం k³ − 3k = 5³ − 3(5) = 125 − 15 = 110.",
                "सर्वसमिका k³ − 3k = 125 − 15 = 110।"
            ),
            isPyq = true,
            examYear = 2023,
            shift = "Tier II Paper I",
            source = "SSC CGL Tier II Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_quant_4",
            subjectId = "quant",
            chapterName = "Trigonometry",
            topicId = "quant_alg_trig",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.HARD,
            prompt = LocalizedText(
                "If sec θ + tan θ = 4, what is the value of sec θ?",
                "sec θ + tan θ = 4 అయితే, sec θ విలువ ఎంత?",
                "यदि sec θ + tan θ = 4 है, तो sec θ का मान क्या है?"
            ),
            options = listOf(
                LocalizedText("17/8", "17/8", "17/8"),
                LocalizedText("15/8", "15/8", "15/8"),
                LocalizedText("17/4", "17/4", "17/4"),
                LocalizedText("9/4", "9/4", "9/4")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "Since sec²θ − tan²θ = 1, sec θ − tan θ = 1/4. Adding both: 2 sec θ = 4 + 1/4 = 17/4 → sec θ = 17/8.",
                "sec θ − tan θ = 1/4. రెండింటినీ కూడితే 2 sec θ = 17/4 → sec θ = 17/8.",
                "sec θ − tan θ = 1/4। दोनों जोड़ने पर 2 sec θ = 17/4 → sec θ = 17/8।"
            ),
            isPyq = true,
            examYear = 2022,
            shift = "Shift 3 (Dec 2022)",
            source = "SSC CGL Tier I Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_quant_5",
            subjectId = "quant",
            chapterName = "Compound Interest",
            topicId = "quant_pct_pl",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.EASY,
            prompt = LocalizedText(
                "The difference between Compound Interest and Simple Interest on ₹10,000 at 10% per annum for 2 years is:",
                "₹10,000 పై సంవత్సరానికి 10% వడ్డీ రేటుతో 2 సంవత్సరాల చక్రవడ్డీ మరియు సాధారణ వడ్డీ మధ్య భేదం ఎంత?",
                "₹10,000 पर 10% वार्षिक दर से 2 वर्ष के चक्रवृद्धि ब्याज और साधारण ब्याज का अंतर है:"
            ),
            options = listOf(
                LocalizedText("₹100", "₹100", "₹100"),
                LocalizedText("₹120", "₹120", "₹120"),
                LocalizedText("₹200", "₹200", "₹200"),
                LocalizedText("₹50", "₹50", "₹50")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "For 2 years, CI − SI = P × (R/100)² = 10000 × (10/100)² = 10000 × 0.01 = ₹100.",
                "CI − SI = P × (R/100)² = 10000 × (1/100) = ₹100.",
                "CI − SI = P × (R/100)² = 10000 × 1/100 = ₹100।"
            ),
            isPyq = false,
            source = "SSC CGL Ultimate Curated Practice Bank",
            verificationStatus = VerificationStatus.PRACTICE_ORIGINAL
        ),

        // --- GENERAL INTELLIGENCE & REASONING ---
        ExamQuestion(
            id = "q_reas_1",
            subjectId = "reasoning",
            chapterName = "Syllogism",
            topicId = "reas_syllogism",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.EASY,
            prompt = LocalizedText(
                "Statements: All roses are flowers. Some flowers are red.\nConclusions: (I) Some roses are red. (II) Some red are flowers.",
                "వాక్యాలు: అన్ని గులాబీలు పువ్వులు. కొన్ని పువ్వులు ఎరుపు.\nనిర్ణయాలు: (I) కొన్ని గులాబీలు ఎరుపు. (II) కొన్ని ఎరుపు పువ్వులు.",
                "कथन: सभी गुलाब फूल हैं। कुछ फूल लाल हैं।\nनिष्कर्ष: (I) कुछ गुलाब लाल हैं। (II) कुछ लाल फूल हैं।"
            ),
            options = listOf(
                LocalizedText("Only Conclusion I follows", "నిర్ణయం I మాత్రమే సరైనది", "केवल निष्कर्ष I अनुसरण करता है"),
                LocalizedText("Only Conclusion II follows", "నిర్ణయం II మాత్రమే సరైనది", "केवल निष्कर्ष II अनुसरण करता है"),
                LocalizedText("Both I and II follow", "I మరియు II రెండూ సరైనవి", "I और II दोनों अनुसरण करते हैं"),
                LocalizedText("Neither I nor II follows", "ఏదీ సరైనది కాదు", "न तो I और न ही II अनुसरण करता है")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "Middle term 'flowers' has value 50 in both statements, so no definite connection between roses and red (I False). 'Some flowers are red' directly implies 'Some red are flowers' (II True).",
                "'పువ్వులు' రెండు వాక్యాల్లో 50 కాబట్టి I తప్పు. 'కొన్ని పువ్వులు ఎరుపు' నుండి II నేరుగా నిజం.",
                "'फूल' दोनों में 50 है अतः I असत्य है। 'कुछ फूल लाल हैं' से II प्रत्यक्ष सत्य है।"
            ),
            isPyq = true,
            examYear = 2024,
            shift = "Shift 2 (Sept 2024)",
            source = "SSC CGL Tier I Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_reas_2",
            subjectId = "reasoning",
            chapterName = "Number Series",
            topicId = "reas_syllogism",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "Find the next number in the series: 7, 15, 31, 63, 127, ?",
                "ఈ శ్రేణిలో తర్వాతి సంఖ్యను కనుగొనండి: 7, 15, 31, 63, 127, ?",
                "श्रृंखला में अगली संख्या ज्ञात करें: 7, 15, 31, 63, 127, ?"
            ),
            options = listOf(
                LocalizedText("254", "254", "254"),
                LocalizedText("255", "255", "255"),
                LocalizedText("245", "245", "245"),
                LocalizedText("256", "256", "256")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "Pattern is (×2 + 1): 7×2+1=15, 15×2+1=31, 31×2+1=63, 63×2+1=127, 127×2+1 = 255 (also 2ⁿ − 1).",
                "నమూనా (×2 + 1): 127 × 2 + 1 = 255.",
                "पैटर्न (×2 + 1) है: 127 × 2 + 1 = 255।"
            ),
            isPyq = true,
            examYear = 2023,
            shift = "Shift 1 (July 2023)",
            source = "SSC CGL Tier I Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_reas_3",
            subjectId = "reasoning",
            chapterName = "Coding-Decoding",
            topicId = "reas_syllogism",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "In a certain code language, 'INDIA' is coded as '95491' (using digital sum of alphabet positions). How is 'DELHI' coded?",
                "ఒక కోడ్ భాషలో 'INDIA' ను '95491' గా రాస్తే, 'DELHI' ని ఎలా రాస్తారు?",
                "किसी कूट भाषा में 'INDIA' को '95491' लिखा जाता है, तो 'DELHI' को कैसे लिखा जाएगा?"
            ),
            options = listOf(
                LocalizedText("45389", "45389", "45389"),
                LocalizedText("45289", "45289", "45289"),
                LocalizedText("45379", "45379", "45379"),
                LocalizedText("46389", "46389", "46389")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "D=4, E=5, L=12→(1+2)=3, H=8, I=9 → 45389.",
                "D=4, E=5, L=12(1+2=3), H=8, I=9 → 45389.",
                "D=4, E=5, L=12→1+2=3, H=8, I=9 → 45389।"
            ),
            isPyq = false,
            source = "SSC CGL Ultimate Curated Practice Bank",
            verificationStatus = VerificationStatus.PRACTICE_ORIGINAL
        ),

        // --- ENGLISH LANGUAGE & COMPREHENSION ---
        ExamQuestion(
            id = "q_eng_1",
            subjectId = "english",
            chapterName = "Grammar — Error Spotting",
            topicId = "eng_sva_voice",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "Identify the grammatically correct sentence:",
                "వ్యాకరణపరంగా సరైన వాక్యాన్ని గుర్తించండి:",
                "व्याकरण की दृष्टि से सही वाक्य पहचानें:"
            ),
            options = listOf(
                LocalizedText("Neither the captain nor the players was ready.", "Neither the captain nor the players was ready.", "Neither the captain nor the players was ready."),
                LocalizedText("Neither the captain nor the players were ready.", "Neither the captain nor the players were ready.", "Neither the captain nor the players were ready."),
                LocalizedText("Neither the captain or the players were ready.", "Neither the captain or the players were ready.", "Neither the captain or the players were ready."),
                LocalizedText("Neither the captain nor the players is ready.", "Neither the captain nor the players is ready.", "Neither the captain nor the players is ready.")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "With 'Neither...nor', the verb agrees with the nearest subject ('the players' — plural), hence 'were ready'.",
                "'Neither...nor' లో క్రియ సమీప సబ్జెక్ట్ ('the players' — బహువచనం) ప్రకారం 'were' వస్తుంది.",
                "'Neither...nor' में क्रिया निकटतम कर्ता ('the players' — बहुवचन) के अनुसार 'were' होगी।"
            ),
            isPyq = true,
            examYear = 2023,
            shift = "Shift 3 (July 2023)",
            source = "SSC CGL Tier I Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_eng_2",
            subjectId = "english",
            chapterName = "Idioms & Phrases",
            topicId = "eng_sva_voice",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.EASY,
            prompt = LocalizedText(
                "Select the most appropriate meaning of the idiom: 'To bite the bullet'",
                "'To bite the bullet' అనే ఇడియమ్ యొక్క సరైన అర్థాన్ని ఎంచుకోండి:",
                "मुहावरे 'To bite the bullet' का सबसे उपयुक्त अर्थ चुनें:"
            ),
            options = listOf(
                LocalizedText("To accept a difficult or unpleasant situation with courage", "కష్టమైన పరిస్థితిని ధైర్యంగా ఎదుర్కోవడం", "कठिन परिस्थिति का साहसपूर्वक सामना करना"),
                LocalizedText("To act recklessly without planning", "ప్రణాళిక లేకుండా వ్యవహరించడం", "बिना योजना के कार्य करना"),
                LocalizedText("To avoid responsibility", "బాధ్యత నుండి తప్పించుకోవడం", "जिम्मेदारी से बचना"),
                LocalizedText("To speak harshly to someone", "కఠినంగా మాట్లాడటం", "कटु वचन बोलना")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "'Bite the bullet' means to endure a painful or inevitable difficult task bravely without hesitation.",
                "'Bite the bullet' అంటే కష్టమైన పనిని ధైర్యంగా స్వీకరించి పూర్తి చేయడం.",
                "'Bite the bullet' का अर्थ है किसी कठिन या अप्रिय कार्य को साहस के साथ स्वीकार करना।"
            ),
            isPyq = true,
            examYear = 2024,
            shift = "Shift 4 (Sept 2024)",
            source = "SSC CGL Tier I Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_eng_3",
            subjectId = "english",
            chapterName = "Active & Passive Voice",
            topicId = "eng_sva_voice",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "Select the correct passive form: 'The committee is reviewing the new policy.'",
                "సరైన ప్యాసివ్ వాయిస్ రూపాన్ని ఎంచుకోండి: 'The committee is reviewing the new policy.'",
                "सही पैसिव रूप चुनें: 'The committee is reviewing the new policy.'"
            ),
            options = listOf(
                LocalizedText("The new policy was being reviewed by the committee.", "The new policy was being reviewed by the committee.", "The new policy was being reviewed by the committee."),
                LocalizedText("The new policy is reviewed by the committee.", "The new policy is reviewed by the committee.", "The new policy is reviewed by the committee."),
                LocalizedText("The new policy is being reviewed by the committee.", "The new policy is being reviewed by the committee.", "The new policy is being reviewed by the committee."),
                LocalizedText("The new policy has been reviewed by the committee.", "The new policy has been reviewed by the committee.", "The new policy has been reviewed by the committee.")
            ),
            correctIndex = 2,
            explanation = LocalizedText(
                "Present Continuous (is/am/are + V-ing) converts to Passive as (is/am/are + being + V3) without changing tense.",
                "Present Continuous ప్యాసివ్ రూపం: is/am/are + being + V3.",
                "Present Continuous का पैसिव रूप: is/am/are + being + V3 होता है।"
            ),
            isPyq = true,
            examYear = 2023,
            shift = "Tier II Paper I",
            source = "SSC CGL Tier II Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),

        // --- GENERAL AWARENESS ---
        ExamQuestion(
            id = "q_ga_1",
            subjectId = "ga",
            chapterName = "Indian Polity",
            topicId = "ga_polity_fr",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.EASY,
            prompt = LocalizedText(
                "Which Article of the Indian Constitution did Dr. B. R. Ambedkar describe as the 'Heart and Soul of the Constitution'?",
                "డా. బి.ఆర్. అంబేద్కర్ ఏ అధికరణను 'రాజ్యాంగానికి ఆత్మ మరియు హృదయం' గా అభివర్ణించారు?",
                "डॉ. बी. आर. अंबेडकर ने भारतीय संविधान के किस अनुच्छेद को 'संविधान का हृदय और आत्मा' कहा था?"
            ),
            options = listOf(
                LocalizedText("Article 14", "అధికరణ 14", "अनुच्छेद 14"),
                LocalizedText("Article 21", "అధికరణ 21", "अनुच्छेद 21"),
                LocalizedText("Article 32", "అధికరణ 32", "अनुच्छेद 32"),
                LocalizedText("Article 51A", "అధికరణ 51A", "अनुच्छेद 51A")
            ),
            correctIndex = 2,
            explanation = LocalizedText(
                "Article 32 (Right to Constitutional Remedies) empowers citizens to move the Supreme Court directly for enforcement of Fundamental Rights.",
                "అధికరణ 32 (రాజ్యాంగ పరిహార హక్కు) ప్రాథమిక హక్కుల అమలుకు నేరుగా సుప్రీంకోర్టును ఆశ్రయించే హక్కునిస్తుంది.",
                "अनुच्छेद 32 (संवैधानिक उपचारों का अधिकार) नागरिकों को मौलिक अधिकारों की रक्षा हेतु सीधे सर्वोच्च न्यायालय जाने की शक्ति देता है।"
            ),
            isPyq = true,
            examYear = 2023,
            shift = "Shift 4 (July 2023)",
            source = "SSC CGL Tier I Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_ga_2",
            subjectId = "ga",
            chapterName = "Indian Polity",
            topicId = "ga_polity_fr",
            tier = ExamTier.TIER_1,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "Fundamental Duties were incorporated into Part IVA of the Indian Constitution on the recommendation of which committee?",
                "భారత రాజ్యాంగంలోని భాగం IVA లో ప్రాథమిక విధులను ఏ కమిటీ సిఫార్సుపై చేర్చారు?",
                "किस समिति की सिफारिश पर भारतीय संविधान के भाग IVA में मौलिक कर्तव्यों को शामिल किया गया?"
            ),
            options = listOf(
                LocalizedText("Sarkaria Commission", "సర్కారియా కమిషన్", "सरकारिया आयोग"),
                LocalizedText("Swaran Singh Committee", "స్వరణ్ సింగ్ కమిటీ", "स्वर्ण सिंह समिति"),
                LocalizedText("Balwant Rai Mehta Committee", "బల్వంత్ రాయ్ మెహతా కమిటీ", "बलवंत राय मेहता समिति"),
                LocalizedText("Punchhi Commission", "పూంచి కమిషన్", "पुंछी आयोग")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "The 42nd Constitutional Amendment Act (1976) added 10 Fundamental Duties under Article 51A based on the Swaran Singh Committee; the 11th duty was added by the 86th Amendment (2002).",
                "స్వరణ్ సింగ్ కమిటీ సిఫార్సుతో 42వ సవరణ (1976) ద్వారా అధికరణ 51A లో 10 ప్రాథమిక విధులు చేర్చారు.",
                "स्वर्ण सिंह समिति की सिफारिश पर 42वें संशोधन (1976) द्वारा अनुच्छेद 51A में 10 मौलिक कर्तव्य जोड़े गए।"
            ),
            isPyq = true,
            examYear = 2024,
            shift = "Shift 2 (Sept 2024)",
            source = "SSC CGL Tier I Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_ga_3",
            subjectId = "ga",
            chapterName = "Modern History",
            topicId = "ga_polity_fr",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "The 'Poona Pact' of September 1932 was signed between Mahatma Gandhi and which leader?",
                "సెప్టెంబర్ 1932 లోని 'పూనా ఒప్పందం' మహాత్మా గాంధీ మరియు ఏ నాయకుడి మధ్య జరిగింది?",
                "सितंबर 1932 का 'पूना पैक्ट' महात्मा गांधी और किस नेता के बीच हस्ताक्षरित हुआ था?"
            ),
            options = listOf(
                LocalizedText("Lord Irwin", "లార్డ్ ఇర్విన్", "लॉर्ड इरविन"),
                LocalizedText("Dr. B. R. Ambedkar", "డా. బి.ఆర్. అంబేద్కర్", "डॉ. बी. आर. अंबेडकर"),
                LocalizedText("Subhas Chandra Bose", "సుభాష్ చంద్రబోస్", "सुभाष चंद्र बोस"),
                LocalizedText("Jawaharlal Nehru", "జవహర్‌లాల్ నెహ్రూ", "जवाहरलाल नेहरू")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "Signed on 24 September 1932 at Yerwada Central Jail, Pune, replacing separate electorates with reserved seats for Depressed Classes within joint electorates.",
                "24 సెప్టెంబర్ 1932న పూణేలోని యెరవాడ జైలులో డా. బి.ఆర్. అంబేద్కర్ మరియు మహాత్మా గాంధీ మధ్య జరిగింది.",
                "24 सितंबर 1932 को पुणे की यरवदा जेल में डॉ. अंबेडकर और महात्मा गांधी के मध्य हस्ताक्षरित हुआ।"
            ),
            isPyq = true,
            examYear = 2022,
            shift = "Tier II Paper I",
            source = "SSC CGL Tier II Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),

        // --- COMPUTER KNOWLEDGE (TIER II) ---
        ExamQuestion(
            id = "q_comp_1",
            subjectId = "computer",
            chapterName = "Computer Architecture",
            topicId = "comp_net_office",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.EASY,
            prompt = LocalizedText(
                "Which memory sits closest to the CPU and has the fastest access speed among the following?",
                "క్రింది వాటిలో CPU కు అత్యంత సమీపంలో ఉండి అత్యధిక వేగం కలిగిన మెమరీ ఏది?",
                "निम्नलिखित में से कौन सी मेमोरी CPU के सबसे निकट और सबसे तेज होती है?"
            ),
            options = listOf(
                LocalizedText("DRAM", "DRAM", "DRAM"),
                LocalizedText("CPU Registers", "CPU రిజిస్టర్లు", "CPU रजिस्टर"),
                LocalizedText("NVMe SSD", "NVMe SSD", "NVMe SSD"),
                LocalizedText("Optical Disc", "ఆప్టికల్ డిస్క్", "ऑप्टिकल डिस्क")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "Hierarchy from fastest to slowest: CPU Registers > L1/L2/L3 Cache (SRAM) > Main Memory (DRAM) > Secondary Storage (SSD/HDD).",
                "వేగ క్రమం: CPU రిజిస్టర్లు > క్యాష్ (SRAM) > DRAM > SSD.",
                "गति क्रम: CPU रजिस्टर > कैश (SRAM) > DRAM > SSD।"
            ),
            isPyq = true,
            examYear = 2023,
            shift = "Tier II Sec III",
            source = "SSC CGL Tier II Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_comp_2",
            subjectId = "computer",
            chapterName = "Networking & Protocols",
            topicId = "comp_net_office",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.MEDIUM,
            prompt = LocalizedText(
                "Which protocol is primarily used to send outgoing emails from a client to a mail server (default port 25 / 587)?",
                "క్లయింట్ నుండి మెయిల్ సర్వర్‌కు ఈమెయిల్ పంపడానికి ఉపయోగించే ప్రోటోకాల్ ఏది?",
                "क्लाइंट से मेल सर्वर को ईमेल भेजने के लिए किस प्रोटोकॉल का उपयोग किया जाता है?"
            ),
            options = listOf(
                LocalizedText("POP3", "POP3", "POP3"),
                LocalizedText("IMAP", "IMAP", "IMAP"),
                LocalizedText("SMTP", "SMTP", "SMTP"),
                LocalizedText("FTP", "FTP", "FTP")
            ),
            correctIndex = 2,
            explanation = LocalizedText(
                "SMTP (Simple Mail Transfer Protocol) pushes outgoing mail; POP3 and IMAP retrieve incoming mail.",
                "SMTP (Simple Mail Transfer Protocol) ఈమెయిల్స్ పంపడానికి, POP3/IMAP స్వీకరించడానికి వాడతారు.",
                "SMTP ईमेल भेजने के लिए तथा POP3/IMAP ईमेल प्राप्त करने के लिए उपयोग किए जाते हैं।"
            ),
            isPyq = true,
            examYear = 2024,
            shift = "Tier II Sec III",
            source = "SSC CGL Tier II Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_comp_3",
            subjectId = "computer",
            chapterName = "MS Office",
            topicId = "comp_net_office",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.EASY,
            prompt = LocalizedText(
                "In MS Excel, which keyboard shortcut inserts the current system date into the active cell?",
                "MS Excel లో ప్రస్తుత తేదీని యాక్టివ్ సెల్‌లో నమోదు చేయడానికి ఏ షార్ట్‌కట్ వాడతారు?",
                "MS Excel में सक्रिय सेल में वर्तमान दिनांक डालने का शॉर्टकट क्या है?"
            ),
            options = listOf(
                LocalizedText("Ctrl + ;", "Ctrl + ;", "Ctrl + ;"),
                LocalizedText("Ctrl + D", "Ctrl + D", "Ctrl + D"),
                LocalizedText("Alt + T", "Alt + T", "Alt + T"),
                LocalizedText("Shift + F3", "Shift + F3", "Shift + F3")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "Ctrl + ; inserts the current date; Ctrl + Shift + ; inserts the current time in MS Excel.",
                "Ctrl + ; ప్రస్తుత తేదీని, Ctrl + Shift + ; ప్రస్తుత సమయాన్ని నమోదు చేస్తాయి.",
                "Ctrl + ; वर्तमान दिनांक और Ctrl + Shift + ; वर्तमान समय डालता है।"
            ),
            isPyq = false,
            source = "SSC CGL Ultimate Curated Practice Bank",
            verificationStatus = VerificationStatus.PRACTICE_ORIGINAL
        ),

        // --- STATISTICS (TIER II PAPER II — JSO) ---
        ExamQuestion(
            id = "q_stat_1",
            subjectId = "statistics",
            chapterName = "Measures of Dispersion",
            topicId = "stat_dispersion",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.MODERATE,
            format = QuestionFormat.NUMERICAL,
            subtopicName = "Scale & Origin Invariance of Standard Deviation",
            prompt = LocalizedText(
                "If the variance of a dataset is 25 and every observation is multiplied by 4 and increased by 10, what is the new Standard Deviation?",
                "ఒక డేటా విచరణం 25 అయి, ప్రతి విలువను 4తో గుణించి 10 కలిపితే, కొత్త ప్రామాణిక విచలనం ఎంత?",
                "यदि किसी डेटा का प्रसरण 25 है और प्रत्येक मान को 4 से गुणा कर 10 जोड़ा जाए, तो नया मानक विचलन क्या होगा?"
            ),
            options = listOf(
                LocalizedText("10", "10", "10"),
                LocalizedText("20", "20", "20"),
                LocalizedText("30", "30", "30"),
                LocalizedText("100", "100", "100")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "Original SD = √25 = 5. Standard Deviation is independent of origin (+10 has no effect) and scales by |c| = 4. Therefore, New SD = 4 × 5 = 20.",
                "అసలు SD = √25 = 5. +10 కలపడం వల్ల SD మారదు; 4తో గుణించగా కొత్త SD = 4 × 5 = 20.",
                "मूल मानक विचलन = √25 = 5। +10 का प्रभाव नहीं होता; 4 से गुणा करने पर नया SD = 4 × 5 = 20।"
            ),
            whyOthersWrong = LocalizedText(
                "10 forgets the scale factor 4; 30 incorrectly adds +10 to SD; 100 computes the new variance (4²×25/4) instead of SD.",
                "10 గుణకాన్ని వదిలేసింది; 30 తప్పుగా +10 కలిపింది; 100 విచరణం వైపు వెళ్లింది.",
                "30 में +10 को गलत जोड़ा गया है और 100 मानक विचलन नहीं है।"
            ),
            formulaOrRule = LocalizedText("SD(aX + b) = |a| × SD(X)", "SD(aX + b) = |a| × SD(X)", "SD(aX + b) = |a| × SD(X)"),
            shortcutTip = LocalizedText("Ignore any additive constant immediately; just multiply √Variance by |multiplier|.", "కూడిక స్థిరాంకాన్ని వెంటనే వదిలివేసి √విచరణం × గుణకం చేయండి.", "जोड़ने वाली संख्या को अनदेखा करें, सीधे √प्रसरण × गुणक निकालें।"),
            isPyq = true,
            examYear = 2023,
            shift = "Tier II Paper II (Statistics)",
            source = "SSC CGL Tier II Paper II Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_stat_2",
            subjectId = "statistics",
            chapterName = "Central Tendency & Correlation",
            topicId = "stat_dispersion",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.DIFFICULT,
            format = QuestionFormat.STATEMENT_BASED,
            subtopicName = "Karl Pearson Correlation & Empirical Mode",
            prompt = LocalizedText(
                "Consider two statements:\nStatement I: Karl Pearson's correlation coefficient r always satisfies −1 ≤ r ≤ +1.\nStatement II: In a moderately skewed distribution, Mode ≈ 3 Median − 2 Mean.\nWhich of the above statements is/are correct?",
                "ప్రకటన I: కార్ల్ పియర్సన్ సహసంబంధ గుణకం r ఎల్లప్పుడూ −1 ≤ r ≤ +1.\nప్రకటన II: Mode ≈ 3 Median − 2 Mean.\nపై వాటిలో ఏవి సరైనవి?",
                "कथन I: कार्ल पियर्सन सहसंबंध गुणांक r सदैव −1 ≤ r ≤ +1 होता है।\nकथन II: बहुलक ≈ 3 माध्यिका − 2 माध्य।\nकौन से कथन सही हैं?"
            ),
            options = listOf(
                LocalizedText("Only Statement I", "ప్రకటన I మాత్రమే", "केवल कथन I"),
                LocalizedText("Only Statement II", "ప్రకటన II మాత్రమే", "केवल कथन II"),
                LocalizedText("Both Statement I and Statement II", "ప్రకటన I మరియు II రెండూ", "कथन I और II दोनों"),
                LocalizedText("Neither Statement I nor Statement II", "ఏదీ కాదు", "न तो I और न ही II")
            ),
            correctIndex = 2,
            explanation = LocalizedText(
                "Both are fundamental statistical identities: by Cauchy-Schwarz inequality |r| ≤ 1, and Karl Pearson's empirical relation gives Mode = 3 Median − 2 Mean.",
                "రెండూ ప్రామాణిక గణాంక సూత్రాలు: |r| ≤ 1 మరియు Mode = 3 Median − 2 Mean.",
                "दोनों कथन पूर्णतः सत्य हैं: |r| ≤ 1 और बहुलक = 3 माध्यिका − 2 माध्य।"
            ),
            whyOthersWrong = LocalizedText(
                "Eliminate single-statement options because neither identity has an exception in standard moderately skewed distributions.",
                "రెండు ప్రకటనలు సరైనవి కాబట్టి ఒక్క ప్రకటన ఆప్షన్లు తప్పు.",
                "दोनों कथन सत्य होने के कारण अन्य सभी विकल्प गलत हैं।"
            ),
            formulaOrRule = LocalizedText("−1 ≤ r ≤ +1  &  Mode = 3 Median − 2 Mean", "−1 ≤ r ≤ +1 & Mode = 3 Median − 2 Mean", "−1 ≤ r ≤ +1 तथा बहुलक = 3 माध्यिका − 2 माध्य"),
            shortcutTip = LocalizedText("Verify signs: 3 − 2 = 1 (weights always sum to 1 in Mode = 3 Median − 2 Mean).", "గుర్తుల తనిఖీ: 3 − 2 = 1.", "चिन्ह जांच: 3 − 2 = 1।"),
            isPyq = false,
            source = "SSC CGL Ultimate Curated Practice Bank",
            verificationStatus = VerificationStatus.PRACTICE_ORIGINAL
        ),

        // --- FINANCE & ECONOMICS (TIER II PAPER III — AAO) ---
        ExamQuestion(
            id = "q_fin_1",
            subjectId = "finance_econ",
            chapterName = "Fiscal Policy & Public Finance",
            topicId = "fin_accounting_fiscal",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.EASY,
            format = QuestionFormat.MCQ,
            subtopicName = "Primary Deficit vs Fiscal Deficit",
            prompt = LocalizedText(
                "Which of the following correctly defines Primary Deficit in the Union Budget of India?",
                "భారత కేంద్ర బడ్జెట్‌లో ప్రైమరీ లోటు (Primary Deficit) ను సరిగ్గా నిర్వచించేది ఏది?",
                "भारत के केंद्रीय बजट में प्राथमिक घाटे (Primary Deficit) की सही परिभाषा क्या है?"
            ),
            options = listOf(
                LocalizedText("Fiscal Deficit + Interest Payments", "ఫిస్కల్ లోటు + వడ్డీ చెల్లింపులు", "राजकोषीय घाटा + ब्याज भुगतान"),
                LocalizedText("Fiscal Deficit − Interest Payments", "ఫిస్కల్ లోటు − వడ్డీ చెల్లింపులు", "राजकोषीय घाटा − ब्याज भुगतान"),
                LocalizedText("Revenue Deficit − Capital Expenditure", "రెవెన్యూ లోటు − మూలధన వ్యయం", "राजस्व घाटा − पूंजीगत व्यय"),
                LocalizedText("Total Expenditure − Revenue Receipts", "మొత్తం వ్యయం − రెవెన్యూ రాబడులు", "कुल व्यय − राजस्व प्राप्तियां")
            ),
            correctIndex = 1,
            explanation = LocalizedText(
                "Primary Deficit measures current year's borrowing requirement excluding interest obligations on past debt: Primary Deficit = Fiscal Deficit − Interest Payments.",
                "గత అప్పులపై వడ్డీని తీసివేయగా మిగిలే ప్రస్తుత ఏడాది లోటు: ప్రైమరీ లోటు = ఫిస్కల్ లోటు − వడ్డీ చెల్లింపులు.",
                "प्राथमिक घाटा = राजकोषीय घाटा − ब्याज भुगतान। यह पूर्व ऋणों के ब्याज को छोड़कर वर्तमान वर्ष की उधारी दर्शाता है।"
            ),
            whyOthersWrong = LocalizedText(
                "Adding interest inflates the deficit; Revenue Deficit excludes capital items altogether.",
                "వడ్డీని కలపడం తప్పు; రెవెన్యూ లోటు వేరే కొలమానం.",
                "ब्याज जोड़ना गलत है और राजस्व घाटा एक भिन्न माप है।"
            ),
            formulaOrRule = LocalizedText("Primary Deficit = Fiscal Deficit − Interest Payments", "ప్రైమరీ లోటు = ఫిస్కల్ లోటు − వడ్డీ", "प्राथमिक घाटा = राजकोषीय घाटा − ब्याज भुगतान"),
            shortcutTip = LocalizedText("Zero Primary Deficit means the government is borrowing solely to pay past interest.", "ప్రైమరీ లోటు సున్నా అయితే అప్పు కేవలం గత వడ్డీ చెల్లించడానికే!", "शून्य प्राथमिक घाटे का अर्थ है कि उधार केवल पुराने ब्याज के भुगतान के लिए लिया गया है।"),
            isPyq = true,
            examYear = 2023,
            shift = "Tier II Paper III (AAO)",
            source = "SSC CGL Tier II Paper III Official Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        ),
        ExamQuestion(
            id = "q_fin_2",
            subjectId = "finance_econ",
            chapterName = "Financial Accounting & Constitutional Bodies",
            topicId = "fin_accounting_fiscal",
            tier = ExamTier.TIER_2,
            difficulty = Difficulty.ADVANCED,
            format = QuestionFormat.ASSERTION_REASONING,
            subtopicName = "CAG & Nominal Accounts",
            prompt = LocalizedText(
                "Assertion (A): Under the Golden Rules of Accounting, Depreciation Expense is debited to the Profit & Loss Account.\nReason (R): Depreciation is a Nominal Account item representing an expense/loss, and Nominal Accounts follow 'Debit all expenses and losses'.",
                "వాదన (A): తరుగుదల (Depreciation) ఖర్చును లాభనష్టాల ఖాతాలో డెబిట్ చేస్తారు.\nకారణం (R): తరుగుదల నామమాత్రపు ఖాతా (Nominal Account) మరియు అన్ని ఖర్చులను డెబిట్ చేయాలి.",
                "अभिकथन (A): मूल्यह्रास (Depreciation) व्यय को लाभ-हानि खाते में डेबिट किया जाता है।\nकारण (R): मूल्यह्रास एक नाममात्र खाता (Nominal Account) है जिसमें सभी व्यय डेबिट होते हैं।"
            ),
            options = listOf(
                LocalizedText("Both A and R are true, and R correctly explains A", "A మరియు R రెండూ నిజం, R సరిగ్గా వివరిస్తుంది", "A और R दोनों सही हैं तथा R, A की सही व्याख्या है"),
                LocalizedText("Both A and R are true, but R does not explain A", "A మరియు R నిజం కానీ R వివరణ కాదు", "A और R दोनों सही हैं, पर R सही व्याख्या नहीं है"),
                LocalizedText("A is true, but R is false", "A నిజం, R తప్పు", "A सही है, पर R गलत है"),
                LocalizedText("A is false, but R is true", "A తప్పు, R నిజం", "A गलत है, पर R सही है")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "Depreciation is a non-cash revenue expense classified as a Nominal Account. Since Nominal Accounts debit all expenses and losses, Depreciation is debited in the P&L Account.",
                "తరుగుదల ఒక నామమాత్రపు ఖాతా ఖర్చు. కనుక లాభనష్టాల ఖాతాలో డెబిట్ చేస్తారు.",
                "मूल्यह्रास एक गैर-नकद व्यय (नाममात्र खाता) है, अतः इसे लाभ-हानि खाते में डेबिट किया जाता है।"
            ),
            whyOthersWrong = LocalizedText(
                "Both statements are accounting truths and R directly cites the governing Nominal Account rule behind A.",
                "రెండూ నిజం మరియు R నేరుగా A కు కారణం.",
                "दोनों कथन सत्य हैं और R सीधे A के नियम की व्याख्या करता है।"
            ),
            formulaOrRule = LocalizedText("Nominal Account Rule: Debit all Expenses & Losses; Credit all Incomes & Gains.", "నామమాత్ర ఖాతా: ఖర్చులు డెబిట్, ఆదాయాలు క్రెడిట్.", "नाममात्र खाता नियम: सभी व्यय/हानि डेबिट, सभी आय/लाभ क्रेडिट।"),
            shortcutTip = LocalizedText("Connect A → R with 'because': if the sentence reads as an exact textbook rule, pick Option A.", "A మరియు R మధ్య 'ఎందుకంటే' పెట్టి చదవండి.", "A और R के बीच 'क्योंकि' लगाकर जांचें।"),
            isPyq = false,
            source = "SSC CGL Ultimate Curated Practice Bank",
            verificationStatus = VerificationStatus.PRACTICE_ORIGINAL
        ),
        ExamQuestion(
            id = "q_ga_match_1",
            subjectId = "ga",
            chapterName = "Indian Polity",
            topicId = "ga_polity",
            tier = ExamTier.BOTH,
            difficulty = Difficulty.BEGINNER,
            format = QuestionFormat.MATCH_FOLLOWING,
            subtopicName = "Key Constitutional Articles",
            prompt = LocalizedText(
                "Match the Constitutional Body with its Article:\n1. Comptroller & Auditor General (CAG) — (a) Art. 280\n2. Finance Commission — (b) Art. 148\n3. Election Commission — (c) Art. 324",
                "రాజ్యాంగ సంస్థను దాని అధికరణతో జతపరచండి:\n1. CAG — (a) Art. 280\n2. ఫైనాన్స్ కమిషన్ — (b) Art. 148\n3. ఎన్నికల సంఘం — (c) Art. 324",
                "संवैधानिक निकाय को अनुच्छेद से सुमेलित करें:\n1. CAG — (a) अनु. 280\n2. वित्त आयोग — (b) अनु. 148\n3. निर्वाचन आयोग — (c) अनु. 324"
            ),
            options = listOf(
                LocalizedText("1-(b), 2-(a), 3-(c)", "1-(b), 2-(a), 3-(c)", "1-(b), 2-(a), 3-(c)"),
                LocalizedText("1-(a), 2-(b), 3-(c)", "1-(a), 2-(b), 3-(c)", "1-(a), 2-(b), 3-(c)"),
                LocalizedText("1-(c), 2-(a), 3-(b)", "1-(c), 2-(a), 3-(b)", "1-(c), 2-(a), 3-(b)"),
                LocalizedText("1-(b), 2-(c), 3-(a)", "1-(b), 2-(c), 3-(a)", "1-(b), 2-(c), 3-(a)")
            ),
            correctIndex = 0,
            explanation = LocalizedText(
                "Article 148 provides for the CAG of India, Article 280 for the Finance Commission, and Article 324 for the Election Commission of India.",
                "అధికరణ 148: CAG, అధికరణ 280: ఫైనాన్స్ కమిషన్, అధికరణ 324: ఎన్నికల సంఘం.",
                "अनुच्छेद 148: CAG, अनुच्छेद 280: वित्त आयोग, अनुच्छेद 324: निर्वाचन आयोग।"
            ),
            whyOthersWrong = LocalizedText(
                "Knowing even one anchor (Election Commission = Art. 324 and CAG = Art. 148) immediately eliminates options B, C, and D.",
                "ఎన్నికల సంఘం = 324 మరియు CAG = 148 తెలిస్తే మిగతా ఆప్షన్లు వెంటనే తొలగించవచ్చు.",
                "CAG = 148 और निर्वाचन आयोग = 324 जानने मात्र से अन्य तीनों विकल्प कट जाते हैं।"
            ),
            formulaOrRule = LocalizedText("Art. 148 (CAG) • Art. 280 (Finance Comm.) • Art. 324 (ECI)", "Art. 148 (CAG) • Art. 280 (FC) • Art. 324 (ECI)", "अनु. 148 (CAG) • अनु. 280 (वित्त आयोग) • अनु. 324 (ECI)"),
            shortcutTip = LocalizedText("In Match-the-Following, always lock the single pair you are 100% sure of first to eliminate 2–3 options in 5 seconds.", "జతపరచడంలో మీకు 100% ఖచ్చితంగా తెలిసిన ఒక్క జతను ముందుగా ఎంచుకోండి.", "सुमेलित करने वाले प्रश्नों में पहले उस एक जोड़ी को मिलाएं जिसमें आप 100% निश्चित हों।"),
            isPyq = true,
            examYear = 2024,
            shift = "Tier I Shift 3",
            source = "SSC CGL 2024 Official Answer Key",
            verificationStatus = VerificationStatus.VERIFIED_PYQ
        )
    )

    val mockTemplates: List<MockTestTemplate> = listOf(
        MockTestTemplate(
            id = "mock_tier1_sim",
            title = LocalizedText(
                "SSC CGL Tier I Simulator (All 4 Sections)",
                "SSC CGL టైర్ I సిమ్యులేటర్ (4 విభాగాలు)",
                "SSC CGL टियर I सिम्युलेटर (सभी 4 खंड)"
            ),
            subtitle = LocalizedText(
                "Official Tier I Marking: +2.0 Correct, −0.50 Negative • Timed CBT",
                "అధికారిక టైర్ I మార్కింగ్: +2.0 సరి, −0.50 నెగటివ్",
                "आधिकारिक टियर I अंकन: +2.0 सही, −0.50 नकारात्मक"
            ),
            tier = ExamTier.TIER_1,
            durationMinutes = 15,
            positiveMarks = 2.0,
            negativeMarks = 0.50,
            allowPause = false,
            patternVersion = "SSC CGL Revised Pattern v2024-26",
            sections = listOf("quant", "reasoning", "english", "ga"),
            questionIds = listOf(
                "q_quant_1", "q_quant_2", "q_quant_5",
                "q_reas_1", "q_reas_2",
                "q_eng_1", "q_eng_2",
                "q_ga_1", "q_ga_2", "q_ga_3", "q_ga_match_1"
            )
        ),
        MockTestTemplate(
            id = "mock_tier2_sim",
            title = LocalizedText(
                "SSC CGL Tier II Paper I Simulator (+3 / −1)",
                "SSC CGL టైర్ II పేపర్ I సిమ్యులేటర్ (+3 / −1)",
                "SSC CGL टियर II पेपर I सिम्युलेटर (+3 / −1)"
            ),
            subtitle = LocalizedText(
                "Official Tier II Marking: +3.0 Correct, −1.0 Negative • Includes Computer Module",
                "అధికారిక టైర్ II మార్కింగ్: +3.0 సరి, −1.0 నెగటివ్ • కంప్యూటర్ మాడ్యూల్",
                "आधिकारिक टियर II अंकन: +3.0 सही, −1.0 नकारात्मक • कंप्यूटर मॉड्यूल सहित"
            ),
            tier = ExamTier.TIER_2,
            durationMinutes = 18,
            positiveMarks = 3.0,
            negativeMarks = 1.0,
            allowPause = false,
            patternVersion = "SSC CGL Revised Pattern v2024-26",
            sections = listOf("quant", "reasoning", "english", "ga", "computer"),
            questionIds = listOf(
                "q_quant_3", "q_quant_4",
                "q_reas_3", "q_reas_1",
                "q_eng_3", "q_eng_1",
                "q_ga_3", "q_ga_2",
                "q_comp_1", "q_comp_2", "q_comp_3"
            )
        ),
        MockTestTemplate(
            id = "mock_jso_aao_specialist",
            title = LocalizedText(
                "Tier II Paper II & III Specialist (Stats + Finance)",
                "టైర్ II JSO & AAO స్పెషలిస్ట్ టెస్ట్",
                "टियर II JSO व AAO विशेषज्ञ टेस्ट"
            ),
            subtitle = LocalizedText(
                "Statistics (JSO) & Finance/Economics (AAO) • +2.0 / −0.50",
                "స్టాటిస్టిక్స్ & ఫైనాన్స్/ఎకనామిక్స్ • +2.0 / −0.50",
                "सांख्यिकी व वित्त/अर्थशास्त्र • +2.0 / −0.50"
            ),
            tier = ExamTier.TIER_2,
            durationMinutes = 10,
            positiveMarks = 2.0,
            negativeMarks = 0.50,
            allowPause = true,
            patternVersion = "Tier II Paper II & III v2026",
            sections = listOf("statistics", "finance_econ"),
            questionIds = listOf("q_stat_1", "q_stat_2", "q_fin_1", "q_fin_2")
        ),
        MockTestTemplate(
            id = "mock_quant_sprint",
            title = LocalizedText(
                "Quantitative Aptitude Speed Drill",
                "గణిత వేగ పరీక్ష (క్వాంట్ డ్రిల్)",
                "गणित गति अभ्यास टेस्ट"
            ),
            subtitle = LocalizedText(
                "Practice Mode • Pause Enabled • +2.0 / −0.50",
                "ప్రాక్టీస్ మోడ్ • పాజ్ సౌకర్యం • +2.0 / −0.50",
                "अभ्यास मोड • पॉज़ उपलब्ध • +2.0 / −0.50"
            ),
            tier = ExamTier.BOTH,
            durationMinutes = 10,
            positiveMarks = 2.0,
            negativeMarks = 0.50,
            allowPause = true,
            patternVersion = "Subject Drill v2026",
            sections = listOf("quant"),
            questionIds = listOf("q_quant_1", "q_quant_2", "q_quant_3", "q_quant_4", "q_quant_5")
        ),
        MockTestTemplate(
            id = "mock_comp_cpt",
            title = LocalizedText(
                "Tier II Computer Proficiency (CPT) Sprint",
                "టైర్ II కంప్యూటర్ ప్రొఫిషియెన్సీ (CPT) టెస్ట్",
                "टियर II कंप्यूटर दक्षता (CPT) टेस्ट"
            ),
            subtitle = LocalizedText(
                "High-Cutoff CPT Focus • +3.0 / −1.0 • Pause Enabled",
                "CPT కటాఫ్ ఫోకస్ • +3.0 / −1.0",
                "CPT कटऑफ केंद्रित • +3.0 / −1.0"
            ),
            tier = ExamTier.TIER_2,
            durationMinutes = 8,
            positiveMarks = 3.0,
            negativeMarks = 1.0,
            allowPause = true,
            patternVersion = "Tier II Sec III v2026",
            sections = listOf("computer"),
            questionIds = listOf("q_comp_1", "q_comp_2", "q_comp_3")
        )
    )

    fun getQuestionsByIds(ids: List<String>, extraQuestions: List<ExamQuestion> = emptyList()): List<ExamQuestion> {
        val map = (questions + extraQuestions).associateBy { it.id }
        return ids.mapNotNull { map[it] }
    }
}
