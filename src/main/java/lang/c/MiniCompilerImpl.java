package lang.c;

import lang.FatalErrorException;
import lang.RecoverableErrorException;
import lang.IOContext;
import lang.c.parse.Program;

public class MiniCompilerImpl {
    boolean testVars = false; // true: 単体テストの期待値に合わせた形式で出力する

    // エラー（回復可能エラーも含む）がなければ true を返す
    boolean compile(IOContext ioContext) {
        CTokenizer tknz = new CTokenizer(new CTokenRule());
        CParseContext pcx = new CParseContext(ioContext, tknz);
        pcx.getCodeGenCommon().setTestVars(testVars);
        try {
            CTokenizer ct = pcx.getTokenizer();
            CToken tk = ct.getNextToken(pcx);
            if (Program.isFirst(tk)) {
                CParseRule parseTree = new Program(pcx);
                parseTree.parse(pcx); // 構文解析
                if (pcx.hasNoError())
                    parseTree.semanticCheck(pcx); // 意味解析
                if (pcx.hasNoError())
                    parseTree.codeGen(pcx); // コード生成
                pcx.errorReport();
            } else {
                pcx.fatalError(tk.toExplainString() + "プログラムの先頭にゴミがあります");
            }
        } catch (RecoverableErrorException e) {
            // 既に pcx に記録済み。必要ならここで追加同期する。
            pcx.errorReport();
        } catch (FatalErrorException e) {
            e.printStackTrace();
            return false;
        }
        return pcx.hasNoError() && pcx.getRecoverableErrorNo() == 0;
    }
}

// package lang.c;
// import lang.FatalErrorException;
// import lang.IOContext;
// //import lang.c.parse.Program;
// import lang.c.parse.Program2;
// public class MiniCompilerImpl {
// void compile(IOContext ioContext) {
// CTokenizer tknz = new CTokenizer(new CTokenRule());
// CParseContext pcx = new CParseContext(ioContext, tknz);
// try {
// CTokenizer ct = pcx.getTokenizer();
// CToken tk = ct.getNextToken(pcx);
// /*
// if (Program.isFirst(tk)) {
// CParseRule parseTree = new Program(pcx); */
// if (Program2.isFirst(tk)) {
// CParseRule parseTree = new Program2(pcx);
// parseTree.parse(pcx); // 構文解析
// if (pcx.hasNoError()) parseTree.semanticCheck(pcx); // 意味解析
// if (pcx.hasNoError()) parseTree.codeGen(pcx); // コード生成
// pcx.errorReport();
// } else {
// pcx.fatalError(tk.toExplainString() + "プログラムの先頭にゴミがあります");
// }
// } catch (FatalErrorException e) {
// e.printStackTrace();
// }
// }
// }
