package lang.c.parse;

import lang.*;
import lang.c.*;

public class Condition extends CParseRule {
	// Condition ::= ConditionTerm { ConditionOr }
	private CParseRule condition;

	public Condition(CParseContext pcx) {
		super("Condition");
		setBNF("Condition ::= ConditionTerm { ConditionOr }");
	}

	public static boolean isFirst(CToken tk) {
		return ConditionTerm.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ず isFirst() が満たされている
		CParseRule term = new ConditionTerm(pcx);
		term.parse(pcx);
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		while (ConditionOr.isFirst(tk)) {
			term = new ConditionOr(pcx, term);
			term.parse(pcx);
			tk = ct.getCurrentToken(pcx);
		}
		condition = term;
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (condition != null) {
			condition.semanticCheck(pcx);
			this.setCType(condition.getCType()); // OR/AND/NOT の結果型をそのままコピー
			this.setConstant(condition.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (condition != null) {
			condition.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
