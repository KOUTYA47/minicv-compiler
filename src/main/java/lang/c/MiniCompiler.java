package lang.c;

import lang.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;

public class MiniCompiler {
	public static void main(String[] args) {
		boolean testVars = false;
		if (args.length >= 1 && args[0].equals("--test-vars")) { // テスト用の形式で出力
			testVars = true;
			args = Arrays.copyOfRange(args, 1, args.length);
		}
		if (args.length < 1) {
			System.err.println("Usage: MiniCompiler [--test-vars] <input.c> [output-file]");
			System.exit(2);
		}
		String inFile = args[0]; // 適切なファイルを絶対パスで与えること
		if (!new File(inFile).exists()) {
			System.err.println(inFile + " が見つかりません");
			System.exit(2);
		}
		// エラーのときに途中までのコードを残さないよう，いったんメモリに出力する
		ByteArrayOutputStream buf = new ByteArrayOutputStream();
		IOContext ioCtx = new IOContext(inFile, new PrintStream(buf), System.err);
		MiniCompilerImpl compiler = new MiniCompilerImpl();
		compiler.testVars = testVars;
		if (!compiler.compile(ioCtx)) {
			System.exit(1);
		}
		PrintStream out = System.out;
		try {
			if (args.length >= 2 && !args[1].trim().isEmpty()) {
				out = new PrintStream(new FileOutputStream(args[1]));
			}
			buf.writeTo(out);
			out.flush();
		} catch (IOException e) {
			e.printStackTrace(System.err);
			System.exit(2);
		} finally {
			if (out != System.out) {
				out.close();
			}
		}
	}
}
