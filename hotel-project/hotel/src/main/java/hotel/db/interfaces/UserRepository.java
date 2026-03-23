package hotel.db.interfaces;

import hotel.model.User;

public interface UserRepository {
  User findByUsername(String username);
}
