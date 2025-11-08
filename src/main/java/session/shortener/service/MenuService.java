package session.shortener.service;

import java.util.List;

/** Сервис для отображения меню. Обобщает логику форматирования и отображения меню */
public class MenuService {
  private final int separatorCount = 50;

  // Отображение заголовка
  public void showMenuHeader(String title) {
    System.out.println("=".repeat(separatorCount));
    System.out.println(title);
    System.out.println("=".repeat(separatorCount));
  }

  // Отображение списка опций меню с нумерацией
  public void showMenuOptions(List<String> options) {
    for (int i = 0; i < options.size(); i++) {
      System.out.println((i + 1) + " - " + options.get(i));
    }
    System.out.println("0 - Завершить работу");
    System.out.println("help - Справка");
  }

  // Проверка является ли выбор командой выхода
  public boolean isExitChoice(String choice) {
    return "0".equals(choice);
  }

  // Проверка является ли выбор командой справки
  public boolean isHelpChoice(String choice) {
    return "help".equals(choice);
  }
}
