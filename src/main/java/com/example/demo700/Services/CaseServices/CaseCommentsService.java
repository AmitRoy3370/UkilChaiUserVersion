package com.example.demo700.Services.CaseServices;

import java.time.Instant;
import java.util.List;

import com.example.demo700.Model.CaseModels.CaseComments;

public interface CaseCommentsService {
	
	public CaseComments addcaseComments(CaseComments caseComments, String userId);
	public CaseComments updateCaseComments(CaseComments caseComments, String userId, String id);
	
	public CaseComments findById(String id);
	public List<CaseComments> findAll();
	public List<CaseComments> findByCaseId(String caseId);
	public List<CaseComments> findCaseIdIn(List<String> casesId);
	public List<CaseComments> findByUserId(String userId);
	public List<CaseComments> findByUserIdIn(List<String> userId);
	public List<CaseComments> findByCommentContainingIgnoreCase(String comment);
	public List<CaseComments> findBySendingTimeBefore(Instant sendingTime);
	public List<CaseComments> findBySendingTimeAfter(Instant sendingTime);
	
	public boolean delete(String id, String userId);

}
