package hotel.db.dao.jpa;

import hotel.db.EntityManagerContext;
import hotel.db.interfaces.UserRepository;
import hotel.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import static hotel.constants.JpaQueryConstants.SELECT_USER_BY_USERNAME;

@Repository
public class JpaUserDao implements UserRepository {

  private static final Logger log = LoggerFactory.getLogger(JpaUserDao.class);

  private final EntityManagerContext entityManagerContext;

  public JpaUserDao(EntityManagerContext entityManagerContext) {
    this.entityManagerContext = entityManagerContext;
  }

  @Override
  public User findByUsername(String username) {
    try {
      return getEntityManager().createQuery(
              SELECT_USER_BY_USERNAME,
              User.class
          )
          .setParameter("username", username)
          .getSingleResult();
    } catch (NoResultException e) {
      log.error("Ошибка при получении пользователя: {}", username);
      return null;
    }
  }

  private EntityManager getEntityManager() {
    return entityManagerContext.getEntityManager();
  }
}
