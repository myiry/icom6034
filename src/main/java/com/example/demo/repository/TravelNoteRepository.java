package com.example.demo.repository;

import com.example.demo.model.TravelNote;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TravelNoteRepository extends JpaRepository<TravelNote, Long> {
    List<TravelNote> findByUser(User user);
}