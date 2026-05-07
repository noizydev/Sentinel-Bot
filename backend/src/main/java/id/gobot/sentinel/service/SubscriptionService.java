package id.gobot.sentinel.service;

import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.exception.SubscriptionExpiredException;
import id.gobot.sentinel.model.server.ServerSubscribe;
import id.gobot.sentinel.repository.ServerSubsRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class SubscriptionService {

    @Autowired
    private ServerSubsRepo serverSubsRepo;

    public SubsServer createSubscription(String serverId, String userId) {
        Date now = new Date();
        Date end = new Date(now.getTime() + 30L * 24 * 60 * 60 * 1000);
        SubsServer sub = new SubsServer(UUID.randomUUID().toString(),
            serverId, userId, now, end);
        return serverSubsRepo.save(sub);
    }

    public boolean isSubscriptionActive(String serverId) {
        return serverSubsRepo.findSubsServerByServerId(serverId)
            .map(ServerSubscribe::isActive)
            .orElse(false);
    }

    public SubsServer getActiveSubscription(String serverId) {
        SubsServer sub = serverSubsRepo.findSubsServerByServerId(serverId)
            .orElseThrow(() -> new SubscriptionExpiredException(serverId));
        if (!ServerSubscribe.isActive(sub)) {
            throw new SubscriptionExpiredException(serverId);
        }
        return sub;
    }

    @Scheduled(fixedRate = 3600000)
    public void deactivateExpiredSubscriptions() {
        List<SubsServer> active = serverSubsRepo.findAllByActiveTrue();
        active.stream()
            .filter(sub -> !ServerSubscribe.isActive(sub))
            .forEach(sub -> {
                sub.setActive(false);
                serverSubsRepo.save(sub);
            });
    }
}
