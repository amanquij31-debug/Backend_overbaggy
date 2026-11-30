package com.overbaggy.overbaggy.service;

import com.overbaggy.overbaggy.dto.AuthResponse;
import com.overbaggy.overbaggy.dto.LoginRequest;
import com.overbaggy.overbaggy.dto.RegistroRequest;
import com.overbaggy.overbaggy.entity.Rol;
import com.overbaggy.overbaggy.entity.Usuario;
import com.overbaggy.overbaggy.exception.ConflictException;
import com.overbaggy.overbaggy.repository.UsuarioRepository;
import com.overbaggy.overbaggy.security.JwtService;
import com.overbaggy.overbaggy.security.UsuarioDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ConflictException("El nombre de usuario ya está en uso");
        }
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictException("El correo ya está registrado");
        }
        Usuario usuario = usuarioRepository.save(new Usuario(
                request.username(), request.email(), passwordEncoder.encode(request.password()), Rol.USER));
        return construirRespuesta(usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        Usuario usuario = usuarioRepository.findByUsername(request.username()).orElseThrow();
        return construirRespuesta(usuario);
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        String token = jwtService.generarToken(new UsuarioDetails(usuario));
        return new AuthResponse(token, "Bearer", usuario.getUsername(), usuario.getRol().name());
    }
}
