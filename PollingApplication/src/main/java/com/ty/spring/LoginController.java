package com.ty.spring;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    // Inject all required dependencies
    public LoginController(UserRepository userRepo, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    // --- Core Login and Authentication ---

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/home")
    public String home() {
        // This method is hit after successful login (handled by SecurityConfig.successHandler)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        for (GrantedAuthority ga : auth.getAuthorities()) {
            if ("ROLE_ADMIN".equals(ga.getAuthority())) return "redirect:/admin/dashboard";
            if ("ROLE_CANDIDATE".equals(ga.getAuthority())) return "redirect:/poll/vote";
        }
        
        // Fallback for unexpected roles, redirects to login (user should be authenticated, but without a role match)
        return "redirect:/login"; 
    }

    // --- New Sign-Up Features ---

    @GetMapping("/signup")
    public String showSignupPage(Model model) {
        model.addAttribute("error", null);
        return "signup";
    }
    
    @PostMapping("/register")
    public String registerUser(@RequestParam String username, @RequestParam String password, Model model) {
        // 1. Validation: Check if username already exists
        if (userRepo.findByUsername(username).isPresent()) {
            model.addAttribute("error", "Username already exists. Please choose another.");
            return "signup";
        }

        // 2. Save New User (Role: CANDIDATE)
        String rawPassword = password;
        String encodedPassword = passwordEncoder.encode(rawPassword);
        User newUser = new User(username, encodedPassword, "CANDIDATE");
        userRepo.save(newUser);

        // 3. Programmatic Login (Auto-login after registration)
        try {
            UsernamePasswordAuthenticationToken token = 
                new UsernamePasswordAuthenticationToken(username, rawPassword);

            Authentication authenticatedAuth = authenticationManager.authenticate(token);

            // Set the authenticated user in the security context
            SecurityContextHolder.getContext().setAuthentication(authenticatedAuth);
            
        } catch (AuthenticationException e) {
            System.err.println("Error during programmatic login: " + e.getMessage());
            return "redirect:/login"; 
        }

        // 4. Redirect to Welcome Page (user is now authenticated to click the poll link)
        return "redirect:/welcome";
    }

    @GetMapping("/welcome")
    public String welcomePage(Model model) {
        String quote = "The penalty that good men pay for not being interested in politics is to be governed by men worse than themselves. – Plato";
        model.addAttribute("quote", quote);
        return "welcome";
    }
}