
package com.rk.root;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.widget.*;
import android.content.*;
import android.content.pm.*;
import java.io.File;
import java.util.*;

public class MainActivity extends Activity {

    LinearLayout layout;
    LinearLayout appListLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 30, 24, 24);
        layout.setBackgroundColor(Color.rgb(18, 18, 30));

        scroll.addView(layout);
        setContentView(scroll);

        addText("RK ROOT APP", 30, Color.WHITE);
        addText("Root Permission Dashboard", 16, Color.LTGRAY);

        addText("ROOT STATUS", 20, Color.WHITE);

        boolean suFound =
            new File("/system/xbin/su").exists()
            || new File("/system/bin/su").exists()
            || new File("/debug_ramdisk/su").exists();

        addText(
            suFound ? "SU FILE DETECTED" : "SU FILE NOT FOUND",
            18,
            suFound ? Color.GREEN : Color.RED
        );

        addText(
            "Note: SU file detection does not confirm root access.",
            13,
            Color.LTGRAY
        );

        addText("MAGISK", 20, Color.WHITE);
        addButton("Open Magisk", this::openMagisk);

        addText("INSTALLED APPS", 22, Color.WHITE);

        addButton("Refresh App List", this::showApps);

        appListLayout = new LinearLayout(this);
        appListLayout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(appListLayout);

        showApps();
    }

    void addText(String text, int size, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setPadding(0, 14, 0, 14);
        layout.addView(view);
    }

    void addButton(String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        layout.addView(button);
        button.setOnClickListener(v -> action.run());
    }

    void openMagisk() {
        Intent intent = getPackageManager()
            .getLaunchIntentForPackage("com.topjohnwu.magisk");

        if (intent != null) {
            startActivity(intent);
        } else {
            Toast.makeText(
                this,
                "Magisk app not found",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    void showApps() {
        appListLayout.removeAllViews();

        PackageManager pm = getPackageManager();

        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> apps =
            pm.queryIntentActivities(query, 0);

        Collections.sort(apps, (a, b) ->
            String.CASE_INSENSITIVE_ORDER.compare(
                a.loadLabel(pm).toString(),
                b.loadLabel(pm).toString()
            )
        );

        for (ResolveInfo info : apps) {
            String appName = info.loadLabel(pm).toString();

            Button button = new Button(this);
            button.setText(appName);
            appListLayout.addView(button);

            button.setOnClickListener(v -> {
                String packageName =
                    info.activityInfo.packageName;

                Intent launch =
                    pm.getLaunchIntentForPackage(packageName);

                if (launch != null) {
                    startActivity(launch);
                }
            });
        }
    }
                }
