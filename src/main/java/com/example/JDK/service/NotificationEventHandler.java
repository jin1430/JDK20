package com.example.JDK.service;

import com.example.JDK.domain.event.CommentCreatedEvent;
import com.example.JDK.entity.Comment;
import com.example.JDK.entity.Lawyer;
import com.example.JDK.entity.Post;
import com.example.JDK.entity.User;
import com.example.JDK.repository.CommentRepository;
import com.example.JDK.repository.LawyerRepository;
import com.example.JDK.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventHandler {

    private final NotificationService notificationService;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LawyerRepository lawyerRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCommentCreated(CommentCreatedEvent event) {
        log.debug("[NOTI_EVT] postId={}, lawyerId={}, commentId={}",
                event.postId(), event.lawyerId(), event.commentId());

        Post post = postRepository.findById(event.postId())
                .orElseThrow(() -> new IllegalStateException("Post not found " + event.postId()));
        Comment comment = commentRepository.findById(event.commentId())
                .orElse(null);
        Lawyer lawyer = lawyerRepository.findById(event.lawyerId())
                .orElse(null);

        // ✅ 게시글 작성자한테 알림
        User recipient = post.getUser();
        if (recipient == null) {
            log.warn("[NOTI_EVT] post has no author, skip notification");
            return;
        }

        notificationService.createForLawyerComment(lawyer, post, comment);
    }
}
