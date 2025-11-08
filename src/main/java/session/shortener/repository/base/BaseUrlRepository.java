package session.shortener.repository.base;

import java.util.List;
import session.shortener.model.ShortUrl;

public interface BaseUrlRepository {
  ShortUrl add(ShortUrl shortenedUrl);

  ShortUrl findByShortCode(String shortCode);

  List<ShortUrl> findByUserId(String userId);

  void deleteByShortCode(String shortCode);

  List<ShortUrl> deleteExpiredLinks();

  void saveAll();
}
