package app.zyntra.mobile;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public final class MainActivity extends Activity {
    private static final int BG = Color.rgb(10, 13, 22);
    private static final int SURFACE = Color.rgb(20, 25, 39);
    private static final int ACCENT = Color.rgb(117, 103, 255);
    private static final int MUTED = Color.rgb(157, 166, 187);
    private static final int WHITE = Color.WHITE;

    private ProjectStore projectStore;
    private ProjectStore.Project activeProject;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);

        try {
            projectStore = new ProjectStore(this);
        } catch (RuntimeException error) {
            showFatalStorageError(error);
            return;
        }
        showHome();
    }

    private void showHome() {
        LinearLayout page = makePage("DASHBOARD", "Your space. Your tools.",
                "An offline-first workspace for standalone experiments.", false);

        addHero(page, "ZYNTRA", "A focused workspace for prototypes, development notes and local tools.");

        addSection(page, "WORKSPACE");
        addActionCard(page, "01", "Project space",
                "Create projects, write notes and keep your work on this device.",
                "OPEN PROJECTS  →", this::showProjects);
        addActionCard(page, "02", "Test lab",
                "Run local checks for storage and app configuration.",
                "RUN SELF-CHECK  →", this::showTestLab);
        addActionCard(page, "03", "Debug console",
                "Inspect app version, Android API and local environment.",
                "VIEW DIAGNOSTICS  →", this::showDebugConsole);

        addSection(page, "APP");
        addActionCard(page, "04", "Settings & privacy",
                "Review local storage and privacy information.",
                "OPEN SETTINGS  →", this::showSettings);

        TextView footer = text("ZYNTRA  ·  BUILT FOR EXPERIMENTS", 10, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        page.addView(footer, margin(0, 26, 0, 8));
    }

    private void showProjects() {
        LinearLayout page = makePage("WORKSPACE", "Project space",
                "Your projects are stored privately on this device.", true);

        addButton(page, "＋  NEW PROJECT", this::showCreateProjectDialog, true);
        addSection(page, "SAVED PROJECTS");

        try {
            List<ProjectStore.Project> projects = projectStore.list();
            if (projects.isEmpty()) {
                LinearLayout empty = panel();
                empty.addView(text("No projects yet", 18, WHITE, true));
                empty.addView(text("Create your first project. Its description and notes will stay on this device.",
                        13, MUTED, false), margin(0, 8, 0, 0));
                page.addView(empty, margin(0, 0, 0, 12));
            } else {
                for (ProjectStore.Project project : projects) {
                    addProjectCard(page, project);
                }
            }
        } catch (Exception error) {
            addErrorCard(page, "Could not load projects", error.getMessage());
        }
    }

    private void addProjectCard(LinearLayout page, ProjectStore.Project project) {
        LinearLayout card = panel();
        TextView name = text(project.title, 17, WHITE, true);
        card.addView(name);
        String description = project.description == null || project.description.trim().isEmpty()
                ? "No description" : project.description;
        card.addView(text(description, 13, MUTED, false), margin(0, 7, 0, 0));
        card.addView(text("UPDATED  " + formatDate(project.updatedAt), 10, ACCENT, true),
                margin(0, 13, 0, 0));
        card.setOnClickListener(view -> {
            activeProject = project;
            showProjectEditor();
        });
        card.setClickable(true);
        card.setFocusable(true);
        page.addView(card, margin(0, 0, 0, 12));
    }

    private void showCreateProjectDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(4), dp(6), dp(4), dp(2));

        EditText title = field("Project name", false);
        EditText description = field("Short description (optional)", false);
        form.addView(title, margin(0, 0, 0, 12));
        form.addView(description);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Create project")
                .setView(form)
                .setPositiveButton("CREATE", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String name = title.getText().toString().trim();
                    if (name.isEmpty()) {
                        title.setError("Enter a project name");
                        return;
                    }
                    try {
                        activeProject = projectStore.create(name,
                                description.getText().toString().trim());
                        dialog.dismiss();
                        showProjectEditor();
                    } catch (Exception error) {
                        showError("Project creation failed", error);
                    }
                }));
        dialog.show();
    }

    private void showProjectEditor() {
        if (activeProject == null) {
            showProjects();
            return;
        }

        LinearLayout page = makePage("PROJECT EDITOR", activeProject.title,
                "Edit project details and keep working notes.", true);
        addLabel(page, "PROJECT NAME");
        EditText title = field("Project name", false);
        title.setText(activeProject.title);
        page.addView(title, margin(0, 6, 0, 16));

        addLabel(page, "DESCRIPTION");
        EditText description = field("What is this project about?", true);
        description.setText(activeProject.description);
        page.addView(description, margin(0, 6, 0, 16));

        addLabel(page, "NOTES");
        EditText notes = field("Write ideas, tasks or technical notes...", true);
        notes.setMinLines(8);
        notes.setGravity(Gravity.TOP | Gravity.START);
        notes.setText(activeProject.notes);
        page.addView(notes, margin(0, 6, 0, 18));

        addButton(page, "SAVE PROJECT", () -> {
            String name = title.getText().toString().trim();
            if (name.isEmpty()) {
                title.setError("Project name is required");
                return;
            }
            activeProject.title = name;
            activeProject.description = description.getText().toString().trim();
            activeProject.notes = notes.getText().toString();
            try {
                projectStore.save(activeProject);
                Toast.makeText(this, "Project saved locally", Toast.LENGTH_SHORT).show();
                showProjects();
            } catch (Exception error) {
                showError("Could not save project", error);
            }
        }, true);

        addButton(page, "DELETE PROJECT", this::confirmDeleteProject, false);
        addInfoText(page, "Saved in app-private storage. No account or cloud sync is used.");
    }

    private void confirmDeleteProject() {
        if (activeProject == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Delete project?")
                .setMessage("This permanently removes this project and its notes from this device.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("DELETE", (dialog, which) -> {
                    try {
                        projectStore.delete(activeProject.id);
                        activeProject = null;
                        showProjects();
                    } catch (Exception error) {
                        showError("Could not delete project", error);
                    }
                })
                .show();
    }

    private void showTestLab() {
        LinearLayout page = makePage("TOOLS", "Test lab",
                "Checks are performed locally inside ZYNTRA.", true);

        boolean storageOk = runStorageSelfTest();
        boolean databaseOk = false;
        String databaseDetail;
        try {
            projectStore.list();
            databaseOk = true;
            databaseDetail = "Project database can be read";
        } catch (Exception error) {
            databaseDetail = "Project database error: " + error.getMessage();
        }

        boolean noInternet = !declaresInternetPermission();
        addCheckCard(page, "App storage", storageOk,
                storageOk ? "Private app storage can write and read data" : "Storage read/write test failed");
        addCheckCard(page, "Project database", databaseOk, databaseDetail);
        addCheckCard(page, "Network permission", noInternet,
                noInternet ? "INTERNET permission is not declared" : "INTERNET permission is declared");
        addCheckCard(page, "Runtime isolation", true,
                "This module only inspects this app's own files and configuration");

        addInfoText(page, "These checks do not access other apps or external processes.");
        addButton(page, "RUN AGAIN", this::showTestLab, true);
    }

    private boolean runStorageSelfTest() {
        File testFile = new File(getCacheDir(), "zyntra-storage-check.tmp");
        byte[] expected = "ZYNTRA-LOCAL-CHECK".getBytes(StandardCharsets.UTF_8);
        try {
            try (FileOutputStream output = new FileOutputStream(testFile)) {
                output.write(expected);
                output.getFD().sync();
            }
            byte[] actual = new byte[expected.length];
            try (FileInputStream input = new FileInputStream(testFile)) {
                int count = input.read(actual);
                if (count != expected.length) return false;
            }
            return java.util.Arrays.equals(expected, actual);
        } catch (Exception ignored) {
            return false;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            testFile.delete();
        }
    }

    private void showDebugConsole() {
        LinearLayout page = makePage("TOOLS", "Debug console",
                "Read-only diagnostics for this installation.", true);

        int projectCount = 0;
        try {
            projectCount = projectStore.list().size();
        } catch (Exception ignored) { }

        String diagnostics = "PACKAGE\n" + getPackageName()
                + "\n\nANDROID API\n" + Build.VERSION.SDK_INT
                + "\n\nANDROID VERSION\n" + Build.VERSION.RELEASE
                + "\n\nAPP VERSION\n" + getVersionName()
                + "\n\nLOCAL PROJECTS\n" + projectCount
                + "\n\nAPP DATA DIRECTORY\n" + getFilesDir().getAbsolutePath()
                + "\n\nINTERNET PERMISSION\n" + (declaresInternetPermission() ? "Declared" : "Not declared");
        LinearLayout card = panel();
        TextView output = text(diagnostics, 13, WHITE, false);
        output.setTypeface(Typeface.MONOSPACE);
        card.addView(output);
        page.addView(card);
        addInfoText(page, "Diagnostics are displayed on-device and are not uploaded.");
    }

    private void showSettings() {
        LinearLayout page = makePage("APP", "Settings & privacy",
                "ZYNTRA currently works offline and stores data locally.", true);

        addActionCard(page, "01", "Local data",
                "Projects and notes are saved inside the app's private storage.",
                "VIEW STORAGE INFO  →", this::showDebugConsole);
        addActionCard(page, "02", "Self-check",
                "Verify local storage and application configuration.",
                "OPEN TEST LAB  →", this::showTestLab);

        LinearLayout privacy = panel();
        privacy.addView(text("PRIVACY STATUS", 14, WHITE, true));
        privacy.addView(text("No account · No network permission · No cloud sync · No external storage permission",
                13, MUTED, false), margin(0, 8, 0, 0));
        page.addView(privacy, margin(0, 0, 0, 12));
        addInfoText(page, "Future network features will require a separate, explicit implementation and permission review.");
    }

    private LinearLayout makePage(String label, String title, String subtitle, boolean back) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(28), dp(22), dp(28));
        scroll.addView(page);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("ZYNTRA", 22, WHITE, true);
        brand.setLetterSpacing(0.12f);
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        if (back) {
            TextView backButton = pill("← BACK");
            backButton.setOnClickListener(view -> {
                if (activeProject != null && "PROJECT EDITOR".equals(label)) {
                    activeProject = null;
                    showProjects();
                } else {
                    showHome();
                }
            });
            top.addView(backButton);
        } else {
            TextView status = pill("LOCAL MODE");
            top.addView(status);
        }
        page.addView(top);
        page.addView(text(label, 10, ACCENT, true), margin(0, 25, 0, 7));
        page.addView(text(title, 27, WHITE, true));
        page.addView(text(subtitle, 13, MUTED, false), margin(0, 7, 0, 22));

        setContentView(scroll);
        return page;
    }

    private void addHero(LinearLayout page, String title, String description) {
        LinearLayout hero = panel();
        hero.addView(text(title, 28, WHITE, true));
        hero.addView(text(description, 14, MUTED, false), margin(0, 9, 0, 0));
        hero.addView(pill("OFFLINE-FIRST  ·  READY"), margin(0, 18, 0, 0));
        page.addView(hero, margin(0, 0, 0, 20));
    }

    private void addSection(LinearLayout page, String title) {
        page.addView(text(title, 10, MUTED, true), margin(2, 5, 0, 10));
    }

    private void addActionCard(LinearLayout page, String number, String title,
                               String description, String action, Runnable callback) {
        LinearLayout card = panel();
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView index = text(number, 12, ACCENT, true);
        row.addView(index);
        TextView name = text(title, 17, WHITE, true);
        name.setPadding(dp(12), 0, 0, 0);
        row.addView(name);
        card.addView(row);
        card.addView(text(description, 13, MUTED, false), margin(0, 8, 0, 14));
        TextView button = pill(action);
        button.setGravity(Gravity.CENTER);
        card.addView(button);
        button.setOnClickListener(view -> callback.run());
        page.addView(card, margin(0, 0, 0, 12));
    }

    private void addCheckCard(LinearLayout page, String title, boolean passed, String description) {
        LinearLayout card = panel();
        TextView result = text((passed ? "PASS  ·  " : "FAIL  ·  ") + title,
                14, passed ? Color.rgb(107, 220, 165) : Color.rgb(255, 113, 125), true);
        card.addView(result);
        card.addView(text(description, 12, MUTED, false), margin(0, 6, 0, 0));
        page.addView(card, margin(0, 0, 0, 10));
    }

    private void addLabel(LinearLayout page, String value) {
        page.addView(text(value, 10, MUTED, true));
    }

    private void addInfoText(LinearLayout page, String value) {
        page.addView(text(value, 12, MUTED, false), margin(2, 14, 2, 8));
    }

    private void addErrorCard(LinearLayout page, String title, String detail) {
        LinearLayout card = panel();
        card.addView(text(title, 15, Color.rgb(255, 113, 125), true));
        card.addView(text(detail == null ? "Unknown error" : detail, 12, MUTED, false),
                margin(0, 7, 0, 0));
        page.addView(card);
    }

    private void addButton(LinearLayout page, String label, Runnable action, boolean primary) {
        TextView button = text(label, 12, WHITE, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(15), dp(14), dp(15), dp(14));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(primary ? Color.rgb(68, 59, 145) : SURFACE);
        shape.setCornerRadius(dp(14));
        shape.setStroke(dp(1), primary ? ACCENT : Color.rgb(52, 59, 80));
        button.setBackground(shape);
        button.setOnClickListener(view -> action.run());
        page.addView(button, margin(0, 0, 0, 12));
    }

    private EditText field(String hint, boolean multiline) {
        EditText input = new EditText(this);
        input.setSingleLine(!multiline);
        input.setTextSize(14);
        input.setTextColor(WHITE);
        input.setHintTextColor(MUTED);
        input.setHint(hint);
        input.setPadding(dp(13), dp(12), dp(13), dp(12));
        input.setBackground(fieldBackground());
        if (multiline) {
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        return input;
    }

    private GradientDrawable fieldBackground() {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(16, 20, 32));
        shape.setCornerRadius(dp(12));
        shape.setStroke(dp(1), Color.rgb(53, 61, 84));
        return shape;
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(17), dp(17), dp(17));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(SURFACE);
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
        TextView view = text(value, 10, WHITE, true);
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

    private boolean declaresInternetPermission() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(
                    getPackageName(), PackageManager.GET_PERMISSIONS);
            if (info.requestedPermissions == null) return false;
            for (String permission : info.requestedPermissions) {
                if (Manifest.permission.INTERNET.equals(permission)) return true;
            }
        } catch (Exception ignored) { }
        return false;
    }

    private String getVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    private String formatDate(long timestamp) {
        if (timestamp <= 0) return "Just now";
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(new Date(timestamp));
    }

    private void showError(String title, Exception error) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(error.getMessage() == null ? error.toString() : error.getMessage())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showFatalStorageError(RuntimeException error) {
        new AlertDialog.Builder(this)
                .setTitle("Storage initialization failed")
                .setMessage(error.getMessage())
                .setPositiveButton("CLOSE", (dialog, which) -> finish())
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
