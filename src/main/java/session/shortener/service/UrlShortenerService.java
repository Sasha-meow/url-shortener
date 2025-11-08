package session.shortener.service;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import session.shortener.exception.AccessDeniedException;
import session.shortener.exception.InvalidCredentialsException;
import session.shortener.exception.InvalidUrlException;
import session.shortener.exception.UrlNotFoundException;
import session.shortener.model.ShortUrl;
import session.shortener.model.User;
import session.shortener.repository.UrlRepository;
import session.shortener.utils.ConfigReader;
import session.shortener.utils.ShortCodeGenerator;
import session.shortener.utils.UrlValidator;

/**
 * Основной сервис для операций с короткими ссылками. Реализует бизнес-логику создания, обновления и
 * удаления ссылок
 */
public class UrlShortenerService {
  private final int maxAttemptsCount;
  private final int linkLiveTime;
  private final UrlRepository urlRepository;
  private final UserService userService;

  public UrlShortenerService(UrlRepository urlRepository, UserService userService) {
    this.urlRepository = urlRepository;
    this.userService = userService;
    this.linkLiveTime = ConfigReader.getIntProperty("url.time");
    this.maxAttemptsCount = ConfigReader.getIntProperty("url.generate.count");
  }

  // Получение информации о короткой ссылке по коду
  public ShortUrl getShortUrl(String shortCode) throws UrlNotFoundException {
    ShortUrl shortUrl = urlRepository.findByShortCode(shortCode);

    if (shortUrl == null) {
      throw new UrlNotFoundException("Такой URL не найден!");
    }

    return shortUrl;
  }

  // Создание новой короткой ссылки
  public ShortUrl createShortUrl(String originalUrl, int limit) throws InvalidUrlException {
    User user = userService.getCurrentUser();

    validateLimitIsPositive(limit);
    UrlValidator.validateOriginalUrl(originalUrl);

    String shortCode = generateUniqueShortCode(originalUrl, user.getId());
    LocalDateTime expiresAt = LocalDateTime.now().plusHours(linkLiveTime);

    ShortUrl shortUrl = new ShortUrl(user.getId(), originalUrl, shortCode, limit, expiresAt);

    return urlRepository.add(shortUrl);
  }

  // Открытие оригинального URL по короткой ссылке в браузере
  public ShortUrl resolveUrl(String shortCode)
      throws UrlNotFoundException, AccessDeniedException, URISyntaxException, IOException {
    ShortUrl shortUrl = getShortUrl(shortCode);

    validateShortUrlIsValid(shortUrl);

    if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
      Desktop.getDesktop().browse(new URI(shortUrl.getOriginalUrl()));
    }

    shortUrl.incrementCurrentAccessCount();

    return shortUrl;
  }

  // Удаление короткой ссылки
  public void deleteShortUrl(String shortCode) throws UrlNotFoundException, AccessDeniedException {
    ShortUrl shortUrl = getShortUrl(shortCode);
    validateIsCurrentUserOwner(shortUrl);

    urlRepository.deleteByShortCode(shortCode);
  }

  // Обновление параметров короткой ссылки
  public ShortUrl updateShortUrl(String shortCode, String originalUrl, Integer limit)
      throws UrlNotFoundException, AccessDeniedException, InvalidUrlException {
    ShortUrl shortUrl = getShortUrl(shortCode);

    validateIsCurrentUserOwner(shortUrl);
    validateShortUrlIsValid(shortUrl);

    if (originalUrl != null && !originalUrl.isEmpty()) {
      UrlValidator.validateOriginalUrl(originalUrl);

      shortUrl.setOriginalUrl(originalUrl);
    }

    if (limit != null) {
      validateLimitIsPositive(limit);

      shortUrl.setMaxAccessCount(limit);
    }

    return shortUrl;
  }

  // Получение всех ссылок текущего пользователя
  public List<ShortUrl> getUserLinks() {
    User user = userService.getCurrentUser();
    return urlRepository.findByUserId(user.getId());
  }

  /** Очистка устаревших ссылок. Выводит информацию об удаленных ссылках текущего пользователя */
  public void cleanupExpiredLinks() {
    User user = userService.getCurrentUser();
    List<ShortUrl> removedUrls = urlRepository.deleteExpiredLinks();

    if (user != null) {
      List<ShortUrl> currentUserLinks =
          removedUrls.stream()
              .filter((removedUrl) -> Objects.equals(removedUrl.getUserId(), user.getId()))
              .toList();

      if (!currentUserLinks.isEmpty()) {
        System.out.println("Данные ссылки были удалены, так как срок их действия истёк:");
        currentUserLinks.forEach(System.out::println);
      }
    }
  }

  // Сохраняет хранилище ссылок в файл
  public void save() {
    urlRepository.saveAll();
  }

  // Генерация уникального короткого кода для ссылки
  private String generateUniqueShortCode(String originalUrl, String userId) {
    String shortCode;
    int attempts = 0;
    int maxAttempts = maxAttemptsCount;

    do {
      shortCode = ShortCodeGenerator.generateUniqueShortCode(originalUrl, userId);
      if (attempts > 0) {
        shortCode = shortCode + attempts;
      }

      ShortUrl exists = urlRepository.findByShortCode(shortCode);
      if (exists == null) {
        break;
      }

      attempts++;
    } while (attempts < maxAttempts);

    if (attempts >= maxAttempts) {
      throw new InvalidCredentialsException("Исчерпаны попытки генерации короткой ссылки!");
    }

    return shortCode;
  }

  // Валидация актуальности URL
  private void validateShortUrlIsValid(ShortUrl shortUrl) throws AccessDeniedException {
    if (!shortUrl.isValid()) {
      throw new AccessDeniedException("Данная операция недоступна, так как ссылка заблокирована!");
    }
  }

  // Проверка принадлежности ссылки
  private void validateIsCurrentUserOwner(ShortUrl shortUrl) throws AccessDeniedException {
    User user = userService.getCurrentUser();

    if (!Objects.equals(shortUrl.getUserId(), user.getId())) {
      throw new AccessDeniedException("Нет прав на изменение данного URL!");
    }
  }

  // Проверка корректного значения лимита
  private void validateLimitIsPositive(int limit) throws InvalidCredentialsException {
    if (limit <= 0) {
      throw new InvalidCredentialsException("Количество переходов не может быть отрицательным!");
    }
  }
}
