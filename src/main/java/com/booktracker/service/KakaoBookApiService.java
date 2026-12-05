package com.booktracker.service;

import com.booktracker.model.BookDTO;
import com.booktracker.util.ConfigLoader;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

public class KakaoBookApiService {

    private static final String KAKAO_BOOK_API_URL = "https://dapi.kakao.com/v3/search/book";

    public List<BookDTO> searchBooks(String query, String target) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String apiKey = ConfigLoader.get("kakao.rest.api.key");
        if (apiKey.isEmpty() || "YOUR_KAKAO_REST_API_KEY".equals(apiKey)) {
            throw new IllegalStateException("config.properties 파일에 Kakao REST API 키를 설정해주세요.");
        }

        try {
            String encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
            StringBuilder urlBuilder = new StringBuilder(KAKAO_BOOK_API_URL)
                    .append("?query=").append(encodedQuery)
                    .append("&size=12");

            if (target != null && !target.isEmpty() && !"all".equals(target)) {
                urlBuilder.append("&target=").append(URLEncoder.encode(target, StandardCharsets.UTF_8));
            }

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlBuilder.toString()))
                    .header("Authorization", "KakaoAK " + apiKey)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return BookJsonParser.parseBooks(response.body());
            } else {
                throw new RuntimeException("Kakao API 호출 오류 (HTTP " + response.statusCode() + "): " + response.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("도서 API 통신 중 오류가 발생했습니다: " + e.getMessage(), e);
        }
    }
}
