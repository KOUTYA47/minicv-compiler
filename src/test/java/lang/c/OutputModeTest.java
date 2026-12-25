package lang.c;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.Test;

import lang.IOContext;

// 出力形式（通常 / --test-vars）と MUL, DIV の出力のテスト
public class OutputModeTest {
    ByteArrayOutputStream out;

    boolean compile(String testData, boolean testVars) {
        out = new ByteArrayOutputStream();
        IOContext context = new IOContext(new ByteArrayInputStream(testData.getBytes()),
                new PrintStream(out), new PrintStream(new ByteArrayOutputStream()));
        MiniCompilerImpl compiler = new MiniCompilerImpl();
        compiler.testVars = testVars;
        return compiler.compile(context);
    }

    @Test
    public void normal() {
        assertTrue(compile("func void main() { int a; input a; output a * 3 / 2; return; }", false));
        String asm = out.toString();
        assertFalse(asm.contains("i_a: .word 100")); // テスト用の変数は出さない
        assertTrue(asm.contains("\nMUL:"));
        assertTrue(asm.contains("\nDIV:"));
        assertTrue(asm.indexOf("\nDIV:") < asm.lastIndexOf(".end")); // .end より前に置く
    }

    @Test
    public void noRuntimeIfNotUsed() {
        assertTrue(compile("func void main() { int a; input a; output a + 1; return; }", false));
        assertFalse(out.toString().contains("\nMUL:"));
        assertFalse(out.toString().contains("\nDIV:"));
    }

    @Test
    public void testVars() {
        assertTrue(compile("func void main() { int a; input a; output a * 3; return; }", true));
        String asm = out.toString();
        assertTrue(asm.contains("i_a: .word 100"));
        assertTrue(asm.contains("JSR MUL"));
        assertFalse(asm.contains("\nMUL:")); // テスト用の形式では出さない
    }

    @Test
    public void recoverableErrorIsFailure() {
        // 定数への代入（意味解析の回復可能エラー）
        assertFalse(compile("const int C = 1; func void main() { C = 3; return; }", false));
    }
}
