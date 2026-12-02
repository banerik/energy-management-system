package ro.utcluj.ds.monitoringservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.utcluj.ds.monitoringservice.entity.HourlyConsumption;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, UUID> {

    @Query("SELECT h FROM HourlyConsumption h WHERE h.deviceId = :deviceId AND h.date = :date ORDER BY h.hour ASC")
    List<HourlyConsumption> findByDeviceIdAndDateCustom(@Param("deviceId") UUID deviceId, @Param("date") LocalDate date);

    Optional<HourlyConsumption> findByDeviceIdAndDateAndHour(UUID deviceId, LocalDate date, Integer hour);
}
