package session.shortener.presentation.base;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Базовый класс слоя презентации. Предоставляет основные методы чтения с консоли, вывод нотификаций
 */
public abstract class BaseUI {
  protected final String skullEmoji = "\uD83D\uDC80";
  protected final String partyEmoji = "\uD83C\uDF89";
  protected final String warningEmoji = "\u26A0\uFE0F";
  protected final Scanner scanner;

  protected BaseUI() {
    this.scanner = new Scanner(System.in);
  }

  // Чтение числа
  protected int readInt(String str) {
    while (true) {
      System.out.print(str);
      try {
        return scanner.nextInt();
      } catch (NumberFormatException | InputMismatchException e) {
        printErrorNotification("Некорректный формат числа!");
      }
    }
  }

  // Чтение строки
  protected String readString(String str) {
    System.out.print(str);
    return scanner.next().trim();
  }

  // Чтение строки с учетом Enter
  protected String readStringWithEmptiness(String str) {
    System.out.print(str);
    return scanner.nextLine().trim();
  }

  // Чтение строки с учетом Enter
  protected Integer readIntWithEmptiness(String prompt) {
    System.out.print(prompt);
    String input = scanner.nextLine().trim();

    if (input.isEmpty()) {
      return null;
    }

    try {
      return Integer.parseInt(input);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Некорректный формат числа!");
    }
  }

  // Вывод сообщения об успехе зеленым цветом
  protected void printSuccessNotification(String str) {
    System.out.println(partyEmoji + "\u001B[32m" + str + "\u001B[0m");
  }

  // Вывод сообщения об ошибке красным цветом
  protected void printErrorNotification(String str) {
    System.out.println(skullEmoji + "\u001B[31m" + str + "\u001B[0m");
  }

  // Вывод сообщения желтым цветом
  protected void printInfoNotification(String str) {
    System.out.println(warningEmoji + "\u001B[33m" + str + "\u001B[0m");
  }

  // Справка
  protected void showHelp() {
    System.out.println("Справка:");
    System.out.println("Сервис сокращения ссылок.");
    System.out.println(
        "Внимание! Рекомендуется следовать инструкциям заполнения данных. Все данные тщательно валидируются.");
    System.out.println(
        "Приложение имеет два раздельных хранилища - для ссылок и для пользователей.");
    System.out.println(
        "Перед началом работы данные подгружаются (или создается новая мапа). В конце работы - данные сохраняются.");
    System.out.println(
        "Обратите внимание: переход по коротким ссылкам других юзеров доступен, но изменить их - нельзя!");
    System.out.println("Редактирование и удаление доступно только автору ссылки.");
    System.out.println("Срок жизни ссылки - 2 часа (дефолтное время берется из конфига).");
    System.out.println(
        "Система автоматически удаляет протухшие ссылки, демон удаляет их раз в 30 минут (дефолт из конфига).");
  }
}
