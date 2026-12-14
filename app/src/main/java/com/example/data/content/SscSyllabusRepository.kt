package com.example.data.content

import com.example.data.model.Chapter
import com.example.data.model.Difficulty
import com.example.data.model.ExamTier
import com.example.data.model.LocalizedText
import com.example.data.model.SolvedExample
import com.example.data.model.Subject
import com.example.data.model.SyllabusTopic

object SscSyllabusRepository {

    val subjects: List<Subject> = listOf(
        Subject(
            id = "quant",
            title = LocalizedText(
                "Quantitative Aptitude & Mathematical Abilities",
                "క్వాంటిటేటివ్ ఆప్టిట్యూడ్ & గణిత సామర్థ్యాలు",
                "मात्रात्मक अभिरुचि और गणितीय क्षमता"
            ),
            shortTitle = LocalizedText("Quant", "గణితం", "गणित"),
            description = LocalizedText(
                "Arithmetic, Algebra, Geometry, Mensuration, Trigonometry, Statistics & Probability for Tier I (50 marks) & Tier II (90 marks).",
                "టైర్ I (50 మార్కులు) & టైర్ II (90 మార్కులు) కోసం అంకగణితం, బీజగణితం, జ్యామితి, త్రికోణమితి మరియు గణాంకాలు.",
                "टियर I (50 अंक) और टियर II (90 अंक) के लिए अंकगणित, बीजगणित, ज्यामिति, त्रिकोणमिति और सांख्यिकी।"
            ),
            tier = ExamTier.BOTH,
            weightageInfo = "Tier I: 25 Q (50M) • Tier II: 30 Q (90M)",
            accentHex = 0xFF3B82F6,
            chapters = listOf(
                Chapter(
                    id = "quant_ch1",
                    subjectId = "quant",
                    title = LocalizedText("Number System & Divisibility", "సంఖ్యా వ్యవస్థ & భాజనీయత", "संख्या पद्धति और विभाज्यता"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "quant_num_div",
                            chapterId = "quant_ch1",
                            subjectId = "quant",
                            title = LocalizedText(
                                "Divisibility Rules (7, 11, 72, 88, 99) & Remainders",
                                "భాజనీయత సూత్రాలు (7, 11, 72, 88, 99) & శేష సిద్ధాంతం",
                                "विभाज्यता नियम (7, 11, 72, 88, 99) और शेषफल प्रमेय"
                            ),
                            subtopics = listOf(
                                LocalizedText("Composite Divisors: 72 (8×9), 88 (8×11), 99 (9×11)", "సంయుక్త భాజకాలు: 72, 88, 99", "संयुक्त भाजक: 72, 88, 99"),
                                LocalizedText("Unit Digit Cyclicity & Euler's Theorem", "ఒకట్ల స్థానం చక్రీయత", "इकाई अंक चक्रीयता"),
                                LocalizedText("Negative Remainder Technique", "రుణాత్మక శేష పద్ధతి", "ऋणात्मक शेषफल तकनीक")
                            ),
                            tier = ExamTier.BOTH,
                            difficulty = Difficulty.MEDIUM,
                            estimatedMinutes = 30,
                            detailedExplanation = LocalizedText(
                                "In SSC CGL Tier I and Tier II, composite divisibility questions (divisible by 72, 88, 99, or 36) appear in almost every shift. Factor the divisor into co-prime factors: 72 = 8 × 9, 88 = 8 × 11, 99 = 9 × 11. First apply the rule of 8 (last 3 digits divisible by 8) to fix the trailing variable, then apply the rule of 9 (digital sum divisible by 9) or 11 (difference of alternating digit sums is 0 or a multiple of 11).",
                                "SSC CGL పరీక్షల్లో 72, 88, 99 చే భాగించబడే సంఖ్యలపై ప్రశ్నలు ప్రతి షిఫ్ట్‌లో వస్తాయి. 72 = 8 × 9 మరియు 88 = 8 × 11 గా విడగొట్టండి. ముందుగా చివరి 3 అంకెలపై 8 నియమం వాడి, తర్వాత 9 లేదా 11 నియమం ద్వారా అజ్ఞాత అంకెను కనుగొనండి.",
                                "SSC CGL में 72, 88, 99 से विभाज्यता के प्रश्न लगभग हर शिफ्ट में आते हैं। भाजक को सह-अभाज्य गुणनखंडों (72 = 8×9, 88 = 8×11) में तोड़ें। पहले अंतिम 3 अंकों से 8 का नियम लगाएं, फिर 9 या 11 के नियम से अज्ञात अंक निकालें।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Break big divisors into two friendly co-prime numbers like 8 and 9. Solve the last 3 digits first with 8, then sum all digits for 9!",
                                "పెద్ద భాజకాన్ని 8 మరియు 9 వంటి రెండు సహ-ప్రధాన సంఖ్యలుగా విడగొట్టి సులభంగా సాధించండి.",
                                "बड़े भाजक को 8 और 9 जैसी सह-अभाज्य संख्याओं में तोड़कर पहले अंतिम 3 अंक हल करें।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Divisible by 8: Last 3 digits form a multiple of 8 (if 3rd-last digit is odd, add 4 to last 2 digits).", "8 నియమం: చివరి 3 అంకెలు 8 చే భాగించబడాలి.", "8 का नियम: अंतिम 3 अंक 8 से विभाज्य हों।"),
                                LocalizedText("Divisible by 9: Sum of digits is a multiple of 9 (cancel pairs summing to 9).", "9 నియమం: అంకెల మొత్తం 9 గుణిజం కావాలి.", "9 का नियम: अंकों का योग 9 का गुणज हो।"),
                                LocalizedText("Divisible by 11: |(Sum of odd-place digits) − (Sum of even-place digits)| = 0 or 11k.", "11 నియమం: బేసి మరియు సరి స్థానాల మొత్తాల భేదం 0 లేదా 11 గుణిజం.", "11 का नियम: विषम और सम स्थानों के योग का अंतर 0 या 11 का गुणज हो।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("9-Cancellation Trick: Cross out any 9 or digits adding to 9 immediately instead of adding all 9–10 digits.", "9-క్యాన్సిలేషన్ ట్రిక్: మొత్తం కూడే బదులు 9 వచ్చే జతలను వెంటనే కొట్టివేయండి.", "9-निरस्तीकरण ट्रिक: सभी अंक जोड़ने के बजाय 9 बनाने वाले जोड़े काट दें।"),
                                LocalizedText("7, 11, 13 Combined Rule: Any 6-digit number of form ABCABC is always divisible by 7 × 11 × 13 = 1001.", "ABCABC రూపంలోని ఏ 6-అంకెల సంఖ్య అయినా 7, 11, 13 (1001) చే భాగించబడుతుంది.", "ABCABC रूप की कोई भी 6-अंकीय संख्या सदैव 1001 (7×11×13) से विभाज्य होती है।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "If the 8-digit number 789x531y is divisible by 72, find the value of (5x − 3y).",
                                        "8-అంకెల సంఖ్య 789x531y అనేది 72 చే భాగించబడితే, (5x − 3y) విలువ ఎంత?",
                                        "यदि 8-अंकीय संख्या 789x531y, 72 से विभाज्य है, तो (5x − 3y) का मान ज्ञात करें।"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("Step 1: 72 = 8 × 9. For divisibility by 8, check last 3 digits '31y'.", "దశ 1: 72 = 8 × 9. చివరి 3 అంకెలు 31y, 8 చే భాగించబడాలి.", "चरण 1: 72 = 8 × 9। अंतिम 3 अंक 31y, 8 से विभाज्य होने चाहिए।"),
                                        LocalizedText("Step 2: 312 ÷ 8 = 39 (exact), so y = 2.", "దశ 2: 312 ÷ 8 = 39 కాబట్టి y = 2.", "चरण 2: 312 ÷ 8 = 39, अतः y = 2।"),
                                        LocalizedText("Step 3: For divisibility by 9, digit sum = 7+8+9+x+5+3+1+2 = 35 + x. Next multiple of 9 is 36, so x = 1.", "దశ 3: 9 నియమం ప్రకారం 35 + x = 36, కనుక x = 1.", "चरण 3: 9 के नियम से 35 + x = 36, अतः x = 1।"),
                                        LocalizedText("Step 4: 5x − 3y = 5(1) − 3(2) = −1.", "దశ 4: 5(1) − 3(2) = −1.", "चरण 4: 5(1) − 3(2) = −1।")
                                    ),
                                    finalAnswer = "−1"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Highest frequency topic in Tier I Quant: 1–2 guaranteed questions per shift.", "టైర్ I లో ప్రతి షిఫ్ట్‌లో 1–2 ప్రశ్నలు ఖాయం.", "टियर I में हर शिफ्ट में 1–2 निश्चित प्रश्न।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier I 2023 Shift 2", "SSC CGL Tier I 2024 Shift 1", "SSC CGL Tier II 2023")
                        )
                    )
                ),
                Chapter(
                    id = "quant_ch2",
                    subjectId = "quant",
                    title = LocalizedText("Percentage, Profit-Loss & Compound Interest", "శాతం, లాభ-నష్టాలు & చక్రవడ్డీ", "प्रतिशत, लाभ-हानि और चक्रवृद्धि ब्याज"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "quant_pct_pl",
                            chapterId = "quant_ch2",
                            subjectId = "quant",
                            title = LocalizedText(
                                "Successive Percentage, Dishonest Shopkeeper & MP-CP Ratio",
                                "వరుస శాతం, తప్పుడు తూకం & MP-CP నిష్పత్తి",
                                "क्रमागत प्रतिशत, बेईमान दुकानदार और MP-CP अनुपात"
                            ),
                            subtopics = listOf(
                                LocalizedText("Fraction-to-Percentage Table (1/2 to 1/20)", "భిన్నం నుండి శాతం పట్టిక", "भिन्न से प्रतिशत सारणी"),
                                LocalizedText("CP / MP = (100 − D%) / (100 + P%)", "CP / MP సూత్రం", "CP / MP सीधा सूत्र"),
                                LocalizedText("Effective Rate for 2 & 3 Years CI", "2 & 3 ఏళ్ల చక్రవడ్డీ ప్రభావవంత రేటు", "2 और 3 वर्ष का प्रभावी चक्रवृद्धि ब्याज")
                            ),
                            tier = ExamTier.BOTH,
                            difficulty = Difficulty.MEDIUM,
                            estimatedMinutes = 35,
                            detailedExplanation = LocalizedText(
                                "Mastery of fraction equivalents (e.g., 16.66% = 1/6, 14.28% = 1/7, 12.5% = 1/8, 11.11% = 1/9) cuts calculation time by 60%. For Discount & Markup problems, use the golden ratio CP : MP = (100 − Discount%) : (100 + Profit%). For Dishonest Shopkeeper problems, multiply all ratio steps (CP side vs SP side) to get the net profit percentage directly.",
                                "భిన్న సమానత్వాలు (16.66% = 1/6, 12.5% = 1/8) గుర్తుంచుకోవడం వల్ల లెక్కల సమయం 60% తగ్గుతుంది. డిస్కౌంట్ మరియు లాభం సమస్యలకు CP : MP = (100 − D%) : (100 + P%) సూత్రాన్ని నేరుగా వాడండి.",
                                "भिन्न मानों (16.66% = 1/6, 12.5% = 1/8) के अभ्यास से गणना समय 60% घट जाता है। छूट और लाभ के प्रश्नों में सीधा अनुपात CP : MP = (100 − D%) : (100 + P%) लागू करें।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Never use x for Profit & Loss—use ratio scaling (CP : SP) and the one-line CP/MP shortcut!",
                                "x వాడకుండా నేరుగా నిష్పత్తి పద్ధతిలో లాభ-నష్టాలను 15 సెకన్లలో సాధించండి.",
                                "x मानने की बजाय अनुपात विधि और CP/MP सूत्र से 15 सेकंड में उत्तर पाएं।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Net Successive Change = x + y + (xy / 100)%", "వరుస మార్పు = x + y + (xy / 100)%", "क्रमागत परिवर्तन = x + y + (xy / 100)%"),
                                LocalizedText("CP / MP = (100 − Discount%) / (100 + Profit%)", "CP / MP = (100 − డిస్కౌంట్%) / (100 + లాభం%)", "CP / MP = (100 − छूट%) / (100 + लाभ%)"),
                                LocalizedText("CI − SI for 2 years = P × (R / 100)²", "2 ఏళ్లకు CI − SI = P × (R / 100)²", "2 वर्ष के लिए CI − SI = P × (R / 100)²")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("When SP of two articles is equal, one at +x% profit and one at −x% loss, ALWAYS Net Loss = (x² / 100)%.", "రెండు వస్తువుల అమ్మకపు ధర సమానమై, ఒకదానిపై +x% లాభం, మరొకదానిపై −x% నష్టం వస్తే ఎల్లప్పుడూ (x²/100)% నష్టం.", "समान विक्रय मूल्य पर +x% लाभ और −x% हानि होने पर सदैव (x²/100)% की हानि होती है।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "A trader allows a 20% discount on Marked Price and still earns a 25% profit. If CP is ₹640, find MP.",
                                        "ఒక వ్యాపారి ప్రకటిత ధరపై 20% డిస్కౌంట్ ఇచ్చి 25% లాభం పొందుతాడు. కొన్న ధర ₹640 అయితే ప్రకటిత ధర ఎంత?",
                                        "एक व्यापारी अंकित मूल्य पर 20% छूट देकर 25% लाभ कमाता है। यदि क्रय मूल्य ₹640 है, तो अंकित मूल्य ज्ञात करें।"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("CP / MP = (100 − 20) / (100 + 25) = 80 / 125 = 16 / 25.", "CP / MP = 80 / 125 = 16 / 25.", "CP / MP = 80 / 125 = 16 / 25।"),
                                        LocalizedText("16 units = ₹640 → 1 unit = ₹40.", "16 భాగాలు = ₹640 → 1 భాగం = ₹40.", "16 इकाई = ₹640 → 1 इकाई = ₹40।"),
                                        LocalizedText("MP = 25 × 40 = ₹1,000.", "MP = 25 × 40 = ₹1,000.", "MP = 25 × 40 = ₹1,000।")
                                    ),
                                    finalAnswer = "₹1,000"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Accounts for 4–5 questions in Tier I and 6–7 questions in Tier II.", "టైర్ I లో 4–5, టైర్ II లో 6–7 ప్రశ్నలు వస్తాయి.", "टियर I में 4–5 और टियर II में 6–7 प्रश्न पूछे जाते हैं।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier I 2024 Shift 3", "SSC CGL Tier II 2023")
                        )
                    )
                ),
                Chapter(
                    id = "quant_ch3",
                    subjectId = "quant",
                    title = LocalizedText("Algebra, Geometry & Trigonometry", "బీజగణితం, జ్యామితి & త్రికోణమితి", "बीजगणित, ज्यामिति और त्रिकोणमिति"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "quant_alg_trig",
                            chapterId = "quant_ch3",
                            subjectId = "quant",
                            title = LocalizedText(
                                "Algebraic Identities, Circle Theorems & Trig Maxima-Minima",
                                "బీజగణిత సర్వసమీకరణాలు, వృత్త సిద్ధాంతాలు & త్రికోణమితి",
                                "बीजगणितीय सर्वसमिकाएं, वृत्त प्रमेय और त्रिकोणमिति"
                            ),
                            subtopics = listOf(
                                LocalizedText("x + 1/x Ladder & Cubic Identities (a³+b³+c³−3abc)", "x + 1/x సూత్రాలు & ఘన సమీకరణాలు", "x + 1/x श्रृंखला और घन सर्वसमिकाएं"),
                                LocalizedText("Alternate Segment Theorem & Secant-Tangent", "వృత్త స్పర్శరేఖ సిద్ధాంతాలు", "एकांतर खंड प्रमेय और स्पर्शरेखा"),
                                LocalizedText("Complementary Angles & Value Putting", "పూరక కోణాలు & విలువ ప్రతిక్షేపణ", "पूरक कोण और मान प्रतिस्थापन")
                            ),
                            tier = ExamTier.BOTH,
                            difficulty = Difficulty.HARD,
                            estimatedMinutes = 45,
                            detailedExplanation = LocalizedText(
                                "Advanced Mathematics carries nearly 45% of SSC CGL Quant weightage. Memorize the x + 1/x = k transformations, the four forms of a³ + b³ + c³ − 3abc, Ptolemy's and Secant-Tangent theorems (PT² = PA × PB), and sec²θ − tan²θ = 1 reciprocal pairs.",
                                "అడ్వాన్స్‌డ్ మ్యాథ్స్ SSC CGL లో దాదాపు 45% వెయిటేజీ కలిగి ఉంటుంది. x + 1/x = k సూత్రాలు, a³+b³+c³−3abc నాలుగు రూపాలు, PT² = PA × PB మరియు త్రికోణమితి సర్వసమీకరణాలను పక్కాగా అభ్యసించండి.",
                                "एडवांस मैथ्स का SSC CGL में लगभग 45% भार होता है। x + 1/x = k रूपान्तरण, a³+b³+c³−3abc के सभी रूप और PT² = PA × PB प्रमेय पर मजबूत पकड़ बनाएं।"
                            ),
                            simpleExplanation = LocalizedText(
                                "In Trigonometry, when options are pure numbers (no θ), substitute θ = 45° (for sin/cos) or 0°/30° without causing division by zero!",
                                "త్రికోణమితిలో ఆప్షన్లు సంఖ్యలు అయితే θ = 45° లేదా 30° పెట్టి వేగంగా జవాబు కనుగొనండి.",
                                "त्रिकोणमिति में यदि विकल्प संख्यात्मक हों तो θ = 45° या 30° रखकर तुरंत उत्तर पाएं।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("If x + 1/x = k → x² + 1/x² = k² − 2; x³ + 1/x³ = k³ − 3k", "x + 1/x = k అయితే x²+1/x² = k²−2; x³+1/x³ = k³−3k", "यदि x + 1/x = k तो x²+1/x² = k²−2; x³+1/x³ = k³−3k"),
                                LocalizedText("a³ + b³ + c³ − 3abc = ½(a+b+c)[(a−b)² + (b−c)² + (c−a)²]", "a³+b³+c³−3abc = ½(a+b+c)[(a−b)²+(b−c)²+(c−a)²]", "a³+b³+c³−3abc = ½(a+b+c)[(a−b)²+(b−c)²+(c−a)²]"),
                                LocalizedText("Tangent-Secant: PT² = PA × PB; Intersecting Chords: PA × PB = PC × PD", "స్పర్శరేఖ-ఛేదనరేఖ: PT² = PA × PB", "स्पर्श-छेदक प्रमेय: PT² = PA × PB")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("If secθ + tanθ = p, then secθ − tanθ = 1/p immediately!", "secθ + tanθ = p అయితే secθ − tanθ = 1/p అవుతుంది.", "यदि secθ + tanθ = p है, तो secθ − tanθ = 1/p होगा।"),
                                LocalizedText("Maximum/Minimum of (a sinθ + b cosθ) is ±√(a² + b²).", "(a sinθ + b cosθ) గరిష్ట/కనిష్ట విలువ ±√(a²+b²).", "(a sinθ + b cosθ) का अधिकतम/न्यूनतम मान ±√(a²+b²) होता है।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "If x + 1/x = 5, find the value of x³ + 1/x³.",
                                        "x + 1/x = 5 అయితే, x³ + 1/x³ విలువ ఎంత?",
                                        "यदि x + 1/x = 5 है, तो x³ + 1/x³ का मान ज्ञात करें।"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("Apply k³ − 3k with k = 5.", "k = 5 తో k³ − 3k సూత్రాన్ని వాడండి.", "k = 5 के साथ k³ − 3k लागू करें।"),
                                        LocalizedText("5³ − 3(5) = 125 − 15 = 110.", "125 − 15 = 110.", "125 − 15 = 110।")
                                    ),
                                    finalAnswer = "110"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Pythagorean Triplets to memorize: (3,4,5), (5,12,13), (7,24,25), (8,15,17), (9,40,41), (20,21,29).", "ముఖ్యమైన పైథాగరస్ త్రయాలు: (3,4,5), (5,12,13), (8,15,17), (20,21,29).", "प्रमुख पाइथागोरस त्रिक: (3,4,5), (5,12,13), (8,15,17), (20,21,29)।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier I 2023 Shift 1", "SSC CGL Tier II 2024")
                        )
                    )
                )
            )
        ),
        Subject(
            id = "reasoning",
            title = LocalizedText(
                "General Intelligence & Reasoning",
                "జనరల్ ఇంటెలిజెన్స్ & రీజనింగ్",
                "सामान्य बुद्धिमत्ता और तर्कशक्ति"
            ),
            shortTitle = LocalizedText("Reasoning", "రీజనింగ్", "तर्कशक्ति"),
            description = LocalizedText(
                "Verbal & Non-Verbal Reasoning, Syllogisms, Coding-Decoding, Number Series, Seating & Critical Reasoning (Tier I 50M + Tier II 90M).",
                "వెర్బల్ & నాన్-వెర్బల్ రీజనింగ్, సిల్లోజిజమ్స్, కోడింగ్-డీకోడింగ్, సంఖ్యా శ్రేణులు మరియు సీటింగ్ అరేంజ్‌మెంట్.",
                "शाब्दिक व अशाब्दिक तर्कशक्ति, न्याय निगमन, कोडिंग-डिकोडिंग, संख्या श्रृंखला और बैठक व्यवस्था।"
            ),
            tier = ExamTier.BOTH,
            weightageInfo = "Tier I: 25 Q (50M) • Tier II: 30 Q (90M)",
            accentHex = 0xFF8B5CF6,
            chapters = listOf(
                Chapter(
                    id = "reas_ch1",
                    subjectId = "reasoning",
                    title = LocalizedText("Syllogism, Coding & Number Series", "సిల్లోజిజమ్, కోడింగ్ & సంఖ్యా శ్రేణి", "न्याय निगमन, कोडिंग और संख्या श्रृंखला"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "reas_syllogism",
                            chapterId = "reas_ch1",
                            subjectId = "reasoning",
                            title = LocalizedText(
                                "Syllogism 100-50 Rule & Either-Or Conditions",
                                "సిల్లోజిజమ్ 100-50 నియమం & Either-Or షరతులు",
                                "न्याय निगमन 100-50 नियम और या-तो शर्तें"
                            ),
                            subtopics = listOf(
                                LocalizedText("Venn Diagram vs 100-50 Method", "వెన్ చిత్రం vs 100-50 పద్ధతి", "वेन आरेख बनाम 100-50 विधि"),
                                LocalizedText("Complementary Pair (Either I or II)", "Either I or II జతలు", "पूरक युग्म (या तो I या II)"),
                                LocalizedText("Possibility Cases (Tier II Critical Reasoning)", "సంభావ్యత కేసులు (టైర్ II)", "संभावना वाले निष्कर्ष")
                            ),
                            tier = ExamTier.BOTH,
                            difficulty = Difficulty.EASY,
                            estimatedMinutes = 25,
                            detailedExplanation = LocalizedText(
                                "Syllogisms are one of the highest-accuracy topics in SSC CGL. Assign values: All (100, 50), Some (50, 50), No (100, 100), Some Not (50, 100). To link two statements, the common middle term must carry 100 at least once. Remember: from two positive statements, a negative conclusion NEVER follows.",
                                "సిల్లోజిజమ్స్‌లో 100% ఖచ్చితత్వం సాధించవచ్చు. All (100, 50), Some (50, 50), No (100, 100) విలువలను కేటాయించండి. రెండు పాజిటివ్ వాక్యాల నుండి నెగటివ్ నిర్ణయం ఎప్పుడూ రాదు.",
                                "न्याय निगमन में 100% सटीकता संभव है। All (100,50), Some (50,50), No (100,100) मान दें। दो सकारात्मक कथनों से कभी नकारात्मक निष्कर्ष नहीं निकलता।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Think of 100 as ₹100 income and 50 as ₹50 income: you can spend 50 from 100, NEVER 100 from 50!",
                                "100 నుండి 50 ఖర్చు చేయవచ్చు కానీ 50 నుండి 100 ఖర్చు చేయలేము—ఇదే 100-50 నియమం!",
                                "100 से 50 खर्च किया जा सकता है, लेकिन 50 से 100 कभी नहीं!"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Either-Or Rule: Both conclusions individually false + Same subject & predicate + One positive & one negative (Some + No or Some + Some Not).", "Either-Or: రెండూ విడిగా తప్పు + ఒకే పదాలు + ఒక పాజిటివ్ & ఒక నెగటివ్.", "या-तो शर्त: दोनों अकेले असत्य + समान पद + एक सकारात्मक व एक नकारात्मक।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("EJOTY (5, 10, 15, 20, 25) & Opposite Letter Pairs (AZ, BY, CX, DW, EV, FU, GT, HS, IR, JQ, KP, LO, MN) solve Coding-Decoding in 10 seconds.", "EJOTY (5,10,15,20,25) మరియు వ్యతిరేక అక్షరాల జతలు కోడింగ్ ప్రశ్నలను 10 సెకన్లలో సాధిస్తాయి.", "EJOTY और विपरीत अक्षर युग्म (AZ, BY, CX...) से कोडिंग 10 सेकंड में हल होती है।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "Statements: All pens are books. Some books are bags. Conclusion I: Some pens are bags. II: Some bags are books.",
                                        "వాక్యాలు: అన్ని పెన్నులు పుస్తకాలు. కొన్ని పుస్తకాలు బ్యాగులు. నిర్ణయం I: కొన్ని పెన్నులు బ్యాగులు. II: కొన్ని బ్యాగులు పుస్తకాలు.",
                                        "कथन: सभी पेन किताबें हैं। कुछ किताबें बैग हैं। निष्कर्ष I: कुछ पेन बैग हैं। II: कुछ बैग किताबें हैं।"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("Common term 'books' has 50 in both statements → no definite link between pens and bags → I is False.", "'పుస్తకాలు' రెండు చోట్లా 50 కాబట్టి పెన్నులు-బ్యాగుల మధ్య ఖచ్చితమైన సంబంధం లేదు → I తప్పు.", "'किताबें' दोनों जगह 50 हैं → I असत्य है।"),
                                        LocalizedText("'Some books are bags' directly converts to 'Some bags are books' → II is True.", "రెండో వాక్యం నుండి 'కొన్ని బ్యాగులు పుస్తకాలు' నేరుగా నిజం → II నిజం.", "'कुछ किताबें बैग हैं' से 'कुछ बैग किताबें हैं' सीधे सत्य है → II सत्य।")
                                    ),
                                    finalAnswer = "Only Conclusion II follows"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Reasoning is the highest-scoring section: target 46+/50 in Tier I within 13 minutes.", "టైర్ I లో రీజనింగ్‌లో 13 నిమిషాల్లో 46+/50 స్కోర్ లక్ష్యంగా పెట్టుకోండి.", "टियर I में तर्कशक्ति में 13 मिनट में 46+/50 अंक का लक्ष्य रखें।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier I 2024 Shift 2", "SSC CGL Tier II 2023")
                        )
                    )
                )
            )
        ),
        Subject(
            id = "english",
            title = LocalizedText(
                "English Language & Comprehension",
                "ఇంగ్లీష్ భాష & కాంప్రహెన్షన్",
                "अंग्रेजी भाषा और बोधगम्यता"
            ),
            shortTitle = LocalizedText("English", "ఇంగ్లీష్", "अंग्रेजी"),
            description = LocalizedText(
                "Highest weightage in Tier II (135 marks — 45 Questions)! Grammar, Cloze Test, Reading Comprehension, Voice, Narration, Vocab & Parajumbles.",
                "టైర్ II లో అత్యధిక వెయిటేజీ (135 మార్కులు — 45 ప్రశ్నలు)! వ్యాకరణం, క్లోజ్ టెస్ట్, రీడింగ్ కాంప్రహెన్షన్ & వొక్యాబులరీ.",
                "टियर II में सर्वाधिक भार (135 अंक — 45 प्रश्न)! व्याकरण, क्लोज़ टेस्ट, रीडिंग कॉम्प्रिहेंशन और शब्दावली।"
            ),
            tier = ExamTier.BOTH,
            weightageInfo = "Tier I: 25 Q (50M) • Tier II: 45 Q (135M)",
            accentHex = 0xFF06B6D4,
            chapters = listOf(
                Chapter(
                    id = "eng_ch1",
                    subjectId = "english",
                    title = LocalizedText("Core Grammar, Voice & Narration", "వ్యాకరణం, వాయిస్ & నరేషన్", "व्याकरण, वाच्य और प्रत्यक्ष-अप्रत्यक्ष कथन"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "eng_sva_voice",
                            chapterId = "eng_ch1",
                            subjectId = "english",
                            title = LocalizedText(
                                "Subject-Verb Agreement, Conditionals & Active-Passive Elimination",
                                "సబ్జెక్ట్-వెర్బ్ అగ్రిమెంట్, కండిషనల్స్ & యాక్టివ్-ప్యాసివ్",
                                "कर्ता-क्रिया समन्वय, कंडीशनल्स और एक्टिव-पैसिव"
                            ),
                            subtopics = listOf(
                                LocalizedText("Neither...nor / Not only...but also Proximity Rule", "Neither...nor సమీప కర్త నియమం", "Neither...nor निकटता नियम"),
                                LocalizedText("3 Conditional Structures (Type 1, 2, 3)", "3 కండిషనల్ నిర్మాణాలు", "3 शर्त वाक्य संरचनाएं"),
                                LocalizedText("3-Second Verb Elimination for Active/Passive", "యాక్టివ్-ప్యాసివ్ 3-సెకన్ల ఎలిమినేషన్", "एक्टिव-पैसिव 3-सेकंड उन्मूलन")
                            ),
                            tier = ExamTier.BOTH,
                            difficulty = Difficulty.MEDIUM,
                            estimatedMinutes = 30,
                            detailedExplanation = LocalizedText(
                                "English decides final rank in SSC CGL Tier II (45 questions = 135 marks). In Error Spotting, check Subject-Verb Agreement first: words joined by 'as well as, along with, together with' follow the FIRST subject, whereas 'either...or, neither...nor' follow the NEAREST subject. For Active/Passive Voice, NEVER change the tense—simply locate 'be + V3' (is/was/been/being + V3) and eliminate wrong options in 3 seconds.",
                                "టైర్ II లో 135 మార్కులతో ఇంగ్లీష్ ర్యాంక్‌ను నిర్ణయిస్తుంది. 'as well as, along with' తో కలిపినప్పుడు మొదటి సబ్జెక్ట్ ప్రకారం క్రియ వస్తుంది. యాక్టివ్-ప్యాసివ్‌లో కాలం (tense) ఎప్పుడూ మారదు—సరైన 'be + V3' రూపాన్ని చూసి 3 సెకన్లలో ఆప్షన్ ఎంచుకోండి.",
                                "टियर II में 135 अंकों के साथ अंग्रेजी अंतिम रैंक तय करती है। 'as well as, along with' में क्रिया पहले कर्ता के अनुसार आती है, जबकि 'neither...nor' में निकटतम कर्ता के अनुसार। एक्टिव-पैसिव में काल कभी नहीं बदलता।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Voice never changes tense; Narration shifts tense back one step when the reporting verb is in the past!",
                                "వాయిస్‌లో కాలం మారదు; నరేషన్‌లో రిపోర్టింగ్ వెర్బ్ భూతకాలంలో ఉంటే కాలం ఒక అడుగు వెనక్కి వెళ్తుంది.",
                                "वॉइस में टेंस नहीं बदलता; नरेशन में रिपोर्टिंग वर्ब भूतकाल होने पर टेंस एक कदम पीछे जाता है।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Type 3 Conditional: If + Subject + had + V3, Subject + would have + V3.", "టైప్ 3 కండిషనల్: If + had + V3 → would have + V3.", "टाइप 3 कंडीशनल: If + had + V3 → would have + V3।"),
                                LocalizedText("No sooner ... than (NEVER 'when'); Hardly / Scarcely ... when (NEVER 'than').", "No sooner ... than; Hardly/Scarcely ... when.", "No sooner ... than; Hardly/Scarcely ... when।"),
                                LocalizedText("Passive of Continuous Tense always contains 'being + V3'; Perfect Tense always contains 'been + V3'.", "Continuous → being + V3; Perfect → been + V3.", "Continuous → being + V3; Perfect → been + V3।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("Look only at the auxiliary verb in Voice/Narration options first—90% of SSC CGL questions drop 3 distractors immediately.", "వాయిస్/నరేషన్‌లో ముందుగా సహాయక క్రియ (auxiliary verb) మాత్రమే చూడండి—3 తప్పు ఆప్షన్లు వెంటనే తొలగిపోతాయి.", "वॉइस/नरेशन में पहले केवल सहायक क्रिया देखें—3 गलत विकल्प तुरंत कट जाते हैं।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "Spot the error: 'No sooner did the train arrived at the station than the passengers rushed in.'",
                                        "తప్పును గుర్తించండి: 'No sooner did the train arrived at the station than the passengers rushed in.'",
                                        "त्रुटि पहचानें: 'No sooner did the train arrived at the station than the passengers rushed in.'"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("After 'did' (inversion after No sooner), always use base verb V1, not V2.", "'did' తర్వాత ఎల్లప్పుడూ క్రియ మొదటి రూపం (V1) వాడాలి.", "'did' के बाद हमेशा क्रिया का पहला रूप (V1) प्रयोग होता है।"),
                                        LocalizedText("Replace 'arrived' with 'arrive'. Note 'than' is correctly paired with 'No sooner'.", "'arrived' బదులు 'arrive' వాడాలి.", "'arrived' के स्थान पर 'arrive' होगा।")
                                    ),
                                    finalAnswer = "Replace 'arrived' with 'arrive'"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Tier II includes 3 Reading Comprehension passages + 1 Cloze Test = ~20 high-value questions.", "టైర్ II లో 3 ప్యాసేజ్‌లు + 1 క్లోజ్ టెస్ట్ నుండి ~20 ప్రశ్నలు వస్తాయి.", "टियर II में 3 गद्यांश + 1 क्लोज़ टेस्ट से लगभग 20 प्रश्न आते हैं।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier II 2023", "SSC CGL Tier I 2024 Shift 4")
                        )
                    )
                )
            )
        ),
        Subject(
            id = "ga",
            title = LocalizedText(
                "General Awareness (Polity, History, Geo, Science)",
                "జనరల్ అవేర్‌నెస్ (రాజ్యాంగం, చరిత్ర, భూగోళం, సైన్స్)",
                "सामान्य जागरूकता (राजव्यवस्था, इतिहास, भूगोल, विज्ञान)"
            ),
            shortTitle = LocalizedText("GA / GK", "జనరల్ నాలెడ్జ్", "सामान्य ज्ञान"),
            description = LocalizedText(
                "Indian Constitution, Modern History, Geography, Economics, Static GK, General Science & Current Affairs (Tier I 50M + Tier II 75M).",
                "భారత రాజ్యాంగం, ఆధునిక చరిత్ర, భూగోళశాస్త్రం, ఆర్థికశాస్త్రం, స్టాటిక్ GK & సైన్స్.",
                "भारतीय संविधान, आधुनिक इतिहास, भूगोल, अर्थव्यवस्था, स्टैटिक GK और विज्ञान।"
            ),
            tier = ExamTier.BOTH,
            weightageInfo = "Tier I: 25 Q (50M) • Tier II: 25 Q (75M)",
            accentHex = 0xFFF59E0B,
            chapters = listOf(
                Chapter(
                    id = "ga_ch1",
                    subjectId = "ga",
                    title = LocalizedText("Indian Polity & Constitution", "భారత రాజ్యాంగం & పాలిటీ", "भारतीय राजव्यवस्था और संविधान"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "ga_polity_fr",
                            chapterId = "ga_ch1",
                            subjectId = "ga",
                            title = LocalizedText(
                                "Fundamental Rights (Art. 12–35), DPSP & Major Amendments",
                                "ప్రాథమిక హక్కులు (అధికరణ 12–35), DPSP & రాజ్యాంగ సవరణలు",
                                "मौलिक अधिकार (अनुच्छेद 12–35), DPSP और प्रमुख संशोधन"
                            ),
                            subtopics = listOf(
                                LocalizedText("6 Fundamental Rights & 5 Writs (Art. 32)", "6 ప్రాథమిక హక్కులు & 5 రిట్లు", "6 मौलिक अधिकार व 5 रिट"),
                                LocalizedText("Fundamental Duties — Art. 51A (42nd & 86th Amend.)", "ప్రాథమిక విధులు — అధికరణ 51A", "मौलिक कर्तव्य — अनुच्छेद 51A"),
                                LocalizedText("Key Amendments: 42nd, 44th, 61st, 73rd, 86th, 101st", "ముఖ్య సవరణలు: 42, 44, 61, 73, 86, 101", "प्रमुख संशोधन: 42वां, 44वां, 73वां, 101वां")
                            ),
                            tier = ExamTier.BOTH,
                            difficulty = Difficulty.MEDIUM,
                            estimatedMinutes = 30,
                            detailedExplanation = LocalizedText(
                                "Indian Polity is the most predictable scoring pillar of SSC CGL General Awareness. Fundamental Rights (Part III, Articles 12–35) were inspired by the US Bill of Rights. Article 32 (Right to Constitutional Remedies) was called the 'Heart and Soul of the Constitution' by Dr. B.R. Ambedkar. Fundamental Duties (Part IVA, Article 51A) were added by the 42nd Amendment (1976) on the recommendation of the Swaran Singh Committee.",
                                "SSC CGL జనరల్ అవేర్‌నెస్‌లో పాలిటీ అత్యంత నమ్మకమైన స్కోరింగ్ విభాగం. ప్రాథమిక హక్కులు (భాగం III, అధికరణలు 12–35) అమెరికా రాజ్యాంగం నుండి గ్రహించబడ్డాయి. డా. బి.ఆర్. అంబేద్కర్ అధికరణ 32ను రాజ్యాంగానికి ఆత్మ మరియు హృదయంగా పేర్కొన్నారు.",
                                "भारतीय राजव्यवस्था SSC CGL में सबसे विश्वसनीय स्कोरिंग खंड है। मौलिक अधिकार (भाग III, अनुच्छेद 12–35) अमेरिकी संविधान से लिए गए हैं। डॉ. भीमराव अंबेडकर ने अनुच्छेद 32 को संविधान की आत्मा कहा।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Remember Part III = Rights (12–35, USA), Part IV = DPSP (36–51, Ireland), Part IVA = Duties (51A, USSR).",
                                "భాగం III = హక్కులు (USA), భాగం IV = ఆదేశిక సూత్రాలు (ఐర్లాండ్), భాగం IVA = విధులు (USSR).",
                                "भाग III = अधिकार (USA), भाग IV = नीति निदेशक तत्व (आयरलैंड), भाग IVA = कर्तव्य (USSR)।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Art. 17: Abolition of Untouchability | Art. 18: Abolition of Titles | Art. 21A: Free Education (6–14 yrs, 86th Amend. 2002).", "అధికరణ 17: అంటరానితనం నిర్మూలన | 21A: ఉచిత విద్య (86వ సవరణ).", "अनुच्छेद 17: अस्पृश्यता उन्मूलन | अनुच्छेद 21A: निःशुल्क शिक्षा (86वां संशोधन)।"),
                                LocalizedText("Art. 40: Village Panchayats | Art. 44: Uniform Civil Code | Art. 50: Separation of Judiciary from Executive.", "అధికరణ 40: గ్రామ పంచాయతీలు | 44: ఉమ్మడి పౌర స్మృతి.", "अनुच्छेद 40: ग्राम पंचायत | अनुच्छेद 44: समान नागरिक संहिता।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("5 Writs Mnemonic 'H-M-P-C-Q': Habeas Corpus, Mandamus, Prohibition, Certiorari, Quo Warranto.", "5 రిట్ల కోడ్ 'H-M-P-C-Q': హెబియస్ కార్పస్, మాండమస్, ప్రొహిబిషన్, సెర్షియోరరీ, కో-వారెంటో.", "5 रिट का सूत्र 'H-M-P-C-Q': बंदी प्रत्यक्षीकरण, परमादेश, प्रतिषेध, उत्प्रेषण, अधिकार पृच्छा।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "Which Constitutional Amendment lowered the voting age in India from 21 years to 18 years?",
                                        "భారతదేశంలో ఓటింగ్ వయసును 21 నుండి 18 ఏళ్లకు తగ్గించిన రాజ్యాంగ సవరణ ఏది?",
                                        "किस संविधान संशोधन द्वारा भारत में मतदान की आयु 21 वर्ष से घटाकर 18 वर्ष की गई?"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("The 61st Constitutional Amendment Act, 1988 (enforced March 1989) amended Article 326.", "61వ రాజ్యాంగ సవరణ చట్టం, 1988 అధికరణ 326 ను సవరించింది.", "61वें संविधान संशोधन अधिनियम, 1988 ने अनुच्छेद 326 में संशोधन किया।")
                                    ),
                                    finalAnswer = "61st Amendment Act, 1988"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("42nd Amendment (1976) is known as the 'Mini Constitution' — added Socialist, Secular, Integrity to the Preamble.", "42వ సవరణ (1976) ను 'మినీ రాజ్యాంగం' అంటారు.", "42वें संशोधन (1976) को 'लघु संविधान' कहा जाता है।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier I 2023 Shift 4", "SSC CGL Tier I 2024 Shift 2")
                        )
                    )
                )
            )
        ),
        Subject(
            id = "computer",
            title = LocalizedText(
                "Computer Knowledge (Tier II Module)",
                "కంప్యూటర్ నాలెడ్జ్ (టైర్ II మాడ్యూల్)",
                "कंप्यूटर ज्ञान (टियर II मॉड्यूल)"
            ),
            shortTitle = LocalizedText("Computer", "కంప్యూటర్", "कंप्यूटर"),
            description = LocalizedText(
                "Mandatory qualifying & CPT high-cutoff module in Tier II (20 Questions, 60 Marks, −1 negative marking). Architecture, Networking, Cyber Security & MS Office.",
                "టైర్ II లో తప్పనిసరి క్వాలిఫైయింగ్ మాడ్యూల్ (20 ప్రశ్నలు, 60 మార్కులు). ఆర్కిటెక్చర్, నెట్‌వర్కింగ్, సైబర్ సెక్యూరిటీ & MS ఆఫీస్.",
                "टियर II में अनिवार्य अर्हक मॉड्यूल (20 प्रश्न, 60 अंक, −1 नकारात्मक अंकन)। नेटवर्किंग, साइबर सुरक्षा और MS Office।"
            ),
            tier = ExamTier.TIER_2,
            weightageInfo = "Tier II Sec III: 20 Q (60M) • Qualifying + CPT",
            accentHex = 0xFF10B981,
            chapters = listOf(
                Chapter(
                    id = "comp_ch1",
                    subjectId = "computer",
                    title = LocalizedText("Architecture, Networking & MS Office", "ఆర్కిటెక్చర్, నెట్‌వర్కింగ్ & MS ఆఫీస్", "आर्किटेक्चर, नेटवर्किंग और MS Office"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "comp_net_office",
                            chapterId = "comp_ch1",
                            subjectId = "computer",
                            title = LocalizedText(
                                "Memory Hierarchy, OSI Layers, Ports & Excel/Word Shortcuts",
                                "మెమరీ క్రమం, OSI లేయర్లు, పోర్ట్‌లు & MS Excel షార్ట్‌కట్స్",
                                "मेमोरी पदानुक्रम, OSI लेयर और MS Excel शॉर्टकट"
                            ),
                            subtopics = listOf(
                                LocalizedText("Registers → Cache (SRAM) → RAM (DRAM) → SSD", "రిజిస్టర్లు → క్యాష్ → RAM → SSD", "रजिस्टर → कैश → RAM → SSD"),
                                LocalizedText("7 OSI Layers & TCP/IP Protocols (HTTP 80, HTTPS 443, SMTP 25)", "7 OSI లేయర్లు & ప్రోటోకాల్స్", "7 OSI लेयर और प्रोटोकॉल"),
                                LocalizedText("MS Excel Functions & Keyboard Shortcuts", "MS Excel ఫంక్షన్లు & షార్ట్‌కట్స్", "MS Excel फ़ंक्शन और शॉर्टकट")
                            ),
                            tier = ExamTier.TIER_2,
                            difficulty = Difficulty.MEDIUM,
                            estimatedMinutes = 25,
                            detailedExplanation = LocalizedText(
                                "Many high-scoring candidates lose top posts like ASO in CSS or Inspector GST solely by missing the Computer Proficiency Test (CPT) cutoff in Tier II! Focus on CPU Memory Speed Hierarchy (Registers fastest > L1/L2 Cache > RAM > Secondary Storage), OSI 7 Layers (Physical, Data Link, Network, Transport, Session, Presentation, Application), Cyber threats (Phishing, Trojan, Ransomware, Zero-day), and MS Office 365 shortcuts.",
                                "టైర్ II లో ASO (CSS), GST ఇన్‌స్పెక్టర్ వంటి పోస్టులకు కంప్యూటర్ CPT కటాఫ్ దాటడం అత్యంత కీలకం. CPU మెమరీ వేగ క్రమం, OSI 7 లేయర్లు, సైబర్ సెక్యూరిటీ మరియు MS Word/Excel షార్ట్‌కట్‌లపై దృష్టి పెట్టండి.",
                                "टियर II में ASO (CSS) व GST इंस्पेक्टर जैसे पदों के लिए कंप्यूटर CPT कटऑफ पार करना अनिवार्य है। मेमोरी गति क्रम, OSI 7 लेयर, साइबर सुरक्षा और MS Office शॉर्टकट पर विशेष ध्यान दें।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Remember OSI layers bottom-to-top with: 'Please Do Not Throw Sausage Pizza Away'!",
                                "OSI 7 లేయర్ల కోసం 'Please Do Not Throw Sausage Pizza Away' కోడ్ గుర్తుంచుకోండి!",
                                "OSI की 7 परतों के लिए 'Please Do Not Throw Sausage Pizza Away' याद रखें!"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Speed Order: CPU Registers > Cache (SRAM) > Main Memory (DRAM) > SSD > HDD.", "వేగ క్రమం: రిజిస్టర్ > క్యాష్ (SRAM) > RAM (DRAM) > SSD > HDD.", "गति क्रम: रजिस्टर > कैश (SRAM) > RAM (DRAM) > SSD > HDD।"),
                                LocalizedText("Common Ports: FTP=21, SSH=22, SMTP=25, DNS=53, HTTP=80, POP3=110, HTTPS=443.", "పోర్ట్‌లు: FTP=21, SMTP=25, DNS=53, HTTP=80, HTTPS=443.", "प्रमुख पोर्ट: FTP=21, SMTP=25, DNS=53, HTTP=80, HTTPS=443।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("MS Excel: Ctrl + ; inserts current date | Ctrl + Shift + ; inserts current time | F2 edits active cell.", "MS Excel: Ctrl+; తేదీ | Ctrl+Shift+; సమయం | F2 సెల్ ఎడిట్.", "MS Excel: Ctrl+; दिनांक | Ctrl+Shift+; समय | F2 सेल संपादन।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "Which type of memory is used to build CPU Cache due to its ultra-low access latency?",
                                        "అత్యంత వేగవంతమైన CPU క్యాష్ మెమరీని తయారు చేయడానికి ఏ మెమరీని వాడతారు?",
                                        "अत्यंत तेज CPU कैश मेमोरी बनाने के लिए किस मेमोरी का उपयोग किया जाता है?"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("Static RAM (SRAM) uses flip-flops and needs no periodic refreshing, making it faster than Dynamic RAM (DRAM).", "SRAM ఫ్లిప్-ఫ్లాప్‌లను వాడుతుంది మరియు రిఫ్రెష్ అవసరం లేదు, కనుక DRAM కంటే వేగవంతమైనది.", "SRAM फ्लिप-फ्लॉप का उपयोग करती है और रिफ्रेश की आवश्यकता नहीं होती, इसलिए यह DRAM से तेज है।")
                                    ),
                                    finalAnswer = "SRAM (Static Random Access Memory)"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Qualifying minimum is 30% (UR), 25% (OBC/EWS), 20% (Others), while CPT posts require higher scores.", "కనీస క్వాలిఫైయింగ్ UR: 30%, OBC/EWS: 25%, ఇతరులు: 20%.", "न्यूनतम अर्हता UR: 30%, OBC/EWS: 25%, अन्य: 20% है।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier II 2023", "SSC CGL Tier II 2024")
                        )
                    )
                )
            )
        ),
        Subject(
            id = "dest",
            title = LocalizedText(
                "Data Entry Speed Test (DEST — Tier II)",
                "డేటా ఎంట్రీ స్పీడ్ టెస్ట్ (DEST — టైర్ II)",
                "डेटा एंट्री स्पीड टेस्ट (DEST — टियर II)"
            ),
            shortTitle = LocalizedText("DEST", "టైపింగ్", "टाइपिंग"),
            description = LocalizedText(
                "2,000 Key Depressions in 15 minutes (~27 WPM effective speed). Strict error percentage cutoffs for Tax Assistant & CPT posts.",
                "15 నిమిషాల్లో 2,000 కీ డిప్రెషన్లు (~27 WPM వేగం). ట్యాక్స్ అసిస్టెంట్ & CPT పోస్టులకు కఠినమైన ఎర్రర్ పరిమితులు.",
                "15 मिनट में 2,000 की-डिप्रेशन (~27 WPM गति)। टैक्स असिस्टेंट और CPT पदों के लिए सख्त त्रुटि सीमा।"
            ),
            tier = ExamTier.TIER_2,
            weightageInfo = "Tier II Sec III Mod II: 2000 Keystrokes / 15 Mins",
            accentHex = 0xFFEC4899,
            chapters = listOf(
                Chapter(
                    id = "dest_ch1",
                    subjectId = "dest",
                    title = LocalizedText("DEST Evaluation Rules & Typing Mastery", "DEST నియమాలు & టైపింగ్ నైపుణ్యం", "DEST मूल्यांकन नियम और टाइपिंग कौशल"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "dest_rules",
                            chapterId = "dest_ch1",
                            subjectId = "dest",
                            title = LocalizedText(
                                "Keystroke Calculation, Full vs Half Mistakes & Accuracy Targets",
                                "కీస్ట్రోక్ లెక్కింపు, పూర్తి vs సగం తప్పులు & ఖచ్చితత్వ లక్ష్యాలు",
                                "कीस्ट्रोक गणना, पूर्ण बनाम अर्ध त्रुटि और सटीकता लक्ष्य"
                            ),
                            subtopics = listOf(
                                LocalizedText("2000 Key Depressions = ~400 standard words in 15 mins", "15 నిమిషాల్లో 2000 కీస్ట్రోక్స్", "15 मिनट में 2000 कीस्ट्रोक"),
                                LocalizedText("Allowed Error %: 20% General / 5% CPT Posts (UR)", "అనుమతించబడిన తప్పుల శాతం", "अनुमत त्रुटि प्रतिशत"),
                                LocalizedText("Home-Row Touch Typing Posture", "హోమ్-రో టచ్ టైపింగ్ విధానం", "होम-रो टच टाइपिंग तकनीक")
                            ),
                            tier = ExamTier.TIER_2,
                            difficulty = Difficulty.EASY,
                            estimatedMinutes = 15,
                            detailedExplanation = LocalizedText(
                                "DEST is mandatory for all posts in SSC CGL Tier II (unless specifically exempted). You must type a passage of approximately 2,000 key depressions in 15 minutes (~26.7 WPM). For general qualifying posts, maximum allowed error is 20% (UR), 25% (OBC/EWS), 30% (Others). However, for posts requiring higher DEST standards (such as Tax Assistant CBDT/CBIC, ASO CSS/MEA/AFHQ), error tolerance drops to 5% (UR) and 7% (OBC/EWS/SC/ST).",
                                "SSC CGL టైర్ II లో DEST అన్ని పోస్టులకు తప్పనిసరి. 15 నిమిషాల్లో 2,000 కీ డిప్రెషన్లు టైప్ చేయాలి. సాధారణ పోస్టులకు 20% (UR) తప్పులు అనుమతించబడతాయి, కానీ ట్యాక్స్ అసిస్టెంట్ మరియు ASO పోస్టులకు కేవలం 5% (UR) లోపే తప్పులు ఉండాలి.",
                                "SSC CGL टियर II में DEST सभी पदों के लिए अनिवार्य है। 15 मिनट में 2,000 की-डिप्रेशन टाइप करने होते हैं। टैक्स असिस्टेंट व ASO पदों के लिए त्रुटि सीमा केवल 5% (UR) होती है।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Practice 15 minutes daily in our DEST Typing Lab targeting 35+ WPM and 97%+ accuracy so exam-day pressure never slows you down.",
                                "రోజుకు 15 నిమిషాలు మా DEST టైపింగ్ ల్యాబ్‌లో 35+ WPM మరియు 97%+ ఖచ్చితత్వంతో అభ్యసించండి.",
                                "प्रतिदिन 15 मिनट हमारे DEST टाइपिंग लैब में 35+ WPM और 97%+ सटीकता का अभ्यास करें।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("1 Standard Word = 5 Key Depressions (including spaces and punctuation).", "1 ప్రామాణిక పదం = 5 కీ డిప్రెషన్లు (స్పేస్‌లతో కలిపి).", "1 मानक शब्द = 5 की-डिप्रेशन (स्पेस सहित)।"),
                                LocalizedText("Net WPM = (Total Keystrokes / 5 − Errors) / Minutes.", "నెట్ WPM = (మొత్తం కీస్ట్రోక్స్ / 5 − తప్పులు) / నిమిషాలు.", "नेट WPM = (कुल कीस्ट्रोक / 5 − त्रुटियां) / मिनट।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("Never skip a full line—omitting a whole line counts every single skipped word as a full mistake!", "ఒక పూర్తి లైన్ ఎప్పుడూ వదిలివేయకండి—ప్రతి పదం పూర్తి తప్పుగా లెక్కించబడుతుంది!", "कभी भी पूरी पंक्ति न छोड़ें—छूटा हुआ हर शब्द पूर्ण त्रुटि माना जाता है!")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "If a candidate types 2,000 keystrokes in 15 minutes with 4 full mistakes (20 characters), what is the error percentage?",
                                        "ఒక అభ్యర్థి 15 నిమిషాల్లో 2,000 కీస్ట్రోక్స్ టైప్ చేసి 4 పూర్తి తప్పులు (20 అక్షరాలు) చేస్తే, తప్పుల శాతం ఎంత?",
                                        "यदि अभ्यर्थी 15 मिनट में 2,000 कीस्ट्रोक में 4 पूर्ण त्रुटियां (20 अक्षर) करता है, तो त्रुटि प्रतिशत क्या होगा?"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("Error % = (20 / 2000) × 100 = 1.0% — well within the 5% CPT standard!", "తప్పుల శాతం = (20 / 2000) × 100 = 1.0% — 5% CPT ప్రమాణం కంటే చాలా మెరుగ్గా ఉంది!", "त्रुटि % = (20 / 2000) × 100 = 1.0% — 5% CPT मानक के भीतर सुरक्षित!")
                                    ),
                                    finalAnswer = "1.0% Error (99.0% Accuracy — Pass)"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Backspace key is enabled during the official SSC CGL DEST exam.", "అధికారిక SSC CGL DEST పరీక్షలో Backspace కీ పనిచేస్తుంది.", "आधिकारिक SSC CGL DEST परीक्षा में Backspace कुंजी सक्रिय रहती है।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier II Official Notice — DEST Guidelines")
                        )
                    )
                )
            )
        ),
        Subject(
            id = "statistics",
            title = LocalizedText(
                "Statistics (Tier II Paper II — JSO)",
                "గణాంకశాస్త్రం (టైర్ II పేపర్ II — JSO)",
                "सांख्यिकी (टियर II पेपर II — JSO)"
            ),
            shortTitle = LocalizedText("Statistics", "స్టాటిస్టిక్స్", "सांख्यिकी"),
            description = LocalizedText(
                "Dedicated Tier II Paper II for Junior Statistical Officer (JSO) & Statistical Investigator Gr. II: Central Tendency, Dispersion, Moments, Correlation, Probability & Sampling.",
                "జూనియర్ స్టాటిస్టికల్ ఆఫీసర్ (JSO) కోసం ప్రత్యేక టైర్ II పేపర్ II: సగటు, విస్తరణ, సహసంబంధం, సంభావ్యత & నమూనా సిద్ధాంతం.",
                "जूनियर स्टैटिस्टिकल ऑफिसर (JSO) हेतु टियर II पेपर II: केंद्रीय प्रवृत्ति, परिक्षेपण, सहसंबंध, प्रायिकता व प्रतिचयन।"
            ),
            tier = ExamTier.TIER_2,
            weightageInfo = "Tier II Paper II (JSO): 100 Q (200M) • −0.50 Negative",
            accentHex = 0xFF06B6D4,
            chapters = listOf(
                Chapter(
                    id = "stat_ch1",
                    subjectId = "statistics",
                    title = LocalizedText("Central Tendency, Dispersion & Skewness", "కేంద్ర ప్రవృత్తి, విస్తరణ & స్క్యూనెస్", "केंद्रीय प्रवृत्ति, परिक्षेपण व विषमता"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "stat_dispersion",
                            chapterId = "stat_ch1",
                            subjectId = "statistics",
                            title = LocalizedText(
                                "Mean, Median, Mode, Variance, Standard Deviation & CV",
                                "సగటు, మధ్యగతం, బాహుళకం, విచరణం & ప్రామాణిక విచలనం",
                                "माध्य, माध्यिका, बहुलक, प्रसरण व मानक विचलन"
                            ),
                            subtopics = listOf(
                                LocalizedText("Empirical Relation: Mode = 3 Median − 2 Mean", "అనుభావిక సంబంధం: Mode = 3 Median − 2 Mean", "आनुभविक संबंध: बहुलक = 3 माध्यिका − 2 माध्य"),
                                LocalizedText("Variance (σ²) & Standard Deviation (σ)", "విచరణం (σ²) మరియు ప్రామాణిక విచలనం (σ)", "प्रसरण (σ²) और मानक विचलन (σ)"),
                                LocalizedText("Coefficient of Variation (CV = σ/x̄ × 100)", "విచలన గుణకం (CV)", "विचरण गुणांक (CV)")
                            ),
                            tier = ExamTier.TIER_2,
                            difficulty = Difficulty.MODERATE,
                            estimatedMinutes = 35,
                            detailedExplanation = LocalizedText(
                                "Measures of Central Tendency summarize data around a center, while Measures of Dispersion quantify spread. Standard Deviation (σ) is independent of change of origin (adding/subtracting a constant k does not change σ) but depends on change of scale (multiplying each value by c multiplies σ by |c| and Variance σ² by c²). Coefficient of Variation (CV = (σ / Mean) × 100) is a pure unitless number used to compare consistency across datasets.",
                                "ప్రామాణిక విచలనం (σ) మూల బిందువు మార్పుపై ఆధారపడదు (ప్రతి విలువకు k కలిపినా σ మారదు), కానీ స్కేల్ మార్పుపై ఆధారపడుతుంది (c తో గుణిస్తే σ విలువ |c| రెట్లు అవుతుంది).",
                                "मानक विचलन (σ) मूल परिवर्तन से स्वतंत्र होता है, परंतु पैमाने (scale) के परिवर्तन से प्रभावित होता है। विचरण गुणांक (CV = σ/माध्य × 100) एक इकाई-रहित माप है।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Remember: Add/subtract a constant → SD unchanged! Multiply by k → SD scales by |k|, Variance scales by k².",
                                "గుర్తుంచుకోండి: స్థిరాంకాన్ని కలిపితే SD మారదు; k తో గుణిస్తే SD |k| రెట్లు, విచరణం k² రెట్లు అవుతుంది.",
                                "याद रखें: अचर जोड़ने पर मानक विचलन नहीं बदलता; k से गुणा करने पर SD |k| गुना व प्रसरण k² गुना होता है।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Mode ≈ 3 × Median − 2 × Mean (Moderately asymmetrical distribution).", "Mode ≈ 3 × Median − 2 × Mean.", "बहुलक ≈ 3 × माध्यिका − 2 × माध्य।"),
                                LocalizedText("Variance σ² = (Σx² / n) − (x̄)²  |  Coefficient of Variation (CV) = (σ / x̄) × 100.", "విచరణం σ² = (Σx² / n) − (x̄)² | CV = (σ / x̄) × 100.", "प्रसरण σ² = (Σx² / n) − (x̄)² | CV = (σ / x̄) × 100।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("Combined Variance: When two equal-mean groups merge, simply average their variances weighted by n₁ and n₂.", "ఒకే సగటు ఉన్న రెండు సమూహాలను కలిపినప్పుడు వాటి విచరణాల వెయిటెడ్ సగటు తీసుకోండి.", "समान माध्य वाले दो समूहों का संयुक्त प्रसरण उनके प्रसरणों का भारित औसत होता है।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "If the variance of a dataset is 16 and every observation is multiplied by 3 and increased by 5, find the new standard deviation.",
                                        "ఒక డేటా విచరణం 16 అయి, ప్రతి విలువను 3తో గుణించి 5 కలిపితే, కొత్త ప్రామాణిక విచలనం ఎంత?",
                                        "यदि किसी डेटा का प्रसरण 16 है और प्रत्येक मान को 3 से गुणा कर 5 जोड़ा जाए, तो नया मानक विचलन क्या होगा?"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("Original SD σ = √16 = 4.", "అసలు SD σ = √16 = 4.", "मूल मानक विचलन σ = √16 = 4।"),
                                        LocalizedText("Adding 5 has zero effect on SD; multiplying by 3 gives New SD = 3 × 4 = 12.", "5 కలపడం వల్ల SD మారదు; 3తో గుణించగా కొత్త SD = 3 × 4 = 12.", "5 जोड़ने का कोई प्रभाव नहीं; 3 से गुणा करने पर नया SD = 3 × 4 = 12।")
                                    ),
                                    finalAnswer = "12"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Karl Pearson's Correlation Coefficient (r) always lies between −1 and +1 and is independent of both origin and scale.", "కార్ల్ పియర్సన్ సహసంబంధ గుణకం (r) ఎల్లప్పుడూ −1 మరియు +1 మధ్య ఉంటుంది.", "कार्ल पियर्सन सहसंबंध गुणांक (r) सदैव −1 से +1 के बीच होता है।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier II Paper II (Statistics) 2023", "SSC CGL Tier II Paper II 2024")
                        )
                    )
                )
            )
        ),
        Subject(
            id = "finance_econ",
            title = LocalizedText(
                "Finance & Economics (Tier II Paper III — AAO)",
                "ఫైనాన్స్ & ఎకనామిక్స్ (టైర్ II పేపర్ III — AAO)",
                "वित्त और अर्थशास्त्र (टियर II पेपर III — AAO)"
            ),
            shortTitle = LocalizedText("Finance/Econ", "ఫైనాన్స్", "वित्त/अर्थ"),
            description = LocalizedText(
                "Dedicated Paper III for Assistant Audit Officer (AAO) & Assistant Accounts Officer: Financial Accounting, Depreciation, CAG, Finance Commission, RBI Monetary Policy & Fiscal Reforms.",
                "అసిస్టెంట్ ఆడిట్ ఆఫీసర్ (AAO) కోసం ప్రత్యేక పేపర్ III: ఫైనాన్షియల్ అకౌంటింగ్, CAG, ఫైనాన్స్ కమిషన్, RBI ద్రవ్య విధానం & ఆర్థిక సంస్కరణలు.",
                "सहायक लेखा परीक्षा अधिकारी (AAO) हेतु पेपर III: वित्तीय लेखांकन, CAG, वित्त आयोग, RBI मौद्रिक नीति व राजकोषीय सुधार।"
            ),
            tier = ExamTier.TIER_2,
            weightageInfo = "Tier II Paper III (AAO): 100 Q (200M) • Accounting 80M + Econ 120M",
            accentHex = 0xFFF59E0B,
            chapters = listOf(
                Chapter(
                    id = "fin_ch1",
                    subjectId = "finance_econ",
                    title = LocalizedText("Accounting Principles, Fiscal Policy & RBI", "అకౌంటింగ్ సూత్రాలు, ఆర్థిక విధానం & RBI", "लेखांकन सिद्धांत, राजकोषीय नीति व RBI"),
                    topics = listOf(
                        SyllabusTopic(
                            id = "fin_accounting_fiscal",
                            chapterId = "fin_ch1",
                            subjectId = "finance_econ",
                            title = LocalizedText(
                                "Golden Rules of Accounting, Fiscal Deficit & Monetary Policy",
                                "అకౌంటింగ్ గోల్డెన్ రూల్స్, ద్రవ్య లోటు & ద్రవ్య విధానం",
                                "लेखांकन के स्वर्णिम नियम, राजकोषीय घाटा व मौद्रिक नीति"
                            ),
                            subtopics = listOf(
                                LocalizedText("Personal, Real & Nominal Account Golden Rules", "వ్యక్తిగత, వాస్తవ & నామమాత్ర ఖాతాల నియమాలు", "व्यक्तिगत, वास्तविक व नाममात्र खातों के नियम"),
                                LocalizedText("Revenue Deficit, Fiscal Deficit & Primary Deficit", "రెవెన్యూ, ఫిస్కల్ & ప్రైమరీ లోటు", "राजस्व, राजकोषीय व प्राथमिक घाटा"),
                                LocalizedText("Repo Rate, CRR, SLR & Comptroller & Auditor General (Art. 148)", "రెపో రేటు, CRR, SLR & CAG (అధికరణ 148)", "रेपो दर, CRR, SLR और CAG (अनुच्छेद 148)")
                            ),
                            tier = ExamTier.TIER_2,
                            difficulty = Difficulty.MODERATE,
                            estimatedMinutes = 35,
                            detailedExplanation = LocalizedText(
                                "AAO Paper III combines Part A (Financial Accounting — 80 marks) and Part B (Economics & Governance — 120 marks). Master the Accounting Equation (Assets = Liabilities + Capital), the 3 Golden Rules (Personal: Debit the receiver, Credit the giver; Real: Debit what comes in, Credit what goes out; Nominal: Debit all expenses/losses, Credit all incomes/gains), and Fiscal Mathematics (Primary Deficit = Fiscal Deficit − Interest Payments).",
                                "AAO పేపర్ III లో ఫైనాన్షియల్ అకౌంటింగ్ (80M) మరియు ఎకనామిక్స్ & గవర్నెన్స్ (120M) ఉంటాయి. అకౌంటింగ్ సమీకరణం (ఆస్తులు = అప్పులు + మూలధనం) మరియు ప్రైమరీ లోటు = ఫిస్కల్ లోటు − వడ్డీ చెల్లింపులు కీలకం.",
                                "AAO पेपर III में वित्तीय लेखांकन (80 अंक) और अर्थशास्त्र (120 अंक) शामिल हैं। लेखांकन समीकरण (परिसंपत्तियां = देयताएं + पूंजी) और प्राथमिक घाटा = राजकोषीय घाटा − ब्याज भुगतान अत्यंत महत्वपूर्ण हैं।"
                            ),
                            simpleExplanation = LocalizedText(
                                "Primary Deficit = Fiscal Deficit − Interest Payments. CAG is appointed under Article 148 of the Constitution.",
                                "ప్రైమరీ లోటు = ఫిస్కల్ లోటు − వడ్డీ చెల్లింపులు. CAG అధికరణ 148 కింద నియమించబడతారు.",
                                "प्राथमिक घाटा = राजकोषीय घाटा − ब्याज भुगतान। CAG का प्रावधान अनुच्छेद 148 में है।"
                            ),
                            formulaeAndRules = listOf(
                                LocalizedText("Accounting Equation: Assets = Liabilities + Owner's Equity (Capital).", "ఆస్తులు = అప్పులు + యజమాని మూలధనం.", "परिसंपत्तियां = देयताएं + स्वामी की पूंजी।"),
                                LocalizedText("Fiscal Deficit = Total Expenditure − Total Receipts (excluding borrowings) | Primary Deficit = Fiscal Deficit − Interest Payments.", "ఫిస్కల్ లోటు = మొత్తం వ్యయం − రుణేతర రాబడులు.", "राजकोषीय घाटा = कुल व्यय − ऋण-रहित कुल प्राप्तियां।")
                            ),
                            shortcutsAndTricks = listOf(
                                LocalizedText("When RBI raises Repo Rate or CRR, money supply contracts (anti-inflationary / hawkish policy).", "RBI రెపో రేటు లేదా CRR పెంచితే మార్కెట్లో ద్రవ్య సరఫరా తగ్గుతుంది (ద్రవ్యోల్బణ నియంత్రణ).", "RBI द्वारा रेपो दर या CRR बढ़ाने पर मुद्रा आपूर्ति घटती है (मुद्रास्फीति नियंत्रण)।")
                            ),
                            solvedExamples = listOf(
                                SolvedExample(
                                    problem = LocalizedText(
                                        "If Fiscal Deficit is ₹15,000 crore and Interest Payments are ₹4,200 crore, find the Primary Deficit.",
                                        "ఫిస్కల్ లోటు ₹15,000 కోట్లు మరియు వడ్డీ చెల్లింపులు ₹4,200 కోట్లు అయితే, ప్రైమరీ లోటు ఎంత?",
                                        "यदि राजकोषीय घाटा ₹15,000 करोड़ और ब्याज भुगतान ₹4,200 करोड़ है, तो प्राथमिक घाटा ज्ञात करें।"
                                    ),
                                    solutionSteps = listOf(
                                        LocalizedText("Primary Deficit = Fiscal Deficit − Interest Payments = 15,000 − 4,200 = ₹10,800 crore.", "ప్రైమరీ లోటు = 15,000 − 4,200 = ₹10,800 కోట్లు.", "प्राथमिक घाटा = 15,000 − 4,200 = ₹10,800 करोड़।")
                                    ),
                                    finalAnswer = "₹10,800 crore"
                                )
                            ),
                            importantFacts = listOf(
                                LocalizedText("Finance Commission is constituted every 5 years by the President under Article 280.", "రాష్ట్రపతి అధికరణ 280 కింద ప్రతి 5 సంవత్సరాలకు ఫైనాన్స్ కమిషన్‌ను ఏర్పాటు చేస్తారు.", "अनुच्छेद 280 के अंतर्गत राष्ट्रपति प्रति 5 वर्ष पर वित्त आयोग का गठन करते हैं।")
                            ),
                            pyqReferences = listOf("SSC CGL Tier II Paper III (AAO) 2022", "SSC CGL Tier II Paper III 2023")
                        )
                    )
                )
            )
        )
    )

    val allTopics: List<SyllabusTopic> = subjects.flatMap { s -> s.chapters.flatMap { it.topics } }

    fun findSubject(subjectId: String): Subject? = subjects.firstOrNull { it.id == subjectId }
    fun findTopic(topicId: String): SyllabusTopic? = allTopics.firstOrNull { it.id == topicId }
}
