package com.expressive.calc;

import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class UnitConverter {

    public static class Unit {
        public final double factor;
        public final String name;
        public final String symbol;

        public Unit(String str, String str2, double d) {
            this.name = str;
            this.symbol = str2;
            this.factor = d;
        }
    }

    public static class Category {
        public final boolean isTemp;
        public final String name;
        public final Unit[] units;

        public Category(String str, boolean z, Unit[] unitArr) {
            this.name = str;
            this.isTemp = z;
            this.units = unitArr;
        }
    }

    public static List<Category> getCategories() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new Category("Length", false, new Unit[]{new Unit("Nanometer", "nm", 1.0E-9d), new Unit("Micrometer", "μm", 1.0E-6d), new Unit("Millimeter", "mm", 0.001d), new Unit("Centimeter", "cm", 0.01d), new Unit("Meter", "m", 1.0d), new Unit("Kilometer", "km", 1000.0d), new Unit("Inch", "in", 0.0254d), new Unit("Foot", "ft", 0.3048d), new Unit("Yard", "yd", 0.9144d), new Unit("Mile", "mi", 1609.344d), new Unit("Nautical Mile", "nmi", 1852.0d)}));
        arrayList.add(new Category("Weight", false, new Unit[]{new Unit("Milligram", "mg", 1.0E-6d), new Unit("Gram", "g", 0.001d), new Unit("Kilogram", "kg", 1.0d), new Unit("Metric Ton", "t", 1000.0d), new Unit("Ounce", "oz", 0.028349523125d), new Unit("Pound", "lb", 0.45359237d), new Unit("Stone", "st", 6.35029318d)}));
        arrayList.add(new Category("Temp", true, new Unit[]{new Unit("Celsius", "°C", 1.0d), new Unit("Fahrenheit", "°F", 1.0d), new Unit("Kelvin", "K", 1.0d), new Unit("Rankine", "°R", 1.0d)}));
        arrayList.add(new Category("Area", false, new Unit[]{new Unit("Sq Millimeter", "mm²", 1.0E-6d), new Unit("Sq Centimeter", "cm²", 1.0E-4d), new Unit("Sq Meter", "m²", 1.0d), new Unit("Hectare", "ha", 10000.0d), new Unit("Sq Kilometer", "km²", 1000000.0d), new Unit("Sq Inch", "in²", 6.4516E-4d), new Unit("Sq Foot", "ft²", 0.09290304d), new Unit("Sq Yard", "yd²", 0.83612736d), new Unit("Acre", "ac", 4046.8564224d), new Unit("Sq Mile", "mi²", 2589988.110336d)}));
        arrayList.add(new Category("Volume", false, new Unit[]{new Unit("Milliliter", "mL", 0.001d), new Unit("Liter", "L", 1.0d), new Unit("Cubic Meter", "m³", 1000.0d), new Unit("Teaspoon (US)", "tsp", 0.00492892159375d), new Unit("Tablespoon (US)", "tbsp", 0.01478676478125d), new Unit("Fluid Oz (US)", "fl oz", 0.0295735295625d), new Unit("Cup (US)", "cup", 0.2365882365d), new Unit("Pint (US)", "pt", 0.473176473d), new Unit("Quart (US)", "qt", 0.946352946d), new Unit("Gallon (US)", "gal", 3.785411784d)}));
        arrayList.add(new Category("Speed", false, new Unit[]{new Unit("Meter/sec", "m/s", 1.0d), new Unit("Km/hour", "km/h", 0.2777777777777778d), new Unit("Mile/hour", "mph", 0.44704d), new Unit("Foot/sec", "ft/s", 0.3048d), new Unit("Knot", "kn", 0.5144444444444445d), new Unit("Mach", "Ma", 340.29d)}));
        arrayList.add(new Category("Time", false, new Unit[]{new Unit("Millisecond", "ms", 0.001d), new Unit("Second", "s", 1.0d), new Unit("Minute", "min", 60.0d), new Unit("Hour", "h", 3600.0d), new Unit("Day", "d", 86400.0d), new Unit("Week", "wk", 604800.0d), new Unit("Month (30d)", "mo", 2592000.0d), new Unit("Year (365d)", "yr", 3.1536E7d)}));
        arrayList.add(new Category("Data", false, new Unit[]{new Unit("Bit", "b", 0.125d), new Unit("Byte", "B", 1.0d), new Unit("Kilobyte", "KB", 1000.0d), new Unit("Megabyte", "MB", 1000000.0d), new Unit("Gigabyte", "GB", 1.0E9d), new Unit("Terabyte", "TB", 1.0E12d), new Unit("Kibibyte", "KiB", 1024.0d), new Unit("Mebibyte", "MiB", 1048576.0d), new Unit("Gibibyte", "GiB", 1.073741824E9d), new Unit("Tebibyte", "TiB", 1.099511627776E12d)}));
        arrayList.add(new Category("Energy", false, new Unit[]{new Unit("Joule", "J", 1.0d), new Unit("Kilojoule", "kJ", 1000.0d), new Unit("Calorie", "cal", 4.184d), new Unit("Kilocalorie", "kcal", 4184.0d), new Unit("Watt-hour", "Wh", 3600.0d), new Unit("Kilowatt-hour", "kWh", 3600000.0d), new Unit("BTU", "BTU", 1055.05585262d)}));
        arrayList.add(new Category("Pressure", false, new Unit[]{new Unit("Pascal", "Pa", 1.0d), new Unit("Kilopascal", "kPa", 1000.0d), new Unit("Bar", "bar", 100000.0d), new Unit("Atmosphere", "atm", 101325.0d), new Unit("PSI", "psi", 6894.757293168d), new Unit("mmHg", "mmHg", 133.322387415d)}));
        arrayList.add(new Category("Angle", false, new Unit[]{new Unit("Degree", "°", 1.0d), new Unit("Radian", "rad", 57.29577951308232d), new Unit("Gradian", "grad", 0.9d), new Unit("Turn", "turn", 360.0d), new Unit("Arcminute", "′", 0.016666666666666666d), new Unit("Arcsecond", "″", 2.777777777777778E-4d)}));
        return arrayList;
    }

    public static double convert(Category category, int fromIndex, int toIndex, double value) {
        if (fromIndex == toIndex) {
            return value;
        }
        if (!category.isTemp) {
            return (value * category.units[fromIndex].factor) / category.units[toIndex].factor;
        }
        String fromSymbol = category.units[fromIndex].symbol;
        String toSymbol = category.units[toIndex].symbol;
        double celsius;
        switch (fromSymbol) {
            case "°F":
                celsius = ((value - 32.0d) * 5.0d) / 9.0d;
                break;
            case "K":
                celsius = value - 273.15d;
                break;
            case "°R":
                celsius = ((value - 491.67d) * 5.0d) / 9.0d;
                break;
            default:
                celsius = value;
                break;
        }
        switch (toSymbol) {
            case "°F":
                return ((celsius * 9.0d) / 5.0d) + 32.0d;
            case "K":
                return celsius + 273.15d;
            case "°R":
                return ((celsius + 273.15d) * 9.0d) / 5.0d;
            default:
                return celsius;
        }
    }
}
