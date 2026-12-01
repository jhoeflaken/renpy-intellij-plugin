package io.mayasoft.renpy.language

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.lexer.RenPyTypes

class RenPyBraceMatcherTest : BasePlatformTestCase() {

    fun testBracePairs() {
        val matcher = RenPyBraceMatcher()
        val pairs = matcher.pairs

        assertEquals(3, pairs.size)
        assertTrue(pairs.any { it.leftBraceType == RenPyTypes.LPAREN && it.rightBraceType == RenPyTypes.RPAREN })
        assertTrue(pairs.any { it.leftBraceType == RenPyTypes.LBRACKET && it.rightBraceType == RenPyTypes.RBRACKET })
        assertTrue(pairs.any { it.leftBraceType == RenPyTypes.LBRACE && it.rightBraceType == RenPyTypes.RBRACE })
    }

    fun testIsPairedBracesAllowedBeforeType() {
        val matcher = RenPyBraceMatcher()
        assertTrue(matcher.isPairedBracesAllowedBeforeType(RenPyTypes.LPAREN, null))
        assertTrue(matcher.isPairedBracesAllowedBeforeType(RenPyTypes.LPAREN, RenPyTypes.IDENTIFIER))
    }

    fun testGetCodeConstructStart() {
        val matcher = RenPyBraceMatcher()
        assertEquals(42, matcher.getCodeConstructStart(null, 42))
    }
}
