package com.makers.spintheglobe.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;   // store the ZITADEL email here

    private boolean enabled = true;

    @Column(name = "zitadel_sub", unique = true)
    private String zitadelSub;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public User(String username, boolean enabled) {
        this.username = username;
        this.enabled = enabled;
    }
}


