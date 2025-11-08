import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.exception.AccessDeniedException;
import session.shortener.model.ShortUrl;
import session.shortener.repository.UrlRepository;
import session.shortener.repository.UserRepository;
import session.shortener.service.UrlShortenerService;
import session.shortener.service.UserService;

public class UrlAccessLimitIntegrationTest {
  private final String TEST_LINK = "http://test.com";
  private final int TEST_LIMIT = 3;
  private UserRepository userRepository;
  private UrlRepository urlRepository;
  private UserService userService;
  private UrlShortenerService urlService;

  @BeforeEach
  void setUp() {
    userRepository = new UserRepository();
    urlRepository = new UrlRepository();
    userService = new UserService(userRepository);
    urlService = new UrlShortenerService(urlRepository, userService);
  }

  @Test
  @DisplayName("Должен блокировать переход по ссылке при исчерпании лимита")
  void shouldBlockAccessWhenAccessLimitExceeded() throws Exception {
    userService.createUser();
    ShortUrl shortUrl = urlService.createShortUrl(TEST_LINK, TEST_LIMIT);
    String shortCode = shortUrl.getShortCode();

    // Используем ссылку до исчерпания лимита
    for (int i = 0; i < TEST_LIMIT; i++) {
      ShortUrl url = urlService.getShortUrl(shortCode);
      assertTrue(url.isValid(), "Ссылка должна быть валидной до исчерпания лимита");
      ShortUrl accessedUrl = urlService.resolveUrl(shortCode);
      assertEquals(
          i + 1,
          accessedUrl.getCurrentAccessCount(),
          "Счетчик переходов должен увеличиваться при каждом использовании");
    }

    // Попытка использования после исчерпания лимита (должно блокироваться)
    AccessDeniedException exception =
        assertThrows(
            AccessDeniedException.class,
            () -> urlService.resolveUrl(shortCode),
            "Должно выбрасываться исключение при исчерпании лимита");

    assertTrue(
        exception.getMessage().contains("заблокирована")
            || exception.getMessage().contains("недоступна"),
        "Сообщение об ошибке должно указывать на блокировку");

    ShortUrl finalUrl = urlService.getShortUrl(shortCode);
    assertFalse(finalUrl.isValid(), "Ссылка должна быть невалидной после исчерпания лимита");
    assertEquals(
        TEST_LIMIT, finalUrl.getCurrentAccessCount(), "Счетчик переходов должен равняться лимиту");
    assertTrue(
        finalUrl.getCurrentAccessCount() >= finalUrl.getMaxAccessCount(),
        "Текущее количество переходов должно быть >= максимального");
  }

  @Test
  @DisplayName("Должен корректно работать с лимитом в 1 переход")
  void shouldWorkWithSingleAccessLimit() throws Exception {
    userService.createUser();
    ShortUrl shortUrl = urlService.createShortUrl(TEST_LINK, 1);
    String shortCode = shortUrl.getShortCode();

    // Первое использование (должно работать)
    assertDoesNotThrow(
        () -> urlService.resolveUrl(shortCode),
        "Первое использование ссылки с лимитом 1 должно работать");

    // Второе использование (должно блокироваться)
    assertThrows(
        AccessDeniedException.class,
        () -> urlService.resolveUrl(shortCode),
        "Второе использование ссылки с лимитом 1 должно блокироваться");

    ShortUrl finalUrl = urlService.getShortUrl(shortCode);
    assertEquals(1, finalUrl.getCurrentAccessCount());
    assertFalse(finalUrl.isValid());
  }
}
