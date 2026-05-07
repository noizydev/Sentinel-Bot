package id.gobot.sentinel.repository;

import id.gobot.sentinel.entity.SubsServer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServerSubsRepo extends JpaRepository<SubsServer, String> {
    Optional<SubsServer> findSubsServerByServerId(String serverId);
    List<SubsServer> findAllByUserId(String userId);
    List<SubsServer> findAllByActiveTrue();
}
