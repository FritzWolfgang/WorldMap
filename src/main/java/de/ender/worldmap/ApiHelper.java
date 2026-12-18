package de.ender.worldmap;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class ApiHelper {

     final String endpoint = "https://fra.cloud.appwrite.io/v1";
     final String projectId = "6b22bffc0038e12855a1";
     final String databaseId = "6b22c01f0008b3d729ff";
     final String tableId = "6b22c02f0028af71285e";

    private  final HttpClient client = HttpClient.newHttpClient();

    String countryRows;

    public ApiHelper() {
        countryRows = getCountryRows();
    }

    public String getCountryRows(){

        String query = """
    {"method":"limit","values":[500]}
    """.trim();

        String encodedQuery = URLEncoder.encode(
                query,
                StandardCharsets.UTF_8
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint + "/tablesdb/" + databaseId +
                        "/tables/" + tableId + "/rows"
                        + "?queries[0]=" + encodedQuery
                ))
                .header("X-Appwrite-Project", "6b22bffc0038e12855a1")
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;

        try {
            response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        System.out.println(response.body());

        return response.body();
    }

    public void addCountryRow(String country, int value) {
        String rowId = java.util.UUID.randomUUID().toString();

        String json = """
                {
                    "rowId": "%s",
                    "data": {
                        "country": "%s",
                        "value": %d
                    }
                }
                """.formatted(rowId, country, value);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        endpoint + "/tablesdb/" + databaseId
                                + "/tables/" + tableId + "/rows"
                ))
                .header("X-Appwrite-Project", projectId)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            /*System.out.println("HTTP Status: " + response.statusCode());
            System.out.println("Response: " + response.body());*/


        } catch (IOException e) {
            throw new RuntimeException("Connection failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Request interrupted", e);
        }

        countryRows = getCountryRows();
    }

    public void deleteCountryRow(String country){

        String json = """
        {
            "queries": [
                "equal(\\"country\\", [\\"%s\\"])"
            ]
        }
        """.formatted(country);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        endpoint + "/tablesdb/" + databaseId
                                + "/tables/" + tableId + "/rows"
                                + "/list"
                ))
                .header("X-Appwrite-Project", projectId)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new RuntimeException(response.body());
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        countryRows = getCountryRows();
    }

    public int getCountryValue(String name) {

        JsonNode root =
                new ObjectMapper().readTree(countryRows);

        for (JsonNode row : root.get("rows")) {

            String country = row.get("country").asText();

            if (country.equalsIgnoreCase(name)) {
                return row.get("value").asInt();
            }
        }

        return 0; // Country not found

    }

}
