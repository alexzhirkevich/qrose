package io.github.alexzhirkevich.qrose.oned

import io.github.alexzhirkevich.qrose.QroseEncoders
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BarcodeEncoderTest {
    @Test
    fun upceExpandsAllProductDigits() {
        assertEquals("042100005264", convertUPCEtoUPCA("04252614"))
        assertEquals("012300000451", convertUPCEtoUPCA("01234531"))
        val encoder = QroseEncoders.UPCE()
        assertContentEquals(encoder.encode("04252614"), encoder.encode("0425261"))
        assertContentEquals(encoder.encode("01234531"), encoder.encode("0123453"))
    }

    @Test
    fun code128HonorsForcedSetWithDefaultOptions() {
        for (set in Code128Type.entries) {
            val expected = QroseEncoders.Code128(compact = false, forceCodeSet = set)
            val encoder = QroseEncoders.Code128(forceCodeSet = set)
            assertContentEquals(expected.encode("123456"), encoder.encode("123456"))
        }
    }

    @Test
    fun code93IncludesCheckSymbolsAndTerminationBar() {
        val encoder = QroseEncoders.Code93()
        fun bars(data: String) = encoder.encode(data).joinToString("") { if (it) "1" else "0" }

        assertEquals("1010111101101010001101001001101000101011001001000110101010111101", bars("ABC"))
        assertEquals("1010111101001100101101010001110101101101010001011011001001101101010111101", bars("a!"))
    }

    @Test
    fun code93ChecksLengthAfterExpandingAscii() {
        val encoder = QroseEncoders.Code93()
        assertEquals(757, encoder.encode("a".repeat(40)).size)
        assertFailsWith<IllegalArgumentException> { encoder.encode("a".repeat(41)) }
    }
}
