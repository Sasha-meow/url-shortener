package session.shortener.presentation;

import session.shortener.presentation.base.BaseUI;
import session.shortener.service.CleanupDaemon;
import session.shortener.service.UserService;

/**
 * Главный пользовательский интерфейс приложения. Координирует работу обработчиков аутентификации и
 * ссылок
 */
public class ConsoleUI extends BaseUI {
  private final AuthHandler authHandler;
  private final UrlHandler urlHandler;
  private final UserService userService;
  private final CleanupDaemon cleanupDaemon;

  public ConsoleUI(
      UserService userService,
      AuthHandler authHandler,
      UrlHandler urlHandler,
      CleanupDaemon cleanupDaemon) {
    this.userService = userService;
    this.authHandler = authHandler;
    this.urlHandler = urlHandler;
    this.cleanupDaemon = cleanupDaemon;
  }

  // Запуск главного цикла приложения
  public void start() {
    System.out.println("Добро пожаловать в сервис коротких ссылок!");
    cleanupDaemon.start();

    while (true) {
      if (userService.getCurrentUser() == null) {
        authHandler.start();
      } else {
        urlHandler.start();
      }
    }
  }
}
