package com.dashfly.core.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.dashfly.core.exception.ApiException;
import com.dashfly.core.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AddressSearchService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL = "https://www.juso.go.kr/addrlink/addrLinkApi.do";
    @Value("${juso.api.confirm-key}")
    private String CONFIRM_KEY;

    public Map<String, Object> searchAddress(String keyword, int page, int size) {
        try {
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);

            String url = String.format(API_URL + "?confmKey=%s&currentPage=%d&countPerPage=%d&keyword=%s&resultType=json",
                    CONFIRM_KEY, page, size, encodedKeyword);

            URI uri;
            try {
                uri = new URI(url); // URI 변환
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException("주소 검색 URL 생성에 실패했습니다.", e);
            }

            ResponseEntity<String> response;
            try {
                response = restTemplate.getForEntity(uri, String.class); // API 호출
            } catch (ResourceAccessException e) {
                throw new ApiException("주소 검색 서버에 연결할 수 없습니다.", ErrorCode.CONNECTION_ERROR, HttpStatus.GATEWAY_TIMEOUT);
            } catch (HttpStatusCodeException e) {
                throw new ApiException("주소 검색 API 오류 응답", ErrorCode.CONNECTION_ERROR, HttpStatus.GATEWAY_TIMEOUT);
            } catch (RestClientException e) {
                throw new ApiException("주소 검색 API 호출 중 오류 발생", ErrorCode.CONNECTION_ERROR, HttpStatus.GATEWAY_TIMEOUT);
            }

            String result = response.getBody();

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> tempMap;
            try {
                tempMap = objectMapper.readValue(result, Map.class); // JSON 파싱
            } catch (JsonProcessingException e) {
                throw new ApiException("파싱 오류", ErrorCode.UNKNOWN_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
            }

            Map<String, Object> results = (Map<String, Object>) tempMap.get("results");

            List<Map<String, String>> jusoList = (List<Map<String, String>>) results.get("juso");
            Map<String, Object> common = (Map<String, Object>) results.get("common");

            int countPerPage = Integer.parseInt((String) common.get("countPerPage"));
            int currentPage = Integer.parseInt((String) common.get("currentPage"));
            int totalCount = Integer.parseInt((String) common.get("totalCount"));

            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("countPerPage", countPerPage);
            resultMap.put("currentPage", currentPage);
            resultMap.put("totalCount", totalCount);
            resultMap.put("jusoList", jusoList);
            return resultMap;

        } catch (IllegalArgumentException e) {
            throw e; // 개발자 실수 (URI 생성 등)
        } catch (RuntimeException e) {
            throw e; // 위에서 감싼 메시지를 유지
        } catch (Exception e) {
            // 그 외 예외
            throw new RuntimeException("알 수 없는 오류가 발생했습니다.", e);
        }

    }
}
