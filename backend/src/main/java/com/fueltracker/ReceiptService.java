package com.fueltracker;

import java.awt.image.BufferedImage;
import java.io.*;
import java.security.*;
import java.util.HexFormat;
import javax.imageio.ImageIO;

/** Input is the validated JPEG produced by Services.normalize. */
final class ReceiptService {
  record Print(String digest, long visual) {}

  static Print fingerprint(byte[] jpeg) throws IOException, NoSuchAlgorithmException {
    String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(jpeg));
    BufferedImage image = ImageIO.read(new ByteArrayInputStream(jpeg));
    if (image == null) throw new IllegalArgumentException("Unreadable receipt");
    var thumb = new BufferedImage(9, 8, BufferedImage.TYPE_BYTE_GRAY);
    var graphics = thumb.createGraphics();
    try {
      graphics.drawImage(image.getScaledInstance(9, 8, java.awt.Image.SCALE_AREA_AVERAGING), 0, 0, null);
    } finally {
      graphics.dispose();
      image.flush();
    }
    var raster = thumb.getRaster();
    long bits = 0;
    for (int y = 0; y < 8; y++)
      for (int x = 0; x < 8; x++)
        bits = (bits << 1) | (raster.getSample(x,y,0) > raster.getSample(x+1,y,0) ? 1L : 0L);
    return new Print(digest, bits);
  }

  static boolean similar(long first, long second) {
    return Long.bitCount(first ^ second) <= 6;
  }

  static boolean reusable(String status, boolean archived) {
    return "REJECTED".equals(status) || (archived && "PENDING".equals(status));
  }
}
