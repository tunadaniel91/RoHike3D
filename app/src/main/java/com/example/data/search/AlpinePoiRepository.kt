package com.example.data.search

import com.example.data.model.AlpinePoi
import com.example.data.model.GeoPoint
import com.example.data.model.PoiType

object AlpinePoiRepository {
    val fagarasiPois = listOf(
        // High Summits
        AlpinePoi(
            id = "peak_moldoveanu",
            name = "Moldoveanu Peak",
            romanianName = "Vârful Moldoveanu",
            type = PoiType.SUMMIT,
            latitude = 45.6001,
            longitude = 24.7410,
            elevationMeters = 2544,
            description = "The highest summit in Romania and the Romanian Carpathians. Iconic pyramidal peak accessible via Viștea Mare.",
            markerColorHex = "#FFC857"
        ),
        AlpinePoi(
            id = "peak_negoiu",
            name = "Negoiu Peak",
            romanianName = "Vârful Negoiu",
            type = PoiType.SUMMIT,
            latitude = 45.5855,
            longitude = 24.5580,
            elevationMeters = 2535,
            description = "Second highest peak in Romania, known for steep rocky crests and Custura Sărății ridge.",
            markerColorHex = "#FFC857"
        ),
        AlpinePoi(
            id = "peak_vistea",
            name = "Viștea Mare Peak",
            romanianName = "Vârful Viștea Mare",
            type = PoiType.SUMMIT,
            latitude = 45.6028,
            longitude = 24.7380,
            elevationMeters = 2527,
            description = "Third highest peak in Romania, key junction on the main ridge leading to Moldoveanu.",
            markerColorHex = "#FFC857"
        ),
        AlpinePoi(
            id = "peak_lespezi",
            name = "Lespezi Peak",
            romanianName = "Vârful Lespezi",
            type = PoiType.SUMMIT,
            latitude = 45.5786,
            longitude = 24.5714,
            elevationMeters = 2517,
            description = "Massive rocky summit towering directly above Călțun glacial tarn.",
            markerColorHex = "#FFC857"
        ),
        AlpinePoi(
            id = "peak_buteanu",
            name = "Vânătoarea lui Buteanu",
            romanianName = "Vârful Vânătoarea lui Buteanu",
            type = PoiType.SUMMIT,
            latitude = 45.6062,
            longitude = 24.6360,
            elevationMeters = 2507,
            description = "Panoramic 2,500m+ peak directly accessible from Bâlea Lac via Șaua Caprei.",
            markerColorHex = "#FFC857"
        ),
        AlpinePoi(
            id = "peak_dara",
            name = "Dara Peak",
            romanianName = "Vârful Dara",
            type = PoiType.SUMMIT,
            latitude = 45.5897,
            longitude = 24.8294,
            elevationMeters = 2500,
            description = "Isolated Eastern Făgăraș summit overlooking Lake Hârtopul Darei.",
            markerColorHex = "#FFC857"
        ),

        // Alpine Lakes
        AlpinePoi(
            id = "lake_balea",
            name = "Bâlea Lake",
            romanianName = "Lacul Bâlea",
            type = PoiType.GLACIAL_LAKE,
            latitude = 45.6041,
            longitude = 24.6186,
            elevationMeters = 2034,
            description = "Spectacular glacial cirque lake directly on the Transfăgărășan highway. Major trailhead and rescue hub.",
            markerColorHex = "#3895D3"
        ),
        AlpinePoi(
            id = "lake_capra",
            name = "Capra Lake",
            romanianName = "Lacul Capra",
            type = PoiType.GLACIAL_LAKE,
            latitude = 45.5992,
            longitude = 24.6340,
            elevationMeters = 2230,
            description = "Glacial tarn situated below Șaua Caprei, popular designated bivouac and camping area.",
            markerColorHex = "#3895D3"
        ),
        AlpinePoi(
            id = "lake_caltun",
            name = "Călțun Lake",
            romanianName = "Lacul Călțun",
            type = PoiType.GLACIAL_LAKE,
            latitude = 45.5840,
            longitude = 24.5730,
            elevationMeters = 2135,
            description = "Deep glacial tarn nestled beneath the vertical precipices of Lespezi and Călțun peaks.",
            markerColorHex = "#3895D3"
        ),
        AlpinePoi(
            id = "lake_podragu",
            name = "Podragu Lake",
            romanianName = "Lacul Podragu",
            type = PoiType.GLACIAL_LAKE,
            latitude = 45.6025,
            longitude = 24.7100,
            elevationMeters = 2140,
            description = "High mountain lake neighboring Cabana Podragu in the Podragu glacial cauldron.",
            markerColorHex = "#3895D3"
        ),

        // Huts and Shelters
        AlpinePoi(
            id = "hut_podragu",
            name = "Podragu Chalet",
            romanianName = "Cabana Podragu",
            type = PoiType.HUT_REFUGIO,
            latitude = 45.6025,
            longitude = 24.7100,
            elevationMeters = 2136,
            description = "Highest mountain lodge in the Făgăraș range. Essential overnight basecamp for ascending Moldoveanu.",
            markerColorHex = "#FF6B35"
        ),
        AlpinePoi(
            id = "hut_balea_lac",
            name = "Bâlea Lac Chalet",
            romanianName = "Cabana Bâlea Lac",
            type = PoiType.HUT_REFUGIO,
            latitude = 45.6045,
            longitude = 24.6178,
            elevationMeters = 2034,
            description = "Historic mountain lodge built on the peninsula inside Bâlea Lake.",
            markerColorHex = "#FF6B35"
        ),
        AlpinePoi(
            id = "refugiu_caltun",
            name = "Călțun Salvamont Refuge",
            romanianName = "Refugiul Salvamont Călțun",
            type = PoiType.RESCUE_POST,
            latitude = 45.5843,
            longitude = 24.5733,
            elevationMeters = 2135,
            description = "Modern geodesic emergency shelter and mountain rescue station for hikers tackling Negoiu.",
            markerColorHex = "#E63946"
        ),
        AlpinePoi(
            id = "refugiu_scara",
            name = "Scara Mountain Refuge",
            romanianName = "Refugiul Scara",
            type = PoiType.HUT_REFUGIO,
            latitude = 45.5780,
            longitude = 24.5240,
            elevationMeters = 2146,
            description = "Emergency alpine shelter located in Șaua Scării along the main ridge traverse.",
            markerColorHex = "#FF6B35"
        ),

        // Mountain Passes & Springs
        AlpinePoi(
            id = "pass_saua_caprei",
            name = "Capra Saddle",
            romanianName = "Șaua Caprei",
            type = PoiType.MOUNTAIN_PASS,
            latitude = 45.6005,
            longitude = 24.6295,
            elevationMeters = 2315,
            description = "Crucial mountain pass linking Bâlea glacial valley with the southern Capra cirque.",
            markerColorHex = "#85A9B8"
        ),
        AlpinePoi(
            id = "pass_fereastra_zmeilor",
            name = "Dragon's Window",
            romanianName = "Fereastra Zmeilor",
            type = PoiType.MOUNTAIN_PASS,
            latitude = 45.5990,
            longitude = 24.6620,
            elevationMeters = 2240,
            description = "Famous natural rock arch formation along the sharp ridge between Capra and Podragu.",
            markerColorHex = "#85A9B8"
        ),
        AlpinePoi(
            id = "spring_balea",
            name = "Bâlea Alpine Spring",
            romanianName = "Izvorul Bâlea",
            type = PoiType.WATER_SPRING,
            latitude = 45.6050,
            longitude = 24.6195,
            elevationMeters = 2040,
            description = "Cold drinkable mountain spring near the start of the ridge ascent.",
            markerColorHex = "#3895D3"
        )
    )

    fun searchLocal(query: String): List<AlpinePoi> {
        if (query.isBlank()) return fagarasiPois
        val q = query.lowercase().trim()
        return fagarasiPois.filter { poi ->
            poi.name.lowercase().contains(q) ||
                    poi.romanianName.lowercase().contains(q) ||
                    poi.description.lowercase().contains(q) ||
                    poi.type.label.lowercase().contains(q)
        }
    }
}
