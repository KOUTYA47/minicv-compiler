package lang.c.parse;

import lang.*;
import lang.c.*;

public class PrimaryMult extends CParseRule {
	// termMult ::= '*' factor
	CToken op;
	CParseRule primaryMult;

	public PrimaryMult(CParseContext pcx) {
		super("PrimaryMult");
		setBNF("PrimaryMult ::= TK_MULT Variable");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_MULT;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		op = ct.getCurrentToken(pcx);
		// '*'の次の字句を読む
		CToken tk = ct.getNextToken(pcx);
		if (Variable.isFirst(tk)) {
			primaryMult = new Variable(pcx);
			primaryMult.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": '*' の後ろには Variable が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		// 変数とポインタの型計算規則
		if (primaryMult == null)
			return;
		primaryMult.semanticCheck(pcx);
		int pm = primaryMult.getCType().getType();
		String pm_s = primaryMult.getCType().toString();
		if (pm != CType.T_pint) {
			pcx.warning("'*' の後ろは T_pint [" + pm_s + "] です");
		}
		this.setCType(CType.getCType(CType.T_int));
		this.setConstant(false);
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (primaryMult != null) {
			primaryMult.codeGen(pcx);
			String it = primaryMult.getCType().toString();
			String t = getCType().toString();
			cgc.printPopCodeGen("", "R0", "PrimaryMult: variableを取り出す:[" + it + "]");
			cgc.printPushCodeGen("", "(R0)", "PrimaryMult: 演算結果R0[" + t + "]を関節参照してスタックに積む");
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
