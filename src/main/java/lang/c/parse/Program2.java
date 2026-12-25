package lang.c.parse;

import lang.*;
import lang.c.*;

public class Program2 extends CParseRule {
	// program ::= expression EOF
	CParseRule condition;

	public Program2(CParseContext pcx) {
		super("Program2");
		setBNF("Program2 ::= Condition EOF");
	}

	public static boolean isFirst(CToken tk) {
		return Condition.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		condition = new Condition(pcx);
		condition.parse(pcx);
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (tk.getType() != CToken.TK_EOF) {
			pcx.recoverableError(tk.toExplainString() + "プログラムの最後に不要なトークンがあります");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (condition != null) {
			condition.semanticCheck(pcx);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		if (condition != null) {
			cgc.printStartComment(getBNF(getId()));
			cgc.printInstCodeGen("", ".= 0x0100", "Program2: 開始番地");
			cgc.printInstCodeGen("", "JMP __START", "Program2: __START に飛ぶ");
			// ここには将来、変数宣言に対するコード生成が必要
			cgc.printLabel("i_a: .word 100", "整数型変数");
			cgc.printLabel("i_b: .word 200", "整数型変数");
			cgc.printLabel("i_c: .word 250", "整数型変数");
			cgc.printLabel("ip_d: .word 0x0103", "ポインタ型変数");
			cgc.printLabel("ip_e: .word 0x0109", "ポインタ型変数");
			cgc.printLabel("ia_f: .blkw 4", "整数型配列 要素数４");
			cgc.printLabel("ipa_g: .blkw 4", "ポインタ型配列 要素数４");
			cgc.printLabel("c_h: .word 400", "定数");
			cgc.printLabel("__START:", "Program: ここから開始");
			cgc.printInstCodeGen("", "MOV #0x1000, SP", "Program: SP 初期化");
			cgc.printInstCodeGen("", "MOV #0xFFE0, R1", ";; input i_a");
			cgc.printInstCodeGen("", "MOV #i_a, R0", ";; input i_a");
			cgc.printInstCodeGen("", "MOV (R1), (R0)", ";; input i_a");
			// program コード本体
			condition.codeGen(pcx);
			// program 最後コード
			cgc.printPopCodeGen("", "R0", "Program2: condition 結果を R0 に取り出す (計算結果確認用)");
			cgc.printInstCodeGen("", "HLT\t", "Program:");
			cgc.printInstCodeGen("", ".end\t", "Program:");
			cgc.printCompleteComment(getBNF(getId()));
		}
	}
}
