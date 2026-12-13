package com.example.demo700.Repositories.CaseRepositories;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.demo700.Model.CaseModels.CaseComments;

@Repository
public interface CaseCommentRepository extends MongoRepository<CaseComments, String> {

    // Find all comments belonging to a specific case
    @Query(value = "{ 'caseId': ?0 }")
    List<CaseComments> findByCaseId(String caseId);

    // Find all comments whose caseId is in the provided list
    @Query(value = "{ 'caseId': { $in: ?0 } }")
    List<CaseComments> findByCaseIdIn(List<String> casesId);

    // Find all comments posted by a specific user
    @Query(value = "{ 'userId': ?0 }")
    List<CaseComments> findByUserId(String userId);

    // Find all comments whose userId is in the provided list
    @Query(value = "{ 'userId': { $in: ?0 } }")
    List<CaseComments> findByUserIdIn(List<String> userId);

    // Case-insensitive "contains" search on the comment text
    // Uses $regex with the 'i' option for case-insensitivity
    @Query(value = "{ 'comment': { $regex: ?0, $options: 'i' } }")
    List<CaseComments> findByCommentContainingIgnoreCase(String comment);

    // Find comments sent strictly before the given instant
    @Query(value = "{ 'sendingTime': { $lte: ?0 } }")
    List<CaseComments> findBySendingTimeBefore(Instant sendingTime);

    // Find comments sent strictly after the given instant
    @Query(value = "{ 'sendingTime': { $gte: ?0 } }")
    List<CaseComments> findBySendingTimeAfter(Instant sendingTime);
}