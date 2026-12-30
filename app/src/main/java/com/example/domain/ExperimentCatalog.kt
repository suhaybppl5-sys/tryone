package com.example.domain

import androidx.compose.ui.graphics.Color
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.*

data class ExperimentGroup(
    val id: String,
    val titleEn: String,
    val titleSo: String,
    val taglineEn: String,
    val taglineSo: String,
    val iconKey: String,
    val color: Color,
    val softBg: Color
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SOMALI) titleSo else titleEn
    fun tagline(lang: AppLanguage): String = if (lang == AppLanguage.SOMALI) taglineSo else taglineEn
}

data class ExperimentTemplate(
    val id: String,
    val groupId: String,
    val titleEn: String,
    val titleSo: String,
    val descriptionEn: String,
    val descriptionSo: String,
    val actionEn: String,
    val actionSo: String,
    val suggestedDays: Int,
    val iconKey: String
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SOMALI) titleSo else titleEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.SOMALI) descriptionSo else descriptionEn
    fun action(lang: AppLanguage): String = if (lang == AppLanguage.SOMALI) actionSo else actionEn
}

object ExperimentCatalog {

    val groups: List<ExperimentGroup> = listOf(
        ExperimentGroup("phone", "Phone", "Telefoon", "Use your phone on your terms", "Si miyir qabta u isticmaal telefoonka", "phone", GroupPhone, GroupPhoneBg),
        ExperimentGroup("sleep", "Sleep", "Hurdo", "Sleep better, wake up lighter", "Seexo si fiican, toos adigoo fudud", "sleep", GroupSleep, GroupSleepBg),
        ExperimentGroup("body", "Body", "Jidh", "Small daily movement adds up", "Dhaqdhaqaaq yar oo maalinle ah", "body", GroupBody, GroupBodyBg),
        ExperimentGroup("food", "Food", "Cunto", "Eat simpler and feel steady", "Cunto nadiif ah oo sahlan", "food", GroupFood, GroupFoodBg),
        ExperimentGroup("faith", "Faith", "Cibaado", "Steady daily remembrance", "Xus iyo cibaado joogto ah", "faith", GroupFaith, GroupFaithBg),
        ExperimentGroup("focus", "Focus", "Diirad", "Protect your calm attention", "Ilaali diiradaada iyo degganaanta", "focus", GroupFocus, GroupFocusBg),
        ExperimentGroup("learning", "Learning", "Barasho", "Grow a little every single day", "Maalin kasta wax yar korodhso", "learning", GroupLearning, GroupLearningBg),
        ExperimentGroup("money", "Money", "Lacag", "Clear, mindful spending habits", "Maamul miyir qaba oo lacagta ah", "money", GroupMoney, GroupMoneyBg),
        ExperimentGroup("mind", "Mind", "Maskax", "Create quiet space to breathe", "Sii maskaxdaada waqti ay ku nasato", "mind", GroupMind, GroupMindBg),
        ExperimentGroup("home", "Home", "Guri", "A calmer space around you", "Guri habaysan oo deggan", "home", GroupHome, GroupHomeBg)
    )

    private fun exp(
        id: String, group: String,
        tEn: String, tSo: String,
        dEn: String, dSo: String,
        aEn: String, aSo: String,
        days: Int, icon: String
    ) = ExperimentTemplate(id, group, tEn, tSo, dEn, dSo, aEn, aSo, days, icon)

