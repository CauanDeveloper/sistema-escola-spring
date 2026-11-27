package com.example.escola.controller;

import com.example.escola.model.Usuario;
import com.example.escola.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- LOGIN ----------

    @GetMapping("/login")
    public String telaLogin(HttpSession session) {
        if (session.getAttribute("usuarioId") != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String entrar(@RequestParam String email,
                         @RequestParam String senha,
                         HttpSession session,
                         RedirectAttributes ra) {

        Optional<Usuario> usuario = usuarioRepository.findByEmail(email.trim().toLowerCase());

        if (usuario.isEmpty() || !passwordEncoder.matches(senha, usuario.get().getSenha())) {
            ra.addFlashAttribute("erro", "E-mail ou senha inválidos.");
            ra.addFlashAttribute("email", email);
            return "redirect:/login";
        }

        session.setAttribute("usuarioId", usuario.get().getId());
        session.setAttribute("usuarioNome", usuario.get().getNome());
        return "redirect:/";
    }

    // ---------- CADASTRO DE USUÁRIO ----------

    @GetMapping("/cadastro")
    public String telaCadastro() {
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome,
                            @RequestParam String email,
                            @RequestParam String senha,
                            @RequestParam String confirmarSenha,
                            RedirectAttributes ra) {

        email = email.trim().toLowerCase();
        String erro = null;

        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            erro = "Preencha todos os campos.";
        } else if (senha.length() < 6) {
            erro = "A senha precisa ter pelo menos 6 caracteres.";
        } else if (!senha.equals(confirmarSenha)) {
            erro = "As senhas não conferem.";
        } else if (usuarioRepository.existsByEmail(email)) {
            erro = "Já existe uma conta com esse e-mail.";
        }

        if (erro != null) {
            ra.addFlashAttribute("erro", erro);
            ra.addFlashAttribute("nome", nome);
            ra.addFlashAttribute("email", email);
            return "redirect:/cadastro";
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuarioRepository.save(usuario);

        ra.addFlashAttribute("sucesso", "Conta criada! Agora é só entrar.");
        return "redirect:/login";
    }

    // ---------- LOGOUT ----------

    @PostMapping("/logout")
    public String sair(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
