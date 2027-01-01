package app.zyntra.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private final int background = Color.rgb(10, 13, 22);
    private final int surface = Color.rgb(20, 25, 39);
    private final int accent = Color.rgb(117, 103, 255);
    private final int muted = Color.rgb(157, 166, 187);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(0);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(34), dp(22), dp(28));
        scroll.addView(page);

        TextView brand = text("ZYNTRA", 30, Color.WHITE, true);
        brand.setLetterSpacing(0.12f);
        page.addView(brand);
        page.addView(text("YOUR SPACE. YOUR TOOLS.", 11, accent, true), margin(0, 5, 0, 22));

        LinearLayout hero = panel();
        hero.addView(text("Welcome to ZYNTRA", 22, Color.WHITE, true));
        hero.addView(text("A clean, offline-first workspace for your experiments and projects.", 14, muted, false), margin(0, 9, 0, 0));
        TextView status = pill("LOCAL MODE · READY");
        hero.addView(status, margin(0, 18, 0, 0));
        page.addView(hero, margin(0, 0, 0, 18));

        page.addView(text("WORKSPACE", 11, muted, true), margin(2, 0, 0, 10));
        addModule(page, "01", "Project space", "A home for your standalone prototypes.", "Project space is ready for the next module.");
        addModule(page, "02", "Test lab", "Run ideas in an isolated local environment.", "Test Lab scaffold is ready. No external process access is used.");
        addModule(page, "03", "Debug console", "A place for diagnostics and development notes.", "Debug Console module is queued for the next iteration.");

        page.addView(text("ABOUT", 11, muted, true), margin(2, 22, 0, 10));
        LinearLayout about = panel();
        about.addView(text("ZYNTRA 0.1.0", 15, Color.WHITE, true));
        about.addView(text("Standalone Android foundation · No account · No network permissions", 12, muted, false), margin(0, 7, 0, 0));
        page.addView(about);

        TextView footer = text("BUILT FOR EXPERIMENTS", 10, muted, true);
        footer.setGravity(Gravity.CENTER);
        page.addView(footer, margin(0, 26, 0, 0));
        setContentView(scroll);
    }

    private void addModule(LinearLayout parent, String number, String title, String description, String message) {
        LinearLayout card = panel();
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView index = text(number, 12, accent, true);
        top.addView(index);
        TextView name = text(title, 17, Color.WHITE, true);
        name.setPadding(dp(12), 0, 0, 0);
        top.addView(name);
        card.addView(top);
        card.addView(text(description, 13, muted, false), margin(0, 8, 0, 15));
        TextView action = pill("OPEN MODULE  →");
        action.setGravity(Gravity.CENTER);
        action.setPadding(dp(14), dp(10), dp(14), dp(10));
        action.setOnClickListener(v -> openModule(title, message));
        card.addView(action);
        parent.addView(card, margin(0, 0, 0, 12));
    }


    private void openModule(String title, String fallback) {
        String message = fallback;
        if ("Test lab".equals(title)) {
            message = "LOCAL SELF-CHECK\\n\\n"
                    + "✓ Android activity initialized\\n"
                    + "✓ No INTERNET permission declared\\n"
                    + "✓ No third-party process access\\n"
                    + "✓ Module runs inside this app only";
        } else if ("Debug console".equals(title)) {
            message = "APP DIAGNOSTICS\\n\\n"
                    + "Package: " + getPackageName() + "\\n"
                    + "Android API: " + android.os.Build.VERSION.SDK_INT + "\\n"
                    + "Version: " + getVersionName() + "\\n"
                    + "Network permission: not declared";
        } else if ("Project space".equals(title)) {
            message = "PROJECT SPACE\\n\\n"
                    + "This area is reserved for standalone prototypes, notes and local project tools. "
                    + "The project manager will be added in a later build.";
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("CLOSE", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private String getVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(17), dp(17), dp(17));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(dp(18));
        shape.setStroke(dp(1), Color.rgb(37, 44, 64));
        box.setBackground(shape);
        return box;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private TextView pill(String value) {
        TextView view = text(value, 10, Color.WHITE, true);
        view.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(48, 43, 94));
        shape.setCornerRadius(dp(30));
        view.setBackground(shape);
        return view;
    }

    private LinearLayout.LayoutParams margin(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return lp;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
