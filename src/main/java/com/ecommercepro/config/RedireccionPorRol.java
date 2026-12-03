package com.ecommercepro.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Redirige automáticamente al usuario tras iniciar sesión según su rol (CUS-01):
 * - ROLE_ADMIN -> /admin/panel
 * - ROLE_USER  -> /clientes/mi-perfil
 */
@Component
public class RedireccionPorRol implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        boolean esAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        if (esAdmin) {
            response.sendRedirect(request.getContextPath() + "/admin/panel");
        } else {
            response.sendRedirect(request.getContextPath() + "/clientes/mi-perfil");
        }
    }
}
