import com.expressive.calc.MathEngine;
import com.expressive.calc.ProgrammerEngine;
import com.expressive.calc.UnitConverter;
import java.util.List;

public class EngineTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void expectExpr(String expr, boolean deg, double ans, String expected) {
        MathEngine.EvalResult r = MathEngine.evaluate(expr, deg, ans, 10, true);
        if (r.ok && expected.equals(r.formatted)) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL expr [" + expr + "]: expected '" + expected
                    + "' got ok=" + r.ok + " formatted='" + r.formatted + "' err='" + r.error + "'");
        }
    }

    private static void expectErr(String expr, boolean deg) {
        MathEngine.EvalResult r = MathEngine.evaluate(expr, deg, 0, 10, true);
        if (!r.ok) passed++;
        else {
            failed++;
            System.err.println("FAIL expected error for [" + expr + "] but got '" + r.formatted + "'");
        }
    }

    private static void expectEq(String label, String actual, String expected) {
        if (expected.equals(actual)) passed++;
        else {
            failed++;
            System.err.println("FAIL " + label + ": expected '" + expected + "' got '" + actual + "'");
        }
    }

    public static void main(String[] args) {
        // Basic & floating point cleanup
        expectExpr("2+3×4", true, 0, "14");
        expectExpr("0.1+0.2", true, 0, "0.3");
        expectExpr("(10+5)÷3", true, 0, "5");
        expectExpr("1234567+1", true, 0, "1,234,568");
        expectExpr("−5+12", true, 0, "7");

        // Implicit multiplication
        expectExpr("2(3+4)", true, 0, "14");
        expectExpr("(2)(3)", true, 0, "6");
        expectExpr("2√9", true, 0, "6");
        expectExpr("3sin(30)", true, 0, "1.5");

        // Smart percentage
        expectExpr("200+10%", true, 0, "220");
        expectExpr("200−10%", true, 0, "180");
        expectExpr("200×10%", true, 0, "20");
        expectExpr("50%", true, 0, "0.5");
        expectExpr("100+10%+10%", true, 0, "121");
        expectExpr("abs(−42)", true, 0, "42");
        expectExpr("10^(3)", true, 0, "1,000");

        // Trig & exact values
        expectExpr("sin(30)", true, 0, "0.5");
        expectExpr("cos(90)", true, 0, "0");
        expectExpr("tan(45)", true, 0, "1");
        expectExpr("sin⁻¹(0.5)", true, 0, "30");
        expectExpr("sin(π÷2)", false, 0, "1");
        expectErr("tan(90)", true);

        // Scientific & powers & factorial
        expectExpr("2^3^2", true, 0, "512");
        expectExpr("5!", true, 0, "120");
        expectExpr("0!", true, 0, "1");
        expectExpr("log(1000)", true, 0, "3");
        expectExpr("ln(e)", true, 0, "1");
        expectExpr("∛27", true, 0, "3");
        expectExpr("Ans+8", true, 42, "50");
        expectExpr("sin(30", true, 0, "0.5"); // auto-close paren

        // Errors
        expectErr("5÷0", true);
        expectErr("√−4", true);
        expectErr("ln(0)", true);
        expectErr("asin(2)", true);

        // Programmer engine
        ProgrammerEngine p = new ProgrammerEngine();
        p.setBase(ProgrammerEngine.BASE_HEX);
        p.appendDigit('F');
        p.appendDigit('F');
        expectEq("HEX FF -> DEC", p.format(p.getValue(), ProgrammerEngine.BASE_DEC), "255");
        expectEq("HEX FF -> BIN", p.format(p.getValue(), ProgrammerEngine.BASE_BIN), "1111 1111");
        p.applyOp("AND");
        p.setBase(ProgrammerEngine.BASE_BIN);
        p.appendDigit('1'); p.appendDigit('0'); p.appendDigit('1'); p.appendDigit('0');
        p.equalsOp();
        expectEq("FF AND 1010 -> DEC", p.format(p.getValue(), ProgrammerEngine.BASE_DEC), "10");

        // Unit Converter
        List<UnitConverter.Category> cats = UnitConverter.getCategories();
        expectEq("11 converter categories", String.valueOf(cats.size()), "11");
        UnitConverter.Category temp = cats.get(2); // Temp
        double f = UnitConverter.convert(temp, 0, 1, 100.0); // 100°C -> °F
        expectEq("100C -> 212F", MathEngine.formatNumber(f, 4, false), "212");
        double km = UnitConverter.convert(cats.get(0), 5, 9, 1.0); // 1 km -> mi
        expectEq("1km -> mi", MathEngine.formatNumber(km, 4, false), "0.6214");

        System.out.println("UNIT TESTS: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }
}
