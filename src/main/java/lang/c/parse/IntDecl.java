package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class IntDecl extends CParseRule {
	// factorAMP ::= AMP (number|primary)
	List<CParseRule> declItems;

	public IntDecl(CParseContext pcx) {
		super("IntDecl");
		setBNF("IntDecl ::= int DeclItem { , DeclItem } ;");
		declItems = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_INT;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getNextToken(pcx);
		if (!DeclItem.isFirst(tk)) {
			pcx.recoverableError(tk + ": 'int' の後ろは DeclItem が必要です");
		}
		CParseRule declItem = null;
		declItem = new DeclItem(pcx);
		declItem.parse(pcx);
		declItems.add(declItem);
		while (true) {
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() == CToken.TK_SEMI) {
				tk = ct.getNextToken(pcx);
				break;
			}
			if (tk.getType() == CToken.TK_COMMA) {
				tk = ct.getNextToken(pcx);
				if (!DeclItem.isFirst(tk)) {
					pcx.recoverableError(tk + ": ',' の後ろは DeclItem が必要です");
				}
				declItem = new DeclItem(pcx);
				declItem.parse(pcx);
				declItems.add(declItem);
				continue;
			}
			if (DeclItem.isFirst(tk)) {
				pcx.warning(tk + ": DeclItem の後ろは ',' が必要です");
				declItem = new DeclItem(pcx);
				declItem.parse(pcx);
				declItems.add(declItem);
				continue;
			}
			pcx.recoverableError(tk + ": DeclItem の後ろは ',' か ';' が必要です");

			tk = ct.getCurrentToken(pcx);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {

	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		for (CParseRule item : declItems) {
			if (item != null) {
				item.codeGen(pcx);
			}
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
