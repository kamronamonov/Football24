package uz.stadion24.stadium.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.stadion24.stadium.entity.PlatformWithdrawal;

import java.util.List;

@Repository
public interface PlatformWithdrawalRepository extends JpaRepository<PlatformWithdrawal, Long> {
    List<PlatformWithdrawal> findAllByOrderByCreatedAtDesc();
}
