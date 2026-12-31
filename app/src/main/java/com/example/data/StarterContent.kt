package com.example.data

object StarterContent {
    val examCategories = listOf(
        "SSC" to "CGL • CHSL • MTS • GD",
        "Railway" to "NTPC • Group D • ALP",
        "UP Board" to "Class 9 • 10 • 11 • 12",
        "TGT / PGT" to "Subject Mastery Tests",
        "Police Exams" to "SI • Constable • PAC",
        "CTET / TET" to "CDP • Pedagogy • Mock"
    )

    val dashboardZones = listOf(
        "All",
        "Practice Zone",
        "Daily Test",
        "Chapter Wise",
        "Subject Wise"
    )

    val starterQuestions: List<QuestionItem> = listOf(
        QuestionItem(
            id = "starter_q1",
            questionHi = "भारतीय संविधान के किस अनुच्छेद को डॉ. भीमराव अंबेडकर ने 'संविधान की आत्मा' कहा था?",
            questionEn = "Which Article of the Indian Constitution was called the 'Heart and Soul of the Constitution' by Dr. B.R. Ambedkar?",
            optAHi = "अनुच्छेद 14", optAEn = "Article 14",
            optBHi = "अनुच्छेद 19", optBEn = "Article 19",
            optCHi = "अनुच्छेद 32", optCEn = "Article 32",
            optDHi = "अनुच्छेद 51A", optDEn = "Article 51A",
            correctAnswer = "C",
            explanationHi = "अनुच्छेद 32 संवैधानिक उपचारों का अधिकार प्रदान करता है, जिससे नागरिक सीधे सर्वोच्च न्यायालय में जा सकते हैं।",
            explanationEn = "Article 32 guarantees the Right to Constitutional Remedies, allowing citizens to directly approach the Supreme Court.",
            trickHi = "32 = 'बत्तीस' -> संविधान के बचाव के लिए सबसे मजबूत हथियार (5 रिट)।",
            trickEn = "Remember 32 = 5 Writs shield protecting all Fundamental Rights.",
            subject = "Polity", chapter = "Fundamental Rights", difficulty = "Easy", marks = 2.0, negativeMarks = 0.5
        ),
        QuestionItem(
            id = "starter_q2",
            questionHi = "यदि x + 1/x = 5 हो, तो x² + 1/x² का मान क्या होगा?",
            questionEn = "If x + 1/x = 5, what is the value of x² + 1/x²?",
            optAHi = "21", optAEn = "21",
            optBHi = "23", optBEn = "23",
            optCHi = "25", optCEn = "25",
            optDHi = "27", optDEn = "27",
            correctAnswer = "B",
            explanationHi = "दोनों पक्षों का वर्ग करने पर: x² + 1/x² + 2 = 25 => x² + 1/x² = 23।",
            explanationEn = "Squaring both sides: x² + 1/x² + 2 = 25 => x² + 1/x² = 23.",
            trickHi = "सीधा सूत्र: k² - 2 = 5² - 2 = 23।",
            trickEn = "Shortcut formula: k² - 2 = 5² - 2 = 23.",
            subject = "Mathematics", chapter = "Algebra", difficulty = "Easy", marks = 2.0, negativeMarks = 0.5
        ),
        QuestionItem(
            id = "starter_q3",
            questionHi = "एक रेलगाड़ी 72 km/h की चाल से चल रही है। इसकी चाल m/s में क्या होगी?",
            questionEn = "A train is moving at 72 km/h. What is its speed in m/s?",
            optAHi = "15 m/s", optAEn = "15 m/s",
            optBHi = "20 m/s", optBEn = "20 m/s",
            optCHi = "24 m/s", optCEn = "24 m/s",
            optDHi = "25 m/s", optDEn = "25 m/s",
            correctAnswer = "B",
            explanationHi = "km/h को m/s में बदलने के लिए 5/18 से गुणा करते हैं: 72 × 5/18 = 20 m/s।",
            explanationEn = "To convert km/h to m/s, multiply by 5/18: 72 × 5/18 = 20 m/s.",
            trickHi = "18 का पहाड़ा याद रखें: 18 km/h = 5 m/s, तो 72 (18×4) = 20 m/s।",
            trickEn = "18 km/h = 5 m/s, so 72 (18×4) = 5×4 = 20 m/s.",
            subject = "Mathematics", chapter = "Time & Speed", difficulty = "Easy", marks = 2.0, negativeMarks = 0.5
        ),
        QuestionItem(
            id = "starter_q4",
            questionHi = "प्रकाश वर्ष (Light Year) किसकी इकाई है?",
            questionEn = "Light Year is a unit of which physical quantity?",
            optAHi = "समय", optAEn = "Time",
            optBHi = "दूरी", optBEn = "Distance",
            optCHi = "प्रकाश की तीव्रता", optCEn = "Intensity of Light",
            optDHi = "वेग", optDEn = "Velocity",
            correctAnswer = "B",
            explanationHi = "एक वर्ष में प्रकाश द्वारा निर्वात में तय की गई दूरी को प्रकाश वर्ष कहते हैं।",
            explanationEn = "A light year is the distance light travels in vacuum in one Julian year.",
            trickHi = "नाम में 'Year' है पर मापता है 'दूरी' (लगभग 9.46 × 10¹⁵ मीटर)।",
            trickEn = "Despite 'Year' in the name, it measures Distance (≈ 9.46 × 10¹⁵ m).",
            subject = "Physics", chapter = "Units & Dimensions", difficulty = "Easy", marks = 2.0, negativeMarks = 0.5
        ),
        QuestionItem(
            id = "starter_q5",
            questionHi = "श्रृंखला को पूरा करें: 2, 6, 12, 20, 30, ?",
            questionEn = "Complete the number series: 2, 6, 12, 20, 30, ?",
            optAHi = "38", optAEn = "38",
            optBHi = "40", optBEn = "40",
            optCHi = "42", optCEn = "42",
            optDHi = "44", optDEn = "44",
            correctAnswer = "C",
            explanationHi = "अंतर लगातार +4, +6, +8, +10, +12 है। इसलिए 30 + 12 = 42।",
            explanationEn = "Differences increase by 2 each step: +4, +6, +8, +10, +12. So 30 + 12 = 42.",
            trickHi = "n(n+1) पैटर्न: 1×2, 2×3, 3×4, 4×5, 5×6, 6×7 = 42।",
            trickEn = "n(n+1) pattern: 6 × 7 = 42.",
            subject = "Reasoning", chapter = "Number Series", difficulty = "Medium", marks = 2.0, negativeMarks = 0.5
        ),
        QuestionItem(
            id = "starter_q6",
            questionHi = "जलियांवाला बाग हत्याकांड किस वर्ष हुआ था?",
            questionEn = "In which year did the Jallianwala Bagh massacre take place?",
            optAHi = "1917", optAEn = "1917",
            optBHi = "1918", optBEn = "1918",
            optCHi = "1919", optCEn = "1919",
            optDHi = "1920", optDEn = "1920",
            correctAnswer = "C",
            explanationHi = "13 अप्रैल 1919 को बैसाखी के दिन अमृतसर के जलियांवाला बाग में यह घटना घटी थी।",
            explanationEn = "It occurred on 13 April 1919 on Baisakhi day in Amritsar, Punjab.",
            trickHi = "1919 = रौलट एक्ट + जलियांवाला + मोंटेग्यू-चेम्सफोर्ड सुधार (तीनों साथ)।",
            trickEn = "Link 1919: Rowlatt Act + Jallianwala Bagh + Montford Reforms.",
            subject = "History", chapter = "Modern India", difficulty = "Easy", marks = 2.0, negativeMarks = 0.5
        ),
        QuestionItem(
            id = "starter_q7",
            questionHi = "मानव शरीर की सबसे बड़ी ग्रंथि कौन सी है?",
            questionEn = "Which is the largest gland in the human body?",
            optAHi = "अग्न्याशय", optAEn = "Pancreas",
            optBHi = "यकृत (Liver)", optBEn = "Liver",
            optCHi = "थायरॉइड", optCEn = "Thyroid",
            optDHi = "पिट्यूटरी", optDEn = "Pituitary",
            correctAnswer = "B",
            explanationHi = "यकृत (Liver) मानव शरीर की सबसे बड़ी आंतरिक ग्रंथि है जो पित्त रस (Bile) बनाती है।",
            explanationEn = "The Liver is the largest gland in the human body and produces bile.",
            trickHi = "सबसे बड़ी ग्रंथि = यकृत (Liver); सबसे बड़ी मिश्रित ग्रंथि = अग्न्याशय (Pancreas)।",
            trickEn = "Largest gland = Liver; largest mixed gland = Pancreas.",
            subject = "Biology", chapter = "Human Physiology", difficulty = "Easy", marks = 2.0, negativeMarks = 0.5
        ),
        QuestionItem(
            id = "starter_q8",
            questionHi = "Choose the correct synonym of 'BENEVOLENT':",
            questionEn = "Choose the correct synonym of 'BENEVOLENT':",
            optAHi = "क्रूर (Cruel)", optAEn = "Cruel",
            optBHi = "दयालु (Kind)", optBEn = "Kind",
            optCHi = "स्वार्थी (Selfish)", optCEn = "Selfish",
            optDHi = "कठोर (Harsh)", optDEn = "Harsh",
            correctAnswer = "B",
            explanationHi = "'Bene' मूल शब्द का अर्थ अच्छा होता है; इसलिए Benevolent का अर्थ दयालु/परोपकारी है।",
            explanationEn = "Root word 'Bene' means good; hence Benevolent means kind and generous.",
            trickHi = "Bene = Good (Benefit, Benediction, Benevolent).",
            trickEn = "Bene = Good (same root as Benefit).",
            subject = "English", chapter = "Synonyms", difficulty = "Medium", marks = 2.0, negativeMarks = 0.5
        )
    )

