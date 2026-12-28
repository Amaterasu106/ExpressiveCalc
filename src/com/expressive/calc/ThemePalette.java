package com.expressive.calc;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class ThemePalette {
    public static final String ID_BERRY = "berry";
    public static final String ID_BOTANICAL = "botanical";
    public static final String ID_CITRUS = "citrus";
    public static final String ID_DYNAMIC = "dynamic";
    public static final String ID_GRAPHITE = "graphite";
    public static final String ID_LAVENDER = "lavender";
    public static final String ID_OCEAN = "ocean";
    public static final String ID_TERRACOTTA = "terracotta";
    public final int acKeyBg;
    public final int acKeyFg;
    public final int digitKeyBg;
    public final int digitKeyFg;
    public final String displayName;
    public final int equalsKeyBg;
    public final int equalsKeyFg;
    public final int error;
    public final int errorContainer;
    public final String id;
    public final boolean isDark;
    public final int onErrorContainer;
    public final int onPrimary;
    public final int onPrimaryContainer;
    public final int onSecondaryContainer;
    public final int onSurface;
    public final int onSurfaceVariant;
    public final int onTertiaryContainer;
    public final int opKeyBg;
    public final int opKeyFg;
    public final int outline;
    public final int outlineVariant;
    public final int primary;
    public final int primaryContainer;
    public final int sciKeyBg;
    public final int sciKeyFg;
    public final int secondary;
    public final int secondaryContainer;
    public final int surface;
    public final int surfaceContainer;
    public final int surfaceContainerHigh;
    public final int surfaceContainerHighest;
    public final int surfaceContainerLow;
    public final int surfaceContainerLowest;
    public final int tertiary;
    public final int tertiaryContainer;

    public ThemePalette(String str, String str2, boolean z, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23) {
        this.id = str;
        this.displayName = str2;
        this.isDark = z;
        this.surface = i;
        this.surfaceContainerLowest = i2;
        this.surfaceContainerLow = i3;
        this.surfaceContainer = i4;
        int i24 = i5;
        this.surfaceContainerHigh = i24;
        this.surfaceContainerHighest = i6;
        this.onSurface = i7;
        this.onSurfaceVariant = i8;
        this.outline = i9;
        this.outlineVariant = i10;
        this.primary = i11;
        this.onPrimary = i12;
        this.primaryContainer = i13;
        this.onPrimaryContainer = i14;
        this.secondary = i15;
        this.secondaryContainer = i16;
        this.onSecondaryContainer = i17;
        this.tertiary = i18;
        this.tertiaryContainer = i19;
        this.onTertiaryContainer = i20;
        this.error = i21;
        this.errorContainer = i22;
        this.onErrorContainer = i23;
        this.digitKeyBg = z ? i24 : i2;
        this.digitKeyFg = i7;
        this.opKeyBg = i16;
        this.opKeyFg = i17;
        this.acKeyBg = i19;
        this.acKeyFg = i20;
        this.equalsKeyBg = i11;
        this.equalsKeyFg = i12;
        this.sciKeyBg = z ? i4 : i24;
        this.sciKeyFg = i7;
    }

    public static class ThemeOption {
        public final String id;
        public final String name;
        public final int swatchPrimary;
        public final int swatchSecondary;
        public final int swatchTertiary;

        public ThemeOption(String str, String str2, int i, int i2, int i3) {
            this.id = str;
            this.name = str2;
            this.swatchPrimary = i;
            this.swatchSecondary = i2;
            this.swatchTertiary = i3;
        }
    }

    public static List<ThemeOption> getOptions(Context context) {
        ArrayList arrayList = new ArrayList();
        if (Build.VERSION.SDK_INT >= 31) {
            ThemePalette resolve = resolve(context, ID_DYNAMIC, 1, false);
            arrayList.add(new ThemeOption(ID_DYNAMIC, "Dynamic", resolve.primary, resolve.secondaryContainer, resolve.tertiaryContainer));
        }
        arrayList.add(new ThemeOption(ID_LAVENDER, "Lavender", -10006364, -1515784, -10012));
        arrayList.add(new ThemeOption(ID_BOTANICAL, "Botanical", -13931697, -3282470, -204106));
        arrayList.add(new ThemeOption(ID_OCEAN, "Ocean", -16752220, -3021569, -4395801));
        arrayList.add(new ThemeOption(ID_TERRACOTTA, "Terracotta", -5882330, -9519, -3216931));
        arrayList.add(new ThemeOption(ID_CITRUS, "Citrus", -7578368, -8544, -2235905));
        arrayList.add(new ThemeOption(ID_BERRY, "Berry", -6541466, -10008, -3872769));
        arrayList.add(new ThemeOption(ID_GRAPHITE, "Graphite", -13749963, -2235930, -3283472));
        return arrayList;
    }

    public static boolean isNight(Context context, int i) {
        if (i == 2) {
            return true;
        }
        return i != 1 && (context.getResources().getConfiguration().uiMode & 48) == 32;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static ThemePalette resolve(Context context, String str, int i, boolean z) {
        char c;
        ThemePalette buildLavender;
        boolean isNight = isNight(context, i);
        switch (str.hashCode()) {
            case -1405039131:
                if (str.equals(ID_TERRACOTTA)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -1360142590:
                if (str.equals(ID_CITRUS)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 93627158:
                if (str.equals(ID_BERRY)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 100707468:
                if (str.equals(ID_GRAPHITE)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 105560318:
                if (str.equals(ID_OCEAN)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1894593785:
                if (str.equals(ID_BOTANICAL)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 2124767295:
                if (str.equals(ID_DYNAMIC)) {
                    c = 0;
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
                if (Build.VERSION.SDK_INT < 31) {
                    buildLavender = buildLavender(isNight);
                    break;
                } else {
                    buildLavender = buildDynamic(context, isNight);
                    break;
                }
            case 1:
                buildLavender = buildBotanical(isNight);
                break;
            case 2:
                buildLavender = buildOcean(isNight);
                break;
            case 3:
                buildLavender = buildTerracotta(isNight);
                break;
            case 4:
                buildLavender = buildCitrus(isNight);
                break;
            case 5:
                buildLavender = buildBerry(isNight);
                break;
            case 6:
                buildLavender = buildGraphite(isNight);
                break;
            default:
                buildLavender = buildLavender(isNight);
                break;
        }
        if (isNight && z) {
            return withAmoled(buildLavender);
        }
        return buildLavender;
    }

    private static ThemePalette withAmoled(ThemePalette themePalette) {
        return new ThemePalette(themePalette.id, themePalette.displayName, true, -16777216, -16777216, -16119283, -15658731, -15066592, -14408660, themePalette.onSurface, themePalette.onSurfaceVariant, themePalette.outline, -13750730, themePalette.primary, themePalette.onPrimary, themePalette.primaryContainer, themePalette.onPrimaryContainer, themePalette.secondary, themePalette.secondaryContainer, themePalette.onSecondaryContainer, themePalette.tertiary, themePalette.tertiaryContainer, themePalette.onTertiaryContainer, themePalette.error, themePalette.errorContainer, themePalette.onErrorContainer);
    }

    private static int sysColor(Context context, int i, int i2) {
        try {
            return context.getColor(i);
        } catch (Exception e) {
            return i2;
        }
    }

    private static int blend(int i, int i2, float f) {
        float f2 = 1.0f - f;
        return Color.rgb(Math.round((Color.red(i) * f2) + (Color.red(i2) * f)), Math.round((Color.green(i) * f2) + (Color.green(i2) * f)), Math.round((Color.blue(i) * f2) + (Color.blue(i2) * f)));
    }

    private static ThemePalette buildDynamic(Context context, boolean z) {
        if (Build.VERSION.SDK_INT < 31) {
            return buildLavender(z);
        }
        int sysColor = sysColor(context, android.R.color.system_accent1_100, -1384961);
        int sysColor2 = sysColor(context, android.R.color.system_accent1_200, -3097345);
        int sysColor3 = sysColor(context, android.R.color.system_accent1_600, -10006364);
        int sysColor4 = sysColor(context, android.R.color.system_accent1_700, -11585653);
        int sysColor5 = sysColor(context, android.R.color.system_accent1_800, -13099406);
        int sysColor6 = sysColor(context, android.R.color.system_accent1_900, -14614435);
        int sysColor7 = sysColor(context, android.R.color.system_accent2_100, -1515784);
        int sysColor8 = sysColor(context, android.R.color.system_accent2_200, -3357988);
        int sysColor9 = sysColor(context, android.R.color.system_accent2_700, -11910056);
        int sysColor10 = sysColor(context, android.R.color.system_accent2_900, -14870229);
        int sysColor11 = sysColor(context, android.R.color.system_accent3_100, -10012);
        int sysColor12 = sysColor(context, android.R.color.system_accent3_200, -1066808);
        int sysColor13 = sysColor(context, android.R.color.system_accent3_600, -8564128);
        int sysColor14 = sysColor(context, android.R.color.system_accent3_700, -10273976);
        int sysColor15 = sysColor(context, android.R.color.system_accent3_900, -13561571);
        int sysColor16 = sysColor(context, android.R.color.system_neutral1_10, -67585);
        int sysColor17 = sysColor(context, android.R.color.system_neutral1_50, -791049);
        int sysColor18 = sysColor(context, android.R.color.system_neutral1_100, -1646359);
        int sysColor19 = sysColor(context, android.R.color.system_neutral1_800, -13948624);
        int sysColor20 = sysColor(context, android.R.color.system_neutral1_900, -14869728);
        int sysColor21 = sysColor(context, android.R.color.system_neutral1_1000, -16777216);
        int sysColor22 = sysColor(context, android.R.color.system_neutral2_500, -8817538);
        int sysColor23 = sysColor(context, android.R.color.system_neutral2_300, -3488560);
        int sysColor24 = sysColor(context, android.R.color.system_neutral2_700, -11975345);
        if (!z) {
            return new ThemePalette(ID_DYNAMIC, "Dynamic", false, blend(sysColor16, sysColor17, 0.25f), -1, blend(sysColor16, sysColor17, 0.45f), sysColor17, blend(sysColor17, sysColor18, 0.5f), sysColor18, sysColor20, sysColor24, sysColor22, sysColor23, sysColor3, -1, sysColor, sysColor6, sysColor9, sysColor7, sysColor10, sysColor13, sysColor11, sysColor15, -5036514, -401700, -12513781);
        }
        int blend = blend(sysColor21, sysColor20, 0.72f);
        return new ThemePalette(ID_DYNAMIC, "Dynamic", true, blend, sysColor21, blend(blend, sysColor19, 0.35f), blend(blend, sysColor19, 0.58f), sysColor19, blend(sysColor19, sysColor24, 0.45f), sysColor18, sysColor23, sysColor22, sysColor24, sysColor2, sysColor5, sysColor4, sysColor, sysColor8, sysColor9, sysColor7, sysColor12, sysColor14, sysColor11, -870219, -7594728, -401700);
    }

    private static ThemePalette buildLavender(boolean z) {
        if (!z) {
            return new ThemePalette(ID_LAVENDER, "Lavender", false, -593157, -1, -922376, -1251596, -1712401, -2238999, -14935772, -11975594, -8817785, -3423018, -10006364, -1, -1384961, -14548899, -10331279, -1779208, -14805202, -7647381, -10010, -12974303, -5036514, -401700, -12513781);
        }
        return new ThemePalette(ID_LAVENDER, "Lavender", true, -15461863, -15856622, -15001311, -14606808, -13948876, -13225407, -1515026, -3357483, -7041375, -11975596, -3097345, -13099406, -11585653, -1384961, -3357988, -12173991, -1515784, -609586, -9686195, -10010, -870219, -7594728, -401700);
    }

    private static ThemePalette buildBotanical(boolean z) {
        if (!z) {
            return new ThemePalette(ID_BOTANICAL, "Botanical", false, -854029, -1, -1248274, -1708313, -2299937, -2891562, -15393255, -12629180, -9470603, -4273214, -14324914, -1, -5574708, -16768748, -11902122, -3282471, -16310251, -8104940, -8012, -13887744, -4580838, -9514, -12517374);
        }
        return new ThemePalette(ID_BOTANICAL, "Botanical", true, -15788783, -16118004, -15327975, -14932961, -14274775, -13550796, -2103584, -4273470, -7826035, -12629180, -7351120, -16762844, -16231881, -5574708, -5059395, -13481154, -3282471, -672400, -10011136, -8012, -19285, -7143414, -9514);
    }

    private static ThemePalette buildOcean(boolean z) {
        if (!z) {
            return new ThemePalette(ID_OCEAN, "Ocean", false, -919812, -1, -1379847, -1839882, -2431759, -3089174, -15459290, -12563880, -9405557, -4076583, -16752220, -1, -3021569, -16769738, -11640715, -2890501, -16114383, -16749978, -5181205, -16768994, -4580838, -9514, -12517374);
        }
        return new ThemePalette(ID_OCEAN, "Ocean", true, -15854565, -16183789, -15393756, -14998740, -14340552, -13616570, -2103826, -4142376, -7695197, -12563880, -6370561, -16764328, -16758403, -3021569, -4732705, -13219747, -2890501, -8333874, -16756660, -5181205, -19285, -7143414, -9514);
    }

    private static ThemePalette buildTerracotta(boolean z) {
        if (!z) {
            return new ThemePalette(ID_TERRACOTTA, "Terracotta", false, -199439, -1, -529176, -858656, -1319979, -1846838, -14477034, -11254978, -7965843, -2506054, -5489116, -1, -9519, -12777728, -8956338, -9262, -13888240, -14063017, -4395296, -16768744, -4580838, -9514, -12517374);
        }
        return new ThemePalette(ID_TERRACOTTA, "Terracotta", true, -15134192, -15594486, -14608363, -14213606, -13490140, -12766675, -991012, -2571590, -6255226, -11320514, -19295, -10284800, -7722991, -9519, -1589837, -10666184, -9262, -7088961, -16297664, -4395296, -19285, -7143414, -9514);
    }

    private static ThemePalette buildCitrus(boolean z) {
        if (!z) {
            return new ThemePalette(ID_CITRUS, "Citrus", false, -264469, -1, -593693, -988710, -1449778, -1976382, -14673134, -11581898, -8292764, -2964048, -7447808, -1, -8544, -13755904, -9479364, -335688, -14214908, -12298856, -2432513, -16772013, -4580838, -9514, -12517374);
        }
        return new ThemePalette(ID_CITRUS, "Citrus", true, -15265012, -15725304, -14804462, -14344169, -13620704, -12896983, -1187122, -2964048, -6647940, -11647434, -17592, -11784704, -9681920, -8544, -2178150, -11123673, -335688, -4865025, -13943426, -2432513, -19285, -7143414, -9514);
    }

    private static ThemePalette buildBerry(boolean z) {
        if (!z) {
            return new ThemePalette(ID_BERRY, "Berry", false, -199946, -1, -529168, -924182, -1385503, -1912360, -14542819, -11386039, -8097158, -2702646, -6411162, -1, -10009, -12779486, -9152925, -9752, -13953761, -16751468, -3676161, -16769488, -4580838, -9514, -12517374);
        }
        return new ThemePalette(ID_BERRY, "Berry", true, -15199979, -15660017, -14673892, -14279134, -13555924, -12766665, -1056795, -2702646, -6386283, -11386039, -20270, -10420169, -8317618, -10009, -1851957, -10862773, -9752, -7680257, -16757904, -3676161, -19285, -7143414, -9514);
    }

    private static ThemePalette buildGraphite(boolean z) {
        if (!z) {
            return new ThemePalette(ID_GRAPHITE, "Graphite", false, -723465, -1, -1117965, -1578258, -2104344, -2696223, -15263202, -12170155, -9077626, -3814445, -14473426, -1, -2564378, -15657960, -11380638, -2170136, -15262943, -14784640, -3741194, -16769238, -4580838, -9514, -12517374);
        }
        return new ThemePalette(ID_GRAPHITE, "Graphite", true, -15658218, -16052977, -15197409, -14802393, -14144205, -13420224, -1906964, -3946030, -7498594, -12301741, -1249292, -15131358, -13222844, -1314570, -3880237, -12893879, -1906706, -7745302, -16757148, -3741194, -19285, -7143414, -9514);
    }
}
