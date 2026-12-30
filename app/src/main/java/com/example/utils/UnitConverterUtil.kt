package com.example.utils

enum class UnitCategory(val label: String, val units: List<ConversionUnit>) {
    LENGTH(
        "Length",
        listOf(
            ConversionUnit("m", "Meters", 1.0),
            ConversionUnit("km", "Kilometers", 1000.0),
            ConversionUnit("cm", "Centimeters", 0.01),
            ConversionUnit("mm", "Millimeters", 0.001),
            ConversionUnit("mi", "Miles", 1609.344),
            ConversionUnit("yd", "Yards", 0.9144),
            ConversionUnit("ft", "Feet", 0.3048),
            ConversionUnit("in", "Inches", 0.0254)
        )
    ),
    WEIGHT(
        "Weight",
        listOf(
            ConversionUnit("kg", "Kilograms", 1.0),
            ConversionUnit("g", "Grams", 0.001),
            ConversionUnit("mg", "Milligrams", 1e-6),
            ConversionUnit("lb", "Pounds", 0.45359237),
            ConversionUnit("oz", "Ounces", 0.028349523125),
            ConversionUnit("t", "Metric Tons", 1000.0)
        )
    ),
    TEMPERATURE(
        "Temp",
        listOf(
            ConversionUnit("°C", "Celsius", 1.0),
            ConversionUnit("°F", "Fahrenheit", 1.0),
            ConversionUnit("K", "Kelvin", 1.0)
        )
    ),
    VOLUME(
        "Volume",
        listOf(
            ConversionUnit("L", "Liters", 1.0),
            ConversionUnit("mL", "Milliliters", 0.001),
            ConversionUnit("gal", "US Gallons", 3.785411784),
            ConversionUnit("qt", "Quarts", 0.946352946),
            ConversionUnit("cup", "Cups", 0.2365882365),
            ConversionUnit("fl oz", "Fluid Oz", 0.02957352956)
        )
    ),
    AREA(
        "Area",
        listOf(
            ConversionUnit("m²", "Sq Meters", 1.0),
            ConversionUnit("km²", "Sq Kilometers", 1_000_000.0),
            ConversionUnit("ft²", "Sq Feet", 0.09290304),
            ConversionUnit("ac", "Acres", 4046.8564224),
            ConversionUnit("ha", "Hectares", 10_000.0)
        )
    ),
    SPEED(
        "Speed",
        listOf(
            ConversionUnit("m/s", "Meters/sec", 1.0),
            ConversionUnit("km/h", "Km/hour", 0.277777778),
            ConversionUnit("mph", "Miles/hour", 0.44704),
            ConversionUnit("kn", "Knots", 0.514444)
        )
    ),
    DATA(
        "Data",
        listOf(
            ConversionUnit("B", "Bytes", 1.0),
            ConversionUnit("KB", "Kilobytes", 1024.0),
            ConversionUnit("MB", "Megabytes", 1048576.0),
            ConversionUnit("GB", "Gigabytes", 1073741824.0),
            ConversionUnit("TB", "Terabytes", 1099511627776.0)
        )
    ),
    TIME(
        "Time",
        listOf(
            ConversionUnit("s", "Seconds", 1.0),
            ConversionUnit("min", "Minutes", 60.0),
            ConversionUnit("h", "Hours", 3600.0),
            ConversionUnit("d", "Days", 86400.0),
            ConversionUnit("wk", "Weeks", 604800.0)
        )
    )
}

data class ConversionUnit(
    val symbol: String,
    val name: String,
    val toBaseFactor: Double
)

object UnitConverterUtil {
    fun convert(value: Double, category: UnitCategory, from: ConversionUnit, to: ConversionUnit): Double {
        if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.symbol) {
                "°C" -> value
                "°F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            return when (to.symbol) {
                "°C" -> celsius
                "°F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> celsius
            }
        }
        val base = value * from.toBaseFactor
        return base / to.toBaseFactor
    }
}
