package com.my.EduAgent.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class WeatherTools {
    // 도시명 → 위경도 매핑 테이블
    private static final Map<String, double[]> CITY_COORDS = Map.of(
            "서울",     new double[]{37.56, 126.97},
            "도쿄",     new double[]{35.68, 139.69},
            "파리",     new double[]{48.85,   2.35},
            "뉴욕",     new double[]{40.71,  -74.01},
            "런던",     new double[]{51.51,  -0.13},
            "방콕",     new double[]{13.75, 100.50},
            "싱가포르", new double[]{ 1.35, 103.82}
    );

    @Tool(description = "요청한 도시의 현재 날씨 정보(기온, 강수량, 풍속)를 조회합니다.")
    public String getCurrentWeather(
            @ToolParam(description = "도시명 (예: 서울, 도쿄, 파리, 뉴욕)") String city
    ) {
        // 좌표 조회 (없으면 서울 기본값)
        double[] coords = CITY_COORDS.getOrDefault(city, CITY_COORDS.get("서울"));
        double lat = coords[0];
        double lon = coords[1];

        LocalDateTime now = LocalDateTime.now();
        String baseDate = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // 기상청은 매 시간 30분 이후에 데이터 업데이트 → 현재 시각 기준 정시
        String baseTime = now.format(DateTimeFormatter.ofPattern("HH")) + "00";

        try {
            RestClient restClient = RestClient.create();

            Map response = restClient.get()
                    .uri(String.format(
                            "https://api.open-meteo.com/v1/forecast" +
                                    "?latitude=%s&longitude=%s" +
                                    "&current=temperature_2m,precipitation,windspeed_10m" +
                                    "&timezone=auto",
                            lat, lon))
                    .retrieve()
                    .body(Map.class);

            Map<String, Object> current = (Map<String, Object>) response.get("current");

            return String.format(
                    "%s 현재 날씨\n" +
                            "- 기온: %s°C\n" +
                            "- 강수량: %smm\n" +
                            "- 풍속: %sm/s",
                    city,
                    current.get("temperature_2m"),
                    current.get("precipitation"),
                    current.get("windspeed_10m")
            );

        } catch (Exception e) {
            return city + " 날씨 정보를 가져오지 못했습니다: " + e.getMessage();
        }
    }
}
