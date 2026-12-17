package com.xlauncher;

import android.app.Activity;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;
import android.net.Uri;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(7, 7, 12);
    private final int PURPLE = Color.rgb(40, 3, 83);
    private final int MAGENTA = Color.rgb(139, 0, 139);

    private FrameLayout root;
    private boolean stereo = false;
    private boolean onHome = false;
    private ObjectAnimator pulse;

    // Layout sizes are written in dp so they scale with screen density.
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }

    @Override
    public void onBackPressed() {
        if (onHome) {
            super.onBackPressed();
        } else {
            showHome();
        }
    }

    private void showPage(LinearLayout box) {
        onHome = false;
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);
        scroll.addView(box);
        setContentView(scroll);
        animatePage(box);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        immersive();
        showIntro();
    }

    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    private void animatePage(View view) {
        view.setAlpha(0f);
        view.setTranslationY(18f);

        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(420)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private void pulseAccent(View view) {
        if (pulse != null) pulse.cancel();
        pulse = ObjectAnimator.ofPropertyValuesHolder(
            view,
            PropertyValuesHolder.ofFloat(View.ALPHA, 0.82f, 1f)
        );

        pulse.setDuration(1800);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return t;
    }

    private void showIntro() {
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        VideoView video = new VideoView(this);

        try {
            java.io.InputStream in =
                getAssets().open("xlauncher_intro.mp4");

            java.io.File out =
                new java.io.File(getCacheDir(), "intro.mp4");

            java.io.FileOutputStream fos =
                new java.io.FileOutputStream(out);

            byte[] buf = new byte[8192];
            int n;

            while ((n = in.read(buf)) > 0) {
                fos.write(buf, 0, n);
            }

            fos.close();
            in.close();

            video.setVideoPath(out.getAbsolutePath());

        } catch (Exception e) {
            showHome();
            return;
        }

        root.addView(video, new FrameLayout.LayoutParams(-1, -1));

        TextView skip = text(
            "X L A U N C H E R     •     TAP TO SKIP",
            12,
            Color.WHITE,
            true
        );

        skip.setGravity(Gravity.CENTER);
        skip.setPadding(dp(20), 0, dp(20), 0);
        skip.setBackground(shape(0x99000000, 40));

        FrameLayout.LayoutParams sp =
            new FrameLayout.LayoutParams(
                -2,
                dp(48),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
            );

        sp.bottomMargin = dp(28);
        root.addView(skip, sp);

        skip.setAlpha(0f);

        skip.animate()
            .alpha(1f)
            .setStartDelay(350)
            .setDuration(650)
            .start();

        skip.setOnClickListener(v -> showHome());

        video.setOnCompletionListener(mp -> showHome());

        video.setOnErrorListener((mp, what, extra) -> {
            showHome();
            return true;
        });

        setContentView(root);

        video.setOnPreparedListener(mp -> {
            mp.setLooping(false);
            video.start();
        });
    }

    private void showHome() {
        onHome = true;
        root = new FrameLayout(this);

        root.setBackground(
            new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{BG, PURPLE, 0xFF10091B}
            )
        );

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(34), dp(22), dp(34), dp(22));

        root.addView(page, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = text("X", 32, Color.WHITE, true);
        logo.setTextColor(MAGENTA);

        top.addView(logo, new LinearLayout.LayoutParams(dp(42), dp(52)));

        TextView brand = text("XLAUNCHER", 19, Color.WHITE, true);
        top.addView(brand);

        View spacer = new View(this);
        top.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));

        TextView status = text(
            "VR MODE  •  READY",
            11,
            0xFFCEB9E8,
            true
        );

        top.addView(status);
        page.addView(top);

        TextView greeting = text(
            "Good to see you.",
            27,
            Color.WHITE,
            true
        );

        LinearLayout.LayoutParams gp =
            new LinearLayout.LayoutParams(-1, -2);

        gp.topMargin = dp(8);
        page.addView(greeting, gp);

        TextView subtitle = text(
            "Your space. Your games. Your world.",
            13,
            0xFFB8A9C9,
            false
        );

        page.addView(subtitle);

        TextView section = text(
            "YOUR LIBRARY",
            11,
            0xFFCEB9E8,
            true
        );

        LinearLayout.LayoutParams secp =
            new LinearLayout.LayoutParams(-1, -2);

        secp.topMargin = dp(8);
        page.addView(section, secp);

        LinearLayout cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.HORIZONTAL);

        page.addView(
            cards,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        addCard(
            cards,
            "DISCOVER",
            "Explore apps and experiences",
            "✦",
            PURPLE,
            () -> toast("Discover is coming soon.")
        );

        addCard(
            cards,
            "GAMES",
            "Your VR and Android games",
            "◈",
            0xFF35104F,
            () -> showApps()
        );

        addCard(
            cards,
            "APPS",
            "Open installed applications",
            "▦",
            0xFF4A0751,
            () -> showApps()
        );

        addCard(
            cards,
            "SETTINGS",
            "Personalise your launcher",
            "⚙",
            0xFF25123D,
            () -> showSettings()
        );

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        TextView hint = text(
            "XLAUNCHER 0.1  |  BUILT FOR BIG SCREENS",
            10,
            0xFF9F8BAF,
            true
        );

        bottom.addView(
            hint,
            new LinearLayout.LayoutParams(0, dp(34), 1)
        );

        TextView exit = text("EXIT", 11, Color.WHITE, true);
        exit.setGravity(Gravity.CENTER);
        exit.setPadding(dp(18), 0, dp(18), 0);
        exit.setBackground(shape(0x663A2050, 30));

        bottom.addView(exit, new LinearLayout.LayoutParams(-2, dp(34)));
        exit.setOnClickListener(v -> finish());

        page.addView(bottom);

        setContentView(root);
        animatePage(page);
        pulseAccent(logo);
    }

    private void addCard(
        LinearLayout row,
        String title,
        String desc,
        String icon,
        int color,
        Runnable action
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(12), dp(14), dp(12));
        card.setBackground(shape(color, 22));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -1, 1);

        p.setMargins(0, dp(8), dp(14), dp(8));
        row.addView(card, p);

        TextView symbol = text(icon, 34, Color.WHITE, true);

        card.addView(
            symbol,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        TextView name = text(title, 15, Color.WHITE, true);
        card.addView(name);

        TextView detail = text(desc, 11, 0xFFD4C6E4, false);
        card.addView(detail);

        card.setFocusable(true);
        card.setClickable(true);

        card.setOnClickListener(v -> action.run());

        card.setForeground(
            getDrawable(android.R.drawable.list_selector_background)
        );
    }

    private void showApps() {
        LinearLayout box = simplePage("APPLICATIONS");

        TextView info = text(
            "Installed apps will appear here.",
            18,
            Color.WHITE,
            true
        );

        box.addView(info);

        Button scan = button("SCAN INSTALLED APPS");
        box.addView(scan);

        scan.setOnClickListener(v -> listApps(box));

        Button back = button("BACK");
        box.addView(back);

        back.setOnClickListener(v -> showHome());

        showPage(box);
    }

    private void listApps(LinearLayout box) {
        box.removeAllViews();

        box.addView(
            text("INSTALLED APPLICATIONS", 22, Color.WHITE, true)
        );

        PackageManager pm = getPackageManager();

        Intent query = new Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER);
        java.util.List<android.content.pm.ResolveInfo> apps =
            pm.queryIntentActivities(query, 0);
        java.util.Collections.sort(
            apps,
            new android.content.pm.ResolveInfo.DisplayNameComparator(pm)
        );

        for (android.content.pm.ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;

            if (getPackageName().equals(packageName)) {
                continue;
            }

            TextView item = text(
                "  " + app.loadLabel(pm),
                15,
                Color.WHITE,
                false
            );

            item.setPadding(dp(12), dp(12), dp(12), dp(12));
            item.setFocusable(true);
            item.setBackgroundResource(android.R.drawable.list_selector_background);

            item.setOnClickListener(v -> {
                Intent launch =
                    pm.getLaunchIntentForPackage(packageName);

                if (launch != null) {
                    startActivity(launch);
                }
            });

            box.addView(item);

            item.setAlpha(0f);

            item.animate()
                .alpha(1f)
                .setStartDelay(
                    Math.min(box.getChildCount() * 35, 420)
                )
                .setDuration(240)
                .start();
        }

        Button back = button("BACK");
        box.addView(back);

        back.setOnClickListener(v -> showHome());
    }

    private void showSettings() {
        LinearLayout box = simplePage("SETTINGS");

        TextView note = text(
            "Accent palette",
            16,
            Color.WHITE,
            true
        );

        box.addView(note);

        TextView swatches = text(
            "■  Black     ■  #280353     ■  #8B008B",
            14,
            0xFFE7D8F7,
            true
        );

        box.addView(swatches);

        Button mode = button(
            stereo
                ? "STEREO PREVIEW: ON"
                : "STEREO PREVIEW: OFF"
        );

        box.addView(mode);

        mode.setOnClickListener(v -> {
            stereo = !stereo;

            mode.setText(
                stereo
                    ? "STEREO PREVIEW: ON"
                    : "STEREO PREVIEW: OFF"
            );

            toast(
                "Stereo preview is a visual layout option; " +
                "head tracking requires a VR SDK."
            );
        });

        Button back = button("BACK");
        box.addView(back);

        back.setOnClickListener(v -> showHome());

        showPage(box);
    }

    private LinearLayout simplePage(String title) {
        LinearLayout l = new LinearLayout(this);

        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(32), dp(28), dp(32), dp(24));
        l.setBackgroundColor(BG);

        l.addView(
            text(
                "XLAUNCHER  /  " + title,
                22,
                Color.WHITE,
                true
            )
        );

        return l;
    }

    private Button button(String label) {
        Button b = new Button(this);

        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            ColorStateList.valueOf(PURPLE)
        );

        return b;
    }

    private void toast(String s) {
        Toast.makeText(
            this,
            s,
            Toast.LENGTH_SHORT
        ).show();
    }
}
