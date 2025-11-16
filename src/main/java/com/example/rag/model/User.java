package com.example.rag.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class User extends AbstractEntity {
    @Column(nullable = false, unique = true)
    private String username;
    private String email;
}
