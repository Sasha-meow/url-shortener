package session.shortener.exception;

/** Ошибка недоступности операции из-за нехватки прав */
public class AccessDeniedException extends Exception {
  public AccessDeniedException(String message) {
    super(message);
  }
}
