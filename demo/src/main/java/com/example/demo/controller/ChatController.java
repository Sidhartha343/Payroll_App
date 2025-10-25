package com.example.demo.controller;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.demo.entity.ChatMessage;
import java.nio.file.*;

@CrossOrigin(originPatterns = "*")
@RestController
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/sendMessage")
    public void sendMessage(ChatMessage message) {
        message.setTime(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        if (message.getReceiver() == null || message.getReceiver().trim().isEmpty()) {
            messagingTemplate.convertAndSend("/topic/public", message);
        } else {
            messagingTemplate.convertAndSendToUser(message.getReceiver(), "/queue/messages", message);
        }
    }

    // REST endpoint to upload file
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        String folder = "uploads/"; // folder to save files
        Files.createDirectories(Paths.get(folder));

        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filepath = Paths.get(folder, filename);
        Files.write(filepath, file.getBytes());

        // Return URL for frontend to use
        return "/uploads/" + filename;
    }
}