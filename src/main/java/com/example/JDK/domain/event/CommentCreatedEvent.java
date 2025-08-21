package com.example.JDK.domain.event;

public record CommentCreatedEvent(Long postId, Long lawyerId, Long commentId) { }
