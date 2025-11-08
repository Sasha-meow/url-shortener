package session.shortener.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import session.shortener.exception.InvalidCredentialsException;

/** Утилитарный класс для работы с форматами дат. Предоставляет метод для парсинга и константы */
public class DateTimeUtils {
  public static final String DATE_TIME_FORMAT = "dd.MM.yyyy HH:mm";

  // Преобразование LocalDateTime в строку заданного формата
  public static String parseDateToString(LocalDateTime date) {
    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
      return date.format(formatter);
    } catch (DateTimeParseException e) {
      throw new InvalidCredentialsException("Неверный формат даты!");
    }
  }
}
