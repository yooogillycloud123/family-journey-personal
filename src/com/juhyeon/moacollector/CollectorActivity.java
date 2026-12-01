package com.juhyeon.moacollector;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;

public class CollectorActivity extends Activity {

    private TextView status;
    private TextView detail;
    private Button action;
    private boolean running;
    private boolean autoStarted;
    private long lastUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(20), dp(24), dp(20), dp(32));
        scroll.addView(col, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("모아 자료 수집기");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);

        status = new TextView(this);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        status.setPadding(0, dp(12), 0, dp(16));
        col.addView(status);

        action = new Button(this);
        action.setAllCaps(false);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        col.addView(action, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(60)));
        action.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onAction();
            }
        });

        detail = new TextView(this);
        detail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        detail.setPadding(0, dp(18), 0, 0);
        detail.setTextIsSelectable(true);
        col.addView(detail);

        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private boolean hasAccess() {
        if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
        return checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE") == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == PackageManager.PERMISSION_GRANTED;
    }

    private void refresh() {
        if (running) return;
        if (!hasAccess()) {
            status.setText("폴더 안까지 전부 뒤지려면 '모든 파일 접근' 허용이 한 번 필요합니다.\n\n아래 버튼을 눌러 허용을 켠 뒤 뒤로 돌아오면 바로 시작합니다.");
            action.setText("파일 접근 허용하러 가기");
            action.setEnabled(true);
            return;
        }
        if (!autoStarted) {
            autoStarted = true;
            startCollect();
            return;
        }
        action.setText("다시 모으기");
        action.setEnabled(true);
    }

    private void onAction() {
        if (running) return;
        if (!hasAccess()) {
            openAccessSettings();
            return;
        }
        startCollect();
    }

    private void openAccessSettings() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION",
                        Uri.parse("package:" + getPackageName())));
                return;
            } catch (Exception ignored) {
                // fall through to the general list
            }
            try {
                startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
            } catch (Exception e) {
                status.setText("설정 화면을 열지 못했습니다: " + e);
            }
        } else {
            requestPermissions(new String[]{
                    "android.permission.READ_EXTERNAL_STORAGE",
                    "android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        refresh();
    }

    private void postStatus(final String message, boolean force) {
        long now = System.currentTimeMillis();
        if (!force && now - lastUpdate < 200) return;
        lastUpdate = now;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                status.setText(message);
            }
        });
    }

    private void startCollect() {
        running = true;
        action.setEnabled(false);
        action.setText("모으는 중…");
        status.setText("폰 저장공간을 폴더 안까지 뒤지는 중입니다…");
        detail.setText("");
        final File root = Environment.getExternalStorageDirectory();
        final File outDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        new Thread(new Runnable() {
            @Override
            public void run() {
                Collector.Result result = null;
                String error = null;
                try {
                    result = Collector.run(root, outDir, new Collector.Progress() {
                        @Override
                        public void update(String message) {
                            postStatus(message, false);
                        }
                    });
                } catch (Throwable t) {
                    error = t.toString();
                }
                if (result != null && !result.outputs.isEmpty()) {
                    String[] paths = new String[result.outputs.size()];
                    for (int i = 0; i < paths.length; i++) paths[i] = result.outputs.get(i).getAbsolutePath();
                    try {
                        MediaScannerConnection.scanFile(CollectorActivity.this, paths, null, null);
                    } catch (Throwable ignored) {
                        // the zip is still in Download even if the media index is not refreshed
                    }
                }
                final Collector.Result r = result;
                final String err = error;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showResult(r, err);
                    }
                });
            }
        }).start();
    }

    private void showResult(Collector.Result r, String err) {
        running = false;
        action.setEnabled(true);
        action.setText("다시 모으기");
        if (r == null) {
            status.setText("멈췄습니다: " + err + "\n\n이 화면을 캡처해서 Claude에 보내 주세요.");
            return;
        }
        status.setText(Collector.summary(r));
        detail.setText(Collector.details(r));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
