import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.exception.InvalidUrlException;
import session.shortener.utils.UrlValidator;

public class UrlValidatorTest {
  private final String TEST_USER = "test";
  private final String TEST_LINK = "http://test.com";

  @Test
  @DisplayName("Должен принимать валидный HTTP URL")
  void shouldAcceptValidHttpUrl() {
    assertDoesNotThrow(() -> UrlValidator.validateOriginalUrl(TEST_LINK));
  }

  @Test
  @DisplayName("Должен принимать валидный HTTPS URL с путем")
  void shouldAcceptValidHttpsUrl() {
    assertDoesNotThrow(() -> UrlValidator.validateOriginalUrl(TEST_LINK + "/path"));
  }

  @Test
  @DisplayName("Должен выбрасывать ошибку на невалидный URL")
  void shouldRejectInvalidUrl() {
    assertThrows(InvalidUrlException.class, () -> UrlValidator.validateOriginalUrl(TEST_USER));
  }

  @Test
  @DisplayName("Должен выбрасывать ошибку на пустой URL")
  void shouldRejectEmptyUrl() {
    assertThrows(InvalidUrlException.class, () -> UrlValidator.validateOriginalUrl(""));
  }

  @Test
  @DisplayName("Должен выбрасывать ошибку на URL, превышающий максимальную длину")
  void shouldRejectUrlExceedingMaxLength() {
    String longUrl = TEST_LINK + "a".repeat(3000);
    assertThrows(InvalidUrlException.class, () -> UrlValidator.validateOriginalUrl(longUrl));
  }
}
