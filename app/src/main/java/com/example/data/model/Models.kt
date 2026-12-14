package com.example.data.model

enum class AppLanguage(val code: String, val nativeName: String, val shortLabel: String) {
    ENGLISH("en", "English", "EN"),
    TELUGU("te", "తెలుగు", "తె"),
    HINDI("hi", "हिन्दी", "हि");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class LocalizedText(
    val en: String,
    val te: String = en,
    val hi: String = en
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.TELUGU -> te
        AppLanguage.HINDI -> hi
    }
}

enum class Difficulty(val label: LocalizedText, val rank: Int) {
    BEGINNER(LocalizedText("Beginner", "ప్రాథమిక", "प्रारंभिक"), 1),
    EASY(LocalizedText("Easy", "సులభం", "आसान"), 2),
    MODERATE(LocalizedText("Moderate", "మధ్యస్థం", "मध्यम"), 3),
    MEDIUM(LocalizedText("Moderate", "మధ్యస్థం", "मध्यम"), 3),
    DIFFICULT(LocalizedText("Difficult", "కష్టం", "कठिन"), 4),
    HARD(LocalizedText("Advanced", "అడ్వాన్స్‌డ్", "उच्च स्तर"), 5),
    ADVANCED(LocalizedText("Advanced", "అడ్వాన్స్‌డ్", "उच्च स्तर"), 5);

    companion object {
        val fiveLevels: List<Difficulty> = listOf(BEGINNER, EASY, MODERATE, DIFFICULT, ADVANCED)
    }

    fun normalizedFiveLevel(): Difficulty = when (this) {
        MEDIUM -> MODERATE
        HARD -> ADVANCED
        else -> this
    }
}

enum class ExamTier(val label: String) {
    TIER_1("Tier I"),
    TIER_2("Tier II"),
    BOTH("Tier I & II")
}

enum class QuestionFormat(val label: LocalizedText) {
    MCQ(LocalizedText("Single Choice MCQ", "సింగిల్ ఛాయిస్ MCQ", "एकल विकल्प MCQ")),
    NUMERICAL(LocalizedText("Numerical", "సంఖ్యా ప్రశ్న", "संख्यात्मक")),
    STATEMENT_BASED(LocalizedText("Statement-Based", "ప్రకటన ఆధారిత", "कथन आधारित")),
    ASSERTION_REASONING(LocalizedText("Assertion-Reason", "వాదన-కారణం", "अभिकथन-कारण")),
    COMPREHENSION(LocalizedText("Comprehension", "పారాగ్రాఫ్ ప్రశ్న", "गद्यांश आधारित")),
    MATCH_FOLLOWING(LocalizedText("Match Following", "జతపరచండి", "सुमेलित करें"))
}

enum class VerificationStatus(val label: LocalizedText) {
    VERIFIED_OFFICIAL(LocalizedText("Verified Official", "అధికారిక ధృవీకరించబడింది", "आधिकारिक सत्यापित")),
    VERIFIED_PYQ(LocalizedText("Verified PYQ", "ధృవీకరించబడిన PYQ", "सत्यापित PYQ")),
    PRACTICE_ORIGINAL(LocalizedText("Original SSC Practice", "అసలు SSC ప్రాక్టీస్", "मौलिक SSC अभ्यास")),
    AI_GENERATED(LocalizedText("AI-Generated • Not PYQ", "AI-రూపొందించినది • PYQ కాదు", "AI-निर्मित • PYQ नहीं")),
    ADMIN_APPROVED(LocalizedText("Admin Approved", "అడ్మిన్ ఆమోదించినది", "एडमिन स्वीकृत")),
    REFERENCE_SUMMARY(LocalizedText("Verified Source", "ధృవీకరించబడిన మూలం", "सत्यापित स्रोत"))
}

enum class LearnerLevel(val label: LocalizedText) {
    BEGINNER(LocalizedText("Beginner", "ప్రాథమిక", "प्रारंभिक")),
    INTERMEDIATE(LocalizedText("Intermediate", "మధ్యస్థం", "मध्यम")),
    ADVANCED(LocalizedText("Advanced", "అడ్వాన్స్‌డ్", "उन्नत"))
}

