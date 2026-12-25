package lang.c.parse;

import lang.*;
import lang.c.*;

public class Term extends CParseRule {
	// term ::= factor
	CParseRule term;

	public Term(CParseContext pcx) {
		super("Term");
		setBNF("Term ::= Factor { TermMult | TermDiv}");
	}

	public static boolean isFirst(CToken tk) {
		return Factor.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CParseRule factor = null, list = null;
		factor = new Factor(pcx);
		factor.parse(pcx);
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		while (true) {
			if (TermMult.isFirst(tk)) {
				list = new TermMult(pcx, factor);
				list.parse(pcx);
				factor = list;
			} else if (TermDiv.isFirst(tk)) {
				list = new TermDiv(pcx, factor);
				list.parse(pcx);
				factor = list;
			} else {
				break;
			}
			tk = ct.getCurrentToken(pcx);
		}
		term = factor;
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (term != null) {
			term.semanticCheck(pcx);
			this.setCType(term.getCType()); // factor の型をそのままコピー
			this.setConstant(term.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (term != null) {
			term.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
