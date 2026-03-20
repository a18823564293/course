package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.dto.ChatRequest;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.ChatSessionMapper;
import com.course.platform.mapper.ServiceMessageMapper;
import com.course.platform.model.ChatSession;
import com.course.platform.model.ServiceMessage;
import com.course.platform.mq.AiChatTask;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class AiService {

    private final ChatSessionMapper chatSessionMapper;
    private final ServiceMessageMapper serviceMessageMapper;
    private final RabbitTemplate rabbitTemplate;

    @Value("${platform.ai.exchange}")
    private String aiExchange;

    @Value("${platform.ai.routing-key}")
    private String aiRoutingKey;

    public AiService(ChatSessionMapper chatSessionMapper,
                     ServiceMessageMapper serviceMessageMapper,
                     RabbitTemplate rabbitTemplate) {
        this.chatSessionMapper = chatSessionMapper;
        this.serviceMessageMapper = serviceMessageMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> chat(Long studentId, ChatRequest request) {
        ChatSession session = prepareSession(studentId, request.sessionId());
        LocalDateTime now = LocalDateTime.now();

        ServiceMessage userMessage = new ServiceMessage();
        userMessage.setSessionId(session.getId());
        userMessage.setStudentId(studentId);
        userMessage.setSender("STUDENT");
        userMessage.setContent(request.content());
        userMessage.setCreatedAt(now);
        userMessage.setDeleted(0);
        serviceMessageMapper.insert(userMessage);

        session.setLastActiveAt(now);
        session.setActive(true);
        chatSessionMapper.updateById(session);

        rabbitTemplate.convertAndSend(aiExchange, aiRoutingKey, new AiChatTask(session.getId(), studentId, request.content()));

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("queued", true);
        result.put("reply", "消息已进入队列，AI 正在处理中");
        result.put("messages", listSessionMessages(studentId, session.getId()));
        return result;
    }

    public List<ChatSession> listSessions(Long studentId) {
        List<ChatSession> sessions = chatSessionMapper.selectList(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getStudentId, studentId)
                .orderByDesc(ChatSession::getLastActiveAt));

        return sessions.stream()
                .sorted(Comparator.comparing(ChatSession::getLastActiveAt).reversed())
                .toList();
    }

    public List<ServiceMessage> listSessionMessages(Long studentId, Long sessionId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null || !Objects.equals(session.getStudentId(), studentId)) {
            throw new BizException(4301, "会话不存在");
        }
        return serviceMessageMapper.selectList(new LambdaQueryWrapper<ServiceMessage>()
                .eq(ServiceMessage::getSessionId, sessionId)
                .orderByAsc(ServiceMessage::getId));
    }

    private ChatSession prepareSession(Long studentId, Long sessionId) {
        LocalDateTime now = LocalDateTime.now();

        if (sessionId != null) {
            ChatSession existing = chatSessionMapper.selectById(sessionId);
            if (existing != null && Objects.equals(existing.getStudentId(), studentId)) {
                if (existing.getLastActiveAt() != null && existing.getLastActiveAt().isBefore(now.minusMinutes(30))) {
                    existing.setActive(false);
                    chatSessionMapper.updateById(existing);
                } else {
                    return existing;
                }
            }
        }

        ChatSession created = new ChatSession();
        created.setStudentId(studentId);
        created.setActive(true);
        created.setCreatedAt(now);
        created.setLastActiveAt(now);
        created.setDeleted(0);
        chatSessionMapper.insert(created);
        return created;
    }
}
