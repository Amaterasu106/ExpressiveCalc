package com.expressive.calc;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.expressive.calc.ExpressiveKeyView;
import com.expressive.calc.MathEngine;
import com.expressive.calc.SegmentedPillView;
import com.expressive.calc.ThemePalette;
import com.expressive.calc.UnitConverter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final int MODE_CALC = 0;
    private static final int MODE_CONVERT = 1;
    private static final int MODE_FINANCE = 3;
    private static final int MODE_PROG = 2;
    private TextView ansBadge;
    private LinearLayout calcContainer;
    private LinearLayout calcDisplayArea;
    private LinearLayout calcKeypad;
    private LinearLayout convCatRow;
    private HorizontalScrollView convCatScroll;
    private List<UnitConverter.Category> convCats;
    private LinearLayout convContainer;
    private LinearLayout convFromCard;
    private TextView convFromUnitLabel;
    private TextView convFromValText;
    private ExpressiveKeyView convSwapBtn;
    private LinearLayout convToCard;
    private TextView convToUnitLabel;
    private TextView convToValText;
    private TextView degBadge;
    private float density;
    private HorizontalScrollView exprScroll;
    private TextView exprText;
    private FrameLayout finBody;
    private LinearLayout finContainer;
    private ScrollView finScroll;
    private SegmentedPillView finSubPill;
    private ExpressiveKeyView historyBtn;
    private View historyDot;
    private ExpressiveKeyView invBtn;
    private LinearLayout mainColumn;
    private TextView memBadge;
    private FrameLayout modeHost;
    private SegmentedPillView modePill;
    private ThemePalette palette;
    private PrefsStore prefs;
    private TextView previewText;
    private LinearLayout progContainer;
    private TextView progPendingText;
    private TextView progWordPill;
    private FrameLayout rootFrame;
    private LinearLayout sciDrawer;
    private ExpressiveKeyView sciToggleBtn;
    private LinearLayout sheetCard;
    private FrameLayout sheetOverlay;
    private View sheetScrim;
    private ExpressiveKeyView themeBtn;
    private LinearLayout topBar;
    private LinearLayout utilRow;
    private int activeMode = 0;
    private String expression = "";
    private String lastPreview = "";
    private boolean justEvaluated = false;
    private boolean isErrorState = false;
    private boolean degMode = true;
    private boolean invMode = false;
    private boolean sciOpen = false;
    private double memoryVal = 0.0d;
    private double lastAns = 0.0d;
    private List<HistoryEntry> history = new ArrayList();
    private int convCatIdx = 0;
    private int convFromIdx = 4;
    private int convToIdx = 5;
    private String convInput = "1";
    private final ProgrammerEngine prog = new ProgrammerEngine();
    private int financeSubMode = 0;
    private int tipPercent = 15;
    private int splitPeople = 2;
    private int discountPreset = 20;
    private boolean loanInYears = true;
    private final List<ExpressiveKeyView> utilPills = new ArrayList();
    private final List<ExpressiveKeyView> sciKeys = new ArrayList();
    private final List<ExpressiveKeyView> mainKeys = new ArrayList();
    private final List<TextView> convCatChips = new ArrayList();
    private final List<ExpressiveKeyView> convKeys = new ArrayList();
    private final LinearLayout[] progBaseRows = new LinearLayout[4];
    private final TextView[] progBaseLabels = new TextView[4];
    private final TextView[] progBaseValues = new TextView[4];
    private final List<ExpressiveKeyView> progKeys = new ArrayList();
    private final int[] progBases = {16, 10, 8, 2};
    private final String[] progBaseNames = {"HEX", "DEC", "OCT", "BIN"};
    private float touchStartY = 0.0f;

    /* compiled from: D8$$SyntheticClass */
    /* renamed from: com.expressive.calc.MainActivity$23, reason: invalid class name */
    public final /* synthetic */ class AnonymousClass23 implements Runnable {
        public /* synthetic */ AnonymousClass23() {
        }

        @Override // java.lang.Runnable
        public final void run() {
            MainActivity.this.dismissSheet();
        }
    }

    private interface BoolListener {
        void onChange(boolean z);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.density = getResources().getDisplayMetrics().density;
        this.prefs = new PrefsStore(this);
        this.convCats = UnitConverter.getCategories();
        this.degMode = this.prefs.isDegMode();
        this.sciOpen = this.prefs.isSciOpen();
        this.memoryVal = this.prefs.getMemory();
        this.lastAns = this.prefs.getLastAns();
        this.history = this.prefs.loadHistory();
        this.palette = ThemePalette.resolve(this, this.prefs.getThemeId(), this.prefs.getAppearance(), this.prefs.isAmoled());
        configureEdgeToEdge();
        applyKeepAwake();
        buildRootUI();
        applyTheme(false);
        updateDisplay();
        updateConverterUI();
        updateProgrammerUI();
    }

    private void configureEdgeToEdge() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        } else {
            window.getDecorView().setSystemUiVisibility(1792);
        }
        window.setStatusBarColor(0);
        window.setNavigationBarColor(0);
    }

    private void updateSystemBarIcons() {
        int i;
        Window window = getWindow();
        boolean z = this.palette.isDark;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController insetsController = window.getInsetsController();
            if (insetsController != null) {
                insetsController.setSystemBarsAppearance(!z ? 24 : 0, 24);
                return;
            }
            return;
        }
        int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
        if (!z) {
            i = systemUiVisibility | 8192 | 16;
        } else {
            i = systemUiVisibility & (-8193) & (-17);
        }
        window.getDecorView().setSystemUiVisibility(i);
    }

    private void applyKeepAwake() {
        if (this.prefs.isKeepAwake()) {
            getWindow().addFlags(128);
        } else {
            getWindow().clearFlags(128);
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.prefs.getAppearance() == 0) {
            this.palette = ThemePalette.resolve(this, this.prefs.getThemeId(), this.prefs.getAppearance(), this.prefs.isAmoled());
            applyTheme(true);
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.sheetOverlay != null && this.sheetOverlay.getVisibility() == 0) {
            dismissSheet();
        } else {
            super.onBackPressed();
        }
    }

    private void buildRootUI() {
        this.rootFrame = new FrameLayout(this);
        this.mainColumn = new LinearLayout(this);
        this.mainColumn.setOrientation(1);
        this.rootFrame.addView(this.mainColumn, new FrameLayout.LayoutParams(-1, -1));
        this.rootFrame.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.expressive.calc.MainActivity.21
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return MainActivity.this.lambda$buildRootUI$0(view, windowInsets);
            }
        });
        buildTopBar();
        this.mainColumn.addView(this.topBar);
        this.modeHost = new FrameLayout(this);
        this.mainColumn.addView(this.modeHost, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        buildCalcMode();
        buildConverterMode();
        buildProgrammerMode();
        buildFinanceMode();
        this.modeHost.addView(this.calcContainer);
        this.modeHost.addView(this.convContainer);
        this.modeHost.addView(this.progContainer);
        this.modeHost.addView(this.finContainer);
        showMode(0, false);
        buildSheetOverlay();
        this.rootFrame.addView(this.sheetOverlay, new FrameLayout.LayoutParams(-1, -1));
        setContentView(this.rootFrame);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ WindowInsets lambda$buildRootUI$0(View view, WindowInsets windowInsets) {
        int systemWindowInsetTop;
        int systemWindowInsetBottom;
        int systemWindowInsetLeft;
        int systemWindowInsetRight;
        if (Build.VERSION.SDK_INT >= 30) {
            Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
            systemWindowInsetTop = insets.top;
            systemWindowInsetBottom = insets.bottom;
            systemWindowInsetLeft = insets.left;
            systemWindowInsetRight = insets.right;
        } else {
            systemWindowInsetTop = windowInsets.getSystemWindowInsetTop();
            systemWindowInsetBottom = windowInsets.getSystemWindowInsetBottom();
            systemWindowInsetLeft = windowInsets.getSystemWindowInsetLeft();
            systemWindowInsetRight = windowInsets.getSystemWindowInsetRight();
        }
        this.mainColumn.setPadding(systemWindowInsetLeft, systemWindowInsetTop, systemWindowInsetRight, Math.max(systemWindowInsetBottom, dp(6.0f)));
        if (this.sheetCard != null) {
            this.sheetCard.setPadding(dp(20.0f), dp(10.0f), dp(20.0f), Math.max(systemWindowInsetBottom + dp(18.0f), dp(22.0f)));
        }
        return windowInsets;
    }

    private void buildTopBar() {
        this.topBar = new LinearLayout(this);
        this.topBar.setOrientation(0);
        this.topBar.setGravity(16);
        this.topBar.setPadding(dp(12.0f), dp(8.0f), dp(12.0f), dp(4.0f));
        this.topBar.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(58.0f)));
        FrameLayout frameLayout = new FrameLayout(this);
        this.historyBtn = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.UTILITY).setIcon("history", "Calculation history").setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.0
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.openHistorySheet();
            }
        });
        frameLayout.addView(this.historyBtn, new FrameLayout.LayoutParams(dp(44.0f), dp(44.0f)));
        this.historyDot = new View(this);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(dp(8.0f), dp(8.0f), 8388661);
        layoutParams.setMargins(0, dp(7.0f), dp(7.0f), 0);
        frameLayout.addView(this.historyDot, layoutParams);
        this.topBar.addView(frameLayout, new LinearLayout.LayoutParams(dp(44.0f), dp(44.0f)));
        this.modePill = new SegmentedPillView(this).setItems(new String[]{"Calc", "Unit", "Prog", "Fin"}).setTextSizeSp(12.5f).setOnSelectListener(new SegmentedPillView.OnSelectListener() { // from class: com.expressive.calc.MainActivity.6
            @Override // com.expressive.calc.SegmentedPillView.OnSelectListener
            public final void onSelected(int i) {
                MainActivity.this.lambda$buildTopBar$1(i);
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, dp(42.0f), 1.0f);
        layoutParams2.setMargins(dp(10.0f), 0, dp(10.0f), 0);
        this.topBar.addView(this.modePill, layoutParams2);
        this.themeBtn = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.UTILITY).setIcon("palette", "Theme and settings").setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.7
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.openThemeSheet();
            }
        });
        this.topBar.addView(this.themeBtn, new LinearLayout.LayoutParams(dp(44.0f), dp(44.0f)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildTopBar$1(int i) {
        showMode(i, true);
    }

    private void showMode(int i, boolean z) {
        this.activeMode = i;
        hideKeyboard();
        View[] viewArr = {this.calcContainer, this.convContainer, this.progContainer, this.finContainer};
        for (int i2 = 0; i2 < 4; i2++) {
            View view = viewArr[i2];
            if (i2 == i) {
                view.setVisibility(0);
                if (z) {
                    view.setAlpha(0.0f);
                    view.setTranslationY(dp(10.0f));
                    view.animate().alpha(1.0f).translationY(0.0f).setDuration(220L).setInterpolator(new DecelerateInterpolator(2.0f)).start();
                } else {
                    view.setAlpha(1.0f);
                    view.setTranslationY(0.0f);
                }
            } else {
                view.setVisibility(8);
            }
        }
        if (i == 1) {
            updateConverterUI();
        }
        if (i == 2) {
            updateProgrammerUI();
        }
        if (i == MODE_FINANCE) {
            renderFinanceBody();
        }
    }

    private void buildCalcMode() {
        this.calcContainer = new LinearLayout(this);
        this.calcContainer.setOrientation(1);
        int i = -1;
        this.calcContainer.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        this.calcDisplayArea = new LinearLayout(this);
        this.calcDisplayArea.setOrientation(1);
        this.calcDisplayArea.setGravity(8388693);
        this.calcDisplayArea.setPadding(dp(20.0f), dp(4.0f), dp(22.0f), dp(10.0f));
        this.calcDisplayArea.setOnTouchListener(new View.OnTouchListener() { // from class: com.expressive.calc.MainActivity.51
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return MainActivity.this.lambda$buildCalcMode$2(view, motionEvent);
            }
        });
        LinearLayout linearLayout = new LinearLayout(this);
        int i2 = 0;
        linearLayout.setOrientation(0);
        linearLayout.setGravity(8388627);
        linearLayout.setPadding(0, dp(2.0f), 0, dp(6.0f));
        this.degBadge = makeMiniChip(this.degMode ? "DEG" : "RAD", new Runnable() { // from class: com.expressive.calc.MainActivity.61
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$3();
            }
        });
        linearLayout.addView(this.degBadge);
        this.memBadge = makeMiniChip("M", new Runnable() { // from class: com.expressive.calc.MainActivity.62
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$4();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMargins(dp(8.0f), 0, 0, 0);
        linearLayout.addView(this.memBadge, layoutParams);
        this.ansBadge = makeMiniChip("Ans", new Runnable() { // from class: com.expressive.calc.MainActivity.63
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$5();
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.setMargins(dp(8.0f), 0, 0, 0);
        linearLayout.addView(this.ansBadge, layoutParams2);
        float f = 1.0f;
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        TextView textView = new TextView(this);
        textView.setText("swipe ↓ history");
        textView.setTextSize(2, 11.0f);
        textView.setTag("hint_text");
        linearLayout.addView(textView);
        this.calcDisplayArea.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
        this.calcDisplayArea.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        this.exprScroll = new HorizontalScrollView(this);
        this.exprScroll.setHorizontalScrollBarEnabled(false);
        this.exprScroll.setFillViewport(true);
        this.exprScroll.setOverScrollMode(2);
        this.exprText = new TextView(this);
        this.exprText.setGravity(8388629);
        this.exprText.setMaxLines(1);
        this.exprText.setSingleLine(true);
        this.exprText.setTypeface(Typeface.create("sans-serif-light", 0));
        this.exprText.setTextSize(2, 54.0f);
        this.exprText.setText("0");
        this.exprText.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.64
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$buildCalcMode$6(view);
            }
        });
        this.exprText.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.expressive.calc.MainActivity.65
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return MainActivity.this.lambda$buildCalcMode$7(view);
            }
        });
        this.exprScroll.addView(this.exprText, new ViewGroup.LayoutParams(-2, -2));
        this.calcDisplayArea.addView(this.exprScroll, new LinearLayout.LayoutParams(-1, -2));
        this.previewText = new TextView(this);
        this.previewText.setGravity(8388629);
        this.previewText.setMaxLines(1);
        this.previewText.setSingleLine(true);
        this.previewText.setTypeface(Typeface.create("sans-serif", 0));
        this.previewText.setTextSize(2, 26.0f);
        this.previewText.setPadding(0, dp(4.0f), 0, dp(2.0f));
        this.previewText.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.66
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$buildCalcMode$8(view);
            }
        });
        this.calcDisplayArea.addView(this.previewText, new LinearLayout.LayoutParams(-1, -2));
        this.calcContainer.addView(this.calcDisplayArea, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.utilRow = new LinearLayout(this);
        this.utilRow.setOrientation(0);
        this.utilRow.setGravity(16);
        this.utilRow.setPadding(dp(12.0f), dp(2.0f), dp(12.0f), dp(6.0f));
        this.sciToggleBtn = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.UTILITY).setIcon(this.sciOpen ? "collapse" : "expand", "Toggle scientific functions").setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.67
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.toggleSciDrawer();
            }
        });
        this.utilRow.addView(this.sciToggleBtn, weightedLp(1.0f, dp(40.0f), dp(3.0f)));
        this.invBtn = makeUtilPill("INV", new Runnable() { // from class: com.expressive.calc.MainActivity.68
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$9();
            }
        });
        this.utilRow.addView(this.invBtn, weightedLp(1.0f, dp(40.0f), dp(3.0f)));
        this.utilRow.addView(makeUtilPill("±", new Runnable() { // from class: com.expressive.calc.MainActivity.69
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.toggleSign();
            }
        }), weightedLp(1.0f, dp(40.0f), dp(3.0f)));
        this.utilRow.addView(makeUtilPill("MC", new Runnable() { // from class: com.expressive.calc.MainActivity.52
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$10();
            }
        }), weightedLp(1.0f, dp(40.0f), dp(3.0f)));
        this.utilRow.addView(makeUtilPill("MR", new Runnable() { // from class: com.expressive.calc.MainActivity.53
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$11();
            }
        }), weightedLp(1.0f, dp(40.0f), dp(3.0f)));
        this.utilRow.addView(makeUtilPill("M+", new Runnable() { // from class: com.expressive.calc.MainActivity.54
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$12();
            }
        }), weightedLp(1.0f, dp(40.0f), dp(3.0f)));
        this.utilRow.addView(makeUtilPill("M−", new Runnable() { // from class: com.expressive.calc.MainActivity.55
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildCalcMode$13();
            }
        }), weightedLp(1.0f, dp(40.0f), dp(3.0f)));
        this.calcContainer.addView(this.utilRow, new LinearLayout.LayoutParams(-1, -2));
        this.sciDrawer = new LinearLayout(this);
        this.sciDrawer.setOrientation(1);
        this.sciDrawer.setPadding(dp(12.0f), 0, dp(12.0f), dp(6.0f));
        String[][] strArr = {new String[]{"sin", "cos", "tan", "ln", "log"}, new String[]{"√", "∛", "xʸ", "1/x", "n!"}, new String[]{"π", "e", "φ", "|x|", "Ans"}};
        for (int i3 = 0; i3 < MODE_FINANCE; i3++) {
            final int row = i3;
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            for (int i4 = 0; i4 < strArr[row].length; i4++) {
                final int col = i4;
                ExpressiveKeyView onKeyClick = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.SCI).setTextSizeSp(15.5f).setLabel(strArr[row][col]).setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.56
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$buildCalcMode$14(row, col);
                    }
                });
                this.sciKeys.add(onKeyClick);
                linearLayout2.addView(onKeyClick, weightedLp(1.0f, dp(42.0f), dp(3.5f)));
            }
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.setMargins(0, dp(2.0f), 0, dp(2.0f));
            this.sciDrawer.addView(linearLayout2, layoutParams3);
        }
        this.sciDrawer.setVisibility(this.sciOpen ? 0 : 8);
        updateSciLabels();
        this.calcContainer.addView(this.sciDrawer, new LinearLayout.LayoutParams(-1, -2));
        this.calcKeypad = new LinearLayout(this);
        this.calcKeypad.setOrientation(1);
        this.calcKeypad.setPadding(dp(12.0f), dp(2.0f), dp(12.0f), dp(10.0f));
        String[][] strArr2 = {new String[]{"AC", "()", "%", "÷"}, new String[]{"7", "8", "9", "×"}, new String[]{"4", "5", "6", "−"}, new String[]{"1", "2", "3", "+"}, new String[]{"0", ".", "⌫", "="}};
        int i5 = 0;
        while (i5 < 5) {
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(i2);
            int i6 = i2;
            while (i6 < 4) {
                final String str = strArr2[i5][i6];
                ExpressiveKeyView expressiveKeyView = new ExpressiveKeyView(this);
                if ("AC".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.CLEAR).setLabel("AC").setTextSizeSp(24.0f);
                } else if ("=".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.EQUALS).setIcon("equals", "Equals");
                    expressiveKeyView.setOnKeyLongClick(new Runnable() { // from class: com.expressive.calc.MainActivity.57
                        @Override // java.lang.Runnable
                        public final void run() {
                            MainActivity.this.lambda$buildCalcMode$15();
                        }
                    });
                } else if ("÷".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("divide", "Divide");
                } else if ("×".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("multiply", "Multiply");
                } else if ("−".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("minus", "Subtract");
                } else if ("+".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("plus", "Add");
                } else if ("()".equals(str) || "%".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setLabel(str).setTextSizeSp(24.0f);
                } else if ("⌫".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.DIGIT).setIcon("backspace", "Backspace");
                    expressiveKeyView.setOnKeyLongClick(new Runnable() { // from class: com.expressive.calc.MainActivity.58
                        @Override // java.lang.Runnable
                        public final void run() {
                            MainActivity.this.clearAll();
                        }
                    });
                } else {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.DIGIT).setLabel(str).setTextSizeSp(30.0f);
                    if ("0".equals(str)) {
                        expressiveKeyView.setOnKeyLongClick(new Runnable() { // from class: com.expressive.calc.MainActivity.59
                            @Override // java.lang.Runnable
                            public final void run() {
                                MainActivity.this.lambda$buildCalcMode$16();
                            }
                        });
                    }
                }
                expressiveKeyView.setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.60
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$buildCalcMode$17(str);
                    }
                });
                this.mainKeys.add(expressiveKeyView);
                LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, -1, f);
                layoutParams4.setMargins(dp(4.5f), dp(4.5f), dp(4.5f), dp(4.5f));
                linearLayout3.addView(expressiveKeyView, layoutParams4);
                i6++;
                f = 1.0f;
            }
            this.calcKeypad.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            i5++;
            i = -1;
            i2 = 0;
            f = 1.0f;
        }
        this.calcContainer.addView(this.calcKeypad, new LinearLayout.LayoutParams(i, i2, 1.55f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$buildCalcMode$2(View view, MotionEvent motionEvent) {
        if (motionEvent.getActionMasked() == 0) {
            this.touchStartY = motionEvent.getRawY();
            return false;
        }
        if (motionEvent.getActionMasked() == 1 && motionEvent.getRawY() - this.touchStartY > dp(52.0f)) {
            openHistorySheet();
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$3() {
        this.degMode = !this.degMode;
        this.prefs.setDegMode(this.degMode);
        hapticTick();
        updateDisplay();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$4() {
        insertToken(MathEngine.formatNumber(this.memoryVal, this.prefs.getPrecision(), false).replace("−", "-"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$5() {
        insertToken("Ans");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$6(View view) {
        copyText(this.exprText.getText().toString(), "Expression copied");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$buildCalcMode$7(View view) {
        pasteFromClipboard();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$8(View view) {
        if (!this.lastPreview.isEmpty() && !this.isErrorState) {
            copyText(this.lastPreview, "Result copied");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$9() {
        this.invMode = !this.invMode;
        updateSciLabels();
        applyTheme(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$10() {
        this.memoryVal = 0.0d;
        this.prefs.setMemory(0.0d);
        updateDisplay();
        toast("Memory cleared");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$11() {
        insertToken(MathEngine.formatNumber(this.memoryVal, this.prefs.getPrecision(), false).replace("−", "-"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$12() {
        memoryAdd(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$13() {
        memoryAdd(-1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$15() {
        if (this.lastPreview.isEmpty() || this.isErrorState) {
            if (!this.expression.isEmpty()) {
                copyText(this.expression, "Copied " + this.expression);
                return;
            }
            return;
        }
        copyText(this.lastPreview, "Copied " + this.lastPreview);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildCalcMode$16() {
        insertToken("00");
    }

    private ExpressiveKeyView makeUtilPill(String str, Runnable runnable) {
        ExpressiveKeyView onKeyClick = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.UTILITY).setLabel(str).setTextSizeSp(12.5f).setOnKeyClick(runnable);
        this.utilPills.add(onKeyClick);
        return onKeyClick;
    }

    private TextView makeMiniChip(String str, final Runnable runnable) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 11.5f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setPadding(dp(11.0f), dp(4.0f), dp(11.0f), dp(4.0f));
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.70
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                runnable.run();
            }
        });
        return textView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleSciDrawer() {
        this.sciOpen = !this.sciOpen;
        this.prefs.setSciOpen(this.sciOpen);
        this.sciToggleBtn.setIcon(this.sciOpen ? "collapse" : "expand", "Toggle scientific functions");
        ExpressiveKeyView expressiveKeyView = this.sciToggleBtn;
        boolean z = this.sciOpen;
        ThemePalette themePalette = this.palette;
        int i = z ? themePalette.primaryContainer : themePalette.surfaceContainerHigh;
        boolean z2 = this.sciOpen;
        ThemePalette themePalette2 = this.palette;
        expressiveKeyView.setColors(i, z2 ? themePalette2.onPrimaryContainer : themePalette2.onSurface);
        boolean z3 = this.sciOpen;
        LinearLayout linearLayout = this.sciDrawer;
        if (z3) {
            linearLayout.setVisibility(0);
            this.sciDrawer.setAlpha(0.0f);
            this.sciDrawer.setTranslationY(-dp(12.0f));
            this.sciDrawer.animate().alpha(1.0f).translationY(0.0f).setDuration(240L).setInterpolator(new OvershootInterpolator(0.9f)).start();
            return;
        }
        linearLayout.animate().alpha(0.0f).translationY(-dp(10.0f)).setDuration(170L).setInterpolator(new DecelerateInterpolator()).withEndAction(new Runnable() { // from class: com.expressive.calc.MainActivity.35
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$toggleSciDrawer$19();
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$toggleSciDrawer$19() {
        this.sciDrawer.setVisibility(8);
    }

    private void updateSciLabels() {
        String str;
        String str2;
        String str3;
        String str4;
        String[][] strArr;
        String str5;
        String str6;
        String str7;
        if (this.invMode) {
            str = "10ˣ";
            str2 = "eˣ";
            str3 = "tan⁻¹";
            str4 = "cos";
            str5 = "∛";
            strArr = new String[][]{new String[]{"sin⁻¹", "cos⁻¹", "tan⁻¹", "eˣ", "10ˣ"}, new String[]{"x²", "x³", "sinh", "cosh", "tanh"}, new String[]{"π", "e", "φ", "|x|", "Ans"}};
            str6 = "cos⁻¹";
            str7 = "√";
        } else {
            str = "10ˣ";
            str2 = "eˣ";
            str3 = "tan⁻¹";
            String[][] strArr2 = new String[MODE_FINANCE][];
            str4 = "cos";
            strArr2[0] = new String[]{"sin", str4, "tan", "ln", "log"};
            strArr = strArr2;
            str5 = "∛";
            str6 = "cos⁻¹";
            str7 = "√";
            strArr[1] = new String[]{str7, str5, "xʸ", "1/x", "n!"};
            strArr[2] = new String[]{"π", "e", "φ", "|x|", "Ans"};
        }
        String[][] strArr3 = this.invMode ? new String[][]{new String[]{"sin", str4, "tan", "ln", "log"}, new String[]{str7, str5, "", "", ""}, new String[]{"", "", "", "", ""}} : new String[][]{new String[]{"sin⁻¹", str6, str3, str2, str}, new String[]{"x²", "x³", "", "", ""}, new String[]{"", "", "", "", ""}};
        int i = 0;
        for (int i2 = 0; i2 < MODE_FINANCE; i2++) {
            int i3 = 0;
            while (i3 < 5) {
                int i4 = i + 1;
                ExpressiveKeyView expressiveKeyView = this.sciKeys.get(i);
                expressiveKeyView.setLabel(strArr[i2][i3]);
                expressiveKeyView.setHint(strArr3[i2][i3]);
                i3++;
                i = i4;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onSciKey, reason: merged with bridge method [inline-methods] */
    public void lambda$buildCalcMode$14(int i, int i2) {
        if (this.isErrorState) {
            this.expression = "";
            this.isErrorState = false;
        }
        if (i == 0) {
            if (this.invMode) {
                switch (i2) {
                    case 0:
                        insertToken("sin⁻¹(");
                        break;
                    case 1:
                        insertToken("cos⁻¹(");
                        break;
                    case 2:
                        insertToken("tan⁻¹(");
                        break;
                    case MODE_FINANCE /* 3 */:
                        insertToken("exp(");
                        break;
                    case 4:
                        insertToken("10^(");
                        break;
                }
            }
            switch (i2) {
                case 0:
                    insertToken("sin(");
                    break;
                case 1:
                    insertToken("cos(");
                    break;
                case 2:
                    insertToken("tan(");
                    break;
                case MODE_FINANCE /* 3 */:
                    insertToken("ln(");
                    break;
                case 4:
                    insertToken("log(");
                    break;
            }
        }
        if (i == 1) {
            if (this.invMode) {
                switch (i2) {
                    case 0:
                        insertToken("²");
                        break;
                    case 1:
                        insertToken("³");
                        break;
                    case 2:
                        insertToken("sinh(");
                        break;
                    case MODE_FINANCE /* 3 */:
                        insertToken("cosh(");
                        break;
                    case 4:
                        insertToken("tanh(");
                        break;
                }
            }
            switch (i2) {
                case 0:
                    insertToken("√(");
                    break;
                case 1:
                    insertToken("∛(");
                    break;
                case 2:
                    insertToken("^");
                    break;
                case MODE_FINANCE /* 3 */:
                    if (!this.expression.isEmpty()) {
                        this.expression = "1÷(" + this.expression + ")";
                        this.justEvaluated = false;
                        updateDisplay();
                        break;
                    } else {
                        insertToken("1÷(");
                        break;
                    }
                case 4:
                    insertToken("!");
                    break;
            }
        }
        switch (i2) {
            case 0:
                insertToken("π");
                break;
            case 1:
                insertToken("e");
                break;
            case 2:
                insertToken("φ");
                break;
            case MODE_FINANCE /* 3 */:
                insertToken("abs(");
                break;
            case 4:
                insertToken("Ans");
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onMainKey, reason: merged with bridge method [inline-methods] */
    public void lambda$buildCalcMode$17(String str) {
        if ("AC".equals(str)) {
            clearAll();
            return;
        }
        if ("⌫".equals(str)) {
            backspace();
            return;
        }
        if ("=".equals(str)) {
            evaluateFinal();
            return;
        }
        if ("()".equals(str)) {
            insertSmartParen();
            return;
        }
        if (this.isErrorState) {
            this.expression = "";
            this.isErrorState = false;
        }
        if ("÷".equals(str) || "×".equals(str) || "−".equals(str) || "+".equals(str)) {
            if (this.expression.isEmpty()) {
                if ("−".equals(str)) {
                    this.expression = "−";
                    this.justEvaluated = false;
                    updateDisplay();
                    return;
                }
                return;
            }
            if (isBinaryOp(this.expression.charAt(this.expression.length() - 1))) {
                this.expression = this.expression.substring(0, this.expression.length() - 1) + str;
                this.justEvaluated = false;
                updateDisplay();
                return;
            }
            this.justEvaluated = false;
            this.expression += str;
            updateDisplay();
            return;
        }
        if (".".equals(str)) {
            if (this.justEvaluated) {
                this.expression = "0.";
                this.justEvaluated = false;
                updateDisplay();
                return;
            }
            int length = this.expression.length() - 1;
            while (length >= 0 && Character.isDigit(this.expression.charAt(length))) {
                length--;
            }
            if (length < 0 || this.expression.charAt(length) != '.') {
                if (this.expression.isEmpty() || !Character.isDigit(this.expression.charAt(this.expression.length() - 1))) {
                    this.expression += "0.";
                } else {
                    this.expression += ".";
                }
                updateDisplay();
                return;
            }
            return;
        }
        if ("%".equals(str)) {
            if (this.expression.isEmpty()) {
                return;
            }
            this.justEvaluated = false;
            this.expression += "%";
            updateDisplay();
            return;
        }
        insertToken(str);
    }

    private void insertToken(String str) {
        if (this.isErrorState) {
            this.expression = "";
            this.isErrorState = false;
        }
        if (this.justEvaluated && (str.matches("[0-9]+") || str.equals("π") || str.equals("e") || str.equals("φ") || str.endsWith("(") || str.equals("Ans"))) {
            this.expression = "";
        }
        this.justEvaluated = false;
        this.expression += str;
        updateDisplay();
    }

    private void insertSmartParen() {
        char charAt;
        if (this.isErrorState) {
            this.expression = "";
            this.isErrorState = false;
        }
        if (this.justEvaluated) {
            this.expression = "";
            this.justEvaluated = false;
        }
        int i = 0;
        for (int i2 = 0; i2 < this.expression.length(); i2++) {
            char charAt2 = this.expression.charAt(i2);
            if (charAt2 == '(') {
                i++;
            } else if (charAt2 == ')') {
                i--;
            }
        }
        if (i > 0 && !this.expression.isEmpty() && (charAt = this.expression.charAt(this.expression.length() - 1)) != '(' && !isBinaryOp(charAt)) {
            this.expression += ")";
            updateDisplay();
        } else {
            this.expression += "(";
            updateDisplay();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleSign() {
        if (this.expression.isEmpty() || this.expression.equals("0")) {
            this.expression = "−";
        } else {
            boolean startsWith = this.expression.startsWith("−");
            String str = this.expression;
            if (startsWith) {
                this.expression = str.substring(1);
            } else {
                this.expression = "−(" + str + ")";
            }
        }
        this.justEvaluated = false;
        this.isErrorState = false;
        updateDisplay();
    }

    private void memoryAdd(int i) {
        double d;
        if (this.expression.isEmpty()) {
            d = 0.0d;
        } else {
            MathEngine.EvalResult evaluate = MathEngine.evaluate(this.expression, this.degMode, this.lastAns, this.prefs.getPrecision(), false);
            if (!evaluate.ok) {
                return;
            } else {
                d = evaluate.value;
            }
        }
        this.memoryVal += i * d;
        this.prefs.setMemory(this.memoryVal);
        updateDisplay();
        toast((i > 0 ? "M+ " : "M− ") + MathEngine.formatNumber(d, this.prefs.getPrecision(), this.prefs.isGrouping()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearAll() {
        this.expression = "";
        this.lastPreview = "";
        this.justEvaluated = false;
        this.isErrorState = false;
        updateDisplay();
    }

    private void backspace() {
        if (this.isErrorState || this.expression.isEmpty()) {
            clearAll();
            return;
        }
        this.justEvaluated = false;
        String[] strArr = {"sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sinh(", "cosh(", "tanh(", "sin(", "cos(", "tan(", "exp(", "log(", "ln(", "abs(", "Ans"};
        for (int i = 0; i < 14; i++) {
            String str = strArr[i];
            if (this.expression.endsWith(str)) {
                this.expression = this.expression.substring(0, this.expression.length() - str.length());
                updateDisplay();
                return;
            }
        }
        this.expression = this.expression.substring(0, this.expression.length() - 1);
        updateDisplay();
    }

    private void evaluateFinal() {
        if (this.expression.isEmpty()) {
            return;
        }
        MathEngine.EvalResult evaluate = MathEngine.evaluate(this.expression, this.degMode, this.lastAns, this.prefs.getPrecision(), this.prefs.isGrouping());
        if (!evaluate.ok) {
            this.isErrorState = true;
            this.previewText.setText(evaluate.error);
            this.previewText.setTextColor(this.palette.error);
            if (this.prefs.isHaptics()) {
                this.exprText.performHapticFeedback(17);
            }
            shakeView(this.exprText);
            return;
        }
        String prettifyExpression = MathEngine.prettifyExpression(this.expression, this.prefs.isGrouping());
        if (!prettifyExpression.equals(evaluate.formatted)) {
            this.history.add(0, new HistoryEntry(prettifyExpression, evaluate.formatted, System.currentTimeMillis(), this.degMode));
            this.prefs.saveHistory(this.history);
            updateHistoryBadge();
        }
        this.lastAns = evaluate.value;
        this.prefs.setLastAns(this.lastAns);
        this.expression = evaluate.formatted.replace(",", "");
        this.lastPreview = "";
        this.justEvaluated = true;
        this.isErrorState = false;
        this.previewText.animate().alpha(0.0f).translationY(-dp(18.0f)).setDuration(140L).withEndAction(new Runnable() { // from class: com.expressive.calc.MainActivity.36
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$evaluateFinal$20();
            }
        }).start();
        this.exprText.setScaleX(0.92f);
        this.exprText.setScaleY(0.92f);
        this.exprText.animate().scaleX(1.0f).scaleY(1.0f).setDuration(220L).setInterpolator(new OvershootInterpolator(1.5f)).start();
        updateDisplay();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$evaluateFinal$20() {
        this.previewText.setText("");
        this.previewText.setAlpha(1.0f);
        this.previewText.setTranslationY(0.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDisplay() {
        this.degBadge.setText(this.degMode ? "DEG" : "RAD");
        this.memBadge.setVisibility(Math.abs(this.memoryVal) > 1.0E-12d ? 0 : 8);
        this.ansBadge.setVisibility(Math.abs(this.lastAns) <= 1.0E-12d ? 8 : 0);
        updateHistoryBadge();
        String prettifyExpression = this.expression.isEmpty() ? "0" : MathEngine.prettifyExpression(this.expression, this.prefs.isGrouping());
        this.exprText.setText(prettifyExpression);
        int length = prettifyExpression.length();
        this.exprText.setTextSize(2, length <= 8 ? 56.0f : length <= 12 ? 46.0f : length <= 16 ? 38.0f : length <= 22 ? 32.0f : 27.0f);
        this.exprScroll.post(new Runnable() { // from class: com.expressive.calc.MainActivity.50
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$updateDisplay$21();
            }
        });
        boolean z = this.isErrorState;
        TextView textView = this.previewText;
        if (z) {
            textView.setTextColor(this.palette.error);
            return;
        }
        textView.setTextColor(this.palette.onSurfaceVariant);
        if (this.expression.isEmpty() || this.justEvaluated) {
            this.lastPreview = "";
            this.previewText.setText("");
            return;
        }
        MathEngine.EvalResult evaluate = MathEngine.evaluate(this.expression, this.degMode, this.lastAns, this.prefs.getPrecision(), this.prefs.isGrouping());
        if (evaluate.ok && !evaluate.formatted.equals(prettifyExpression)) {
            this.lastPreview = evaluate.formatted;
            this.previewText.setText(evaluate.formatted);
        } else {
            this.lastPreview = "";
            this.previewText.setText("");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateDisplay$21() {
        this.exprScroll.fullScroll(66);
    }

    private void updateHistoryBadge() {
        this.historyDot.setVisibility(this.history.isEmpty() ? 8 : 0);
    }

    private boolean isBinaryOp(char c) {
        return c == '+' || c == 8722 || c == 215 || c == 247 || c == '^';
    }

    private void buildConverterMode() {
        String[][] strArr;
        this.convContainer = new LinearLayout(this);
        this.convContainer.setOrientation(1);
        this.convContainer.setPadding(dp(14.0f), dp(4.0f), dp(14.0f), dp(10.0f));
        int i = -1;
        this.convContainer.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        this.convCatScroll = new HorizontalScrollView(this);
        int i2 = 0;
        this.convCatScroll.setHorizontalScrollBarEnabled(false);
        this.convCatRow = new LinearLayout(this);
        this.convCatRow.setOrientation(0);
        this.convCatRow.setPadding(0, dp(4.0f), 0, dp(8.0f));
        for (int i3 = 0; i3 < this.convCats.size(); i3++) {
            final int catIdx = i3;
            TextView textView = new TextView(this);
            textView.setText(this.convCats.get(catIdx).name);
            textView.setTextSize(2, 13.0f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setPadding(dp(16.0f), dp(9.0f), dp(16.0f), dp(9.0f));
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.43
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.lambda$buildConverterMode$22(catIdx, view);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.setMargins(0, 0, dp(8.0f), 0);
            this.convCatRow.addView(textView, layoutParams);
            this.convCatChips.add(textView);
        }
        this.convCatScroll.addView(this.convCatRow);
        this.convContainer.addView(this.convCatScroll);
        FrameLayout frameLayout = new FrameLayout(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        this.convFromCard = makeConverterCard(true);
        linearLayout.addView(this.convFromCard, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(1, dp(12.0f)));
        this.convToCard = makeConverterCard(false);
        linearLayout.addView(this.convToCard, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        this.convSwapBtn = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.EQUALS).setIcon("swap", "Swap units").setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.44
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildConverterMode$23();
            }
        });
        frameLayout.addView(this.convSwapBtn, new FrameLayout.LayoutParams(dp(50.0f), dp(50.0f), 17));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 0.95f);
        layoutParams2.setMargins(0, dp(2.0f), 0, dp(12.0f));
        this.convContainer.addView(frameLayout, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        String[][] strArr2 = {new String[]{"7", "8", "9", "⌫"}, new String[]{"4", "5", "6", "AC"}, new String[]{"1", "2", "3", "±"}, new String[]{"0", "00", ".", "copy"}};
        int i4 = 0;
        while (i4 < 4) {
            String[] strArr3 = strArr2[i4];
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(i2);
            int length = strArr3.length;
            int i5 = i2;
            while (i5 < length) {
                final String str = strArr3[i5];
                ExpressiveKeyView expressiveKeyView = new ExpressiveKeyView(this);
                if ("⌫".equals(str)) {
                    strArr = strArr2;
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("backspace", "Backspace");
                } else {
                    strArr = strArr2;
                    if ("AC".equals(str)) {
                        expressiveKeyView.setRole(ExpressiveKeyView.Role.CLEAR).setLabel("AC").setTextSizeSp(21.0f);
                    } else if ("±".equals(str)) {
                        expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setLabel("±").setTextSizeSp(24.0f);
                    } else if ("copy".equals(str)) {
                        expressiveKeyView.setRole(ExpressiveKeyView.Role.EQUALS).setIcon("copy", "Copy result");
                    } else {
                        expressiveKeyView.setRole(ExpressiveKeyView.Role.DIGIT).setLabel(str).setTextSizeSp(26.0f);
                    }
                }
                expressiveKeyView.setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.45
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$buildConverterMode$24(str);
                    }
                });
                this.convKeys.add(expressiveKeyView);
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                layoutParams3.setMargins(dp(4.5f), dp(4.5f), dp(4.5f), dp(4.5f));
                linearLayout3.addView(expressiveKeyView, layoutParams3);
                i5++;
                strArr2 = strArr;
                i4 = i4;
            }
            linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            i4++;
            i = -1;
            i2 = 0;
            strArr2 = strArr2;
        }
        this.convContainer.addView(linearLayout2, new LinearLayout.LayoutParams(i, i2, 1.35f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildConverterMode$22(int i, View view) {
        hapticTick();
        this.convCatIdx = i;
        this.convFromIdx = 0;
        this.convToIdx = Math.min(1, this.convCats.get(i).units.length - 1);
        updateConverterUI();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildConverterMode$23() {
        int i = this.convFromIdx;
        this.convFromIdx = this.convToIdx;
        this.convToIdx = i;
        this.convSwapBtn.animate().rotationBy(180.0f).setDuration(300L).setInterpolator(new OvershootInterpolator(1.2f)).start();
        updateConverterUI();
    }

    private LinearLayout makeConverterCard(final boolean z) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(20.0f), dp(14.0f), dp(20.0f), dp(14.0f));
        TextView textView = new TextView(this);
        textView.setTextSize(2, 14.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$makeConverterCard$25(z, view);
            }
        });
        final TextView textView2 = new TextView(this);
        textView2.setTextSize(2, 38.0f);
        textView2.setTypeface(Typeface.create("sans-serif-light", 0));
        textView2.setSingleLine(true);
        textView2.setMaxLines(1);
        textView2.setGravity(8388613);
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$makeConverterCard$26(textView2, view);
            }
        });
        linearLayout.addView(textView);
        linearLayout.addView(textView2, new LinearLayout.LayoutParams(-1, -2));
        if (z) {
            this.convFromUnitLabel = textView;
            this.convFromValText = textView2;
        } else {
            this.convToUnitLabel = textView;
            this.convToValText = textView2;
        }
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$makeConverterCard$25(boolean z, View view) {
        showUnitPicker(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$makeConverterCard$26(TextView textView, View view) {
        copyText(textView.getText().toString(), "Value copied");
    }

    private void showUnitPicker(final boolean z) {
        int i;
        UnitConverter.Category category = this.convCats.get(this.convCatIdx);
        String[] strArr = new String[category.units.length];
        for (int i2 = 0; i2 < category.units.length; i2++) {
            strArr[i2] = category.units[i2].name + " (" + category.units[i2].symbol + ")";
        }
        if (this.palette.isDark) {
            i = android.R.style.Theme_DeviceDefault_Dialog_Alert;
        } else {
            i = android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        }
        new AlertDialog.Builder(this, i).setTitle(z ? "From unit" : "To unit").setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.expressive.calc.MainActivity.46
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                MainActivity.this.lambda$showUnitPicker$27(z, dialogInterface, i3);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showUnitPicker$27(boolean z, DialogInterface dialogInterface, int i) {
        if (z) {
            this.convFromIdx = i;
        } else {
            this.convToIdx = i;
        }
        updateConverterUI();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onConverterKey, reason: merged with bridge method [inline-methods] */
    public void lambda$buildConverterMode$24(String str) {
        if ("AC".equals(str)) {
            this.convInput = "0";
        } else if ("⌫".equals(str)) {
            this.convInput = this.convInput.length() <= 1 ? "0" : this.convInput.substring(0, this.convInput.length() - 1);
            if (this.convInput.equals("-")) {
                this.convInput = "0";
            }
        } else if ("±".equals(str)) {
            boolean startsWith = this.convInput.startsWith("-");
            String str2 = this.convInput;
            if (startsWith) {
                this.convInput = str2.substring(1);
            } else if (!str2.equals("0")) {
                this.convInput = "-" + this.convInput;
            }
        } else {
            if ("copy".equals(str)) {
                copyText(this.convToValText.getText().toString(), "Converted value copied");
                return;
            }
            boolean equals = ".".equals(str);
            String str3 = this.convInput;
            if (equals) {
                if (!str3.contains(".")) {
                    this.convInput += ".";
                }
            } else if (str3.equals("0")) {
                if (str.equals("00")) {
                    str = "0";
                }
                this.convInput = str;
            } else if (this.convInput.length() < 15) {
                this.convInput += str;
            }
        }
        updateConverterUI();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateConverterUI() {
        double d;
        UnitConverter.Category category = this.convCats.get(this.convCatIdx);
        int i = 0;
        while (i < this.convCatChips.size()) {
            TextView textView = this.convCatChips.get(i);
            boolean z = i == this.convCatIdx;
            ThemePalette themePalette = this.palette;
            textView.setBackground(pillBg(z ? themePalette.primary : themePalette.surfaceContainerHigh, dp(20.0f)));
            ThemePalette themePalette2 = this.palette;
            textView.setTextColor(z ? themePalette2.onPrimary : themePalette2.onSurfaceVariant);
            i++;
        }
        UnitConverter.Unit unit = category.units[this.convFromIdx];
        UnitConverter.Unit unit2 = category.units[this.convToIdx];
        this.convFromUnitLabel.setText(unit.name + " (" + unit.symbol + ")  ▾");
        this.convToUnitLabel.setText(unit2.name + " (" + unit2.symbol + ")  ▾");
        this.convFromValText.setText(this.convInput.replace("-", "−"));
        try {
            d = Double.parseDouble(this.convInput);
        } catch (NumberFormatException e) {
            d = 0.0d;
        }
        this.convToValText.setText(MathEngine.formatNumber(UnitConverter.convert(category, this.convFromIdx, this.convToIdx, d), this.prefs.getPrecision(), this.prefs.isGrouping()));
    }

    private void buildProgrammerMode() {
        this.progContainer = new LinearLayout(this);
        this.progContainer.setOrientation(1);
        this.progContainer.setPadding(dp(14.0f), dp(4.0f), dp(14.0f), dp(10.0f));
        int i = -1;
        this.progContainer.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayout = new LinearLayout(this);
        int i2 = 0;
        linearLayout.setOrientation(0);
        int i3 = 16;
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(2.0f), dp(2.0f), dp(2.0f), dp(8.0f));
        this.progWordPill = makeMiniChip(this.prog.getWordLabel(), new Runnable() { // from class: com.expressive.calc.MainActivity.31
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildProgrammerMode$28();
            }
        });
        linearLayout.addView(this.progWordPill);
        this.progPendingText = new TextView(this);
        this.progPendingText.setGravity(8388629);
        this.progPendingText.setTextSize(2, 14.0f);
        this.progPendingText.setTypeface(Typeface.MONOSPACE);
        float f = 1.0f;
        linearLayout.addView(this.progPendingText, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.progContainer.addView(linearLayout);
        int i4 = 0;
        while (i4 < 4) {
            final int i5 = this.progBases[i4];
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(i3);
            linearLayout2.setPadding(dp(14.0f), dp(9.0f), dp(14.0f), dp(9.0f));
            linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.32
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.lambda$buildProgrammerMode$29(i5, view);
                }
            });
            linearLayout2.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.expressive.calc.MainActivity.33
                @Override // android.view.View.OnLongClickListener
                public final boolean onLongClick(View view) {
                    return MainActivity.this.lambda$buildProgrammerMode$30(i5, view);
                }
            });
            TextView textView = new TextView(this);
            textView.setText(this.progBaseNames[i4]);
            textView.setTextSize(2, 12.5f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(dp(48.0f), -2));
            TextView textView2 = new TextView(this);
            textView2.setGravity(8388629);
            textView2.setTextSize(2, i5 == 2 ? 14.0f : 18.0f);
            textView2.setTypeface(Typeface.MONOSPACE);
            textView2.setMaxLines(2);
            linearLayout2.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            this.progBaseRows[i4] = linearLayout2;
            this.progBaseLabels[i4] = textView;
            this.progBaseValues[i4] = textView2;
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.setMargins(0, dp(2.0f), 0, dp(4.0f));
            this.progContainer.addView(linearLayout2, layoutParams);
            i4++;
            i3 = 16;
        }
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(0, dp(8.0f), 0, 0);
        String[][] strArr = {new String[]{"AND", "OR", "XOR", "NOT"}, new String[]{"<<", ">>", "MOD", "AC"}, new String[]{"A", "B", "C", "⌫"}, new String[]{"D", "E", "F", "÷"}, new String[]{"7", "8", "9", "×"}, new String[]{"4", "5", "6", "−"}, new String[]{"1", "2", "3", "+"}, new String[]{"±", "0", "00", "="}};
        int i6 = 0;
        while (i6 < 8) {
            String[] strArr2 = strArr[i6];
            LinearLayout linearLayout4 = new LinearLayout(this);
            linearLayout4.setOrientation(i2);
            int length = strArr2.length;
            int i7 = i2;
            while (i7 < length) {
                final String str = strArr2[i7];
                ExpressiveKeyView expressiveKeyView = new ExpressiveKeyView(this);
                expressiveKeyView.setTag(str);
                if ("AC".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.CLEAR).setLabel(str).setTextSizeSp(15.0f);
                } else if ("=".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.EQUALS).setIcon("equals", "Equals");
                } else if ("⌫".equals(str)) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("backspace", "Backspace");
                } else if (str.matches("AND|OR|XOR|NOT|<<|>>|MOD")) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.SCI).setLabel(str).setTextSizeSp(12.5f);
                } else if (str.matches("[÷×−+±]")) {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.OPERATOR).setLabel(str).setTextSizeSp(21.0f);
                } else {
                    expressiveKeyView.setRole(ExpressiveKeyView.Role.DIGIT).setLabel(str).setTextSizeSp(19.0f);
                }
                expressiveKeyView.setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.34
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$buildProgrammerMode$31(str);
                    }
                });
                this.progKeys.add(expressiveKeyView);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                layoutParams2.setMargins(dp(3.5f), dp(3.5f), dp(3.5f), dp(3.5f));
                linearLayout4.addView(expressiveKeyView, layoutParams2);
                i7++;
                strArr = strArr;
            }
            linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            i6++;
            i = -1;
            i2 = 0;
            strArr = strArr;
            f = 1.0f;
        }
        this.progContainer.addView(linearLayout3, new LinearLayout.LayoutParams(i, i2, f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildProgrammerMode$28() {
        this.prog.cycleWordBits();
        hapticTick();
        updateProgrammerUI();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildProgrammerMode$29(int i, View view) {
        this.prog.setBase(i);
        hapticTick();
        updateProgrammerUI();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$buildProgrammerMode$30(int i, View view) {
        copyText(this.progBaseValues[getBaseIdx(i)].getText().toString(), this.progBaseNames[getBaseIdx(i)] + " copied");
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onProgKey, reason: merged with bridge method [inline-methods] */
    public void lambda$buildProgrammerMode$31(String str) {
        if ("AC".equals(str)) {
            this.prog.clear();
        } else if ("⌫".equals(str)) {
            this.prog.backspace();
        } else if ("=".equals(str)) {
            this.prog.equalsOp();
        } else if ("±".equals(str)) {
            this.prog.negate();
        } else if ("NOT".equals(str)) {
            this.prog.bitwiseNot();
        } else if (str.matches("AND|OR|XOR|<<|>>|MOD|\\+|−|×|÷")) {
            this.prog.applyOp(str);
        } else if ("00".equals(str)) {
            this.prog.appendDigit('0');
            this.prog.appendDigit('0');
        } else if (str.length() == 1) {
            this.prog.appendDigit(str.charAt(0));
        }
        updateProgrammerUI();
    }

    private void updateProgrammerUI() {
        long value = this.prog.getValue();
        int base = this.prog.getBase();
        this.progWordPill.setText(this.prog.getWordLabel() + "  (" + this.prog.getWordBits() + "-bit)");
        this.progWordPill.setBackground(pillBg(this.palette.secondaryContainer, dp(16.0f)));
        this.progWordPill.setTextColor(this.palette.onSecondaryContainer);
        this.progPendingText.setText(this.prog.getPendingText());
        this.progPendingText.setTextColor(this.palette.onSurfaceVariant);
        int i = 0;
        while (true) {
            if (i >= 4) {
                break;
            }
            boolean z = this.progBases[i] == base;
            LinearLayout linearLayout = this.progBaseRows[i];
            ThemePalette themePalette = this.palette;
            linearLayout.setBackground(pillBg(z ? themePalette.primaryContainer : themePalette.surfaceContainer, dp(16.0f)));
            TextView textView = this.progBaseLabels[i];
            ThemePalette themePalette2 = this.palette;
            textView.setTextColor(z ? themePalette2.onPrimaryContainer : themePalette2.onSurfaceVariant);
            TextView textView2 = this.progBaseValues[i];
            ThemePalette themePalette3 = this.palette;
            textView2.setTextColor(z ? themePalette3.onPrimaryContainer : themePalette3.onSurface);
            this.progBaseValues[i].setText(this.prog.format(value, this.progBases[i]));
            i++;
        }
        for (ExpressiveKeyView expressiveKeyView : this.progKeys) {
            String valueOf = String.valueOf(expressiveKeyView.getTag());
            if (valueOf.length() == 1 && "0123456789ABCDEF".indexOf(valueOf.charAt(0)) >= 0) {
                expressiveKeyView.setKeyEnabled(Character.digit(valueOf.charAt(0), 16) < base);
            } else {
                expressiveKeyView.setKeyEnabled(true);
            }
        }
    }

    private int getBaseIdx(int i) {
        for (int i2 = 0; i2 < this.progBases.length; i2++) {
            if (this.progBases[i2] == i) {
                return i2;
            }
        }
        return 1;
    }

    private void buildFinanceMode() {
        this.finContainer = new LinearLayout(this);
        this.finContainer.setOrientation(1);
        this.finContainer.setPadding(dp(16.0f), dp(6.0f), dp(16.0f), dp(10.0f));
        this.finContainer.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        this.finSubPill = new SegmentedPillView(this).setItems(new String[]{"Tip & Split", "Discount", "Loan EMI"}).setTextSizeSp(13.0f).setOnSelectListener(new SegmentedPillView.OnSelectListener() { // from class: com.expressive.calc.MainActivity.42
            @Override // com.expressive.calc.SegmentedPillView.OnSelectListener
            public final void onSelected(int i) {
                MainActivity.this.lambda$buildFinanceMode$32(i);
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(42.0f));
        layoutParams.setMargins(0, dp(2.0f), 0, dp(14.0f));
        this.finContainer.addView(this.finSubPill, layoutParams);
        this.finScroll = new ScrollView(this);
        this.finScroll.setVerticalScrollBarEnabled(false);
        this.finBody = new FrameLayout(this);
        this.finScroll.addView(this.finBody, new ViewGroup.LayoutParams(-1, -2));
        this.finContainer.addView(this.finScroll, new LinearLayout.LayoutParams(-1, 0, 1.0f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildFinanceMode$32(int i) {
        this.financeSubMode = i;
        renderFinanceBody();
    }

    private void renderFinanceBody() {
        this.finBody.removeAllViews();
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        this.finBody.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        if (this.financeSubMode != 0) {
            if (this.financeSubMode != 1) {
                buildLoanUI(linearLayout);
                return;
            } else {
                buildDiscountUI(linearLayout);
                return;
            }
        }
        buildTipUI(linearLayout);
    }

    private void buildTipUI(LinearLayout linearLayout) {
        final EditText makeFinanceInput = makeFinanceInput("Bill Amount", "120.00");
        linearLayout.addView(makeFinanceInput.getParent() instanceof View ? (View) makeFinanceInput.getParent() : makeFinanceInput);
        final TextView makeSectionLabel = makeSectionLabel("Tip Percentage: " + this.tipPercent + "%");
        linearLayout.addView(makeSectionLabel);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        final int[] iArr = {10, 15, 18, 20, 25};
        final ArrayList arrayList = new ArrayList();
        final SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(50);
        seekBar.setProgress(this.tipPercent);
        LinearLayout makeHeroCard = makeHeroCard();
        final TextView makeHeroPrimary = makeHeroPrimary("0.00");
        final TextView makeHeroSub = makeHeroSub("Total: 0.00");
        final TextView makeHeroSub2 = makeHeroSub("Tip: 0.00");
        makeHeroCard.addView(makeSmallOverline("PER PERSON"));
        makeHeroCard.addView(makeHeroPrimary);
        makeHeroCard.addView(makeHeroSub);
        makeHeroCard.addView(makeHeroSub2);
        final Runnable runnable = new Runnable() { // from class: com.expressive.calc.MainActivity.15
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildTipUI$33(makeFinanceInput, makeSectionLabel, makeHeroPrimary, makeHeroSub, makeHeroSub2, iArr, arrayList);
            }
        };
        for (int i = 0; i < 5; i++) {
            final int i2 = iArr[i];
            TextView textView = new TextView(this);
            textView.setText(i2 + "%");
            textView.setGravity(17);
            textView.setTextSize(2, 13.0f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setPadding(dp(4.0f), dp(10.0f), dp(4.0f), dp(10.0f));
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.16
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.lambda$buildTipUI$34(i2, seekBar, runnable, view);
                }
            });
            arrayList.add(textView);
            linearLayout2.addView(textView, weightedLp(1.0f, -2, dp(3.5f)));
        }
        linearLayout.addView(linearLayout2);
        seekBar.setPadding(dp(4.0f), dp(10.0f), dp(4.0f), dp(10.0f));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.expressive.calc.MainActivity.1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i3, boolean z) {
                MainActivity.this.tipPercent = i3;
                runnable.run();
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
            }
        });
        linearLayout.addView(seekBar);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setBackground(pillBg(this.palette.surfaceContainer, dp(22.0f)));
        linearLayout3.setPadding(dp(18.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, dp(8.0f), 0, dp(16.0f));
        TextView textView2 = new TextView(this);
        textView2.setText("Split Between");
        textView2.setTextSize(2, 15.0f);
        textView2.setTextColor(this.palette.onSurface);
        linearLayout3.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView textView3 = new TextView(this);
        textView3.setText(this.splitPeople + " people");
        textView3.setTextSize(2, 15.0f);
        textView3.setTextColor(this.palette.primary);
        textView3.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView3.setPadding(dp(12.0f), 0, dp(12.0f), 0);
        ExpressiveKeyView onKeyClick = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("minus", "Decrease people").setColors(this.palette.secondaryContainer, this.palette.onSecondaryContainer).setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.17
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildTipUI$35(textView3, runnable);
            }
        });
        ExpressiveKeyView onKeyClick2 = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.OPERATOR).setIcon("plus", "Increase people").setColors(this.palette.secondaryContainer, this.palette.onSecondaryContainer).setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.18
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildTipUI$36(textView3, runnable);
            }
        });
        linearLayout3.addView(onKeyClick, new LinearLayout.LayoutParams(dp(42.0f), dp(42.0f)));
        linearLayout3.addView(textView3);
        linearLayout3.addView(onKeyClick2, new LinearLayout.LayoutParams(dp(42.0f), dp(42.0f)));
        linearLayout.addView(linearLayout3, layoutParams);
        linearLayout.addView(makeHeroCard);
        makeFinanceInput.addTextChangedListener(simpleWatcher(runnable));
        runnable.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildTipUI$33(EditText editText, TextView textView, TextView textView2, TextView textView3, TextView textView4, int[] iArr, List list) {
        double parseDoubleSafe = parseDoubleSafe(editText.getText().toString());
        double d = (this.tipPercent / 100.0d) * parseDoubleSafe;
        double d2 = parseDoubleSafe + d;
        textView.setText("Tip Percentage: " + this.tipPercent + "%");
        textView2.setText(formatMoney(d2 / Math.max(1, this.splitPeople)));
        textView3.setText("Total Bill: " + formatMoney(d2));
        textView4.setText("Tip Amount: " + formatMoney(d));
        for (int i = 0; i < iArr.length; i++) {
            boolean z = iArr[i] == this.tipPercent;
            TextView textView5 = (TextView) list.get(i);
            ThemePalette themePalette = this.palette;
            textView5.setBackground(pillBg(z ? themePalette.primary : themePalette.surfaceContainerHigh, dp(18.0f)));
            TextView textView6 = (TextView) list.get(i);
            ThemePalette themePalette2 = this.palette;
            textView6.setTextColor(z ? themePalette2.onPrimary : themePalette2.onSurfaceVariant);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildTipUI$34(int i, SeekBar seekBar, Runnable runnable, View view) {
        this.tipPercent = i;
        seekBar.setProgress(i);
        hapticTick();
        runnable.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildTipUI$35(TextView textView, Runnable runnable) {
        if (this.splitPeople > 1) {
            this.splitPeople--;
            textView.setText(this.splitPeople + (this.splitPeople == 1 ? " person" : " people"));
            runnable.run();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildTipUI$36(TextView textView, Runnable runnable) {
        if (this.splitPeople < 30) {
            this.splitPeople++;
            textView.setText(this.splitPeople + " people");
            runnable.run();
        }
    }

    private void buildDiscountUI(LinearLayout linearLayout) {
        final EditText makeFinanceInput = makeFinanceInput("Original Price", "250.00");
        final EditText makeFinanceInput2 = makeFinanceInput("Discount (%)", String.valueOf(this.discountPreset));
        final EditText makeFinanceInput3 = makeFinanceInput("Sales Tax (%) — optional", "0");
        linearLayout.addView((View) makeFinanceInput.getParent());
        linearLayout.addView((View) makeFinanceInput2.getParent());
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        int[] iArr = {10, 20, 30, 40, 50};
        for (int i = 0; i < 5; i++) {
            final int i2 = iArr[i];
            TextView textView = new TextView(this);
            textView.setText(i2 + "%");
            textView.setGravity(17);
            textView.setTextSize(2, 13.0f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setPadding(dp(4.0f), dp(9.0f), dp(4.0f), dp(9.0f));
            textView.setBackground(pillBg(this.palette.surfaceContainerHigh, dp(18.0f)));
            textView.setTextColor(this.palette.onSurfaceVariant);
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.37
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.lambda$buildDiscountUI$37(i2, makeFinanceInput2, view);
                }
            });
            linearLayout2.addView(textView, weightedLp(1.0f, -2, dp(3.5f)));
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, dp(10.0f));
        linearLayout.addView(linearLayout2, layoutParams);
        linearLayout.addView((View) makeFinanceInput3.getParent());
        LinearLayout makeHeroCard = makeHeroCard();
        final TextView makeHeroPrimary = makeHeroPrimary("0.00");
        final TextView makeHeroSub = makeHeroSub("You Save: 0.00");
        final TextView makeHeroSub2 = makeHeroSub("Tax: 0.00");
        makeHeroCard.addView(makeSmallOverline("FINAL PRICE"));
        makeHeroCard.addView(makeHeroPrimary);
        makeHeroCard.addView(makeHeroSub);
        makeHeroCard.addView(makeHeroSub2);
        linearLayout.addView(makeHeroCard);
        Runnable runnable = new Runnable() { // from class: com.expressive.calc.MainActivity.38
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildDiscountUI$38(makeFinanceInput, makeFinanceInput2, makeFinanceInput3, makeHeroPrimary, makeHeroSub, makeHeroSub2);
            }
        };
        makeFinanceInput.addTextChangedListener(simpleWatcher(runnable));
        makeFinanceInput2.addTextChangedListener(simpleWatcher(runnable));
        makeFinanceInput3.addTextChangedListener(simpleWatcher(runnable));
        runnable.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildDiscountUI$37(int i, EditText editText, View view) {
        this.discountPreset = i;
        editText.setText(String.valueOf(i));
        hapticTick();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildDiscountUI$38(EditText editText, EditText editText2, EditText editText3, TextView textView, TextView textView2, TextView textView3) {
        double parseDoubleSafe = parseDoubleSafe(editText.getText().toString());
        double max = (Math.max(0.0d, Math.min(100.0d, parseDoubleSafe(editText2.getText().toString()))) / 100.0d) * parseDoubleSafe;
        double d = parseDoubleSafe - max;
        double max2 = (Math.max(0.0d, parseDoubleSafe(editText3.getText().toString())) / 100.0d) * d;
        textView.setText(formatMoney(d + max2));
        textView2.setText("You Save: " + formatMoney(max));
        textView3.setText("Tax: " + formatMoney(max2));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void buildLoanUI(LinearLayout linearLayout) {
        final EditText makeFinanceInput = makeFinanceInput("Loan Principal", "25000");
        final EditText makeFinanceInput2 = makeFinanceInput("Annual Interest Rate (%)", "7.5");
        final EditText makeFinanceInput3 = makeFinanceInput("Tenure", "5");
        linearLayout.addView((View) makeFinanceInput.getParent());
        linearLayout.addView((View) makeFinanceInput2.getParent());
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView((View) makeFinanceInput3.getParent(), new LinearLayout.LayoutParams(0, -2, 1.3f));
        SegmentedPillView colors = new SegmentedPillView(this).setItems(new String[]{"Yrs", "Mos"}).setTextSizeSp(12.5f).setColors(this.palette.surfaceContainerHigh, this.palette.primary, this.palette.onPrimary, this.palette.onSurfaceVariant);
        colors.setSelectedIndex(!this.loanInYears ? 1 : 0, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(48.0f), 0.7f);
        layoutParams.setMargins(dp(10.0f), 0, 0, dp(10.0f));
        linearLayout2.addView(colors, layoutParams);
        linearLayout.addView(linearLayout2);
        LinearLayout makeHeroCard = makeHeroCard();
        final TextView makeHeroPrimary = makeHeroPrimary("0.00");
        final TextView makeHeroSub = makeHeroSub("Total Interest: 0.00");
        final TextView makeHeroSub2 = makeHeroSub("Total Payment: 0.00");
        final RatioBarView ratioBarView = new RatioBarView(this);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, dp(12.0f));
        layoutParams2.setMargins(0, dp(14.0f), 0, dp(6.0f));
        final TextView textView = new TextView(this);
        textView.setTextSize(2, 11.5f);
        textView.setTextColor(this.palette.onPrimaryContainer);
        textView.setAlpha(0.8f);
        makeHeroCard.addView(makeSmallOverline("MONTHLY EMI"));
        makeHeroCard.addView(makeHeroPrimary);
        makeHeroCard.addView(makeHeroSub);
        makeHeroCard.addView(makeHeroSub2);
        makeHeroCard.addView(ratioBarView, layoutParams2);
        makeHeroCard.addView(textView);
        linearLayout.addView(makeHeroCard);
        final Runnable runnable = new Runnable() { // from class: com.expressive.calc.MainActivity.48
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$buildLoanUI$39(makeFinanceInput, makeFinanceInput2, makeFinanceInput3, makeHeroPrimary, makeHeroSub, makeHeroSub2, ratioBarView, textView);
            }
        };
        colors.setOnSelectListener(new SegmentedPillView.OnSelectListener() { // from class: com.expressive.calc.MainActivity.49
            @Override // com.expressive.calc.SegmentedPillView.OnSelectListener
            public final void onSelected(int i) {
                MainActivity.this.lambda$buildLoanUI$40(runnable, i);
            }
        });
        makeFinanceInput.addTextChangedListener(simpleWatcher(runnable));
        makeFinanceInput2.addTextChangedListener(simpleWatcher(runnable));
        makeFinanceInput3.addTextChangedListener(simpleWatcher(runnable));
        runnable.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildLoanUI$39(EditText editText, EditText editText2, EditText editText3, TextView textView, TextView textView2, TextView textView3, RatioBarView ratioBarView, TextView textView4) {
        double d;
        double max = Math.max(0.0d, parseDoubleSafe(editText.getText().toString()));
        double max2 = Math.max(0.0d, parseDoubleSafe(editText2.getText().toString()));
        double max3 = Math.max(1.0d, parseDoubleSafe(editText3.getText().toString()));
        if (this.loanInYears) {
            max3 *= 12.0d;
        }
        int round = (int) Math.round(max3);
        double d2 = (max2 / 12.0d) / 100.0d;
        if (d2 == 0.0d) {
            d = max / Math.max(1, round);
        } else {
            double pow = Math.pow(d2 + 1.0d, round);
            d = ((d2 * max) * pow) / (pow - 1.0d);
        }
        double d3 = round * d;
        double max4 = Math.max(0.0d, d3 - max);
        float f = d3 > 0.0d ? (float) (max / d3) : 0.5f;
        textView.setText(formatMoney(d));
        textView2.setText("Total Interest: " + formatMoney(max4));
        textView3.setText("Total Payment: " + formatMoney(d3));
        ratioBarView.setData(f, this.palette.primary, this.palette.tertiaryContainer);
        textView4.setText(String.format(Locale.US, "Principal %.0f%%  •  Interest %.0f%%", Float.valueOf(f * 100.0f), Float.valueOf((1.0f - f) * 100.0f)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildLoanUI$40(Runnable runnable, int i) {
        this.loanInYears = i == 0;
        runnable.run();
    }

    private EditText makeFinanceInput(String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(pillBg(this.palette.surfaceContainer, dp(18.0f)));
        linearLayout.setPadding(dp(16.0f), dp(10.0f), dp(16.0f), dp(10.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, dp(10.0f));
        linearLayout.setLayoutParams(layoutParams);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 11.5f);
        textView.setTextColor(this.palette.onSurfaceVariant);
        linearLayout.addView(textView);
        EditText editText = new EditText(this);
        editText.setBackground(null);
        editText.setText(str2);
        editText.setInputType(8194);
        editText.setTextSize(2, 22.0f);
        editText.setTextColor(this.palette.onSurface);
        editText.setTypeface(Typeface.create("sans-serif-medium", 0));
        editText.setPadding(0, dp(2.0f), 0, 0);
        editText.setSingleLine(true);
        linearLayout.addView(editText);
        return editText;
    }

    private LinearLayout makeHeroCard() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(pillBg(this.palette.primaryContainer, dp(26.0f)));
        linearLayout.setPadding(dp(22.0f), dp(20.0f), dp(22.0f), dp(20.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, dp(4.0f), 0, dp(12.0f));
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    private TextView makeSmallOverline(String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 11.0f);
        textView.setLetterSpacing(0.1f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(this.palette.onPrimaryContainer);
        textView.setAlpha(0.75f);
        return textView;
    }

    private TextView makeHeroPrimary(String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 40.0f);
        textView.setTypeface(Typeface.create("sans-serif-light", 0));
        textView.setTextColor(this.palette.onPrimaryContainer);
        textView.setPadding(0, dp(2.0f), 0, dp(8.0f));
        return textView;
    }

    private TextView makeHeroSub(String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 14.5f);
        textView.setTextColor(this.palette.onPrimaryContainer);
        textView.setPadding(0, dp(2.0f), 0, dp(2.0f));
        return textView;
    }

    private TextView makeSectionLabel(String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 13.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(this.palette.onSurfaceVariant);
        textView.setPadding(dp(4.0f), dp(8.0f), dp(4.0f), dp(8.0f));
        return textView;
    }

    private TextWatcher simpleWatcher(final Runnable runnable) {
        return new TextWatcher() { // from class: com.expressive.calc.MainActivity.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                runnable.run();
            }
        };
    }

    private double parseDoubleSafe(String str) {
        try {
            return Double.parseDouble(str.replace(",", "").trim());
        } catch (Exception e) {
            return 0.0d;
        }
    }

    private String formatMoney(double d) {
        return MathEngine.formatNumber(d, 2, this.prefs.isGrouping());
    }

    private void buildSheetOverlay() {
        this.sheetOverlay = new FrameLayout(this);
        this.sheetOverlay.setVisibility(8);
        this.sheetScrim = new View(this);
        this.sheetScrim.setBackgroundColor(1929379840);
        this.sheetScrim.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.41
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$buildSheetOverlay$41(view);
            }
        });
        this.sheetOverlay.addView(this.sheetScrim, new FrameLayout.LayoutParams(-1, -1));
        this.sheetCard = new LinearLayout(this);
        this.sheetCard.setOrientation(1);
        this.sheetCard.setClickable(true);
        this.sheetCard.setPadding(dp(20.0f), dp(10.0f), dp(20.0f), dp(24.0f));
        this.sheetOverlay.addView(this.sheetCard, new FrameLayout.LayoutParams(-1, -2, 80));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildSheetOverlay$41(View view) {
        dismissSheet();
    }

    private void presentSheet(View view, int i) {
        hideKeyboard();
        this.sheetCard.removeAllViews();
        View view2 = new View(this);
        view2.setBackground(pillBg(this.palette.outlineVariant, dp(4.0f)));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(40.0f), dp(4.0f));
        layoutParams.gravity = 1;
        layoutParams.setMargins(0, dp(2.0f), 0, dp(14.0f));
        this.sheetCard.addView(view2, layoutParams);
        this.sheetCard.setBackground(topRoundedBg(this.palette.surfaceContainerLow, dp(28.0f)));
        LinearLayout linearLayout = this.sheetCard;
        if (i > 0) {
            linearLayout.addView(view, new LinearLayout.LayoutParams(-1, i));
        } else {
            linearLayout.addView(view, new LinearLayout.LayoutParams(-1, -2));
        }
        this.sheetOverlay.setVisibility(0);
        this.sheetScrim.setAlpha(0.0f);
        this.sheetScrim.animate().alpha(1.0f).setDuration(200L).start();
        this.sheetCard.setTranslationY(dp(420.0f));
        this.sheetCard.animate().translationY(0.0f).setDuration(300L).setInterpolator(new DecelerateInterpolator(2.3f)).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissSheet() {
        this.sheetScrim.animate().alpha(0.0f).setDuration(180L).start();
        this.sheetCard.animate().translationY(this.sheetCard.getHeight() + dp(40.0f)).setDuration(220L).setInterpolator(new DecelerateInterpolator()).setListener(new AnimatorListenerAdapter() { // from class: com.expressive.calc.MainActivity.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                MainActivity.this.sheetCard.animate().setListener(null);
                MainActivity.this.sheetOverlay.setVisibility(8);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openThemeSheet() {
        ExpressiveKeyView expressiveKeyView;
        String str;
        List<ThemePalette.ThemeOption> list;
        LinearLayout linearLayout;
        int i;
        TextView textView;
        float f;
        MainActivity mainActivity = this;
        ScrollView scrollView = new ScrollView(mainActivity);
        int i2 = 0;
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(1);
        LinearLayout linearLayout3 = new LinearLayout(mainActivity);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        final TextView textView2 = new TextView(mainActivity);
        textView2.setText("Theme & Settings");
        textView2.setTextSize(2, 22.0f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(mainActivity.palette.onSurface);
        linearLayout3.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        ExpressiveKeyView onKeyClick = new ExpressiveKeyView(mainActivity).setRole(ExpressiveKeyView.Role.UTILITY).setIcon("close", "Close").setColors(mainActivity.palette.surfaceContainerHigh, mainActivity.palette.onSurfaceVariant).setOnKeyClick(mainActivity.new AnonymousClass23());
        linearLayout3.addView(onKeyClick, new LinearLayout.LayoutParams(mainActivity.dp(38.0f), mainActivity.dp(38.0f)));
        linearLayout2.addView(linearLayout3);
        final TextView makeSectionLabel = mainActivity.makeSectionLabel("Appearance");
        linearLayout2.addView(makeSectionLabel);
        final SegmentedPillView colors = new SegmentedPillView(mainActivity).setItems(new String[]{"System", "Light", "Dark"}).setTextSizeSp(13.0f).setColors(mainActivity.palette.surfaceContainerHigh, mainActivity.palette.primary, mainActivity.palette.onPrimary, mainActivity.palette.onSurfaceVariant);
        colors.setSelectedIndex(mainActivity.prefs.getAppearance(), false);
        linearLayout2.addView(colors, new LinearLayout.LayoutParams(-1, mainActivity.dp(42.0f)));
        TextView makeSectionLabel2 = mainActivity.makeSectionLabel("Color Palette");
        linearLayout2.addView(makeSectionLabel2);
        List<ThemePalette.ThemeOption> options = ThemePalette.getOptions(mainActivity);
        final ExpressiveKeyView expressiveKeyView2 = onKeyClick;
        ArrayList arrayList2 = new ArrayList();
        final ArrayList arrayList = arrayList2;
        String themeId = mainActivity.prefs.getThemeId();
        LinearLayout linearLayout4 = new LinearLayout(mainActivity);
        linearLayout4.setOrientation(1);
        int i3 = 0;
        while (i3 < options.size()) {
            LinearLayout linearLayout5 = new LinearLayout(mainActivity);
            linearLayout5.setOrientation(i2);
            TextView textView3 = makeSectionLabel2;
            linearLayout5.setPadding(0, mainActivity.dp(4.0f), 0, mainActivity.dp(8.0f));
            int i4 = 0;
            while (i4 < 4) {
                final SegmentedPillView segmentedPillView = colors;
                final int i5 = i3 + i4;
                LinearLayout linearLayout6 = new LinearLayout(mainActivity);
                int i6 = i4;
                linearLayout6.setOrientation(1);
                linearLayout6.setGravity(1);
                if (i5 >= options.size()) {
                    expressiveKeyView = expressiveKeyView2;
                    str = themeId;
                    list = options;
                    linearLayout = linearLayout5;
                    i = i3;
                    textView = textView3;
                    f = 1.0f;
                } else {
                    final ThemePalette.ThemeOption themeOption = options.get(i5);
                    final TextView textView4 = textView2;
                    final TextView textView5 = makeSectionLabel;
                    ThemeSwatchView themeSwatchView = new ThemeSwatchView(mainActivity, themeOption.swatchPrimary, themeOption.swatchSecondary, themeOption.swatchTertiary);
                    themeSwatchView.setRingAndCheck(mainActivity.palette.primary, mainActivity.palette.onPrimary);
                    themeSwatchView.setSelectedState(themeOption.id.equals(themeId), false);
                    arrayList2.add(themeSwatchView);
                    TextView textView6 = new TextView(mainActivity);
                    textView6.setText(themeOption.name);
                    textView6.setTextSize(2, 11.5f);
                    textView6.setTextColor(mainActivity.palette.onSurfaceVariant);
                    textView6.setPadding(0, mainActivity.dp(4.0f), 0, 0);
                    linearLayout6.addView(themeSwatchView, new LinearLayout.LayoutParams(mainActivity.dp(50.0f), mainActivity.dp(50.0f)));
                    linearLayout6.addView(textView6);
                    str = themeId;
                    list = options;
                    i = i3;
                    f = 1.0f;
                    linearLayout = linearLayout5;
                    final TextView textView7 = textView3;
                    View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.24
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            MainActivity.this.lambda$openThemeSheet$42(themeOption, arrayList, i5, textView4, expressiveKeyView2, segmentedPillView, textView5, textView7, view);
                        }
                    };
                    mainActivity = this;
                    expressiveKeyView = expressiveKeyView2;
                    textView = textView7;
                    linearLayout6.setOnClickListener(onClickListener);
                }
                linearLayout.addView(linearLayout6, new LinearLayout.LayoutParams(0, -2, f));
                textView3 = textView;
                linearLayout5 = linearLayout;
                themeId = str;
                options = list;
                i3 = i;
                i4 = i6 + 1;
            }
            linearLayout4.addView(linearLayout5);
            i3 += 4;
            makeSectionLabel2 = textView3;
            i2 = 0;
        }
        final ArrayList arrayList3 = arrayList2;
        final ExpressiveKeyView expressiveKeyView3 = expressiveKeyView2;
        final TextView textView8 = makeSectionLabel2;
        linearLayout2.addView(linearLayout4);
        linearLayout2.addView(mainActivity.makeSectionLabel("Button Shape Style"));
        final SegmentedPillView colors2 = new SegmentedPillView(mainActivity).setItems(new String[]{"Expressive", "Pill", "Squircle"}).setTextSizeSp(13.0f).setColors(mainActivity.palette.surfaceContainerHigh, mainActivity.palette.primary, mainActivity.palette.onPrimary, mainActivity.palette.onSurfaceVariant);
        colors2.setSelectedIndex(mainActivity.prefs.getShapeStyle(), false);
        colors2.setOnSelectListener(new SegmentedPillView.OnSelectListener() { // from class: com.expressive.calc.MainActivity.25
            @Override // com.expressive.calc.SegmentedPillView.OnSelectListener
            public final void onSelected(int i7) {
                MainActivity.this.lambda$openThemeSheet$43(i7);
            }
        });
        linearLayout2.addView(colors2, new LinearLayout.LayoutParams(-1, mainActivity.dp(42.0f)));
        linearLayout2.addView(mainActivity.makeSectionLabel("Preferences"));
        boolean isAmoled = mainActivity.prefs.isAmoled();
        BoolListener boolListener = new BoolListener() { // from class: com.expressive.calc.MainActivity.26
            @Override // com.expressive.calc.MainActivity.BoolListener
            public final void onChange(boolean z) {
                MainActivity.this.lambda$openThemeSheet$44(textView2, expressiveKeyView3, colors, makeSectionLabel, textView8, colors2, z);
            }
        };
        final TextView textView9 = textView2;
        final TextView textView10 = makeSectionLabel;
        final SegmentedPillView segmentedPillView2 = colors;
        makeSwitchRow(linearLayout2, "AMOLED Pure Black", "True black surfaces in dark mode", isAmoled, boolListener);
        makeSwitchRow(linearLayout2, "Haptic Feedback", "Crisp vibration when tapping keys", this.prefs.isHaptics(), new BoolListener() { // from class: com.expressive.calc.MainActivity.27
            @Override // com.expressive.calc.MainActivity.BoolListener
            public final void onChange(boolean z) {
                MainActivity.this.lambda$openThemeSheet$45(z);
            }
        });
        makeSwitchRow(linearLayout2, "Thousands Grouping", "Format numbers like 1,234,567", this.prefs.isGrouping(), new BoolListener() { // from class: com.expressive.calc.MainActivity.28
            @Override // com.expressive.calc.MainActivity.BoolListener
            public final void onChange(boolean z) {
                MainActivity.this.lambda$openThemeSheet$46(z);
            }
        });
        makeSwitchRow(linearLayout2, "Keep Screen On", "Prevent screen timeout while calculating", this.prefs.isKeepAwake(), new BoolListener() { // from class: com.expressive.calc.MainActivity.29
            @Override // com.expressive.calc.MainActivity.BoolListener
            public final void onChange(boolean z) {
                MainActivity.this.lambda$openThemeSheet$47(z);
            }
        });
        final TextView makeSectionLabel3 = makeSectionLabel("Decimal Precision: " + this.prefs.getPrecision() + " digits");
        linearLayout2.addView(makeSectionLabel3);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(10);
        seekBar.setProgress(this.prefs.getPrecision() - 2);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.expressive.calc.MainActivity.4
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i7, boolean z) {
                int i8 = i7 + 2;
                MainActivity.this.prefs.setPrecision(i8);
                makeSectionLabel3.setText("Decimal Precision: " + i8 + " digits");
                MainActivity.this.updateDisplay();
                MainActivity.this.updateConverterUI();
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
            }
        });
        linearLayout2.addView(seekBar);
        segmentedPillView2.setOnSelectListener(new SegmentedPillView.OnSelectListener() { // from class: com.expressive.calc.MainActivity.30
            @Override // com.expressive.calc.SegmentedPillView.OnSelectListener
            public final void onSelected(int i7) {
                MainActivity.this.lambda$openThemeSheet$48(textView9, expressiveKeyView3, segmentedPillView2, textView10, textView8, colors2, arrayList3, i7);
            }
        });
        scrollView.addView(linearLayout2);
        presentSheet(scrollView, (int) (getResources().getDisplayMetrics().heightPixels * 0.72f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openThemeSheet$42(ThemePalette.ThemeOption themeOption, List list, int i, TextView textView, ExpressiveKeyView expressiveKeyView, SegmentedPillView segmentedPillView, TextView textView2, TextView textView3, View view) {
        hapticTick();
        this.prefs.setThemeId(themeOption.id);
        this.palette = ThemePalette.resolve(this, themeOption.id, this.prefs.getAppearance(), this.prefs.isAmoled());
        int i2 = 0;
        while (i2 < list.size()) {
            ThemeSwatchView themeSwatchView = (ThemeSwatchView) list.get(i2);
            themeSwatchView.setRingAndCheck(this.palette.primary, this.palette.onPrimary);
            themeSwatchView.setSelectedState(i2 == i, true);
            i2++;
        }
        applyTheme(true);
        refreshSheetColors(textView, expressiveKeyView, segmentedPillView, textView2, textView3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openThemeSheet$43(int i) {
        this.prefs.setShapeStyle(i);
        applyTheme(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openThemeSheet$44(TextView textView, ExpressiveKeyView expressiveKeyView, SegmentedPillView segmentedPillView, TextView textView2, TextView textView3, SegmentedPillView segmentedPillView2, boolean z) {
        this.prefs.setAmoled(z);
        this.palette = ThemePalette.resolve(this, this.prefs.getThemeId(), this.prefs.getAppearance(), z);
        applyTheme(true);
        refreshSheetColors(textView, expressiveKeyView, segmentedPillView, textView2, textView3);
        segmentedPillView2.setColors(this.palette.surfaceContainerHigh, this.palette.primary, this.palette.onPrimary, this.palette.onSurfaceVariant);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openThemeSheet$45(boolean z) {
        this.prefs.setHaptics(z);
        applyTheme(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openThemeSheet$46(boolean z) {
        this.prefs.setGrouping(z);
        updateDisplay();
        updateConverterUI();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openThemeSheet$47(boolean z) {
        this.prefs.setKeepAwake(z);
        applyKeepAwake();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openThemeSheet$48(TextView textView, ExpressiveKeyView expressiveKeyView, SegmentedPillView segmentedPillView, TextView textView2, TextView textView3, SegmentedPillView segmentedPillView2, List list, int i) {
        this.prefs.setAppearance(i);
        this.palette = ThemePalette.resolve(this, this.prefs.getThemeId(), i, this.prefs.isAmoled());
        applyTheme(true);
        refreshSheetColors(textView, expressiveKeyView, segmentedPillView, textView2, textView3);
        segmentedPillView2.setColors(this.palette.surfaceContainerHigh, this.palette.primary, this.palette.onPrimary, this.palette.onSurfaceVariant);
        Iterator it = list.iterator();
        while (it.hasNext()) {
            ((ThemeSwatchView) it.next()).setRingAndCheck(this.palette.primary, this.palette.onPrimary);
        }
    }

    private void refreshSheetColors(TextView textView, ExpressiveKeyView expressiveKeyView, SegmentedPillView segmentedPillView, TextView textView2, TextView textView3) {
        this.sheetCard.setBackground(topRoundedBg(this.palette.surfaceContainerLow, dp(28.0f)));
        textView.setTextColor(this.palette.onSurface);
        expressiveKeyView.setColors(this.palette.surfaceContainerHigh, this.palette.onSurfaceVariant);
        segmentedPillView.setColors(this.palette.surfaceContainerHigh, this.palette.primary, this.palette.onPrimary, this.palette.onSurfaceVariant);
        textView2.setTextColor(this.palette.onSurfaceVariant);
        textView3.setTextColor(this.palette.onSurfaceVariant);
    }

    private Switch makeSwitchRow(LinearLayout linearLayout, String str, String str2, boolean z, final BoolListener boolListener) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(dp(4.0f), dp(8.0f), dp(2.0f), dp(8.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 15.0f);
        textView.setTextColor(this.palette.onSurface);
        TextView textView2 = new TextView(this);
        textView2.setText(str2);
        textView2.setTextSize(2, 12.0f);
        textView2.setTextColor(this.palette.onSurfaceVariant);
        linearLayout3.addView(textView);
        linearLayout3.addView(textView2);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final Switch r8 = new Switch(this);
        r8.setChecked(z);
        r8.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.expressive.calc.MainActivity.19
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                MainActivity.this.lambda$makeSwitchRow$49(boolListener, compoundButton, z2);
            }
        });
        linearLayout2.addView(r8);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.lambda$makeSwitchRow$50(r8, view);
            }
        });
        linearLayout.addView(linearLayout2);
        return r8;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$makeSwitchRow$49(BoolListener boolListener, CompoundButton compoundButton, boolean z) {
        hapticTick();
        boolListener.onChange(z);
    }

    static /* synthetic */ void lambda$makeSwitchRow$50(Switch r0, View view) {
        r0.setChecked(!r0.isChecked());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openHistorySheet() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        final TextView textView = new TextView(this);
        textView.setText("History (" + this.history.size() + ")");
        textView.setTextSize(2, 22.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(this.palette.onSurface);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (!this.history.isEmpty()) {
            ExpressiveKeyView onKeyClick = new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.UTILITY).setIcon("trash", "Clear history").setColors(this.palette.errorContainer, this.palette.onErrorContainer).setOnKeyClick(new Runnable() { // from class: com.expressive.calc.MainActivity.39
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$openHistorySheet$52();
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(38.0f), dp(38.0f));
            layoutParams.setMargins(0, 0, dp(8.0f), 0);
            linearLayout2.addView(onKeyClick, layoutParams);
        }
        linearLayout2.addView(new ExpressiveKeyView(this).setRole(ExpressiveKeyView.Role.UTILITY).setIcon("close", "Close").setColors(this.palette.surfaceContainerHigh, this.palette.onSurfaceVariant).setOnKeyClick(new AnonymousClass23()), new LinearLayout.LayoutParams(dp(38.0f), dp(38.0f)));
        linearLayout.addView(linearLayout2);
        final EditText editText = new EditText(this);
        editText.setHint("Search calculations…");
        editText.setHintTextColor(this.palette.onSurfaceVariant);
        editText.setTextColor(this.palette.onSurface);
        editText.setTextSize(2, 14.0f);
        editText.setSingleLine(true);
        editText.setBackground(pillBg(this.palette.surfaceContainerHigh, dp(22.0f)));
        editText.setPadding(dp(16.0f), dp(10.0f), dp(16.0f), dp(10.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.setMargins(0, dp(10.0f), 0, dp(10.0f));
        linearLayout.addView(editText, layoutParams2);
        ScrollView scrollView = new ScrollView(this);
        final LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        scrollView.addView(linearLayout3);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        Runnable runnable = new Runnable() { // from class: com.expressive.calc.MainActivity.40
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$openHistorySheet$56(linearLayout3, editText, textView);
            }
        };
        editText.addTextChangedListener(simpleWatcher(runnable));
        runnable.run();
        presentSheet(linearLayout, (int) (getResources().getDisplayMetrics().heightPixels * 0.68f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openHistorySheet$52() {
        int i;
        if (this.palette.isDark) {
            i = android.R.style.Theme_DeviceDefault_Dialog_Alert;
        } else {
            i = android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        }
        new AlertDialog.Builder(this, i).setTitle("Clear history?").setMessage("All saved calculations will be removed.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Clear", new DialogInterface.OnClickListener() { // from class: com.expressive.calc.MainActivity.22
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                MainActivity.this.lambda$openHistorySheet$51(dialogInterface, i2);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openHistorySheet$51(DialogInterface dialogInterface, int i) {
        this.history.clear();
        this.prefs.saveHistory(this.history);
        updateHistoryBadge();
        dismissSheet();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r11v3, types: [android.view.View, android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r1v1, types: [android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r1v14, types: [android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r1v15 */
    /* JADX WARN: Type inference failed for: r1v16 */
    /* JADX WARN: Type inference failed for: r1v17 */
    public /* synthetic */ void lambda$openHistorySheet$56(LinearLayout linearLayout, final EditText editText, final TextView textView) {
        String str;
        LinearLayout linearLayout2 = linearLayout;
        linearLayout2.removeAllViews();
        String lowerCase = editText.getText().toString().trim().toLowerCase(Locale.US);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String str2 = "";
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        LinearLayout r1 = linearLayout2;
        while (i2 < this.history.size()) {
            final int idx = i2;
            final HistoryEntry historyEntry = this.history.get(idx);
            if (lowerCase.isEmpty() || historyEntry.expression.toLowerCase(Locale.US).contains(lowerCase) || historyEntry.result.toLowerCase(Locale.US).contains(lowerCase)) {
                i3++;
                String dateGroup = dateGroup(historyEntry.timestamp);
                if (!dateGroup.equals(str2)) {
                    r1.addView(makeSectionLabel(dateGroup));
                    str2 = dateGroup;
                }
                LinearLayout linearLayout3 = new LinearLayout(this);
                linearLayout3.setOrientation(i);
                linearLayout3.setGravity(16);
                linearLayout3.setBackground(pillBg(this.palette.surfaceContainer, dp(18.0f)));
                linearLayout3.setPadding(dp(16.0f), dp(12.0f), dp(12.0f), dp(12.0f));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.setMargins(i, i, i, dp(8.0f));
                LinearLayout linearLayout4 = new LinearLayout(this);
                linearLayout4.setOrientation(1);
                TextView textView2 = new TextView(this);
                textView2.setText(historyEntry.expression);
                textView2.setTextSize(2, 15.0f);
                textView2.setTextColor(this.palette.onSurfaceVariant);
                TextView textView3 = new TextView(this);
                textView3.setText("= " + historyEntry.result);
                textView3.setTextSize(2, 22.0f);
                textView3.setTypeface(Typeface.create("sans-serif-medium", 0));
                textView3.setTextColor(this.palette.onSurface);
                TextView textView4 = new TextView(this);
                str = lowerCase;
                textView4.setText((historyEntry.isDeg ? "DEG" : "RAD") + "  •  " + simpleDateFormat.format(new Date(historyEntry.timestamp)));
                textView4.setTextSize(2, 11.0f);
                textView4.setTextColor(this.palette.onSurfaceVariant);
                textView4.setAlpha(0.75f);
                linearLayout4.addView(textView2);
                linearLayout4.addView(textView3);
                linearLayout4.addView(textView4);
                linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
                TextView textView5 = new TextView(this);
                textView5.setText("✕");
                textView5.setTextSize(2, 15.0f);
                textView5.setTextColor(this.palette.onSurfaceVariant);
                textView5.setPadding(dp(12.0f), dp(10.0f), dp(8.0f), dp(10.0f));
                textView5.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.8
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.lambda$openHistorySheet$53(idx, textView, editText, view);
                    }
                });
                linearLayout3.addView(textView5);
                linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.expressive.calc.MainActivity.9
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.lambda$openHistorySheet$54(historyEntry, view);
                    }
                });
                linearLayout3.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.expressive.calc.MainActivity.10
                    @Override // android.view.View.OnLongClickListener
                    public final boolean onLongClick(View view) {
                        return MainActivity.this.lambda$openHistorySheet$55(historyEntry, view);
                    }
                });
                r1 = linearLayout;
                r1.addView(linearLayout3, layoutParams);
            } else {
                str = lowerCase;
            }
            i2++;
            lowerCase = str;
            i = 0;
        }
        if (i3 == 0) {
            TextView textView6 = new TextView(this);
            textView6.setText(this.history.isEmpty() ? "No calculations yet" : "No matching results");
            textView6.setGravity(17);
            textView6.setTextSize(2, 15.0f);
            textView6.setTextColor(this.palette.onSurfaceVariant);
            textView6.setPadding(0, dp(48.0f), 0, dp(48.0f));
            r1.addView(textView6);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openHistorySheet$53(int i, TextView textView, EditText editText, View view) {
        this.history.remove(i);
        this.prefs.saveHistory(this.history);
        updateHistoryBadge();
        textView.setText("History (" + this.history.size() + ")");
        editText.setText(editText.getText().toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openHistorySheet$54(HistoryEntry historyEntry, View view) {
        showMode(0, true);
        this.modePill.setSelectedIndex(0, true);
        this.expression = historyEntry.result.replace(",", "");
        this.justEvaluated = false;
        this.isErrorState = false;
        updateDisplay();
        dismissSheet();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$openHistorySheet$55(HistoryEntry historyEntry, View view) {
        showMode(0, true);
        this.modePill.setSelectedIndex(0, true);
        this.expression = historyEntry.expression.replace(",", "");
        this.justEvaluated = false;
        this.isErrorState = false;
        updateDisplay();
        dismissSheet();
        return true;
    }

    private String dateGroup(long j) {
        Calendar calendar = Calendar.getInstance();
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTimeInMillis(j);
        if (calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6)) {
            return "Today";
        }
        calendar.add(6, -1);
        if (calendar.get(1) == calendar2.get(1) && calendar.get(6) == calendar2.get(6)) {
            return "Yesterday";
        }
        return "Earlier";
    }

    private void applyTheme(boolean z) {
        int shapeStyle = this.prefs.getShapeStyle();
        boolean isHaptics = this.prefs.isHaptics();
        this.rootFrame.setBackgroundColor(this.palette.surface);
        updateSystemBarIcons();
        this.historyBtn.setColors(this.palette.surfaceContainerHigh, this.palette.onSurface).setShapeStyle(1).setHaptics(isHaptics);
        this.historyDot.setBackground(pillBg(this.palette.primary, dp(4.0f)));
        this.themeBtn.setColors(this.palette.primaryContainer, this.palette.onPrimaryContainer).setShapeStyle(1).setHaptics(isHaptics);
        this.modePill.setColors(this.palette.surfaceContainerHigh, this.palette.primary, this.palette.onPrimary, this.palette.onSurfaceVariant).setHaptics(isHaptics);
        this.exprText.setTextColor(this.palette.onSurface);
        TextView textView = this.previewText;
        boolean z2 = this.isErrorState;
        ThemePalette themePalette = this.palette;
        textView.setTextColor(z2 ? themePalette.error : themePalette.onSurfaceVariant);
        this.degBadge.setBackground(pillBg(this.palette.secondaryContainer, dp(14.0f)));
        this.degBadge.setTextColor(this.palette.onSecondaryContainer);
        this.memBadge.setBackground(pillBg(this.palette.tertiaryContainer, dp(14.0f)));
        this.memBadge.setTextColor(this.palette.onTertiaryContainer);
        this.ansBadge.setBackground(pillBg(this.palette.surfaceContainerHigh, dp(14.0f)));
        this.ansBadge.setTextColor(this.palette.onSurfaceVariant);
        View findViewWithTag = this.calcDisplayArea.findViewWithTag("hint_text");
        if (findViewWithTag instanceof TextView) {
            ((TextView) findViewWithTag).setTextColor(this.palette.onSurfaceVariant);
            findViewWithTag.setAlpha(0.55f);
        }
        ExpressiveKeyView expressiveKeyView = this.sciToggleBtn;
        boolean z3 = this.sciOpen;
        ThemePalette themePalette2 = this.palette;
        int i = z3 ? themePalette2.primaryContainer : themePalette2.surfaceContainerHigh;
        boolean z4 = this.sciOpen;
        ThemePalette themePalette3 = this.palette;
        expressiveKeyView.setColors(i, z4 ? themePalette3.onPrimaryContainer : themePalette3.onSurface).setShapeStyle(1).setHaptics(isHaptics);
        ExpressiveKeyView expressiveKeyView2 = this.invBtn;
        boolean z5 = this.invMode;
        ThemePalette themePalette4 = this.palette;
        int i2 = z5 ? themePalette4.primary : themePalette4.surfaceContainerHigh;
        boolean z6 = this.invMode;
        ThemePalette themePalette5 = this.palette;
        expressiveKeyView2.setColors(i2, z6 ? themePalette5.onPrimary : themePalette5.onSurfaceVariant).setShapeStyle(1).setHaptics(isHaptics);
        for (ExpressiveKeyView expressiveKeyView3 : this.utilPills) {
            if (expressiveKeyView3 != this.invBtn) {
                expressiveKeyView3.setColors(this.palette.surfaceContainerHigh, this.palette.onSurfaceVariant).setShapeStyle(1).setHaptics(isHaptics);
            }
        }
        Iterator<ExpressiveKeyView> it = this.sciKeys.iterator();
        while (it.hasNext()) {
            it.next().setColors(this.palette.sciKeyBg, this.palette.sciKeyFg).setShapeStyle(1).setHaptics(isHaptics);
        }
        for (ExpressiveKeyView expressiveKeyView4 : this.mainKeys) {
            switch (AnonymousClass5.$SwitchMap$com$expressive$calc$ExpressiveKeyView$Role[expressiveKeyView4.getRole().ordinal()]) {
                case 1:
                    expressiveKeyView4.setColors(this.palette.acKeyBg, this.palette.acKeyFg);
                    break;
                case 2:
                    expressiveKeyView4.setColors(this.palette.opKeyBg, this.palette.opKeyFg);
                    break;
                case MODE_FINANCE /* 3 */:
                    expressiveKeyView4.setColors(this.palette.equalsKeyBg, this.palette.equalsKeyFg);
                    break;
                default:
                    expressiveKeyView4.setColors(this.palette.digitKeyBg, this.palette.digitKeyFg);
                    break;
            }
            expressiveKeyView4.setShapeStyle(shapeStyle).setHaptics(isHaptics);
        }
        this.convFromCard.setBackground(pillBg(this.palette.surfaceContainer, dp(24.0f)));
        this.convToCard.setBackground(pillBg(this.palette.primaryContainer, dp(24.0f)));
        this.convFromUnitLabel.setTextColor(this.palette.onSurfaceVariant);
        this.convFromValText.setTextColor(this.palette.onSurface);
        this.convToUnitLabel.setTextColor(this.palette.onPrimaryContainer);
        this.convToValText.setTextColor(this.palette.onPrimaryContainer);
        this.convSwapBtn.setColors(this.palette.primary, this.palette.onPrimary).setShapeStyle(1).setHaptics(isHaptics);
        for (ExpressiveKeyView expressiveKeyView5 : this.convKeys) {
            switch (AnonymousClass5.$SwitchMap$com$expressive$calc$ExpressiveKeyView$Role[expressiveKeyView5.getRole().ordinal()]) {
                case 1:
                    expressiveKeyView5.setColors(this.palette.acKeyBg, this.palette.acKeyFg);
                    break;
                case 2:
                    expressiveKeyView5.setColors(this.palette.opKeyBg, this.palette.opKeyFg);
                    break;
                case MODE_FINANCE /* 3 */:
                    expressiveKeyView5.setColors(this.palette.equalsKeyBg, this.palette.equalsKeyFg);
                    break;
                default:
                    expressiveKeyView5.setColors(this.palette.digitKeyBg, this.palette.digitKeyFg);
                    break;
            }
            expressiveKeyView5.setShapeStyle(shapeStyle).setHaptics(isHaptics);
        }
        updateConverterUI();
        for (ExpressiveKeyView expressiveKeyView6 : this.progKeys) {
            switch (AnonymousClass5.$SwitchMap$com$expressive$calc$ExpressiveKeyView$Role[expressiveKeyView6.getRole().ordinal()]) {
                case 1:
                    expressiveKeyView6.setColors(this.palette.acKeyBg, this.palette.acKeyFg);
                    break;
                case 2:
                    expressiveKeyView6.setColors(this.palette.opKeyBg, this.palette.opKeyFg);
                    break;
                case MODE_FINANCE /* 3 */:
                    expressiveKeyView6.setColors(this.palette.equalsKeyBg, this.palette.equalsKeyFg);
                    break;
                case 4:
                    expressiveKeyView6.setColors(this.palette.sciKeyBg, this.palette.sciKeyFg);
                    break;
                default:
                    expressiveKeyView6.setColors(this.palette.digitKeyBg, this.palette.digitKeyFg);
                    break;
            }
            expressiveKeyView6.setShapeStyle(shapeStyle).setHaptics(isHaptics);
        }
        updateProgrammerUI();
        this.finSubPill.setColors(this.palette.surfaceContainerHigh, this.palette.primary, this.palette.onPrimary, this.palette.onSurfaceVariant).setHaptics(isHaptics);
        if (this.activeMode == MODE_FINANCE) {
            renderFinanceBody();
        }
        if (z) {
            this.mainColumn.setAlpha(0.82f);
            this.mainColumn.animate().alpha(1.0f).setDuration(180L).start();
        }
    }

    /* renamed from: com.expressive.calc.MainActivity$5, reason: invalid class name */
    static /* synthetic */ class AnonymousClass5 {
        static final /* synthetic */ int[] $SwitchMap$com$expressive$calc$ExpressiveKeyView$Role = new int[ExpressiveKeyView.Role.values().length];

        static {
            try {
                $SwitchMap$com$expressive$calc$ExpressiveKeyView$Role[ExpressiveKeyView.Role.CLEAR.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$expressive$calc$ExpressiveKeyView$Role[ExpressiveKeyView.Role.OPERATOR.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$expressive$calc$ExpressiveKeyView$Role[ExpressiveKeyView.Role.EQUALS.ordinal()] = MainActivity.MODE_FINANCE;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$expressive$calc$ExpressiveKeyView$Role[ExpressiveKeyView.Role.SCI.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
        }
    }

    private void copyText(String str, String str2) {
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("Calculator", str));
            toast(str2);
            hapticTick();
        }
    }

    private void pasteFromClipboard() {
        CharSequence text;
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
        if (clipboardManager != null && clipboardManager.hasPrimaryClip() && clipboardManager.getPrimaryClip() != null && clipboardManager.getPrimaryClip().getItemCount() > 0 && (text = clipboardManager.getPrimaryClip().getItemAt(0).getText()) != null) {
            insertToken(text.toString().trim().replace(",", "").replace("-", "−").replace("*", "×").replace("/", "÷"));
            toast("Pasted");
        }
    }

    private void shakeView(final View view) {
        view.animate().translationX(dp(10.0f)).setDuration(50L).withEndAction(new Runnable() { // from class: com.expressive.calc.MainActivity.11
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$shakeView$59(view);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$shakeView$59(final View view) {
        view.animate().translationX(-dp(10.0f)).setDuration(60L).withEndAction(new Runnable() { // from class: com.expressive.calc.MainActivity.47
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$shakeView$58(view);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$shakeView$58(final View view) {
        view.animate().translationX(dp(6.0f)).setDuration(50L).withEndAction(new Runnable() { // from class: com.expressive.calc.MainActivity.12
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.lambda$shakeView$57(view);
            }
        }).start();
    }

    static /* synthetic */ void lambda$shakeView$57(View view) {
        view.animate().translationX(0.0f).setDuration(50L).start();
    }

    private void hideKeyboard() {
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService("input_method");
        View currentFocus = getCurrentFocus();
        if (inputMethodManager != null && currentFocus != null) {
            inputMethodManager.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
        }
    }

    private void hapticTick() {
        if (this.prefs.isHaptics() && this.rootFrame != null) {
            this.rootFrame.performHapticFeedback(4);
        }
    }

    private void toast(String str) {
        Toast.makeText(this, str, 0).show();
    }

    private int dp(float f) {
        return Math.round(f * this.density);
    }

    private LinearLayout.LayoutParams weightedLp(float f, int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, i, f);
        layoutParams.setMargins(i2, 0, i2, 0);
        return layoutParams;
    }

    private GradientDrawable pillBg(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(f);
        return gradientDrawable;
    }

    private GradientDrawable topRoundedBg(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadii(new float[]{f, f, f, f, 0.0f, 0.0f, 0.0f, 0.0f});
        return gradientDrawable;
    }
}
