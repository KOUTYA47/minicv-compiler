package lang.c.parse;

import lang.*;
import lang.c.*;

public class StatementAssign extends CParseRule {
	// statementAssign ::= primary ASSIGN expression SEMI
	CParseRule primary, expression;

	public StatementAssign(CParseContext pcx) {
		super("StatementAssign");
		setBNF("StatementAssign ::= primary '=' expression ';'");
	}

	public static boolean isFirst(CToken tk) {
		return Primary.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		try {
			primary = new Primary(pcx);
			primary.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_ASSIGN) {
				pcx.recoverableError(tk + ": Primary の後ろは '=' が必要です");
			}
			tk = ct.getNextToken(pcx);
			if (!Expression.isFirst(tk)) {
				pcx.recoverableError(tk + ": '=' の後ろは Expression が必要です");
			}
			expression = new Expression(pcx);
			expression.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_SEMI) {
				pcx.warning(tk + ": ';' が見つかりませんでした");
			} else {
				ct.getNextToken(pcx);
			}
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
					CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT);
			CToken cur = ct.getCurrentToken(pcx);
			if (cur != null && cur.getType() == CToken.TK_SEMI) {
				ct.getNextToken(pcx);
			}
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (primary != null) {
			primary.semanticCheck(pcx);
		}
		if (expression != null) {
			expression.semanticCheck(pcx);
		}
		if (primary == null || expression == null) {
			return;
		}
		if (primary instanceof Primary) {
			Primary p = (Primary) primary;
			// 関数呼び出しは左辺に使えない（PrimaryMultは許可）
			if (!p.isAddressable() && !(p.gettr() instanceof PrimaryMult)) {
				pcx.recoverableError("関数呼び出しは左辺に使えません");
				return;
			}
		}
		if (primary.getCType() == null || expression.getCType() == null) {
			pcx.recoverableError("代入式の型が決定できません");
			return;
		}
		int pt = primary.getCType().getType();
		int et = expression.getCType().getType();
		String ps = primary.getCType().toString();
		String es = expression.getCType().toString();
		if (primary.isConstant()) {
			pcx.recoverableError("定数には代入できません");
		}
		if (pt == CType.T_err || et == CType.T_err) {
			pcx.warning("型が不正です");
		}
		if (pt != et) {
			pcx.warning("左辺[" + ps + "]と右辺[" + es + "]の型が一致しません");
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		if (primary == null || expression == null) {
			return;
		}
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (primary != null) {
			primary.codeGen(pcx);
		}
		if (expression != null) {
			expression.codeGen(pcx);
		}
		String ps = primary.getCType().toString();
		String es = expression.getCType().toString();
		cgc.printPopCodeGen("", "R1", "StatementAssign: 右を取り出す:[" + ps + "]");
		cgc.printPopCodeGen("", "R0", "StatementAssign: 左を取り出す:[" + es + "]");
		cgc.printInstCodeGen("", "MOV R1, (R0)", "StatementAssign: 右を左へ代入");
		cgc.printCompleteComment(getBNF(getId()));
	}
}
