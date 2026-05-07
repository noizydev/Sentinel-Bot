package id.gobot.sentinel.socket;

import id.gobot.sentinel.interfaces.ViolationSocketInterface;
import id.gobot.sentinel.model.UserMessage;
import id.gobot.sentinel.model.violation.Violation;
import id.gobot.sentinel.repository.ViolationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ViolationSocket extends BaseSocket implements ViolationSocketInterface {

    @Autowired
    private ViolationRepo repository;

    @Autowired
    public ViolationSocket(SimpMessagingTemplate template) {
        super(template);
    }

    @MessageMapping("/violations/all")
    @Override
    public void handleAllViolations(Integer page) {
        List<Violation> all = repository.findAll();
        getMessageTemplate().convertAndSend("/topic/violations", all);
    }

    @MessageMapping("/violations/get")
    @Override
    public void handleViolation(String id) {
        repository.findById(id).ifPresent(v ->
            getMessageTemplate().convertAndSend("/topic/violations/" + id, v));
    }

    @MessageMapping("/violations/add")
    public void handleAddViolation(@Payload UserMessage message) {
        Violation v = Violation.create(1, message.getUserId(), message.getContent());
        v.setGuildId(message.getId());
        Violation saved = repository.save(v);
        getMessageTemplate().convertAndSend("/topic/violations", saved);
    }

    @MessageMapping("/violations/remove")
    public void handleRemoveViolation(String id) {
        repository.deleteById(id);
        getMessageTemplate().convertAndSend("/topic/violations/removed", id);
    }
}
