package com.sopyun.cyberweatherrock;

import android.Manifest;
import android.app.AlarmManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends android.app.Activity {
    private static final int BG = Color.rgb(15, 22, 36);
    private static final int CARD = Color.rgb(24, 33, 49);
    private static final int CARD_ALT = Color.rgb(31, 43, 63);
    private static final int MINT = Color.rgb(159, 232, 216);
    private static final int AQUA = Color.rgb(84, 214, 217);
    private static final int WHITE = Color.rgb(244, 246, 248);
    private static final int MUTED = Color.rgb(171, 184, 199);

    private LinearLayout pageRoot;
    private TextView libraryTab;
    private TextView automationTab;
    private TextView shineeTab;

    private CheckBox enabledBox;
    private EditText hourInput;
    private EditText minuteInput;
    private EditText latInput;
    private EditText lonInput;
    private EditText tzInput;
    private TextView statusView;
    private TextView lastView;
    private String currentMessage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        requestNotificationPermissionIfNeeded();
        handleIntent(getIntent());
        showLibraryPage();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        pageRoot = new LinearLayout(this);
        pageRoot.setOrientation(LinearLayout.VERTICAL);
        pageRoot.setPadding(dp(20), dp(22), dp(20), dp(22));
        scroll.addView(pageRoot);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(12), dp(8), dp(12), dp(10));
        nav.setBackgroundColor(Color.rgb(12, 17, 28));

        libraryTab = navText("Home");
        automationTab = navText("Automation");
        shineeTab = navText("SHINee");

        libraryTab.setOnClickListener(v -> showLibraryPage());
        automationTab.setOnClickListener(v -> showAutomationPage());
        shineeTab.setOnClickListener(v -> showShineePage());

        nav.addView(libraryTab, navLp());
        nav.addView(automationTab, navLp());
        nav.addView(shineeTab, navLp());
        root.addView(nav, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (Build.VERSION.SDK_INT >= 20) {
            final int navLeft = dp(12);
            final int navTop = dp(8);
            final int navRight = dp(12);
            final int navBottom = dp(10);
            final int pageLeft = dp(20);
            final int pageTop = dp(22);
            final int pageRight = dp(20);
            final int pageBottom = dp(22);
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int bottomInset = insets.getSystemWindowInsetBottom();
                int topInset = insets.getSystemWindowInsetTop();
                nav.setPadding(navLeft, navTop, navRight, navBottom + bottomInset);
                nav.setMinimumHeight(dp(64) + bottomInset);
                pageRoot.setPadding(pageLeft, pageTop + Math.min(topInset, dp(12)), pageRight, pageBottom);
                return insets;
            });
        }

        setContentView(root);
    }

    private void showLibraryPage() {
        setActiveTab(libraryTab);
        resetDynamicRefs();
        pageRoot.removeAllViews();

        TextView eyebrow = labelSmall("Android Shortcut");
        pageRoot.addView(eyebrow, matchWrap());

        TextView title = title("Cyber Weather Rock 🪨");
        pageRoot.addView(title, matchWrap());

        TextView desc = paragraph("SHINee weather automation for Android. 매일 오전 날씨를 확인하고 조건에 맞는 문구를 알림으로 띄웁니다.");
        pageRoot.addView(desc, matchWrap());

        ImageView banner = image(R.drawable.banner_header_16x9);
        pageRoot.addView(banner, imageLp(160));

        LinearLayout shortcutCard = card(CARD_ALT);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = image(R.drawable.app_icon_launcher);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(72), dp(72));
        iconLp.setMargins(0, 0, dp(16), 0);
        row.addView(icon, iconLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView cardTitle = text("Cyber Weather Rock", 20, WHITE, true);
        TextView cardSub = text(statusLine(), 14, MUTED, false);
        textCol.addView(cardTitle, matchWrap());
        textCol.addView(cardSub, matchWrap());
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        shortcutCard.addView(row, matchWrap());
        pageRoot.addView(shortcutCard, matchWrapWithBottom(16));

        Button primary = primaryButton(AppPrefs.isEnabled(this) ? "Automation Enabled" : "Get Shortcut / Enable Automation");
        primary.setOnClickListener(v -> enableAutomationWithCurrentSettings());
        pageRoot.addView(primary, matchWrapWithBottom(10));

        Button disable = secondaryButton("Disable Automation");
        disable.setOnClickListener(v -> disableAutomation());
        pageRoot.addView(disable, matchWrapWithBottom(18));

        lastView = text("", 16, WHITE, false);
        lastView.setPadding(dp(2), dp(8), dp(2), dp(8));
        pageRoot.addView(sectionTitle("Last Message"), matchWrap());
        pageRoot.addView(lastView, matchWrapWithBottom(8));
        loadLastMessage();

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button copy = secondaryButton("Copy");
        copy.setOnClickListener(v -> copyLastMessage());
        Button share = secondaryButton("Share");
        share.setOnClickListener(v -> shareLastMessage());
        actions.addView(copy, twoColLp(true));
        actions.addView(share, twoColLp(false));
        pageRoot.addView(actions, matchWrap());
    }

    private void showAutomationPage() {
        setActiveTab(automationTab);
        resetDynamicRefs();
        pageRoot.removeAllViews();

        pageRoot.addView(labelSmall("Automation"), matchWrap());
        pageRoot.addView(title("Automation"), matchWrap());
        pageRoot.addView(paragraph("iOS 단축어의 자동화 탭처럼, Android에서는 이 앱이 직접 매일 실행을 예약합니다."), matchWrapWithBottom(12));

        LinearLayout statusCard = card(CARD_ALT);
        statusView = text("", 15, WHITE, false);
        statusView.setLineSpacing(dp(2), 1.0f);
        statusCard.addView(statusView, matchWrap());
        pageRoot.addView(statusCard, matchWrapWithBottom(16));

        LinearLayout settingsCard = card(CARD);
        enabledBox = new CheckBox(this);
        enabledBox.setText("매일 자동 알림 사용");
        enabledBox.setTextColor(WHITE);
        enabledBox.setButtonTintList(Build.VERSION.SDK_INT >= 21 ? android.content.res.ColorStateList.valueOf(AQUA) : null);
        settingsCard.addView(enabledBox, matchWrapWithBottom(10));

        hourInput = input("8");
        minuteInput = input("0");
        latInput = input("37.5665");
        lonInput = input("126.9780");
        tzInput = input("Asia/Seoul");

        settingsCard.addView(inputLabel("Hour"), matchWrap());
        settingsCard.addView(hourInput, matchWrapWithBottom(8));
        settingsCard.addView(inputLabel("Minute"), matchWrap());
        settingsCard.addView(minuteInput, matchWrapWithBottom(8));
        settingsCard.addView(inputLabel("Latitude"), matchWrap());
        settingsCard.addView(latInput, matchWrapWithBottom(8));
        settingsCard.addView(inputLabel("Longitude"), matchWrap());
        settingsCard.addView(lonInput, matchWrapWithBottom(8));
        settingsCard.addView(inputLabel("Timezone"), matchWrap());
        settingsCard.addView(tzInput, matchWrapWithBottom(0));
        pageRoot.addView(settingsCard, matchWrapWithBottom(16));

        Button save = primaryButton("Save & Enable Automation");
        save.setOnClickListener(v -> saveAndApply(true));
        pageRoot.addView(save, matchWrapWithBottom(10));

        Button disable = secondaryButton("Disable Automation");
        disable.setOnClickListener(v -> disableAutomation());
        pageRoot.addView(disable, matchWrapWithBottom(10));

        Button test = secondaryButton("Run Test Now");
        test.setOnClickListener(v -> runTestNow());
        pageRoot.addView(test, matchWrapWithBottom(10));

        Button exact = secondaryButton("Open Exact Alarm Permission");
        exact.setOnClickListener(v -> openExactAlarmSettings());
        pageRoot.addView(exact, matchWrapWithBottom(10));

        loadPrefsToUi();
        refreshStatus();
    }

    private void showShineePage() {
        setActiveTab(shineeTab);
        resetDynamicRefs();
        pageRoot.removeAllViews();

        pageRoot.addView(labelSmall("For Android fans"), matchWrap());
        pageRoot.addView(title("SHINee Android Port"), matchWrap());

        ImageView gem = image(R.drawable.tab_shinee_about_icon);
        pageRoot.addView(gem, imageLp(180));

        LinearLayout info = card(CARD_ALT);
        info.addView(paragraph("iOS 전용으로 배포된 Cyber Weather Rock 자동화 경험을 Android에서도 비슷하게 사용할 수 있도록 만든 팬메이드 버전입니다."), matchWrapWithBottom(10));
        info.addView(paragraph("앱은 매일 설정한 시간에 날씨를 확인하고, 조건에 맞는 문구를 알림으로 띄웁니다. 알림에서 문구를 확인한 뒤 복사하거나 공유할 수 있습니다."), matchWrapWithBottom(10));
        info.addView(paragraph("공식 앱이나 공식 아트가 아닌, 팬 커뮤니티용 개인 자동화 도우미입니다."), matchWrap());
        pageRoot.addView(info, matchWrapWithBottom(16));

        Button goAutomation = primaryButton("Go to Automation");
        goAutomation.setOnClickListener(v -> showAutomationPage());
        pageRoot.addView(goAutomation, matchWrap());
    }

    private void loadPrefsToUi() {
        if (enabledBox != null) enabledBox.setChecked(AppPrefs.isEnabled(this));
        if (hourInput != null) hourInput.setText(String.valueOf(AppPrefs.hour(this)));
        if (minuteInput != null) minuteInput.setText(String.valueOf(AppPrefs.minute(this)));
        if (latInput != null) latInput.setText(String.valueOf(AppPrefs.latitude(this)));
        if (lonInput != null) lonInput.setText(String.valueOf(AppPrefs.longitude(this)));
        if (tzInput != null) tzInput.setText(AppPrefs.timezone(this));
        loadLastMessage();
    }

    private void enableAutomationWithCurrentSettings() {
        AppPrefs.saveSettings(this, true, AppPrefs.hour(this), AppPrefs.minute(this), AppPrefs.latitude(this), AppPrefs.longitude(this), AppPrefs.timezone(this));
        AlarmScheduler.scheduleNext(this);
        Toast.makeText(this, "자동화가 켜졌습니다.", Toast.LENGTH_SHORT).show();
        showLibraryPage();
    }

    private void saveAndApply(boolean forceEnabled) {
        try {
            boolean enabled = forceEnabled || (enabledBox != null && enabledBox.isChecked());
            int hour = clamp(Integer.parseInt(hourInput.getText().toString().trim()), 0, 23);
            int minute = clamp(Integer.parseInt(minuteInput.getText().toString().trim()), 0, 59);
            double lat = Double.parseDouble(latInput.getText().toString().trim());
            double lon = Double.parseDouble(lonInput.getText().toString().trim());
            String tz = tzInput.getText().toString().trim();
            AppPrefs.saveSettings(this, enabled, hour, minute, lat, lon, tz);
            if (enabled) AlarmScheduler.scheduleNext(this); else AlarmScheduler.cancel(this);
            Toast.makeText(this, "자동화 설정이 반영되었습니다.", Toast.LENGTH_SHORT).show();
            loadPrefsToUi();
            refreshStatus();
        } catch (Exception e) {
            Toast.makeText(this, "설정값을 확인해주세요: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void disableAutomation() {
        AppPrefs.setEnabled(this, false);
        AlarmScheduler.cancel(this);
        if (enabledBox != null) enabledBox.setChecked(false);
        Toast.makeText(this, "자동화가 꺼졌습니다.", Toast.LENGTH_SHORT).show();
        refreshStatus();
        if (libraryTab != null && libraryTab.isSelected()) showLibraryPage();
    }

    private void runTestNow() {
        if (hourInput != null) saveAndApply(false);
        Toast.makeText(this, "테스트 실행 중입니다.", Toast.LENGTH_SHORT).show();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            DailyAlarmReceiver.runAutomation(getApplicationContext());
            runOnUiThread(() -> {
                loadLastMessage();
                refreshStatus();
                Toast.makeText(this, "테스트 실행 완료", Toast.LENGTH_SHORT).show();
            });
            executor.shutdown();
        });
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 33);
        }
    }

    private void openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } else {
            Toast.makeText(this, "이 Android 버전에서는 별도 권한 설정이 필요하지 않습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshStatus() {
        boolean exactOk = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            exactOk = am != null && am.canScheduleExactAlarms();
        }
        String status = "Status: " + (AppPrefs.isEnabled(this) ? "Enabled" : "Disabled")
                + "\nRuns every day at " + String.format(Locale.KOREA, "%02d:%02d", AppPrefs.hour(this), AppPrefs.minute(this))
                + "\nExact alarm permission: " + (exactOk ? "Allowed" : "Needs permission")
                + "\nNotification permission: " + notificationStatus();
        if (statusView != null) statusView.setText(status);
    }

    private String statusLine() {
        return (AppPrefs.isEnabled(this) ? "Enabled" : "Not enabled")
                + " · Every day "
                + String.format(Locale.KOREA, "%02d:%02d", AppPrefs.hour(this), AppPrefs.minute(this));
    }

    private String notificationStatus() {
        if (Build.VERSION.SDK_INT >= 33) {
            return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED ? "Allowed" : "Needs permission";
        }
        return "Allowed";
    }

    private void loadLastMessage() {
        String msg = AppPrefs.get(this).getString("last_message", "아직 생성된 문구가 없습니다.");
        long t = AppPrefs.get(this).getLong("last_time", 0);
        currentMessage = msg;
        String when = t == 0 ? "-" : new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA).format(new Date(t));
        if (lastView != null) lastView.setText("Time: " + when + "\n\n" + msg);
    }

    private void handleIntent(Intent intent) {
        if (intent == null) return;
        String msg = intent.getStringExtra("generated_message");
        if (msg != null) {
            currentMessage = msg;
            if (lastView != null) lastView.setText(msg);
        }
    }

    private void copyLastMessage() {
        loadLastMessage();
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Cyber Weather Rock", currentMessage));
            Toast.makeText(this, "복사되었습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareLastMessage() {
        loadLastMessage();
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_TEXT, currentMessage);
        startActivity(Intent.createChooser(sendIntent, "공유하기"));
    }

    private void resetDynamicRefs() {
        enabledBox = null;
        hourInput = null;
        minuteInput = null;
        latInput = null;
        lonInput = null;
        tzInput = null;
        statusView = null;
        lastView = null;
    }

    private void setActiveTab(TextView active) {
        libraryTab.setSelected(active == libraryTab);
        automationTab.setSelected(active == automationTab);
        shineeTab.setSelected(active == shineeTab);
        styleTab(libraryTab);
        styleTab(automationTab);
        styleTab(shineeTab);
    }

    private TextView navText(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(13);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(6), dp(10), dp(6), dp(10));
        return t;
    }

    private void styleTab(TextView t) {
        t.setTextColor(t.isSelected() ? BG : MUTED);
        t.setBackground(t.isSelected() ? rounded(AQUA, dp(22)) : rounded(Color.TRANSPARENT, dp(22)));
    }

    private TextView title(String s) {
        TextView t = text(s, 30, WHITE, true);
        t.setPadding(0, dp(4), 0, dp(8));
        return t;
    }

    private TextView sectionTitle(String s) {
        TextView t = text(s, 18, WHITE, true);
        t.setPadding(0, dp(10), 0, dp(8));
        return t;
    }

    private TextView labelSmall(String s) {
        TextView t = text(s.toUpperCase(Locale.US), 12, AQUA, true);
        t.setLetterSpacing(0.08f);
        return t;
    }

    private TextView paragraph(String s) {
        TextView t = text(s, 15, MUTED, false);
        t.setLineSpacing(dp(4), 1.0f);
        return t;
    }

    private TextView inputLabel(String s) {
        TextView t = text(s, 13, MUTED, true);
        t.setPadding(0, dp(10), 0, dp(4));
        return t;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private ImageView image(int res) {
        ImageView img = new ImageView(this);
        img.setImageResource(res);
        img.setAdjustViewBounds(true);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        return img;
    }

    private EditText input(String value) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(value);
        e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);
        e.setBackgroundColor(Color.rgb(38, 50, 70));
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        return e;
    }

    private Button primaryButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(BG);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(rounded(AQUA, dp(18)));
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        return b;
    }

    private Button secondaryButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setBackground(rounded(CARD_ALT, dp(18)));
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        return b;
    }

    private LinearLayout card(int color) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        l.setBackground(rounded(color, dp(24)));
        return l;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams matchWrapWithBottom(int bottomDp) {
        LinearLayout.LayoutParams lp = matchWrap();
        lp.setMargins(0, 0, 0, dp(bottomDp));
        return lp;
    }

    private LinearLayout.LayoutParams navLp() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
    }

    private LinearLayout.LayoutParams imageLp(int heightDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp));
        lp.setMargins(0, dp(12), 0, dp(18));
        return lp;
    }

    private LinearLayout.LayoutParams twoColLp(boolean left) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        lp.setMargins(left ? 0 : dp(5), 0, left ? dp(5) : 0, 0);
        return lp;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
