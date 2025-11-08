package session.shortener.model;

import session.shortener.model.base.BaseEntity;

/** Модель пользователя системы */
public class User extends BaseEntity {
  public User(String id) {
    this.id = id;
  }
}
