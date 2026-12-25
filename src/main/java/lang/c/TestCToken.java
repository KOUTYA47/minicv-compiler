package lang.c;

import lang.*;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;

public class TestCToken {
	private static class TestTokenizer extends CParseRule {
		// program ::= { token } EOF
		public TestTokenizer(CParseContext pcx) {
		}

		public static boolean isFirst(CToken tk) {
			return true;
		}

		public void parse(CParseContext ctx) {
			CToken tk = ctx.getTokenizer().getCurrentToken(ctx);
			while (tk.getType() != CToken.TK_EOF) {
				ctx.getIOContext().getOutStream().println("Token=" + tk.toDetailExplainString());
				tk = ctx.getTokenizer().getNextToken(ctx);
			}
		}

		public void semanticCheck(CParseContext pcx) throws FatalErrorException {
			// do nothing
		}

		public void codeGen(CParseContext pcx) throws FatalErrorException {
			// do nothing
		}
	}

	public static void main(String[] args) {
		if (args.length < 1) {
			System.err.println("Usage: TestCToken <input.c> [output-file]");
			return;
		}
		String inFile = args[0]; // 適切なファイルを絶対パスで与えること
		PrintStream out = System.out;
		boolean closeOut = false;
		try {
			if (args.length >= 2 && !args[1].trim().isEmpty()) {
				out = new PrintStream(new FileOutputStream(args[1]));
				closeOut = true;
			}
			IOContext ioCtx = new IOContext(inFile, out, System.err);
			CTokenizer tknz = new CTokenizer(new CTokenRule());
			CParseContext pcx = new CParseContext(ioCtx, tknz);
			try {
				CTokenizer ct = pcx.getTokenizer();
				CToken tk = ct.getNextToken(pcx);
				if (TestTokenizer.isFirst(tk)) {
					CParseRule program = new TestTokenizer(pcx);
					program.parse(pcx);
					program.codeGen(pcx);
				}
			} catch (FatalErrorException e) {
				e.printStackTrace(System.err);
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace(System.err);
		} finally {
			if (closeOut) {
				out.close();
			}
		}
	}
}
