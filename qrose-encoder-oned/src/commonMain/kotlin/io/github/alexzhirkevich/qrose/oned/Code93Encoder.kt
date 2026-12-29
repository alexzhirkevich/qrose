package io.github.alexzhirkevich.qrose.oned

internal object Code93Encoder : BarcodeEncoder {
    // The last four symbols are shifts used to encode the rest of ASCII.
    private const val ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. \$/+%abcd"
    private const val START_STOP = 0x15E
    private val patterns = intArrayOf(
        0x114, 0x148, 0x144, 0x142, 0x128, 0x124, 0x122, 0x150, 0x112, 0x10A,
        0x1A8, 0x1A4, 0x1A2, 0x194, 0x192, 0x18A, 0x168, 0x164, 0x162, 0x134,
        0x11A, 0x158, 0x14C, 0x146, 0x12C, 0x116, 0x1B4, 0x1B2, 0x1AC, 0x1A6,
        0x196, 0x19A, 0x16C, 0x166, 0x136, 0x13A, 0x12E, 0x1D4, 0x1D2, 0x1CA,
        0x16E, 0x176, 0x1AE, 0x126, 0x1DA, 0x1D6, 0x132
    )

    override fun encode(data: String): BooleanArray {
        require(data.length <= 80) { "Code 93 accepts at most 80 symbols" }
        val symbols = expandAscii(data)
        require(symbols.length <= 80) { "Code 93 accepts at most 80 symbols after ASCII expansion" }

        val result = BooleanArray((symbols.length + 4) * 9 + 1)
        var position = 0
        fun write(pattern: Int) {
            for (bit in 8 downTo 0) {
                result[position++] = pattern and (1 shl bit) != 0
            }
        }

        write(START_STOP)
        for (symbol in symbols) write(patterns[ALPHABET.indexOf(symbol)])
        val c = checkSymbol(symbols, 20)
        val k = checkSymbol(symbols + ALPHABET[c], 15)
        write(patterns[c])
        write(patterns[k])
        write(START_STOP)
        result[position] = true
        return result
    }

    private fun checkSymbol(symbols: String, maxWeight: Int): Int {
        var sum = 0
        for (i in symbols.indices) {
            val weight = (symbols.lastIndex - i) % maxWeight + 1
            sum += ALPHABET.indexOf(symbols[i]) * weight
        }
        return sum % ALPHABET.length
    }

    private fun expandAscii(data: String) = buildString {
        for (ch in data) {
            when (ch) {
                in '0'..'9', in 'A'..'Z', '-', '.', ' ', '$', '/', '+', '%' -> append(ch)
                '\u0000' -> append("bU")
                in '\u0001'..'\u001a' -> append('a').append('A' + (ch - '\u0001'))
                in '\u001b'..'\u001f' -> append('b').append('A' + (ch - '\u001b'))
                in '!'..',' -> append('c').append('A' + (ch - '!'))
                ':' -> append("cZ")
                in ';'..'?' -> append('b').append('F' + (ch - ';'))
                '@' -> append("bV")
                in '['..'_' -> append('b').append('K' + (ch - '['))
                '`' -> append("bW")
                in 'a'..'z' -> append('d').append(ch.uppercaseChar())
                in '{'..'\u007f' -> append('b').append('P' + (ch - '{'))
                else -> throw IllegalArgumentException("Code 93 requires ASCII input")
            }
        }
    }
}