package app.caregotchi.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** The language the app speaks right now (set from the activity's locale). */
object Lang { @Volatile var ru = true; @Volatile var cs = false }

/** How Russian words agree with the user: «благодарен» or «благодарна». */
object Gender { @Volatile var fem = false }

private val MARK = Regex("""\{([^{}|]*)\|([^{}|]*)\}""")
/** Picks the masculine or feminine form in «{благодарен|благодарна}» marks. */
fun g(s: String): String = if ('{' !in s) s else MARK.replace(s) { if (Gender.fem) it.groupValues[2] else it.groupValues[1] }

private val CZ = mapOf(
    "a day off" to "den volna", "off" to "volno", "pill" to "tableta", "pills" to "tablety",
    "today" to "dnes", "yesterday" to "včera", "h" to "h", "min" to "min", "s" to "s",
    "Feeling better?" to "Je ti už lépe?", "I feel bad" to "Není mi dobře",
    "Water" to "Voda", "Medicine" to "Léky", "Food" to "Jídlo", "Sleep" to "Spánek",
    "Move" to "Pohyb", "Movement" to "Pohyb", "Taken" to "Užito", "Done" to "Hotovo",
    "Cancel" to "Zrušit", "Save" to "Uložit", "Delete" to "Smazat", "Edit" to "Upravit",
    "Back" to "Zpět", "Close" to "Zavřít", "Settings" to "Nastavení", "Diary" to "Deník",
    "Home" to "Domů", "Shop" to "Obchod", "Pets" to "Mazlíčci", "Statistics" to "Statistiky",
    "Report" to "Zpráva", "Today" to "Dnes", "Yesterday" to "Včera", "Morning" to "Ráno",
    "Evening" to "Večer", "Breakfast" to "Snídaně", "Lunch" to "Oběd", "Dinner" to "Večeře",
    "Water" to "Voda", "Coffee" to "Káva", "Tea" to "Čaj", "Walk" to "Procházka",
    "Exercise" to "Cvičení", "Sleep well" to "Dobře se vyspi", "No data" to "Zatím žádné údaje",
    "Every day" to "Každý den", "Never" to "Nikdy", "Weekly" to "Týdně",
    "January" to "leden", "February" to "únor", "March" to "březen", "April" to "duben",
    "May" to "květen", "June" to "červen", "July" to "červenec", "August" to "srpen",
    "September" to "září", "October" to "říjen", "November" to "listopad", "December" to "prosinec"
) + mapOf(
    "Not a Caregotchi backup" to "Tohle není záloha aplikace Caregotchi",
    "A pet that cares as you do" to "Mazlíček, o kterého pečuješ tím, že pečuješ o sebe",
    "Choose your first pet" to "Vyber si svého prvního mazlíčka",
    "Name" to "Jméno",
    "Next" to "Pokračovat",
    "I have a backup from another phone" to "Mám zálohu z jiného telefonu",
    "Medicine" to "Léky",
    "Your rhythm" to "Tvůj denní rytmus",
    "Wake-up" to "Vstávání",
    "Bedtime" to "Čas spánku",
    "Move into the hollow" to "Vstoupit do domečku",
    "Window" to "Parapet",
    "Diary" to "Deník",
    "Hollow" to "Domeček",
    "Pets" to "Mazlíčci",
    "Shop" to "Obchod",
    "Yum! Porridge is the best food for us both." to "Mňam! Kaše chutná nám oběma.",
    "Glug glug. Water is good." to "Srk, srk. Voda je důležitá.",
    "Good morning! Big stretch." to "Dobré ráno! Pořádně se protáhneme.",
    "Good night. Curling up." to "Dobrou noc. Zachumlám se.",
    "I'm here. When it eases, say so." to "Jsem tu. Až se ti uleví, dej mi vědět.",
    "Zzz… (asleep)" to "Chrr… (spím)",
    "A blanket day. Nothing to do – just rest." to "Dnes odpočíváme pod dekou. Nemusíš nic dělat.",
    "Achoo. Two good days and I'll be well." to "Hepčík. Ještě pár dobrých dní a bude mi lépe.",
    "I'm laid up… Eat, drink, take your medicine – it helps me too." to "Není mi dobře… Jez, pij a vezmi si léky. Pomůže to i mně.",
    "Good morning! Breakfast? Porridge for me." to "Dobré ráno! Dáme snídani? Já si dám kaši.",
    "I'm hungry… We haven't eaten for a while." to "Mám hlad… Už jsme dlouho nejedli.",
    "I'm thirsty. A glass of water?" to "Mám žízeň. Nedáme si sklenici vody?",
    "A walk, maybe? Even ten minutes." to "Co se trochu projít? Stačí i deset minut.",
    "That was tasty! No vegetables yet today though." to "To byla dobrota! Dnes jsme ale ještě neměli zeleninu.",
    "Coffee after four can keep you awake. I'll have chamomile tea!" to "Káva po čtvrté může rušit spánek. Já si dám heřmánkový čaj!",
    "Yawn… Time for bed soon." to "Zív… Brzy bude čas jít spát.",
    "I feel great! Thank you for looking after us." to "Je mi skvěle! Děkuju, že se o nás staráš.",
    "I'm here. How are you?" to "Jsem tu. Jak se máš?",
    "Caregotchi" to "Tama",
    "Fed" to "Nakrmil/a",
    "Ate" to "Jedl/a",
    "Pill" to "Lék",
    "Sport" to "Sport",
    "Up" to "Vstávání",
    "Bed" to "Ulehnutí",
    "Coffee" to "Káva",
    "Own" to "Vlastní",
    "I feel bad" to "Není mi dobře",
    "Daily rhythm" to "Denní rytmus",
    "Goals" to "Cíle",
    "Reminders" to "Připomínky",
    "Troubles" to "Potíže",
    "Look & language" to "Vzhled a jazyk",
    "light" to "světlý",
    "candlelight" to "teplé světlo",
    "system" to "podle systému",
    "Weather" to "Počasí",
    "no town" to "není vybrané město",
    "Move phones" to "Přenos mezi telefony",
    "a backup" to "záloha",
    "For the doctor" to "Pro lékaře",
    "3-month PDF" to "PDF za 3 měsíce",
    "Settings" to "Nastavení",
    "Everything stays on this phone." to "Všechna data zůstávají v tomto telefonu.",
    "Keeper of the hollow" to "Strážce domečku",
    "Move to another phone" to "Přenést do jiného telefonu",
    "This sets when the pet wakes, gets thirsty and yawns." to "Tím nastavíš, kdy se mazlíček probouzí, dostává žízeň a začíná zívat.",
    "Meals" to "Jídla",
    "Pressure outside" to "Venkovní tlak",
    "Periods" to "Menstruační cyklus",
    "Strict mode" to "Přísný režim",
    "Your own troubles" to "Vlastní potíže",
    "Add" to "Přidat",
    "Theme" to "Motiv",
    "Light" to "Světlý",
    "Candlelight" to "Teplé světlo",
    "System" to "Podle systému",
    "Language" to "Jazyk",
    "Another town" to "Jiné město",
    "Start typing the name" to "Začni psát název města",
    "Backup saved" to "Záloha uložena",
    "Couldn't save" to "Zálohu se nepodařilo uložit",
    "All restored" to "Obnova dokončena",
    "Make the PDF and send" to "Vytvořit PDF a odeslat",
    "This is a diary, not a diagnosis." to "Tohle je deník, nikoli diagnóza.",
    "Report a bug" to "Nahlásit chybu",
    "Suggest an idea" to "Navrhnout nápad",
    "Follow the updates" to "Sledovat novinky",
    "StillCraft chat" to "Komunita StillCraft",
    "Support Caregotchi" to "Podpořit Caregotchi",
    "More StillCraft apps" to "Další aplikace StillCraft",
    "Source code" to "Zdrojový kód",
    "+ one more meal" to "+ přidat další jídlo",
    "Notifications are on ✓" to "Upozornění jsou zapnutá ✓",
    "Notifications are off" to "Upozornění jsou vypnutá",
    "New medicine" to "Nový lék",
    "Prescription" to "Předpis",
    "When to take it" to "Kdy lék užívat",
    "On a schedule" to "Pravidelně podle rozvrhu",
    "When needed" to "Podle potřeby",
    "Tied to meals" to "Navázat na jídla",
    "for medicine taken before or after food" to "pro léky užívané před jídlem nebo po jídle",
    "No" to "Ne",
    "Before" to "Před jídlem",
    "With" to "S jídlem",
    "After" to "Po jídle",
    "Which meals" to "Která jídla",
    "Pick at least one meal." to "Vyber alespoň jedno jídlo.",
    "Start" to "Začátek",
    "Course" to "Doba užívání",
    "no end" to "bez konce",
    "No end" to "Bez konce",
    "Other" to "Jiné",
    "Days in the course" to "Počet dní užívání",
    "Is it a painkiller?" to "Jde o lék proti bolesti?",
    "Simple" to "Běžný",
    "Triptan" to "Triptan",
    "Stock" to "Zásoba",
    "Pills left" to "Zbývající tablety",
    "not counted" to "nepočítá se",
    "How much a dose" to "Kolik užít při jedné dávce",
    "The same every day" to "Stejně každý den",
    "Different by day" to "Jiné podle dne",
    "Pills a dose" to "Tablety v jedné dávce",
    "Pot on the windowsill" to "Květináč na parapetu",
    "Save" to "Uložit",
    "I no longer take it" to "Už tento lék neužívám",
    "Mint" to "Máta",
    "Chamomile" to "Heřmánek",
    "Lavender" to "Levandule",
    "Rosemary" to "Rozmarýn",
    "Sage" to "Šalvěj",
    "Aloe" to "Aloe",
    "Windowsill" to "Parapet",
    "Each medicine is a pot. On time, it blooms." to "Každý lék má svůj květináč. Když ho užiješ včas, rozkvete.",
    "wilting" to "uvadá",
    "blooms" to "kvete",
    "+ Medicine" to "+ Přidat lék",
    "The week's pill box" to "Týdenní dávkovač léků",
    "Time for the pharmacy" to "Je čas doplnit zásoby",
    "Starting soon" to "Brzy začne užívání",
    "The course ends" to "Užívání končí",
    "Today" to "Dnes",
    "Tomorrow" to "Zítra",
    "Next Monday" to "Příští pondělí",
    "Taken" to "Užito",
    "Done" to "Hotovo",
    "Cancel" to "Zrušit",
    "Delete" to "Smazat",
    "Edit" to "Upravit",
    "Back" to "Zpět",
    "Close" to "Zavřít",
    "Home" to "Domů",
    "Statistics" to "Statistiky",
    "Report" to "Zpráva",
    "Breakfast" to "Snídaně",
    "Lunch" to "Oběd",
    "Dinner" to "Večeře",
    "Tea" to "Čaj",
    "Walk" to "Procházka",
    "Exercise" to "Cvičení",
    "Sleep well" to "Dobře se vyspi",
    "No data" to "Zatím žádné údaje",
    "Every day" to "Každý den",
    "Never" to "Nikdy",
    "Weekly" to "Týdně"
) + mapOf(
    "It eats when you eat, drinks when you drink, gets its berry when you take your medicine, and sleeps when you sleep. A migraine or any other trouble takes nothing from it – it just brings a blanket." to "Jí, když jíš ty, pije, když piješ ty, za užité léky dostane svou bobulku a usíná spolu s tebou. Migréna ani jiné potíže mu nic nevezmou – jen ti přinese deku.",
    "Name, e.g. «Magnesium»" to "Název, například „Hořčík“",
    "+ Add" to "+ Přidat",
    "As-needed medicine (for a spell) is added on the windowsill." to "Léky užívané podle potřeby přidáš na parapetu.",
    "This sets when the pet gets hungry, thirsty and sleepy. You can change it all in the settings." to "Tím nastavíš, kdy bude mít mazlíček hlad, žízeň a kdy se mu bude chtít spát. V nastavení to můžeš kdykoli změnit.",
    "Water a day" to "Vody za den",
    "Moving a day" to "Pohybu za den",
    "The app is a diary and a friend, not a doctor. Your doctor sets doses and schedules." to "Aplikace je deník a kamarád, ne lékař. Dávkování a léčebný plán určuje tvůj lékař.",
    "Task done: \\${quest.text(s)} · +\\${quest.leaves}" to "Úkol splněn: \\${quest.text(s)} · +\\${quest.leaves}",
    "The pressure is falling \\${fmt1(-o.fall)} hPa. Keep a pill close." to "Tlak rychle klesá o \\${fmt1(-o.fall)} hPa. Měj své léky po ruce.",
    "Time for «\\${due.first.name}». I'm waiting for my berry!" to "Je čas na lék „\\${due.first.name}“. Čekám na svou bobulku!",
    "Coffee after four can keep you awake. I'll have chamomile tea!" to "Káva po čtvrté může rušit spánek. Já si dám heřmánkový čaj!",
    "\\$mg mg" to "\\$mg mg",
    " and \\${d.opens.size - 1} more" to " a dalších \\${d.opens.size - 1}",
    " · \\$long so far" to " · zatím \\$long",
    "Daily rhythm" to "Denní rytmus",
    "\\$onCount of 6 on" to "Zapnuto \\$onCount ze 6",
    "pressure, own" to "tlak, vlastní",
    "3-month PDF" to "PDF za poslední 3 měsíce",
    "\\$water gl." to "\\$water sklenic",
    "\\$move min" to "\\$move min",
    "Keeper of the hollow" to "Strážce domečku",
    "Level \\${d.level.first}" to "Úroveň \\${d.level.first}",
    "\\${d.book.streak} days in a row · \\${d.s.leaves} leaves" to "\\${d.book.streak} dní v řadě · \\${d.s.leaves} lístků",
    "Tap a glass to set the goal: \\${s.waterGoal}" to "Klepnutím na sklenici nastavíš denní cíl: \\${s.waterGoal}",
    "The pet writes in notifications – you can mark «Taken» right there." to "Mazlíček píše do oznámení – lék můžeš označit jako užitý přímo tam.",
    "Check blood pressure" to "Měření krevního tlaku",
    "at \\${hhmm((s.bedtime - 30 + 1440) % 1440)}" to "v \\${hhmm((s.bedtime - 30 + 1440) % 1440)}",
    "2 hours after medicine for a spell" to "2 hodiny po léku při potížích",
    "So medicine is reminded on the minute" to "Díky tomu se léky připomenou přesně na čas.",
    "the pet warns when it falls fast" to "mazlíček upozorní na rychlý pokles tlaku",
    "start and end in «I feel bad», the cycle day; the detective ties symptoms to the cycle" to "začátek a konec zaznamenáš v části „Není mi dobře“; detektiv hledá souvislosti mezi příznaky a cyklem",
    "a week without care and the pet leaves for grandma's" to "po týdnu bez péče odjede mazlíček na prázdniny k babičce",
    "They appear in «I feel bad» next to the others." to "Zobrazí se v části „Není mi dobře“ vedle ostatních potíží.",
    "E.g. «Knee»" to "Například „Koleno“",
    "No town yet" to "Zatím není vybrané město",
    "Only the town's coordinates are sent, for the weather and the pressure." to "Odesílají se pouze souřadnice města kvůli počasí a atmosférickému tlaku.",
    "One file with everything: marks, medicine, spells, pets, leaves and things." to "Jeden soubor se vším: záznamy, léky, potíže, mazlíčci, lístky i vybavení.",
    "On the old phone – «Save a backup»" to "Na starém telefonu zvol „Uložit zálohu“.",
    "Send the file to yourself: Telegram, mail or a drive." to "Pošli si soubor například přes Telegram, e-mail nebo cloud.",
    "On the new one – «Restore»" to "Na novém telefonu zvol „Obnovit“.",
    "Pick the file. Whatever is on the new phone is replaced." to "Vyber soubor. Dosavadní data v novém telefonu budou nahrazena.",
    "Or right at first start: «I have a backup from another phone»." to "Nebo hned při prvním spuštění zvol „Mám zálohu z jiného telefonu“.",
    "A 3-month report" to "Zpráva za 3 měsíce",
    "how many spells and how strong" to "kolik potíží se objevilo a jak byly silné",
    "a calendar of spells and painkiller days" to "kalendář potíží a dnů s léky proti bolesti",
    "which medicine was taken and how often" to "jaké léky a jak často byly užívány",
    "what helped – from «Feeling better?»" to "co pomohlo – podle odpovědí na otázku „Je ti lépe?“",
    "Awake \\${awake / 60} h \\${awake % 60} min, asleep \\${(1440 - awake) / 60} h" to "Vzhůru \\${awake / 60} h \\${awake % 60} min, spánek \\${(1440 - awake) / 60} h",
    "Your own times, for those who eat by the clock. Medicine «before» or «after» a meal follows them too." to "Vlastní časy pro ty, kdo jedí podle rozvrhu. Léky užívané před jídlem nebo po něm se přizpůsobí také.",
    "each for its own kind of care" to "každý za jiný druh péče",
    "Badges on the blanket" to "Odznaky na dece",
    "The egg comes for: \\${sp.how}" to "Vajíčko získáš za: \\${sp.how}",
    "A warm egg. It's about to hatch." to "Hřejivé vajíčko. Brzy se vylíhne.",
    "Every pet found!" to "Všichni mazlíčci jsou objeveni!",
    "The incubator is empty" to "Líheň je prázdná",
    "Egg" to "Vajíčko",
    "About" to "O mazlíčkovi",
    "Looks" to "Vzhled",
    "Lives in the hollow and shares all your care." to "Bydlí v domečku a prožívá s tebou každodenní péči.",
    "Each medicine is a pot. On time, it blooms." to "Každý lék má svůj květináč. Při včasném užití rozkvete.",
    "Add your medicine – each grows here as a pot. The pet will remind you and cheer every pill." to "Přidej své léky – každý tu poroste ve vlastním květináči. Mazlíček ti je připomene a bude mít radost z každé užité tablety.",
    "days with painkillers this month. More often and the pills themselves can cause headaches." to "dnů s léky proti bolesti tento měsíc. Příliš časté užívání může samo vyvolávat bolesti hlavy.",
    "for medicine taken before or after food" to "pro léky užívané před jídlem nebo po něm",
    "Your own meal times are in Settings → Reminders." to "Vlastní časy jídel nastavíš v Nastavení → Připomínky.",
    "for the count: painkillers taken too often can cause headaches" to "pro statistiku: příliš časté užívání léků proti bolesti může způsobovat bolesti hlavy",
    "lasts \\$it d" to "vystačí na \\$it dní",
    "in turn, from the course's first day" to "střídání začíná prvním dnem užívání",
    "Today is" to "Dnes je",
    "Pot on the windowsill" to "Květináč na parapetu",
    "The app gives no medical advice – your doctor sets doses and schedules." to "Aplikace neposkytuje lékařské rady – dávkování a léčebný plán určuje tvůj lékař."
) + mapOf(
    "How did you eat?" to "Jak ses najedl/a?",
    "You can skip this – the meal is saved." to "Tento krok můžeš přeskočit – jídlo se uloží.",
    "How wholesome" to "Jak zdravé jídlo bylo",
    "Vitamins! I can feel myself growing." to "Samé vitamíny! Už cítím, jak rostu.",
    "Filling and calm." to "Syté a příjemné.",
    "Yummy! Vegetables next time?" to "Mňam! Příště přidáme zeleninu?",
    "What was on the plate" to "Co bylo na talíři",
    "Moving" to "Pohyb",
    "Everything counts: a walk to the shop too." to "Počítá se všechno, i cesta pěšky do obchodu.",
    "Medicine" to "Léky",
    "No medicine yet. Add it on the windowsill." to "Zatím tu nejsou žádné léky. Přidej je na parapetu.",
    "now" to "teď",
    "Taken" to "Užito",
    "as needed" to "podle potřeby",
    "Add medicine" to "Přidat lék",
    "Now" to "Nyní",
    "open" to "otevřeno",
    "What's wrong?" to "Co tě trápí?",
    "Something else too?" to "Ještě něco dalšího?",
    "Writing it down is care too. The pet loses nothing." to "I zapsat potíže je projev péče. Mazlíček tím nic neztrácí.",
    "Several can go at once: each with its own medicine and its own «eased»." to "Můžeš zaznamenat více potíží najednou – každou zvlášť, včetně léků a úlevy.",
    "Period" to "Menstruace",
    "Over? And what bothers you today" to "Už skončila? A co tě dnes trápí?",
    "Not a spell but a state: the start, the end and symptoms apart" to "Nejde o záchvat, ale o stav: začátek, konec a příznaky se evidují zvlášť.",
    "Take the blanket off" to "Sundat deku",
    "I'm ill – a blanket day" to "Je mi špatně – den pod dekou",
    "Needs stand still; the day counts as good." to "Potřeby se pozastaví a den se počítá jako dobrý.",
    "Today's tasks" to "Dnešní úkoly",
    "done" to "splněno",
    "Tomorrow" to "Zítra",
    "The week's chest" to "Týdenní truhla",
    "Five good days in a week and the chest opens. Blanket days and days with a spell count too." to "Po pěti dobrých dnech v týdnu se truhla otevře. Počítají se i dny pod dekou a dny s potížemi.",
    "This week's chest is open. A new one on Monday." to "Týdenní truhla je otevřená. Nová bude v pondělí.",
    "Open the chest" to "Otevřít truhlu",
    "In the chest" to "V truhle",
    "Blanket" to "Deka",
    "Take it" to "Vzít si",
    "Food today" to "Dnešní jídlo",
    "Water today" to "Dnešní pití",
    "Medicine today" to "Dnešní léky",
    "Moving today" to "Dnešní pohyb",
    "Sleep" to "Spánek",
    "Mark «Bed» at night and «Up» in the morning." to "Večer označ „Do postele“ a ráno „Vstát“.",
    "Nothing yet." to "Zatím nic.",
    "undo" to "Vrátit zpět",
    "Tap a record to change its time or details." to "Klepnutím na záznam upravíš čas nebo podrobnosti.",
    "Add something earlier" to "Přidat dřívější záznam",
    "Open the day in the diary" to "Otevřít den v deníku",
    " · wholesome" to " · zdravé",
    " · fast food/sweets" to " · fast food/sladkosti",
    " · ordinary" to " · běžné",
    "A glass of water" to "Sklenice vody",
    " · on time" to " · včas",
    " · late" to " · pozdě",
    "Went to bed" to "Šel/šla spát",
    "Got up" to "Vstal/a",
    "Hush, I'm here" to "Pššt, jsem tu",
    "How strong" to "Jak silné",
    "Where" to "Kde",
    "Also" to "Také",
    "Took" to "Užil/a",
    "Nothing" to "Nic",
    "Maybe because of" to "Možná kvůli",
    "Hide" to "Skrýt",
    "It eased" to "Ulevilo se",
    "Level \${parts[1]}!" to "Úroveň \${parts[1]}!",
    "+50 leaves. New things may be open in the shop." to "+50 lístků. V obchodě se možná odemkly nové věci.",
    "Hooray" to "Hurá",
    "A new egg!" to "Nové vajíčko!",
    "To the nest" to "Do hnízda",
    "Hello!" to "Ahoj!",
    "A new stage!" to "Nová vývojová fáze!",
    "So big!" to "Už jsem tak velký/á!",
    "A new badge" to "Nový odznak",
    "Sew it on" to "Přišít odznak",
    "A blanket saved the streak" to "Deka zachránila sérii",
    "Thanks" to "Děkuju",
    "Blood pressure" to "Krevní tlak",
    "The first reading" to "První měření",
    "Systolic" to "Systolický",
    "Diastolic" to "Diastolický",
    "Pulse" to "Tep",
    "The pulse is optional." to "Tep je nepovinný.",
    "I feel bad – write down a spell" to "Není mi dobře – zaznamenej potíže",
    "Your own care" to "Tvoje vlastní péče",
    "Nothing yet – add the first one." to "Zatím tu nic není – přidej první položku.",
    "remove" to "odebrat",
    "mark" to "zaznamenat",
    "Add" to "Přidat",
    "Edit the list" to "Upravit seznam",
    "Caffeine" to "Kofein",
    "A double or a big mug" to "Dvojité espresso nebo velký hrnek",
    "After four, caffeine may get in the way of sleep – the pet will notice." to "Kofein po čtvrté může narušit spánek – mazlíček si toho všimne.",
    "No marks this day. That happens." to "Dnes tu nejsou žádné záznamy. To se stává.",
    "A blanket day – resting and getting well." to "Den pod dekou – odpočíváme a zotavujeme se.",
    "It was hard, but we held on well." to "Bylo to náročné, ale zvládli jsme to.",
    "A great day – we did it all!" to "Skvělý den – všechno jsme zvládli!",
    "A good day. Nearly all done." to "Dobrý den. Téměř vše je splněno.",
    "A bit little care… We'll catch up tomorrow." to "Dnes jsme o sebe pečovali trochu méně… Zítra to doženeme.",
    "none" to "žádné",
    " · ongoing" to " · probíhá",
    "The day's thread" to "Průběh dne",
    "Not a single mark." to "Ani jeden záznam.",
    "+ Add to this day" to "+ Přidat do tohoto dne",
    "Steady" to "Stabilní",
    "Breakfast" to "Snídaně",
    "Lunch" to "Oběd",
    "Dinner" to "Večeře",
    "Walk 30 min" to "Procházka 30 min",
    "Not marked yet" to "Zatím nezaznamenáno",
    "Forgot to mark?" to "Zapomněl/a jsi záznam přidat?",
    "Tap to mark it now." to "Klepnutím ho zaznamenáš teď.",
    "Tap to add it to that day." to "Klepnutím ho přidáš k danému dni.",
    "Quilt" to "Přehled",
    "Detective" to "Detektiv",
    "Letter" to "Dopis",
    "Numbers" to "Čísla",
    "No clues yet. Write down your spells and your care – after three spells the detective starts looking for links: sleep, food, water, moving, medicine and weather." to "Zatím nemám žádné indicie. Zapisuj své potíže a každodenní péči. Po třech epizodách začnu hledat souvislosti se spánkem, jídlem, pitím, pohybem, léky a počasím.",
    "Sounds right" to "To sedí",
    "Strike out" to "Vyřadit",
    "In the file ✓" to "Uloženo ✓",
    "Report for the doctor (PDF)" to "Zpráva pro lékaře (PDF)",
    "Latest spells" to "Poslední epizody",
    "None – good." to "Žádné – to je dobře.",
    " · helped" to " · pomohlo",
    " · a little" to " · trochu",
    " · didn't help" to " · nepomohlo",
    "What it was" to "Co se stalo",
    "When" to "Kdy",
    "still going" to "stále trvá",
    "End" to "Konec",
    "It eased now" to "Nyní se ulevilo",
    "Strength" to "Intenzita",
    "Where it hurt" to "Kde to bolelo",
    "What else" to "Co dalšího",
    "What you took" to "Co sis vzal/a",
    "Did it help?" to "Pomohlo to?",
    "Yes" to "Ano",
    "A little" to "Trochu",
    "No" to "Ne",
    "the detective compares it with good days" to "detektiv to porovnává s dobrými dny",
    "Note" to "Poznámka",
    "Anything else worth remembering" to "Ještě něco, co stojí za zapamatování",
    "Delete" to "Smazat",
    "Began" to "Začalo",
    "The last day" to "Poslední den",
    "No, still going" to "Ne, stále trvá",
    "Ended yesterday" to "Skončilo včera",
    "Ended today" to "Skončilo dnes",
    "Symptoms – head, stomach, sleeplessness – go in «I feel bad» on their own. The detective ties them to the cycle days." to "Příznaky – bolest hlavy, žaludku nebo nespavost – zapisuj samostatně v části „Není mi dobře“. Detektiv je propojí s dny cyklu.",
    "This week" to "Tento týden",
    "This month" to "Tento měsíc",
    "How you felt" to "Jak ses cítil/a",
    "Not one bad spell" to "Ani jedna epizoda potíží",
    "Care" to "Péče",
    "Water goal" to "Cíl pití",
    "Meals" to "Jídla",
    "Scheduled medicine" to "Léky podle rozvrhu",
    "The month's jars" to "Sklenice za celý měsíc",
    "How full an average day was" to "Jak naplněný byl průměrný den",
    "Today on the line" to "Dnešní průběh",
    "Nothing yet – marks are made in the hollow." to "Zatím nic – záznamy přidáš v domečku.",
    "The first letter comes on Sunday" to "První dopis přijde v neděli",
    "New letter" to "Nový dopis",
    "tap to open" to "klepnutím otevřeš",
    "Report for the doctor" to "Zpráva pro lékaře",
    "Summary" to "Souhrn",
    "No spells written down." to "Nejsou zaznamenány žádné epizody potíží.",
    "Spells" to "Epizody potíží",
    "Written down in the Caregotchi app. This is a diary, not a diagnosis." to "Zaznamenáno v aplikaci Tama. Jde o deník, nikoli diagnózu.",
    "Date       Time    Pressure   Pulse" to "Datum       Čas    Tlak   Tep",
    "Date       Time    Length     Str.  What              Taken / helped" to "Datum       Čas    Délka     Int.  Co se stalo       Léky / úleva"
) + mapOf(
    "How did you eat?" to "Jak ses najedl/a?",
    "You can skip this – the meal is saved." to "Tento krok můžeš přeskočit – jídlo se uloží.",
    "How wholesome" to "Jak zdravé jídlo bylo",
    "Vitamins! I can feel myself growing." to "Samé vitamíny! Už cítím, jak rostu.",
    "Filling and calm." to "Syté a příjemné.",
    "Yummy! Vegetables next time?" to "Mňam! Příště přidáme zeleninu?",
    "What was on the plate" to "Co bylo na talíři",
    "Everything counts: a walk to the shop too." to "Počítá se všechno, i cesta pěšky do obchodu.",
    "No medicine yet. Add it on the windowsill." to "Zatím tu nejsou žádné léky. Přidej je na parapetu.",
    "What's wrong?" to "Co tě trápí?",
    "Something else too?" to "Ještě něco dalšího?",
    "Take the blanket off" to "Sundat deku",
    "I'm ill – a blanket day" to "Je mi špatně – den pod dekou",
    "Needs stand still; the day counts as good." to "Potřeby se pozastaví a den se počítá jako dobrý.",
    "Today's tasks" to "Dnešní úkoly",
    "The week's chest" to "Týdenní truhla",
    "Open the chest" to "Otevřít truhlu",
    "In the chest" to "V truhle",
    "Blanket" to "Deka",
    "Take it" to "Vzít si",
    "Food today" to "Dnešní jídlo",
    "Water today" to "Dnešní pití",
    "Medicine today" to "Dnešní léky",
    "Moving today" to "Dnešní pohyb",
    "Mark «Bed» at night and «Up» in the morning." to "Večer označ „Do postele“ a ráno „Vstát“.",
    "Tap a record to change its time or details." to "Klepnutím na záznam upravíš čas nebo podrobnosti.",
    "Add something earlier" to "Přidat dřívější záznam",
    "Open the day in the diary" to "Otevřít den v deníku",
    "A glass of water" to "Sklenice vody",
    "Went to bed" to "Šel/šla spát",
    "Got up" to "Vstal/a",
    "Hush, I'm here" to "Pššt, jsem tu",
    "How strong" to "Jak silné",
    "Where" to "Kde",
    "Also" to "Také",
    "Took" to "Užil/a",
    "Maybe because of" to "Možná kvůli",
    "It eased" to "Ulevilo se",
    "Hooray" to "Hurá",
    "A new egg!" to "Nové vajíčko!",
    "To the nest" to "Do hnízda",
    "Hello!" to "Ahoj!",
    "A new stage!" to "Nová vývojová fáze!",
    "So big!" to "Už jsem tak velký/á!",
    "A new badge" to "Nový odznak",
    "Sew it on" to "Přišít odznak",
    "Thanks" to "Děkuju",
    "The first reading" to "První měření",
    "Systolic" to "Systolický",
    "Diastolic" to "Diastolický",
    "Pulse" to "Tep",
    "The pulse is optional." to "Tep je nepovinný.",
    "Your own care" to "Tvoje vlastní péče",
    "Nothing yet – add the first one." to "Zatím tu nic není – přidej první položku.",
    "Edit the list" to "Upravit seznam",
    "Caffeine" to "Kofein",
    "A double or a big mug" to "Dvojité espresso nebo velký hrnek",
    "No marks this day. That happens." to "Dnes tu nejsou žádné záznamy. To se stává.",
    "A blanket day – resting and getting well." to "Den pod dekou – odpočíváme a zotavujeme se.",
    "It was hard, but we held on well." to "Bylo to náročné, ale zvládli jsme to.",
    "A great day – we did it all!" to "Skvělý den – všechno jsme zvládli!",
    "A good day. Nearly all done." to "Dobrý den. Téměř vše je splněno.",
    "A bit little care… We'll catch up tomorrow." to "Dnes jsme o sebe pečovali trochu méně… Zítra to doženeme.",
    "The day's thread" to "Průběh dne",
    "Not a single mark." to "Ani jeden záznam.",
    "+ Add to this day" to "+ Přidat do tohoto dne",
    "Steady" to "Stabilní",
    "Walk 30 min" to "Procházka 30 min",
    "Not marked yet" to "Zatím nezaznamenáno",
    "Forgot to mark?" to "Zapomněl/a jsi záznam přidat?",
    "Tap to mark it now." to "Klepnutím ho zaznamenáš teď.",
    "Tap to add it to that day." to "Klepnutím ho přidáš k danému dni.",
    "Quilt" to "Přehled",
    "Detective" to "Detektiv",
    "Letter" to "Dopis",
    "Numbers" to "Čísla",
    "Sounds right" to "To sedí",
    "Strike out" to "Vyřadit",
    "In the file ✓" to "Uloženo ✓",
    "Report for the doctor (PDF)" to "Zpráva pro lékaře (PDF)",
    "Latest spells" to "Poslední epizody",
    "None – good." to "Žádné – to je dobře.",
    "What it was" to "Co se stalo",
    "When" to "Kdy",
    "still going" to "stále trvá",
    "End" to "Konec",
    "It eased now" to "Nyní se ulevilo",
    "Strength" to "Intenzita",
    "Where it hurt" to "Kde to bolelo",
    "What else" to "Co dalšího",
    "What you took" to "Co sis vzal/a",
    "Did it help?" to "Pomohlo to?",
    "Yes" to "Ano",
    "A little" to "Trochu",
    "No" to "Ne",
    "Note" to "Poznámka",
    "Anything else worth remembering" to "Ještě něco, co stojí za zapamatování",
    "Began" to "Začalo",
    "The last day" to "Poslední den",
    "No, still going" to "Ne, stále trvá",
    "Ended yesterday" to "Skončilo včera",
    "Ended today" to "Skončilo dnes",
    "This week" to "Tento týden",
    "This month" to "Tento měsíc",
    "How you felt" to "Jak ses cítil/a",
    "Not one bad spell" to "Ani jedna epizoda potíží",
    "Care" to "Péče",
    "Water goal" to "Cíl pití",
    "Meals" to "Jídla",
    "Scheduled medicine" to "Léky podle rozvrhu",
    "The month's jars" to "Sklenice za celý měsíc",
    "How full an average day was" to "Jak naplněný byl průměrný den",
    "Today on the line" to "Dnešní průběh",
    "The first letter comes on Sunday" to "První dopis přijde v neděli",
    "New letter" to "Nový dopis",
    "tap to open" to "klepnutím otevřeš",
    "Report for the doctor" to "Zpráva pro lékaře",
    "Summary" to "Souhrn",
    "No spells written down." to "Nejsou zaznamenány žádné epizody potíží.",
    "Spells" to "Epizody potíží",
    "Written down in the Caregotchi app. This is a diary, not a diagnosis." to "Zaznamenáno v aplikaci Tama. Jde o deník, nikoli diagnózu."
)
private val CS_NOUNS = mapOf(
    "pill" to listOf("tableta", "tablety", "tablet"),
    "day" to listOf("den", "dny", "dní"),
    "spell" to listOf("epizoda", "epizody", "epizod"),
    "meal" to listOf("jídlo", "jídla", "jídel"),
    "glass" to listOf("sklenice", "sklenice", "sklenic"),
    "leaf" to listOf("lístek", "lístky", "lístků"),
    "badge" to listOf("odznak", "odznaky", "odznaků"),
    "pet" to listOf("mazlíček", "mazlíčci", "mazlíčků"),
    "minute" to listOf("minuta", "minuty", "minut"),
    "hour" to listOf("hodina", "hodiny", "hodin"),
    "reading" to listOf("měření", "měření", "měření"),
    "attack" to listOf("záchvat", "záchvaty", "záchvatů"),
    "egg" to listOf("vajíčko", "vajíčka", "vajíček"),
    "quest" to listOf("úkol", "úkoly", "úkolů"),
    "week" to listOf("týden", "týdny", "týdnů"),
    "month" to listOf("měsíc", "měsíce", "měsíců"),
    "dose" to listOf("dávka", "dávky", "dávek")
)
private fun csPlural(n: Int, forms: List<String>): String {
    val a = kotlin.math.abs(n) % 100
    val b = a % 10
    val i = when { a in 11..14 -> 2; b == 1 -> 0; b in 2..4 -> 1; else -> 2 }
    return forms[i]
}
private fun czech(en: String): String {
    CZ[en]?.let { return it }
    Regex("""^(\\d+) gl\\.$""").matchEntire(en)?.let {
        val n = it.groupValues[1].toInt()
        return "$n " + csPlural(n, listOf("sklenice", "sklenice", "sklenic"))
    }
    Regex("""^Task done: (.*) · \\+(\\d+)$""").matchEntire(en)?.let {
        return "Úkol splněn: ${it.groupValues[1]} · +${it.groupValues[2]}"
    }
    Regex("""^Level (\\d+)!$""").matchEntire(en)?.let { return "Úroveň ${it.groupValues[1]}!" }
    Regex("""^(\\d+) days in a row · (\\d+) leaves$""").matchEntire(en)?.let {
        val days = it.groupValues[1].toInt(); val leaves = it.groupValues[2].toInt()
        return "$days ${csPlural(days, listOf("den", "dny", "dní"))} v řadě · $leaves ${csPlural(leaves, listOf("lístek", "lístky", "lístků"))}"
    }
    Regex("""^Time for «(.+)»\\. I'm waiting for my berry!$""").matchEntire(en)?.let {
        return "Je čas na „${it.groupValues[1]}“. Čekám na svou bobulku!"
    }
    Regex("""^The pressure is falling (.+) hPa\\. Keep a pill close\\.$""").matchEntire(en)?.let {
        return "Atmosférický tlak klesá o ${it.groupValues[1]} hPa. Měj své léky po ruce."
    }
    Regex("""^(\\d+) mg of caffeine today – that's plenty\\. Some water\\?$""").matchEntire(en)?.let {
        return "Dnes už máš ${it.groupValues[1]} mg kofeinu – to je dost. Nedáš si vodu?"
    }
    Regex("""^Awake (.+), asleep (.+)$""").matchEntire(en)?.let {
        return "Vzhůru ${it.groupValues[1]}, spánek ${it.groupValues[2]}"
    }
    return en
}

fun tr(ru: String, en: String) = if (Lang.cs) g(czech(en)) else if (Lang.ru) g(ru) else en

fun plural(n: Long, one: String, few: String, many: String): String {
    val a = abs(n) % 100; val b = a % 10
    return if (a in 11..14) many else when (b) { 1L -> one; 2L, 3L, 4L -> few; else -> many }
}

/** Halves of a pill as a number: «½», «1», «1½», «2». */
fun halves(h: Int): String = (if (h >= 2 || h == 0) "${h / 2}" else "") + (if (h % 2 == 1) "½" else "")

/** «½ таблетки», «1 таблетка», «2 таблетки» / «½ pill», «2 pills»; a day off is «перерыв». */
fun pills(h: Int): String = when {
    h <= 0 -> tr("перерыв", "a day off")
    h % 2 == 1 -> tr("${halves(h)} таблетки", "${halves(h)} pill" + if (h > 1) "s" else "")
    else -> count(h / 2, "таблетка", "таблетки", "таблеток", "pill", "pills")
}

/** What a dose of [m] on [day] is, for a reminder or a list: empty for the plain one pill every day. */
fun doseNote(m: app.caregotchi.data.Med, day: Long): String =
    if (m.pattern.isBlank() && m.perDose == 2) "" else pills(m.halvesOn(day))

/** The cycle of doses as «1 · 1 · ½». */
fun cycleText(m: app.caregotchi.data.Med): String = m.patternList().joinToString(" · ") { if (it == 0) tr("перерыв", "off") else halves(it) }

/** «3 тренировки» / «3 workouts». */
fun count(n: Int, ru1: String, ru2: String, ru5: String, en1: String, enN: String) =
    if (Lang.cs) "${fmt(n.toLong())} ${CS_NOUNS[en1]?.let { csPlural(n, it) } ?: (CZ[if (n == 1) en1 else enN] ?: if (n == 1) en1 else enN)}" else if (Lang.ru) "${fmt(n.toLong())} ${plural(n.toLong(), ru1, ru2, ru5)}" else "${fmt(n.toLong())} ${if (n == 1) en1 else enN}"

/** 12 345 with a thin space in Russian, 12,345 in English. */
fun fmt(n: Long): String {
    val s = abs(n).toString().reversed().chunked(3).joinToString(if (Lang.ru || Lang.cs) " " else ",").reversed()
    return if (n < 0) "−$s" else s
}
fun fmt(n: Int) = fmt(n.toLong())

/** One decimal at most, the decimal comma in Russian. */
fun fmt1(v: Double): String {
    val r = (v * 10).roundToLong()
    val s = if (r % 10 == 0L) fmt(r / 10) else fmt(r / 10) + (if (Lang.ru || Lang.cs) "," else ".") + abs(r % 10)
    return if (v < 0 && r / 10 == 0L && r != 0L) "−$s" else s
}
fun fmt2(v: Double): String { val r = (v * 100).roundToLong(); return if (r % 100 == 0L) fmt(r / 100) else String.format(if (Lang.cs) Locale.forLanguageTag("cs-CZ") else if (Lang.ru) Locale.forLanguageTag("ru") else Locale.UK, "%.2f", v).trimEnd('0') }

fun dur(sec: Int): String {
    val h = sec / 3600; val m = sec % 3600 / 60; val s = sec % 60
    return when {
        h > 0 -> tr("$h ч ${m} мин", "$h h ${m} min")
        m > 0 && s > 0 && m < 10 -> "$m:${s.toString().padStart(2, '0')}"
        m > 0 -> tr("$m мин", "$m min")
        else -> tr("$s с", "$s s")
    }
}
fun clock(sec: Int): String { val m = sec / 60; val s = sec % 60; return if (m >= 60) "${m / 60}:${(m % 60).toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}" else "$m:${s.toString().padStart(2, '0')}" }
fun hours(sec: Long): String = if (sec >= 3600 * 10) tr("${fmt(sec / 3600)} ч", "${fmt(sec / 3600)} h") else tr("${fmt1(sec / 3600.0)} ч", "${fmt1(sec / 3600.0)} h")

private val ruLoc = Locale.forLanguageTag("ru")
val loc: Locale get() = if (Lang.cs) Locale.forLanguageTag("cs-CZ") else if (Lang.ru) ruLoc else Locale.UK
val zone: ZoneId get() = ZoneId.systemDefault()
fun dayOf(ms: Long): Long = Instant.ofEpochMilli(ms).atZone(zone).toLocalDate().toEpochDay()
fun hourOf(ms: Long): Int = Instant.ofEpochMilli(ms).atZone(zone).hour
fun today(): Long = LocalDate.now().toEpochDay()
fun fmtDay(day: Long): String = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMMM", loc))
fun fmtDayShort(day: Long): String = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern(if (Lang.ru) "d MMM" else "d MMM", loc)).trimEnd('.')
fun fmtDayYear(day: Long): String {
    val d = LocalDate.ofEpochDay(day)
    return if (d.year == LocalDate.now().year) fmtDay(day) else d.format(DateTimeFormatter.ofPattern("d MMMM yyyy", loc))
}
fun weekday(day: Long): String = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("EEEE", loc))
fun relDay(day: Long): String = when (today() - day) { 0L -> tr("сегодня", "today"); 1L -> tr("вчера", "yesterday"); else -> fmtDayYear(day) }
fun monthName(m: Int, nominative: Boolean = true): String =
    if (Lang.cs) MONTHS_CS[m - 1] else if (Lang.ru) (if (nominative) MONTHS_RU else MONTHS_RU_GEN)[m - 1] else MONTHS_EN[m - 1]
