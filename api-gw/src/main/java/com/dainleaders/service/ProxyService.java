package com.dainleaders.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@ApplicationScoped
public class ProxyService {

    @ConfigProperty(name = "service.core.url", defaultValue = "http://localhost:8081")
    String coreUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    /** Spring(core)으로 GET 요청 포워딩 */
    public Response get(String path) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(coreUrl + path))
                    .GET()
                    .header("Content-Type", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return Response.status(response.statusCode())
                    .entity(response.body())
                    .build();

        } catch (Exception e) {
            return Response.serverError()
                    .entity("{\"error\":\"Spring 연결 실패: " + e.getMessage() + "\"}")
                    .build();
        }
    }
}