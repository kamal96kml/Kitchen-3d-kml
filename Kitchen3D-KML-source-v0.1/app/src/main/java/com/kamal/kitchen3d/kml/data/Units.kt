package com.kamal.kitchen3d.kml.data

/** Unit-aware display: designs are stored in cm; mm shows one decimal, inch one decimal. */
object Units {
    fun format(cm: Double, unit: LengthUnit): String = when (unit) {
        LengthUnit.CM -> trim(cm) + " cm"
        LengthUnit.MM -> "%.1f".format(java.util.Locale.US, cm * 10.0) + " mm"
        LengthUnit.INCH -> "%.1f".format(java.util.Locale.US, cm / 2.54) + " in"
    }

    private fun trim(v: Double): String =
        if (v == Math.floor(v)) v.toLong().toString() else "%.1f".format(java.util.Locale.US, v)
}
