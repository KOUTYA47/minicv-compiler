package lang.c;

import org.junit.Test;

import lang.c.testhelpter.CTokenizerTestHelper;

public class T12_21CTokenizerTest {

    private final CTokenizerTestHelper helper = new CTokenizerTestHelper();

    @Test
    public void functionKeywords() {
        String testString = """
                void f();
                func int f() { return 1; }
                call f();""";
        CToken[] expected = {
                new CToken(CToken.TK_VOID, 1, 1, "void"),
                new CToken(CToken.TK_IDENT, 1, 6, "f"),
                new CToken(CToken.TK_LPAR, 1, 7, "("),
                new CToken(CToken.TK_RPAR, 1, 8, ")"),
                new CToken(CToken.TK_SEMI, 1, 9, ";"),
                new CToken(CToken.TK_FUNC, 2, 1, "func"),
                new CToken(CToken.TK_INT, 2, 6, "int"),
                new CToken(CToken.TK_IDENT, 2, 10, "f"),
                new CToken(CToken.TK_LPAR, 2, 11, "("),
                new CToken(CToken.TK_RPAR, 2, 12, ")"),
                new CToken(CToken.TK_LCUR, 2, 14, "{"),
                new CToken(CToken.TK_RETURN, 2, 16, "return"),
                new CToken(CToken.TK_NUM, 2, 23, "1"),
                new CToken(CToken.TK_SEMI, 2, 24, ";"),
                new CToken(CToken.TK_RCUR, 2, 26, "}"),
                new CToken(CToken.TK_CALL, 3, 1, "call"),
                new CToken(CToken.TK_IDENT, 3, 6, "f"),
                new CToken(CToken.TK_LPAR, 3, 7, "("),
                new CToken(CToken.TK_RPAR, 3, 8, ")"),
                new CToken(CToken.TK_SEMI, 3, 9, ";"),
                new CToken(CToken.TK_EOF, 3, 10, "end_of_file")
        };
        helper.acceptList(testString, expected);
    }
}