data class Subject(
    val id: String,
    val title: LocalizedText,
    val shortTitle: LocalizedText,
    val description: LocalizedText,
    val tier: ExamTier,
    val weightageInfo: String,
    val accentHex: Long,
    val chapters: List<Chapter>
)

data class Chapter(
    val id: String,
    val subjectId: String,
    val title: LocalizedText,
    val topics: List<SyllabusTopic>
)

data class SolvedExample(
    val problem: LocalizedText,
    val solutionSteps: List<LocalizedText>,
    val finalAnswer: String
)

data class SyllabusTopic(
    val id: String,
    val chapterId: String,
    val subjectId: String,
    val title: LocalizedText,
    val subtopics: List<LocalizedText>,
    val tier: ExamTier,
    val difficulty: Difficulty,
    val estimatedMinutes: Int,
    val detailedExplanation: LocalizedText,
    val simpleExplanation: LocalizedText,
    val formulaeAndRules: List<LocalizedText>,
    val shortcutsAndTricks: List<LocalizedText>,
    val solvedExamples: List<SolvedExample>,
    val importantFacts: List<LocalizedText>,
    val pyqReferences: List<String>,
    val syllabusVersionTag: String = "SSC CGL Revised Pattern (2024-26)"
)

data class ExamQuestion(
    val id: String,
    val subjectId: String,
    val chapterName: String,
    val topicId: String,
    val tier: ExamTier,
    val difficulty: Difficulty,
    val prompt: LocalizedText,
    val options: List<LocalizedText>,
    val correctIndex: Int,
    val explanation: LocalizedText,
    val isPyq: Boolean,
    val examYear: Int? = null,
    val shift: String? = null,
    val source: String,
    val verificationStatus: VerificationStatus,
    val format: QuestionFormat = QuestionFormat.MCQ,
    val subtopicName: String = chapterName,
    val whyOthersWrong: LocalizedText = LocalizedText(
        en = "The remaining three options violate either the governing rule, sign convention, or numerical boundary derived in the solution steps.",
        te = "మిగిలిన మూడు ఆప్షన్లు ప్రధాన నియమం లేదా గణన పరిమితులకు విరుద్ధంగా ఉన్నాయి.",
        hi = "अन्य तीन विकल्प मुख्य नियम, चिन्ह परिपाटी या गणना सीमा का उल्लंघन करते हैं।"
    ),
    val formulaOrRule: LocalizedText = LocalizedText(
        en = "Apply standard SSC CGL $chapterName rule and verify with options.",
        te = "$chapterName ప్రధాన సూత్రాన్ని వర్తింపజేసి ఆప్షన్లను సరిచూడండి.",
        hi = "$chapterName के मानक नियम को लागू करें और विकल्पों की पुष्टि करें।"
    ),
    val shortcutTip: LocalizedText = LocalizedText(
        en = "Eliminate 2 extreme distractors first using unit digit, parity, or keyword matching.",
        te = "ముందుగా చివరి అంకె లేదా కీవర్డ్ ద్వారా 2 తప్పు ఆప్షన్లను తొలగించండి.",
        hi = "पहले इकाई अंक या कीवर्ड मिलान से 2 गलत विकल्प हटाएं।"
    )
)

data class MockTestTemplate(
    val id: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val tier: ExamTier,
    val durationMinutes: Int,
    val positiveMarks: Double,
    val negativeMarks: Double,
    val allowPause: Boolean,
    val patternVersion: String,
    val sections: List<String>,
    val questionIds: List<String>,
    val isUntimedLearningMode: Boolean = false
)

