package session.shortener.service;

import java.util.UUID;
import session.shortener.exception.UserNotFoundException;
import session.shortener.model.User;
import session.shortener.repository.UserRepository;

/**
 * Сервис для управления пользователями. Обеспечивает создание, аутентификацию и управление текущей
 * сессией пользователя
 */
public class UserService {
  private final UserRepository userRepository;
  private User currentUser;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  // Возвращает текущего идентифицированного пользователя
  public User getCurrentUser() {
    return currentUser;
  }

  // Создание нового пользователя с генерацией UUID
  public String createUser() {
    String id = UUID.randomUUID().toString();
    User newUser = new User(id);
    userRepository.add(newUser);
    currentUser = newUser;

    return id;
  }

  // Аутентификация пользователя по идентификатору
  public void loginById(String userId) {
    User user = userRepository.findById(userId);
    if (user == null) {
      throw new UserNotFoundException("Пользователь с данным UUID не найден!");
    }

    currentUser = user;
  }

  // Выход текущего пользователя из системы
  public void logout() {
    currentUser = null;
  }

  // Сохранение хранилища данных
  public void save() {
    userRepository.saveAll();
  }
}
