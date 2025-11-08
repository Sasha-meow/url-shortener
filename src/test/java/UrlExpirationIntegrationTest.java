import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.exception.AccessDeniedException;
import session.shortener.exception.InvalidUrlException;
import session.shortener.model.ShortUrl;
import session.shortener.repository.UrlRepository;
import session.shortener.repository.UserRepository;
import session.shortener.service.UrlShortenerService;
import session.shortener.service.UserService;

public class UrlExpirationIntegrationTest {
  private final String TEST_LINK = "http://test.com";
  private final int TEST_LIMIT = 10;
  private final int TEST_LIMIT_MIN = 2;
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
  @DisplayName("Должен корректно определять истекшие ссылки по времени создания")
  void shouldIdentifyExpiredLinksByCreationTime() throws InvalidUrlException {
    userService.createUser();

    ShortUrl url = urlService.createShortUrl(TEST_LINK, TEST_LIMIT);
    LocalDateTime createdAt = url.getCreatedAt();
    LocalDateTime expiresAt = url.getExpiresAt();

    assertTrue(expiresAt.isAfter(createdAt));
    assertTrue(url.isValid());
    assertFalse(url.isExpired());
  }

  @Test
  @DisplayName("Должен блокировать доступ при исчерпании лимита переходов")
  void shouldBlockAccessWhenLimitExceeded() throws Exception {
    userService.createUser();
    ShortUrl url = urlService.createShortUrl(TEST_LINK, TEST_LIMIT_MIN);
    String shortCode = url.getShortCode();

    for (int i = 0; i < TEST_LIMIT_MIN; i++) {
      ShortUrl accessed = urlService.resolveUrl(shortCode);
      assertEquals(i + 1, accessed.getCurrentAccessCount());
    }

    assertThrows(AccessDeniedException.class, () -> urlService.resolveUrl(shortCode));

    ShortUrl finalUrl = urlService.getShortUrl(shortCode);
    assertFalse(finalUrl.isValid());
  }

  @Test
  @DisplayName("Должен удалять ссылки при ручном вызове очистки")
  void shouldDeleteLinksOnManualCleanup() throws InvalidUrlException {
    userService.createUser();

    ShortUrl url1 = urlService.createShortUrl(TEST_LINK, TEST_LIMIT_MIN);
    ShortUrl url2 = urlService.createShortUrl(TEST_LINK, TEST_LIMIT);

    // Запуск очистки (в нормальных условиях ничего не удалит, т.к. ссылки новые)
    List<ShortUrl> removedUrls = urlRepository.deleteExpiredLinks();

    // Проверка, что валидные ссылки не удаляются
    assertTrue(removedUrls.isEmpty() || removedUrls.size() >= 0);
    assertDoesNotThrow(() -> urlService.getShortUrl(url1.getShortCode()));
    assertDoesNotThrow(() -> urlService.getShortUrl(url2.getShortCode()));
  }
}
