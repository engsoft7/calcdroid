package io.github.engsoft7.calcdroid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PastedNumbersTest {

    @Test
    fun copiarEColarDevolveOMesmoNumero() {
        for (sep in listOf(',', '.')) {
            for (raw in listOf("0.125", "12.345", "1234.5", "-0.001", "1.5E+12", "1.25E-13", "2*3.125+1")) {
                assertEquals("$raw com $sep", raw, sanitizePasted(copyText(raw, sep), sep))
            }
        }
        assertEquals("12,345", copyText("12.345", ','))
    }

    @Test
    fun zeroPontoNaoEMilhar() {
        assertEquals("0.125", sanitizePasted("0.125", ','))
        assertEquals("10.125", sanitizePasted("10,125", ','))
        assertEquals("12500", sanitizePasted("12.500", ','))
        assertEquals("0.125*1.500", sanitizePasted("0.125*1.500", ','))
    }

    @Test
    fun notacaoCientificaDeOutroApp() {
        assertEquals("1.5E+12", sanitizePasted("1.5e+12", '.'))
        assertEquals("2E3", sanitizePasted("2e3"))
        // Sem número depois, continua sendo a constante de Euler.
        assertEquals("2e", sanitizePasted("2e"))
        assertNull(sanitizePasted("E5"))
    }

    @Test
    fun memoriaDepoisDeUmValorMultiplica() {
        fun mr(expression: String, memory: Double) = CalcState(expression = expression, memory = memory).press("MR").expression
        assertEquals("5(3)", mr("5", 3.0))
        assertEquals("π(-3)", mr("π", -3.0))
        assertEquals("5!(-3)", mr("5!", -3.0))
        assertEquals("5+3", mr("5+", 3.0))
        assertEquals("√(-3", mr("√(", -3.0))
        assertEquals("π3", mr("π", 3.0))
    }

    @Test
    fun campoDeDinheiroEntendeMilhar() {
        assertEquals(10000.0, parseField("10.000", ',', money = true)!!, 0.0)
        assertEquals(-1500.0, parseField("-1.500", ',', money = true)!!, 0.0)
        assertEquals(10.5, parseField("10.50", ',', money = true)!!, 0.0)
        assertEquals(0.125, parseField("0.125", ',', money = true)!!, 0.0)
        assertEquals(1.5, parseField("1.500", '.', money = true)!!, 0.0)
        // Na taxa, 1.125 é um e pouco por cento.
        assertEquals(1.125, parseField("1.125", ',')!!, 0.0)
        assertEquals(1000000.0, parseField("1.000.000", ',')!!, 0.0)
    }

    @Test
    fun matrizSingularDeNumerosGrandesOuPequenos() {
        for (scale in listOf(1e-9, 1.0, 1e5, 1e9)) {
            val singular = Array(3) { i -> DoubleArray(3) { j -> (3 * i + j + 1) * scale } }
            assertNull("escala $scale", MatrixOps.inverse(singular))
            assertEquals(0.0, MatrixOps.determinant(singular), 0.0)
            assertNull(MatrixOps.solve(singular, doubleArrayOf(1.0, 2.0, 3.0)))
        }
        val small = arrayOf(doubleArrayOf(1e-13, 0.0), doubleArrayOf(0.0, 2e-13))
        assertNotNull(MatrixOps.inverse(small))
        assertNull(MatrixOps.inverse(arrayOf(doubleArrayOf(0.0, 0.0), doubleArrayOf(0.0, 0.0))))
    }
}
