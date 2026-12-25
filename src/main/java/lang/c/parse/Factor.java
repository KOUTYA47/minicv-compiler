package lang.c.parse;

import lang.*;
import lang.c.*;

public class Factor extends CParseRule {
	// term ::= factor
	CParseRule factor;

	public Factor(CParseContext pcx) {
		super("Factor");
		setBNF("Factor ::= PlusFactor | MinusFactor | UnsignedFactor");
	}

	public static boolean isFirst(CToken tk) {
		return (PlusFactor.isFirst(tk) || MinusFactor.isFirst(tk) || UnsignedFactor.isFirst(tk));
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (PlusFactor.isFirst(tk)) {
			factor = new PlusFactor(pcx);
		} else if (MinusFactor.isFirst(tk)) {
			factor = new MinusFactor(pcx);
		} else if (UnsignedFactor.isFirst(tk)) {
			factor = new UnsignedFactor(pcx);
		} else {
			pcx.recoverableError(tk + ": Factor には PlusFactor または MinusFactor または UnsignedFactor が必要です");
		}
		if (factor != null) {
			factor.parse(pcx);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (factor != null) {
			factor.semanticCheck(pcx);
			this.setCType(factor.getCType()); // factor の型をそのままコピー
			this.setConstant(factor.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (factor != null) {
			factor.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
