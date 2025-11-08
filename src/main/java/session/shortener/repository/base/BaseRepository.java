package session.shortener.repository.base;

import com.google.gson.JsonSyntaxException;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import session.shortener.utils.JsonUtils;

public abstract class BaseRepository<T> implements Serializable {
  private final JsonUtils jsonUtils;

  protected BaseRepository() {
    this.jsonUtils = new JsonUtils();
  }

  protected Map<String, T> load(String filePath, Type obj) {
    try {
      Map<String, T> loadedMap = jsonUtils.readFromJSON(filePath, obj);
      return loadedMap != null ? loadedMap : new HashMap<>();
    } catch (JsonSyntaxException error) {
      System.out.println("Ошибка загрузки данных: " + error.getMessage());
      System.out.println("Создаю новую базу...");
      return new HashMap<>();
    }
  }

  protected void save(String filePath, Map<String, T> obj) {
    jsonUtils.writeToJSON(filePath, obj);
  }
}
