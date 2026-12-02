package ro.utcluj.ds.monitoringservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.utcluj.ds.monitoringservice.entity.DeviceReference;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeviceReferenceRepository extends JpaRepository<DeviceReference, UUID> {

    @Query("SELECT d FROM DeviceReference d WHERE d.userId = :userId")
    List<DeviceReference> findByUserIdCustom(@Param("userId") UUID userId);
}
