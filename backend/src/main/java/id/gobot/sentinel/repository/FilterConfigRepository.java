package id.gobot.sentinel.repository;

import id.gobot.sentinel.entity.FilterConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FilterConfigRepository extends JpaRepository<FilterConfig, String> {
    Optional<FilterConfig> findByServerId(String serverId);
}
