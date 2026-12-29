package io.github.alexzhirkevich.qrose.oned

import io.github.alexzhirkevich.qrose.QroseEncoders
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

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
}