enum class FlashcardCategory(val label: LocalizedText) {
    DAILY_GK(LocalizedText("Daily GK", "రోజువారీ GK", "दैनिक सामान्य ज्ञान")),
    HISTORY(LocalizedText("History", "చరిత్ర", "इतिहास")),
    POLITY(LocalizedText("Polity", "రాజ్యాంగం", "राजव्यवस्था")),
    GEOGRAPHY(LocalizedText("Geography", "భూగోళశాస్త్రం", "भूगोल")),
    SCIENCE(LocalizedText("Science", "సైన్స్", "विज्ञान")),
    ECONOMICS(LocalizedText("Economics", "ఆర్థికశాస్త్రం", "अर्थशास्त्र")),
    MATH_FORMULA(LocalizedText("Math Formula", "గణిత సూత్రాలు", "गणित सूत्र")),
    REASONING_TRICK(LocalizedText("Reasoning", "రీజనింగ్", "तर्कशक्ति")),
    ENGLISH_IDIOM(LocalizedText("Idioms & Vocab", "ఇడియమ్స్", "मुहावरे व शब्दावली")),
    CURRENT_AFFAIRS(LocalizedText("Current Affairs", "కరెంట్ అఫైర్స్", "करंट अफेयर्स"))
}

data class FlashcardItem(
    val id: String,
    val category: FlashcardCategory,
    val difficulty: Difficulty,
    val front: LocalizedText,
    val back: LocalizedText,
    val examTip: LocalizedText
)

enum class VocabCategory(val label: LocalizedText) {
    DAILY_WORD(LocalizedText("Daily Words", "రోజువారీ పదాలు", "दैनिक शब्द")),
    ONE_WORD(LocalizedText("One-Word Sub", "ఒకే పదం", "एक शब्द प्रतिस्थापन")),
    IDIOM(LocalizedText("Idioms & Phrases", "ఇడియమ్స్", "मुहावरे और वाक्यांश")),
    PHRASAL_VERB(LocalizedText("Phrasal Verbs", "ఫ్రేజల్ వెర్బ్స్", "वाक्यांश क्रियाएं")),
    SPELLING(LocalizedText("Spelling Rules", "స్పెల్లింగ్", "वर्तनी नियम"))
}

data class VocabItem(
    val id: String,
    val term: String,
    val pronunciation: String,
    val partOfSpeech: String,
    val category: VocabCategory,
    val meaning: LocalizedText,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val example: String
)

data class CurrentAffairItem(
    val id: String,
    val category: String,
    val publicationDate: String,
    val title: LocalizedText,
    val summary: LocalizedText,
    val sscRelevance: LocalizedText,
    val sourceName: String,
    val sourceUrl: String
)

data class OfficialNotificationItem(
    val id: String,
    val category: String,
    val title: LocalizedText,
    val summary: LocalizedText,
    val publicationDate: String,
    val sourceName: String,
    val sourceUrl: String,
    val verificationStatus: VerificationStatus,
    val examCycle: String
)

data class CareerPostItem(
    val id: String,
    val postName: String,
    val department: String,
    val groupClassification: String,
    val payLevel: String,
    val payScale: String,
    val ageLimit: String,
    val physicalStandard: String,
    val postingProfile: String,
    val promotionPath: String,
    val workProfile: String,
    val recruitmentCycle: String
)

data class DestPassage(
    val id: String,
    val title: String,
    val difficulty: Difficulty,
    val targetMinutes: Int,
    val targetKeystrokes: Int,
    val text: String
)

