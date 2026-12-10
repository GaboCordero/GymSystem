package com.gymsystem.gymsystem.config;

import java.security.Principal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class MenuConfig {

    @ModelAttribute("rolMenu")
    public String rolMenu(Principal principal) {

        if (principal instanceof Authentication authentication) {

            for (String rol : new String[]{
                "SUPERADMIN", "ADMIN", "ENTRENADOR", "CLIENTE"
            }) {
                if (authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_" + rol))) {
                    return rol;
                }
            }
        }

        return "";
    }
}
