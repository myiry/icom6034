package com.example.demo.controller;

import com.example.demo.model.Comment;
import com.example.demo.model.TravelNote;
import com.example.demo.model.User;
import com.example.demo.service.CommentService;
import com.example.demo.service.TravelNoteService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private TravelNoteService travelNoteService;

    @Autowired
    private UserService userService;

    @PostMapping("/comments")
    public String addComment(@RequestParam String content, @RequestParam Long noteId, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        TravelNote note = travelNoteService.getNoteById(noteId);

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setUser(user);
        comment.setNote(note);

        commentService.saveComment(comment);
        return "redirect:/notes/" + noteId; // 跳回详情页
    }
}