package com.example.domain

data class TalukLocation(
    val id: String,
    val nameEn: String,
    val nameKn: String,
    val latitude: Double,
    val longitude: Double
)

data class DistrictInfo(
    val id: String,
    val nameEn: String,
    val nameKn: String,
    val agmarknetName: String,
    val taluks: List<TalukLocation>,
    val defaultMarketsEn: List<String>
)

data class CropInfo(
    val id: String,
    val nameEn: String,
    val nameKn: String,
    val agmarknetCommodity: String,
    val emoji: String
)

object KarnatakaCatalog {

    val districts: List<DistrictInfo> = listOf(
        DistrictInfo(
            id = "bengaluru_rural",
            nameEn = "Bengaluru Rural",
            nameKn = "ಬೆಂಗಳೂರು ಗ್ರಾಮಾಂತರ",
            agmarknetName = "Bangalore",
            taluks = listOf(
                TalukLocation("devanahalli", "Devanahalli", "ದೇವನಹಳ್ಳಿ", 13.2473, 77.7126),
                TalukLocation("doddaballapura", "Doddaballapura", "ದೊಡ್ಡಬಳ್ಳಾಪುರ", 13.2957, 77.5389),
                TalukLocation("hosakote", "Hosakote", "ಹೊಸಕೋಟೆ", 13.0707, 77.7981),
                TalukLocation("nelamangala", "Nelamangala", "ನೆಲಮಂಗಲ", 13.0996, 77.3937)
            ),
            defaultMarketsEn = listOf("Binny Mill (F&V), Bangalore", "Bangalore", "Doddaballapur")
        ),
        DistrictInfo(
            id = "mysuru",
            nameEn = "Mysuru",
            nameKn = "ಮೈಸೂರು",
            agmarknetName = "Mysore",
            taluks = listOf(
                TalukLocation("mysuru_taluk", "Mysuru", "ಮೈಸೂರು", 12.2958, 76.6394),
                TalukLocation("nanjangud", "Nanjangud", "ನಂಜನಗೂಡು", 12.1194, 76.6805),
                TalukLocation("hunsur", "Hunsur", "ಹುಣಸೂರು", 12.3075, 76.2869),
                TalukLocation("kr_nagar", "K.R. Nagar", "ಕೆ.ಆರ್. ನಗರ", 12.4397, 76.3822)
            ),
            defaultMarketsEn = listOf("Mysore (Bandipalya)", "Nanjangud", "Hunsur")
        ),
        DistrictInfo(
            id = "mandya",
            nameEn = "Mandya",
            nameKn = "ಮಂಡ್ಯ",
            agmarknetName = "Mandya",
            taluks = listOf(
                TalukLocation("mandya_taluk", "Mandya", "ಮಂಡ್ಯ", 12.5218, 76.8951),
                TalukLocation("maddur", "Maddur", "ಮದ್ದೂರು", 12.5844, 77.0439),
                TalukLocation("pandavapura", "Pandavapura", "ಪಾಂಡವಪುರ", 12.4955, 76.6708),
                TalukLocation("kr_pet", "K.R. Pet", "ಕೆ.ಆರ್. ಪೇಟೆ", 12.6606, 76.4894)
            ),
            defaultMarketsEn = listOf("Mandya", "Maddur", "K.R. Pet")
        ),
        DistrictInfo(
            id = "hassan",
            nameEn = "Hassan",
            nameKn = "ಹಾಸನ",
            agmarknetName = "Hassan",
            taluks = listOf(
                TalukLocation("hassan_taluk", "Hassan", "ಹಾಸನ", 13.0033, 76.1004),
                TalukLocation("arasikere", "Arasikere", "ಅರಸೀಕೆರೆ", 13.3145, 76.2564),
                TalukLocation("channarayapatna", "Channarayapatna", "ಚನ್ನರಾಯಪಟ್ಟಣ", 12.9061, 76.3894),
                TalukLocation("belur", "Belur", "ಬೇಲೂರು", 13.1656, 75.8655)
            ),
            defaultMarketsEn = listOf("Hassan", "Arasikere", "Channarayapatna")
        ),
        DistrictInfo(
            id = "tumakuru",
            nameEn = "Tumakuru",
            nameKn = "ತುಮಕೂರು",
            agmarknetName = "Tumkur",
            taluks = listOf(
                TalukLocation("tumakuru_taluk", "Tumakuru", "ತುಮಕೂರು", 13.3379, 77.1173),
                TalukLocation("tiptur", "Tiptur", "ತಿಪಟೂರು", 13.2562, 76.4776),
                TalukLocation("sira", "Sira", "ಸಿರಾ", 13.7412, 76.9042),
                TalukLocation("madhugiri", "Madhugiri", "ಮಧುಗಿರಿ", 13.6612, 77.2111)
            ),
            defaultMarketsEn = listOf("Tumkur", "Tiptur", "Sira")
        ),
        DistrictInfo(
            id = "kolar",
            nameEn = "Kolar",
            nameKn = "ಕೋಲಾರ",
            agmarknetName = "Kolar",
            taluks = listOf(
                TalukLocation("kolar_taluk", "Kolar", "ಕೋಲಾರ", 13.1362, 78.1291),
                TalukLocation("chintamani", "Chintamani", "ಚಿಂತಾಮಣಿ", 13.4019, 78.0551),
                TalukLocation("mulbagal", "Mulbagal", "ಮುಳಬಾಗಿಲು", 13.1631, 78.3961),
                TalukLocation("malur", "Malur", "ಮಾಲೂರು", 13.0046, 77.9383)
            ),
            defaultMarketsEn = listOf("Kolar", "Chintamani", "Bangarpet")
        ),
        DistrictInfo(
            id = "davanagere",
            nameEn = "Davanagere",
            nameKn = "ದಾವಣಗೆರೆ",
            agmarknetName = "Davangere",
            taluks = listOf(
                TalukLocation("davanagere_taluk", "Davanagere", "ದಾವಣಗೆರೆ", 14.4644, 75.9218),
                TalukLocation("harihara", "Harihara", "ಹರಿಹರ", 14.5131, 75.8058),
                TalukLocation("channagiri", "Channagiri", "ಚನ್ನಗಿರಿ", 14.0235, 75.9261)
            ),
            defaultMarketsEn = listOf("Davangere", "Harihara", "Channagiri")
        ),
        DistrictInfo(
            id = "dharwad",
            nameEn = "Dharwad",
            nameKn = "ಧಾರವಾಡ",
            agmarknetName = "Dharwad",
            taluks = listOf(
                TalukLocation("dharwad_taluk", "Dharwad", "ಧಾರವಾಡ", 15.4589, 75.0078),
                TalukLocation("hubballi", "Hubballi", "ಹುಬ್ಬಳ್ಳಿ", 15.3647, 75.1240),
                TalukLocation("kalghatgi", "Kalghatgi", "ಕಲಘಟಗಿ", 15.1846, 74.9718)
            ),
            defaultMarketsEn = listOf("Hubli (Amaragol)", "Dharwad", "Kalghatgi")
        ),
        DistrictInfo(
            id = "belagavi",
            nameEn = "Belagavi",
            nameKn = "ಬೆಳಗಾವಿ",
            agmarknetName = "Belgaum",
            taluks = listOf(
                TalukLocation("belagavi_taluk", "Belagavi", "ಬೆಳಗಾವಿ", 15.8497, 74.4977),
                TalukLocation("gokak", "Gokak", "ಗೋಕಾಕ", 16.1691, 74.8236),
                TalukLocation("bailhongal", "Bailhongal", "ಬೈಲಹೊಂಗಲ", 15.8141, 74.8617),
                TalukLocation("athani", "Athani", "ಅಥಣಿ", 16.7266, 75.0631)
            ),
            defaultMarketsEn = listOf("Belgaum", "Gokak", "Bailhongal")
        ),
        DistrictInfo(
            id = "shivamogga",
            nameEn = "Shivamogga",
            nameKn = "ಶಿವಮೊಗ್ಗ",
            agmarknetName = "Shimoga",
            taluks = listOf(
                TalukLocation("shivamogga_taluk", "Shivamogga", "ಶಿವಮೊಗ್ಗ", 13.9299, 75.5681),
                TalukLocation("sagara", "Sagara", "ಸಾಗರ", 14.1670, 75.0332),
                TalukLocation("bhadravati", "Bhadravati", "ಭದ್ರಾವತಿ", 13.8485, 75.7050),
                TalukLocation("shikaripura", "Shikaripura", "ಶಿಕಾರಿಪುರ", 14.2672, 75.3578)
            ),
            defaultMarketsEn = listOf("Shimoga", "Sagara", "Shikaripura")
        ),
        DistrictInfo(
            id = "raichur",
            nameEn = "Raichur",
            nameKn = "ರಾಯಚೂರು",
            agmarknetName = "Raichur",
            taluks = listOf(
                TalukLocation("raichur_taluk", "Raichur", "ರಾಯಚೂರು", 16.2120, 77.3439),
                TalukLocation("sindhanur", "Sindhanur", "ಸಿಂಧನೂರು", 15.7751, 76.7571),
                TalukLocation("manvi", "Manvi", "ಮಾನ್ವಿ", 15.9935, 77.0539)
            ),
            defaultMarketsEn = listOf("Raichur", "Sindhanur", "Manvi")
        ),
        DistrictInfo(
            id = "kalaburagi",
            nameEn = "Kalaburagi",
            nameKn = "ಕಲಬುರಗಿ",
            agmarknetName = "Kalburgi",
            taluks = listOf(
                TalukLocation("kalaburagi_taluk", "Kalaburagi", "ಕಲಬುರಗಿ", 17.3297, 76.8343),
                TalukLocation("sedam", "Sedam", "ಸೇಡಂ", 17.1774, 77.2877),
                TalukLocation("aland", "Aland", "ಆಳಂದ", 17.5659, 76.5692)
            ),
            defaultMarketsEn = listOf("Kalburgi", "Sedam", "Chittapur")
        )
    )

