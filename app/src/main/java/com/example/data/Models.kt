package com.example.data

data class ClientProfile(
    val id: String,
    val label: String,
    val sector: String,
    val heroTitle: String,
    val heroSub: String,
    val kpis: List<Kpi>,
    val sentiment: Sentiment,
    val sparkPoints: List<Float>,
    val langs: List<LanguagePct>,
    val topics: List<Topic>,
    val voices: List<Voice>,
    val repScore: Int,
    val repDelta: Int,
    val repSpark: List<Float>,
    val repBars: List<RepBar>,
    val competitors: List<Competitor>
)

data class Kpi(
    val label: String,
    val value: String,
    val sub: String,
    val trend: String // "up", "down", "none"
)

data class Sentiment(
    val pos: Int,
    val neu: Int,
    val neg: Int
)

data class LanguagePct(
    val name: String,
    val pct: Int,
    val colorHex: String
)

data class Topic(
    val name: String,
    val sub: String,
    val vol: String
)

data class Voice(
    val author: String,
    val channel: String,
    val lang: String,
    val sent: String, // "pos", "neu", "neg"
    val quote: String,
    val trans: String,
    val ago: String,
    val isCustom: Boolean = false // to distinguish added voices
)

data class RepBar(
    val name: String,
    val value: Int
)

data class Competitor(
    val name: String,
    val value: Int
)

