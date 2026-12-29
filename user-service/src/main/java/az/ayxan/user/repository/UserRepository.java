package az.ayxan.user.repository;

import az.ayxan.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User Repository - verilənlər bazası əməliyyatları
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Username-ə görə istifadəçi tapır
     */
    Optional<User> findByUsername(String username);

    /**
     * Email-ə görə istifadəçi tapır
     */
    Optional<User> findByEmail(String email);

    /**
     * Username-in mövcudluğunu yoxlayır
     */
    boolean existsByUsername(String username);

    /**
     * Email-in mövcudluğunu yoxlayır
     */
    boolean existsByEmail(String email);
}
