package com.example.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite

/**
 * Pure-Kotlin Version 3 (29x29) ECC-L Byte-mode QR Code Generator for store verification badges.
 * Produces standard QR codes scannable by Android cameras & QR readers (payload: PRIMOGENITA_BIZ:<id>).
 */
object QrCodeHelper {

    fun buildBusinessPayload(businessId: String): String =
        "PRIMOGENITA_BIZ:${businessId.trim().take(36)}"

    fun parseBusinessIdFromPayload(raw: String): String? {
        val clean = raw.trim()
        return when {
            clean.startsWith("PRIMOGENITA_BIZ:", ignoreCase = true) ->
                clean.substringAfter(":").trim().takeIf { it.isNotBlank() }
            clean.length in 3..40 && clean.none { it.isWhitespace() } -> clean
            else -> null
        }
    }

    // Standard QR Version 3-L (29x29): 55 data bytes, 15 ECC bytes
    private const val SIZE = 29
    private const val DATA_CODEWORDS = 55
    private const val ECC_CODEWORDS = 15

    fun generateMatrix(payload: String): Array<BooleanArray> {
        val bytes = payload.toByteArray(Charsets.UTF_8).take(53)
        val bits = ArrayList<Int>(DATA_CODEWORDS * 8)
        fun pushBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) bits.add((value ushr i) and 1)
        }
        // Byte mode = 0100
        pushBits(0b0100, 4)
        pushBits(bytes.size, 8)
        for (b in bytes) pushBits(b.toInt() and 0xFF, 8)
        val maxBits = DATA_CODEWORDS * 8
        val terminator = minOf(4, maxBits - bits.size)
        repeat(terminator) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)
        var padIndex = 0
        while (bits.size < maxBits) {
            pushBits(if (padIndex % 2 == 0) 0xEC else 0x11, 8)
            padIndex++
        }

        val data = IntArray(DATA_CODEWORDS) { idx ->
            var v = 0
            for (bit in 0 until 8) {
                v = (v shl 1) or bits[idx * 8 + bit]
            }
            v
        }
        val ecc = computeReedSolomon(data, ECC_CODEWORDS)
        val allBytes = data + ecc

        val modules = Array(SIZE) { BooleanArray(SIZE) }
        val isFunction = Array(SIZE) { BooleanArray(SIZE) }

        fun setFunc(r: Int, c: Int, black: Boolean) {
            if (r in 0 until SIZE && c in 0 until SIZE) {
                modules[r][c] = black
                isFunction[r][c] = true
            }
        }

        fun drawFinder(top: Int, left: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = top + dr
                    val c = left + dc
                    if (r !in 0 until SIZE || c !in 0 until SIZE) continue
                    val black = dr in 0..6 && dc in 0..6 &&
                        (dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4))
                    setFunc(r, c, black)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, SIZE - 7)
        drawFinder(SIZE - 7, 0)

        // Timing patterns
        for (i in 8 until SIZE - 8) {
            val b = i % 2 == 0
            setFunc(6, i, b)
            setFunc(i, 6, b)
        }

        // Version 3 alignment pattern at (22, 22)
        for (dr in -2..2) {
            for (dc in -2..2) {
                val black = kotlin.math.max(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                setFunc(22 + dr, 22 + dc, black)
            }
        }

        // Dark module
        setFunc(SIZE - 8, 8, true)

        // Reserve format areas
        for (i in 0..8) {
            if (!isFunction[8][i]) setFunc(8, i, false)
            if (!isFunction[i][8]) setFunc(i, 8, false)
        }
        for (i in 0 until 8) {
            setFunc(8, SIZE - 1 - i, false)
            if (i < 7) setFunc(SIZE - 1 - i, 8, false)
        }

        // Place data bits in zig-zag
        var bitIdx = 0
        val totalBits = allBytes.size * 8
        var up = true
        var col = SIZE - 1
        while (col > 0) {
            if (col == 6) col--
            for (step in 0 until SIZE) {
                val row = if (up) SIZE - 1 - step else step
                for (dx in 0..1) {
                    val c = col - dx
                    if (!isFunction[row][c]) {
                        val bit = if (bitIdx < totalBits) {
                            ((allBytes[bitIdx ushr 3] ushr (7 - (bitIdx and 7))) and 1) == 1
                        } else false
                        bitIdx++
                        // Mask pattern 0: (row + col) % 2 == 0
                        modules[row][c] = if ((row + c) % 2 == 0) !bit else bit
                    }
                }
            }
            up = !up
            col -= 2
        }

        // Format info for ECC L (01) + Mask 0 (000) -> BCH = 0x77C4 (111011111000100)
        val formatBits = 0b111011111000100
        for (i in 0 until 15) {
            val b = ((formatBits ushr i) and 1) == 1
            if (i < 6) setFunc(i, 8, b)
            else if (i < 8) setFunc(i + 1, 8, b)
            else setFunc(SIZE - 15 + i, 8, b)

            if (i < 8) setFunc(8, SIZE - 1 - i, b)
            else if (i < 9) setFunc(8, 15 - i, b)
            else setFunc(8, 14 - i, b)
        }
        return modules
    }

    private fun computeReedSolomon(data: IntArray, eccLen: Int): IntArray {
        val gen = IntArray(eccLen + 1)
        gen[0] = 1
        for (i in 0 until eccLen) {
            val root = gfPow(i)
            for (j in i + 1 downTo 1) {
                gen[j] = gen[j - 1] xor gfMul(gen[j], root)
            }
            gen[0] = gfMul(gen[0], root)
        }
        val rem = IntArray(eccLen)
        for (byte in data) {
            val factor = byte xor rem[0]
            System.arraycopy(rem, 1, rem, 0, eccLen - 1)
            rem[eccLen - 1] = 0
            for (i in 0 until eccLen) {
                rem[i] = rem[i] xor gfMul(gen[eccLen - 1 - i], factor)
            }
        }
        return rem
    }

    private val gfExp = IntArray(512).apply {
        var x = 1
        for (i in 0 until 255) {
            this[i] = x
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11D
        }
        for (i in 255 until 512) this[i] = this[i - 255]
    }
    private val gfLog = IntArray(256).apply {
        for (i in 0 until 255) this[gfExp[i]] = i
    }

    private fun gfPow(i: Int): Int = gfExp[i % 255]
    private fun gfMul(a: Int, b: Int): Int =
        if (a == 0 || b == 0) 0 else gfExp[gfLog[a] + gfLog[b]]
}

@Composable
fun BusinessQrCodeView(
    businessId: String,
    businessName: String,
    size: Dp = 180.dp,
    modifier: Modifier = Modifier
) {
    val payload = remember(businessId) { QrCodeHelper.buildBusinessPayload(businessId) }
    val matrix = remember(payload) { QrCodeHelper.generateMatrix(payload) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PureWhite)
            .border(1.dp, NavyDeep.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .background(PureWhite)
                .padding(8.dp)
        ) {
            Canvas(modifier = Modifier.size(size - 16.dp)) {
                val n = matrix.size
                val cell = this.size.minDimension / n
                for (r in 0 until n) {
                    for (c in 0 until n) {
                        if (matrix[r][c]) {
                            drawRect(
                                color = Color(0xFF0E233A),
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell + 0.5f, cell + 0.5f)
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = businessName,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF0E233A),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = payload,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF546375)
        )
    }
}