object ClientProfiles {
    val profiles = mapOf(
        "kwanda" to ClientProfile(
            id = "kwanda",
            label = "Kwanda Retail",
            sector = "Corporate, retail chain",
            heroTitle = "Listening on behalf of Kwanda Retail",
            heroSub = "42 stores. 9 provinces. One customer conversation.",
            kpis = listOf(
                Kpi("Voices this week", "14,283", "+18% on last week", "up"),
                Kpi("Positive sentiment", "62%", "+3 points", "up"),
                Kpi("Languages active", "9", "isiZulu leads", "none"),
                Kpi("Issues flagged", "7", "3 resolved today", "none")
            ),
            sentiment = Sentiment(pos = 62, neu = 23, neg = 15),
            sparkPoints = listOf(58f, 55f, 59f, 57f, 60f, 61f, 62f),
            langs = listOf(
                LanguagePct("English", 38, "#1a3d5c"),
                LanguagePct("isiZulu", 22, "#2b7a78"),
                LanguagePct("Afrikaans", 14, "#c6a15b"),
                LanguagePct("isiXhosa", 11, "#e07856"),
                LanguagePct("Sesotho", 6, "#8d5a7e"),
                LanguagePct("Sepedi", 4, "#4f8b6e"),
                LanguagePct("Setswana", 3, "#a65959"),
                LanguagePct("Other", 2, "#9aa3ad")
            ),
            topics = listOf(
                Topic("Queue times at checkout", "Midrand, Johannesburg CBD, Polokwane most named", "412"),
                Topic("Out of stock household items", "Mostly cleaning products and rice", "298"),
                Topic("Staff friendliness", "Gqeberha and Mthatha praised", "241"),
                Topic("Online order delivery", "Slowdowns in KZN", "187"),
                Topic("Loyalty card errors", "App crash on iPhone 13 and lower", "134")
            ),
            voices = listOf(
                Voice("Lebo M.", "Hellopeter", "English", "neg", "Waited 35 minutes at Midrand store to pay. Only 2 ills open at lunch hour. This is every time.", "", "12 min ago"),
                Voice("Thabo N.", "X", "isiZulu", "neg", "Kwanda Retail eNorthcliff ayinawo amaphonjwana kusukela ngeSonto. Kungani?", "Kwanda Retail Northcliff has had no pap since Sunday. Why?", "34 min ago"),
                Voice("Anika du P.", "Facebook", "Afrikaans", "pos", "Baie dankie aan Nomsa by Kwanda Gqeberha. Sy het my help skoene ruil sonder drama.", "Thanks to Nomsa at Kwanda Gqeberha. She helped me swap shoes without any drama.", "1 hr ago"),
                Voice("Sibongile K.", "WhatsApp", "isiXhosa", "neu", "Ndicel' ukwazi ukuba ingaba nityhile ngoMgqibelo na?", "I would like to know if you are open on Saturday?", "1 hr ago"),
                Voice("Pieter v.N.", "Google Reviews", "English", "pos", "Prices are competitive and the fresh produce in Pretoria North is always good. Will keep coming.", "", "2 hr ago"),
                Voice("Nokwanda Z.", "Hellopeter", "isiZulu", "neg", "I-loyalty card yami ayisebenzi ku-app. Sengizamile kabili. Ngicela usizo.", "My loyalty card is not working on the app. I have tried twice. Please help.", "3 hr ago"),
                Voice("Mpho S.", "Instagram", "Sesotho", "pos", "Ke rata #KwandaFriday. Chelete ya ka e boetse kae kae hahahaha", "I love #KwandaFriday. My money actually lasts a bit longer, haha.", "4 hr ago"),
                Voice("Faith D.", "X", "English", "neg", "Why does the Kwanda app crash every time I try to redeem my R50 voucher on iPhone? Losing me.", "", "5 hr ago"),
                Voice("Jabulani M.", "WhatsApp", "isiZulu", "pos", "Idilivali ifikile ngehora eledlule. Ngiyabonga.", "My delivery arrived an hour ahead. Thank you.", "5 hr ago")
            ),
            repScore = 74,
            repDelta = 2,
            repSpark = listOf(68f, 70f, 69f, 71f, 72f, 73f, 74f),
            repBars = listOf(
                RepBar("Sentiment", 72),
                RepBar("Resolution time", 66),
                RepBar("Language coverage", 80),
                RepBar("Social share", 78)
            ),
            competitors = listOf(
                Competitor("Kwanda Retail (us)", 74),
                Competitor("Mzansi Grocer", 68),
                Competitor("FreshCart", 63),
                Competitor("Metro Value", 58)
            )
        ),
        "khaya" to ClientProfile(
            id = "khaya",
            label = "Khaya Bank",
            sector = "Corporate, retail bank",
            heroTitle = "Listening on behalf of Khaya Bank",
            heroSub = "Branches, app, call centre and social, in one picture.",
            kpis = listOf(
                Kpi("Voices this week", "31,902", "+9% on last week", "up"),
                Kpi("Positive sentiment", "54%", "-2 points", "down"),
                Kpi("Languages active", "11", "incl. SASL requests", "none"),
                Kpi("Fraud related mentions", "184", "+28 today", "up")
            ),
            sentiment = Sentiment(pos = 54, neu = 24, neg = 22),
            sparkPoints = listOf(57f, 56f, 55f, 58f, 56f, 55f, 54f),
            langs = listOf(
                LanguagePct("English", 44, "#1a3d5c"),
                LanguagePct("isiZulu", 18, "#2b7a78"),
                LanguagePct("isiXhosa", 12, "#e07856"),
                LanguagePct("Afrikaans", 11, "#c6a15b"),
                LanguagePct("Sepedi", 5, "#4f8b6e"),
                LanguagePct("Setswana", 4, "#a65959"),
                LanguagePct("Sesotho", 4, "#8d5a7e"),
                LanguagePct("Other", 2, "#9aa3ad")
            ),
            topics = listOf(
                Topic("App crashes on transfer", "Android 13 users, since Tuesday", "1,204"),
                Topic("Bank charges on small accounts", "Repeated on X and Hellopeter", "876"),
                Topic("Fraud alert resolution time", "Call centre hold times", "412"),
                Topic("Branch friendliness", "Nelspruit and Greenacres praised", "303"),
                Topic("Card delivery delays", "Eastern Cape postal areas", "188")
            ),
            voices = listOf(
                Voice("Mandla Z.", "X", "English", "neg", "Khaya Bank app crashed 3 times trying to pay my landlord. Money cleared twice. Who fixes this?", "", "5 min ago"),
                Voice("Zodwa N.", "Hellopeter", "isiZulu", "neg", "Ngikhokhiswe amakhulu amabili ngoNtulikazi ngoba ngisebenzise i-ATM yenu. Lokhu akunabuwobovu.", "I was charged two hundred rand in July because I used your ATM. That is not fair.", "18 min ago"),
                Voice("Ayanda K.", "Facebook", "isiXhosa", "pos", "Enkosi kakhulu kuNomsa eGreenacres branch. Unciphiswe ixesha lam kwintsuku ezimbini.", "Many thanks to Nomsa at Greenacres branch. She saved me two days of waiting.", "42 min ago"),
                Voice("Jean-Pierre", "X", "Afrikaans", "neu", "Dankie vir die alert oor die transaksie. Dit was net ek by die Woolies.", "Thanks for the transaction alert. It was just me at Woolies.", "1 hr ago"),
                Voice("Thandi D.", "WhatsApp", "English", "neg", "Been on hold with Khaya fraud line for 47 minutes. My card is blocked. I have two kids to feed.", "", "1 hr ago"),
                Voice("Sipho R.", "Hellopeter", "Sepedi", "pos", "Ke leboga Khaya Bank. Ba boletse patlo ya ka ya mošomo ka beke e tee.", "Thank you Khaya Bank. They approved my business loan in one week.", "2 hr ago"),
                Voice("Gugu M.", "X", "isiZulu", "neg", "I-transaction ye R250 yehlile kabili. Ngiza kulo branch ngoLwesihlanu.", "A R250 transaction has come off twice. I am coming to the branch on Friday.", "3 hr ago"),
                Voice("Dineo L.", "Instagram", "Setswana", "pos", "Ke itumeletse ka thuso ya Khaya card yame e ntšhwa. Ke e bone e tšwa leruong bomong jwa malatsi a le mabedi.", "I am happy about the help with my new Khaya card. It arrived in two days.", "4 hr ago")
            ),
            repScore = 65,
            repDelta = -1,
            repSpark = listOf(67f, 66f, 66f, 65f, 66f, 65f, 65f),
            repBars = listOf(
                RepBar("Sentiment", 62),
                RepBar("Complaint resolution", 58),
                RepBar("Language coverage", 71),
                RepBar("Trust signals", 68)
            ),
            competitors = listOf(
                Competitor("Mzansi Mutual Bank", 74),
                Competitor("Khaya Bank (us)", 65),
                Competitor("Vula Savings", 63),
                Competitor("Summit Direct", 59)
            )
        ),
        "mthatha" to ClientProfile(
            id = "mthatha",
            label = "City of Mthatha",
            sector = "Public Sector, metro municipality",
            heroTitle = "Listening on behalf of the City of Mthatha",
            heroSub = "Every ward. Every language. Every public notice.",
            kpis = listOf(
                Kpi("Citizen voices this week", "8,741", "+42% vs average", "up"),
                Kpi("Positive sentiment", "31%", "-6 points", "down"),
                Kpi("Languages active", "6", "isiXhosa leads", "none"),
                Kpi("Service risk flags", "12", "2 critical", "none")
            ),
            sentiment = Sentiment(pos = 31, neu = 29, neg = 40),
            sparkPoints = listOf(37f, 36f, 35f, 34f, 33f, 32f, 31f),
            langs = listOf(
                LanguagePct("isiXhosa", 51, "#e07856"),
                LanguagePct("English", 31, "#1a3d5c"),
                LanguagePct("isiZulu", 8, "#2b7a78"),
                LanguagePct("Sesotho", 4, "#8d5a7e"),
                LanguagePct("Afrikaans", 3, "#c6a15b"),
                LanguagePct("Other", 3, "#9aa3ad")
            ),
            topics = listOf(
                Topic("Water outage in Ngangelizwe", "No water for 3 days, taps dry", "1,621"),
                Topic("Potholes on R61", "Commuters complaining daily", "904"),
                Topic("Refuse collection missed", "Several wards, second week", "721"),
                Topic("Prepaid meter errors", "Vending at local tuck shops", "512"),
                Topic("Ward meeting confusion", "Notice only in English", "284")
            ),
            voices = listOf(
                Voice("Nomsa V.", "WhatsApp", "isiXhosa", "neg", "Asina manzi iintsuku ezintathu eNgangelizwe. Abantwana abayi esikolweni. Yintoni esenziwayo?", "We have no water for three days in Ngangelizwe. The children are not going to school. What is being done?", "8 min ago"),
                Voice("Siyabonga B.", "X", "English", "neg", "Potholes on R61 between Mthatha and Qunu are dangerous now. Two tyres in one week.", "", "25 min ago"),
                Voice("Zoleka M.", "Facebook", "isiXhosa", "neu", "Ndicela ukwazi ukuba imbizo yalapha eWard 18 iya kuba nini?", "I would like to know when the community meeting in Ward 18 will be?", "40 min ago"),
                Voice("Xolani D.", "Hellopeter", "isiXhosa", "neg", "I-prepaid meter yam ayifuni ukufaka imali. Mna nabantwana bam sihleli emnyameni.", "My prepaid meter will not load money. My children and I are sitting in the dark.", "1 hr ago"),
                Voice("Pastor Thulani", "WhatsApp", "English", "pos", "Just want to thank the team that fixed the leak on Mdantsane road. Two days after reporting it. Well done.", "", "2 hr ago"),
                Voice("Anele Q.", "X", "isiXhosa", "neg", "Inkqubo yerecycle ayikho kwale veki. Inkukuma ingena endlini.", "The recycling collection did not come this week. The rubbish is now in my house.", "3 hr ago"),
                Voice("Mama Nontle", "Radio call in", "isiXhosa", "neu", "Ndicela ukuba iimbiza zenziwe nangolwimi lwethu.", "I ask that the public notices be done in our language too.", "4 hr ago")
            ),
            repScore = 42,
            repDelta = -4,
            repSpark = listOf(50f, 48f, 47f, 45f, 44f, 43f, 42f),
            repBars = listOf(
                RepBar("Citizen trust", 38),
                RepBar("Service delivery response", 41),
                RepBar("Language coverage", 62),
                RepBar("Public communication clarity", 48)
            ),
            competitors = listOf(
                Competitor("City of Ekurhuleni", 55),
                Competitor("City of Buffalo City", 49),
                Competitor("City of Mthatha (us)", 42),
                Competitor("City of Lukhanji", 39)
            )
        ),
        "mazulu" to ClientProfile(
            id = "mazulu",
            label = "MaZulu's Kitchen",
            sector = "SMME, township food business",
            heroTitle = "Listening for MaZulu's Kitchen",
            heroSub = "Your WhatsApp, Google reviews, Instagram and Facebook, all in one place.",
            kpis = listOf(
                Kpi("Voices this week", "428", "+12 on last week", "up"),
                Kpi("Positive sentiment", "78%", "people love the tripe", "none"),
                Kpi("Languages active", "3", "isiZulu, English, Afrikaans", "none"),
                Kpi("Orders attempted via DM", "83", "9 lost to slow replies", "down")
            ),
            sentiment = Sentiment(pos = 78, neu = 13, neg = 9),
            sparkPoints = listOf(72f, 74f, 73f, 76f, 77f, 77f, 78f),
            langs = listOf(
                LanguagePct("isiZulu", 58, "#2b7a78"),
                LanguagePct("English", 32, "#1a3d5c"),
                LanguagePct("Afrikaans", 6, "#c6a15b"),
                LanguagePct("Sesotho", 4, "#8d5a7e")
            ),
            topics = listOf(
                Topic("Tripe and pap", "Best dish according to customers", "94"),
                Topic("Delivery time on Fridays", "Orders placed 5pm arrive after 8pm", "38"),
                Topic("Portion size vs price", "Some feel the price has gone up", "22"),
                Topic("Grilled chicken weekends", "Requests to bring it back", "19"),
                Topic("WhatsApp reply speed", "Missed 9 orders this week", "9")
            ),
            voices = listOf(
                Voice("Busi", "WhatsApp", "isiZulu", "pos", "Sisi ibala lakho linamandla shem. Ibhizimusi yakho iyakhula.", "Sister, your food is really something. Your business is growing.", "20 min ago"),
                Voice("Jacob", "Google Reviews", "English", "pos", "Best tripe in Soweto. Full stop. Lady who answers WhatsApp is also so kind.", "", "45 min ago"),
                Voice("Nolwazi", "Instagram", "isiZulu", "neg", "Ngithumele ama-order ngo-5 bengangiphenduli kwaze kwayi-8. Ngidinga ukudla kusihlwa.", "I sent an order at 5 and got no reply until 8. I needed dinner.", "1 hr ago"),
                Voice("Lerato", "Facebook", "English", "pos", "My dad in Tembisa won't eat anywhere else. Can you also do catering for funerals?", "", "2 hr ago"),
                Voice("Karel", "Google Reviews", "Afrikaans", "neu", "Die porsies het kleiner geword of is dit net ek?", "The portions have gotten smaller, or is it just me?", "3 hr ago"),
                Voice("Tumi", "WhatsApp", "Sesotho", "pos", "Motho wa MaZulu o entse letsatsi laka. Ke kopa ho oder hape bekeng ee tlang.", "MaZulu's team made my day. Please can I order again next week.", "4 hr ago")
            ),
            repScore = 82,
            repDelta = 3,
            repSpark = listOf(76f, 77f, 78f, 79f, 80f, 81f, 82f),
            repBars = listOf(
                RepBar("Sentiment", 84),
                RepBar("Reply time", 58),
                RepBar("Repeat customers", 88),
                RepBar("Language coverage", 72)
            ),
            competitors = listOf(
                Competitor("MaZulu's Kitchen (us)", 82),
                Competitor("Soweto Smoke", 77),
                Competitor("Zama's Plate", 70),
                Competitor("Township Chefs", 66)
            )
        )
    )

    fun getLangsLiveFor(profileId: String): Int {
        val p = profiles[profileId] ?: return 0
        return p.langs.filter { it.name != "Other" }.size
    }

    fun askSuggestionsFor(profileId: String): List<String> {
        return when (profileId) {
            "kwanda" -> listOf(
                "What's the top complaint this week?",
                "Which stores are getting the most heat?",
                "Why did sentiment drop in Afrikaans?",
                "Summarise the loyalty app issues"
            )
            "khaya" -> listOf(
                "What is driving the app crash mentions?",
                "Which branches are people praising?",
                "Draft a fraud reassurance message",
                "Summarise complaints in isiZulu this week"
            )
            "mthatha" -> listOf(
                "Which wards have the most service complaints?",
                "Draft a public notice for the Ngangelizwe water outage",
                "What are citizens asking for in isiXhosa?",
                "Summarise pothole mentions"
            )
            else -> listOf(
                "What are customers loving most?",
                "Why am I losing orders on Fridays?",
                "Draft a WhatsApp reply for late orders",
                "What should I add to the menu?"
            )
        }
    }
}
