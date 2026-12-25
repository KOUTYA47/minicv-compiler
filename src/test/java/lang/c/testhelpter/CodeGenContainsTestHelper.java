package lang.c.testhelpter;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import org.junit.After;
import org.junit.Before;

import lang.FatalErrorException;
import lang.IOContext;
import lang.InputStreamForTest;
import lang.PrintStreamForTest;
import lang.c.CParseContext;
import lang.c.CParseRule;
import lang.c.CToken;
import lang.c.CTokenRule;
import lang.c.CTokenizer;

public class CodeGenContainsTestHelper<T extends CParseRule> {
    InputStreamForTest inputStream;
    PrintStreamForTest outputStream;
    PrintStreamForTest errorOutputStream;
    CTokenizer tokenizer;
    IOContext context;
    CParseContext cpContext;
    Class<T> c;
    Constructor<T> con;
    Method isFirst;

    public CodeGenContainsTestHelper(Class<T> c) {
        this.c = c;
        try {
            con = c.getConstructor(CParseContext.class);
            isFirst = c.getMethod("isFirst", CToken.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Before
    public void setUp() {
        inputStream = new InputStreamForTest();
        outputStream = new PrintStreamForTest(System.out);
        errorOutputStream = new PrintStreamForTest(System.err);
        context = new IOContext(inputStream, outputStream, errorOutputStream);
        tokenizer = new CTokenizer(new CTokenRule());
        cpContext = new CParseContext(context, tokenizer);
        cpContext.getCodeGenCommon().setTestVars(true);
    }

    @After
    public void tearDown() {
        inputStream = null;
        outputStream = null;
        errorOutputStream = null;
        tokenizer = null;
        context = null;
        cpContext = null;
    }

    public void resetEnvironment() {
        tearDown();
        setUp();
    }

    private final String opRule =
            "(MOV|CLR|ADD|SUB|CMP|OR|XOR|AND|BIT|ASL|ASR|LSL|LSR|ROL|ROR|JMP|RJP|BRN|BRZ|BRV|BRC|RBN|RBZ|JSR|RJS|SVC|RET|.word|.blkw)";

    LinkedList<String> normalize(LinkedList<String> data) {
        LinkedList<String> dataForValidate = new LinkedList<String>();
        for (String line : data) {
            String str = line.replaceAll("[ \t]*;.*$", "");
            str = str.replaceAll(opRule + "[ \t]", "$1_AABBCCDDEEFF_");
            str = str.replaceAll("^[ \t]+", "_____FIRSTBLANK_____");
            str = str.replaceAll("[ \t]+", "");
            str = str.replaceAll("_AABBCCDDEEFF_", " ");
            str = str.replaceAll("_____FIRSTBLANK_____(.+)$", "  $1");
            str = str.replaceAll("_____FIRSTBLANK_____$", "");
            if (str.length() == 0) {
                continue;
            }
            dataForValidate.add(str);
        }
        return dataForValidate;
    }

    public void checkCodeGenContains(String testData, String[] expected)
            throws FatalErrorException {
        resetEnvironment();
        inputStream.setInputString(testData);
        tokenizer.getNextToken(cpContext);
        T rule = null;
        try {
            rule = con.newInstance(cpContext);
            CToken tk = tokenizer.getCurrentToken(cpContext);
            if (!(boolean) isFirst.invoke(null, tk))
                fail("isFirst() is false.");
            rule.parse(cpContext);
            rule.semanticCheck(cpContext);
            rule.codeGen(cpContext);

            String errorOutput = errorOutputStream.getPrintBufferString();
            assertThat(errorOutput, is(""));

            List<String> outputBuffer = outputStream.getPrintBuffer();
            LinkedList<String> actual = normalize(new LinkedList<String>(outputBuffer));
            LinkedList<String> expectedList = normalize(new LinkedList<String>(Arrays.asList(expected)));

            int actualIndex = 0;
            for (String expect : expectedList) {
                boolean found = false;
                while (actualIndex < actual.size()) {
                    if (actual.get(actualIndex).equals(expect)) {
                        found = true;
                        actualIndex++;
                        break;
                    }
                    actualIndex++;
                }
                if (!found) {
                    fail("Expected line not found: " + expect + "\nActual: " + actual.toString());
                }
            }
        } catch (FatalErrorException fee) {
            fail("testData: \"" + testData + "\" is FatalError(). Error: " + errorOutputStream.getPrintBufferString());
            fee.printStackTrace();
        } catch (NullPointerException npe) {
            fail("testData: \"" + testData + "\" is NullPointerException(). Error: " + errorOutputStream.getPrintBufferString());
            npe.printStackTrace();
        } catch (Exception e) {
            fail("error: " + errorOutputStream.getPrintBufferString());
            e.printStackTrace();
        }
    }
}
