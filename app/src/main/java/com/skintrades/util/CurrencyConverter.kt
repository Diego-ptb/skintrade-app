package com.skintrades.util

/**
 * Utilidad para convertir precios de USD a CLP
 * Solo afecta la visualización en el frontend, no modifica los valores en el backend
 */
object CurrencyConverter {
    // Tasa de cambio USD a CLP (actualiza este valor según sea necesario)
    private const val USD_TO_CLP_RATE = 950.0

    /**
     * Convierte un precio de USD a CLP
     * @param usdPrice precio en dólares estadounidenses
     * @return precio en pesos chilenos
     */
    fun usdToClp(usdPrice: Double): Double {
        return usdPrice * USD_TO_CLP_RATE
    }

    /**
     * Convierte un precio de CLP a USD
     * @param clpPrice precio en pesos chilenos
     * @return precio en dólares estadounidenses
     */
    fun clpToUsd(clpPrice: Double): Double {
        return clpPrice / USD_TO_CLP_RATE
    }

    /**
     * Formatea un precio en CLP con el símbolo de moneda
     * @param usdPrice precio en dólares a convertir
     * @return string formateado, ej: "$950.000"
     */
    fun formatPriceInClp(usdPrice: Double): String {
        val clpPrice = usdToClp(usdPrice)
        return formatClp(clpPrice)
    }

    /**
     * Formatea un valor en CLP
     * @param clpPrice precio en pesos chilenos
     * @return string formateado, ej: "$950.000"
     */
    fun formatClp(clpPrice: Double): String {
        return "$${String.format("%,.0f", clpPrice).replace(",", ".")}"
    }

    /**
     * Formatea un precio en USD con el símbolo de moneda
     * @param usdPrice precio en dólares
     * @return string formateado, ej: "$1,000.00"
     */
    fun formatUsd(usdPrice: Double): String {
        return "$${String.format("%,.2f", usdPrice)}"
    }
}

