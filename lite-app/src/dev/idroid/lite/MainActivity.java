package dev.idroid.lite;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Locale;

public final class MainActivity extends Activity {
    private final int bg = Color.rgb(7, 26, 22);
    private final int panel = Color.rgb(17, 43, 35);
    private final int green = Color.rgb(52, 211, 153);
    private final int muted = Color.rgb(166, 190, 180);
    private LinearLayout content;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(24), dp(22), dp(30));
        content.setBackgroundColor(bg);
        scroll.addView(content);
        setContentView(scroll);
        render();
    }

    private void render() {
        text("iDROID LITE", 13, green, true, 2);
        text("Know your phone.\nKnow what can run.", 29, Color.WHITE, true, 10);
        text("A device compatibility companion for iDroid.", 15, muted, false, 22);

        card("DEVICE", new String[][] {
            {"Model", Build.MANUFACTURER + " " + Build.MODEL},
            {"Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"},
            {"Supported ABIs", join(Build.SUPPORTED_ABIS)},
            {"CPU architecture", Build.SUPPORTED_64_BIT_ABIS.length > 0 ? "64-bit Android userspace" : "32-bit Android userspace"}
        });
        ActivityManager am = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long ram = mi.totalMem / (1024L * 1024L);
        StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
        long free = fs.getAvailableBytes() / (1024L * 1024L * 1024L);
        String kernel = readKernel();
        boolean arm64 = contains(Build.SUPPORTED_ABIS, "arm64-v8a");
        boolean memory = ram >= 6144;
        boolean storage = free >= 50;
        boolean kernelOk = kernelMajor(kernel) > 4 || (kernelMajor(kernel) == 4 && kernelMinor(kernel) >= 19);
        boolean vulkan = getPackageManager().hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL);
        card("RUNTIME CHECKS", new String[][] {
            {"RAM", String.format(Locale.US, "%.1f GB", ram / 1024.0) + (memory ? " · meets 6 GB baseline" : " · below 6 GB baseline")},
            {"Free internal storage", free + " GB" + (storage ? " · meets 50 GB baseline" : " · below 50 GB baseline")},
            {"Linux kernel", kernel + (kernelOk ? " · baseline version" : " · verify kernel requirements")},
            {"Vulkan hardware feature", vulkan ? "Reported by Android" : "Not reported by Android"},
            {"64-bit ARM runtime", arm64 ? "Available" : "Not available"}
        });

        boolean basic = arm64 && memory && storage && kernelOk;
        text("LOCAL iDROID STATUS", 12, green, true, 18);
        TextView status = text(basic ? "Needs GPU and device validation" : "Not currently eligible for verified local execution", 20, Color.WHITE, true, 8);
        text("This companion app is designed to install independently of the native iDroid engine. Passing these checks does not guarantee compatibility: GPU support, LSE atomics, kernel features and the exact device model still need validation.", 14, muted, false, 18);
        text("IMPORTANT", 12, green, true, 8);
        text("iDroid Lite does not emulate iOS and does not include the native engine. It reports device capability honestly; remote-host sessions are a separate feature and are not enabled in this build.", 14, muted, false, 18);
        TextView refresh = text("REFRESH DEVICE CHECKS  ↻", 14, green, true, 18);
        refresh.setGravity(Gravity.CENTER);
        refresh.setPadding(0, dp(16), 0, dp(16));
        refresh.setOnClickListener(v -> { content.removeAllViews(); render(); });
        text("iDroid Lite · Compatibility companion", 12, muted, false, 4);
    }

    private void card(String heading, String[][] rows) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(15), dp(16), dp(15));
        box.setBackgroundColor(panel);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.bottomMargin = dp(14);
        content.addView(box, bp);
        TextView h = new TextView(this);
        h.setText(heading);
        h.setTextColor(green);
        h.setTextSize(12);
        h.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        box.addView(h);
        for (String[] row : rows) {
            TextView t = new TextView(this);
            t.setText(row[0] + "\n" + row[1]);
            t.setTextColor(Color.WHITE);
            t.setTextSize(14);
            t.setLineSpacing(dp(2), 1f);
            t.setPadding(0, dp(12), 0, dp(3));
            box.addView(t);
        }
    }

    private TextView text(String value, int size, int color, boolean bold, int bottom) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(bottom);
        content.addView(t, p);
        return t;
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private static String join(String[] values) {
        if (values == null || values.length == 0) return "Unknown";
        StringBuilder b = new StringBuilder();
        for (String v : values) { if (b.length() > 0) b.append(", "); b.append(v); }
        return b.toString();
    }
    private static boolean contains(String[] values, String wanted) {
        if (values == null) return false;
        for (String v : values) if (wanted.equals(v)) return true;
        return false;
    }
    private static String readKernel() {
        try {
            BufferedReader r = new BufferedReader(new FileReader("/proc/version"));
            String s = r.readLine(); r.close();
            if (s == null) return "Unknown";
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("Linux version ([^ ]+)").matcher(s);
            return m.find() ? m.group(1) : "Unknown";
        } catch (Exception e) { return "Unavailable"; }
    }
    private static int kernelMajor(String s) {
        try { return Integer.parseInt(s.split("\\.")[0]); } catch (Exception e) { return 0; }
    }
    private static int kernelMinor(String s) {
        try { return Integer.parseInt(s.split("\\.")[1]); } catch (Exception e) { return 0; }
    }
}
