package net.minidev.json.testMapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.minidev.json.JSONValue;
import net.minidev.json.annotate.JsonIgnore;
import org.junit.jupiter.api.Test;

public class TestJsonIgnore {

  @Test
  public void testIgnoredPublicFieldIsNotSerialized() throws Exception {
    User u = new User();
    u.name = "bob";
    u.passwordHash = "$2a$10$hash";
    assertEquals("{\"name\":\"bob\"}", JSONValue.toJSONString(u));
  }

  @Test
  public void testIgnoredPublicFieldIsNotMapped() throws Exception {
    // the ignored field is no longer mappable, so the key is refused like any unknown key
    assertNull(JSONValue.parse("{\"name\":\"bob\",\"passwordHash\":\"from-json\"}", User.class));

    User u = JSONValue.parse("{\"name\":\"bob\"}", User.class);
    assertEquals("bob", u.name);
    assertNull(u.passwordHash);
  }

  @Test
  public void testIgnoredFieldAndGetterStaysWritable() throws Exception {
    Account a = new Account();
    a.token = "secret";
    assertEquals("{\"token\":null}", JSONValue.toJSONString(a));

    Account b = JSONValue.parse("{\"token\":\"from-json\"}", Account.class);
    assertEquals("from-json", b.token);
  }

  public static class User {
    public String name;

    @JsonIgnore public String passwordHash;
  }

  /** field and getter ignored, setter left open: JsonIgnore documents this as writable only */
  public static class Account {
    @JsonIgnore public String token;

    @JsonIgnore
    public String getToken() {
      return token;
    }

    public void setToken(String token) {
      this.token = token;
    }
  }
}
