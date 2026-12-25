package lang.c.parse;

import lang.*;
import lang.c.*;

public class UnsignedFactor extends CParseRule {
	// factor ::= unsignedFactor
	CParseRule unsignedFactor;

	public UnsignedFactor(CParseContext pcx) {
		super("UnsignedFactor");
		setBNF("UnsignedFactor ::= FactorAMP | Number | LPAR Expression RPAR | addressToValue");
	}

	public static boolean isFirst(CToken tk) {
		return (Number.isFirst(tk) || FactorAMP.isFirst(tk) || tk.getType() == CToken.TK_LPAR)
				|| AddressToValue.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CParseRule factor = null, list = null;
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (FactorAMP.isFirst(tk)) {
			list = new FactorAMP(pcx);
			list.parse(pcx);
			factor = list;
		} else if (Number.isFirst(tk)) {
			list = new Number(pcx);
			list.parse(pcx);
			factor = list;

		} else if (tk.getType() == CToken.TK_LPAR) {
			tk = ct.getNextToken(pcx);
			if (Expression.isFirst(tk)) {
				list = new Expression(pcx);
				list.parse(pcx);
				factor = list;
			} else {
				pcx.warning(tk + ": '(' の後には Expression が必要です");
			}
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() == CToken.TK_RPAR) {
				ct.getNextToken(pcx);
			} else {
				pcx.warning(tk + ": Expression の後には ')' が必要です");
			}
		} else if (AddressToValue.isFirst(tk)) {
			list = new AddressToValue(pcx);
			list.parse(pcx);
			factor = list;
		} else {
			pcx.recoverableError(tk + ": UnsignedFactorには '&' または Number または '(' Expression ')' が必要です");
		}
		unsignedFactor = factor;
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
