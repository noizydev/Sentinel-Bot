package id.gobot.sentinel.controller.server;

import id.gobot.sentinel.interfaces.ServerManagementInterface;
import id.gobot.sentinel.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class ServerManagement implements ServerManagementInterface {

    @Autowired
    protected SubscriptionService subscriptionService;
}
