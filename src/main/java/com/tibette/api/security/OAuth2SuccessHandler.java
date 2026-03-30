package com.tibette.api.security;

import com.tibette.api.entity.User;
import com.tibette.api.enums.UserRole;
import com.tibette.api.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Executado automaticamente pelo Spring após login bem-sucedido com Google.
 *
 * Fluxo:
 * 1. Usuário clica em "Login com Google" no front
 * 2. Google autentica e redireciona de volta para a API
 * 3. Este handler é chamado
 * 4. Cria/atualiza o usuário no banco
 * 5. Gera um JWT
 * 6. Redireciona para o front com o token na URL
 *    Ex: https://tibette-archive.vercel.app/auth/callback?token=eyJ...
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.moderator-email}")
    private String moderatorEmail;

    @Override
    public void onAuthenticationSuccess(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        String picture = oauthUser.getAttribute("picture");
        String sub = oauthUser.getAttribute("sub");

        // Busca usuário existente ou cria novo
        User user = userRepository.findByGoogleSub(sub).orElseGet(() -> {
            log.info("Novo usuário logando pela primeira vez: {}", email);
            User newUser = new User();
            newUser.setGoogleSub(sub);
            newUser.setEmail(email);
            newUser.setDisplayName(name);
            newUser.setAvatarUrl(picture);

            // Seu email vira MODERATOR automaticamente
            if (moderatorEmail.equalsIgnoreCase(email)) {
                newUser.setRole(UserRole.MODERATOR);
                log.info("Usuário {} recebeu role MODERATOR", email);
            }

            return newUser;
        });

        // Atualiza dados que podem ter mudado no Google
        user.setDisplayName(name);
        user.setAvatarUrl(picture);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Gera o JWT
        String token = jwtUtils.generateToken(user);

        // Redireciona para o front com o token
        // O front vai ler o token da URL e salvar no localStorage
        String redirectUrl = frontendUrl + "/auth/callback?token=" + token;
        log.info("Login bem-sucedido para {}. Redirecionando para front.", email);

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
