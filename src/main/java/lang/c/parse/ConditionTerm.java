package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConditionTerm extends CParseRule {
	// ConditionTerm ::= ConditionNot { ConditionAnd }
	private CParseRule term;

	public ConditionTerm(CParseContext pcx) {
		super("ConditionTerm");
		setBNF("ConditionTerm ::= ConditionNot { ConditionAnd }");
	}

	public static boolean isFirst(CToken tk) {
		return ConditionNot.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ず isFirst() が満たされている
		CParseRule not = new ConditionNot(pcx);
		not.parse(pcx);
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		while (ConditionAnd.isFirst(tk)) {
			not = new ConditionAnd(pcx, not);
			not.parse(pcx);
			tk = ct.getCurrentToken(pcx);
		}
		term = not;
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (term != null) {
			term.semanticCheck(pcx);
			this.setCType(term.getCType()); // && の結果型をそのままコピー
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