    // 80 Experiments across 10 Groups (8 per group)
    val experiments: List<ExperimentTemplate> = listOf(
        // PHONE (8)
        exp("p1", "phone", "No phone first 30 min", "Telefoon la'aan 30 daqiiqo subaxii", "Start your morning before notifications do.", "Subaxda ku bilow adigoo aan eegin telefoonka.", "Leave your phone untouched for 30 min after waking.", "Ha taaban telefoonka 30 daqiiqo marka aad toosto.", 7, "phone"),
        exp("p2", "phone", "Grayscale screen", "Shaashad cad iyo madow", "Less color makes scrolling far less tempting.", "Midab la'aantu waxay yareysaa soo jiidashada.", "Switch display color filter to grayscale.", "Shaashadda u rog cad iyo madow.", 7, "phone"),
        exp("p3", "phone", "No phone during meals", "Telefoon la'aan cuntada", "Be present while you eat.", "Ku raaxayso cuntada adigoo jooga.", "Keep your phone in another room or bag during meals.", "Telefoonka meel fog dhig marka aad wax cunayso.", 10, "phone"),
        exp("p4", "phone", "Social media once a day", "Baraha bulshada hal mar maalintii", "Batch your checking instead of drifting all day.", "Hal mar oo go'an eeg baraha bulshada.", "Open social apps only during one 15-min window.", "Fur baraha bulshada hal 15-daqiiqo oo keliya.", 7, "phone"),
        exp("p5", "phone", "Mute non-human alerts", "Aamusi ogeysiisyada aan muhiimka ahayn", "Let only real people interrupt your day.", "Kaliya dadka dhabta ah ha ku soo wacaan.", "Turn off notifications for news, shopping, and games.", "Dami ogeysiisyada ciyaaraha iyo wararka.", 14, "phone"),
        exp("p6", "phone", "Phone-free walks", "Socod telefoon la'aan ah", "Let your eyes look up while walking.", "Indhahaaga kor u qaad markaad socoto.", "Leave headphones and screen away during one walk.", "Samee socod aan telefoon lahayn.", 7, "walk"),
        exp("p7", "phone", "Delete one time-sink app", "Tirtir hal app oo waqti qaata", "Make room for things that matter more.", "Bannaan u samee waxyaabaha muhiimka ah.", "Remove the app you open most without thinking.", "Tirtir app-ka aad ugu furto sabab la'aan.", 14, "phone"),
        exp("p8", "phone", "No short-form videos", "Muuqaallo gaagaaban jooji", "Protect your attention span for a full week.", "Ilaali feejignaantaada toddobaad dhan.", "Skip reels, shorts, and endless video feeds.", "Iska dhaaf muuqaallada degdegga ah.", 7, "focus"),

        // SLEEP (8)
        exp("s1", "sleep", "No phone in bed", "Telefoon la'aan sariirta", "Five minutes on the phone becomes an hour. Let the bed be for sleep.", "Shan daqiiqo oo telefoon ah waxay noqotaa saacad. Sariirta hurdo u daa.", "Charge your phone away from the bed.", "Telefoonka meel ka fog sariirta ku dallac.", 7, "no_phone"),
        exp("s2", "sleep", "No caffeine after 2:00 PM", "Kafee la'aan 2:00 PM kadib", "No coffee, black tea or energy drinks in the afternoon.", "Ha cabbin kafee, shaah madow ama cabitaan tamar leh galabtii.", "Stop all caffeinated drinks by 2:00 PM.", "Jooji cabitaannada caffeine-ka leh 2:00 galabnimo.", 10, "coffee"),
        exp("s3", "sleep", "Read before bed", "Akhri ka hor hurdada", "Read 10 pages or 15 minutes. A paper book is best.", "Akhri 10 bog ama 15 daqiiqo buug caadi ah.", "Read a real book for 15 minutes before lights out.", "Akhri buug 15 daqiiqo ka hor intaadan seexan.", 10, "book"),
        exp("s4", "sleep", "Same bedtime, same wake time", "Xilli hurdo iyo toosid isku mid ah", "Pick two times and keep them, even on days off.", "Dooro laba waqti oo joogtee maalin kasta.", "Sleep and wake within 15 minutes of your target.", "Seexo oo toos waqtigaaga joogtada ah.", 14, "alarm"),
        exp("s5", "sleep", "In bed before 11:00 PM", "Sariirta ka hor 11:00 PM", "Dim the lights at 10:30 and be in bed by 11:00.", "Nalalka hoos u dhig 10:30, sariirta gal 11:00.", "Be lying down in bed before 11:00 PM.", "Sariirta ku jir ka hor 11:00 habeenimo.", 10, "sleep"),
        exp("s6", "sleep", "Earlier dinner", "Casho hore", "Finish eating 3 hours before sleep.", "Cashada dhammee 3 saacadood ka hor hurdada.", "Close the kitchen 3 hours before bedtime.", "Waxba ha cunin 3 saacadood ka hor hurdada.", 10, "food"),
        exp("s7", "sleep", "Dim lights an hour before", "Nalalka yaree saacad ka hor", "Soft lighting signals your brain it is night.", "Nalalka jilicsan waxay maskaxda u sheegaan habeen.", "Switch off bright overhead lights one hour early.", "Dami nalalka waaweyn saacad ka hor hurdada.", 7, "sleep"),
        exp("s8", "sleep", "Morning sunlight", "Qorraxda subaxda", "Natural light anchors your sleep clock.", "Iftiinka dabiiciga ah wuxuu hagaajiyaa hurdada.", "Get 10 minutes of daylight within an hour of waking.", "10 daqiiqo u bax iftiinka subaxda.", 14, "sun"),

        // BODY (8)
        exp("b1", "body", "20-minute daily walk", "Socod 20 daqiiqo maalin kasta", "Easy movement clears your head and builds energy.", "Socodku wuxuu furaa maskaxda wuxuuna kordhiyaa tamarta.", "Walk outside for 20 continuous minutes.", "U bax socod 20 daqiiqo ah.", 14, "walk"),
        exp("b2", "body", "Morning stretch", "Kala bixinta subaxda", "Wake up tight joints in just five minutes.", "Toosi jidhka shan daqiiqo oo keliya.", "Stretch your back, neck, and shoulders for 5 min.", "Kala bixi jidhka 5 daqiiqo subax kasta.", 7, "body"),
        exp("b3", "body", "Take the stairs", "Isticmaal jaranjarada", "Turn ordinary errands into gentle fitness.", "U rog socodkaaga jimicsi fudud.", "Choose stairs instead of elevators today.", "Dooro jaranjarada halkii aad ka qaadan lahayd wiishka.", 10, "walk"),
        exp("b4", "body", "10 push-ups daily", "10 jimicsi maalin kasta", "Small strength reps build momentum fast.", "Tiro yar oo joogto ah ayaa dhisa xoog.", "Complete 10 push-ups (wall, knee, or full).", "Samee 10 push-ups oo sax ah.", 14, "body"),
        exp("b5", "body", "8,000 steps a day", "8,000 tallaabo maalin kasta", "Stay gently active from morning to evening.", "Noqo mid firfircoon maalinta oo dhan.", "Reach at least 8,000 steps before bed.", "Gaar 8,000 tallaabo ka hor hurdada.", 21, "walk"),
        exp("b6", "body", "Posture check", "Sax fadhigaaga", "Un-slouch your shoulders whenever you sit.", "Toosi garbahaaga markasta oo aad fadhiisato.", "Check your posture three times during the day.", "Sax fadhigaaga saddex jeer maalintii.", 7, "body"),
        exp("b7", "body", "Short midday mobility", "Dhaqdhaqaaq duhurnimo", "Break long desk hours with quick movement.", "Jebi fadhiga dheer ee duhurnimo.", "Stand and move for 5 minutes every afternoon.", "Is taag oo dhaqaaq 5 daqiiqo galab kasta.", 10, "walk"),
        exp("b8", "body", "Early morning workout", "Jimicsi subaxeed", "Finish moving before the day gets busy.", "Dhammee jimicsiga ka hor inta uusan mashquulku bilaaban.", "Do 15 minutes of exercise before 9:00 AM.", "Samee 15 daqiiqo jimicsi ka hor 9:00 subaxnimo.", 21, "body"),

        // FOOD (8)
        exp("f1", "food", "Glass of water on waking", "Koob biyo ah subaxii", "Hydrate before coffee or breakfast.", "Cab biyo ka hor shaaha ama quraacda.", "Drink one full glass of water right after waking.", "Cab koob biyo ah markaad toosto.", 14, "water"),
        exp("f2", "food", "No sugary drinks", "Cabitaanno macaan la'aan", "Replace soda and sweet juice with water.", "Ku beddel cabitaannada macaan biyo.", "Drink only water, plain tea, or black coffee.", "Cab biyo ama shaah aan sonkor lahayn.", 14, "water"),
        exp("f3", "food", "One piece of fruit daily", "Hal miro maalin kasta", "An easy vitamin win with zero prep.", "Miro fudud oo nafaqo leh maalin kasta.", "Eat at least one whole fresh fruit today.", "Cun ugu yaraan hal miro maalin kasta.", 10, "food"),
        exp("f4", "food", "Vegetables with lunch", "Khudaar qadada", "Add color and fiber to your main meal.", "Ku dar khudaar qadadaada.", "Include one serving of vegetables at lunch.", "Ku dar khudaar qadada maalin kasta.", 14, "food"),
        exp("f5", "food", "No late-night snacks", "Cunto fudud la'aan habeenkii", "Give your digestion a real rest overnight.", "Sii calooshaada nasasho habeenkii.", "Avoid snacks after your evening dinner.", "Ha cunin cunto fudud cashada kadib.", 10, "food"),
        exp("f6", "food", "Home-cooked meal", "Cunto guriga lagu kariyay", "Know what goes on your plate today.", "Ogow waxaad cunayso maanta.", "Prepare and eat at least one home-cooked meal.", "Kari oo cun ugu yaraan hal cunto guriga ah.", 7, "food"),
        exp("f7", "food", "Slow, mindful chewing", "U cun si degan", "Slowing down helps you notice when you are full.", "Degganaantu waxay kaa caawisaa caafimaadka.", "Eat one meal slowly with no distractions.", "Hal cunto u cun si tartiib ah.", 7, "food"),
        exp("f8", "food", "Drink 2L water daily", "Cab 2 litir oo biyo ah", "Steady hydration keeps focus sharp.", "Biyuhu waxay xoojiyaan firfircoonida.", "Finish 2 liters of water throughout the day.", "Dhammee 2 litir oo biyo ah maalintii.", 21, "water"),

        // FAITH (8)
        exp("fa1", "faith", "Morning and evening adhkar", "Adkaarta subax iyo galab", "Anchor your mornings and evenings in calm remembrance.", "Subaxda iyo galabta ku xasili adkaarta.", "Read your morning and evening adhkar daily.", "Akhri adkaarta subaxda iyo galabta.", 14, "faith"),
        exp("fa2", "faith", "Read 1 page of Quran", "Akhri 1 bog oo Quraan ah", "A single steady page beats sporadic marathons.", "Hal bog oo joogto ah ayaa ka fiican mid googo'an.", "Read at least one page of Quran with focus.", "Akhri ugu yaraan hal bog oo Quraan ah.", 30, "book"),
        exp("fa3", "faith", "Pray on time", "Tuko waqtigeeda", "Pause the world briefly for every prayer.", "U jooji mashquulka salaad kasta.", "Aim to pray each salah near the start of its time.", "Tuko salaad kasta waqtigeeda.", 21, "faith"),
        exp("fa4", "faith", "Daily gratitude", "Shukri maalinle ah", "Notice three quiet blessings each day.", "Xus saddex nimco oo maalin kasta ah.", "Write or say three things you are grateful for.", "Sheeg saddex waxyaabood oo aad ugu mahadcelinayso.", 14, "mind"),
        exp("fa5", "faith", "Give small charity", "Sadaqo yar bixi", "Kindness softens the heart every day.", "Sadaqadu waxay jilcisaa qalbiga.", "Give a small amount or help someone in need.", "Bixi wax yar ama caawi qof baahan.", 7, "heart"),
        exp("fa6", "faith", "Listen to 10 min lecture", "Dhagayso 10 daqiiqo wacdi", "Feed your heart with beneficial knowledge.", "Ku quudi qalbigaaga cilmi faa'iido leh.", "Listen to 10 minutes of a beneficial reminder.", "Dhagayso 10 daqiiqo oo wacdi ah.", 10, "learning"),
        exp("fa7", "faith", "Reflect on one ayah", "U fiirso hal aayad", "Read one verse slowly with its meaning.", "Hal aayad iyo macnaheeda u akhri si degan.", "Read and reflect on one ayah and translation.", "Akhri oo u fiirso hal aayad iyo macnaheeda.", 14, "book"),
        exp("fa8", "faith", "Dua before sleep", "Duco ka hor hurdada", "Close your night gently in trust and peace.", "Habeenkaaga ku xir duco iyo nabad.", "Recite bedtime duas before going to sleep.", "Akhri ducada hurdada ka hor intaadan seexan.", 10, "sleep"),

        // FOCUS (8)
        exp("fo1", "focus", "One priority task first", "Hal hawl muhiim ah marka hore", "Finish your hardest thing before inbox noise.", "Dhammee hawsha ugu muhiimsan ka hor fariimaha.", "Work 30 minutes on your top task first.", "30 daqiiqo ku bixi hawshaada koowaad.", 14, "focus"),
        exp("fo2", "focus", "25-minute deep block", "25 daqiiqo diirad buuxda", "Single-tasking saves hours of context switching.", "Hal shay mar qura wuxuu badbaadiyaa waqti.", "Run one 25-minute timer with no interruptions.", "Samee hal 25-daqiiqo oo diirad buuxda ah.", 10, "alarm"),
        exp("fo3", "focus", "Write tomorrow's top 3", "Qor 3-da hawlood ee berri", "Wake up knowing exactly what matters.", "Toos adigoo og waxa kuu muhiim ah.", "Write down 3 tasks for tomorrow each evening.", "Qor 3 hawlood ee berri fiid kasta.", 14, "book"),
        exp("fo4", "focus", "Zero multitasking hour", "Saacad hal shay keliya", "Close extra tabs and focus on one thing.", "Xir bogagga badan oo diiradda saar hal shay.", "Work on a single task for 60 minutes.", "Ku shaqee hal shay oo keliya 60 daqiiqo.", 7, "focus"),
        exp("fo5", "focus", "Inbox check twice daily", "Eeg email-ka laba jeer oo keliya", "Stop refreshing messages all day.", "Ha eegin fariimaha daqiiqad kasta.", "Check email/messages only at noon and late day.", "Eeg fariimaha duhur iyo galab oo keliya.", 10, "phone"),
        exp("fo6", "focus", "Clear desk before work", "Nadiifi miiska shaqada", "Clear space makes a clearer mind.", "Meesha nadiifka ah waxay keenaysaa maskax deggan.", "Spend 2 minutes tidying your workspace first.", "Nadiifi miiskaaga 2 daqiiqo ka hor shaqada.", 14, "home"),
        exp("fo7", "focus", "Keep a distraction pad", "Qor fikradaha kugu soo dhaca", "Park random thoughts instead of chasing them.", "Ku qor fikradaha warqad intii aad ku mashquuli lahayd.", "Write stray thoughts on paper during work.", "Ku qor fikradaha kale warqad.", 7, "book"),
        exp("fo8", "focus", "No meetings before 10 AM", "Shir la'aan ka hor 10 AM", "Guard your sharpest morning hours.", "Ilaali saacadahaaga ugu fiican ee subaxda.", "Block 8–10 AM for quiet deep work.", "U qoondee subaxda shaqo degan.", 14, "focus"),

        // LEARNING (8)
        exp("l1", "learning", "Read 10 pages daily", "Akhri 10 bog maalin kasta", "Consistent reading compounds into books every year.", "Akhri joogto ah wuxuu dhisaa aqoon ballaaran.", "Read 10 pages of any non-fiction or story book.", "Akhri 10 bog oo buug ah maalin kasta.", 30, "book"),
        exp("l2", "learning", "5 new words a day", "5 eray oo cusub maalintii", "Tiny daily steps unlock a new language.", "Tallaabo yar ayaa furta luuqad cusub.", "Learn and review 5 new vocabulary words.", "Baro oo ku celi 5 eray oo cusub.", 14, "learning"),
        exp("l3", "learning", "20 min skill practice", "20 daqiiqo tababar xirfad", "Practice beats passively watching tutorials.", "Tababarka dhabta ah ayaa ka fiican daawashada.", "Actively practice one skill for 20 minutes.", "Ku tababaro hal xirfad 20 daqiiqo.", 21, "learning"),
        exp("l4", "learning", "Write 3 key takeaways", "Qor 3 qodob oo aad baratay", "Writing turns information into memory.", "Qoristu waxay xusuusta ka dhigtaa mid xooggan.", "Summarize 3 lessons learned from your day.", "Qor 3 cashar oo aad maanta baratay.", 14, "book"),
        exp("l5", "learning", "No passive video binges", "Yaree daawashada sabab la'aanta ah", "Replace autoplay with intentional learning.", "Ku beddel daawashada badan barasho ujeeddo leh.", "Choose what you watch on purpose today.", "Si ujeeddo leh u dooro waxaad daawanayso.", 7, "focus"),
        exp("l6", "learning", "15 min educational podcast", "15 daqiiqo podcast faa'iido leh", "Turn chores or commutes into learning time.", "U rog waqtiga safarka mid waxbarasho.", "Listen to 15 minutes of an educational show.", "Dhagayso 15 daqiiqo barnaamij waxbarasho ah.", 10, "learning"),
        exp("l7", "learning", "Review notes daily", "Dib u eeg qoraalladaada", "Short daily review keeps knowledge fresh.", "Dib u eegis yar waxay xafiddaa aqoonta.", "Spend 5 minutes reviewing notes you saved.", "5 daqiiqo dib u eeg qoraalladaada.", 10, "book"),
        exp("l8", "learning", "Ask one curious question", "Weydii hal su'aal oo wax tar leh", "Curiosity keeps your mind flexible and sharp.", "Su'aaluhu waxay furaan albaabada aqoonta.", "Look up one genuine question you had today.", "Raadi jawaabta hal su'aal oo aad isweydiisay.", 7, "learning"),

        // MONEY (8)
        exp("m1", "money", "Track every expense", "Diiwaangeli kharash kasta", "Awareness alone changes how you spend.", "Ogaanshaha kharashka ayaa badala habkaaga.", "Log every single purchase you make today.", "Qor wax kasta oo aad maanta iibsato.", 14, "money"),
        exp("m2", "money", "No impulse buys (24h rule)", "Xeerka 24 saacadood", "Wait a full day before buying non-essentials.", "Sug maalin ka hor intaadan iibsan wax aan degdeg ahayn.", "Put non-essential items on a 24-hour pause.", "Sug 24 saac ka hor iibka aan qasabka ahayn.", 14, "money"),
        exp("m3", "money", "No takeout today", "Cunto dibadda ah la'aan", "Save both money and calories in one move.", "Badbaadi lacag oo cun cunto caafimaad leh.", "Eat meals prepared at home today.", "Cun cunto guriga lagu diyaariyay.", 10, "food"),
        exp("m4", "money", "One zero-spend day", "Maalin kharash la'aan ah", "Practice contentment without buying anything extra.", "Ku tababaro qanaaco adigoo aan waxba iibsan.", "Spend $0 on non-essential purchases today.", "Waxba ha ku kharashgarayn waxyaabo dheeraad ah.", 7, "money"),
        exp("m5", "money", "Check bank balance", "Eeg hadhaaga lacagtaada", "Friendly daily visibility removes money anxiety.", "Ogaanshaha lacagtaada wuxuu yareeyaa walwalka.", "Open your banking app once and review calmly.", "Hal mar eeg xisaabtaada bangiga.", 7, "money"),
        exp("m6", "money", "Bring coffee from home", "Kafee guriga ka qaado", "Small cafe runs quietly add up over a month.", "Kharashyada yaryar way isbiirsadaan bishii.", "Make tea or coffee at home instead of buying.", "Shaaha ama kafeega guriga ku samayso.", 14, "coffee"),
        exp("m7", "money", "Save a small fixed amount", "Kaydi lacag yar maalin kasta", "Build the saving habit before the big amount.", "Dhis caadada kaydinta xitaa haday yar tahay.", "Move one small amount into savings today.", "U wareeji lacag yar kaydkaaga maanta.", 21, "money"),
        exp("m8", "money", "Cancel one unused plan", "Jooji hal subscription aanad isticmaalin", "Stop paying for forgotten subscriptions.", "Ha bixin lacag adeeg aanad adeegsan.", "Review and cancel one unused recurring fee.", "Eeg oo jooji hal kharash joogto ah oo aanad u baahnayn.", 7, "money"),

        // MIND (8)
        exp("mi1", "mind", "5 minutes quiet breathing", "5 daqiiqo neefsasho degan", "Slow breaths reset your nervous system fast.", "Neefsashada degan waxay dejisaa maskaxda.", "Sit quietly and breathe slowly for 5 minutes.", "Fadhiiso si deggan oo neefso 5 daqiiqo.", 10, "mind"),
        exp("mi2", "mind", "Write 3 lines journal", "Qor 3 sadar oo xusuus ah", "Empty busy thoughts onto paper.", "Ku daadi fikradaha mashquulka ah warqad.", "Write three honest sentences about your day.", "Qor saddex weedhood oo ku saabsan maalintaada.", 14, "book"),
        exp("mi3", "mind", "No news after dinner", "Wararka la'aan cashada kadib", "Protect your calm before going to sleep.", "Ilaali xasiloonidaada ka hor hurdada.", "Skip news feeds in the evening hours.", "Iska dhaaf wararka fiidkii.", 10, "no_phone"),
        exp("mi4", "mind", "10 minutes outdoors", "10 daqiiqo dibadda", "Fresh air shifts your mood almost immediately.", "Hawada cusub waxay hagaajisaa niyadda.", "Step outside and get natural air for 10 min.", "U bax dibadda 10 daqiiqo maalin kasta.", 14, "sun"),
        exp("mi5", "mind", "One kind message daily", "Hal fariin naxariis leh", "Connection lifts both you and the receiver.", "Xiriirka wanaagsan wuxuu farxad geliyaa labada qof.", "Send one short encouraging message to someone.", "U dir hal fariin dhiirrigelin ah qof aad taqaan.", 7, "heart"),
        exp("mi6", "mind", "Unplug 1 hour Sunday", "Hal saac oo aan shaashad lahayn", "Give your eyes and attention a weekly break.", "Sii indhahaaga nasasho toddobaadle ah.", "Spend one full hour offline with no screens.", "Hal saac ku qaado shaashad la'aan.", 14, "no_phone"),
        exp("mi7", "mind", "Pause before reacting", "Sug intaadan jawaabin", "Three calm breaths change difficult moments.", "Saddex neef oo deggan waxay badalaan jawaabta.", "Take one slow breath before replying when stressed.", "Hal neef qaado ka hor intaadan si degdeg ah u jawaabin.", 14, "mind"),
        exp("mi8", "mind", "Celebrate one small win", "U dabaaldeg hal guul oo yar", "Notice progress instead of only perfection.", "Arag horumarkaaga halkii aad eegi lahayd dhammaystirka.", "Name one thing you handled well today.", "Sheeg hal shay oo aad maanta si fiican u samaysay.", 10, "heart"),

        // HOME (8)
        exp("h1", "home", "Make bed every morning", "Hagaaji sariirta subax kasta", "Start your morning with one finished win.", "Subaxda ku bilow hal guul oo degdeg ah.", "Straighten your bed within 5 minutes of waking.", "Hagaaji sariirtaada 5 daqiiqo markaad toosto.", 21, "home"),
        exp("h2", "home", "5-minute evening tidy", "5 daqiiqo hagaajin fiidkii", "Wake up to a calmer room tomorrow.", "Ku toos qol nadiif ah berri subax.", "Put away stray items for 5 minutes before bed.", "Hagaaji alaabta 5 daqiiqo ka hor hurdada.", 14, "home"),
        exp("h3", "home", "Empty sink before sleep", "Nadiifi weelasha ka hor hurdada", "A clean kitchen makes morning easier.", "Jikada nadiifka ah waxay fududaysaa subaxda.", "Wash or load dishes before heading to bed.", "Dhaq weelasha ka hor intaadan seexan.", 14, "home"),
        exp("h4", "home", "Declutter one item daily", "Ka saar hal shay oo dheeraad ah", "Gradual lightness without weekend overwhelm.", "Iska yaree alaabta aanad u baahnayn si tartiib ah.", "Donate, recycle, or toss one unused item.", "Bixi ama tuur hal shay oo aanad isticmaalin.", 14, "home"),
        exp("h5", "home", "Prep clothes at night", "Diyaari dharka habeenkii", "Smooth out hectic morning decisions.", "Fududee go'aannada subaxdaada.", "Pick tomorrow's outfit before sleeping.", "Dooro dharkaaga berri ka hor hurdada.", 10, "home"),
        exp("h6", "home", "Open windows 10 min", "Fur daaqadaha 10 daqiiqo", "Refresh your indoor air every morning.", "Cusboonaysii hawada guriga subax kasta.", "Crack windows open for 10 minutes of fresh air.", "Fur daaqadaha 10 daqiiqo subax kasta.", 10, "sun"),
        exp("h7", "home", "Clear kitchen counter", "Nadiifi miiska jikada", "Keep one flat surface clean every day.", "Hal meel oo nadiif ah joogtee maalin kasta.", "Wipe down and clear the main counter nightly.", "Tirtir oo nadiifi miiska jikada habeen kasta.", 14, "home"),
        exp("h8", "home", "One load laundry habit", "Dhar-dhaqid nidaamsan", "Stay ahead instead of letting baskets pile up.", "Ha u ogolaan dharka inay ku ururaan.", "Put away clean laundry the same day.", "Hagaaji dharka nadiifka ah isla maalintaas.", 7, "home")
    )

