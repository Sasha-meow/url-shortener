package session.shortener;

import session.shortener.presentation.AuthHandler;
import session.shortener.presentation.ConsoleUI;
import session.shortener.presentation.UrlHandler;
import session.shortener.repository.UrlRepository;
import session.shortener.repository.UserRepository;
import session.shortener.service.CleanupDaemon;
import session.shortener.service.MenuService;
import session.shortener.service.UrlShortenerService;
import session.shortener.service.UserService;

public class Main {
  public static void main(String[] args) {
    UserRepository userRepository = new UserRepository();
    UrlRepository urlRepository = new UrlRepository();

    UserService userService = new UserService(userRepository);
    UrlShortenerService urlShortenerService = new UrlShortenerService(urlRepository, userService);
    CleanupDaemon cleanupDaemon = new CleanupDaemon(urlShortenerService);

    MenuService menuService = new MenuService();
    AuthHandler authHandler = new AuthHandler(userService, cleanupDaemon, menuService);
    UrlHandler urlHandler =
        new UrlHandler(urlShortenerService, userService, cleanupDaemon, menuService);

    ConsoleUI ui = new ConsoleUI(userService, authHandler, urlHandler, cleanupDaemon);

    ui.start();
  }
}
