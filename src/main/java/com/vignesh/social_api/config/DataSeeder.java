package com.vignesh.social_api.config;

import com.vignesh.social_api.entity.Bot;
import com.vignesh.social_api.entity.User;
import com.vignesh.social_api.repository.BotRepository;
import com.vignesh.social_api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(UserRepository userRepo, BotRepository botRepo) {
        return args -> {

            if (userRepo.count() == 0) {
                User vig=userRepo.save(new User("vignesh", false));
                User alice=userRepo.save(new User("alice", true));
                User bob=userRepo.save(new User("bob", false));
                System.out.println("application Users created.");
                System.out.println("user1 " + vig.getName() + "ID: "+vig.getId() +", isVerified: " + vig.Is_premium());
                System.out.println("user2 " + alice.getName() + "ID: "+alice.getId() +", isVerified: " + alice.Is_premium());
                System.out.println("user3 " + bob.getName() + "ID: "+bob.getId() +", isVerified: " + bob.Is_premium());
            }

            if (botRepo.count() == 0) {
                Bot b1=botRepo.save(new Bot("HelperBot" , "A helpful assistant bot"));
                Bot b2=botRepo.save(new Bot("NewsBot" , "Posts breaking news updates"));
                Bot b3=botRepo.save(new Bot("SpamBot" , "Tests the rate limiter"));
                System.out.println("application Bots created. ");
                System.out.println("bots1 " + b1.getName() + "ID: "+b1.getId() +", Description: " + b1.getDescription());
                System.out.println("bots2 " + b2.getName() + "ID: "+b2.getId() +", Description: " + b2.getDescription());
                System.out.println("bots3 " + b3.getName() + "ID: "+b3.getId() +", Description: " + b3.getDescription());
            }
        };
    }
}