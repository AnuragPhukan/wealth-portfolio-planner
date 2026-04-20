package com.wealth.portfolio.audit.service;

import com.wealth.portfolio.audit.model.ActivityLogDocument;
import com.wealth.portfolio.audit.repository.ActivityLogRepository;
import java.time.Instant;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {

    private static final Logger log = LoggerFactory.getLogger(ActivityService.class);

    private final ActivityLogRepository activityLogRepository;

    public ActivityService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public void record(String userId, String action, String entityType, String entityId, Map<String, Object> metadata) {
        try {
            ActivityLogDocument document = new ActivityLogDocument();
            document.setUserId(userId);
            document.setAction(action);
            document.setEntityType(entityType);
            document.setEntityId(entityId);
            document.setMetadata(metadata);
            document.setCreatedAt(Instant.now());
            activityLogRepository.save(document);
        } catch (RuntimeException ex) {
            log.warn("Activity log write failed for action={} entityType={} entityId={}", action, entityType, entityId, ex);
        }
    }
}
