package com.example.securtiyDemo.configuration;

import com.example.securtiyDemo.entity.RoleEntity;
import com.example.securtiyDemo.entity.UserEntity;
import com.example.securtiyDemo.jwt.AuthEntryPointJwt;
import com.example.securtiyDemo.jwt.AuthTokenFilter;
import com.example.securtiyDemo.repository.RoleRepository;
import com.example.securtiyDemo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.sql.DataSource;



@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    DataSource dataSource;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Autowired
    private UserRepository userRepository;


    @Bean
    UserDetailsService userDetailsService(){
        return new CustomUserDetailsService(userRepository);
//        return new JdbcUserDetailsManager(dataSource);
    }



//
//
//
//    @Bean
//    public CommandLineRunner initData(UserDetailsService userDetailsService){
//        return args -> {
//
//            UserDetails user1 = User.withUsername("user1").password(encoder().encode("password1")).roles("USER").build();
//            UserDetails admin = User.withUsername("admin").password(encoder().encode("adminPass")).roles("ADMIN").build();
////        return new InMemoryUserDetailsManager(user1,admin);
//
//            JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);
//
//            if(!jdbcUserDetailsManager.userExists("user1"))
//                jdbcUserDetailsManager.createUser(user1);
//
//            if(!jdbcUserDetailsManager.userExists("admin"))
//                jdbcUserDetailsManager.createUser(admin);
//        };
//    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder encoder){
        return args -> {
            if(userRepository.findByUsername("user1").isEmpty()){
                RoleEntity userRole = roleRepository.findByName("USER")
                        .orElseGet(() -> roleRepository.save(new RoleEntity("USER")));
                UserEntity user1 = new UserEntity("user1", encoder.encode("password1"));
                user1.getRoles().add(userRole);
                userRepository.save(user1);
            }

            if(userRepository.findByUsername("admin").isEmpty()){
                RoleEntity adminRole = roleRepository.findByName("ADMIN")
                        .orElseGet(() -> roleRepository.save(new RoleEntity("ADMIN")));
                UserEntity admin = new UserEntity("admin", encoder.encode("adminPass"));
                admin.getRoles().add(adminRole);
                userRepository.save(admin);
            }
        };
    }




    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception{
        http.authorizeHttpRequests(request -> request
                .requestMatchers("/h2-console/**").permitAll().requestMatchers("/api/signIn").permitAll()
                .anyRequest().authenticated());
        http.sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
       //http.formLogin(Customizer.withDefaults());
        http.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler));
//        http.httpBasic(Customizer.withDefaults());
        http.csrf(AbstractHttpConfigurer::disable);
        http.addFilterBefore(authenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        http.headers(headers->headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
        return http.build();
    }


    @Bean
    public PasswordEncoder encoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthTokenFilter authenticationFilter(){
        return new AuthTokenFilter();
    }



    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(encoder());
        return authProvider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }


}
