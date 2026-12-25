package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class DeclItem extends CParseRule {
	// 引数なし: declItem ::= [ * ] Ident [ LBRA Number RBRA | LPAR RPAR ]
	// 引数あり: declItem ::= [ * ] Ident [ LBRA Number RBRA | LPAR [ typeList ] RPAR ]
	CParseRule ident;
	CParseRule number;
	CToken mult;
	boolean isFunctionDecl;
	TypeList typeList;  // 関数プロトタイプの型リスト

	public DeclItem(CParseContext pcx) {
		super("DeclItem");
		setBNF("DeclItem ::= [ * ] Ident [ LBRA Number RBRA | LPAR RPAR ]");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_MULT || Ident.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getCurrentToken(pcx);
			if (tk.getType() == CToken.TK_MULT) {
				mult = ct.getCurrentToken(pcx);
				tk = ct.getNextToken(pcx);
			}
			if (!Ident.isFirst(tk)) {
				if (mult != null) {
					pcx.recoverableError(tk + ": '*' の後ろは Ident が必要です");
				} else {
					pcx.recoverableError(tk + ": DeclItem には Ident が必要です");
				}
			}
			ident = new Ident(pcx);
			boolean prevDecl = pcx.isInDeclaration();
			pcx.setInDeclaration(true);
			try {
				ident.parse(pcx);
			} finally {
				pcx.setInDeclaration(prevDecl);
			}
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() == CToken.TK_LPAR) {
				tk = ct.getNextToken(pcx);
				// [ typeList ]
				if (TypeList.isFirst(tk)) {
					typeList = new TypeList(pcx);
					typeList.parse(pcx);
					tk = ct.getCurrentToken(pcx);
				}
				if (tk.getType() != CToken.TK_RPAR) {
					pcx.warning(tk + ": '(' の後ろは ')' が必要です");
				} else {
					ct.getNextToken(pcx);
				}
				isFunctionDecl = true;
				registerFunction(pcx);
				return;
			}
			if (tk.getType() == CToken.TK_LBRA) {
				tk = ct.getNextToken(pcx);
				if (!Number.isFirst(tk)) {
					pcx.recoverableError(tk + ": '[' の後ろは Number が必要です");
				}
				number = new Number(pcx);
				number.parse(pcx);
				tk = ct.getCurrentToken(pcx);
				if (tk.getType() != CToken.TK_RBRA) {
					pcx.warning(tk + ": Number の後ろは ']' が必要です");
					tk = ct.getNextToken(pcx);
				}
				tk = ct.getNextToken(pcx);
			}
			registerVariable(pcx);
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_INT, CToken.TK_CONST,
					CToken.TK_VOID, CToken.TK_FUNC, CToken.TK_IF, CToken.TK_WHILE, CToken.TK_INPUT, CToken.TK_OUTPUT,
					CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT, CToken.TK_CALL, CToken.TK_RETURN, CToken.TK_COMMA);
			CToken cur = ct.getCurrentToken(pcx);
			if (cur != null && cur.getType() == CToken.TK_SEMI) {
				ct.getNextToken(pcx);
			}
		}
	}

	private void registerFunction(CParseContext pcx) throws FatalErrorException {
		String name = null;
		if (ident instanceof Ident) {
			name = ((Ident) ident).getText();
		}
		if (name == null) {
			return;
		}
		boolean isPointer = mult != null;
		CType returnType = isPointer ? CType.getCType(CType.T_pint) : CType.getCType(CType.T_int);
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
			if (existing.getType() == null || existing.getType().getType() != returnType.getType()) {
				pcx.recoverableError("宣言と定義の型が一致しません");
				return;
			}
			// 引数の数と型をチェック
			if (existing.getArgCount() != argTypes.size()) {
				pcx.recoverableError("引数の数が一致しません");
				return;
			}
			if (ident instanceof Ident) {
				((Ident) ident).setEntry(existing);
			}
			return;
		}
		int order = pcx.nextFunctionOrder();
		CSymbolTableEntry entry = new CSymbolTableEntry(returnType, 0, false, true, 0, false, true, false, order);
		entry.setArgTypes(argTypes);
		table.registerGlobal(name, entry);
		if (ident instanceof Ident) {
			((Ident) ident).setEntry(entry);
		}
	}

	private void registerVariable(CParseContext pcx) throws FatalErrorException {
		String name = null;
		if (ident instanceof Ident) {
			name = ((Ident) ident).getText();
		}
		if (name == null) {
			return;
		}
		boolean isPointer = mult != null;
		boolean isArray = number != null;
		CType type;
		if (isPointer && isArray) {
			type = CType.getCType(CType.T_pint_array);
		} else if (isPointer) {
			type = CType.getCType(CType.T_pint);
		} else if (isArray) {
			type = CType.getCType(CType.T_int_array);
		} else {
			type = CType.getCType(CType.T_int);
		}
		int size = 1;
		if (number instanceof Number) {
			int n = ((Number) number).getValue();
			if (n > 0) {
				size = n;
			}
		}
		CSymbolTable table = pcx.getSymbolTable();
		if (table != null) {
			boolean localActive = table.isLocalActive();
			if (localActive) {
				if (table.searchLocal(name) != null) {
					pcx.recoverableError("識別子 '" + name + "' は既に宣言されています");
				}
				int offset = table.getLocalSize();
				CSymbolTableEntry entry = new CSymbolTableEntry(type, size, false, false, offset);
				table.registerLocal(name, entry);
				if (ident instanceof Ident) {
					((Ident) ident).setEntry(entry);
				}
			} else {
				if (table.searchGlobal(name) != null) {
					pcx.recoverableError("識別子 '" + name + "' は既に宣言されています");
				}
				CSymbolTableEntry entry = new CSymbolTableEntry(type, size, false, true, 0);
				table.registerGlobal(name, entry);
				if (ident instanceof Ident) {
					((Ident) ident).setEntry(entry);
				}
			}
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		if (!(ident instanceof Ident)) {
			return;
		}
		if (isFunctionDecl) {
			return;
		}
		Ident id = (Ident) ident;
		String name = id.getText();
		if (name == null) {
			return;
		}
		CSymbolTableEntry entry = id.getEntry();
		CType type = entry != null ? entry.getType() : null;
		int size = entry != null ? entry.getSize() : 1;
		boolean isArray = false;
		if (type != null) {
			int t = type.getType();
			isArray = (t == CType.T_int_array || t == CType.T_pint_array);
		} else if (number != null) {
			isArray = true;
			if (number instanceof Number) {
				size = ((Number) number).getValue();
			}
		}
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		if (isArray) {
			cgc.printLabel(name + ": .blkw " + size, "DeclItem: 配列領域確保");
		} else {
			cgc.printLabel(name + ": .word 0", "DeclItem: 変数領域確保");
		}
	}
}
