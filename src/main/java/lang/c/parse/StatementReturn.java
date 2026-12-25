package lang.c.parse;

import lang.*;
import lang.c.*;

public class StatementReturn extends CParseRule {
	// statementReturn ::= RETURN [ expression ] SEMI
	CParseRule expression;

	public StatementReturn(CParseContext pcx) {
		super("StatementReturn");
		setBNF("StatementReturn ::= RETURN [ Expression ] ;");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_RETURN;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (tk.getType() != CToken.TK_RETURN) {
			pcx.recoverableError(tk + ": StatementReturn の先頭は 'return' が必要です");
		}
		tk = ct.getNextToken(pcx);
		if (Expression.isFirst(tk)) {
			expression = new Expression(pcx);
			expression.parse(pcx);
			tk = ct.getCurrentToken(pcx);
		}
		if (tk.getType() != CToken.TK_SEMI) {
			pcx.warning(tk + ": ';' が見つかりませんでした");
		} else {
			ct.getNextToken(pcx);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		CType funcType = pcx.getCurrentFunctionType();
		if (funcType == null) {
			return;
		}
		if (expression != null) {
			expression.semanticCheck(pcx);
		}
		int ft = funcType.getType();
		if (ft == CType.T_void) {
			if (expression != null) {
				pcx.recoverableError("void 関数で値を返せません");
				return;
			}
			pcx.markCurrentFunctionReturn();
			return;
		}
		if (expression == null) {
			pcx.recoverableError("return の式が必要です");
			return;
		}
		if (expression.getCType() == null) {
			pcx.recoverableError("return の型が決定できません");
			return;
		}
		if (expression.getCType().getType() != ft) {
			pcx.warning("return の型が一致しません");
		}
		pcx.markCurrentFunctionReturn();
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (expression != null) {
			expression.codeGen(pcx);
			cgc.printPopCodeGen("", "R0", "StatementReturn: 戻り値を R0 に置く");
		}
		String retLabel = pcx.getCurrentFunctionReturnLabel();
		if (retLabel != null) {
			int unwindCount = pcx.getFrameDepth() - pcx.getFunctionFrameDepth();
			if (unwindCount < 0) {
				unwindCount = 0;
			}
			for (int i = 0; i < unwindCount; i++) {
				cgc.printInstCodeGen("", "MOV R4, SP", "StatementReturn: ブロックのローカル領域破棄");
				cgc.printInstCodeGen("", "MOV -(SP), R4", "StatementReturn: ブロックのフレーム復帰");
			}
			cgc.printInstCodeGen("", "JMP " + retLabel, "StatementReturn: return へ");
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