enum class AiServiceMode(val label: LocalizedText, val description: LocalizedText) {
    TUTOR(
        LocalizedText("AI Tutor", "AI ట్యూటర్", "AI ट्यूटर"),
        LocalizedText("Step-by-step concept clarity", "దశలవారీగా కాన్సెప్ట్ వివరణ", "चरण-दर-चरण अवधारणा व्याख्या")
    ),
    MATH_SOLVER(
        LocalizedText("Math Solver", "గణిత సాల్వర్", "गणित सॉल्वर"),
        LocalizedText("Formulas, shortcuts & Vision", "సూత్రాలు, షార్ట్‌కట్స్ & ఫోటో", "सूत्र, शॉर्टकट व फोटो हल")
    ),
    REASONING(
        LocalizedText("Reasoning", "రీజనింగ్", "तर्कशक्ति"),
        LocalizedText("Pattern & syllogism logic", "నమూనా & లాజిక్ వివరణ", "पैटर्न और तर्क नियम")
    ),
    ENGLISH(
        LocalizedText("English Coach", "ఇంగ్లీష్ కోచ్", "अंग्रेजी कोच"),
        LocalizedText("Grammar, idioms & cloze", "వ్యాకరణం & పదాలు", "व्याकरण और शब्दावली")
    ),
    GK_SUMMARY(
        LocalizedText("GK & Current Affairs", "GK & కరెంట్ అఫైర్స్", "GK व करंट अफेयर्स"),
        LocalizedText("History, Polity, Stats & Finance", "చరిత్ర, పాలిటీ & ఎకనామిక్స్", "इतिहास, राजव्यवस्था व अर्थशास्त्र")
    ),
    QUIZ_GEN(
        LocalizedText("AI Question Gen", "AI ప్రశ్నల తయారీ", "AI प्रश्न निर्माता"),
        LocalizedText("Structured SSC practice MCQs", "టాపిక్ ప్రాక్టీస్ ప్రశ్నలు", "टॉपिक अभ्यास प्रश्न")
    ),
    WEAKNESS(
        LocalizedText("Mock & Weakness AI", "మాక్ & బలహీనత AI", "मॉक व कमजोरी AI"),
        LocalizedText("Score boost & study roadmap", "స్కోర్ పెంచే ప్రణాళిక", "स्कोर सुधार योजना")
    ),
    CAREER(
        LocalizedText("Career Guide", "కెరీర్ గైడ్", "करियर गाइड"),
        LocalizedText("SSC posts, Pay Levels & CPT", "పోస్టులు, వేతనం & అర్హతలు", "पोस्ट, पे लेवल व योग्यता")
    )
}

object AppStrings {
    val navHome = LocalizedText("Home", "హోమ్", "होम")
    val navSyllabus = LocalizedText("Syllabus", "సిలబస్", "सिलेबस")
    val navTests = LocalizedText("Tests", "టెస్టులు", "टेस्ट")
    val navStudy = LocalizedText("Practice", "ప్రాక్టీస్", "अभ्यास")
    val navTutor = LocalizedText("AI Tutor", "AI ట్యూటర్", "AI ट्यूटर")
    val navExplore = LocalizedText("More", "మరిన్ని", "अधिक")

    val welcomeBack = LocalizedText("Welcome back", "తిరిగి స్వాగతం", "वापसी पर स्वागत है")
    val freeForever = LocalizedText("100% Free for Students • No Ads", "విద్యార్థులకు 100% ఉచితం • ప్రకటనలు లేవు", "छात्रों के लिए 100% निःशुल्क • विज्ञापन रहित")
    val dailyTarget = LocalizedText("Daily Target", "రోజువారీ లక్ష్యం", "दैनिक लक्ष्य")
    val streak = LocalizedText("Study Streak", "స్టడీ స్ట్రీక్", "अध्ययन स्ट्रीक")
    val syllabusDone = LocalizedText("Syllabus Mastery", "సిలబస్ పురోగతి", "सिलेबस प्रगति")
    val mockAccuracy = LocalizedText("Mock Accuracy", "మాక్ ఖచ్చితత్వం", "मॉक सटीकता")
    val todaysPlan = LocalizedText("Today's Study Plan", "నేటి అధ్యయన ప్రణాళిక", "आज की अध्ययन योजना")
    val dailyFact = LocalizedText("Daily Exam Fact", "నేటి పరీక్ష వాస్తవం", "आज का परीक्षा तथ्य")
    val quickTools = LocalizedText("Command Shortcuts", "త్వరిత సాధనాలు", "त्वरित शॉर्टकट")
    val weakAreaAlert = LocalizedText("Focus Area Detected", "దృష్టి పెట్టవలసిన అంశం", "ध्यान देने योग्य विषय")
    val revisionDue = LocalizedText("Smart Revision Due", "రివిజన్ సిద్ధంగా ఉంది", "रिवीजन देय है")
    val offlineReady = LocalizedText("Cloud + Offline Ready", "క్లౌడ్ + ఆఫ్‌లైన్ సిద్ధం", "क्लाउड + ऑफ़लाइन तैयार")
}
