package com.example.demo.service;

import com.example.demo.model.TravelNote;
import com.example.demo.model.User;
import com.example.demo.repository.TravelNoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TravelNoteService {

    @Autowired
    private TravelNoteRepository travelNoteRepository;

    public List<TravelNote> getAllNotes() {
        return travelNoteRepository.findAll();
    }

    public List<TravelNote> getNotesByUser(User user) {
        return travelNoteRepository.findByUser(user);
    }

    public TravelNote getNoteById(Long id) {
        return travelNoteRepository.findById(id).orElse(null);
    }

    public TravelNote saveNote(TravelNote note) {
        return travelNoteRepository.save(note);
    }

    public void deleteNote(Long id) {
        travelNoteRepository.deleteById(id);
    }
}