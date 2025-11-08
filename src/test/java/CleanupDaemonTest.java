import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.repository.UrlRepository;
import session.shortener.service.CleanupDaemon;
import session.shortener.service.UrlShortenerService;
import session.shortener.service.UserService;

public class CleanupDaemonTest {
  private UrlShortenerService urlShortenerService;
  private UrlRepository urlRepository;
  private UserService userService;

  @BeforeEach
  void setUp() {
    urlRepository = mock(UrlRepository.class);
    userService = mock(UserService.class);
    urlShortenerService = new UrlShortenerService(urlRepository, userService);
  }

  @Test
  @DisplayName("Демон должен запускаться и останавливаться корректно")
  void shouldStartAndStopCleanupDaemonCorrectly() throws InterruptedException {
    CleanupDaemon daemon = new CleanupDaemon(urlShortenerService);

    assertDoesNotThrow(daemon::start);

    // Даем демону время на выполнение
    Thread.sleep(100);

    assertDoesNotThrow(daemon::stop);
  }
}
