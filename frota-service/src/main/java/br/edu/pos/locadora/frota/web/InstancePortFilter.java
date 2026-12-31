package br.edu.pos.locadora.frota.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Toda resposta informa a porta da instancia que atendeu (mostra o balanceamento). */
@Component
public class InstancePortFilter extends OncePerRequestFilter {
    private final String porta;

    public InstancePortFilter(@Value("${server.port}") String porta) { this.porta = porta; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        res.setHeader("X-Instance-Port", porta);
        chain.doFilter(req, res);
    }
}
