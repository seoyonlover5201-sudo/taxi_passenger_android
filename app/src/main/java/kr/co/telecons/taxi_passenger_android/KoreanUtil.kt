package kr.co.telecons.taxi_passenger_android

class KoreanUtil {
    companion object {
        private val CHOSUNG = charArrayOf(
            0x3131.toChar(),    // ㄱ
            0x3132.toChar(),    // ㄲ
            0x3134.toChar(),    // ㄴ
            0x3137.toChar(),    // ㄷ
            0x3138.toChar(),    // ㄸ
            0x3139.toChar(),    // ㄹ
            0x3141.toChar(),    // ㅁ
            0x3142.toChar(),    // ㅂ
            0x3143.toChar(),    // ㅃ
            0x3145.toChar(),    // ㅅ
            0x3146.toChar(),    // ㅆ
            0x3147.toChar(),    // ㅇ
            0x3148.toChar(),    // ㅈ
            0x3149.toChar(),    // ㅉ
            0x314a.toChar(),    // ㅊ
            0x314b.toChar(),    // ㅋ
            0x314c.toChar(),    // ㅌ
            0x314d.toChar(),    // ㅍ
            0x314e.toChar()     // ㅎ
        )

        private val JWUNGSUNG = charArrayOf(
            0x314f.toChar(),    // ㅏ
            0x3150.toChar(),    // ㅐ
            0x3151.toChar(),    // ㅑ
            0x3152.toChar(),    // ㅒ
            0x3153.toChar(),    // ㅓ
            0x3154.toChar(),    // ㅔ
            0x3155.toChar(),    // ㅕ
            0x3156.toChar(),    // ㅖ
            0x3157.toChar(),    // ㅗ
            0x3158.toChar(),    // ㅘ
            0x3159.toChar(),    // ㅙ
            0x315a.toChar(),    // ㅚ
            0x315b.toChar(),    // ㅛ
            0x315c.toChar(),    // ㅜ
            0x315d.toChar(),    // ㅝ
            0x315e.toChar(),    // ㅞ
            0x315f.toChar(),    // ㅟ
            0x3160.toChar(),    // ㅠ
            0x3161.toChar(),    // ㅡ
            0x3162.toChar(),    // ㅢ
            0x3163.toChar()     // ㅣ
        )

        private val JAUM_SYLLABEL = arrayOf(
            "ㄱ",
            "ㄲ",
            "ㄴ",
            "ㄷ",
            "ㄸ",
            "ㄹ",
            "ㅁ",
            "ㅂ",
            "ㅃ",
            "ㅅ",
            "ㅆ",
            "ㅇ",
            "ㅈ",
            "ㅉ",
            "ㅊ",
            "ㅋ",
            "ㅌ",
            "ㅍ",
            "ㅎ"
        )
        private val JAUM_COMPATIVILITY = arrayOf(
            "ㄱ",
            "ㄲ",
            "",
            "ㄴ",
            "",
            "",
            "ㄷ",
            "ㄸ",
            "ㄹ",
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            "ㅁ",
            "ㅂ",
            "ㅃ",
            "",
            "ㅅ",
            "ㅆ",
            "ㅇ",
            "ㅈ",
            "ㅉ",
            "ㅊ",
            "ㅋ",
            "ㅌ",
            "ㅍ",
            "ㅎ"
        )

        /**
         * Finding initial jaum
         *
         * @param in CodePoint for finding jaum
         * @return initial jaum if code point is hangul, uppercase character if code point is english, # if other code point
         */
        fun getJaum(intCodePoint: Int): String {
            // 조합 한글
            var c = 44032 // 0xAC00 가
            for (i in 0..18) {
                if (c <= intCodePoint && intCodePoint < c + 588) {
                    return JAUM_SYLLABEL[i]
                }
                c += 588
            }

            // 한글 자모 (맥에서 쓰는 방식)
            c = 4352
            for (i in 0..18) {
                if (c == intCodePoint) {
                    return JAUM_SYLLABEL[i]
                }
                c += 1
            }

            // 한글 자모
            c = 12593
            for (i in 0..29) {
                if (c == intCodePoint) {
                    return JAUM_COMPATIVILITY[i]
                }
                c += 1
            }

            // 영어
            c = 65
            for (i in 0..25) {
                if (c == intCodePoint || c + 32 == intCodePoint) {
                    return c.toChar().toString()
                }
                c++
            }

            // 숫자
            c = 48
            for (i in 0..9) {
                if (c == intCodePoint) {
                    return intCodePoint.toChar().toString()
                }
                c++
            }

            // 그 외
            return "#"
        }

        /**
         * Finding first jaum
         *
         * @param in text for finding first jaum
         * @return
         */
        fun getFirstJaum(str: String): String {
            return getJaum(str.codePointAt(0))
        }

        /**
         * Finding all jaum
         *
         * @param in text for finding all jaum
         * @return
         */
        fun getAllJaum(str: String): String {
            val sb = StringBuilder()
            var i = 0
            val l = str.length
            while (i < l) {
                sb.append(getJaum(str.codePointAt(i)))
                i++
            }
            return sb.toString()
        }

        /**
         * Converting NFD String to NFC String
         *
         * This function find NFD String in input string and convert it to NFC string.
         *
         * NFD (Normalization Form Canonical Decomposition) is used in MacOS
         * NFC (Normalization Form Canonical Composition) is used in Windows and Linux
         *
         * @param in
         * @return
         */
        fun convertNFDToNFC(str: String): String {
            val sb = StringBuilder()
            var i = 0
            val l = str.length
            while (i < l) {
                var codePoint = str.codePointAt(i)
                // 초성
                if (4352 <= codePoint && codePoint <= 4370) {
                    var nfcCodePoint = 44032 + (codePoint - 4352) * 588
                    codePoint = str.codePointAt(++i)
                    // 중성
                    if (4449 <= codePoint && codePoint <= 4469) {
                        nfcCodePoint += (codePoint - 4449) * 28
                        codePoint = str.codePointAt(++i)
                        // 종성
                        if (4520 <= codePoint && codePoint <= 4546) {
                            nfcCodePoint += codePoint - 4519
                        }
                    } else {
                        nfcCodePoint = codePoint - 4352 + 12593
                    }
                    sb.append(Character.toString(nfcCodePoint.toChar()))
                } else {
                    sb.append(Character.toString(codePoint.toChar()))
                }
                i++
            }
            return sb.toString()
        }

        /**
         * if input code point is Hangul, return true
         *
         * @param codePoint
         * @return
         */
        fun isHangulCodePoint(codePoint: Int): Boolean {
            return codePoint in 44032..55203 || codePoint in 12593..12643 || codePoint in 4352..4607
        }

        /**
         * if Hangul is found in input string, return true.
         *
         * @param in
         * @return
         */
        fun isContainsHangul(str: String): Boolean {
            var i = 0
            val l = str.length
            while (i < l) {
                if (isHangulCodePoint(str.codePointAt(i))) {
                    return true
                }
                i++
            }
            return false
        }

        fun getComleteWord(targetValue: String, firstValue: String, secondValue: String?): String {
            try {
                val lastName = targetValue[targetValue.length - 1]

                if (lastName.code < 0xAC00 || lastName.code > 0xD7A3) {
                    return targetValue
                }
                val seletedValue =
                    if ((lastName.code - 0xAC00) % 28 > 0) firstValue else secondValue!!
                return targetValue + seletedValue
            }catch (e: Exception) {
                return targetValue
            }
        }

        fun isCompleteWord(str: String) : Boolean {
            var result = false
            for (i in str.indices) {
                val ch = str[i]
                if(isChoSung(ch) || isJwungSung(ch)) {
                    result = false
                    break
                } else {
                    result = true
                }
            }
            return result
        }

        private fun isChoSung(c: Char): Boolean {
            var result = false
            for (i in CHOSUNG.indices) {
                if (CHOSUNG[i] == c) {
                    result = true
                    break
                }
            }
            return result
        }

        private fun isJwungSung(c: Char): Boolean {
            var result = false
            for (i in JWUNGSUNG.indices) {
                if (JWUNGSUNG[i] == c) {
                    result = true
                    break
                }
            }
            return result
        }
    }
}