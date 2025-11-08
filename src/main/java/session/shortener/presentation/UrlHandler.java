package session.shortener.presentation;

import java.util.List;
import session.shortener.model.ShortUrl;
import session.shortener.presentation.base.BaseUI;
import session.shortener.service.CleanupDaemon;
import session.shortener.service.MenuService;
import session.shortener.service.UrlShortenerService;
import session.shortener.service.UserService;

/**
 * Обработчик операций с короткими ссылками. Предоставляет пользовательский интерфейс для управления
 * ссылками
 */
public class UrlHandler extends BaseUI {
  private final UrlShortenerService urlShortenerService;
  private final UserService userService;
  private final CleanupDaemon cleanupDaemon;
  private final MenuService menuService;
  private final List<String> options =
      List.of(
          "Сгенерировать новую короткую ссылку",
          "Открыть короткую ссылку",
          "Просмотреть информацию о короткой ссылке",
          "Просмотреть все свои короткие ссылки",
          "Отредактировать короткую ссылку",
          "Удалить короткую ссылку",
          "Выйти из учётной записи");

  public UrlHandler(
      UrlShortenerService urlShortenerService,
      UserService userService,
      CleanupDaemon cleanupDaemon,
      MenuService menuService) {
    this.urlShortenerService = urlShortenerService;
    this.userService = userService;
    this.cleanupDaemon = cleanupDaemon;
    this.menuService = menuService;
  }

  // Запуск обработчика ссылок
  public void start() {
    show();
    handle();
  }

  // Отображение главного меню
  private void show() {
    menuService.showMenuHeader("Главное меню");
    menuService.showMenuOptions(options);
  }

  // Обработка выбора пользователя в главном меню
  private void handle() {
    String choice = readString("Выберите нужную опцию: ");

    if (menuService.isExitChoice(choice)) {
      handleExit();
    }

    if (menuService.isHelpChoice(choice)) {
      showHelp();
    }

    switch (choice) {
      case "1":
        createNewShortUrl();
        break;
      case "2":
        openShortUrl();
        break;
      case "3":
        watchShortUrl();
        break;
      case "4":
        watchShortUrlList();
        break;
      case "5":
        updateShortUrl();
        break;
      case "6":
        deleteShortUrl();
        break;
      case "7":
        userService.logout();
        break;
      default:
        printErrorNotification("Некорректная опция!");
    }
  }

  // Создание новой короткой ссылки
  private void createNewShortUrl() {
    try {
      String originalUrl = readString("Введите ссылку, которую вы хотите сократить: ");
      int limit = readInt("Введите лимит переходов по ссылке: ");

      ShortUrl shortUrl = urlShortenerService.createShortUrl(originalUrl, limit);

      printSuccessNotification("Короткая ссылка успешно создана: " + shortUrl.getShortCode());
      printSuccessNotification(shortUrl.toString());
    } catch (Exception error) {
      printErrorNotification("Ошибка при создании ссылки: " + error.getMessage());
    }
  }

  // Открытие короткой ссылки в браузере
  private void openShortUrl() {
    try {
      String shortCode = readString("Введите короткую ссылку для перехода: ");
      ShortUrl shortUrl = urlShortenerService.resolveUrl(shortCode);

      printSuccessNotification("Успешный переход!");

      if (shortUrl.getCurrentAccessCount() >= shortUrl.getMaxAccessCount()) {
        printInfoNotification("Внимание! Лимит переходов по данной ссылке исчерпан!");
      }
    } catch (Exception error) {
      printErrorNotification("Ошибка при открытии короткой ссылки: " + error.getMessage());
    }
  }

  // Просмотр информации о конкретной короткой ссылке
  private void watchShortUrl() {
    try {
      String shortCode = readString("Введите код короткой ссылки для просмотра информации: ");
      var shortUrl = urlShortenerService.getShortUrl(shortCode);
      System.out.println(shortUrl.toString());
    } catch (Exception error) {
      printErrorNotification(
          "Произошла ошибка при получении ссылки пользователя: " + error.getMessage());
    }
  }

  // Просмотр всех коротких ссылок текущего пользователя
  private void watchShortUrlList() {
    try {
      List<ShortUrl> links = urlShortenerService.getUserLinks();
      if (links.isEmpty()) {
        printInfoNotification("Ссылки не найдены.");
      } else {
        links.forEach(System.out::println);
      }
    } catch (Exception error) {
      printErrorNotification(
          "Произошла ошибка при получении ссылок пользователя: " + error.getMessage());
    }
  }

  // Удаление короткой ссылки
  private void deleteShortUrl() {
    try {
      String shortCode = readString("Введите код короткой ссылки для удаления: ");
      urlShortenerService.deleteShortUrl(shortCode);
      printSuccessNotification("Короткая ссылка успешно удалена!");
    } catch (Exception error) {
      printErrorNotification(
          "Произошла ошибка при удалении короткой ссылки: " + error.getMessage());
    }
  }

  // Редактирование существующей короткой ссылки
  private void updateShortUrl() {
    try {
      String shortCode = readString("Введите код короткой ссылки для обновления: ");
      ShortUrl shortUrl = urlShortenerService.getShortUrl(shortCode);
      System.out.println(shortUrl.toString());

      String originalUrl =
          readStringWithEmptiness(
              "Введите новую оригинальную ссылку (или нажмите Enter, если хотите оставить неизменной): ");
      scanner.nextLine();
      int limit =
          readIntWithEmptiness(
              "Введите новый лимит перехода (или нажмите Enter, если хотите оставить неименным): ");

      ShortUrl url = urlShortenerService.updateShortUrl(shortCode, originalUrl, limit);

      printSuccessNotification("Ссылка успешно обновлена!");
      printSuccessNotification(url.toString());
    } catch (Exception error) {
      printErrorNotification(
          "Произошла ошибка при редактировании короткой ссылки: " + error.getMessage());
    }
  }

  // Завершение работы
  private void handleExit() {
    userService.save();
    urlShortenerService.save();
    System.out.println("До скорых встреч!");
    cleanupDaemon.stop();
    scanner.close();
    System.exit(0);
  }
}
