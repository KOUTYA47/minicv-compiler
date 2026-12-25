package lang.c.parse;

import lang.*;
import lang.c.*;

public class StatementIf extends CParseRule {
	// term ::= factor
	CParseRule conditionBlock;
	CParseRule statement;
	CParseRule elseStatement;

	public StatementIf(CParseContext pcx) {
		super("StatementIf");
		setBNF("StatementIf ::= IF ConditionBlock Statement [ ELSE Statement ]");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_IF;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getNextToken(pcx);
			if (!ConditionBlock.isFirst(tk)) {
				pcx.warning(tk + ": 'if' の後ろは ConditionBlock が必要です");
			}
			conditionBlock = new ConditionBlock(pcx);
			conditionBlock.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (!Statement.isFirst(tk)) {
				pcx.recoverableError(tk + ": ConditionBlock の後ろは Statement が必要です");
			}
			statement = new Statement(pcx);
			statement.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() == CToken.TK_ELSE) {
				tk = ct.getNextToken(pcx);
				if (Statement.isFirst(tk)) {
					elseStatement = new Statement(pcx);
					elseStatement.parse(pcx);
				} else {
					pcx.recoverableError(tk + ": 'else' の後ろは Statement が必要です");
				}
			}
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
					CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT, CToken.TK_ELSE,
					CToken.TK_CALL, CToken.TK_RETURN);
			conditionBlock = null;
			statement = null;
			elseStatement = null;
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (conditionBlock != null) {
			conditionBlock.semanticCheck(pcx);
		}
		if (statement != null) {
			statement.semanticCheck(pcx);
		}
		if (elseStatement != null) {
			elseStatement.semanticCheck(pcx);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		if (conditionBlock == null || statement == null) {
			// System.err.print("aaaaaaaaaaaaaaaa");
			return;
		}
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (conditionBlock != null) {
			conditionBlock.codeGen(pcx);
		}
		int seq = pcx.getSeqId("StatementIf");
		String endLabel = "IF_END" + seq;
		String elseLabel = "IF_ELSE" + seq;
		cgc.printPopCodeGen("", "R0", "StatementIf: 条件値を取り出す");
		if (elseStatement != null) {
			cgc.printInstCodeGen("", "CMP #0x0000, R0", "StatementIf: false なら ELSE へ");
			cgc.printInstCodeGen("", "BRZ " + elseLabel, "StatementIf: ELSE にジャンプ");
		} else {
			cgc.printInstCodeGen("", "CMP #0x0000, R0", "StatementIf: false なら END へ");
			cgc.printInstCodeGen("", "BRZ " + endLabel, "StatementIf: END にジャンプ");
		}
		if (statement != null) {
			statement.codeGen(pcx);
		}
		if (elseStatement != null) {
			cgc.printInstCodeGen("", "JMP " + endLabel, "StatementIf: then 実行後は END へ");
			cgc.printLabel(elseLabel + ":", "StatementIf: ELSE 開始");
			elseStatement.codeGen(pcx);
		}
		cgc.printLabel(endLabel + ":", "StatementIf: 終了ラベル");
		cgc.printCompleteComment(getBNF(getId()));
	}
}
