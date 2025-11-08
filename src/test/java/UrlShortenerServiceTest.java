import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.exception.AccessDeniedException;
import session.shortener.exception.InvalidCredentialsException;
import session.shortener.exception.InvalidUrlException;
import session.shortener.exception.UrlNotFoundException;
import session.shortener.model.ShortUrl;
import session.shortener.model.User;
import session.shortener.repository.UrlRepository;
import session.shortener.service.UrlShortenerService;
import session.shortener.service.UserService;

public class UrlShortenerServiceTest {
  private final String TEST_USER = "test";
  private final String TEST_LINK = "http://test.com";
  private final String TEST_SHORT_CODE = "qwe123";
  private final int TEST_LIMIT = 10;
  private UrlShortenerService urlService;
  private UrlRepository urlRepository;
  private UserService userService;

  @BeforeEach
  void setUp() {
    urlRepository = mock(UrlRepository.class);
    userService = mock(UserService.class);
    urlService = new UrlShortenerService(urlRepository, userService);
  }

  @Test
  @DisplayName("Должен создавать короткую ссылку с валидными параметрами")
  void shouldCreateShortUrlWithValidParameters() throws InvalidUrlException {
    User user = new User(TEST_USER);
    when(userService.getCurrentUser()).thenReturn(user);
    when(urlRepository.add(any(ShortUrl.class)))
        .thenAnswer(
            invocation -> {
              ShortUrl url = invocation.getArgument(0);
              return url;
            });

    ShortUrl result = urlService.createShortUrl(TEST_LINK, TEST_LIMIT);

    assertNotNull(result);
    assertEquals(TEST_USER, result.getUserId());
    assertEquals(TEST_LIMIT, result.getMaxAccessCount());
  }

  @Test
  @DisplayName("Должен выбрасывать ошибку при создании ссылки с невалидным лимитом")
  void shouldThrowExceptionWhenCreatingUrlWithInvalidLimit() {
    when(userService.getCurrentUser()).thenReturn(new User(TEST_USER));

    assertThrows(InvalidCredentialsException.class, () -> urlService.createShortUrl(TEST_LINK, 0));
  }

  @Test
  @DisplayName("Должен открывать валидную ссылку и увеличивать счетчик переходов")
  void shouldResolveValidUrl()
      throws UrlNotFoundException, AccessDeniedException, URISyntaxException, IOException {
    ShortUrl mockUrl = mock(ShortUrl.class);
    when(mockUrl.isValid()).thenReturn(true);
    when(mockUrl.getOriginalUrl()).thenReturn(TEST_LINK);
    when(urlRepository.findByShortCode(TEST_SHORT_CODE)).thenReturn(mockUrl);

    ShortUrl result = urlService.resolveUrl(TEST_SHORT_CODE);

    verify(mockUrl).incrementCurrentAccessCount();
    assertNotNull(result);
  }

  @Test
  @DisplayName("Должен выбрасывать исключение при открытии несуществующей ссылки")
  void shouldThrowExceptionWhenResolvingNonExistentUrl() {
    when(urlRepository.findByShortCode(TEST_LINK)).thenReturn(null);

    assertThrows(UrlNotFoundException.class, () -> urlService.resolveUrl(TEST_LINK));
  }

  @Test
  @DisplayName("Должен возвращать все ссылки текущего пользователя")
  void shouldReturnAllUserLinks() {
    User user = new User(TEST_USER);
    List<ShortUrl> expectedLinks =
        Arrays.asList(
            new ShortUrl(
                TEST_USER,
                TEST_LINK,
                TEST_SHORT_CODE,
                TEST_LIMIT,
                LocalDateTime.now().plusHours(1)),
            new ShortUrl(
                TEST_USER,
                TEST_LINK + "1",
                TEST_SHORT_CODE + "1",
                TEST_LIMIT,
                LocalDateTime.now().plusHours(2)));

    when(userService.getCurrentUser()).thenReturn(user);
    when(urlRepository.findByUserId(TEST_USER)).thenReturn(expectedLinks);

    List<ShortUrl> result = urlService.getUserLinks();

    assertEquals(2, result.size());
    assertEquals(expectedLinks, result);
  }
}