fun monthShort(m: Int): String = if (Lang.cs) MONTHS_CS_SHORT[m - 1] else if (Lang.ru) MONTHS_RU_SHORT[m - 1] else MONTHS_EN[m - 1].take(3)
fun dayShort(i: Int): String = if (Lang.cs || Lang.ru) listOf("po", "út", "st", "čt", "pá", "so", "ne")[i] else listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")[i]

private val MONTHS_RU = listOf("январь", "февраль", "март", "апрель", "май", "июнь", "июль", "август", "сентябрь", "октябрь", "ноябрь", "декабрь")
private val MONTHS_RU_GEN = listOf("января", "февраля", "марта", "апреля", "мая", "июня", "июля", "августа", "сентября", "октября", "ноября", "декабря")
private val MONTHS_RU_SHORT = listOf("янв", "фев", "мар", "апр", "май", "июн", "июл", "авг", "сен", "окт", "ноя", "дек")
private val MONTHS_EN = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
private val MONTHS_CS = listOf("leden", "únor", "březen", "duben", "květen", "červen", "červenec", "srpen", "září", "říjen", "listopad", "prosinec")
private val MONTHS_CS_SHORT = listOf("led", "úno", "bře", "dub", "kvě", "čvn", "čvc", "srp", "zář", "říj", "lis", "pro")

/** Monday of the week [day] falls in. */
fun weekStart(day: Long): Long = day - LocalDate.ofEpochDay(day).dayOfWeek.value + 1

/** FNV-1a: stable hashes for colours and the order of things. */
fun hash(s: String): Int { var x = -0x7ee3623b; for (c in s) { x = x xor c.code; x *= 16777619 }; return x }

/** A small seeded random (mulberry32), so made-up things look the same every time. */
class Rand(seed: Int) {
    private var a = seed
    fun next(): Float { a += 0x6D2B79F5; var t = (a xor (a ushr 15)) * (1 or a); t = (t + ((t xor (t ushr 7)) * (61 or t))) xor t; return ((t xor (t ushr 14)).toLong() and 0xffffffffL).toFloat() / 4294967296f }
    fun range(a: Float, b: Float) = a + (b - a) * next()
    fun int(n: Int) = (next() * n).toInt().coerceAtMost(n - 1)
}

fun String.cap() = replaceFirstChar { it.uppercase() }
