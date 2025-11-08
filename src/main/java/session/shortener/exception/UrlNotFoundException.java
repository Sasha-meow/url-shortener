package session.shortener.exception;

/** Ошибка ненахождения URL */
public class UrlNotFoundException extends Exception {
  public UrlNotFoundException(String message) {
    super(message);
  }
}
