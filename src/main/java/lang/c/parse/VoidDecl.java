package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class VoidDecl extends CParseRule {
	List<CParseRule> idents;
	List<TypeList> typeLists;  

	public VoidDecl(CParseContext pcx) {
		super("VoidDecl");
		setBNF("VoidDecl ::= VOID Ident ( [ TypeList ] ) { , Ident ( [ TypeList ] ) } ;");
		idents = new ArrayList<>();
		typeLists = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_VOID;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		idents.clear();
		typeLists.clear();
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getCurrentToken(pcx);
			tk = ct.getNextToken(pcx);
			parseOne(pcx, tk);
			tk = ct.getCurrentToken(pcx);
			while (tk.getType() == CToken.TK_COMMA) {
				tk = ct.getNextToken(pcx);
				parseOne(pcx, tk);
				tk = ct.getCurrentToken(pcx);
			}
			if (tk.getType() != CToken.TK_SEMI) {
				pcx.warning(tk + ": ';' が見つかりませんでした");
			} else {
				ct.getNextToken(pcx);
			}
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_INT, CToken.TK_CONST,
					CToken.TK_VOID, CToken.TK_FUNC, CToken.TK_IF, CToken.TK_WHILE, CToken.TK_INPUT, CToken.TK_OUTPUT,
					CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT, CToken.TK_CALL, CToken.TK_RETURN);
			CToken cur = ct.getCurrentToken(pcx);
			if (cur != null && cur.getType() == CToken.TK_SEMI) {
				ct.getNextToken(pcx);
			}
		}
	}

	private void parseOne(CParseContext pcx, CToken tk) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		if (!Ident.isFirst(tk)) {
			pcx.recoverableError(tk + ": 'void' の後ろは Ident が必要です");
		}
		CParseRule ident = new Ident(pcx);
		boolean prevDecl = pcx.isInDeclaration();
		pcx.setInDeclaration(true);
		try {
			ident.parse(pcx);
		} finally {
			pcx.setInDeclaration(prevDecl);
		}
		idents.add(ident);
		tk = ct.getCurrentToken(pcx);
		if (tk.getType() != CToken.TK_LPAR) {
			pcx.warning(tk + ": Ident の後ろは '(' が必要です");
		} else {
			tk = ct.getNextToken(pcx);
		}

		// [ typeList ]
		TypeList typeList = null;
		if (TypeList.isFirst(tk)) {
			typeList = new TypeList(pcx);
			typeList.parse(pcx);
			tk = ct.getCurrentToken(pcx);
		}
		typeLists.add(typeList);

		if (tk.getType() != CToken.TK_RPAR) {
			pcx.warning(tk + ": '(' の後ろは ')' が必要です");
		} else {
			ct.getNextToken(pcx);
		}
		registerFunctionPrototype(pcx, ident, typeList);
	}

	private void registerFunctionPrototype(CParseContext pcx, CParseRule identRule, TypeList typeList) throws FatalErrorException {
		if (!(identRule instanceof Ident)) {
			return;
		}
		String name = ((Ident) identRule).getText();
		if (name == null) {
			return;
		}
		CSymbolTable table = pcx.getSymbolTable();
		if (table == null) {
			return;
		}

		// 引数の型リストを構築
		List<CType> argTypes = new ArrayList<>();
		if (typeList != null) {
			for (int i = 0; i < typeList.getCount(); i++) {
				argTypes.add(typeList.getType(i));
			}
		}

		CSymbolTableEntry existing = table.searchGlobal(name);
		if (existing != null) {
			if (!existing.isFunction()) {
				pcx.recoverableError("識別子 '" + name + "' は既に変数として宣言されています");
				return;
			}
			if (existing.getType() == null || existing.getType().getType() != CType.T_void) {
				pcx.recoverableError("宣言と定義の型が一致しません");
				return;
			}
			// 引数の数と型をチェック（既存宣言がある場合）
			if (existing.getArgCount() != argTypes.size()) {
				pcx.recoverableError("引数の数が一致しません");
				return;
			}
			((Ident) identRule).setEntry(existing);
			return;
		}
		int order = pcx.nextFunctionOrder();
		CSymbolTableEntry entry = new CSymbolTableEntry(CType.getCType(CType.T_void), 0, false, true, 0, false, true, false, order);
		entry.setArgTypes(argTypes);
		table.registerGlobal(name, entry);
		((Ident) identRule).setEntry(entry);
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
	}
}
