package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConditionAnd extends CParseRule {
	// ConditionAnd ::= AND ConditionNot
	private CToken op;
	private CParseRule left, right;

	public ConditionAnd(CParseContext pcx, CParseRule left) {
		super("ConditionAnd");
		this.left = left;
		setBNF("ConditionAnd ::= AND ConditionNot");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_AND;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ず isFirst() が満たされている
		CTokenizer ct = pcx.getTokenizer();
		op = ct.getCurrentToken(pcx); // '&&'
		CToken tk = ct.getNextToken(pcx); // 右オペランドの先頭
		if (ConditionNot.isFirst(tk)) {
			right = new ConditionNot(pcx);
			right.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": '&&' の後ろには ConditionNot が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (left != null && right != null) {
			left.semanticCheck(pcx);
			right.semanticCheck(pcx);
			int lt = left.getCType().getType();
			int rt = right.getCType().getType();
			if (lt != CType.T_bool || rt != CType.T_bool) {
				pcx.warning(op + ": '&&' の両辺は bool 型でなければなりません");
			}
			this.setCType(CType.getCType(CType.T_bool));
			this.setConstant(true);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		if (left != null && right != null) {
			cgc.printStartComment(getBNF(getId()));
			left.codeGen(pcx);
			right.codeGen(pcx);
			cgc.printPopCodeGen("", "R0", "ConditionAnd: 右辺の値を取り出す");
			cgc.printPopCodeGen("", "R1", "ConditionAnd: 左辺の値を取り出す");
			cgc.printInstCodeGen("", "AND R1, R0", "ConditionAnd: R1 && R0 を計算");
			cgc.printPushCodeGen("", "R0", "ConditionAnd: 結果を積む");
			cgc.printCompleteComment(getBNF(getId()));
		}
	}
}
