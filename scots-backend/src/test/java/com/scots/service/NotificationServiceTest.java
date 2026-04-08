package com.scots.service;

import com.scots.dto.response.NotificationResponse;
import com.scots.entity.Notification;
import com.scots.entity.User;
import com.scots.enums.Role;
import com.scots.repository.NotificationRepository;
import com.scots.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Nested
    @DisplayName("Notification Creation Tests")
    class CreationTests {

        @Test
        @DisplayName("Notifying students creates one notification per student")
        void notifyStudentsCreatesNotifications() {
            User s1 = User.builder().id(1L).role(Role.STUDENT).build();
            User s2 = User.builder().id(2L).role(Role.STUDENT).build();
            User s3 = User.builder().id(3L).role(Role.STUDENT).build();

            when(userRepository.findByRole(Role.STUDENT)).thenReturn(List.of(s1, s2, s3));

            notificationService.notifyStudentsAboutNewCompany("Google", "SDE", 45.0);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository, times(3)).save(captor.capture());

            List<Notification> saved = captor.getAllValues();
            assertThat(saved).hasSize(3);
            assertThat(saved.get(0).getMessage()).contains("Google");
            assertThat(saved.get(0).getType()).isEqualTo("COMPANY");
            assertThat(saved.get(0).isRead()).isFalse();
        }

        @Test
        @DisplayName("Notification message contains company details")
        void notificationMessageContainsDetails() {
            User student = User.builder().id(1L).role(Role.STUDENT).build();
            when(userRepository.findByRole(Role.STUDENT)).thenReturn(List.of(student));

            notificationService.notifyStudentsAboutNewCompany("Microsoft", "SWE", 40.0);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).save(captor.capture());

            Notification notification = captor.getValue();
            assertThat(notification.getMessage()).contains("Microsoft");
            assertThat(notification.getMessage()).contains("SWE");
            assertThat(notification.getMessage()).contains("40.0");
        }

        @Test
        @DisplayName("Notification with null role and package handles gracefully")
        void notificationWithNullValues() {
            User student = User.builder().id(1L).role(Role.STUDENT).build();
            when(userRepository.findByRole(Role.STUDENT)).thenReturn(List.of(student));

            notificationService.notifyStudentsAboutNewCompany("TestCorp", null, null);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).save(captor.capture());

            assertThat(captor.getValue().getMessage()).contains("TestCorp");
            assertThat(captor.getValue().getMessage()).contains("N/A");
        }

        @Test
        @DisplayName("No students means no notifications created")
        void noStudentsNoNotifications() {
            when(userRepository.findByRole(Role.STUDENT)).thenReturn(List.of());

            notificationService.notifyStudentsAboutNewCompany("Google", "SDE", 45.0);

            verify(notificationRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Notification Retrieval Tests")
    class RetrievalTests {

        @Test
        @DisplayName("Get notifications returns paged results")
        void getNotificationsReturnsPaged() {
            Pageable pageable = PageRequest.of(0, 20);
            Notification n1 = Notification.builder()
                    .id(1L).message("Test notification")
                    .type("COMPANY").isRead(false)
                    .createdAt(LocalDateTime.now()).build();

            when(notificationRepository.findByUserIdOrderByCreatedAtDesc(1L, pageable))
                    .thenReturn(new PageImpl<>(List.of(n1)));

            Page<NotificationResponse> result = notificationService.getNotifications(1L, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).message()).isEqualTo("Test notification");
            assertThat(result.getContent().get(0).type()).isEqualTo("COMPANY");
            assertThat(result.getContent().get(0).read()).isFalse();
        }

        @Test
        @DisplayName("Unread count returns correct value")
        void unreadCountReturnsCorrect() {
            when(notificationRepository.countUnreadByUserId(1L)).thenReturn(5L);

            long count = notificationService.getUnreadCount(1L);

            assertThat(count).isEqualTo(5L);
        }

        @Test
        @DisplayName("Unread count returns zero when no unread")
        void unreadCountReturnsZero() {
            when(notificationRepository.countUnreadByUserId(1L)).thenReturn(0L);

            long count = notificationService.getUnreadCount(1L);

            assertThat(count).isEqualTo(0L);
        }
    }

    @Nested
    @DisplayName("Mark as Read Tests")
    class MarkAsReadTests {

        @Test
        @DisplayName("Mark all as read calls repository")
        void markAllAsReadCallsRepository() {
            notificationService.markAllAsRead(1L);

            verify(notificationRepository).markAllAsReadByUserId(1L);
        }

        @Test
        @DisplayName("Mark single notification as read")
        void markSingleAsRead() {
            Notification notification = Notification.builder()
                    .id(1L).message("Test").isRead(false).build();

            when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

            notificationService.markAsRead(1L);

            assertThat(notification.isRead()).isTrue();
            verify(notificationRepository).save(notification);
        }

        @Test
        @DisplayName("Mark non-existent notification as read does nothing")
        void markNonExistentDoesNothing() {
            when(notificationRepository.findById(999L)).thenReturn(Optional.empty());

            notificationService.markAsRead(999L);

            verify(notificationRepository, never()).save(any());
        }
    }
}
