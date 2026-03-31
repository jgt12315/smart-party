package com.smartparty.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartparty.common.LockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileModificationApplicationServiceTest {

    @Mock
    private ProfileModificationApplicationRepository repository;
    @Mock
    private UserService userService;
    @Mock
    private LockService lockService;
    @Mock
    private UserDetailsRepository userDetailsRepository;
    @Mock
    private DataSyncLogRepository dataSyncLogRepository;
    @Mock
    private ProfileReviewMessageService reviewMessageService;

    private ProfileModificationApplicationService service;

    private User testUser;
    private UserDetails testDetails;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test");

        testDetails = new UserDetails();
        testDetails.setGender("男");

        service = new ProfileModificationApplicationService(
                repository,
                userService,
                lockService,
                new ObjectMapper(),
                userDetailsRepository,
                dataSyncLogRepository,
                reviewMessageService
        );
    }

    @Test
    void testSubmitApplication_Success() {
        when(lockService.tryLock(anyString())).thenReturn(true);
        when(userService.findById(1L)).thenReturn(testUser);
        when(userService.findDetailsByUserId(1L)).thenReturn(Optional.of(testDetails));

        ProfileModificationSubmitRequest request = new ProfileModificationSubmitRequest();
        request.setReason("测试修改");
        request.setChanges(Map.of("name", "New Name"));

        assertDoesNotThrow(() -> service.submitApplication(1L, request));
        
        verify(repository, times(1)).save(any(ProfileModificationApplication.class));
        verify(lockService, times(1)).unlock(anyString());
    }

    @Test
    void testSubmitApplication_Duplicate() {
        when(lockService.tryLock(anyString())).thenReturn(false);
        ProfileModificationSubmitRequest request = new ProfileModificationSubmitRequest();
        request.setChanges(Map.of("name", "New Name"));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> 
            service.submitApplication(1L, request));
        assertEquals("请勿重复提交", ex.getMessage());
    }

    @Test
    void testReviewApplication_Approve() {
        ProfileModificationApplication app = new ProfileModificationApplication();
        app.setId(10L);
        app.setUserId(1L);
        app.setStatus("PENDING");
        app.setAfterData("{\"name\":\"New Name\"}");

        when(repository.findById(10L)).thenReturn(Optional.of(app));
        when(userService.findById(1L)).thenReturn(testUser);
        when(userService.findDetailsByUserId(1L)).thenReturn(Optional.of(testDetails));

        service.reviewApplication(10L, 2L, true, "");

        assertEquals("APPROVED", app.getStatus());
        assertEquals("New Name", testUser.getName());
        verify(userService, times(1)).save(testUser);
        verify(reviewMessageService, times(1)).enqueue(any(ProfileModificationApplication.class));
    }

    @Test
    void testReviewApplication_Reject() {
        ProfileModificationApplication app = new ProfileModificationApplication();
        app.setId(10L);
        app.setStatus("PENDING");

        when(repository.findById(10L)).thenReturn(Optional.of(app));

        service.reviewApplication(10L, 2L, false, "Reason");

        assertEquals("REJECTED", app.getStatus());
        assertEquals("Reason", app.getRejectReason());
        verify(reviewMessageService, times(1)).enqueue(any(ProfileModificationApplication.class));
    }

    @Test
    void testWithdrawApplication() {
        ProfileModificationApplication app = new ProfileModificationApplication();
        app.setId(10L);
        app.setUserId(1L);
        app.setStatus("PENDING");

        when(repository.findById(10L)).thenReturn(Optional.of(app));

        service.withdrawApplication(1L, 10L);

        assertEquals("WITHDRAWN", app.getStatus());
        verify(repository, times(1)).save(app);
    }
}
