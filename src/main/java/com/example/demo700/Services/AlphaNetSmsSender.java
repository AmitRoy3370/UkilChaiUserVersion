package com.example.demo700.Services;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AlphaNetSmsSender {

	private static final String API_URL = "https://api.sms.net.bd/sendsms";

	private final HttpClient httpClient;
	private final String apiKey;
	private final String senderId;

	public AlphaNetSmsSender(
			@Value("${ALPHANET_API_KEY}") String apiKey,
			@Value("${ALPHANET_SENDER_ID:}") String senderId) {
		this.apiKey = apiKey;
		this.senderId = senderId;
		this.httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.build();
	}

	public String send(String toPhone, String message) {
		Map<String, String> params = new LinkedHashMap<>();
		params.put("api_key", apiKey);
		params.put("msg", message);
		params.put("to", toPhone);
		if (senderId != null && !senderId.isBlank()) {
			params.put("sender_id", senderId);
		}

		String body = params.entrySet().stream()
				.map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
						+ "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
				.collect(Collectors.joining("&"));

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(API_URL))
				.header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.timeout(Duration.ofSeconds(15))
				.build();

		try {
			HttpResponse<String> response = httpClient.send(request,
					HttpResponse.BodyHandlers.ofString());
			String responseBody = response.body();

			if (response.statusCode() != 200
					|| (!responseBody.contains("\"error\": 0")
							&& !responseBody.contains("\"error\":0"))) {
				throw new IllegalStateException(
						"Alpha Net SMS failed: HTTP " + response.statusCode()
								+ " body=" + responseBody);
			}

			return extractRequestId(responseBody);

		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("SMS sending interrupted", e);
		} catch (Exception e) {
			throw new IllegalStateException("Alpha Net SMS request failed", e);
		}
	}

	private String extractRequestId(String json) {
		int idx = json.indexOf("\"request_id\"");
		if (idx < 0) return null;
		int colon = json.indexOf(':', idx);
		int start = colon + 1;
		while (start < json.length() && (json.charAt(start) == ' '
				|| json.charAt(start) == '\n')) start++;
		int end = start;
		while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
		return json.substring(start, end);
	}
}
