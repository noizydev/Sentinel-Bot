package id.gobot.sentinel.repository;

import id.gobot.sentinel.model.server.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServerRepository extends JpaRepository<Server, String> {
    List<Server> findAllByOwnerId(String ownerId);
}
