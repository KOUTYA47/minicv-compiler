package lang.c;

import org.junit.Test;

import lang.c.testhelpter.CTokenizerTestHelper;

public class T08_21CTokenizerTest {

    private final CTokenizerTestHelper helper = new CTokenizerTestHelper();

    @Test
    public void logicalOperators() {
        String testString = "||&&!|";
        CToken[] expected = {
                new CToken(CToken.TK_OR,   1, 1, "||"),
                new CToken(CToken.TK_AND,  1, 3, "&&"),
                new CToken(CToken.TK_NOT,  1, 5, "!"),
                new CToken(CToken.TK_ILL,  1, 6, "|"),
                new CToken(CToken.TK_EOF,  1, 7, "end_of_file")
        };
        helper.acceptList(testString, expected);
    }
}