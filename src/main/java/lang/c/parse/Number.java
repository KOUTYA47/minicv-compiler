package lang.c.parse;

import lang.*;
import lang.c.*;

public class Number extends CParseRule {
	// number ::= NUM
	CToken num;

	public Number(CParseContext pcx) {
		super("Number");
		setBNF("Number ::= TK_NUM");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_NUM;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		num = tk;
		tk = ct.getNextToken(pcx);
	}

	public int getValue() {
		return num == null ? 0 : num.getIntValue();
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		this.setCType(CType.getCType(CType.T_int));
		this.setConstant(true);
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (num != null) {
			cgc.printPushCodeGen("", "#" + num.getText(), "Number: 数を積む");
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
