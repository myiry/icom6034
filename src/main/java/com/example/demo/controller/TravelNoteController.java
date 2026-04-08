package com.example.demo.controller;

import com.example.demo.model.TravelNote;
import com.example.demo.model.User;
import com.example.demo.service.CommentService;
import com.example.demo.service.TravelNoteService;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;

@Controller
@RequestMapping("/notes")
public class TravelNoteController {

    @Autowired
    private TravelNoteService travelNoteService;

    @Autowired
    private UserService userService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String UPLOAD_DIR = "uploads/";

    @GetMapping
    public String listNotes(Model model, Principal principal) {
        model.addAttribute("notes", travelNoteService.getAllNotes());
        return "notes";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("note", new TravelNote());
        return "note-form";
    }

    @PostMapping
    public String createNote(@Valid @ModelAttribute("note") TravelNote note, BindingResult result,
                             @RequestParam("image") MultipartFile file, Principal principal) {
        if (result.hasErrors()) {
            return "note-form";
        }

        User user = userService.findByUsername(principal.getName());
        note.setUser(user);

        if (!file.isEmpty()) {
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), filePath);
                note.setImagePath(fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        travelNoteService.saveNote(note);
        return "redirect:/notes";
    }

    @GetMapping("/{id}")
    public String getNoteDetail(@PathVariable Long id, Model model) {
        TravelNote note = travelNoteService.getNoteById(id);
        model.addAttribute("note", note);
        model.addAttribute("comments", commentService.getCommentsByNoteId(id));
        return "note-detail";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        TravelNote note = travelNoteService.getNoteById(id);
        User user = userService.findByUsername(principal.getName());

        if (note == null || !note.getUser().getId().equals(user.getId())) {
            return "redirect:/notes";
        }

        model.addAttribute("note", note);
        return "note-form";
    }

    @PostMapping("/edit/{id}")
    public String updateNote(@PathVariable Long id, @Valid @ModelAttribute("note") TravelNote note,
                             BindingResult result, @RequestParam("image") MultipartFile file, Principal principal) {
        if (result.hasErrors()) {
            return "note-form";
        }

        TravelNote existingNote = travelNoteService.getNoteById(id);
        User user = userService.findByUsername(principal.getName());

        if (existingNote == null || !existingNote.getUser().getId().equals(user.getId())) {
            return "redirect:/notes";
        }

        existingNote.setTitle(note.getTitle());
        existingNote.setContent(note.getContent());

        if (!file.isEmpty()) {
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), filePath);
                existingNote.setImagePath(fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        travelNoteService.saveNote(existingNote);
        return "redirect:/notes";
    }

    @GetMapping("/delete/{id}")
    public String deleteNote(@PathVariable Long id, Principal principal) {
        TravelNote note = travelNoteService.getNoteById(id);
        User user = userService.findByUsername(principal.getName());

        if (note != null && note.getUser().getId().equals(user.getId())) {
            travelNoteService.deleteNote(id);
        }

        return "redirect:/notes";
    }

    @GetMapping("/profile")
    public String showProfile(Model model, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile")
    public String saveProfile(
            @ModelAttribute User user,
            @RequestParam(value = "avatar", required = false) MultipartFile file,
            @RequestParam(value = "newPassword", required = false) String newPassword,
            Principal principal) {

        User currentUser = userService.findByUsername(principal.getName());
        currentUser.setNickname(user.getNickname());

        if (newPassword != null && !newPassword.isBlank()) {
            currentUser.setPassword(passwordEncoder.encode(newPassword));
        }

        if (file != null && !file.isEmpty()) {
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                String fileName = "avatar_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Files.copy(file.getInputStream(), uploadPath.resolve(fileName));
                currentUser.setAvatarPath(fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        userService.updateUser(currentUser);
        return "redirect:/notes/profile?success=true";
    }
}