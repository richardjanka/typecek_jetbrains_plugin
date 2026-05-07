package sk.typecek.jetbrains.lang

import com.intellij.testFramework.ParsingTestCase

class TypecekParserTest : ParsingTestCase("parser", "tc", TypecekParserDefinition()) {
    override fun getTestDataPath(): String = "src/test/resources/testData"
    override fun skipSpaces(): Boolean = false
    override fun includeRanges(): Boolean = false

    fun testIfBlock() = doTest(true)
    fun testForBlock() = doTest(true)
    fun testNestedBlocks() = doTest(true)
    fun testUnclosedBlock() = doTest(true)
    fun testMismatchedBlock() = doTest(true)
    fun testImportTag() = doTest(true)
    fun testPartialTag() = doTest(true)
    fun testCommentTag() = doTest(true)
    fun testRawOutput() = doTest(true)
    fun testDottedExpression() = doTest(true)
}
