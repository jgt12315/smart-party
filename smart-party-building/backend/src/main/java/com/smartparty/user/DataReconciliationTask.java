package com.smartparty.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DataReconciliationTask {
    private static final Logger log = LoggerFactory.getLogger(DataReconciliationTask.class);
    private final ProfileModificationApplicationService profileModificationApplicationService;

    public DataReconciliationTask(ProfileModificationApplicationService profileModificationApplicationService) {
        this.profileModificationApplicationService = profileModificationApplicationService;
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void reconcileData() {
        log.info("Starting data reconciliation task...");
        DataSyncLog result = profileModificationApplicationService.reconcileApprovedApplications();
        log.info("Data reconciliation task completed. Discrepancy count: {}, report: {}", result.getDiscrepancyCount(), result.getReport());
    }
}
