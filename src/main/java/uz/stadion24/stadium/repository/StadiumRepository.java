package uz.stadion24.stadium.repository;

import com.stadion24.stadium.entity.Stadium;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StadiumRepository extends JpaRepository<Stadium, Long> {
    List<Stadium> findAllByIsActiveTrue();

    List<Stadium> findAllByOwnerId(Long ownerId);

    @Query(value = """
        SELECT s.id, s.name, s.address, s.image_url as imageUrl, s.hourly_price as hourlyPrice,
               s.deposit_percent as depositPercent,
               (6371 * acos(cos(radians(:userLat)) * cos(radians(s.latitude)) *
                cos(radians(s.longitude) - radians(:userLon)) +
                sin(radians(:userLat)) * sin(radians(s.latitude)))) AS distance
        FROM stadiums s
        WHERE s.is_active = true
        ORDER BY distance ASC
        """, nativeQuery = true)
    List<Object[]> findNearbyStadiums(@Param("userLat") double userLat, @Param("userLon") double userLon);
}