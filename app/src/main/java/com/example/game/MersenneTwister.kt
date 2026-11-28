package com.example.game

import java.security.SecureRandom

/**
 * Standard 32-bit Mersenne Twister (MT19937) PRNG for unbiased dice rolls,
 * matching the fair dice randomness approach of mort3za/ludo.
 */
class MersenneTwister(seed: Int = defaultSeed()) {

    private val mt = IntArray(N)
    private var mti = N + 1

    init {
        initGenrand(seed)
    }

    private fun initGenrand(seed: Int) {
        mt[0] = seed
        for (i in 1 until N) {
            val prev = mt[i - 1]
            mt[i] = 1812433253 * (prev xor (prev ushr 30)) + i
        }
        mti = N
    }

    fun nextInt32(): Int {
        var y: Int
        if (mti >= N) {
            var kk = 0
            while (kk < N - M) {
                y = (mt[kk] and UPPER_MASK) or (mt[kk + 1] and LOWER_MASK)
                mt[kk] = mt[kk + M] xor (y ushr 1) xor MAG01[y and 0x1]
                kk++
            }
            while (kk < N - 1) {
                y = (mt[kk] and UPPER_MASK) or (mt[kk + 1] and LOWER_MASK)
                mt[kk] = mt[kk + (M - N)] xor (y ushr 1) xor MAG01[y and 0x1]
                kk++
            }
            y = (mt[N - 1] and UPPER_MASK) or (mt[0] and LOWER_MASK)
            mt[N - 1] = mt[M - 1] xor (y ushr 1) xor MAG01[y and 0x1]
            mti = 0
        }

        y = mt[mti++]
        y = y xor (y ushr 11)
        y = y xor ((y shl 7) and 0x9d2c5680.toInt())
        y = y xor ((y shl 15) and 0xefc60000.toInt())
        y = y xor (y ushr 18)
        return y
    }

    /**
     * Unbiased integer in [0, bound) using rejection sampling over 31-bit unsigned values.
     */
    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        val limit = Int.MAX_VALUE - (Int.MAX_VALUE % bound)
        var r: Int
        do {
            r = nextInt32() ushr 1
        } while (r >= limit)
        return r % bound
    }

    /**
     * Returns a fair dice face in 1..6.
     */
    fun rollDice(): Int = nextInt(6) + 1

    companion object {
        private const val N = 624
        private const val M = 397
        private const val MATRIX_A = 0x9908b0df.toInt()
        private const val UPPER_MASK = 0x80000000.toInt()
        private const val LOWER_MASK = 0x7fffffff
        private val MAG01 = intArrayOf(0, MATRIX_A)

        private fun defaultSeed(): Int {
            val sr = SecureRandom()
            return sr.nextInt() xor (System.nanoTime().toInt())
        }
    }
}
