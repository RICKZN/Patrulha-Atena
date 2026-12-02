package com.ifba.atena.controller;

import com.ifba.atena.config.JwtService;
import com.ifba.atena.dto.LoginDTO;
import com.ifba.atena.model.Usuario;
import com.ifba.atena.repository.UsuarioRepository;
import com.ifba.atena.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
        return usuarioRepo.findByEmail(dto.getEmail())
                .filter(u -> passwordEncoder.matches(dto.getSenha(), u.getSenha()))
                .<ResponseEntity<?>>map(u -> {
                    u.setUltimoAcesso(LocalDateTime.now());
                    usuarioRepo.save(u);
                    String token = jwtService.gerarToken(u);
                    auditoriaService.registrar(u.getEmail(), "LOGIN", "Acesso realizado com perfil " + u.getPerfil());
                    return ResponseEntity.ok(Map.of(
                            "token", token,
                            "id", u.getId(),
                            "nome", u.getNome(),
                            "email", u.getEmail(),
                            "perfil", u.getPerfil().name()
                    ));
                })
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("erro", "E-mail ou senha invalidos")));
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Usuario novo) {
        if (usuarioRepo.findByEmail(novo.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "E-mail ja cadastrado"));
        }
        novo.setSenha(passwordEncoder.encode(novo.getSenha()));
        if (novo.getPerfil() == null) {
            novo.setPerfil(Usuario.Perfil.VITIMA);
        }
        Usuario salvo = usuarioRepo.save(novo);
        auditoriaService.registrar(salvo.getEmail(), "CADASTRO_USUARIO", "Perfil: " + salvo.getPerfil());
        return ResponseEntity.ok(salvo);
    }
}
