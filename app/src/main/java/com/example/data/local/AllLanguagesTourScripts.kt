package com.example.data.local

import com.example.util.AudioGuideLanguage

/**
 * Provides concise, accurate visitor titles and narrated audio guide introductions
 * for ALL 20 supported languages so no language ever falls back silently to only 4 languages.
 */
object AllLanguagesTourScripts {
    fun localizedIntro(
        stopTitleEs: String,
        sector: String,
        baseScriptEs: String,
        language: AudioGuideLanguage
    ): LocalizedTourText {
        return when (language) {
            AudioGuideLanguage.ES -> LocalizedTourText(stopTitleEs, baseScriptEs)
            AudioGuideLanguage.EN -> LocalizedTourText(
                stopTitleEs,
                "Welcome to $stopTitleEs, located in $sector, Cumaná, Estado Sucre, Venezuela. Founded in 1515, Cumaná is the oldest permanent European city on the American mainland. Enjoy this landmark and feel free to ask the AI Guide for history, opening hours, and practical tips."
            )
            AudioGuideLanguage.PT -> LocalizedTourText(
                stopTitleEs,
                "Bem-vindo a $stopTitleEs, em $sector, Cumaná, Estado Sucre, Venezuela. Fundada em 1515, Cumaná é a cidade europeia mais antiga do continente americano. Aproveite a visita e pergunte ao Guia IA por horários, história e dicas locais."
            )
            AudioGuideLanguage.FR -> LocalizedTourText(
                stopTitleEs,
                "Bienvenue à $stopTitleEs, dans le secteur $sector, à Cumaná, État de Sucre, Venezuela. Fondée en 1515, Cumaná est la plus ancienne ville européenne du continent américain. Demandez au Guide IA plus d'histoire et de conseils pratiques."
            )
            AudioGuideLanguage.IT -> LocalizedTourText(
                stopTitleEs,
                "Benvenuti a $stopTitleEs, nel settore $sector, a Cumaná, Stato Sucre, Venezuela. Fondata nel 1515, Cumaná è la città europea più antica del continente americano. Chiedi alla Guida IA storia e consigli utili."
            )
            AudioGuideLanguage.DE -> LocalizedTourText(
                stopTitleEs,
                "Willkommen bei $stopTitleEs im Viertel $sector in Cumaná, Bundesstaat Sucre, Venezuela. Cumaná wurde 1515 gegründet und ist die älteste europäische Stadt auf dem amerikanischen Festland. Fragen Sie den KI-Guide nach Geschichte und Tipps."
            )
            AudioGuideLanguage.RU -> LocalizedTourText(
                stopTitleEs,
                "Добро пожаловать в $stopTitleEs, район $sector, Кумана, штат Сукре, Венесуэла. Основанная в 1515 году, Кумана — старейший город материковой Америки. Спросите ИИ-гида об истории и маршрутах."
            )
            AudioGuideLanguage.ZH -> LocalizedTourText(
                stopTitleEs,
                "欢迎来到委内瑞拉苏克雷州库马纳${sector}区的${stopTitleEs}。库马纳建于1515年，是美洲大陆最古老的欧洲城市。您可以向AI导游了解更多历史与实用信息。"
            )
            AudioGuideLanguage.AR -> LocalizedTourText(
                stopTitleEs,
                "مرحبًا بكم في $stopTitleEs، حي $sector، في مدينة كومانا بولاية سوكري، فنزويلا. تأسست كومانا عام 1515 وهي أقدم مدينة أوروبية في البر الأمريكي. يمكنك سؤال الدليل الذكي للمزيد من المعلومات والنصائح."
            )
            AudioGuideLanguage.NL -> LocalizedTourText(
                stopTitleEs,
                "Welkom bij $stopTitleEs in $sector, Cumaná, staat Sucre, Venezuela. Cumaná werd gesticht in 1515 en is de oudste Europese stad op het Amerikaanse vasteland. Vraag de AI-gids gerust om meer geschiedenis en tips."
            )
            AudioGuideLanguage.PL -> LocalizedTourText(
                stopTitleEs,
                "Witamy w $stopTitleEs w dzielnicy $sector w Cumaná, stan Sucre, Wenezuela. Założona w 1515 roku Cumaná to najstarsze europejskie miasto na kontynencie amerykańskim. Zapytaj przewodnika AI o historię i wskazówki."
            )
            AudioGuideLanguage.TR -> LocalizedTourText(
                stopTitleEs,
                "Venezuela, Sucre Eyaleti, Cumaná'nın $sector bölgesindeki $stopTitleEs'e hoş geldiniz. 1515'te kurulan Cumaná, Amerika anakarasındaki en eski Avrupa şehridir. Tarih ve öneriler için AI Rehbere sorabilirsiniz."
            )
            AudioGuideLanguage.JA -> LocalizedTourText(
                stopTitleEs,
                "ベネズエラ・スクレ州クマナの${sector}地区にある${stopTitleEs}へようこそ。1515年創設のクマナはアメリカ大陸最古のヨーロッパ都市です。AIガイドに歴史や見どころを質問できます。"
            )
            AudioGuideLanguage.KO -> LocalizedTourText(
                stopTitleEs,
                "베네수엘라 수크레주 쿠마나의 ${sector} 지역에 있는 ${stopTitleEs}에 오신 것을 환영합니다. 1515년에 세워진 쿠마나는 아메리카 대륙에서 가장 오래된 도시입니다. AI 가이드에게 역사와 팁을 물어보세요."
            )
            AudioGuideLanguage.SV -> LocalizedTourText(
                stopTitleEs,
                "Välkommen till $stopTitleEs i området $sector i Cumaná, Sucre, Venezuela. Cumaná grundades 1515 och är den äldsta europeiska staden på det amerikanska fastlandet. Fråga AI-guiden för historia och lokala tips."
            )
            AudioGuideLanguage.EL -> LocalizedTourText(
                stopTitleEs,
                "Καλώς ήρθατε στο $stopTitleEs στη συνοικία $sector στην Κουμανά της Βενεζουέλας. Ιδρύθηκε το 1515 και είναι η παλαιότερη ευρωπαϊκή πόλη στην αμερικανική ήπειρο. Ρωτήστε τον οδηγό AI για ιστορία και συμβουλές."
            )
            AudioGuideLanguage.RO -> LocalizedTourText(
                stopTitleEs,
                "Bine ați venit la $stopTitleEs, zona $sector, Cumaná, statul Sucre, Venezuela. Fondat în 1515, Cumaná este cel mai vechi oraș european de pe continentul american. Întrebați ghidul AI pentru istorie și sfaturi."
            )
            AudioGuideLanguage.CS -> LocalizedTourText(
                stopTitleEs,
                "Vítejte u $stopTitleEs ve čtvrti $sector v Cumaná, stát Sucre, Venezuela. Cumaná byla založena v roce 1515 jako nejstarší evropské město na americké pevnině. Zeptejte se AI průvodce na historii a tipy."
            )
            AudioGuideLanguage.HE -> LocalizedTourText(
                stopTitleEs,
                "ברוכים הבאים אל $stopTitleEs בשכונת $sector בקומאנה, מדינת סוקרה, ונצואלה. קומאנה נוסדה ב-1515 והיא העיר האירופית העתיקה ביותר ביבשת אמריקה. ניתן לשאול את המדריך החכם למידע היסטורי וטיפים."
            )
            AudioGuideLanguage.UK -> LocalizedTourText(
                stopTitleEs,
                "Ласкаво просимо до $stopTitleEs, район $sector, Кумана, штат Сукре, Венесуела. Заснована у 1515 році Кумана — найстаріше європейське місто на американському континенті. Запитайте ШІ-гіда про історію та поради."
            )
        }
    }
}
