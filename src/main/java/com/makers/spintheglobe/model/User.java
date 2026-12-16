package com.makers.spintheglobe.model;

import jakarta.persistence.*;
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

        public User(String username, boolean enabled) {
            this.username = username;
            this.enabled = enabled;
        }
    }

