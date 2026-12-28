package com.example.data.local

import com.example.util.AudioGuideLanguage

data class LocalizedTourText(
    val title: String,
    val script: String
)

data class HistoricTourStop(
    val id: String,
    val order: Int,
    val title: String,
    val sector: String,
    val lat: Double,
    val lng: Double,
    val durationLabel: String,
    val photoKey: String,
    val audioScript: String,
    val translations: Map<String, LocalizedTourText> = emptyMap()
) {
    fun titleFor(language: AudioGuideLanguage): String =
        if (language == AudioGuideLanguage.ES) title
        else translations[language.code]?.title
            ?: AllLanguagesTourScripts.localizedIntro(title, sector, audioScript, language).title

    fun scriptFor(language: AudioGuideLanguage): String =
        if (language == AudioGuideLanguage.ES) audioScript
        else translations[language.code]?.script
            ?: AllLanguagesTourScripts.localizedIntro(title, sector, audioScript, language).script
}

data class MochimaCheckSpot(
    val id: String,
    val name: String,
    val zone: String,
    val photoKey: String,
    val lat: Double,
    val lng: Double,
    val highlight: String = ""
)

data class FunFactItem(
    val id: String,
    val scope: String, // CUMANA, VENEZUELA
    val title: String,
    val detail: String,
    val tag: String
)

data class TravelTipItem(
    val id: String,
    val category: String, // TRANSPORTE, PLAYAS, GASTRONOMIA, DINERO, CULTURA
    val title: String,
    val tip: String
)

data class TransitMapLine(
    val id: String,
    val name: String,
    val routeType: String, // BUSETA, MOTOTAXI, FERRY, PENERO
    val baseFareBs: Double,
    val scheduleText: String,
    val waypoints: List<Pair<Double, Double>>
)

data class AnchorStation(
    val id: String,
    val name: String,
    val stationType: String, // GASOLINA, FARMACIA
    val sector: String,
    val lat: Double,
    val lng: Double
)

