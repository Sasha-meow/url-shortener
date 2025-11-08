import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import session.shortener.utils.ShortCodeGenerator;

public class ShortCodeGeneratorTest {
  private final String TEST_USER = "test";
  private final String TEST_LINK = "http://test.com";

  @Test
  @DisplayName("Должен генерировать уникальные коды для разных URL")
  void shouldGenerateUniqueCodesForDifferentUrls() {
    String code1 = ShortCodeGenerator.generateUniqueShortCode(TEST_LINK, TEST_USER);
    String code2 = ShortCodeGenerator.generateUniqueShortCode(TEST_LINK + "/test", TEST_USER);

    assertNotEquals(code1, code2);
  }

  @Test
  @DisplayName("Должен генерировать код фиксированной длины")
  void shouldGenerateCodeWithFixedLength() {
    String code = ShortCodeGenerator.generateUniqueShortCode(TEST_LINK, TEST_USER);

    assertEquals(8, code.length());
  }
}
