package com.example.data.local

data class OfflineEssentialPlace(
    val id: String,
    val category: String, // CLINICA, VETERINARIA, INTERNET
    val name: String,
    val sector: String,
    val address: String,
    val phone: String,
    val schedule: String,
    val lat: Double,
    val lng: Double
)

data class MochimaBaseSchedule(
    val id: String,
    val routeName: String,
    val pier: String,
    val departures: String,
    val returnWindow: String,
    val durationMin: String,
    val fareRefUsd: String
)

data class MochimaVerifiedOperator(
    val id: String,
    val name: String,
    val type: String, // LANCHERO, POSADA
    val routeOrZone: String,
    val phone: String,
    val whatsapp: String,
    val schedule: String
)

object CumanaOfflineDirectory {
    val ESSENTIALS = listOf(
        // Clínicas
        OfflineEssentialPlace(
            id = "cli_huapa",
            category = "CLINICA",
            name = "Hospital Universitario Antonio Patricio de Alcalá (HUAPA)",
            sector = "Av. Universidad",
            address = "Av. Universidad, Sector El Monumento, Cumaná",
            phone = "02934510211",
            schedule = "Emergencias 24H",
            lat = 10.4496,
            lng = -64.1835
        ),
        OfflineEssentialPlace(
            id = "cli_oriente",
            category = "CLINICA",
            name = "Clínica de Oriente (Cumaná)",
            sector = "Av. Bermúdez",
            address = "Av. Bermúdez con Calle Mariño, Centro",
            phone = "02934315011",
            schedule = "24H",
            lat = 10.4648,
            lng = -64.1782
        ),
        OfflineEssentialPlace(
            id = "cli_san_jose",
            category = "CLINICA",
            name = "Clínica San José",
            sector = "Centro",
            address = "Av. Gran Mariscal, Cumaná",
            phone = "02934314422",
            schedule = "24H",
            lat = 10.4675,
            lng = -64.1690
        ),
        OfflineEssentialPlace(
            id = "cli_cruz_roja",
            category = "CLINICA",
            name = "Cruz Roja Venezolana Seccional Sucre",
            sector = "Centro",
            address = "Av. Bermúdez frente al Parque Ayacucho",
            phone = "02934312140",
            schedule = "Lun–Dom 7:00 a. m. – 7:00 p. m.",
            lat = 10.4661,
            lng = -64.1768
        ),
        // Veterinarias
        OfflineEssentialPlace(
            id = "vet_cumana",
            category = "VETERINARIA",
            name = "Clínica Veterinaria Cumaná",
            sector = "Av. Universidad",
            address = "Av. Universidad, cerca de la redoma",
            phone = "04148351120",
            schedule = "Lun–Sáb 8:00 a. m. – 6:00 p. m.",
            lat = 10.4445,
            lng = -64.1885
        ),
        OfflineEssentialPlace(
            id = "vet_sucre",
            category = "VETERINARIA",
            name = "Centro Veterinario Sucre",
            sector = "Centro",
            address = "Calle Vela de Coro, Centro",
            phone = "04248120045",
            schedule = "Lun–Sáb 8:30 a. m. – 5:30 p. m.",
            lat = 10.4631,
            lng = -64.1795
        ),
        OfflineEssentialPlace(
            id = "vet_san_luis",
            category = "VETERINARIA",
            name = "Agropecuaria y Veterinaria San Luis",
            sector = "San Luis",
            address = "Av. Bolívar, Sector San Luis",
            phone = "04148209931",
            schedule = "Lun–Vie 8:00 a. m. – 5:00 p. m.",
            lat = 10.4310,
            lng = -64.2055
        ),
        // Puntos de Internet / Fibra / Cibercafés
        OfflineEssentialPlace(
            id = "net_cantv_centro",
            category = "INTERNET",
            name = "Centro de Atención CANTV / WiFi Centro",
            sector = "Centro",
            address = "Calle Sucre, Casco Histórico",
            phone = "02934310000",
            schedule = "Lun–Vie 8:00 a. m. – 4:00 p. m.",
            lat = 10.4639,
            lng = -64.1749
        ),
        OfflineEssentialPlace(
            id = "net_cc_cumana",
            category = "INTERNET",
            name = "C.C. Cumaná Plaza (Zona WiFi y recargas)",
            sector = "Av. Perimetral",
            address = "Av. Perimetral, Cumaná",
            phone = "02934321100",
            schedule = "Lun–Dom 9:00 a. m. – 8:00 p. m.",
            lat = 10.4718,
            lng = -64.1846
        ),
        OfflineEssentialPlace(
            id = "net_udo_biblio",
            category = "INTERNET",
            name = "Zona de conectividad UDO · Núcleo Sucre",
            sector = "Av. Universidad",
            address = "Cerro Colorado, Av. Universidad",
            phone = "02934002000",
            schedule = "Lun–Vie 7:30 a. m. – 5:00 p. m.",
            lat = 10.4398,
            lng = -64.1912
        )
    )

