package com.course.platform.mq;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.mapper.ChatSessionMapper;
import com.course.platform.mapper.ServiceMessageMapper;
import com.course.platform.model.ChatSession;
import com.course.platform.model.ServiceMessage;
import com.course.platform.service.AiReplyService;
import com.course.platform.websocket.ChatWebSocketSessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class AiMessageConsumer {

    private final ServiceMessageMapper serviceMessageMapper;
    private final ChatSessionMapper chatSessionMapper;
    private final AiReplyService aiReplyService;
    private final ChatWebSocketSessionManager sessionManager;
    private final ObjectMapper objectMapper;

    public AiMessageConsumer(ServiceMessageMapper serviceMessageMapper,
                             ChatSessionMapper chatSessionMapper,
                             AiReplyService aiReplyService,
                             ChatWebSocketSessionManager sessionManager,
                             ObjectMapper objectMapper) {
        this.serviceMessageMapper = serviceMessageMapper;
        this.chatSessionMapper = chatSessionMapper;
        this.aiReplyService = aiReplyService;
        this.sessionManager = sessionManager;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "${platform.ai.queue}")
    public void consume(AiChatTask task) throws Exception {
        String reply = aiReplyService.reply(task.getContent());

        ServiceMessage aiMessage = new ServiceMessage();
        aiMessage.setSessionId(task.getSessionId());
        aiMessage.setStudentId(task.getStudentId());
        aiMessage.setSender("AI");
        aiMessage.setContent(reply);
        aiMessage.setCreatedAt(LocalDateTime.now());
        aiMessage.setDeleted(0);
        serviceMessageMapper.insert(aiMessage);

        ChatSession session = chatSessionMapper.selectOne(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getId, task.getSessionId())
                .last("LIMIT 1"));
        if (session != null) {
            session.setLastActiveAt(LocalDateTime.now());
            chatSessionMapper.updateById(session);
        }

        String payload = objectMapper.writeValueAsString(Map.of(
                "type", "ai_message",
                "sessionId", task.getSessionId(),
                "messageId", aiMessage.getId(),
                "sender", aiMessage.getSender(),
                "content", aiMessage.getContent(),
                "createdAt", aiMessage.getCreatedAt().toString()
        ));
        sessionManager.sendToUser(task.getStudentId(), payload);
    }
}
