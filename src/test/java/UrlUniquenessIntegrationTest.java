import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.exception.InvalidUrlException;
import session.shortener.model.ShortUrl;
import session.shortener.repository.UrlRepository;
import session.shortener.repository.UserRepository;
import session.shortener.service.UrlShortenerService;
import session.shortener.service.UserService;

public class UrlUniquenessIntegrationTest {
  private final String TEST_LINK = "http://test.com";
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
  @DisplayName(
      "Должен генерировать уникальные короткие ссылки для одной исходной ссылки у разных пользователей")
  void shouldGenerateUniqueShortUrlsForSameOriginalUrlByDifferentUsers()
      throws InvalidUrlException {
    // Пользователь 1 создает ссылку
    userService.createUser();
    String user1Id = userService.getCurrentUser().getId();
    ShortUrl user1Url = urlService.createShortUrl(TEST_LINK, 10);

    // Пользователь 2 создает ссылку для того же URL
    userService.logout();
    userService.createUser();
    String user2Id = userService.getCurrentUser().getId();
    ShortUrl user2Url = urlService.createShortUrl(TEST_LINK, 10);

    assertNotEquals(user1Url.getShortCode(), user2Url.getShortCode());
    assertEquals(TEST_LINK, user1Url.getOriginalUrl());
    assertEquals(TEST_LINK, user2Url.getOriginalUrl());
    assertNotEquals(user1Id, user2Id);

    // Проверка, что обе ссылки доступны и независимы
    assertDoesNotThrow(
        () -> {
          ShortUrl found1 = urlService.getShortUrl(user1Url.getShortCode());
          ShortUrl found2 = urlService.getShortUrl(user2Url.getShortCode());

          assertEquals(user1Url.getShortCode(), found1.getShortCode());
          assertEquals(user2Url.getShortCode(), found2.getShortCode());
          assertEquals(user1Id, found1.getUserId());
          assertEquals(user2Id, found2.getUserId());
        });
  }

  @Test
  @DisplayName("Должен сохранять уникальность ссылок при множественных созданиях")
  void shouldMaintainUniquenessWithMultipleCreations() throws InvalidUrlException {
    // Создаем несколько пользователей и для каждого - ссылку на один URL
    java.util.Set<String> generatedCodes = new java.util.HashSet<>();
    int numberOfUsers = 5;

    for (int i = 0; i < numberOfUsers; i++) {
      userService.createUser();
      ShortUrl url = urlService.createShortUrl(TEST_LINK, 10);
      generatedCodes.add(url.getShortCode());
      userService.logout();
    }

    assertEquals(numberOfUsers, generatedCodes.size());

    // Проверка, что все ссылки доступны
    for (String code : generatedCodes) {
      assertDoesNotThrow(
          () -> {
            ShortUrl found = urlService.getShortUrl(code);
            assertNotNull(found);
            assertEquals(TEST_LINK, found.getOriginalUrl());
          });
    }
  }
}
