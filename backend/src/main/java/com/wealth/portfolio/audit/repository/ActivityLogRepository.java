package com.wealth.portfolio.audit.repository;

import com.wealth.portfolio.audit.model.ActivityLogDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ActivityLogRepository extends MongoRepository<ActivityLogDocument, String> {

    List<ActivityLogDocument> findTop50ByUserIdOrderByCreatedAtDesc(String userId);
}
