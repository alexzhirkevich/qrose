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
}
