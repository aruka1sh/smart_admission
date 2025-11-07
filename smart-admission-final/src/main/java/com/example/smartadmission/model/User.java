package com.example.smartadmission.model;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails; // <-- НОВЫЙ ИМПОРТ

import java.util.Collection;
import java.util.List; // <-- НОВЫЙ ИМПОРТ

@Entity
@Table(name = "app_users") // (Я назвал таблицу app_users, чтобы не конфликтовать с SQL)
// 👇 ВОТ ГЛАВНОЕ ИЗМЕНЕНИЕ
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // (Здесь можно добавить Enum Role, если нужно)

    // --- Геттеры и Сеттеры (для ваших полей) ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // ---
    // 👇 МЕТОДЫ ИНТЕРФЕЙСА UserDetails
    // ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // (Если у вас есть роли, их нужно вернуть здесь)
        // А пока возвращаем пустой список
        return List.of();
    }

    @Override
    public String getPassword() {
        // Этот метод должен возвращать ваш хешированный пароль
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String getUsername() {
        // (!!!) ВАЖНО: "Username" для Spring Security - это то, по чему
        // вы логинитесь. В вашем случае это 'email'.
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // (true = аккаунт не просрочен)
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // (true = аккаунт не заблокирован)
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // (true = пароль не просрочен)
    }

    @Override
    public boolean isEnabled() {
        return true; // (true = аккаунт включен)
    }
}