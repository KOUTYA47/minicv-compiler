package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConditionBlock extends CParseRule {
	// ConditionBlock ::= LPAR Condition RPAR
	private CParseRule condition;
	private boolean broken = false; // パースに失敗した場合のフラグ

	public ConditionBlock(CParseContext pcx) {
		super("ConditionBlock");
		setBNF("ConditionBlock ::= LPAR Condition RPAR");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_LPAR;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getNextToken(pcx); // '(' の次
			if (Condition.isFirst(tk)) {
				condition = new Condition(pcx);
				condition.parse(pcx);
			} else {
				pcx.recoverableError(tk + ": '(' のあとには Condition が必要です");
				broken = true;
			}
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_RPAR) {
				pcx.warning(tk + ": Condition の後ろは ')' が必要です");
			} else {
				ct.getNextToken(pcx); // ')' を読み飛ばす
			}
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
					CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT);
			broken = true;
			condition = null;
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (broken || condition == null) {
			// 壊れた条件式でも後続が型崩れしないよう、bool として扱う
			this.setCType(CType.getCType(CType.T_bool));
			this.setConstant(true);
		} else {
			condition.semanticCheck(pcx);
			this.setCType(condition.getCType());
			this.setConstant(condition.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (broken || condition == null) {
			// 壊れた条件式は常に false を積んで安全に進める
			cgc.printPushCodeGen("", "#" + CToken.FALSE_NUM, "ConditionBlock: 壊れた条件なので false を積む");
		} else {
			condition.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
