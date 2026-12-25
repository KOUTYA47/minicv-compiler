package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class ConstDecl extends CParseRule {
	// factorAMP ::= AMP (number|primary)
	List<CParseRule> constItems;

	public ConstDecl(CParseContext pcx) {
		super("ConstDecl");
		setBNF("ConstDecl ::= const int ConstItem { , ConstItem } ;");
		constItems = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_CONST;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getNextToken(pcx);
		tk = ct.getCurrentToken(pcx);
		if (tk.getType() != CToken.TK_INT) {
			pcx.warning(tk + ": 'const' の後ろは 'int' が必要です");
		} else {
			tk = ct.getNextToken(pcx);
		}
		tk = ct.getCurrentToken(pcx);
		if (!ConstItem.isFirst(tk)) {
			pcx.recoverableError(tk + ": 'int' の後ろは ConstItem が必要です");
		}
		CParseRule constItem = null;
		constItem = new ConstItem(pcx);
		constItem.parse(pcx);
		constItems.add(constItem);
		while (true) {
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() == CToken.TK_SEMI) {
				tk = ct.getNextToken(pcx);
				break;
			}
			if (tk.getType() == CToken.TK_COMMA) {
				tk = ct.getNextToken(pcx);
				if (!ConstItem.isFirst(tk)) {
					pcx.recoverableError(tk + ": ',' の後ろは ConstItem が必要です");
				}
				constItem = new ConstItem(pcx);
				constItem.parse(pcx);
				constItems.add(constItem);
				continue;
			}
			if (ConstItem.isFirst(tk)) {
				pcx.warning(tk + ": ConstItem の後ろは ',' が必要です");
				constItem = new ConstItem(pcx);
				constItem.parse(pcx);
				constItems.add(constItem);
				continue;
			}
			pcx.recoverableError(tk + ": ConstItem の後ろは ',' か ';' が必要です");

			tk = ct.getCurrentToken(pcx);
		}

	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {

	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		for (CParseRule item : constItems) {
			if (item != null) {
				item.codeGen(pcx);
			}
		}
		cgc.printCompleteComment(getBNF(getId()));
	}

	public void codeGenLocalInit(CParseContext pcx) throws FatalErrorException {
		for (CParseRule item : constItems) {
			if (item instanceof ConstItem) {
				((ConstItem) item).codeGenLocalInit(pcx);
			}
		}
	}
}
