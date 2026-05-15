package com.sopyun.cyberweatherrock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MessageRuleEngine {
    private final Random random = new Random();

    public Result pickMessage(WeatherSnapshot w, LocalDate date) {
        if (date.equals(LocalDate.of(2026, 5, 25))) {
            return new Result("특별 날짜", "오늘처럼 이렇게 오래보자💎🩵");
        }
        if (date.equals(LocalDate.of(2026, 6, 1))) {
            return new Result("특별 날짜", "샤월! 드디어 오늘이다!!\nAtmos 많이 들어줘 ☔🩵");
        }

        if (w.precipitationProbabilityPercent >= 80 || w.isRainLike()) {
            return new Result("비/소나기/이슬비", "비가 오면 비밀이 풀릴지도..?☔\nhttps://kr.pinterest.com/eyesonSHINee/shinee-atmos/");
        }

        if (w.windSpeedKmh >= 7) {
            return new Result("강풍", randomOne(new String[]{
                    "^▽^ 바람 때문에 눈 뜨기 힘들다잉~~",
                    "^▽^ 바람이 정말 많이 분다 옷 잘 챙겨 입었지¿",
                    "^▽^ 공기가 달라진 것 같다! 바람 때문인가",
                    "^▽^ 오늘 바람처럼 갈게 좀만 더 기다려줘어"
            }));
        }

        if (w.precipitationProbabilityPercent > 60 && w.precipitationProbabilityPercent < 80) {
            return new Result("강수확률 60~80", randomOne(new String[]{
                    "`ㅂ´ 오늘 날이 흐리다요 조심해서 다녀",
                    "`ㅂ´ 오늘 비 오는 거 아니야? 우산 챙겨서 나가!",
                    "`ㅂ´ 구름 때문에 날이 어둡다 오늘은 일찍 집에 들어가자",
                    "`ㅂ´ 날이 너무 흐리지만 오늘도 힘내보잣"
            }));
        }

        if (w.isFogLike() || (w.humidityPercent > 50 && w.humidityPercent < 60) || (!Double.isNaN(w.visibilityKm) && w.visibilityKm <= 5)) {
            return new Result("연무/안개/습도/시야", randomOne(new String[]{
                    "ㅍ-ㅍ 오늘 너무 습하다. 컨디션 관리 잘하자!.",
                    "ㅍ-ㅍ 안개 조심!. 이런 날에는 실내 운동을 추천합니다.",
                    "ㅍ-ㅍ 오늘 날씨가 습하네.. 내 영향인가…",
                    "ㅍ-ㅍ 오늘 날이 흐리다!. 이동할 때 조심해!."
            }));
        }

        if (w.apparentTemperatureC >= 25) {
            return new Result("체감온도 25도 이상", randomOne(new String[]{
                    "6v6 이제 진짜 여름이 왔나봐 너무 더웡 😵‍💫",
                    "6v6 선크림 바르고 나왔징? 날이 너무 뜨겁다",
                    "6v6 이제 반팔 입고 다녀야겠다! 모두 더위 조심☀️",
                    "6v6 오늘 진짜 뜨겁다ㅠㅠ 물 많이 마셔"
            }));
        }

        if (w.precipitationProbabilityPercent < 60 && w.windSpeedKmh < 7 && w.humidityPercent < 50) {
            return new Result("기본 조건 A", "뭔가 올 것 같은데…");
        }

        if (w.humidityPercent > 60 && w.humidityPercent < 100) {
            return new Result("습도 60~100", "뭔가 올 것 같은데…");
        }

        return new Result("기본", "뭔가 올 것 같은데…");
    }

    private String randomOne(String[] arr) {
        return arr[random.nextInt(arr.length)];
    }

    public static class Result {
        public final String ruleName;
        public final String message;

        public Result(String ruleName, String message) {
            this.ruleName = ruleName;
            this.message = message;
        }
    }
}
