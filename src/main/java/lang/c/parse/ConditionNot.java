package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConditionNot extends CParseRule {
	// ConditionNot ::= NOT ConditionNot | ConditionFactor
	private CParseRule operand;
	private CParseRule conditionFactor;
	private CToken op;

	public ConditionNot(CParseContext pcx) {
		super("ConditionNot");
		setBNF("ConditionNot ::= NOT ConditionNot | ConditionFactor");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_NOT || ConditionFactor.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ず isFirst() が満たされている
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (tk.getType() == CToken.TK_NOT) {
			op = tk;
			tk = ct.getNextToken(pcx);
			if (!ConditionNot.isFirst(tk)) {
				pcx.recoverableError(tk + ": '!' の後ろには ConditionNot か ConditionFactor が必要です");
			}
			operand = new ConditionNot(pcx);
			operand.parse(pcx);
		} else if (ConditionFactor.isFirst(tk)) {
			conditionFactor = new ConditionFactor(pcx);
			conditionFactor.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": ConditionNot の先頭に不正なトークンです");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (operand != null) {
			operand.semanticCheck(pcx);
			if (operand.getCType().getType() != CType.T_bool) {
				pcx.warning(op + ": '!' のオペランドは bool 型でなければなりません");
			}
			this.setCType(CType.getCType(CType.T_bool));
			this.setConstant(true);
		} else if (conditionFactor != null) {
			conditionFactor.semanticCheck(pcx);
			this.setCType(conditionFactor.getCType());
			this.setConstant(conditionFactor.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (conditionFactor != null) {
			conditionFactor.codeGen(pcx);
		}
		if (operand != null) {
			operand.codeGen(pcx);
			cgc.printPopCodeGen("", "R0", "ConditionNot: オペランドを取り出す");
			cgc.printInstCodeGen("", "MOV #" + CToken.TRUE_NUM + ", R1", "ConditionNot: R1 に true をセット");
			int seq = pcx.getSeqId("ConditionNot");
			String label = "NOT" + seq;
			cgc.printInstCodeGen("", "CMP #0x0000, R0", "ConditionNot: 0 かを確認");
			cgc.printInstCodeGen("", "BRZ " + label, "ConditionNot: 0 なら true のまま");
			cgc.printInstCodeGen("", "CLR R1", "ConditionNot: 0 以外なら false をセット");
			cgc.printLabel(label + ":", "ConditionNot: 分岐ラベル");
			cgc.printPushCodeGen("", "R1", "ConditionNot: 結果を積む");

		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
