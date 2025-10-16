package com.platzi.pizza.service;

import com.platzi.pizza.persistence.entity.UserEntity;
import com.platzi.pizza.persistence.entity.UserRoleEntity;
import com.platzi.pizza.persistence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
//entra a todo el ciclo de spring
public class UserSecurityService implements UserDetailsService {
    private final UserRepository userRepository;

    @Autowired //da más claridad al leer el código
    public UserSecurityService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity userEntity = this.userRepository.findById(username)
                .orElseThrow(() -> new UsernameNotFoundException("User" + username + " not found"));

        //Creamos la lista de Strings
        String[] roles = userEntity.getRoles().stream().map(UserRoleEntity::getRole).toArray(String[]::new);

        return User.builder()
                .username(userEntity.getUsername())
                .password(userEntity.getPassword())
                // ya no recibe unicamente un rol como aqui .roles("ADMIN")
                // ahora recibe una lista de roles, strings
                //.roles(roles)

                //authority es un permiso especifico
                //tenemos esto de random_order
                // Granted Authorities=[ROLE_ADMIN, random_order]]
                //role es un grupo
                .authorities(this.grantedAuthorities(roles))
                .accountLocked(userEntity.getLocked())
                .disabled(userEntity.getDisabled())
                .build();
    }
    //agregando permisos especificos
    private String[] getAuthorities(String role){
        if ("ADMIN".equals(role) || "CUSTOMER".equals(role)){
            return new String[]{"random_order"};
        }
        return new String[]{};
    }

    private List<GrantedAuthority> grantedAuthorities(String[] roles){
        List<GrantedAuthority> authorities = new ArrayList<>(roles.length); //el mismo tamaño que los roles
        //incluimos los roles a los authorities que vamos a asignar
        for (String role: roles){
            authorities.add(new SimpleGrantedAuthority("ROLE_"+role));
            //foreach de tipo string llamado authority haciendo llamado al metodo getAuthorities enviando el rol que tenemos dentro del for anterior
            //agregamos a la lista de authorities
            for (String authority : this.getAuthorities(role)) {
                authorities.add(new SimpleGrantedAuthority(authority));
            }
        }
        return authorities;
    }
}
