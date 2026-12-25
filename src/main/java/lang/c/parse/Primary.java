package lang.c.parse;

import lang.*;
import lang.c.*;

public class Primary extends CParseRule {
	// Primary ::= PrimaryMult | Variable
	CParseRule primary;

	public Primary(CParseContext pcx) {
		super("Primary");
		setBNF("Primary ::= PrimaryMult | Variable");
	}

	public static boolean isFirst(CToken tk) {
		return (PrimaryMult.isFirst(tk) || Variable.isFirst(tk));
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (PrimaryMult.isFirst(tk)) {
			primary = new PrimaryMult(pcx);
			primary.parse(pcx);
		} else if (Variable.isFirst(tk)) {
			primary = new Variable(pcx);
			primary.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": Primary には PrimaryMult か Variable が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (primary != null) {
			primary.semanticCheck(pcx);
			this.setCType(primary.getCType()); // primaryMult | variable の型をそのままコピー
			this.setConstant(primary.isConstant()); // そのまま定数もコピー
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (primary != null) {
			primary.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}

	public CParseRule gettr() {
		return primary;
	}

	public boolean isAddressable() {
		if (primary instanceof Variable) {
			return ((Variable) primary).isAddressable();
		}
		// PrimaryMult(*variable)は間接参照結果をさらにAddressToValueで
		// 間接参照する必要があるため、trueを返す
		return true;
	}
}
