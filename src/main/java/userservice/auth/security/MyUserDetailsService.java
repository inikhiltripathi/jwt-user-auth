package userservice.auth.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import userservice.auth.user.UserEntity;
import userservice.auth.user.UserRepo;

@Component
@AllArgsConstructor
public class MyUserDetailsService implements UserDetailsService {

    
    private final UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserEntity userEntity = userRepo.findByEmail(username).orElseThrow(
            () -> new UsernameNotFoundException("No User Found with email: " + username)
        );
        return userEntity;
    }

}
