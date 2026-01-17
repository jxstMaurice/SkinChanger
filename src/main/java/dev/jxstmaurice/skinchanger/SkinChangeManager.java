package dev.jxstmaurice.skinchanger;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.UUID;

public class SkinChangeManager {
    private static final String MOJANG_API_URL = "https://api.minecraftservices.com/minecraft/profile/skins";

    public static boolean setSkin(File skinFile, String type, String accessToken) {
        if (skinFile == null || !skinFile.exists()) {
            return false;
        }

        try {
            String boundary = "---" + UUID.randomUUID().toString();
            byte[] fileContent = Files.readAllBytes(skinFile.toPath());

            StringBuilder bodyPrefix = new StringBuilder();
            bodyPrefix.append("--").append(boundary).append("\r\n");
            bodyPrefix.append("Content-Disposition: form-data; name=\"variant\"\r\n\r\n");
            bodyPrefix.append(type).append("\r\n");
            bodyPrefix.append("--").append(boundary).append("\r\n");
            bodyPrefix.append("Content-Disposition: form-data; name=\"file\"; filename=\"skin.png\"\r\n");
            bodyPrefix.append("Content-Type: image/png\r\n\r\n");

            byte[] headerBytes = bodyPrefix.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            byte[] footerBytes = ("\r\n--" + boundary + "--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8);

            byte[] fullBody = new byte[headerBytes.length + fileContent.length + footerBytes.length];
            System.arraycopy(headerBytes, 0, fullBody, 0, headerBytes.length);
            System.arraycopy(fileContent, 0, fullBody, headerBytes.length, fileContent.length);
            System.arraycopy(footerBytes, 0, fullBody, headerBytes.length + fileContent.length, footerBytes.length);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(MOJANG_API_URL))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(fullBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[DEBUG_LOG] Mojang API Response Status: " + response.statusCode());
            System.out.println("[DEBUG_LOG] Mojang API Response Body: " + response.body());

            if (response.statusCode() == 401) {
                System.err.println("[ERROR] Unauthorized: The access token might be invalid or expired.");
            } else if (response.statusCode() == 400) {
                System.err.println("[ERROR] Bad Request: Check if the file is a valid PNG and variant is correct.");
            }

            return response.statusCode() == 200 || response.statusCode() == 204;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }
}
