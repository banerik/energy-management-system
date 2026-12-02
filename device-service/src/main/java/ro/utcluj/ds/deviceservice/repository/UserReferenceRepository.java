package ro.utcluj.ds.deviceservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.utcluj.ds.deviceservice.entity.UserReference;

import java.util.UUID;

@Repository
public interface UserReferenceRepository extends JpaRepository<UserReference, UUID> {
}
