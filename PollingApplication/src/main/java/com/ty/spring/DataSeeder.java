package com.ty.spring;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seed(UserRepository userRepo, CandRepository candRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() == 0) {
                userRepo.save(new User("admin", encoder.encode("admin123"), "ADMIN"));
                userRepo.save(new User("candidate", encoder.encode("candidate123"), "CANDIDATE"));
            }
            if (candRepo.count() == 0) {
                candRepo.save(new Cand("Option 1"));
                candRepo.save(new Cand("Option 2"));
                candRepo.save(new Cand("Option 3"));
                candRepo.save(new Cand("Option 4"));
                candRepo.save(new Cand("Option 5"));
            }
        };
    }
}