    val starterTests: List<ExamTest> = listOf(
        ExamTest(
            id = "starter_ssc_daily",
            title = "SSC CGL Starter Daily Mock",
            category = "SSC",
            zone = "Daily Test",
            subject = "Mixed",
            durationMinutes = 10,
            totalMarks = 16.0,
            negativeMarksPerWrong = 0.5,
            questionIds = starterQuestions.map { it.id },
            published = true,
            isStarterLocal = true
        ),
        ExamTest(
            id = "starter_rail_practice",
            title = "Railway NTPC Practice Set",
            category = "Railway",
            zone = "Practice Zone",
            subject = "Science & Maths",
            durationMinutes = 8,
            totalMarks = 10.0,
            negativeMarksPerWrong = 0.33,
            questionIds = listOf("starter_q2", "starter_q3", "starter_q4", "starter_q5", "starter_q7"),
            published = true,
            isStarterLocal = true
        ),
        ExamTest(
            id = "starter_polity_chapter",
            title = "Polity & History Chapter Quiz",
            category = "Police Exams",
            zone = "Chapter Wise",
            subject = "General Knowledge",
            durationMinutes = 6,
            totalMarks = 6.0,
            negativeMarksPerWrong = 0.5,
            questionIds = listOf("starter_q1", "starter_q6", "starter_q8"),
            published = true,
            isStarterLocal = true
        ),
        ExamTest(
            id = "starter_ctet_subject",
            title = "UP Board & CTET Quick Drill",
            category = "CTET / TET",
            zone = "Subject Wise",
            subject = "Mixed",
            durationMinutes = 8,
            totalMarks = 8.0,
            negativeMarksPerWrong = 0.25,
            questionIds = listOf("starter_q1", "starter_q4", "starter_q7", "starter_q8"),
            published = true,
            isStarterLocal = true
        )
    )
}
