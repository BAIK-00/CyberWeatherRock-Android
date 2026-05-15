package com.sopyun.cyberweatherrock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DailyAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        final PendingResult pendingResult = goAsync();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                runAutomation(context.getApplicationContext());
            } finally {
                AlarmScheduler.scheduleNext(context.getApplicationContext());
                pendingResult.finish();
                executor.shutdown();
            }
        });
    }

    public static void runAutomation(Context context) {
        try {
            WeatherRepository repo = new WeatherRepository();
            WeatherSnapshot ws = repo.fetch(
                    AppPrefs.latitude(context),
                    AppPrefs.longitude(context),
                    AppPrefs.timezone(context)
            );
            MessageRuleEngine.Result result = new MessageRuleEngine().pickMessage(
                    ws,
                    LocalDate.now(ZoneId.of(AppPrefs.timezone(context)))
            );
            AppPrefs.saveLast(context, result.ruleName, result.message);
            NotificationHelper.show(context, "Cyber Weather Rock 🪨", result.ruleName, result.message);
        } catch (Exception e) {
            String msg = "날씨 정보를 가져오지 못했습니다. 네트워크 연결 또는 설정을 확인해주세요.";
            AppPrefs.saveLast(context, "오류", msg + "\n" + e.getMessage());
            NotificationHelper.show(context, "Cyber Weather Rock 🪨", "오류", msg);
        }
    }
}
