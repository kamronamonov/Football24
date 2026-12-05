package uz.stadion24.stadium.repository;

import com.stadion24.stadium.entity.OwnerWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OwnerWalletRepository extends JpaRepository<OwnerWallet, Long> {
    Optional<OwnerWallet> findByOwnerId(Long ownerId);
}
