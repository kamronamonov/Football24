package uz.stadion24.stadium.repository;

import com.stadion24.stadium.entity.PayoutRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PayoutRequestRepository extends JpaRepository<PayoutRequest, Long> {
    List<PayoutRequest> findAllByOwnerId(Long ownerId);
    List<PayoutRequest> findAllByStatus(String status);
}
