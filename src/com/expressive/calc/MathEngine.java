package com.expressive.calc;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class MathEngine {
    private static final double GOLDEN_RATIO = 1.618033988749895d;

    /* compiled from: D8$$SyntheticClass */
    /* renamed from: com.expressive.calc.MathEngine$0, reason: invalid class name */
    public final /* synthetic */ class AnonymousClass0 {
        public static /* synthetic */ BigDecimal m(BigDecimal bigDecimal) {
            return bigDecimal.signum() == 0 ? new BigDecimal(BigInteger.ZERO, 0) : bigDecimal.stripTrailingZeros();
        }
    }

    private enum TokenType {
        NUMBER,
        OP,
        FUNC,
        LPAREN,
        RPAREN,
        POSTFIX
    }

    public static class EvalResult {
        public final String error;
        public final String formatted;
        public final boolean ok;
        public final double value;

        private EvalResult(boolean z, double d, String str, String str2) {
            this.ok = z;
            this.value = d;
            this.formatted = str;
            this.error = str2;
        }

        public static EvalResult success(double d, String str) {
            return new EvalResult(true, d, str, null);
        }

        public static EvalResult error(String str) {
            return new EvalResult(false, Double.NaN, null, str);
        }
    }

    private static class Token {
        final double num;
        final String text;
        final TokenType type;

        Token(TokenType tokenType, String str, double d) {
            this.type = tokenType;
            this.text = str;
            this.num = d;
        }
    }

    public static EvalResult evaluate(String str, boolean z, double d, int i, boolean z2) {
        if (str == null) {
            return EvalResult.error("");
        }
        String replace = str.trim().replace(",", "").replace(" ", "").replace("−", "-").replace("–", "-").replace("×", "*").replace("÷", "/").replace("·", "*").replace("Π", "π").replace("pi", "π");
        if (replace.isEmpty()) {
            return EvalResult.error("");
        }
        int i2 = 0;
        for (int i3 = 0; i3 < replace.length(); i3++) {
            char charAt = replace.charAt(i3);
            if (charAt == '(') {
                i2++;
            } else if (charAt == ')') {
                i2--;
            }
        }
        if (i2 > 0) {
            StringBuilder sb = new StringBuilder(replace);
            for (int i4 = 0; i4 < i2; i4++) {
                sb.append(')');
            }
            replace = sb.toString();
        }
        try {
            List<Token> list = tokenize(replace, d);
            if (list.isEmpty()) {
                return EvalResult.error("");
            }
            try {
                Parser parser = new Parser(list, z);
                double parseExpression = parser.parseExpression();
                if (parser.hasMore()) {
                    return EvalResult.error("Syntax error");
                }
                if (Double.isNaN(parseExpression)) {
                    return EvalResult.error("Domain error");
                }
                if (Double.isInfinite(parseExpression)) {
                    return EvalResult.error("Too large");
                }
                if (Math.abs(parseExpression) < 1.0E-14d) {
                    parseExpression = 0.0d;
                }
                return EvalResult.success(parseExpression, formatNumber(parseExpression, i, z2));
            } catch (ArithmeticException e) {
                return EvalResult.error(e.getMessage() != null ? e.getMessage() : "Math error");
            } catch (Exception e2) {
                return EvalResult.error("Invalid expression");
            }
        } catch (IllegalArgumentException e3) {
            return EvalResult.error(e3.getMessage());
        }
    }

    private static List<Token> tokenize(String str, double ans) {
        List<Token> raw = new ArrayList<>();
        int length = str.length();
        int i = 0;
        while (i < length) {
            char c = str.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                boolean hasDot = false;
                int j = i;
                while (j < length) {
                    char ch = str.charAt(j);
                    if (Character.isDigit(ch)) {
                        j++;
                    } else if (ch == '.' && !hasDot) {
                        j++;
                        hasDot = true;
                    } else if ((ch == 'E' || ch == 'e')
                            && j > i
                            && j + 1 < length
                            && (Character.isDigit(str.charAt(j + 1)) || str.charAt(j + 1) == '+' || str.charAt(j + 1) == '-')
                            && !startsWithFunc(str, j)) {
                        j++;
                        if (j < length && (str.charAt(j) == '+' || str.charAt(j) == '-')) {
                            j++;
                        }
                        while (j < length && Character.isDigit(str.charAt(j))) {
                            j++;
                        }
                        break;
                    } else {
                        break;
                    }
                }
                String numStr = str.substring(i, j);
                if (numStr.equals(".")) {
                    throw new IllegalArgumentException("Invalid number");
                }
                raw.add(new Token(TokenType.NUMBER, numStr, Double.parseDouble(numStr)));
                i = j;
            } else if (c == 'π') {
                raw.add(new Token(TokenType.NUMBER, "π", Math.PI));
                i++;
            } else if (c == 'φ') {
                raw.add(new Token(TokenType.NUMBER, "φ", GOLDEN_RATIO));
                i++;
            } else if (c == '√') {
                raw.add(new Token(TokenType.FUNC, "sqrt", 0.0d));
                i++;
            } else if (c == '∛') {
                raw.add(new Token(TokenType.FUNC, "cbrt", 0.0d));
                i++;
            } else if (c == '(') {
                raw.add(new Token(TokenType.LPAREN, "(", 0.0d));
                i++;
            } else if (c == ')') {
                raw.add(new Token(TokenType.RPAREN, ")", 0.0d));
                i++;
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^') {
                raw.add(new Token(TokenType.OP, String.valueOf(c), 0.0d));
                i++;
            } else if (c == '!' || c == '%') {
                raw.add(new Token(TokenType.POSTFIX, String.valueOf(c), 0.0d));
                i++;
            } else if (c == '²') {
                raw.add(new Token(TokenType.OP, "^", 0.0d));
                raw.add(new Token(TokenType.NUMBER, "2", 2.0d));
                i++;
            } else if (c == '³') {
                raw.add(new Token(TokenType.OP, "^", 0.0d));
                raw.add(new Token(TokenType.NUMBER, "3", 3.0d));
                i++;
            } else if (Character.isLetter(c)) {
                int j = i;
                while (j < length && (Character.isLetter(str.charAt(j)) || str.charAt(j) == '⁻' || str.charAt(j) == '¹')) {
                    j++;
                }
                String ident = str.substring(i, j);
                if (ident.equals("e")) {
                    raw.add(new Token(TokenType.NUMBER, "e", Math.E));
                } else if (ident.equalsIgnoreCase("Ans")) {
                    raw.add(new Token(TokenType.NUMBER, "Ans", ans));
                } else {
                    raw.add(new Token(TokenType.FUNC, normalizeFunc(ident), 0.0d));
                }
                i = j;
            } else {
                throw new IllegalArgumentException("Invalid symbol");
            }
        }

        // Insert implicit multiplication tokens (e.g. 2π, 2(3), (1)(2), 5!2).
        List<Token> out = new ArrayList<>();
        for (int k = 0; k < raw.size(); k++) {
            Token curr = raw.get(k);
            if (!out.isEmpty()) {
                Token prev = out.get(out.size() - 1);
                boolean prevEndsVal = prev.type == TokenType.NUMBER || prev.type == TokenType.RPAREN || prev.type == TokenType.POSTFIX;
                boolean currStartsVal = curr.type == TokenType.NUMBER || curr.type == TokenType.LPAREN || curr.type == TokenType.FUNC;
                if (prevEndsVal && currStartsVal) {
                    out.add(new Token(TokenType.OP, "*", 0.0d));
                }
            }
            out.add(curr);
        }
        return out;
    }

    private static boolean startsWithFunc(String str, int i) {
        return str.substring(i).startsWith("exp");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private static String normalizeFunc(String str) {
        char c;
        switch (str.hashCode()) {
            case -1354386657:
                if (str.equals("cosh⁻¹")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -902010322:
                if (str.equals("sinh⁻¹")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -880769339:
                if (str.equals("tanh⁻¹")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 95103845:
                if (str.equals("cos⁻¹")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 109696630:
                if (str.equals("sin⁻¹")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 110381823:
                if (str.equals("tan⁻¹")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                return "asin";
            case 1:
                return "acos";
            case 2:
                return "atan";
            case 3:
                return "asinh";
            case 4:
                return "acosh";
            case 5:
                return "atanh";
            default:
                return str.toLowerCase(Locale.US);
        }
    }

    private static class Parser {
        private final boolean deg;
        private int pos = 0;
        private final List<Token> tokens;

        Parser(List<Token> list, boolean z) {
            this.tokens = list;
            this.deg = z;
        }

        boolean hasMore() {
            return this.pos < this.tokens.size();
        }

        Token peek() {
            if (this.pos < this.tokens.size()) {
                return this.tokens.get(this.pos);
            }
            return null;
        }

        Token next() {
            List<Token> list = this.tokens;
            int i = this.pos;
            this.pos = i + 1;
            return list.get(i);
        }

        double parseExpression() {
            double parseTerm = parseTerm();
            while (hasMore()) {
                Token peek = peek();
                if (peek.type != TokenType.OP || (!peek.text.equals("+") && !peek.text.equals("-"))) {
                    break;
                }
                String str = next().text;
                if (isStandalonePercent(this.pos)) {
                    double d = ((hasMore() && peek().type == TokenType.OP && (peek().text.equals("+") || peek().text.equals("-")) && next().text.equals("-")) ? -1.0d : 1.0d) * next().num;
                    if (hasMore() && peek().type == TokenType.POSTFIX && peek().text.equals("%")) {
                        next();
                    }
                    double d2 = (d / 100.0d) * parseTerm;
                    parseTerm = str.equals("+") ? parseTerm + d2 : parseTerm - d2;
                } else {
                    double parseTerm2 = parseTerm();
                    parseTerm = str.equals("+") ? parseTerm + parseTerm2 : parseTerm - parseTerm2;
                }
            }
            return parseTerm;
        }

        private boolean isStandalonePercent(int i) {
            int i2;
            if (i < this.tokens.size() && this.tokens.get(i).type == TokenType.OP && (this.tokens.get(i).text.equals("+") || this.tokens.get(i).text.equals("-"))) {
                i++;
            }
            if (i >= this.tokens.size() || this.tokens.get(i).type != TokenType.NUMBER || (i2 = i + 1) >= this.tokens.size() || this.tokens.get(i2).type != TokenType.POSTFIX || !this.tokens.get(i2).text.equals("%")) {
                return false;
            }
            int i3 = i2 + 1;
            if (i3 >= this.tokens.size()) {
                return true;
            }
            Token token = this.tokens.get(i3);
            if (token.type != TokenType.RPAREN) {
                if (token.type != TokenType.OP) {
                    return false;
                }
                if (!token.text.equals("+") && !token.text.equals("-")) {
                    return false;
                }
            }
            return true;
        }

        double parseTerm() {
            double parseUnary = parseUnary();
            while (hasMore()) {
                Token peek = peek();
                if (peek.type != TokenType.OP || (!peek.text.equals("*") && !peek.text.equals("/"))) {
                    break;
                }
                String str = next().text;
                double parseUnary2 = parseUnary();
                if (str.equals("*")) {
                    parseUnary *= parseUnary2;
                } else {
                    if (parseUnary2 == 0.0d) {
                        throw new ArithmeticException("Can't divide by 0");
                    }
                    parseUnary /= parseUnary2;
                }
            }
            return parseUnary;
        }

        double parseUnary() {
            if (hasMore()) {
                Token peek = peek();
                if (peek.type == TokenType.OP && peek.text.equals("+")) {
                    next();
                    return parseUnary();
                }
                if (peek.type == TokenType.OP && peek.text.equals("-")) {
                    next();
                    return -parseUnary();
                }
            }
            return parsePower();
        }

        double parsePower() {
            double parsePostfix = parsePostfix();
            if (hasMore() && peek().type == TokenType.OP && peek().text.equals("^")) {
                next();
                double parseUnary = parseUnary();
                if (parsePostfix < 0.0d && parseUnary != Math.rint(parseUnary)) {
                    throw new ArithmeticException("Domain error");
                }
                double pow = Math.pow(parsePostfix, parseUnary);
                if (Double.isNaN(pow)) {
                    throw new ArithmeticException("Domain error");
                }
                return pow;
            }
            return parsePostfix;
        }

        double parsePostfix() {
            double parsePrimary = parsePrimary();
            while (hasMore() && peek().type == TokenType.POSTFIX) {
                String str = next().text;
                if (str.equals("%")) {
                    parsePrimary /= 100.0d;
                } else if (str.equals("!")) {
                    parsePrimary = MathEngine.factorial(parsePrimary);
                }
            }
            return parsePrimary;
        }

        double parsePrimary() {
            double parseUnary;
            if (!hasMore()) {
                throw new IllegalArgumentException("Incomplete");
            }
            Token next = next();
            if (next.type == TokenType.NUMBER) {
                return next.num;
            }
            if (next.type == TokenType.LPAREN) {
                double parseExpression = parseExpression();
                if (hasMore() && peek().type == TokenType.RPAREN) {
                    next();
                }
                return parseExpression;
            }
            if (next.type == TokenType.FUNC) {
                if (hasMore() && peek().type == TokenType.LPAREN) {
                    next();
                    parseUnary = parseExpression();
                    if (hasMore() && peek().type == TokenType.RPAREN) {
                        next();
                    }
                } else {
                    parseUnary = parseUnary();
                }
                return applyFunc(next.text, parseUnary);
            }
            throw new IllegalArgumentException("Syntax error");
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        private double applyFunc(String str, double d) {
            char c;
            switch (str.hashCode()) {
                case 3458:
                    if (str.equals("ln")) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case 96370:
                    if (str.equals("abs")) {
                        c = 17;
                        break;
                    }
                    c = 65535;
                    break;
                case 98695:
                    if (str.equals("cos")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 100893:
                    if (str.equals("exp")) {
                        c = 16;
                        break;
                    }
                    c = 65535;
                    break;
                case 107332:
                    if (str.equals("log")) {
                        c = '\r';
                        break;
                    }
                    c = 65535;
                    break;
                case 113880:
                    if (str.equals("sin")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 114593:
                    if (str.equals("tan")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 2988422:
                    if (str.equals("acos")) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 3003607:
                    if (str.equals("asin")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 3004320:
                    if (str.equals("atan")) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 3047137:
                    if (str.equals("cbrt")) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case 3059649:
                    if (str.equals("cosh")) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 3530384:
                    if (str.equals("sinh")) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case 3538208:
                    if (str.equals("sqrt")) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case 3552487:
                    if (str.equals("tanh")) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case 92641186:
                    if (str.equals("acosh")) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case 93111921:
                    if (str.equals("asinh")) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 93134024:
                    if (str.equals("atanh")) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    if (this.deg) {
                        d = Math.toRadians(d);
                    }
                    return MathEngine.cleanTrig(Math.sin(d));
                case 1:
                    if (this.deg) {
                        d = Math.toRadians(d);
                    }
                    return MathEngine.cleanTrig(Math.cos(d));
                case 2:
                    if (this.deg) {
                        if (Math.abs((((d % 180.0d) + 180.0d) % 180.0d) - 90.0d) < 1.0E-10d) {
                            throw new ArithmeticException("Undefined");
                        }
                        return MathEngine.cleanTrig(Math.tan(Math.toRadians(d)));
                    }
                    if (Math.abs((((d % 3.141592653589793d) + 3.141592653589793d) % 3.141592653589793d) - 1.5707963267948966d) < 1.0E-10d) {
                        throw new ArithmeticException("Undefined");
                    }
                    return MathEngine.cleanTrig(Math.tan(d));
                case 3:
                    if (d < -1.0d || d > 1.0d) {
                        throw new ArithmeticException("Domain error");
                    }
                    return this.deg ? Math.toDegrees(Math.asin(d)) : Math.asin(d);
                case 4:
                    if (d < -1.0d || d > 1.0d) {
                        throw new ArithmeticException("Domain error");
                    }
                    return this.deg ? Math.toDegrees(Math.acos(d)) : Math.acos(d);
                case 5:
                    return this.deg ? Math.toDegrees(Math.atan(d)) : Math.atan(d);
                case 6:
                    return Math.sinh(d);
                case 7:
                    return Math.cosh(d);
                case '\b':
                    return Math.tanh(d);
                case '\t':
                    return Math.log(d + Math.sqrt((d * d) + 1.0d));
                case ProgrammerEngine.BASE_DEC /* 10 */:
                    if (d < 1.0d) {
                        throw new ArithmeticException("Domain error");
                    }
                    return Math.log(d + Math.sqrt((d * d) - 1.0d));
                case 11:
                    if (d <= -1.0d || d >= 1.0d) {
                        throw new ArithmeticException("Domain error");
                    }
                    return Math.log((d + 1.0d) / (1.0d - d)) * 0.5d;
                case '\f':
                    if (d <= 0.0d) {
                        throw new ArithmeticException("Domain error");
                    }
                    return Math.log(d);
                case '\r':
                    if (d <= 0.0d) {
                        throw new ArithmeticException("Domain error");
                    }
                    return Math.log10(d);
                case 14:
                    if (d < 0.0d) {
                        throw new ArithmeticException("Domain error");
                    }
                    return Math.sqrt(d);
                case 15:
                    return Math.cbrt(d);
                case 16:
                    return Math.exp(d);
                case 17:
                    return Math.abs(d);
                default:
                    throw new IllegalArgumentException("Unknown function");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static double cleanTrig(double d) {
        if (Math.abs(d) < 1.0E-13d) {
            return 0.0d;
        }
        if (Math.abs(d - 1.0d) < 1.0E-13d) {
            return 1.0d;
        }
        if (Math.abs(1.0d + d) < 1.0E-13d) {
            return -1.0d;
        }
        if (Math.abs(d - 0.5d) < 1.0E-13d) {
            return 0.5d;
        }
        if (Math.abs(0.5d + d) < 1.0E-13d) {
            return -0.5d;
        }
        return d;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static double factorial(double d) {
        if (d < 0.0d && d == Math.rint(d)) {
            throw new ArithmeticException("Domain error");
        }
        if (d > 170.0d) {
            throw new ArithmeticException("Too large");
        }
        double d2 = 1.0d;
        if (d == Math.rint(d)) {
            for (int i = 2; i <= ((int) d); i++) {
                d2 *= i;
            }
            return d2;
        }
        return gamma(d + 1.0d);
    }

    private static double gamma(double d) {
        double[] dArr = {676.5203681218851d, -1259.1392167224028d, 771.3234287776531d, -176.6150291621406d, 12.507343278686905d, -0.13857109526572012d, 9.984369578019572E-6d, 1.5056327351493116E-7d};
        if (d < 0.5d) {
            return 3.141592653589793d / (Math.sin(d * 3.141592653589793d) * gamma(1.0d - d));
        }
        double d2 = d - 1.0d;
        double d3 = 0.9999999999998099d;
        for (int i = 0; i < 8; i++) {
            d3 += dArr[i] / ((i + d2) + 1.0d);
        }
        double d4 = (8.0d + d2) - 0.5d;
        return Math.sqrt(6.283185307179586d) * Math.pow(d4, d2 + 0.5d) * Math.exp(-d4) * d3;
    }

    public static String formatNumber(double d, int i, boolean z) {
        if (Double.isNaN(d)) {
            return "Error";
        }
        if (Double.isInfinite(d)) {
            return "Too large";
        }
        if (d == 0.0d || Math.abs(d) < 1.0E-14d) {
            return "0";
        }
        double abs = Math.abs(d);
        try {
            BigDecimal bigDecimal = new BigDecimal(d, new MathContext(Math.min(13, i + 2), RoundingMode.HALF_UP));
            int i2 = 0;
            if (abs >= 1.0E12d || abs < 1.0E-7d) {
                StringBuilder sb = new StringBuilder("0.");
                while (i2 < Math.min(i, 8)) {
                    sb.append("#");
                    i2++;
                }
                sb.append("E0");
                return new DecimalFormat(sb.toString(), DecimalFormatSymbols.getInstance(Locale.US)).format(bigDecimal.doubleValue()).replace("-", "−").replace("E", "×10^");
            }
            BigDecimal m = AnonymousClass0.m(bigDecimal.setScale(i, RoundingMode.HALF_UP));
            if (m.compareTo(BigDecimal.ZERO) == 0) {
                return "0";
            }
            String plainString = m.toPlainString();
            boolean startsWith = plainString.startsWith("-");
            if (startsWith) {
                plainString = plainString.substring(1);
            }
            int indexOf = plainString.indexOf(46);
            String substring = indexOf >= 0 ? plainString.substring(0, indexOf) : plainString;
            String substring2 = indexOf >= 0 ? plainString.substring(indexOf + 1) : "";
            if (z && substring.length() > 3) {
                StringBuilder sb2 = new StringBuilder();
                while (i2 < substring.length()) {
                    if (i2 > 0 && (substring.length() - i2) % 3 == 0) {
                        sb2.append(',');
                    }
                    sb2.append(substring.charAt(i2));
                    i2++;
                }
                substring = sb2.toString();
            }
            if (!substring2.isEmpty()) {
                substring = substring + "." + substring2;
            }
            return startsWith ? "−" + substring : substring;
        } catch (NumberFormatException e) {
            return String.valueOf(d);
        }
    }

    public static String prettifyExpression(String str, boolean z) {
        if (!z || str == null || str.isEmpty()) {
            return str;
        }
        StringBuilder sb = new StringBuilder();
        int length = str.length();
        int i = 0;
        while (i < length) {
            char charAt = str.charAt(i);
            if (Character.isDigit(charAt)) {
                int i2 = i;
                while (i2 < length && Character.isDigit(str.charAt(i2))) {
                    i2++;
                }
                String substring = str.substring(i, i2);
                if (!(i > 0 && str.charAt(i + (-1)) == '.') && substring.length() > 3) {
                    for (int i3 = 0; i3 < substring.length(); i3++) {
                        if (i3 > 0 && (substring.length() - i3) % 3 == 0) {
                            sb.append(',');
                        }
                        sb.append(substring.charAt(i3));
                    }
                } else {
                    sb.append(substring);
                }
                i = i2;
            } else {
                sb.append(charAt);
                i++;
            }
        }
        return sb.toString();
    }
}