    val crops: List<CropInfo> = listOf(
        CropInfo("tomato", "Tomato", "ಟೊಮೆಟೊ", "Tomato", "🍅"),
        CropInfo("onion", "Onion", "ಈರುಳ್ಳಿ", "Onion", "🧅"),
        CropInfo("ragi", "Ragi (Finger Millet)", "ರಾಗಿ", "Ragi (Finger Millet)", "🌾"),
        CropInfo("maize", "Maize", "ಮೆಕ್ಕೆಜೋಳ", "Maize", "🌽"),
        CropInfo("paddy", "Paddy (Dhan)", "ಭತ್ತ", "Paddy(Dhan)(Common)", "🌾"),
        CropInfo("groundnut", "Groundnut", "ಶೇಂಗಾ (ಕಡಲೆಕಾಯಿ)", "Groundnut", "🥜"),
        CropInfo("potato", "Potato", "ಆಲೂಗಡ್ಡೆ", "Potato", "🥔"),
        CropInfo("tur", "Tur (Red Gram)", "ತೊಗರಿ", "Arhar (Tur/Red Gram)(Whole)", "🫘"),
        CropInfo("cotton", "Cotton", "ಹತ್ತಿ", "Cotton", "☁️"),
        CropInfo("chilli", "Green Chilli", "ಹಸಿ ಮೆಣಸಿನಕಾಯಿ", "Green Chilli", "🌶️"),
        CropInfo("arecanut", "Arecanut (Betelnut)", "ಅಡಿಕೆ", "Arecanut(Betelnut/Supari)", "🌴"),
        CropInfo("coconut", "Coconut", "ತೆಂಗಿನಕಾಯಿ", "Coconut", "🥥")
    )

    fun findDistrict(id: String): DistrictInfo =
        districts.firstOrNull { it.id == id } ?: districts.first()

    fun findTaluk(district: DistrictInfo, talukId: String): TalukLocation =
        district.taluks.firstOrNull { it.id == talukId } ?: district.taluks.first()

    fun findCrop(id: String): CropInfo =
        crops.firstOrNull { it.id == id } ?: crops.first()

    fun findNearestDistrictAndTaluk(latitude: Double, longitude: Double): Pair<DistrictInfo, TalukLocation> {
        var bestDistrict = districts.first()
        var bestTaluk = bestDistrict.taluks.first()
        var bestDistSq = Double.MAX_VALUE
        for (district in districts) {
            for (taluk in district.taluks) {
                val dLat = taluk.latitude - latitude
                val dLon = taluk.longitude - longitude
                val distSq = dLat * dLat + dLon * dLon
                if (distSq < bestDistSq) {
                    bestDistSq = distSq
                    bestDistrict = district
                    bestTaluk = taluk
                }
            }
        }
        return bestDistrict to bestTaluk
    }
}
