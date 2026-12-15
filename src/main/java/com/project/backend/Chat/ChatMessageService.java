package com.project.backend.Chat;

import com.project.backend.User.User;
import com.project.backend.User.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    public ChatMessageService(ChatMessageRepository chatMessageRepository,
                              UserRepository userRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
    }

    public ChatMessageResponse postMessage(CreateChatMessageRequest body, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        ChatMessageEntity message = ChatMessageEntity.builder()
                .content(body.getContent())
                .user(user)
                .build();
        chatMessageRepository.save(message);

        return ChatMessageResponse.builder()
                .id(message.getId())
                .userId(user.getId())
                .content(message.getContent())
                .username(user.getUsername())
                .createdAt(message.getCreatedAt())
                .build();
    }

    public List<ChatMessageResponse> getMessages() {
        return chatMessageRepository.findTop100ByOrderByCreatedAtAsc()
                .stream()
                .map(msg -> ChatMessageResponse.builder()
                        .id(msg.getId())
                        .userId(msg.getUser().getId())
                        .content(msg.getContent())
                        .username(msg.getUser().getUsername())
                        .createdAt(msg.getCreatedAt())
                        .build())
                .toList();
    }
}
