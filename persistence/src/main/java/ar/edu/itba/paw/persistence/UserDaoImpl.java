package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;
import org.springframework.stereotype.Repository;


import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserDaoImpl implements UserDao {

    private final Map<Long, User> users = new ConcurrentHashMap<>();


    public UserDaoImpl() {
        // Datos mock para probar rápidamente /user/{id}
        users.put(1L, new User(1L, "Ada Lovelace"));
        users.put(2L, new User(2L, "Alan Turing"));
        users.put(3L, new User(3L, "Grace Hopper"));
    }

    @Override
    public Optional<User> findById(long id) {
        return Optional.ofNullable(users.get(id));
    }
}
