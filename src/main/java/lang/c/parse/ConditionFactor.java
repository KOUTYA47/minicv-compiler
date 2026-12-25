package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConditionFactor extends CParseRule {
	// ConditionFactor ::= ConditionBlock | ConditionPrimary | TRUE | FALSE
	private CParseRule factor;
	private CToken bool;

	public ConditionFactor(CParseContext pcx) {
		super("ConditionFactor");
		setBNF("ConditionFactor ::= ConditionBlock | ConditionPrimary | TRUE | FALSE");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_TRUE ||
				tk.getType() == CToken.TK_FALSE ||
				ConditionBlock.isFirst(tk) ||
				ConditionPrimary.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (tk.getType() == CToken.TK_TRUE || tk.getType() == CToken.TK_FALSE) {
			bool = tk;
			ct.getNextToken(pcx);
		} else if (ConditionBlock.isFirst(tk)) {
			factor = new ConditionBlock(pcx);
			factor.parse(pcx);
		} else if (ConditionPrimary.isFirst(tk)) {
			factor = new ConditionPrimary(pcx);
			factor.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": ConditionFactor には ConditionBlock か ConditionPrimary か TRUE/FALSE が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (bool != null) {
			this.setCType(CType.getCType(CType.T_bool));
			this.setConstant(true);
		} else if (factor != null) {
			factor.semanticCheck(pcx);
			this.setCType(factor.getCType());
			this.setConstant(factor.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (bool != null) {
			if (bool.getType() == CToken.TK_TRUE) {
				cgc.printPushCodeGen("", "#" + CToken.TRUE_NUM, "ConditionFactor: true を積む");
			} else {
				cgc.printPushCodeGen("", "#" + CToken.FALSE_NUM, "ConditionFactor: false を積む");
			}
		} else if (factor != null) {
			factor.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
