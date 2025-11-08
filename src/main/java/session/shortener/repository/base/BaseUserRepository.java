package session.shortener.repository.base;

import session.shortener.model.User;

/** Базовый интерфейс репозитория. Описывает методы добавления, получения, загрузки и сохранения */
public interface BaseUserRepository {
  void add(User user);

  User findById(String id);

  void saveAll();
}
