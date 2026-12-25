package lang.c;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.LinkedHashSet;

/**
 * CodeGen 出力用
 */
public class CodeGenCommon {
    private PrintStream output;
    private boolean testVars = false; // true: 単体テストの期待値に合わせた形式で出力する
    private LinkedHashSet<String> runtime = new LinkedHashSet<String>(); // 使われた MUL, DIV

    CodeGenCommon(PrintStream ps) {
        this.output = ps;
    }

    public void codeGenAll(String cl, CodeGenEntry[] cgeList) {
        printStartComment(cl);
        for (CodeGenEntry cge: cgeList) {
            output.println(cge.codeGen());
        }
        printCompleteComment(cl);
    }

    public void printStartComment(String cl) {
        comment(cl + " starts.");
    }
    public void printCompleteComment(String cl) {
        comment(cl + " complete.");
    }
    public void comment(String cl) {
        CodeGenEntry co = new CodeGenEntry(CodeGenEntry.COMMENT, cl);
        output.println(co.codeGen());
    }

    public void printPushCodeGen(String label, String op, String comment) {
        CodeGenEntry cge = new CodeGenEntry(CodeGenEntry.INST, label, "MOV "+op+", (SP)+", comment);
        printComment("\t\t\t; push " + op + "; SP(R6) は Stack Pointer");
        output.println(cge.codeGen());
    }

    public void printPopCodeGen(String label, String op, String comment) {
        CodeGenEntry cge = new CodeGenEntry(CodeGenEntry.INST, label, "MOV -(SP), "+op+" ", comment);
        printComment("\t\t\t; pop " + op + "; SP(R6) は Stack Pointer");
        output.println(cge.codeGen());
    }

    public void printInstCodeGen(String label, String op, String comment) {
        if (label != null && !label.isEmpty()) {
            CodeGenEntry lb = new CodeGenEntry(CodeGenEntry.LABEL, label, "");
            output.println(lb.codeGen());
            label = "";
        }
        CodeGenEntry cge = new CodeGenEntry(CodeGenEntry.INST, label, op, comment);
        output.println(cge.codeGen());
    }

    public void printLabel(String label, String comment) {
        CodeGenEntry cge = new CodeGenEntry(CodeGenEntry.LABEL, label, comment);
        output.println(cge.codeGen());
    }
    
    public void printComment(String comment) {
        CodeGenEntry cge = new CodeGenEntry(CodeGenEntry.COMMENT, comment);
        output.println(cge.codeGen());
    }

    public boolean isTestVars() {
        return testVars;
    }

    public void setTestVars(boolean testVars) {
        this.testVars = testVars;
    }

    public void requireRuntime(String name) {
        runtime.add(name);
    }

    // 使われた MUL, DIV のサブルーチンを resources から読んで出力する
    public void printRuntime() {
        if (testVars) {
            return; // テストの期待値には含まれないので出さない
        }
        for (String name : runtime) {
            try (InputStream in = getClass().getResourceAsStream("/lang/c/runtime/" + name + ".s")) {
                output.print(new String(in.readAllBytes(), "UTF-8"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