    val starterExperiments: List<ExperimentTemplate> = listOf(
        experiments.first { it.id == "s3" }, // Read before bed
        experiments.first { it.id == "fa1" }, // Morning and evening adhkar
        experiments.first { it.id == "s1" }  // No phone in bed
    )

    val pickedForYou: List<ExperimentTemplate> = listOf(
        experiments.first { it.id == "s3" },
        experiments.first { it.id == "fa1" },
        experiments.first { it.id == "s1" },
        experiments.first { it.id == "b1" }
    )

    fun groupById(id: String): ExperimentGroup =
        groups.firstOrNull { it.id == id } ?: groups.first()

    fun experimentsForGroup(groupId: String): List<ExperimentTemplate> =
        experiments.filter { it.groupId == groupId }

    fun experimentById(id: String): ExperimentTemplate? =
        experiments.firstOrNull { it.id == id }

    fun search(query: String, lang: AppLanguage): List<ExperimentTemplate> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return experiments.filter { exp ->
            val group = groupById(exp.groupId)
            exp.title(lang).lowercase().contains(q) ||
                exp.description(lang).lowercase().contains(q) ||
                exp.titleEn.lowercase().contains(q) ||
                exp.titleSo.lowercase().contains(q) ||
                group.titleEn.lowercase().contains(q) ||
                group.titleSo.lowercase().contains(q)
        }
    }
}
