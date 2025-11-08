package session.shortener.exception;

/** Ошибка невалидного URL */
public class InvalidUrlException extends Exception {
  public InvalidUrlException(String message) {
    super(message);
  }
}