    val MOCHIMA_BASE_SCHEDULES = listOf(
        MochimaBaseSchedule(
            id = "sch_blanca",
            routeName = "Mochima ↔ Playa Blanca",
            pier = "Embarcadero Pueblo de Mochima",
            departures = "7:30 a. m. · 8:30 a. m. · 9:30 a. m. · 10:30 a. m.",
            returnWindow = "2:30 p. m. – 4:30 p. m.",
            durationMin = "20 min",
            fareRefUsd = "$4 – $6"
        ),
        MochimaBaseSchedule(
            id = "sch_piscina",
            routeName = "Mochima ↔ La Piscina (Snorkel)",
            pier = "Embarcadero Pueblo de Mochima",
            departures = "8:00 a. m. · 9:00 a. m. · 11:00 a. m.",
            returnWindow = "2:00 p. m. – 4:00 p. m.",
            durationMin = "15 min",
            fareRefUsd = "$4 – $5"
        ),
        MochimaBaseSchedule(
            id = "sch_maritas",
            routeName = "Mochima ↔ Las Maritas",
            pier = "Embarcadero Pueblo de Mochima",
            departures = "8:00 a. m. · 9:30 a. m. · 10:30 a. m.",
            returnWindow = "3:00 p. m. – 4:30 p. m.",
            durationMin = "25 min",
            fareRefUsd = "$6 – $8"
        ),
        MochimaBaseSchedule(
            id = "sch_full_day",
            routeName = "Tour Full Day (3 playas + delfines)",
            pier = "Muelle de Mochima / San Luis",
            departures = "7:30 a. m. – 8:30 a. m.",
            returnWindow = "4:00 p. m. – 5:00 p. m.",
            durationMin = "Día completo",
            fareRefUsd = "$15 – $25"
        )
    )

    val MOCHIMA_OPERATORS = listOf(
        MochimaVerifiedOperator(
            id = "op_asotur",
            name = "Cooperativa de Lancheros Mochima",
            type = "LANCHERO",
            routeOrZone = "Playa Blanca · La Piscina · Las Maritas",
            phone = "04148350120",
            whatsapp = "584148350120",
            schedule = "7:00 a. m. – 4:30 p. m."
        ),
        MochimaVerifiedOperator(
            id = "op_golfo",
            name = "Peñeros Brisas del Golfo",
            type = "LANCHERO",
            routeOrZone = "Full Day · Cayo Manare · Avistamiento",
            phone = "04248104432",
            whatsapp = "584248104432",
            schedule = "7:30 a. m. – 5:00 p. m."
        ),
        MochimaVerifiedOperator(
            id = "op_posada_gaviota",
            name = "Posada Gaviota Mochima",
            type = "POSADA",
            routeOrZone = "Frente al muelle · Habitaciones A/C",
            phone = "04148227710",
            whatsapp = "584148227710",
            schedule = "Recepción 24H"
        ),
        MochimaVerifiedOperator(
            id = "op_posada_delfin",
            name = "Posada Villa del Delfín",
            type = "POSADA",
            routeOrZone = "Pueblo de Mochima · Desayuno y traslado",
            phone = "04128409100",
            whatsapp = "584128409100",
            schedule = "8:00 a. m. – 9:00 p. m."
        )
    )
}
