package session.shortener.model;

import java.time.LocalDateTime;
import session.shortener.model.base.BaseEntity;
import session.shortener.utils.DateTimeUtils;

/** Модель короткой ссылки */
public class ShortUrl extends BaseEntity {
  private String originalUrl;
  private final String shortCode;
  private final String userId;
  private final LocalDateTime expiresAt;
  private int maxAccessCount;
  private int currentAccessCount;
  private boolean active;

  public ShortUrl(
      String userId,
      String originalUrl,
      String shortCode,
      int maxAccessCount,
      LocalDateTime expiresAt) {
    this.shortCode = shortCode;
    this.originalUrl = originalUrl;
    this.userId = userId;
    this.maxAccessCount = maxAccessCount;
    this.expiresAt = expiresAt;
    this.currentAccessCount = 0;
    this.active = true;
  }

  // Увеличение счетчика переходов
  public void incrementCurrentAccessCount() {
    currentAccessCount++;

    if (currentAccessCount >= maxAccessCount) {
      // Автоматическая деактивация при исчерпании лимита
      active = false;
    }
  }

  // Проверка валидности ссылки
  public boolean isValid() {
    return active && LocalDateTime.now().isBefore(expiresAt) && currentAccessCount < maxAccessCount;
  }

  // Проверка истечения срока действия ссылки
  public boolean isExpired() {
    return LocalDateTime.now().isAfter(expiresAt);
  }

  // Геттеры и сеттеры
  public String getOriginalUrl() {
    return originalUrl;
  }

  public String getShortCode() {
    return shortCode;
  }

  public String getUserId() {
    return userId;
  }

  public LocalDateTime getExpiresAt() {
    return expiresAt;
  }

  public int getMaxAccessCount() {
    return maxAccessCount;
  }

  public int getCurrentAccessCount() {
    return currentAccessCount;
  }

  public boolean isActive() {
    return active;
  }

  public void setOriginalUrl(String originalUrl) {
    this.originalUrl = originalUrl;
  }

  public void setMaxAccessCount(int maxAccessCount) {
    this.maxAccessCount = maxAccessCount;
  }

  @Override
  public String toString() {
    return shortCode
        + " -> "
        + originalUrl
        + " (статус: "
        + (isValid() ? "активна" : "заблокирована")
        + ", осталось переходов: "
        + (maxAccessCount - currentAccessCount)
        + ", создана: "
        + DateTimeUtils.parseDateToString(createdAt)
        + ", истекает: "
        + DateTimeUtils.parseDateToString(expiresAt)
        + ")";
  }
}
