package id.gobot.sentinel.controller.auth;

import id.gobot.sentinel.interfaces.AuthenticationInterface;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class AccountAuthentication implements AuthenticationInterface {
    // Base class for all authentication controllers.
    // Subclasses inject their own services.
}
