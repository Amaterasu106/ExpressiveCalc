package com.expressive.calc;

import java.util.Locale;

/* loaded from: classes.dex */
public class ProgrammerEngine {
    public static final int BASE_BIN = 2;
    public static final int BASE_DEC = 10;
    public static final int BASE_HEX = 16;
    public static final int BASE_OCT = 8;
    public static final int WORD_BYTE = 8;
    public static final int WORD_DWORD = 32;
    public static final int WORD_QWORD = 64;
    public static final int WORD_WORD = 16;
    private int base = 10;
    private int wordBits = 64;
    private long currentVal = 0;
    private long accumulator = 0;
    private String pendingOp = null;
    private boolean resetOnNextDigit = true;

    public int getBase() {
        return this.base;
    }

    public void setBase(int i) {
        this.base = i;
    }

    public int getWordBits() {
        return this.wordBits;
    }

    public void cycleWordBits() {
        switch (this.wordBits) {
            case 16:
                this.wordBits = 8;
                break;
            case WORD_DWORD /* 32 */:
                this.wordBits = 16;
                break;
            case WORD_QWORD /* 64 */:
                this.wordBits = 32;
                break;
            default:
                this.wordBits = 64;
                break;
        }
        this.currentVal = mask(this.currentVal);
        this.accumulator = mask(this.accumulator);
    }

    public String getWordLabel() {
        switch (this.wordBits) {
            case 8:
                return "BYTE";
            case 16:
                return "WORD";
            case WORD_DWORD /* 32 */:
                return "DWORD";
            default:
                return "QWORD";
        }
    }

    public long getValue() {
        return mask(this.currentVal);
    }

    public String getPendingText() {
        if (this.pendingOp == null) {
            return "";
        }
        return format(this.accumulator, this.base) + " " + this.pendingOp;
    }

    public void clear() {
        this.currentVal = 0L;
        this.accumulator = 0L;
        this.pendingOp = null;
        this.resetOnNextDigit = true;
    }

    public void backspace() {
        if (this.resetOnNextDigit) {
            this.currentVal = 0L;
            return;
        }
        String unsignedStr = unsignedStr(this.currentVal, this.base);
        if (unsignedStr.length() <= 1) {
            this.currentVal = 0L;
        } else {
            this.currentVal = mask(parseUnsigned(unsignedStr.substring(0, unsignedStr.length() - 1), this.base));
        }
    }

    public void appendDigit(char c) {
        int digit = Character.digit(c, this.base);
        if (digit < 0) {
            return;
        }
        if (this.resetOnNextDigit) {
            this.currentVal = digit;
            this.resetOnNextDigit = false;
            return;
        }
        String unsignedStr = unsignedStr(this.currentVal, this.base);
        if (unsignedStr.equals("0")) {
            unsignedStr = "";
        }
        try {
            long parseUnsigned = parseUnsigned(unsignedStr + Character.toUpperCase(c), this.base);
            if (fitsWord(parseUnsigned)) {
                this.currentVal = mask(parseUnsigned);
            }
        } catch (NumberFormatException e) {
        }
    }

    public void negate() {
        this.currentVal = mask(-this.currentVal);
    }

    public void bitwiseNot() {
        this.currentVal = mask(~this.currentVal);
        this.resetOnNextDigit = true;
    }

    public void applyOp(String str) {
        if (this.pendingOp != null && !this.resetOnNextDigit) {
            computePending();
        } else {
            this.accumulator = this.currentVal;
        }
        this.pendingOp = str;
        this.resetOnNextDigit = true;
    }

    public void equalsOp() {
        if (this.pendingOp != null) {
            computePending();
            this.pendingOp = null;
        }
        this.resetOnNextDigit = true;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void computePending() {
        char c;
        long signExtend = signExtend(this.accumulator);
        long signExtend2 = signExtend(this.currentVal);
        String str = this.pendingOp;
        switch (str.hashCode()) {
            case 43:
                if (str.equals("+")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 215:
                if (str.equals("×")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 247:
                if (str.equals("÷")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 1920:
                if (str.equals("<<")) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 1984:
                if (str.equals(">>")) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 2531:
                if (str.equals("OR")) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 8722:
                if (str.equals("−")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 64951:
                if (str.equals("AND")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 76514:
                if (str.equals("MOD")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 87099:
                if (str.equals("XOR")) {
                    c = 7;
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
                signExtend2 += signExtend;
                break;
            case 1:
                signExtend2 = signExtend - signExtend2;
                break;
            case 2:
                signExtend2 *= signExtend;
                break;
            case 3:
                if (signExtend2 != 0) {
                    signExtend2 = signExtend / signExtend2;
                    break;
                } else {
                    signExtend2 = 0;
                    break;
                }
            case 4:
                if (signExtend2 != 0) {
                    signExtend2 = signExtend % signExtend2;
                    break;
                } else {
                    signExtend2 = 0;
                    break;
                }
            case 5:
                signExtend2 &= signExtend;
                break;
            case 6:
                signExtend2 |= signExtend;
                break;
            case 7:
                signExtend2 ^= signExtend;
                break;
            case '\b':
                signExtend2 = signExtend << ((int) (signExtend2 & 63));
                break;
            case '\t':
                signExtend2 = mask(signExtend) >>> ((int) (signExtend2 & 63));
                break;
        }
        this.currentVal = mask(signExtend2);
        this.accumulator = this.currentVal;
    }

    public long mask(long j) {
        return this.wordBits == 64 ? j : j & ((1 << this.wordBits) - 1);
    }

    private long signExtend(long j) {
        long mask = mask(j);
        if (this.wordBits == 64) {
            return mask;
        }
        long j2 = 1 << (this.wordBits - 1);
        return (mask ^ j2) - j2;
    }

    private boolean fitsWord(long j) {
        return this.wordBits == 64 || (j >>> this.wordBits) == 0;
    }

    private long parseUnsigned(String str, int i) {
        return Long.parseUnsignedLong(str, i);
    }

    private String unsignedStr(long j, int i) {
        return Long.toUnsignedString(mask(j), i).toUpperCase(Locale.US);
    }

    public String format(long j, int i) {
        if (i == 10) {
            return String.valueOf(signExtend(j));
        }
        String unsignedStr = unsignedStr(j, i);
        if (i == 2) {
            return group(unsignedStr, 4, ' ');
        }
        if (i == 16) {
            return group(unsignedStr, 4, ' ');
        }
        if (i == 8) {
            return group(unsignedStr, 3, ' ');
        }
        return unsignedStr;
    }

    private String group(String str, int i, char c) {
        StringBuilder sb = new StringBuilder();
        int length = str.length();
        for (int i2 = 0; i2 < length; i2++) {
            if (i2 > 0 && (length - i2) % i == 0) {
                sb.append(c);
            }
            sb.append(str.charAt(i2));
        }
        return sb.toString();
    }
}
