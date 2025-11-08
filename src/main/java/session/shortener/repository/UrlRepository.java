package session.shortener.repository;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import session.shortener.model.ShortUrl;
import session.shortener.repository.base.BaseRepository;
import session.shortener.repository.base.BaseUrlRepository;

/**
 * Класс для работы с "хранилищем" данных по ссылкам. Предоставляет методы чтения, записи, поиска и
 * удаления. Реализует паттерн Repository для отделения логики хранения от бизнес-логики
 */
public class UrlRepository extends BaseRepository<ShortUrl> implements BaseUrlRepository {
  private final Map<String, ShortUrl> urlMap;
  private final String filePath = "urls.json";

  public UrlRepository() {
    Type shortUrlMapType =
        new TypeToken<Map<String, ShortUrl>>() {
          // комментарий для скипа формата данной строки
        }.getType();
    this.urlMap = load(filePath, shortUrlMapType);
  }

  // Добавляет ссылку в хранилище
  @Override
  public ShortUrl add(ShortUrl shortenedUrl) {
    urlMap.put(shortenedUrl.getShortCode(), shortenedUrl);
    return shortenedUrl;
  }

  // Ищет ссылку с переданным кодом
  @Override
  public ShortUrl findByShortCode(String shortCode) {
    return urlMap.get(shortCode);
  }

  // Ищет все ссылки указанного пользователя
  @Override
  public List<ShortUrl> findByUserId(String userId) {
    return urlMap.values().stream()
        .filter(url -> url.getUserId().equals(userId))
        .collect(Collectors.toList());
  }

  // Удаляет ссылку по коду
  @Override
  public void deleteByShortCode(String shortCode) {
    urlMap.remove(shortCode);
  }

  // Очищает хранилище от просроченных ссылок
  @Override
  public List<ShortUrl> deleteExpiredLinks() {
    LocalDateTime now = LocalDateTime.now();

    List<ShortUrl> expiredUrls =
        urlMap.values().stream()
            .filter(url -> url.getExpiresAt().isBefore(now))
            .collect(Collectors.toList());

    urlMap.entrySet().removeIf(entry -> entry.getValue().getExpiresAt().isBefore(now));

    return expiredUrls;
  }

  // Сохраняет список всех ссылок в файл
  @Override
  public void saveAll() {
    save(filePath, urlMap);
  }
}
