package session.shortener.utils;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.regex.Pattern;
import session.shortener.exception.InvalidUrlException;

/** Валидатор URL адресов. Проверяет корректность формата и допустимость URL */
public class UrlValidator {
  private static final Pattern URL_PATTERN =
      Pattern.compile("^(https?|ftp)://[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$");

  private static final int MAX_URL_LENGTH = 2048;

  // Валидация URL адреса
  public static void validateOriginalUrl(String url) throws InvalidUrlException {
    if (url == null || url.trim().isEmpty()) {
      throw new InvalidUrlException("URL не должен быть пустым!");
    }

    if (url.length() > MAX_URL_LENGTH) {
      throw new InvalidUrlException("Максимальная длина URL - " + MAX_URL_LENGTH + "!");
    }

    if (!URL_PATTERN.matcher(url).matches()) {
      throw new InvalidUrlException("Некорректный формат URL!");
    }

    try {
      new URL(url);
    } catch (MalformedURLException error) {
      throw new InvalidUrlException("Недопустимый формат URL: " + error.getMessage());
    }
  }
}
