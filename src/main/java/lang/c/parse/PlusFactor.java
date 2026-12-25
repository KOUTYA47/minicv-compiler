package lang.c.parse;

import lang.*;
import lang.c.*;

public class PlusFactor extends CParseRule {
	// PlusFactor ::= Plus unsignedFactor
	CParseRule unsignedFactor;
	CToken op;

	public PlusFactor(CParseContext pcx) {
		super("PlusFactor");
		setBNF("PlusFactor ::= PLUS UnsignedFactor");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_PLUS;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		op = ct.getCurrentToken(pcx);
		// +の次の字句を読む
		CToken tk = ct.getNextToken(pcx);
		if (UnsignedFactor.isFirst(tk)) {
			unsignedFactor = new UnsignedFactor(pcx);
			unsignedFactor.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": '+' の後ろには UnsignedFactor が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (unsignedFactor != null) {
			unsignedFactor.semanticCheck(pcx);
			this.setCType(unsignedFactor.getCType()); // unsignedFactor の型をそのままコピー
			this.setConstant(unsignedFactor.isConstant()); // unsignedFactor は常に定数
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (unsignedFactor != null) {
			unsignedFactor.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
