package com.voiceinput.domain.audio.repository;

import com.voiceinput.domain.audio.model.AudioRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AudioRecordRepository extends JpaRepository<AudioRecord, Long> {
    List<AudioRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
}
