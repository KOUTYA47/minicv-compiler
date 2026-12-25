package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class Function extends CParseRule {
	// 引数なし: function ::= FUNC ( INT [ MULT ] | VOID ) IDENT LPAR RPAR declblock
	// 引数あり: function ::= FUNC ( INT [ MULT ] | VOID ) IDENT LPAR [ argList ] RPAR declblock
	CToken funcToken;
	CToken typeToken;
	CToken multToken;
	CParseRule ident;
	CParseRule declblock;
	CType returnType;
	int functionOrder;
	ArgList argList;  // 仮引数リスト

	public Function(CParseContext pcx) {
		super("Function");
		setBNF("Function ::= FUNC ( INT [ * ] | VOID ) Ident ( [ ArgList ] ) DeclBlock");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_FUNC;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_FUNC) {
				pcx.recoverableError(tk + ": Function の先頭は 'func' が必要です");
			}
			funcToken = tk;
			tk = ct.getNextToken(pcx);
			if (tk.getType() == CToken.TK_INT) {
				typeToken = tk;
				tk = ct.getNextToken(pcx);
				if (tk.getType() == CToken.TK_MULT) {
					multToken = tk;
					tk = ct.getNextToken(pcx);
				}
				returnType = (multToken != null) ? CType.getCType(CType.T_pint) : CType.getCType(CType.T_int);
			} else if (tk.getType() == CToken.TK_VOID) {
				typeToken = tk;
				returnType = CType.getCType(CType.T_void);
				tk = ct.getNextToken(pcx);
			} else {
				pcx.recoverableError(tk + ": 'func' の後ろは 'int' か 'void' が必要です");
			}
			if (!Ident.isFirst(tk)) {
				pcx.recoverableError(tk + ": 型の後ろは Ident が必要です");
			}
			ident = new Ident(pcx);
			boolean prevDecl = pcx.isInDeclaration();
			pcx.setInDeclaration(true);
			try {
				ident.parse(pcx);
			} finally {
				pcx.setInDeclaration(prevDecl);
			}
			String name = (ident instanceof Ident) ? ((Ident) ident).getText() : null;
			functionOrder = pcx.nextFunctionOrder();
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_LPAR) {
				pcx.warning(tk + ": Ident の後ろは '(' が必要です");
			} else {
				tk = ct.getNextToken(pcx);
			}
			// [ argList ]
			if (ArgList.isFirst(tk)) {
				argList = new ArgList(pcx);
				argList.parse(pcx);
				tk = ct.getCurrentToken(pcx);
			}
			if (tk.getType() != CToken.TK_RPAR) {
				pcx.warning(tk + ": '(' の後ろは ')' が必要です");
			} else {
				tk = ct.getNextToken(pcx);
			}
			// プロトタイプとの引数整合性チェック（登録前にチェックしてプロトタイプの情報を確認）
			checkArguments(pcx, name);
			// 関数定義を記号表に登録（argListをパースした後に呼び出す）
			registerFunctionDefinition(pcx, name);
			if (!DeclBlock.isFirst(tk)) {
				pcx.recoverableError(tk + ": ')' の後ろは DeclBlock が必要です");
			}
			declblock = new DeclBlock(pcx);
			// 仮引数リストをDeclBlockに渡す
			((DeclBlock) declblock).setArgList(argList);
			declblock.parse(pcx);
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_FUNC, CToken.TK_INT,
					CToken.TK_VOID, CToken.TK_CALL, CToken.TK_RETURN, CToken.TK_LCUR);
			CToken cur = ct.getCurrentToken(pcx);
			if (cur != null && cur.getType() == CToken.TK_SEMI) {
				ct.getNextToken(pcx);
			}
		}
	}

	private void registerFunctionDefinition(CParseContext pcx, String name) throws FatalErrorException {
		if (name == null || returnType == null) {
			return;
		}
		CSymbolTable table = pcx.getSymbolTable();
		if (table == null) {
			return;
		}

		// 引数の型リストを構築
		List<CType> argTypes = new ArrayList<>();
		if (argList != null) {
			for (int i = 0; i < argList.getCount(); i++) {
				argTypes.add(argList.getType(i));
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
			if (existing.isDefined()) {
				pcx.recoverableError("関数 '" + name + "' は既に定義されています");
				return;
			}
			existing.setDefined(true);
			if (existing.getOrder() == 0) {
				existing.setOrder(functionOrder);
			}
			// 引数の型情報を更新（まだ設定されていない場合）
			if (existing.getArgCount() == 0 && argTypes.size() > 0) {
				existing.setArgTypes(argTypes);
			}
			if (ident instanceof Ident) {
				((Ident) ident).setEntry(existing);
			}
			return;
		}
		CSymbolTableEntry entry = new CSymbolTableEntry(returnType, 0, false, true, 0, false, true, true, functionOrder);
		entry.setArgTypes(argTypes);
		table.registerGlobal(name, entry);
		if (ident instanceof Ident) {
			((Ident) ident).setEntry(entry);
		}
	}

	private void checkArguments(CParseContext pcx, String name) throws FatalErrorException {
		if (name == null) {
			return;
		}
		CSymbolTable table = pcx.getSymbolTable();
		if (table == null) {
			return;
		}
		CSymbolTableEntry existing = table.searchGlobal(name);
		if (existing == null || !existing.isFunction()) {
			return;
		}
		// プロトタイプが存在する場合、引数の数と型をチェック
		int protoArgCount = existing.getArgCount();
		int defArgCount = argList != null ? argList.getCount() : 0;
		if (protoArgCount != defArgCount) {
			pcx.recoverableError("引数の数が一致しません");
			return;
		}
		// 引数の型をチェック
		for (int i = 0; i < protoArgCount; i++) {
			CType protoType = existing.getArgType(i);
			CType defType = argList != null ? argList.getType(i) : null;
			if (protoType != null && defType != null) {
				if (protoType.getType() != defType.getType()) {
					pcx.recoverableError("引数の型が一致しません");
					return;
				}
			}
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		String name = (ident instanceof Ident) ? ((Ident) ident).getText() : null;
		pcx.setCurrentFunction(name, returnType);
		pcx.setCurrentFunctionOrder(functionOrder);
		try {
			if (declblock != null) {
				declblock.semanticCheck(pcx);
			}
			if (returnType != null && returnType.getType() != CType.T_void && !pcx.hasCurrentFunctionReturn()) {
				pcx.warning("return がありません");
			}
		} finally {
			pcx.clearCurrentFunction();
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		String name = (ident instanceof Ident) ? ((Ident) ident).getText() : null;
		if (name == null) {
			return;
		}
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printLabel("__" + name + ":", "Function: entry");
		pcx.setCurrentFunction(name, returnType);
		pcx.beginFunctionCodeGen();
		try {
			if (declblock instanceof DeclBlock) {
				((DeclBlock) declblock).codeGenForFunction(pcx);
			}
			String retLabel = pcx.getCurrentFunctionReturnLabel();
			if (retLabel != null) {
				cgc.printLabel(retLabel + ":", "Function: return");
			}
			cgc.printInstCodeGen("", "MOV R4, SP", "Function: ローカル領域破棄");
			cgc.printPopCodeGen("", "R4", "Function: 旧フレームポインタ復帰");
			cgc.printInstCodeGen("", "RET", "Function: return");
			pcx.exitFrame();
		} finally {
			pcx.clearCurrentFunction();
			pcx.endFunctionCodeGen();
		}
	}
}
