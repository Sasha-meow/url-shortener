package session.shortener.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/** Генератор коротких кодов для URL. Использует хэширование для создания уникальных кодов */
public class ShortCodeGenerator {
  private static final int SHORT_CODE_LENGTH = 8;
  private static final String ALGORITHM = "SHA-256";

  // Генерация короткого кода на основе URL, пользователя и соли
  public static String generateShortCode(String originalUrl, String userId, String salt) {
    try {
      // Создание уникальной входной строки
      String input = originalUrl + userId + salt + System.currentTimeMillis();
      MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
      byte[] hash = digest.digest(input.getBytes());

      // Кодирование в Base64 без padding и обрезка до нужной длины
      String base64 = Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
      return base64.substring(0, SHORT_CODE_LENGTH);

    } catch (NoSuchAlgorithmException error) {
      throw new RuntimeException("Алгоритм хэширования не найден!", error);
    }
  }

  // Генерация уникального короткого кода без соли
  public static String generateUniqueShortCode(String originalUrl, String userId) {
    return generateShortCode(originalUrl, userId, "");
  }
}
