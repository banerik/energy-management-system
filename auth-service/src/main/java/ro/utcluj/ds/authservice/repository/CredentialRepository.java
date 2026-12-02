package ro.utcluj.ds.authservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.utcluj.ds.authservice.entity.Credential;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CredentialRepository extends JpaRepository<Credential, UUID> {

    Optional<Credential> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT c FROM Credential c WHERE LOWER(c.username) = LOWER(:username)")
    Optional<Credential> findByUsernameIgnoreCaseCustom(@Param("username") String username);

    @Query("SELECT COUNT(c) > 0 FROM Credential c WHERE LOWER(c.username) = LOWER(:username)")
    boolean existsByUsernameIgnoreCaseCustom(@Param("username") String username);
}
