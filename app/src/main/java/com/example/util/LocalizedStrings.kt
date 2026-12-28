package com.example.util

data class AppUiStrings(
    val online: String,
    val offline: String,
    val navMap: String,
    val navDirectory: String,
    val navTourism: String,
    val navMarket: String,
    val navNews: String,
    val navJobs: String,
    val navCommunity: String,
    val searchPlaceholder: String,
    val chooseLanguageTitle: String,
    val chooseLanguageSubtitle: String,
    val confirmLanguage: String,
    val aiGuideTitle: String
) {
    companion object {
        fun forLanguage(lang: AudioGuideLanguage): AppUiStrings = when (lang) {
            AudioGuideLanguage.EN -> AppUiStrings(
                online = "Online",
                offline = "Offline",
                navMap = "Map",
                navDirectory = "Shops",
                navTourism = "Tourism",
                navMarket = "Market",
                navNews = "News",
                navJobs = "Jobs",
                navCommunity = "Community",
                searchPlaceholder = "Search Cumaná & Sucre...",
                chooseLanguageTitle = "Choose your language",
                chooseLanguageSubtitle = "Top 20 visitor languages in Venezuela. You can change this anytime.",
                confirmLanguage = "Continue",
                aiGuideTitle = "AI Tourist Guide"
            )
            AudioGuideLanguage.PT -> AppUiStrings(
                online = "Online",
                offline = "Offline",
                navMap = "Mapa",
                navDirectory = "Comércio",
                navTourism = "Turismo",
                navMarket = "Mercado",
                navNews = "Notícias",
                navJobs = "Empregos",
                navCommunity = "Comunidade",
                searchPlaceholder = "Buscar em Cumaná e Sucre...",
                chooseLanguageTitle = "Escolha seu idioma",
                chooseLanguageSubtitle = "Os 20 idiomas mais falados por visitantes na Venezuela.",
                confirmLanguage = "Continuar",
                aiGuideTitle = "Guia Turístico IA"
            )
            AudioGuideLanguage.FR -> AppUiStrings(
                online = "En ligne",
                offline = "Hors ligne",
                navMap = "Carte",
                navDirectory = "Commerces",
                navTourism = "Tourisme",
                navMarket = "Marché",
                navNews = "Actualités",
                navJobs = "Emplois",
                navCommunity = "Communauté",
                searchPlaceholder = "Rechercher à Cumaná et Sucre...",
                chooseLanguageTitle = "Choisissez votre langue",
                chooseLanguageSubtitle = "Top 20 des langues des visiteurs au Venezuela.",
                confirmLanguage = "Continuer",
                aiGuideTitle = "Guide Touristique IA"
            )
            AudioGuideLanguage.IT -> AppUiStrings(
                online = "Online",
                offline = "Offline",
                navMap = "Mappa",
                navDirectory = "Negozi",
                navTourism = "Turismo",
                navMarket = "Mercato",
                navNews = "Notizie",
                navJobs = "Lavoro",
                navCommunity = "Comunità",
                searchPlaceholder = "Cerca a Cumaná e Sucre...",
                chooseLanguageTitle = "Scegli la tua lingua",
                chooseLanguageSubtitle = "Le 20 lingue più parlate dai turisti in Venezuela.",
                confirmLanguage = "Continua",
                aiGuideTitle = "Guida Turistica IA"
            )
            AudioGuideLanguage.DE -> AppUiStrings(
                online = "Online",
                offline = "Offline",
                navMap = "Karte",
                navDirectory = "Geschäfte",
                navTourism = "Tourismus",
                navMarket = "Markt",
                navNews = "Nachrichten",
                navJobs = "Jobs",
                navCommunity = "Gemeinschaft",
                searchPlaceholder = "Suche in Cumaná & Sucre...",
                chooseLanguageTitle = "Sprache wählen",
                chooseLanguageSubtitle = "Die 20 wichtigsten Besuchersprachen in Venezuela.",
                confirmLanguage = "Weiter",
                aiGuideTitle = "KI-Reiseführer"
            )
            AudioGuideLanguage.RU -> AppUiStrings(
                online = "В сети",
                offline = "Офлайн",
                navMap = "Карта",
                navDirectory = "Места",
                navTourism = "Туризм",
                navMarket = "Рынок",
                navNews = "Новости",
                navJobs = "Работа",
                navCommunity = "Сообщество",
                searchPlaceholder = "Поиск по Кумане и Сукре...",
                chooseLanguageTitle = "Выберите язык",
                chooseLanguageSubtitle = "20 популярных языков гостей Венесуэлы.",
                confirmLanguage = "Продолжить",
                aiGuideTitle = "ИИ-гид по Кумане"
            )
            AudioGuideLanguage.ZH -> AppUiStrings(
                online = "在线",
                offline = "离线",
                navMap = "地图",
                navDirectory = "商户",
                navTourism = "旅游",
                navMarket = "集市",
                navNews = "新闻",
                navJobs = "招聘",
                navCommunity = "社区",
                searchPlaceholder = "搜索库马纳与苏克雷...",
                chooseLanguageTitle = "选择语言",
                chooseLanguageSubtitle = "委内瑞拉游客最常用的20种语言。",
                confirmLanguage = "继续",
                aiGuideTitle = "AI 旅游向导"
            )
            AudioGuideLanguage.AR -> AppUiStrings(
                online = "متصل",
                offline = "غير متصل",
                navMap = "الخريطة",
                navDirectory = "المتاجر",
                navTourism = "السياحة",
                navMarket = "السوق",
                navNews = "الأخبار",
                navJobs = "الوظائف",
                navCommunity = "المجتمع",
                searchPlaceholder = "ابحث في كومانا وسوكري...",
                chooseLanguageTitle = "اختر لغتك",
                chooseLanguageSubtitle = "أكثر 20 لغة للزوار في فنزويلا.",
                confirmLanguage = "متابعة",
                aiGuideTitle = "المرشد السياحي بالذكاء الاصطناعي"
            )
            AudioGuideLanguage.JA -> AppUiStrings(
                online = "オンライン",
                offline = "オフライン",
                navMap = "地図",
                navDirectory = "お店",
                navTourism = "観光",
                navMarket = "市場",
                navNews = "ニュース",
                navJobs = "求人",
                navCommunity = "コミュニティ",
                searchPlaceholder = "クマナ・スクレを検索...",
                chooseLanguageTitle = "言語を選択",
                chooseLanguageSubtitle = "ベネズエラ主要20観光言語に対応。",
                confirmLanguage = "続ける",
                aiGuideTitle = "AI観光ガイド"
            )
            AudioGuideLanguage.KO -> AppUiStrings(
                online = "온라인",
                offline = "오프라인",
                navMap = "지도",
                navDirectory = "상점",
                navTourism = "관광",
                navMarket = "마켓",
                navNews = "뉴스",
                navJobs = "구인",
                navCommunity = "커뮤니티",
                searchPlaceholder = "쿠마나 및 수크레 검색...",
                chooseLanguageTitle = "언어 선택",
                chooseLanguageSubtitle = "베네수엘라 방문객 상위 20개 언어 지원.",
                confirmLanguage = "계속",
                aiGuideTitle = "AI 관광 가이드"
            )
            else -> AppUiStrings(
                online = "En línea",
                offline = "Offline",
                navMap = "Mapa",
                navDirectory = "Comercio",
                navTourism = "Turismo",
                navMarket = "Mercado",
                navNews = "Noticias",
                navJobs = "Empleos",
                navCommunity = "Comunidad",
                searchPlaceholder = "Buscar en toda la app...",
                chooseLanguageTitle = "Elige tu idioma / Language",
                chooseLanguageSubtitle = "Los 20 idiomas con más visitantes en Venezuela. Puedes cambiarlo cuando quieras.",
                confirmLanguage = "Continuar",
                aiGuideTitle = "Guía Turístico IA"
            )
        }
    }
}
