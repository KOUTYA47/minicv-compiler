package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConditionPrimary extends CParseRule {
	// ConditionPrimary ::= Expression ConditionOp Expression
	private CParseRule conditionOp;

	public ConditionPrimary(CParseContext pcx) {
		super("ConditionPrimary");
		setBNF("ConditionPrimary ::= Expression ( conditionLT | conditionLE | conditionGT | conditionGE | conditionEQ | conditionNE )");
	}

	public static boolean isFirst(CToken tk) {
		// Condition の先頭トークン集合から単独の '+' を除外する（テスト仕様に合わせる）
		return tk.getType() != CToken.TK_PLUS && Expression.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ず isFirst() が満たされている
		Expression left = new Expression(pcx);
		left.parse(pcx);
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (ConditionLT.isFirst(tk)) {
			conditionOp = new ConditionLT(pcx, left);
		} else if (ConditionLE.isFirst(tk)) {
			conditionOp = new ConditionLE(pcx, left);
		} else if (ConditionGT.isFirst(tk)) {
			conditionOp = new ConditionGT(pcx, left);
		} else if (ConditionGE.isFirst(tk)) {
			conditionOp = new ConditionGE(pcx, left);
		} else if (ConditionEQ.isFirst(tk)) {
			conditionOp = new ConditionEQ(pcx, left);
		} else if (ConditionNE.isFirst(tk)) {
			conditionOp = new ConditionNE(pcx, left);
		} else {
			pcx.recoverableError(tk + ": 比較演算子が必要です");
		}
		if (conditionOp != null) {
			conditionOp.parse(pcx);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (conditionOp != null) {
			conditionOp.semanticCheck(pcx);
			this.setCType(conditionOp.getCType());
			this.setConstant(conditionOp.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (conditionOp != null) {
			conditionOp.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
