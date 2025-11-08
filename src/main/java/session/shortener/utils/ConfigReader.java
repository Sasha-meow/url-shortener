package session.shortener.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Утилитарный класс для работы с конфигами проекта. Предоставляет методы для чтения и доступа к
 * свойствам из config.properties
 */
public class ConfigReader {
  private static final Properties PROPERTIES = new Properties();

  // Загрузка свойств при загрузке класса
  static {
    load();
  }

  // Загружает данные из конфига config.properties проекта с проверкой на ошибки
  private static void load() {
    try (FileInputStream fileInputStream = new FileInputStream("config.properties")) {
      PROPERTIES.load(fileInputStream);
    } catch (IOException error) {
      System.out.println(error.getMessage());
    }
  }

  // Получение строкового свойства
  public static String getProperty(String key) {
    return PROPERTIES.getProperty(key);
  }

  // Получение целочисленного свойства
  public static int getIntProperty(String key) {
    return Integer.parseInt(getProperty(key));
  }
}
