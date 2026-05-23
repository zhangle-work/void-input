package com.voiceinput.domain.audio.model;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "audio_record")
public class AudioRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "file_url")
    private String fileUrl; // URL from OSS/MinIO
    
    @Column(name = "duration_seconds")
    private Integer durationSeconds;
    
    @Column(columnDefinition = "TEXT")
    private String transcribedText;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
