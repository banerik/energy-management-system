package ro.utcluj.ds.deviceservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.utcluj.ds.deviceservice.entity.Device;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    List<Device> findByUserId(UUID userId);

    @Query("SELECT d FROM Device d WHERE d.userId = :userId ORDER BY d.description ASC")
    List<Device> findByUserIdCustom(@Param("userId") UUID userId);

    @Query("SELECT d FROM Device d ORDER BY d.description ASC")
    List<Device> findAllOrderedCustom();
}
