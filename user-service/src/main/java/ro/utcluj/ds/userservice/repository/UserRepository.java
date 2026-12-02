package ro.utcluj.ds.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.utcluj.ds.userservice.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username)")
    Optional<User> findByUsernameIgnoreCaseCustom(@Param("username") String username);

    @Query("SELECT COUNT(u) > 0 FROM User u WHERE LOWER(u.username) = LOWER(:username)")
    boolean existsByUsernameIgnoreCaseCustom(@Param("username") String username);

    @Query("SELECT u FROM User u ORDER BY u.name ASC")
    List<User> findAllOrderByNameAsc();

    @org.springframework.data.jpa.repository.Modifying
    @Query(value = "INSERT INTO users (id, username, password, name, address, role) VALUES (:id, :username, :password, :name, :address, :role)", nativeQuery = true)
    void insertUserWithId(@Param("id") UUID id, @Param("username") String username, @Param("password") String password, @Param("name") String name, @Param("address") String address, @Param("role") String role);
}
