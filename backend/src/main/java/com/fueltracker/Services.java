package com.fueltracker;

import static com.fueltracker.Rules.check;

import com.cloudinary.Cloudinary;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import javax.imageio.*;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.web.multipart.MultipartFile;

class Services {
  final Cloudinary cloud = new Cloudinary(Objects.requireNonNull(System.getenv("CLOUDINARY_URL")));
  final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

  static byte[] normalize(MultipartFile file) throws IOException {
    check(!file.isEmpty() && file.getSize() <= 5242880, "Select a JPEG or PNG up to 5 MB");
    try (var input = new MemoryCacheImageInputStream(file.getInputStream())) {
      var it = ImageIO.getImageReaders(input);
      check(it.hasNext(), "Invalid image");
      var reader = it.next();
      try {
        reader.setInput(input);
        check(
            Set.of("JPEG", "PNG").contains(reader.getFormatName().toUpperCase(Locale.ROOT)),
            "Only JPEG and PNG supported");
        int w = reader.getWidth(0), h = reader.getHeight(0);
        check((long) w * h <= 16000000 && w <= 8192 && h <= 8192, "Resize to under 16 megapixels");
        var rgb = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        var g = rgb.createGraphics();
        try {
          g.drawImage(reader.read(0), 0, 0, java.awt.Color.WHITE, null);
        } finally {
          g.dispose();
        }
        var out = new ByteArrayOutputStream();
        ImageIO.write(rgb, "jpg", new javax.imageio.stream.MemoryCacheImageOutputStream(out));
        return out.toByteArray();
      } finally {
        reader.dispose();
      }
    } catch (IOException ex) {
      throw new IllegalArgumentException("Unreadable image");
    }
  }

  String upload(MultipartFile file, String key) throws IOException {
    var result =
        cloud
            .uploader()
            .upload(
                normalize(file),
                Map.of(
                    "type",
                    "authenticated",
                    "resource_type",
                    "image",
                    "public_id",
                    "fuel/" + key,
                    "overwrite",
                    false));
    return (String) result.get("public_id");
  }

  byte[] download(String image) throws Exception {
    String url =
        cloud.url().secure(true).type("authenticated").signed(true).format("jpg").generate(image);
    var response =
        client.send(
            HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20)).GET().build(),
            HttpResponse.BodyHandlers.ofByteArray());
    if (response.statusCode() != 200) throw new IOException("Receipt unavailable");
    return response.body();
  }

  void send(String email, String message) throws Exception {
    String json =
        new ObjectMapper()
            .writeValueAsString(
                Map.of(
                    "sender",
                    Map.of("email", System.getenv("BREVO_SENDER")),
                    "to",
                    List.of(Map.of("email", email)),
                    "subject",
                    "Shared Bike Fuel Tracker",
                    "textContent",
                    message + "\nOpen Shared Bike Fuel Tracker for details."));
    var request =
        HttpRequest.newBuilder(URI.create("https://api.brevo.com/v3/smtp/email"))
            .timeout(Duration.ofSeconds(15))
            .header("api-key", System.getenv("BREVO_KEY"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
    if (client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() / 100 != 2)
      throw new IOException("Mail failed");
  }
}
