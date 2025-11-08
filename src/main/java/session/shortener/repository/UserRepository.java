package session.shortener.repository;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.Map;
import session.shortener.model.User;
import session.shortener.repository.base.BaseRepository;
import session.shortener.repository.base.BaseUserRepository;

/**
 * Класс для работы с "хранилищем" данных по юзерам. Предоставляет методы чтения, записи и поиска.
 * Реализует паттерн Repository для отделения логики хранения от бизнес-логики
 */
public class UserRepository extends BaseRepository<User> implements BaseUserRepository {
  private final Map<String, User> users;
  private final String filePath = "users.json";

  public UserRepository() {
    Type usersMapType =
        new TypeToken<Map<String, User>>() {
          // комментарий для скипа формата данной строки
        }.getType();
    this.users = load(filePath, usersMapType);
  }

  // Добавляет нового пользователя
  @Override
  public void add(User user) {
    users.put(user.getId(), user);
  }

  // Возвращает список всех пользователей
  @Override
  public User findById(String id) {
    return users.get(id);
  }

  // Сохраняет список всех пользователей в файл
  @Override
  public void saveAll() {
    save(filePath, users);
  }
}
