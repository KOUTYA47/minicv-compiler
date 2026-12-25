package lang.c.parse;

import lang.*;
import lang.c.*;

public class FactorAMP extends CParseRule {
	// factorAMP ::= AMP (number|primary)
	CParseRule factorAMP;
	CToken op;

	public FactorAMP(CParseContext pcx) {
		super("FactorAMP");
		setBNF("FactorAMP ::= AMP (Number | Primary)");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_AMP;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		op = ct.getCurrentToken(pcx);
		// &の次の字句を読む
		CToken tk = ct.getNextToken(pcx);

		if (Number.isFirst(tk)) {
			factorAMP = new Number(pcx);
			factorAMP.parse(pcx);
		} else if (Primary.isFirst(tk)) {
			if (tk.getType() == CToken.TK_MULT) {
				pcx.recoverableError(tk + ":'&' の後ろに '*' が来てはいけません");
			}
			factorAMP = new Primary(pcx);
			factorAMP.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": '&' の後ろには Number か Primary が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		// &の型規則
		final int s[] = {
				// T_err T_int T_pint T_int_array T_pint_array T_bool
				CType.T_err, CType.T_pint, CType.T_err, CType.T_err, CType.T_err, CType.T_err,
		};
		if (factorAMP == null)
			return;
		factorAMP.semanticCheck(pcx);
		int fm_i = factorAMP.getCType().getType();
		int nt = s[fm_i];
		if (nt == CType.T_err) {
			pcx.warning("'&' の後ろは T_int でなければいけません");
		}
		this.setCType(CType.getCType(nt));
		this.setConstant(factorAMP.isConstant());
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (factorAMP != null) {
			factorAMP.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