object CumanaTourData {
    val HISTORIC_STOPS = listOf(
        HistoricTourStop(
            id = "tour_castillo",
            order = 1,
            title = "Castillo San Antonio de la Eminencia",
            sector = "Santa Inés",
            lat = 10.46207,
            lng = -64.17135,
            durationLabel = "4 min",
            photoKey = "hero",
            audioScript = "Construido en el siglo diecisiete en la cima del cerro Pan de Azúcar, el Castillo San Antonio de la Eminencia resguardó a Cumaná de ataques piratas y corsarios. Su planta en forma de estrella de cuatro puntas ofrece una vista panorámica del Golfo de Cariaco y de toda la ciudad primogénita del continente.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "San Antonio de la Eminencia Castle",
                    "Built in the seventeenth century atop Pan de Azúcar hill, San Antonio de la Eminencia Castle defended Cumaná from pirates and corsairs. Its four-pointed star layout offers sweeping panoramic views over the Gulf of Cariaco and the oldest European city on the American mainland."
                ),
                "pt" to LocalizedTourText(
                    "Castelo San Antonio de la Eminencia",
                    "Construído no século dezessete no alto do morro Pan de Azúcar, o Castelo San Antonio de la Eminencia protegeu Cumaná contra ataques de piratas. Sua planta em formato de estrela de quatro pontas oferece vista panorâmica do Golfo de Cariaco e de toda a cidade primogênita do continente."
                ),
                "ru" to LocalizedTourText(
                    "Крепость Сан-Антонио-де-ла-Эминенсия",
                    "Построенная в семнадцатом веке на вершине холма Пан-де-Асукар, крепость Сан-Антонио-де-ла-Эминенсия защищала Куману от нападений пиратов. Её форма четырёхконечной звезды открывает панорамный вид на залив Кариако и старейший город материковой Америки."
                ),
                "zh" to LocalizedTourText(
                    "圣安东尼奥·德·拉·埃米嫩西亚城堡",
                    "这座十七世纪建造在糖面包山顶的城堡，曾守护库马纳抵御海盗侵袭。其四角星形堡垒结构可俯瞰卡里亚科湾与美洲大陆最古老城市的全景。"
                ),
                "ar" to LocalizedTourText(
                    "قلعة سان أنطونيو دي لا إمينينسيا",
                    "شُيّدت هذه القلعة في القرن السابع عشر على قمة تلة بان دي أزوكار لحماية مدينة كومانا من القراصنة. ويمنح تصميمها النجمي الرباعي إطلالة بانورامية رائعة على خليج كارياكو وأقدم مدينة في البر الأمريكي."
                ),
                "fr" to LocalizedTourText(
                    "Château San Antonio de la Eminencia",
                    "Construit au dix-septième siècle au sommet de la colline Pan de Azúcar, le château San Antonio protégea Cumaná des pirates. Son plan en étoile à quatre branches offre une vue panoramique sur le golfe de Cariaco et la première ville fondée sur le continent américain."
                ),
                "it" to LocalizedTourText(
                    "Castello San Antonio de la Eminencia",
                    "Costruito nel diciassettesimo secolo sulla cima del colle Pan de Azúcar, il castello difese Cumaná dai pirati. La sua pianta a stella a quattro punte regala una vista panoramica sul Golfo di Cariaco e sulla città primogenita del continente americano."
                )
            )
        ),
        HistoricTourStop(
            id = "tour_santa_ines",
            order = 2,
            title = "Basílica de Santa Inés",
            sector = "Santa Inés",
            lat = 10.46140,
            lng = -64.17413,
            durationLabel = "3 min",
            photoKey = "historic",
            audioScript = "A pocos pasos de las calles coloniales se alza la Basílica Menor de Santa Inés, patrona de Cumaná. Reconstruida tras los terremotos históricos de la ciudad, su campanario y fachada azul con blanco son punto de encuentro cada veintiuno de enero en las fiestas patronales.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "Basilica of Santa Inés",
                    "Just steps from colonial cobblestone streets rises the Minor Basilica of Santa Inés, patron saint of Cumaná. Rebuilt after historic earthquakes, its blue-and-white bell tower gathers thousands every January twenty-first."
                ),
                "pt" to LocalizedTourText(
                    "Basílica de Santa Inês",
                    "A poucos passos das ruas coloniais ergue-se a Basílica Menor de Santa Inês, padroeira de Cumaná. Reconstruída após terremotos históricos, sua torre azul e branca é ponto de encontro todo dia vinte e um de janeiro."
                ),
                "ru" to LocalizedTourText(
                    "Базилика Санта-Инес",
                    "В нескольких шагах от колониальных улочек возвышается Малая базилика Святой Инессы, покровительницы Куманы. Восстановленная после исторических землетрясений, её бело-голубая колокольня собирает жителей каждое двадцать первое января."
                ),
                "zh" to LocalizedTourText(
                    "圣伊内斯大教堂",
                    "从殖民风情老街步行几步即可抵达库马纳守护神圣伊内斯小圣殿。它在历史地震后重建，蓝白相间的钟楼每年一月二十一日都会迎来盛大的守护神庆典。"
                ),
                "ar" to LocalizedTourText(
                    "كنيسة سانتا إينيس",
                    "على بُعد خطوات من الشوارع الاستعمارية ترتفع كنيسة سانتا إينيس شفيعة كومانا. أعيد بناؤها بعد الزلازل التاريخية، ويجتمع الأهالي عند برجها الأزرق والأبيض في الحادي والعشرين من يناير كل عام."
                ),
                "fr" to LocalizedTourText(
                    "Basilique de Santa Inés",
                    "À quelques pas des rues coloniales s'élève la basilique mineure de Santa Inés, patronne de Cumaná. Reconstruite après les séismes historiques, son clocher bleu et blanc rassemble la ville chaque vingt-et-un janvier."
                ),
                "it" to LocalizedTourText(
                    "Basilica di Santa Inés",
                    "A pochi passi dalle vie coloniali sorge la Basilica Minore di Santa Inés, patrona di Cumaná. Ricostruita dopo gli storici terremoti, il suo campanile bianco e blu riunisce la città ogni ventuno gennaio."
                )
            )
        ),
        HistoricTourStop(
            id = "tour_casco",
            order = 3,
            title = "Plaza Bolívar y Casco Histórico",
            sector = "Centro",
            lat = 10.46369,
            lng = -64.17330,
            durationLabel = "3 min",
            photoKey = "historic",
            audioScript = "Las casas de colores vivos, portones de madera y techos de tejas del casco histórico conservan la memoria de la ciudad fundada originalmente en mil quinientos quince. Caminar hacia la Plaza Bolívar y la Gobernación revela la historia viva de Sucre.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "Plaza Bolívar and Historic Quarter",
                    "Brightly painted facades, carved wooden doors, and clay-tile roofs in the historic quarter preserve the memory of the city originally founded in fifteen fifteen. Strolling toward Plaza Bolívar and the Governor's Palace reveals the living heritage of Sucre."
                ),
                "pt" to LocalizedTourText(
                    "Praça Bolívar e Centro Histórico",
                    "As casas coloridas, portões de madeira e telhados de barro do centro histórico guardam a memória da cidade fundada em mil quinhentos e quinze. Caminhar até a Praça Bolívar revela a história viva de Sucre."
                ),
                "ru" to LocalizedTourText(
                    "Площадь Боливара и исторический центр",
                    "Яркие дома, деревянные ворота и черепичные крыши исторического квартала хранят память о городе, основанном в тысяча пятьсот пятнадцатом году. Прогулка к площади Боливара раскрывает живую историю штата Сукре."
                ),
                "zh" to LocalizedTourText(
                    "玻利瓦尔广场与历史老城",
                    "老城区色彩明艳的房屋、木制大门与红瓦屋顶，保存着始建于一五一五年城市的记忆。漫步至玻利瓦尔广场和州政府，可感受苏克雷活生生的历史。"
                ),
                "ar" to LocalizedTourText(
                    "ساحة بوليفار والحي التاريخي",
                    "تحفظ المنازل الملونة والأبواب الخشبية والأسقف القرميدية في الحي التاريخي ذاكرة المدينة التي تأسست عام ألف وخمسمائة وخمسة عشر، وتكشف الساحة عن التراث الحي لولاية سوكري."
                ),
                "fr" to LocalizedTourText(
                    "Place Bolívar et Centre Historique",
                    "Les façades colorées, les portes en bois et les toits de tuiles du centre historique préservent la mémoire de la ville fondée en quinze cent quinze. La promenade vers la Place Bolívar révèle le patrimoine vivant de Sucre."
                ),
                "it" to LocalizedTourText(
                    "Piazza Bolívar e Centro Storico",
                    "Le case colorate, i portoni in legno e i tetti in tegole del centro storico custodiscono la memoria della città fondata nel millecinquecentoquindici, conducendo fino alla Piazza Bolívar e al palazzo del governo."
                )
            )
        ),
        HistoricTourStop(
            id = "tour_andres_eloy",
            order = 4,
            title = "Casa Natal de Andrés Eloy Blanco",
            sector = "Centro",
            lat = 10.46385,
            lng = -64.17374,
            durationLabel = "3 min",
            photoKey = "museo",
            audioScript = "En esta casona nació en mil ochocientos noventa y siete el gran poeta del pueblo venezolano, Andrés Eloy Blanco. Sus corredores coloniales y patios recuerdan la tradición literaria, educativa y cívica que dio fama a Cumaná.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "Birthplace of Poet Andrés Eloy Blanco",
                    "In this colonial mansion in eighteen ninety-seven was born Venezuela's beloved people's poet, Andrés Eloy Blanco. Its shaded corridors and sunlit courtyards celebrate Cumaná's rich literary and civic tradition."
                ),
                "pt" to LocalizedTourText(
                    "Casa Natal de Andrés Eloy Blanco",
                    "Neste casarão nasceu em mil oitocentos e noventa e sete o grande poeta do povo venezuelano, Andrés Eloy Blanco. Seus corredores e pátios celebram a tradição literária de Cumaná."
                ),
                "ru" to LocalizedTourText(
                    "Дом-музей поэта Андреса Элоя Бланко",
                    "В этом особняке в тысяча восемьсот девяносто седьмом году родился великий народный поэт Венесуэлы Андрес Элой Бланко. Его колониальные дворики хранят литературную славу Куманы."
                ),
                "zh" to LocalizedTourText(
                    "安德烈斯·埃洛伊·布兰科故居",
                    "委内瑞拉人民伟大诗人安德烈斯·埃洛伊·布兰科于一八九七年诞生在这座殖民宅邸中。其回廊与庭院见证了库马纳深厚的文学与人文传统。"
                ),
                "ar" to LocalizedTourText(
                    "بيت ميلاد الشاعر أندريس إلوي بلانكو",
                    "وُلد في هذا القصر الاستعماري عام ألف وثمانمائة وسبعة وتسعين شاعر الشعب الفنزويلي الكبير أندريس إلوي بلانكو، وتروي أفنيته تاريخ كومانا الأدبي والثقافي العريق."
                ),
                "fr" to LocalizedTourText(
                    "Maison Natale d'Andrés Eloy Blanco",
                    "Dans cette demeure naquit en dix-huit cent quatre-vingt-dix-sept le grand poète vénézuélien Andrés Eloy Blanco. Ses galeries et patios rappellent la tradition littéraire de Cumaná."
                ),
                "it" to LocalizedTourText(
                    "Casa Natale di Andrés Eloy Blanco",
                    "In questa dimora nacque nel milleottocentonovantasette il grande poeta venezuelano Andrés Eloy Blanco. I suoi portici e cortili celebrano la tradizione letteraria di Cumaná."
                )
            )
        ),
        HistoricTourStop(
            id = "tour_plaza_bolivar",
            order = 5,
            title = "Catedral Metropolitana y Teatro LMR",
            sector = "Centro",
            lat = 10.46472,
            lng = -64.17425,
            durationLabel = "2 min",
            photoKey = "catedral",
            audioScript = "Frente al eje cultural se encuentran la Catedral Metropolitana Sagrado Corazón de Jesús y el Teatro Luis Mariano Rivera, íconos de la fe, la música oriental y las artes escénicas en la Primogénita del Continente.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "Metropolitan Cathedral & Luis Mariano Rivera Theater",
                    "Along Cumaná's cultural axis stand the Metropolitan Cathedral of the Sacred Heart and the Luis Mariano Rivera Theater, landmarks of faith, eastern Venezuelan music, and performing arts."
                ),
                "pt" to LocalizedTourText(
                    "Catedral Metropolitana e Teatro LMR",
                    "No eixo cultural erguem-se a Catedral Metropolitana Sagrado Coração de Jesus e o Teatro Luis Mariano Rivera, ícones da fé e das artes cênicas de Cumaná."
                ),
                "ru" to LocalizedTourText(
                    "Кафедральный собор и театр Луиса Мариано Риверы",
                    "На культурной оси города расположены Кафедральный собор и театр имени Луиса Мариано Риверы — символы веры, восточной музыки и сценического искусства Куманы."
                ),
                "zh" to LocalizedTourText(
                    "大都会主教堂与路易斯·马里亚诺·里韦拉剧院",
                    "沿着文化中轴线矗立着耶稣圣心大都会主教堂与路易斯·马里亚诺·里韦拉剧院，它们是这座美洲古城信仰与舞台艺术的象征。"
                ),
                "ar" to LocalizedTourText(
                    "الكاتدرائية الكبرى ومسرح لويس ماريانو ريفيرا",
                    "على المحور الثقافي تقع الكاتدرائية الكبرى ومسرح لويس ماريانو ريفيرا، وهما من أبرز معالم الإيمان والموسيقى الشرقية والفنون المسرحية في كومانا."
                ),
                "fr" to LocalizedTourText(
                    "Cathédrale Métropolitaine et Théâtre LMR",
                    "Sur l'axe culturel se dressent la Cathédrale Métropolitaine et le Théâtre Luis Mariano Rivera, symboles de foi, de musique orientale et des arts de la scène."
                ),
                "it" to LocalizedTourText(
                    "Cattedrale Metropolitana e Teatro LMR",
                    "Lungo l'asse culturale sorgono la Cattedrale Metropolitana e il Teatro Luis Mariano Rivera, simboli di fede, musica orientale e spettacolo a Cumaná."
                )
            )
        ),
        HistoricTourStop(
            id = "tour_manzanares",
            order = 6,
            title = "Parque Ayacucho, Museo Sucre y Río Manzanares",
            sector = "Centro",
            lat = 10.46577,
            lng = -64.17647,
            durationLabel = "3 min",
            photoKey = "manzanares",
            audioScript = "El arbolado Parque Ayacucho y el Museo Gran Mariscal de Ayacucho rinden homenaje a Antonio José de Sucre junto al río Manzanares. Al atardecer, la brisa del golfo tiñe sus puentes de coral y dorado.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "Ayacucho Park, Sucre Museum & Manzanares River",
                    "Leafy Ayacucho Park and the Grand Marshal Museum honor Cumaná-born hero Antonio José de Sucre beside the Manzanares River. At sunset, breezes from the gulf paint the bridges in coral and gold."
                ),
                "pt" to LocalizedTourText(
                    "Parque Ayacucho, Museu Sucre e Rio Manzanares",
                    "O arborizado Parque Ayacucho e o Museu do Marechal homenageiam Antonio José de Sucre às margens do rio Manzanares, tingido de dourado ao entardecer."
                ),
                "ru" to LocalizedTourText(
                    "Парк Аякучо, музей Сукре и река Мансанарес",
                    "Тенистый парк Аякучо и музей Великого Маршала посвящены герою Антонио Хосе де Сукре на берегу реки Мансанарес, особенно живописной на закате."
                ),
                "zh" to LocalizedTourText(
                    "阿亚库乔公园、苏克雷博物馆与曼萨纳雷斯河",
                    "绿树成荫的阿亚库乔公园与大元帅博物馆矗立在曼萨纳雷斯河畔，致敬在库马纳诞生的民族英雄苏克雷。黄昏时分，海风与落日将河桥染成珊瑚金色。"
                ),
                "ar" to LocalizedTourText(
                    "حديقة أياكوتشو ومتحف سوكري ونهر مانثاناريس",
                    "تُخلّد حديقة أياكوتشو ومتحفها ذكرى البطل أنطونيو خوسيه دي سوكري على ضفاف نهر مانثاناريس، حيث تعكس الجسور ألوان الغروب الذهبية."
                ),
                "fr" to LocalizedTourText(
                    "Parc Ayacucho, Musée Sucre et Rivière Manzanares",
                    "Le verdoyant Parc Ayacucho et le Musée du Grand Maréchal rendent hommage à Antonio José de Sucre au bord de la rivière Manzanares, baignée de reflets corail au crépuscule."
                ),
                "it" to LocalizedTourText(
                    "Parco Ayacucho, Museo Sucre e Fiume Manzanares",
                    "Il verde Parco Ayacucho e il Museo del Maresciallo rendono omaggio ad Antonio José de Sucre lungo il fiume Manzanares, illuminato al tramonto dalla brezza del golfo."
                )
            )
        ),
        HistoricTourStop(
            id = "tour_san_luis",
            order = 7,
            title = "Playa San Luis y Laguna de los Patos",
            sector = "San Luis",
            lat = 10.42440,
            lng = -64.21400,
            durationLabel = "3 min",
            photoKey = "beach",
            audioScript = "A lo largo de la avenida costanera se extiende Playa San Luis, famosa por sus atardeceres inolvidables, toldos y empanadas de cazón. Muy cerca, la Laguna de los Patos es refugio natural de garzas y aves migratorias.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "San Luis Beach & Laguna de los Patos",
                    "Stretching along the coastal avenue, San Luis Beach is famous for unforgettable sunsets, seaside kiosks, and fresh shark empanadas. Nearby, Laguna de los Patos shelters herons and coastal birdlife."
                ),
                "pt" to LocalizedTourText(
                    "Praia San Luis e Lagoa dos Patos",
                    "Ao longo da orla estende-se a Praia San Luis, famosa pelos pores do sol e culinária marinha, próxima à reserva ecológica Laguna de los Patos."
                ),
                "ru" to LocalizedTourText(
                    "Пляж Сан-Луис и Лагуна-де-лос-Патос",
                    "Вдоль побережья протянулся пляж Сан-Луис, знаменитый закатами и свежей кухней, а рядом в лагуне обитают цапли и перелётные птицы."
                ),
                "zh" to LocalizedTourText(
                    "圣路易斯海滩与鸭子泻湖",
                    "沿着滨海大道延伸的圣路易斯海滩以难忘的日落和现炸海鲜小吃闻名，附近的鸭子泻湖则是白鹭与候鸟的天然栖息地。"
                ),
                "ar" to LocalizedTourText(
                    "شاطئ سان لويس وبحيرة لوس باتوس",
                    "يمتد شاطئ سان لويس على الواجهة البحرية ويشتهر بغروب الشمس الساحر والمأكولات البحرية الطازجة، وبالقرب منه محمية بحيرة لوس باتوس للطيور."
                ),
                "fr" to LocalizedTourText(
                    "Plage San Luis et Lagune des Canards",
                    "Le long de la côte s'étend la plage San Luis, réputée pour ses couchers de soleil et sa cuisine marine, tout près de la lagune refuge des hérons."
                ),
                "it" to LocalizedTourText(
                    "Spiaggia San Luis e Laguna de los Patos",
                    "Lungo la costa si estende la spiaggia di San Luis, celebre per i tramonti sul golfo, vicino all'oasi naturale della Laguna de los Patos."
                )
            )
        ),
        HistoricTourStop(
            id = "tour_araya_mochima",
            order = 8,
            title = "Ruta Marítima: Castillo de Araya y Parque Mochima",
            sector = "Golfo / Mochima",
            lat = 10.57610,
            lng = -64.25820,
            durationLabel = "4 min",
            photoKey = "araya",
            audioScript = "Desde Puerto Sucre zarpan lanchas hacia la Península de Araya, donde se alzan el imponente Castillo Santiago de Arroyo de mil seiscientos veintidós y sus salinas rosadas. Al oeste espera el Parque Nacional Mochima con aguas turquesa y delfines.",
            translations = mapOf(
                "en" to LocalizedTourText(
                    "Maritime Route: Araya Fortress & Mochima Park",
                    "Boats cross from Puerto Sucre to the Araya Peninsula, home to the dramatic sixteen twenty-two Santiago de Arroyo stone fortress and shimmering salt flats. To the west lies Mochima National Park with turquoise bays and dolphins."
                ),
                "pt" to LocalizedTourText(
                    "Rota Marítima: Castelo de Araya e Mochima",
                    "Barcos partem de Puerto Sucre até a Península de Araya, com seu imponente castelo de pedra e salinas brilhantes. A oeste, o Parque Nacional Mochima encanta com baías turquesa."
                ),
                "ru" to LocalizedTourText(
                    "Морской маршрут: крепость Арая и парк Мочима",
                    "От порта Сукре катера идут на полуостров Арая к каменной крепости XVII века и розовым соляным озёрам, а на западе ждёт национальный парк Мочима с бирюзовыми бухтами и дельфинами."
                ),
                "zh" to LocalizedTourText(
                    "海上航线：阿拉亚古堡与莫奇马国家公园",
                    "从苏克雷港乘船可前往阿拉亚半岛，参观建于一六二二年的海防石堡与盐田奇观；向西则是拥有碧蓝海湾与海豚的莫奇马国家公园。"
                ),
                "ar" to LocalizedTourText(
                    "المسار البحري: قلعة أرايا ومنتزه موتشيما",
                    "تنطلق القوارب من ميناء سوكري نحو شبه جزيرة أرايا حيث القلعة الحجرية والملاحات الشهيرة، وغرباً يمتد منتزه موتشيما الوطني بمياهه الفيروزية والدلافين."
                ),
                "fr" to LocalizedTourText(
                    "Route Maritime : Forteresse d'Araya et Parc Mochima",
                    "Des bateaux relient Puerto Sucre à la péninsule d'Araya, célèbre pour sa forteresse du dix-septième siècle et ses marais salants. À l'ouest s'étend le parc national Mochima."
                ),
                "it" to LocalizedTourText(
                    "Rotta Marittima: Castello di Araya e Parco Mochima",
                    "Da Puerto Sucre partono le barche per la penisola di Araya con la fortezza seicentesca e le saline, mentre a ovest il Parco Nazionale Mochima offre acque turchesi e delfini."
                )
            )
        )
    )

    val MOCHIMA_CHECKLIST = listOf(
        MochimaCheckSpot("check_san_luis", "Playa San Luis", "Cumaná · Urbano", "beach", 10.4244, -64.2140, "Atardeceres y pescado frito"),
        MochimaCheckSpot("check_bordones", "Playa Los Bordones", "Cumaná Oeste", "beach", 10.4184, -64.2185, "Bahía serena frente a hoteles"),
        MochimaCheckSpot("check_embarcadero", "Embarcadero de Mochima", "Mochima", "embarcadero", 10.3547, -64.3532, "Salida de peñeros y snorkel"),
        MochimaCheckSpot("check_blanca", "Playa Blanca", "Parque Mochima", "blanca", 10.3620, -64.3748, "Arena coralina blanca y aguas claras"),
        MochimaCheckSpot("check_piscina", "La Piscina (Isla Caracas)", "Parque Mochima", "piscina", 10.3694, -64.3652, "Aguas poco profundas ideales para snorkel"),
        MochimaCheckSpot("check_colorada", "Playa Colorada", "Parque Mochima", "colorada", 10.2856, -64.4423, "Famosa arena dorada rojiza"),
        MochimaCheckSpot("check_arapito", "Playa Arapito", "Parque Mochima", "arapito", 10.2750, -64.4628, "Ensenada familiar rodeada de palmas")
    )

    val VENEZUELA_CUMANA_FUN_FACTS = listOf(
        FunFactItem(
            id = "ff_primogenita",
            scope = "CUMANA",
            title = "Primera ciudad en tierra firme de América (1515)",
            detail = "Cumaná fue fundada el 27 de noviembre de 1515 por frailes franciscanos, convirtiéndose en el primer asentamiento europeo permanente del continente americano. De allí su título orgulloso de «La Primogénita del Continente».",
            tag = "Historia · 1515"
        ),
        FunFactItem(
            id = "ff_sucre",
            scope = "CUMANA",
            title = "Cuna del Gran Mariscal de Ayacucho",
            detail = "Antonio José de Sucre nació en Cumaná el 3 de febrero de 1795. Es recordado como uno de los estrategas más jóvenes, brillantes e íntegros de la independencia hispanoamericana.",
            tag = "Próceres"
        ),
        FunFactItem(
            id = "ff_humboldt",
            scope = "CUMANA",
            title = "El asombro de Alexander von Humboldt en 1799",
            detail = "El primer lugar de Sudamérica donde desembarcó el científico Alexander von Humboldt fue Cumaná en julio de 1799. Aquí observó la famosa lluvia de meteoros Leónidas e investigó las aguas del río Manzanares y el Golfo de Cariaco.",
            tag = "Ciencia"
        ),
        FunFactItem(
            id = "ff_poetas",
            scope = "CUMANA",
            title = "Tierra de grandes poetas venezolanos",
            detail = "En el casco histórico nacieron tanto Andrés Eloy Blanco (autor de «Píntame angelitos negros») como José Antonio Ramos Sucre, precursor de la poesía moderna en lengua española.",
            tag = "Literatura"
        ),
        FunFactItem(
            id = "ff_estrella",
            scope = "CUMANA",
            title = "Un castillo en forma de estrella de cuatro puntas",
            detail = "El Castillo San Antonio de la Eminencia fue diseñado en 1659 como fortaleza abaluartada en estrella para que los defensores pudieran disparar desde cualquier ángulo sin dejar puntos ciegos frente a los piratas del Caribe.",
            tag = "Arquitectura"
        ),
        FunFactItem(
            id = "ff_salto_angel",
            scope = "VENEZUELA",
            title = "La cascada más alta del planeta (979 metros)",
            detail = "En el Parque Nacional Canaima, al sur de Venezuela, cae el Salto Ángel (Kerepakupai Vená) desde la cima del Auyán-tepui: casi un kilómetro de caída libre que pulveriza el agua en neblina antes de tocar el suelo.",
            tag = "Récord Mundial"
        ),
        FunFactItem(
            id = "ff_catatumbo",
            scope = "VENEZUELA",
            title = "Capital mundial de los relámpagos",
            detail = "Sobre la desembocadura del río Catatumbo en el Lago de Maracaibo ocurre el fenómeno atmosférico con mayor densidad de descargas eléctricas por km² del mundo, visible hasta a 400 km de distancia.",
            tag = "Naturaleza"
        ),
        FunFactItem(
            id = "ff_cacao",
            scope = "CUMANA",
            title = "El estado Sucre produce uno de los mejores cacaos del mundo",
            detail = "Las haciendas cacaoteras de Paria, Río Caribe y el eje Sucrense cultivan granos criollos y trinitarios aromáticos premiados en Europa y Asia como materia prima para chocolates de origen único.",
            tag = "Gastronomía"
        ),
        FunFactItem(
            id = "ff_araya_sal",
            scope = "CUMANA",
            title = "Las Salinas de Araya: 500 años de sal y piedra",
            detail = "Las enormes salinas frente a Cumaná fueron tan codiciadas por flotas europeas en el siglo XVII que la Corona levantó en 1622 el Castillo Santiago de Arroyo, la mayor fortaleza colonial del oriente venezolano.",
            tag = "Golfo de Cariaco"
        ),
        FunFactItem(
            id = "ff_medanos_nieve",
            scope = "VENEZUELA",
            title = "Venezuela reúne glaciares, médanos, selva y Caribe en un mismo país",
            detail = "Desde los picos andinos de Mérida hasta los Médanos de Coro, el delta del Orinoco, la Gran Sabana con los tepuyes más antiguos de la Tierra y las islas coralinas de Mochima y Los Roques.",
            tag = "Geografía"
        ),
        FunFactItem(
            id = "ff_galeron",
            scope = "CUMANA",
            title = "Música oriental: galerón, joropo y fulía",
            detail = "El oriente venezolano tiene identidad musical propia con mandolina, bandola oriental y cuatro, destacando figuras cumanesas universales como Luis Mariano Rivera y María Rodríguez «La Sirena de Cumaná».",
            tag = "Cultura Viva"
        ),
        FunFactItem(
            id = "ff_teleferico",
            scope = "VENEZUELA",
            title = "El teleférico más alto y largo del mundo",
            detail = "El Sistema Teleférico Mukumbarí en Mérida asciende hasta Pico Espejo a 4.765 metros sobre el nivel del mar, conectando cuatro estaciones climáticas en un solo recorrido.",
            tag = "Récord Mundial"
        )
    )

    val VENEZUELA_TRAVEL_TIPS = listOf(
        TravelTipItem(
            id = "tip_horario_sol",
            category = "CLIMA",
            title = "Aprovecha las mañanas y atardeceres",
            tip = "En Cumaná el sol es intenso entre 11:00 a. m. y 3:30 p. m. Sube al Castillo San Antonio o camina el Casco Histórico entre 8:00 y 10:30 a. m., o después de las 4:30 p. m. para disfrutar brisa marina y luz dorada."
        ),
        TravelTipItem(
            id = "tip_mochima_temprano",
            category = "PLAYAS",
            title = "Madruga para Mochima y acuerda el retorno",
            tip = "Los peñeros en el Embarcadero de Mochima salen más fluido entre 7:30 y 10:00 a. m. Acuerda con el lanchero la hora de regreso (usualmente 3:30–4:30 p. m.) y guarda tus equipos en bolsa impermeable."
        ),
        TravelTipItem(
            id = "tip_araya",
            category = "PLAYAS",
            title = "Cruce rápido a Araya en tapaito desde Puerto Sucre",
            tip = "Desde Puerto Sucre salen lanchas tipo 'tapaito' hacia Araya en ~25–30 minutos. Ideal ir temprano para ver el Castillo Santiago de Arroyo y las salinas blancas antes del mediodía."
        ),
        TravelTipItem(
            id = "tip_pagos",
            category = "DINERO",
            title = "Pagos: Pago Móvil, divisas y tasa BCV",
            tip = "Casi todos los comercios y kioskos en Cumaná aceptan Pago Móvil, tarjeta de débito y dólares en efectivo. Lleva billetes de baja denominación ($1, $5, $10) sin roturas ni sellos y consulta el conversor BCV en la app."
        ),
        TravelTipItem(
            id = "tip_gastronomia_cazon",
            category = "GASTRONOMIA",
            title = "Desayuno obligatorio: empanada de cazón con guasacaca",
            tip = "No te vayas de Sucre sin probar empanadas recién hechas de cazón desmechado, pabellón oriental (con cazón en vez de carne), chucho frito con tostones y sancocho de pescado."
        ),
        TravelTipItem(
            id = "tip_dulceria",
            category = "GASTRONOMIA",
            title = "Dulcería criolla cumanesa",
            tip = "En el casco histórico y alrededores de Santa Inés busca gofio cumanés (harina de maíz tostado con papelón y especias), turrón de coco, majarete, conservas de coco y chicha de arroz."
        ),
        TravelTipItem(
            id = "tip_agua_protector",
            category = "SALUD",
            title = "Hidratación y bloqueador biodegradable",
            tip = "Lleva siempre agua fría y gorra. En Mochima y sus arrecifes usa protector solar amigable con el coral y calzado acuático por si caminas sobre conchas o piedras."
        ),
        TravelTipItem(
            id = "tip_transporte",
            category = "TRANSPORTE",
            title = "Cómo moverte por Cumaná",
            tip = "Las busetas de la Línea 1 (San Luis–Centro) conectan la playa con la Av. Perimetral y Plaza Bolívar. Consulta en el mapa de Primogénita las rutas L1–L5, mototaxis y horarios de ferrys."
        ),
        TravelTipItem(
            id = "tip_offline",
            category = "CONSEJOS",
            title = "Usa las fichas y SOS offline",
            tip = "Si visitas calas remotas de Mochima o la carretera hacia Cariaco/Araya con poca señal, las fichas turísticas, números de emergencia VEN-911 y audioguía en texto de Primogénita siguen disponibles sin internet."
        ),
        TravelTipItem(
            id = "tip_respect",
            category = "CULTURA",
            title = "Hospitalidad oriental y respeto patrimonial",
            tip = "El cumanés es muy cercano y amable; saluda con un «Buenos días» o «Buenas tardes». En basílicas e iglesias coloniales entra con vestimenta respetuosa y sin arena húmeda."
        )
    )

    val TRANSIT_LINES = listOf(
        TransitMapLine(
            id = "bus_san_luis",
            name = "Buseta San Luis ↔ Centro",
            routeType = "BUSETA",
            baseFareBs = 25.0,
            scheduleText = "5:30 a. m. – 8:00 p. m.",
            waypoints = listOf(
                10.4244 to -64.2140,
                10.4435 to -64.1980,
                10.4631 to -64.1840,
                10.46369 to -64.17330
            )
        ),
        TransitMapLine(
            id = "bus_brasil_centro",
            name = "Buseta Brasil ↔ Perimetral",
            routeType = "BUSETA",
            baseFareBs = 25.0,
            scheduleText = "5:45 a. m. – 7:30 p. m.",
            waypoints = listOf(
                10.4435 to -64.1650,
                10.4578 to -64.1720,
                10.46369 to -64.17330,
                10.47206 to -64.18548
            )
        ),
        TransitMapLine(
            id = "moto_parada_ayacucho",
            name = "Base Mototaxis Parque Ayacucho",
            routeType = "MOTOTAXI",
            baseFareBs = 60.0,
            scheduleText = "6:00 a. m. – 9:00 p. m.",
            waypoints = listOf(
                10.46577 to -64.17647,
                10.46967 to -64.18443
            )
        ),
        TransitMapLine(
            id = "penero_mochima",
            name = "Peñeros Pueblo de Mochima ↔ La Piscina / Playa Blanca",
            routeType = "PENERO",
            baseFareBs = 220.0,
            scheduleText = "7:30 a. m. – 4:30 p. m.",
            waypoints = listOf(
                10.3547 to -64.3532,
                10.3620 to -64.3748,
                10.3694 to -64.3652
            )
        ),
        TransitMapLine(
            id = "tapaito_araya",
            name = "Tapaito Puerto Sucre ↔ Araya",
            routeType = "PENERO",
            baseFareBs = 180.0,
            scheduleText = "6:00 a. m. – 5:00 p. m.",
            waypoints = listOf(
                10.4694 to -64.1917,
                10.5740 to -64.2580
            )
        )
    )

    val ANCHOR_STATIONS = listOf(
        AnchorStation("es_san_luis", "E/S San Luis", "GASOLINA", "San Luis", 10.4275, -64.2090),
        AnchorStation("es_perimetral", "E/S Av. Perimetral", "GASOLINA", "Av. Perimetral", 10.4742, -64.1850),
        AnchorStation("es_el_penon", "E/S El Peñón", "GASOLINA", "El Peñón", 10.4660, -64.1290),
        AnchorStation("es_brasil", "E/S Brasil", "GASOLINA", "Brasil", 10.4442, -64.1672),
        AnchorStation("es_universidad", "E/S Universidad (UDO)", "GASOLINA", "Av. Universidad", 10.4410, -64.1890),
        AnchorStation("farm_gran_mariscal", "Farmatodo Av. Gran Mariscal", "FARMACIA", "Centro", 10.4711, -64.1642),
        AnchorStation("farm_centro", "Farmacia Turno Centro", "FARMACIA", "Centro", 10.4631, -64.1840),
        AnchorStation("farm_brasil", "Farmacia Turno Brasil", "FARMACIA", "Brasil", 10.4460, -64.1695)
    )

    data class TransitStopAnchor(
        val id: String,
        val name: String,
        val city: String,
        val stopType: String, // BUSETA | MOTOTAXI_SEGURA | TERMINAL_MARITIMO
        val schedule: String,
        val note: String,
        val lat: Double,
        val lng: Double
    )

    val OFFICIAL_TRANSIT_STOPS = listOf(
        TransitStopAnchor("st_plaza_bolivar", "Parada Busetas Plaza Bolívar", "Cumaná", "BUSETA", "5:30 a. m. – 8:00 p. m.", "Líneas Centro, San Luis, Brasil y Universidad", 10.4639, -64.1731),
        TransitStopAnchor("st_mercado_mun", "Parada Mercado Municipal", "Cumaná", "BUSETA", "5:15 a. m. – 7:30 p. m.", "Conexión Cumanacoa, Santa Fe y Brasil", 10.4622, -64.1856),
        TransitStopAnchor("st_udo_nucleo", "Parada UDO Cerro Colorado", "Cumaná", "BUSETA", "6:00 a. m. – 7:00 p. m.", "Rutas estudiantiles y Av. Universidad", 10.4408, -64.1904),
        TransitStopAnchor("st_moto_ayacucho", "Base Segura Mototaxis Ayacucho", "Cumaná", "MOTOTAXI_SEGURA", "6:00 a. m. – 11:30 p. m.", "Punto iluminado nocturno con chalecos numerados", 10.4658, -64.1765),
        TransitStopAnchor("st_moto_perimetral", "Mototaxis Nocturnos CC Marina Plaza", "Cumaná", "MOTOTAXI_SEGURA", "24h (Guardia nocturna)", "Punto seguro iluminado frente a Av. Perimetral", 10.4728, -64.1840),
        TransitStopAnchor("st_terminal_cumana", "Terminal de Pasajeros de Cumaná", "Cumaná", "BUSETA", "4:30 a. m. – 9:30 p. m.", "Rutas interurbanas Sucre, Oriente y Caracas", 10.4721, -64.1855),
        TransitStopAnchor("st_puerto_sucre", "Embarcadero Puerto Sucre (Tapaitos)", "Cumaná", "TERMINAL_MARITIMO", "6:00 a. m. – 5:30 p. m.", "Salidas rápidas hacia Península de Araya", 10.4694, -64.1917),
        TransitStopAnchor("st_carupano_centro", "Parada Central Carúpano · Calle Independencia", "Carúpano", "BUSETA", "5:30 a. m. – 8:00 p. m.", "Rutas hacia Playa Grande, Río Caribe y El Pilar", 10.6656, -63.2498),
        TransitStopAnchor("st_carupano_moto", "Base Mototaxis Segura Plaza Santa Rosa", "Carúpano", "MOTOTAXI_SEGURA", "6:00 a. m. – 11:00 p. m.", "Cooperativa nocturna Plaza Santa Rosa de Lima", 10.6682, -63.2528),
        TransitStopAnchor("st_araya_muelle", "Muelle y Mototaxis Castillo de Araya", "Araya", "MOTOTAXI_SEGURA", "6:00 a. m. – 8:00 p. m.", "Traslados locales a Salinas, Manicuare y Castillo", 10.5740, -64.2580),
        TransitStopAnchor("st_mochima_muelle", "Embarcadero Oficial Pueblo de Mochima", "Mochima", "TERMINAL_MARITIMO", "7:00 a. m. – 5:00 p. m.", "Cooperativa de peñeros autorizados INPARQUES", 10.3547, -64.3532)
    )

    val ALERT_TOPICS = listOf("AGUA", "LUZ", "GAS", "EMERGENCIA", "VIAL")
}
