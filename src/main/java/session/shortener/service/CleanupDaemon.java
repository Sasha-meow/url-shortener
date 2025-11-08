package session.shortener.service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import session.shortener.utils.ConfigReader;

/** Демон для периодической очистки устаревших ссылок. Запускается в фоновом режиме по расписанию */
public class CleanupDaemon {
  private final UrlShortenerService urlShortenerService;
  private final ScheduledExecutorService scheduler;
  private final int period;

  public CleanupDaemon(UrlShortenerService urlShortenerService) {
    this.urlShortenerService = urlShortenerService;
    this.scheduler = Executors.newScheduledThreadPool(1);
    this.period = ConfigReader.getIntProperty("daemon.ttl");
  }

  // Запуск демона очистки. Выполняет очистку при старте и затем периодически
  public void start() {
    scheduler.scheduleAtFixedRate(
        () -> {
          try {
            urlShortenerService.cleanupExpiredLinks();
          } catch (Exception error) {
            System.err.println("Ошибка при автоматической очистке: " + error.getMessage());
          }
        },
        0,
        period,
        TimeUnit.MINUTES);
  }

  // Остановка демона очистки
  public void stop() {
    scheduler.shutdown();
  }
}
