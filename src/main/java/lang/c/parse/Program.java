package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class Program extends CParseRule {
	// program ::= { declaration } { function } EOF
	List<CParseRule> declBlocks;
	List<CParseRule> declarations;
	List<CParseRule> functions;

	public Program(CParseContext pcx) {
		super("Program");
		setBNF("Program ::= { Declaration } { Function } EOF");
		declBlocks = new ArrayList<>();
		declarations = new ArrayList<>();
		functions = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return DeclBlock.isFirst(tk) || Declaration.isFirst(tk) || Function.isFirst(tk) || tk.getType() == CToken.TK_EOF;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		declBlocks.clear();
		declarations.clear();
		functions.clear();
		CParseRule declBlock = null, declaration = null, function = null;
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		while (true) {
			if (Declaration.isFirst(tk)) {
				declaration = new Declaration(pcx);
				try {
					declaration.parse(pcx);
					declarations.add(declaration);
				} catch (RecoverableErrorException ree) {
					pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_INT, CToken.TK_CONST,
							CToken.TK_VOID, CToken.TK_FUNC, CToken.TK_IF, CToken.TK_WHILE, CToken.TK_INPUT, CToken.TK_OUTPUT,
							CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT, CToken.TK_CALL, CToken.TK_RETURN);
					CToken cur = ct.getCurrentToken(pcx);
					if (cur != null && cur.getType() == CToken.TK_SEMI) {
						ct.getNextToken(pcx);
					}
				}
				tk = ct.getCurrentToken(pcx);
				continue;
			}
			if (tk.getType() == CToken.TK_EOF) {
				break;
			}
			if (Function.isFirst(tk) || DeclBlock.isFirst(tk)) {
				break;
			}
			// 文の FIRST でないゴミトークンは warning しつつ読み飛ばし、解析を続行する
			pcx.warning(tk.toExplainString() + "プログラム内に不要なトークンがあります（読み飛ばして続行）");
			tk = ct.getNextToken(pcx);
		}
		if (Function.isFirst(tk)) {
			while (true) {
				if (Function.isFirst(tk)) {
					function = new Function(pcx);
					try {
						function.parse(pcx);
						functions.add(function);
					} catch (RecoverableErrorException ree) {
						pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_FUNC,
								CToken.TK_INT, CToken.TK_VOID, CToken.TK_CALL, CToken.TK_RETURN);
						CToken cur = ct.getCurrentToken(pcx);
						if (cur != null && cur.getType() == CToken.TK_SEMI) {
							ct.getNextToken(pcx);
						}
					}
					tk = ct.getCurrentToken(pcx);
					continue;
				}
				if (tk.getType() == CToken.TK_EOF) {
					break;
				}
				pcx.warning(tk.toExplainString() + "プログラム内に不要なトークンがあります（読み飛ばして続行）");
				tk = ct.getNextToken(pcx);
			}
			return;
		}
		while (true) {
			if (DeclBlock.isFirst(tk)) {
				declBlock = new DeclBlock(pcx);
				try {
					declBlock.parse(pcx);
					declBlocks.add(declBlock);
				} catch (RecoverableErrorException ree) {
					pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
							CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT,
							CToken.TK_CALL, CToken.TK_RETURN);
					CToken cur = ct.getCurrentToken(pcx);
					if (cur != null && cur.getType() == CToken.TK_SEMI) {
						ct.getNextToken(pcx);
					}
				}
				tk = ct.getCurrentToken(pcx);
				continue;
			}
			if (tk.getType() == CToken.TK_EOF) {
				break;
			}
			// 文の FIRST でないゴミトークンは warning しつつ読み飛ばし、解析を続行する
			pcx.warning(tk.toExplainString() + "プログラム内に不要なトークンがあります（読み飛ばして続行）");
			tk = ct.getNextToken(pcx);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		for (int i = 0; i < functions.size(); i++) {
			CParseRule s = functions.get(i);
			if (s == null)
				continue;
			try {
				s.semanticCheck(pcx);
			} catch (RecoverableErrorException ree) {
				functions.set(i, null);
			}
		}
		CSymbolTable table = pcx.getSymbolTable();
		if (table != null) {
			CSymbolTableEntry mainEntry = table.searchGlobal("main");
			if (mainEntry == null || !mainEntry.isFunction() || !mainEntry.isDefined()) {
				pcx.recoverableError("main 関数が定義されていません");
			}
		}
		for (int i = 0; i < declBlocks.size(); i++) {
			CParseRule s = declBlocks.get(i);
			if (s == null)
				continue;
			try {
				s.semanticCheck(pcx);
			} catch (RecoverableErrorException ree) {
				// 壊れた文は後工程でスキップする
				declBlocks.set(i, null);
			}
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		if (declBlocks != null || functions != null) {
			cgc.printStartComment(getBNF(getId()));
			cgc.printInstCodeGen("", ".= 0x0100", "Program: 開始番地");
			cgc.printInstCodeGen("", "JMP __START", "Program: __STARTに飛ぶ");
			// ここには将来、変数宣言に対するコード生成が必要
			if (cgc.isTestVars()) { // テストで使う固定の変数
				cgc.printLabel("i_a: .word 100", "通常変数(1word)割当と初期化");
				cgc.printLabel("i_b: .word 200", "通常変数(1word)割当と初期化");
				cgc.printLabel("i_c: .word 250", "通常変数(1word)割当と初期化");
				cgc.printLabel("ip_d: .word 0x0103", "ポインタ変数(1word)割当と初期化");
				cgc.printLabel("ip_e: .word 0x0109", "ポインタ変数(1word)割当と初期化");
				cgc.printLabel("ia_f: .blkw 4", "配列変数(4要素)の割当");
				cgc.printLabel("ipa_g: .blkw 4", "配列変数(4要素)の割当");
				cgc.printLabel("c_h: .word 400", "通常定数(1word)割当と初期化");
			}
			// 宣言部のコード生成（大域変数領域）
			for (CParseRule d : declarations) {
				if (d != null) {
					d.codeGen(pcx);
				}
			}

			if (functions != null && !functions.isEmpty()) {
				for (CParseRule f : functions) {
					if (f != null) {
						f.codeGen(pcx);
					}
				}
				cgc.printLabel("__START:", "Program: ここから開始");
				cgc.printInstCodeGen("", "MOV #0x1000, SP", "Program: SP初期化");
				cgc.printInstCodeGen("", "JSR __main", "Program: main 呼び出し");
				cgc.printInstCodeGen("", "JMP __end", "Program: 終了へ");
				cgc.printLabel("__end:", "Program: 終了ラベル");
				cgc.printInstCodeGen("", "HLT\t", "Program:");
				cgc.printRuntime();
				cgc.printInstCodeGen("", ".end\t", "Program:");
				cgc.printCompleteComment(getBNF(getId()));
				return;
			}

			cgc.printLabel("__START:", "Program: ここから開始");
			cgc.printInstCodeGen("", "MOV #0x1000, SP", "Program: SP初期化");

			// program コード本体
			for (CParseRule s : declBlocks) {
				if (s != null) {
					s.codeGen(pcx);
				}
			}

			// program 最後コード
			cgc.printInstCodeGen("", "HLT\t", "Program:");
			cgc.printRuntime();
			cgc.printInstCodeGen("", ".end\t", "Program:");
			cgc.printCompleteComment(getBNF(getId()));
		}
	}
}
