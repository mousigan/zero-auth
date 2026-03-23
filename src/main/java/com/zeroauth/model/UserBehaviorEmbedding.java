package com.zeroauth.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_behavior_embeddings")
@Data
@NoArgsConstructor
public class UserBehaviorEmbedding {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    private String userId;
    
    @Column(columnDefinition = "FLOAT[]")
    private float[] embedding;
    
    private String sessionId;
    
    private LocalDateTime createdAt = LocalDateTime.now();
}
