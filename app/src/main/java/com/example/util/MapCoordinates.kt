package com.example.util

/**
 * Geographic bounds for Cumaná, estado Sucre, Venezuela.
 * Includes all 7 parroquias of Municipio Sucre and major urbanizaciones/barrios/sectores.
 */
object CumanaGeo {
    // Plaza Bolívar de Cumaná verified center
    const val DEFAULT_LAT = 10.46369
    const val DEFAULT_LNG = -64.17330

    const val MIN_LAT = 10.3500
    const val MAX_LAT = 10.5200
    const val MIN_LNG = -64.2800
    const val MAX_LNG = -64.0800

    // Strict Estado Sucre bounding box (Mochima/Santa Fe to Punta Paria/Güiria)
    const val SUCRE_MIN_LAT = 10.00
    const val SUCRE_MAX_LAT = 10.82
    const val SUCRE_MIN_LNG = -64.58
    const val SUCRE_MAX_LNG = -61.80

    fun isInsideSucre(lat: Double, lng: Double): Boolean =
        lat in SUCRE_MIN_LAT..SUCRE_MAX_LAT && lng in SUCRE_MIN_LNG..SUCRE_MAX_LNG

    fun clampToSucre(lat: Double, lng: Double): Pair<Double, Double> =
        lat.coerceIn(SUCRE_MIN_LAT, SUCRE_MAX_LAT) to lng.coerceIn(SUCRE_MIN_LNG, SUCRE_MAX_LNG)

    fun toNormalizedX(lng: Double): Float {
        return ((lng - MIN_LNG) / (MAX_LNG - MIN_LNG)).toFloat().coerceIn(0.04f, 0.96f)
    }

    fun toNormalizedY(lat: Double): Float {
        return (1.0 - (lat - MIN_LAT) / (MAX_LAT - MIN_LAT)).toFloat().coerceIn(0.05f, 0.95f)
    }

    fun sectorCenter(sectorName: String): Pair<Double, Double>? {
        val key = sectorName.trim().lowercase()
        return CUMANA_SECTOR_COORDS.entries.firstOrNull {
            key == it.key.lowercase() || key.contains(it.key.lowercase()) || it.key.lowercase().contains(key)
        }?.value
    }
}

val SUCRE_MUNICIPALITIES = listOf(
    "Cumaná",
    "Mochima",
    "Araya",
    "Carúpano",
    "Cariaco",
    "Cumanacoa",
    "Río Caribe",
    "Casanay",
    "Güiria",
    "Irapa",
    "Marigüitar",
    "Yaguaraparo",
    "Tunapuy",
    "El Pilar",
    "San Antonio del Golfo"
)

/**
 * All 7 official parishes (parroquias) of Municipio Sucre (Cumaná).
 */
val CUMANA_PARROQUIAS = listOf(
    "Altagracia",
    "Valentín Valiente",
    "Ayacucho",
    "Santa Inés",
    "Raúl Leoni",
    "Gran Mariscal",
    "San Juan"
)

/**
 * Complete directory of Cumaná sectors, barrios, urbanizaciones, and rural zones
 * spanning all 7 parroquias of Municipio Sucre.
 */
val CUMANA_SECTORS = listOf(
    "Todos",
    // Parroquia Santa Inés
    "Centro",
    "Casco Histórico",
    "Santa Inés",
    "San Francisco",
    "El Monumento",
    "Boca de Sabana",
    "Calle Sucre",
    "Av. Bermúdez",
    "Av. Mariño",
    "Av. Gran Mariscal",
    "Puerto Sucre",
    // Parroquia Altagracia
    "Altagracia",
    "Brasil",
    "Cantarrana",
    "La Llanada",
    "Av. Universidad",
    "Cerro Colorado",
    "Cumanagoto",
    "Los Bordones",
    "San Luis",
    "Cruz Salmerón Acosta",
    "Villa Cristobal Colón",
    "Brisas del Golfo",
    "Río Viejo",
    "El Tacal",
    "Sabilar",
    "El Dique",
    "Fundación Mendoza",
    "Urbanización Sucre",
    "Llanada Vieja",
    // Parroquia Valentín Valiente
    "Caigüire",
    "El Peñón",
    "Cascajal",
    "Valentín Valiente",
    "Bebedero",
    "Las Palomas",
    "La Trinidad",
    "Los Chaimas",
    "Valles de San Juan",
    "San José",
    "Playa Chica",
    "Ciudadela Sucre",
    "Tres Picos",
    "Miramar",
    "El Barbudo",
    "Guayacán de las Flores",
    "El Islote",
    // Parroquia Ayacucho
    "Ayacucho",
    "Av. Perimetral",
    "Puerto de la Madera",
    "Santa Rosa",
    "Banco Obrero",
    "La Paz",
    "Chiclana",
    "El Guapo",
    "Las Delicias",
    "Nueva Toledo",
    "Barrio Venezuela",
    "Bolivariano",
    "Parcelamiento Miranda",
    "Los Roques",
    "Santa Ana",
    "Barrio Sucre",
    "El Bosque",
    "San Agustín",
    // Parroquia Raúl Leoni (rural / periurbana)
    "Raúl Leoni",
    "Santa Fe",
    "Los Altos de Santa Fe",
    "Mochima",
    "La Peña",
    "Nurucual",
    "Barbacoas",
    "El Tacal Rural",
    // Parroquia Gran Mariscal (rural / periurbana)
    "Gran Mariscal",
    "Los Ipures",
    "Cedeño",
    "La Rinconada",
    "Quebrada Seca",
    "El Rincón",
    "San Fernando",
    "Tierra Hueca",
    // Parroquia San Juan (rural / periurbana)
    "San Juan de Macarapana",
    "El Cumanagoto",
    "Yaguaracual",
    "La Montaña",
    "Campo Claro",
    "Sabaneta",
    "El Pilar de Sucre",
    "Agua Blanca"
)

