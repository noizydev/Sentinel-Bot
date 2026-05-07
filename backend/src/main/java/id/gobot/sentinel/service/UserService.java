package id.gobot.sentinel.service;

import id.gobot.sentinel.model.DiscordUserResponse;
import id.gobot.sentinel.model.User;
import id.gobot.sentinel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User saveOrUpdate(DiscordUserResponse discordUser) {
        User user = userRepository.findById(discordUser.getId())
            .orElse(new User(discordUser.getId()));
        user.setUsername(discordUser.getUsername());
        user.setIcon(discordUser.getAvatar());
        return userRepository.save(user);
    }

    public User getById(String userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    }
}
