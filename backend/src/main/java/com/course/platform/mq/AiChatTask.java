package com.course.platform.mq;

public class AiChatTask {

    private Long sessionId;
    private Long studentId;
    private String content;

    public AiChatTask() {
    }

    public AiChatTask(Long sessionId, Long studentId, String content) {
        this.sessionId = sessionId;
        this.studentId = studentId;
        this.content = content;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