val CUMANA_SECTOR_COORDS: Map<String, Pair<Double, Double>> = mapOf(
    "Centro" to (10.46369 to -64.17330),
    "Casco Histórico" to (10.46320 to -64.17390),
    "Santa Inés" to (10.46140 to -64.17413),
    "San Francisco" to (10.46190 to -64.17550),
    "El Monumento" to (10.47380 to -64.18650),
    "Boca de Sabana" to (10.45600 to -64.16700),
    "Calle Sucre" to (10.46380 to -64.17360),
    "Av. Bermúdez" to (10.46310 to -64.18405),
    "Av. Mariño" to (10.46220 to -64.17850),
    "Av. Gran Mariscal" to (10.47110 to -64.16420),
    "Puerto Sucre" to (10.46940 to -64.19170),
    "Altagracia" to (10.44944 to -64.16300),
    "Brasil" to (10.44420 to -64.16720),
    "Cantarrana" to (10.45350 to -64.16100),
    "La Llanada" to (10.43680 to -64.17250),
    "Av. Universidad" to (10.44100 to -64.18900),
    "Cerro Colorado" to (10.43590 to -64.19530),
    "Cumanagoto" to (10.43420 to -64.20300),
    "Los Bordones" to (10.41840 to -64.21850),
    "San Luis" to (10.42750 to -64.20900),
    "Cruz Salmerón Acosta" to (10.45080 to -64.17800),
    "Villa Cristobal Colón" to (10.44600 to -64.18350),
    "Brisas del Golfo" to (10.44300 to -64.19950),
    "Río Viejo" to (10.44800 to -64.15500),
    "El Tacal" to (10.42600 to -64.18300),
    "Sabilar" to (10.44150 to -64.17700),
    "El Dique" to (10.43300 to -64.15200),
    "Fundación Mendoza" to (10.44900 to -64.18600),
    "Urbanización Sucre" to (10.45200 to -64.18200),
    "Llanada Vieja" to (10.43950 to -64.16900),
    "Caigüire" to (10.46980 to -64.15600),
    "El Peñón" to (10.46600 to -64.12900),
    "Cascajal" to (10.45650 to -64.14900),
    "Valentín Valiente" to (10.46400 to -64.14600),
    "Bebedero" to (10.45250 to -64.14150),
    "Las Palomas" to (10.45850 to -64.14250),
    "La Trinidad" to (10.46100 to -64.13600),
    "Los Chaimas" to (10.46850 to -64.14650),
    "Valles de San Juan" to (10.44400 to -64.13800),
    "San José" to (10.45500 to -64.15300),
    "Playa Chica" to (10.47120 to -64.14800),
    "Ciudadela Sucre" to (10.46200 to -64.13200),
    "Tres Picos" to (10.45900 to -64.15900),
    "Miramar" to (10.46950 to -64.16200),
    "El Barbudo" to (10.45100 to -64.14700),
    "Guayacán de las Flores" to (10.46450 to -64.13850),
    "El Islote" to (10.46967 to -64.18443),
    "Ayacucho" to (10.46577 to -64.17647),
    "Av. Perimetral" to (10.47420 to -64.18500),
    "Puerto de la Madera" to (10.46820 to -64.18150),
    "Santa Rosa" to (10.45780 to -64.18020),
    "Banco Obrero" to (10.45950 to -64.17800),
    "La Paz" to (10.45620 to -64.17550),
    "Chiclana" to (10.46520 to -64.18200),
    "El Guapo" to (10.46150 to -64.18600),
    "Las Delicias" to (10.45300 to -64.17350),
    "Nueva Toledo" to (10.45420 to -64.18450),
    "Barrio Venezuela" to (10.46700 to -64.18700),
    "Bolivariano" to (10.45050 to -64.18150),
    "Parcelamiento Miranda" to (10.45680 to -64.18850),
    "Los Roques" to (10.46050 to -64.19000),
    "Santa Ana" to (10.46300 to -64.18750),
    "Barrio Sucre" to (10.46720 to -64.17900),
    "El Bosque" to (10.45820 to -64.18420),
    "San Agustín" to (10.45550 to -64.17920),
    "Raúl Leoni" to (10.35470 to -64.35320),
    "Santa Fe" to (10.28900 to -64.41200),
    "Los Altos de Santa Fe" to (10.24200 to -64.42500),
    "Mochima" to (10.35470 to -64.35320),
    "La Peña" to (10.33500 to -64.31000),
    "Nurucual" to (10.36200 to -64.26000),
    "Barbacoas" to (10.37100 to -64.22800),
    "El Tacal Rural" to (10.40500 to -64.19800),
    "Gran Mariscal" to (10.39800 to -64.13200),
    "Los Ipures" to (10.41500 to -64.14200),
    "Cedeño" to (10.42200 to -64.11900),
    "La Rinconada" to (10.39100 to -64.15500),
    "Quebrada Seca" to (10.37500 to -64.12200),
    "El Rincón" to (10.38200 to -64.11000),
    "San Fernando" to (10.32000 to -64.08500),
    "Tierra Hueca" to (10.40200 to -64.10400),
    "San Juan de Macarapana" to (10.39500 to -64.05500),
    "El Cumanagoto" to (10.41200 to -64.09500),
    "Yaguaracual" to (10.33100 to -64.06000),
    "La Montaña" to (10.38500 to -64.04200),
    "Campo Claro" to (10.36500 to -64.07500),
    "Sabaneta" to (10.40800 to -64.07100),
    "El Pilar de Sucre" to (10.54800 to -63.16000),
    "Agua Blanca" to (10.35200 to -64.14500)
)
