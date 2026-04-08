package com.scots.service;

import com.scots.dto.response.NotificationResponse;
import com.scots.entity.Notification;
import com.scots.entity.User;
import com.scots.enums.Role;
import com.scots.repository.NotificationRepository;
import com.scots.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public Page<NotificationResponse> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    /**
     * Notify all students about a new company being added.
     */
    @Transactional
    public void notifyStudentsAboutNewCompany(String companyName, String roleOffered, Double packageLpa) {
        List<User> students = userRepository.findByRole(Role.STUDENT);
        String message = String.format("🏢 New company added: %s — Role: %s, Package: ₹%.1f LPA",
                companyName, roleOffered != null ? roleOffered : "N/A",
                packageLpa != null ? packageLpa : 0.0);

        for (User student : students) {
            Notification notification = Notification.builder()
                    .user(student)
                    .message(message)
                    .type("COMPANY")
                    .isRead(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            notificationRepository.save(notification);
        }
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getMessage(),
                n.getType(),
                n.isRead(),
                n.getCreatedAt()
        );
    }
}
