package session.shortener.presentation;

import java.util.List;
import session.shortener.presentation.base.BaseUI;
import session.shortener.service.CleanupDaemon;
import session.shortener.service.MenuService;
import session.shortener.service.UserService;

/**
 * Обработчик аутентификации пользователей. Предоставляет интерфейс для входа и регистрации
 * пользователей
 */
public class AuthHandler extends BaseUI {
  private final UserService userService;
  private final CleanupDaemon cleanupDaemon;
  private final MenuService menuService;
  private final List<String> options =
      List.of("Продолжить работу под новым юзером", "Использовать существующий UUID для входа");

  public AuthHandler(
      UserService userService, CleanupDaemon cleanupDaemon, MenuService menuService) {
    this.userService = userService;
    this.cleanupDaemon = cleanupDaemon;
    this.menuService = menuService;
  }

  // Запуск обработчика аутентификации
  public void start() {
    show();
    handle();
  }

  // Отображает меню авторизации
  private void show() {
    menuService.showMenuHeader("Меню авторизации");
    menuService.showMenuOptions(options);
  }

  // Обрабатывает выбор из меню авторизации
  private void handle() {
    String choice = readString("Выберите нужную опцию: ");

    if (menuService.isExitChoice(choice)) {
      handleExit();
      return;
    }

    if (menuService.isHelpChoice(choice)) {
      showHelp();
      return;
    }

    switch (choice) {
      case "1":
        createNewUser();
        break;
      case "2":
        useExistingUser();
        break;
      default:
        printErrorNotification("Некорректная опция!");
    }
  }

  // Создает нового юзера
  private void createNewUser() {
    try {
      String id = userService.createUser();
      printSuccessNotification("Ваш UUID: " + id);
    } catch (Exception error) {
      printErrorNotification("Произошла ошибка при создании нового юзера: " + error.getMessage());
    }
  }

  // Аутентификация по известному UUID
  private void useExistingUser() {
    try {
      String id = readString("Введите UUID пользователя: ");
      userService.loginById(id);
      printSuccessNotification("Успешная аутентификация! Ваш UUID: " + id);
    } catch (Exception error) {
      printErrorNotification("Произошла ошибка при входе: " + error.getMessage());
    }
  }

  // Завершение работы
  private void handleExit() {
    System.out.println("До скорых встреч!");
    cleanupDaemon.stop();
    scanner.close();
    System.exit(0);
  }
}
