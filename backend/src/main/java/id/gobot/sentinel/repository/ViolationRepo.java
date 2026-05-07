package id.gobot.sentinel.repository;

import id.gobot.sentinel.model.violation.Violation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ViolationRepo extends JpaRepository<Violation, String> {
    Optional<Violation> findByIdAndGuildId(String id, String guildId);
    List<Violation> findAllByGuildId(String guildId);
    List<Violation> findAllByUserId(String userId);
    void deleteByIdAndGuildId(String id, String guildId);
}
