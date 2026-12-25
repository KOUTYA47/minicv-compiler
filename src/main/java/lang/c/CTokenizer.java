package lang.c;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;

import lang.*;

public class CTokenizer extends Tokenizer<CToken, CParseContext> {
    private final CTokenRule rule;
    private int lineNo, colNo;
    private char backCh;
    private boolean backChExist = false;

    private static final int MAX_DEC = 32768; // +32768許可
    private static final int MAX_U16 = 65535; // 2^16 - 1
    private static final char EOF = (char) -1;

    private static final Map<Character, Integer> SINGLE = new HashMap<>();
    static {
        SINGLE.put('+', CToken.TK_PLUS);
        SINGLE.put('-', CToken.TK_MINUS);
        SINGLE.put('*', CToken.TK_MULT);
        SINGLE.put('(', CToken.TK_LPAR);
        SINGLE.put(')', CToken.TK_RPAR);
        SINGLE.put('[', CToken.TK_LBRA);
        SINGLE.put(']', CToken.TK_RBRA);
        SINGLE.put('{', CToken.TK_LCUR);
        SINGLE.put('}', CToken.TK_RCUR);
        SINGLE.put(';', CToken.TK_SEMI);
        SINGLE.put(',', CToken.TK_COMMA);
    }

    public CTokenizer(CTokenRule rule) {
        this.rule = rule;
        lineNo = 1;
        colNo = 1;
    }

    private InputStream in;
    private PrintStream err;

    private char readChar() {
        char ch;
        if (backChExist) {
            ch = backCh;
            backChExist = false;
        } else {
            try {
                ch = (char) in.read();
            } catch (IOException e) {
                e.printStackTrace(err);
                ch = (char) -1;
            }
        }
        ++colNo;
        if (ch == '\n') {
            colNo = 1;
            ++lineNo;
        }
        return ch;
    }

    private void backChar(char c) {
        backCh = c;
        backChExist = true;
        --colNo;
        if (c == '\n') {
            --lineNo;
        }
    }

    private CToken currentTk = null;

    public CToken getCurrentToken(CParseContext pctx) {
        return currentTk;
    }

    public CToken getNextToken(CParseContext pctx) {
        in = pctx.getIOContext().getInStream();
        err = pctx.getIOContext().getErrStream();
        currentTk = readToken();
        return currentTk;
    }

    private CToken readToken() {
        while (true) {
            char ch = readChar();
            while (isWhitespace(ch)) {
                ch = readChar();
            }
            int startCol = colNo - 1;

            if (ch == EOF) {
                return new CToken(CToken.TK_EOF, lineNo, startCol, "end_of_file");
            }

            if (ch == '/') {
                char next = readChar();
                if (next == '/') {
                    if (!skipInlineComment()) {
                        return new CToken(CToken.TK_EOF, lineNo, colNo - 1, "end_of_file");
                    }
                    continue;
                } else if (next == '*') {
                    if (!skipBlockComment()) {
                        return new CToken(CToken.TK_EOF, lineNo, colNo - 1, "end_of_file");
                    }
                    continue;
                } else {
                    backChar(next);
                    return new CToken(CToken.TK_DIV, lineNo, startCol, "/");
                }
            }

            if (Character.isDigit(ch)) {
                return readNumber(ch, startCol);
            }

            if (isIdentStart(ch)) {
                return readIdent(ch, startCol);
            }

            switch (ch) {
                case '=':
                    return readMaybeDouble(startCol, '=', CToken.TK_EQ, "==", CToken.TK_ASSIGN, "=");
                case '<':
                    return readMaybeDouble(startCol, '=', CToken.TK_LE, "<=", CToken.TK_LT, "<");
                case '>':
                    return readMaybeDouble(startCol, '=', CToken.TK_GE, ">=", CToken.TK_GT, ">");
                case '!':
                    return readMaybeDouble(startCol, '=', CToken.TK_NE, "!=", CToken.TK_NOT, "!");
                case '&':
                    return readMaybeDouble(startCol, '&', CToken.TK_AND, "&&", CToken.TK_AMP, "&");
                case '|':
                    return readMaybeDouble(startCol, '|', CToken.TK_OR, "||", CToken.TK_ILL, "|");
                default:
                    break;
            }

            if (SINGLE.containsKey(ch)) {
                return new CToken(SINGLE.get(ch), lineNo, startCol, String.valueOf(ch));
            }

            return new CToken(CToken.TK_ILL, lineNo, startCol, String.valueOf(ch));
        }
    }

