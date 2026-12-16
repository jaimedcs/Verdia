package com.verdia.app.data.local

import com.verdia.app.data.local.entity.PlantEntity
import com.verdia.app.domain.model.LightNeed

/** Catálogo inicial de plantas que se inserta en Room la primera vez que se abre la app. */
object SeedData {
    val plants = listOf(
        PlantEntity(1, "Monstera", "Monstera deliciosa", "Interior", "🌿",
            "Planta tropical de hojas grandes y perforadas. Crece rápido con luz indirecta abundante y agradece que limpies sus hojas con un paño húmedo.",
            LightNeed.MEDIUM, 7, 1, "18–27 °C", false),
        PlantEntity(2, "Pothos", "Epipremnum aureum", "Interior", "🍃",
            "Trepadora casi indestructible. Tolera poca luz y avisa cuando tiene sed porque sus hojas se descuelgan.",
            LightNeed.LOW, 7, 1, "15–29 °C", false),
        PlantEntity(3, "Sansevieria", "Dracaena trifasciata", "Interior", "🌴",
            "También llamada lengua de suegra. Aguanta semanas sin riego y purifica el aire. Ideal para principiantes.",
            LightNeed.LOW, 14, 1, "15–30 °C", false),
        PlantEntity(4, "Ficus lyrata", "Ficus lyrata", "Interior", "🌳",
            "Árbol de interior con hojas en forma de violín. Odia los cambios de sitio y las corrientes de aire.",
            LightNeed.MEDIUM, 7, 3, "16–24 °C", false),
        PlantEntity(5, "Calathea", "Goeppertia orbifolia", "Interior", "🌱",
            "Hojas decorativas que se pliegan por la noche. Necesita humedad alta y agua sin cal.",
            LightNeed.LOW, 4, 3, "18–24 °C", true),
        PlantEntity(6, "Helecho de Boston", "Nephrolepis exaltata", "Interior", "🌾",
            "Frondas arqueadas y frondosas. Mantén el sustrato siempre algo húmedo y pulveriza sus hojas.",
            LightNeed.MEDIUM, 3, 2, "16–24 °C", true),
        PlantEntity(7, "Aloe vera", "Aloe barbadensis", "Suculentas", "🌵",
            "Suculenta medicinal cuyo gel calma quemaduras. Riega solo cuando el sustrato esté totalmente seco.",
            LightNeed.HIGH, 14, 1, "13–27 °C", false),
        PlantEntity(8, "Echeveria", "Echeveria elegans", "Suculentas", "🌸",
            "Roseta compacta de tonos azulados. Necesita mucho sol para no estirarse.",
            LightNeed.HIGH, 12, 1, "10–30 °C", true),
        PlantEntity(9, "Cactus de Navidad", "Schlumbergera truncata", "Suculentas", "🎄",
            "Cactus epífito que florece en invierno. Prefiere luz filtrada y algo más de agua que otros cactus.",
            LightNeed.MEDIUM, 9, 2, "15–24 °C", true),
        PlantEntity(10, "Jade", "Crassula ovata", "Suculentas", "💚",
            "Árbol de la abundancia. Tallos gruesos, hojas carnosas y gran longevidad.",
            LightNeed.HIGH, 14, 1, "10–24 °C", false),
        PlantEntity(11, "Albahaca", "Ocimum basilicum", "Aromáticas", "🌿",
            "Imprescindible en la cocina. Pinza las flores para que siga produciendo hojas.",
            LightNeed.HIGH, 2, 2, "18–30 °C", true),
        PlantEntity(12, "Romero", "Salvia rosmarinus", "Aromáticas", "🌲",
            "Aromática mediterránea muy resistente a la sequía. Le encanta el sol directo.",
            LightNeed.HIGH, 7, 1, "5–30 °C", true),
        PlantEntity(13, "Menta", "Mentha spicata", "Aromáticas", "🍀",
            "Crece con mucha fuerza: mejor en maceta propia. Necesita riegos frecuentes.",
            LightNeed.MEDIUM, 2, 1, "15–25 °C", false),
        PlantEntity(14, "Lavanda", "Lavandula angustifolia", "Exterior", "💜",
            "Flores moradas muy aromáticas que atraen polinizadores. Pide sol y poco riego.",
            LightNeed.HIGH, 7, 2, "5–30 °C", false),
        PlantEntity(15, "Geranio", "Pelargonium hortorum", "Exterior", "🌺",
            "Clásico de balcón con floración casi todo el año. Retira las flores secas.",
            LightNeed.HIGH, 3, 1, "10–28 °C", false),
        PlantEntity(16, "Buganvilla", "Bougainvillea glabra", "Exterior", "🌼",
            "Trepadora de brácteas intensas. Florece más cuanto más sol recibe.",
            LightNeed.HIGH, 5, 2, "10–35 °C", true)
    )
}
