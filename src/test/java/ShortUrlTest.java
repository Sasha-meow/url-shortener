import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.model.ShortUrl;

public class ShortUrlTest {
  private final String TEST_USER = "test";
  private final String TEST_LINK = "http://test.com";
  private final String TEST_SHORT_CODE = "qwe123";
  private final int TEST_LIMIT_MAX = 10;

  @Test
  @DisplayName("Ссылка должна быть валидной когда активна и не истекла")
  void shouldBeValidWhenActiveAndNotExpired() {
    ShortUrl url =
        new ShortUrl(
            TEST_USER,
            TEST_LINK,
            TEST_SHORT_CODE,
            TEST_LIMIT_MAX,
            LocalDateTime.now().plusHours(1));
    assertTrue(url.isValid());
  }

  @Test
  @DisplayName("Ссылка должна быть невалидной когда истек срок действия")
  void shouldBeInvalidWhenExpired() {
    ShortUrl url =
        new ShortUrl(
            TEST_USER,
            TEST_LINK,
            TEST_SHORT_CODE,
            TEST_LIMIT_MAX,
            LocalDateTime.now().minusHours(1));
    assertTrue(url.isExpired());
    assertFalse(url.isValid());
  }

  @Test
  @DisplayName("Должна увеличивать счетчик переходов и деактивировать при достижении лимита")
  void shouldIncrementAccessCountAndDeactivateWhenLimitReached() {
    ShortUrl url =
        new ShortUrl(TEST_USER, TEST_LINK, TEST_SHORT_CODE, 1, LocalDateTime.now().plusHours(1));

    url.incrementCurrentAccessCount();

    assertEquals(1, url.getCurrentAccessCount());
    assertFalse(url.isValid());
  }

  @Test
  @DisplayName("Должен возвращать правильное количество оставшихся переходов")
  void shouldReturnCorrectRemainingAccessCount() {
    ShortUrl url =
        new ShortUrl(
            TEST_USER,
            TEST_LINK,
            TEST_SHORT_CODE,
            TEST_LIMIT_MAX,
            LocalDateTime.now().plusHours(1));

    url.incrementCurrentAccessCount();
    url.incrementCurrentAccessCount();

    assertEquals(TEST_LIMIT_MAX - 2, url.getMaxAccessCount() - url.getCurrentAccessCount());
  }
}
