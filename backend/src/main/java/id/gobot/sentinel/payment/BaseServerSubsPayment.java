package id.gobot.sentinel.payment;

import id.gobot.sentinel.interfaces.ServerSubsPaymentInterface;
import id.gobot.sentinel.repository.ServerSubsRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class BaseServerSubsPayment implements ServerSubsPaymentInterface {

    @Autowired
    protected ServerSubsRepo repository;

    @Autowired
    private SimpMessagingTemplate messageTemplate;

    @Override
    public SimpMessagingTemplate getMessageTemplate() {
        return messageTemplate;
    }
}
