package lang.c.parse;

import lang.*;
import lang.c.*;

public class Array extends CParseRule {
	// Array ::= LBRA Expression RBRA
	CParseRule array;
	CToken lbra, rbra;

	public Array(CParseContext pcx) {
		super("Array");
		setBNF("Array ::= LBRA Expression RBRA ");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_LBRA;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CParseRule expression = null, list = null;
		CTokenizer ct = pcx.getTokenizer();
		lbra = ct.getCurrentToken(pcx);
		// +の次の字句を読む
		CToken tk = ct.getNextToken(pcx);
		if (Expression.isFirst(tk)) {
			list = new Expression(pcx);
			list.parse(pcx);
			expression = list;
		} else {
			pcx.recoverableError(tk + ": '[' の後ろには Expression が必要です");
		}
		tk = ct.getCurrentToken(pcx);
		if (tk.getType() == CToken.TK_RBRA) {
			ct.getNextToken(pcx);

		} else {
			pcx.warning(tk + "']' が最後まで見つかりませんでした");
		}

		array = expression;
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {

		if (array != null) {
			array.semanticCheck(pcx);
			int ai = array.getCType().getType();
			String ais = array.getCType().toString();
			if (ai != CType.T_int) {
				pcx.warning("'[' と ']' の間はT_int[" + ais + "]でなければなりません");
			}
			this.setCType(CType.getCType(CType.T_int));
			this.setConstant(false);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (array != null) {
			array.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}

	public CParseRule getIndexExpression() {
		return array;
	}
}