    private boolean isWhitespace(char ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
    }

    private boolean isIdentStart(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch == '_';
    }

    private boolean isIdentPart(char ch) {
        return isIdentStart(ch) || (ch >= '0' && ch <= '9');
    }

    private CToken readIdent(char first, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        while (true) {
            char ch = readChar();
            if (isIdentPart(ch)) {
                sb.append(ch);
            } else {
                backChar(ch);
                break;
            }
        }
        String identText = sb.toString();
        Integer keyword = (Integer) rule.get(identText);
        int type = (keyword == null) ? CToken.TK_IDENT : keyword.intValue();
        return new CToken(type, lineNo, startCol, identText);
    }

    private CToken readNumber(char first, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        char ch;

        if (first == '0') {
            ch = readChar();
            if (ch == 'x' || ch == 'X') {
                sb.append(ch);
                while (true) {
                    ch = readChar();
                    if (isHexDigit(ch)) {
                        sb.append(ch);
                    } else {
                        backChar(ch);
                        break;
                    }
                }
                return numberToken(sb.toString(), startCol);
            }
            if (ch >= '0' && ch <= '7') {
                sb.append(ch);
                while (true) {
                    ch = readChar();
                    if (ch >= '0' && ch <= '7') {
                        sb.append(ch);
                    } else {
                        backChar(ch);
                        break;
                    }
                }
                return numberToken(sb.toString(), startCol);
            }
            backChar(ch); // '0' 単体
            return numberToken(sb.toString(), startCol);
        }

        while (true) {
            ch = readChar();
            if (Character.isDigit(ch)) {
                sb.append(ch);
            } else {
                backChar(ch);
                break;
            }
        }
        return numberToken(sb.toString(), startCol);
    }

    private boolean isHexDigit(char ch) {
        return (ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'f') || (ch >= 'A' && ch <= 'F');
    }

    private CToken readMaybeDouble(int startCol, char expectedSecond, int doubleType, String doubleText, int singleType,
            String singleText) {
        char next = readChar();
        if (next == expectedSecond) {
            return new CToken(doubleType, lineNo, startCol, doubleText);
        }
        backChar(next);
        return new CToken(singleType, lineNo, startCol, singleText);
    }

    private CToken numberToken(String text, int startCol) {
        boolean isHex = text.startsWith("0x") || text.startsWith("0X");
        boolean isOct = !isHex && text.length() > 1 && text.charAt(0) == '0';
        try {
            int val = Integer.decode(text);
            if (isHex || isOct) {
                if (val > MAX_U16) {
                    return new CToken(CToken.TK_ILL, lineNo, startCol, text);
                }
            } else if (val > MAX_DEC) {
                return new CToken(CToken.TK_ILL, lineNo, startCol, text);
            }
        } catch (NumberFormatException e) {
            return new CToken(CToken.TK_ILL, lineNo, startCol, text);
        }
        return new CToken(CToken.TK_NUM, lineNo, startCol, text);
    }

    private boolean skipInlineComment() {
        while (true) {
            char ch = readChar();
            if (ch == '\n') {
                return true; // end of line comment, keep scanning
            }
            if (ch == EOF) {
                return false; // EOF reached inside comment
            }
        }
    }

    private boolean skipBlockComment() {
        char ch;
        while (true) {
            ch = readChar();
            if (ch == EOF) {
                return false;
            }
            if (ch == '*') {
                char next = readChar();
                if (next == '/') {
                    return true;
                }
                backChar(next);
            }
        }
    }
}
