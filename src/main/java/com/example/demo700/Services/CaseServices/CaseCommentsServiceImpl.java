package com.example.demo700.Services.CaseServices;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.example.demo700.CyclicCleaner.Cleaner;
import com.example.demo700.Model.AdvocateModels.Advocate;
import com.example.demo700.Model.CaseModels.Case;
import com.example.demo700.Model.CaseModels.CaseComments;
import com.example.demo700.Model.CaseModels.CaseRequest;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Repositories.AdminRepositories.CenterAdminRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateRepositories;
import com.example.demo700.Repositories.CaseRepositories.CaseCommentRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseRequestRepository;
import com.example.demo700.Repositories.UserRepositories.UserRepository;
import com.example.demo700.Services.NotificationServices.NotificationService;

@Service
public class CaseCommentsServiceImpl implements CaseCommentsService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private AdvocateRepositories advocateRepository;

	@Autowired
	private CaseRepository caseRepository;

	@Autowired
	private CaseRequestRepository caseRequestRepository;

	@Autowired
	private CaseCommentRepository caseCommentRepository;

	@Autowired
	private Cleaner cleaner;

	private static final String cacheValue = "CaseComments";

	@Autowired
	private NotificationService notificationService;

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "AdvocateRating", allEntries = true),
			@CacheEvict(value = "ClientFeedback", allEntries = true),
			@CacheEvict(value = "PostReaction", allEntries = true),
			@CacheEvict(value = "AppealHearing", allEntries = true),
			@CacheEvict(value = "CaseAppeal", allEntries = true), @CacheEvict(value = "CaseClose", allEntries = true),
			@CacheEvict(value = "CaseJudgement", allEntries = true), @CacheEvict(value = "Case", allEntries = true),
			@CacheEvict(value = "Case", allEntries = true), @CacheEvict(value = "CaseTracking", allEntries = true),
			@CacheEvict(value = "DocumentDraft", allEntries = true), @CacheEvict(value = "Hearing", allEntries = true),
			@CacheEvict(value = "ReadStatus", allEntries = true),
			@CacheEvict(value = "PaymentDetails", allEntries = true) })
	public CaseComments addcaseComments(CaseComments caseComments, String userId) {

		if (caseComments == null || userId == null || caseComments.getComment() == null) {

			throw new NullPointerException("False request....");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		boolean isAdvocate = false, isUser = false;

		Advocate advocate = null;
		
		String advocateName = null;
		String advocateUserId = null;

		try {

			advocate = advocateRepository.findByUserId(userId);

			if (advocate == null) {

				throw new Exception();

			}

			advocateUserId = advocate.getUserId();
			
		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		CaseRequest caseRequest = null;

		boolean isRequestedCase = false;

		try {

			caseRequest = caseRequestRepository.findById(caseComments.getCaseId()).get();

			if (caseRequest == null) {

				throw new Exception();

			}

			isRequestedCase = true;

			isUser = caseRequest.getUserId().equals(userId);
			isAdvocate = advocate != null && caseRequest.getRequestedAdvocateId() != null
					&& caseRequest.getRequestedAdvocateId().equals(advocate.getId());

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		Case acceptedCase = null;

		if (!isRequestedCase) {

			try {

				acceptedCase = caseRepository.findById(caseComments.getCaseId()).get();

				if (acceptedCase == null) {

					throw new Exception();

				}

				isUser = acceptedCase.getUserId().equals(userId);
				isAdvocate = advocate != null && acceptedCase.getAdvocateId().equals(advocate.getId());

			} catch (Exception e) {

				throw new NoSuchElementException("No such case find at here...");

			}

		}

		if (!isAdvocate && !isUser) {

			throw new NoSuchElementException("You can comment in only at your cases...");

		}

		caseComments = caseCommentRepository.save(caseComments);

		if (caseComments == null) {

			throw new ArithmeticException("comments are not same...");

		}

		if (acceptedCase != null) {

			User caseUser = userRepository.findById(acceptedCase.getUserId()).get();

			String userFullName = caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName();

			Advocate _advocate = advocateRepository.findById(acceptedCase.getAdvocateId()).get();

			User advocateUser = userRepository.findById(_advocate.getUserId()).get();

			advocateName = advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName();
			advocateUserId = advocateUser.getId();

			String message = "Hi, " + (advocate != null
					? (caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName())
					: (advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName()))
					+ " a new case comment comes into your case....";

			List<String> destinations = new ArrayList<>();

			destinations.add("CaseRelatedPages");
			destinations.add("CaseDetailsPage");

			Map<String, String> map = new HashMap<>();

			map.put("userId", acceptedCase.getUserId());
			map.put("caseId", acceptedCase.getId());
			map.put("caseName", acceptedCase.getCaseName());
			map.put("advocateId", acceptedCase.getAdvocateId());
			map.put("issuedTime", acceptedCase.getIssuedTime().toString());
			map.put("caseLawyer", advocateName);
			map.put("advocateUserId", advocateUserId);
			map.put("userName", userFullName);

			notificationService.sendNotification((advocate != null ? caseUser.getId() : advocateUser.getId()), message,
					destinations, map);

		} else {

			User caseUser = userRepository.findById(caseRequest.getUserId()).get();

			String userFullName = caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName();

			Advocate _advocate = null;

			User advocateUser = null;

			if (caseRequest.getRequestedAdvocateId() != null) {

				_advocate = advocateRepository.findById(caseRequest.getRequestedAdvocateId()).get();

				advocateUser = userRepository.findById(_advocate.getUserId()).get();

				advocateName = advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName();
				advocateUserId = advocateUser.getId();

			}

			String message = "Hi, " + (advocate != null
					? (caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName())
					: (advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName()))
					+ " a new case comment comes into your case....";

			List<String> destinations = new ArrayList<>();

			destinations.add("CaseRequestRelatedPages");
			destinations.add("CaseRequestDetailsPage");

			Map<String, String> map = new HashMap<>();

			map.put("userId", caseRequest.getUserId());
			map.put("caseId", caseRequest.getId());
			map.put("caseName", caseRequest.getCaseName());
			map.put("advocateId", caseRequest.getRequestedAdvocateId());
			map.put("issuedTime", caseRequest.getRequestDate().toString());
			map.put("caseLawyer", advocateName);
			map.put("advocateUserId", advocateUserId);
			map.put("userName", userFullName);

			if (isAdvocate && isUser) {

				notificationService.sendNotification((advocate != null ? caseUser.getId() : advocateUser.getId()),
						message, destinations, map);

			}

		}
		
		return caseComments;

	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "AdvocateRating", allEntries = true),
			@CacheEvict(value = "ClientFeedback", allEntries = true),
			@CacheEvict(value = "PostReaction", allEntries = true),
			@CacheEvict(value = "AppealHearing", allEntries = true),
			@CacheEvict(value = "CaseAppeal", allEntries = true), @CacheEvict(value = "CaseClose", allEntries = true),
			@CacheEvict(value = "CaseJudgement", allEntries = true), @CacheEvict(value = "Case", allEntries = true),
			@CacheEvict(value = "Case", allEntries = true), @CacheEvict(value = "CaseTracking", allEntries = true),
			@CacheEvict(value = "DocumentDraft", allEntries = true), @CacheEvict(value = "Hearing", allEntries = true),
			@CacheEvict(value = "ReadStatus", allEntries = true),
			@CacheEvict(value = "PaymentDetails", allEntries = true) })
	public CaseComments updateCaseComments(CaseComments caseComments, String userId, String id) {

		if (id == null || caseComments == null || userId == null || caseComments.getComment() == null) {

			throw new NullPointerException("False request....");

		}

		CaseComments existingCaseComments = null;

		try {

			existingCaseComments = caseCommentRepository.findById(id).get();

			if (existingCaseComments == null) {

				throw new Exception();

			}

			if (!existingCaseComments.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NullPointerException("No such case comments find at here...");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		boolean isAdvocate = false, isUser = false;

		Advocate advocate = null;

		String advocateName = null, advocateUserId = null;

		try {

			advocate = advocateRepository.findByUserId(userId);

			if (advocate == null) {

				throw new Exception();

			}

			advocateUserId = advocate.getUserId();

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		CaseRequest caseRequest = null;

		boolean isRequestedCase = false;

		try {

			caseRequest = caseRequestRepository.findById(caseComments.getCaseId()).get();

			if (caseRequest == null) {

				throw new Exception();

			}

			isRequestedCase = true;

			isUser = caseRequest.getUserId().equals(userId);
			isAdvocate = advocate != null && caseRequest.getRequestedAdvocateId() != null
					&& caseRequest.getRequestedAdvocateId().equals(advocate.getId());

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		Case acceptedCase = null;

		if (!isRequestedCase) {

			try {

				acceptedCase = caseRepository.findById(caseComments.getCaseId()).get();

				if (acceptedCase == null) {

					throw new Exception();

				}

				isUser = acceptedCase.getUserId().equals(userId);
				isAdvocate = advocate != null && acceptedCase.getAdvocateId().equals(advocate.getId());

			} catch (Exception e) {

				throw new NoSuchElementException("No such case find at here...");

			}

		}

		if (!isAdvocate && !isUser) {

			throw new NoSuchElementException("You can comment in only at your cases...");

		}

		caseComments.setId(id);

		caseComments = caseCommentRepository.save(caseComments);

		if (caseComments == null) {

			throw new ArithmeticException("comments are not same...");

		}

		if (acceptedCase != null) {

			User caseUser = userRepository.findById(acceptedCase.getUserId()).get();

			String userFullName = caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName();

			Advocate _advocate = advocateRepository.findById(acceptedCase.getAdvocateId()).get();

			User advocateUser = userRepository.findById(_advocate.getUserId()).get();

			advocateName = advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName();
			advocateUserId = advocateUser.getId();

			String message = "Hi, " + (advocate != null
					? (caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName())
					: (advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName()))
					+ " a new case comment comes into your case....";

			List<String> destinations = new ArrayList<>();

			destinations.add("CaseRelatedPages");
			destinations.add("CaseDetailsPage");

			Map<String, String> map = new HashMap<>();

			map.put("userId", acceptedCase.getUserId());
			map.put("caseId", acceptedCase.getId());
			map.put("caseName", acceptedCase.getCaseName());
			map.put("advocateId", acceptedCase.getAdvocateId());
			map.put("issuedTime", acceptedCase.getIssuedTime().toString());
			map.put("caseLawyer", advocateName);
			map.put("advocateUserId", advocateUserId);
			map.put("userName", userFullName);

			notificationService.sendNotification((advocate != null ? caseUser.getId() : advocateUser.getId()), message,
					destinations, map);

		} else {

			User caseUser = userRepository.findById(caseRequest.getUserId()).get();

			String userFullName = caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName();

			Advocate _advocate = null;

			User advocateUser = null;

			if (caseRequest.getRequestedAdvocateId() != null) {

				_advocate = advocateRepository.findById(caseRequest.getRequestedAdvocateId()).get();

				advocateUser = userRepository.findById(_advocate.getUserId()).get();

				advocateName = advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName();
				advocateUserId = advocateUser.getId();

			}

			String message = "Hi, " + (advocate != null
					? (caseUser.getFullName() == null ? caseUser.getName() : caseUser.getFullName())
					: (advocateUser.getFullName() == null ? advocateUser.getName() : advocateUser.getFullName()))
					+ " a new case comment comes into your case....";

			List<String> destinations = new ArrayList<>();

			destinations.add("CaseRequestRelatedPages");
			destinations.add("CaseRequestDetailsPage");

			Map<String, String> map = new HashMap<>();

			map.put("userId", caseRequest.getUserId());
			map.put("caseId", caseRequest.getId());
			map.put("caseName", caseRequest.getCaseName());
			map.put("advocateId", caseRequest.getRequestedAdvocateId());
			map.put("issuedTime", caseRequest.getRequestDate().toString());
			map.put("caseLawyer", advocateName);
			map.put("advocateUserId", advocateUserId);
			map.put("userName", userFullName);

			if (isAdvocate && isUser) {

				notificationService.sendNotification((advocate != null ? caseUser.getId() : advocateUser.getId()),
						message, destinations, map);

			}

		}

		return caseComments;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findById_' + #id")
	public CaseComments findById(String id) {

		if (id == null) {

			throw new NullPointerException("False request...");

		}

		try {

			CaseComments comments = caseCommentRepository.findById(id).get();

			if (comments == null) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAll'")
	public List<CaseComments> findAll() {

		try {

			List<CaseComments> comments = caseCommentRepository.findAll();

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByCaseId_' + #caseId")
	public List<CaseComments> findByCaseId(String caseId) {

		if (caseId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<CaseComments> comments = caseCommentRepository.findByCaseId(caseId);

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByCasesId_' + #casesId")
	public List<CaseComments> findCaseIdIn(List<String> casesId) {

		if (casesId == null || casesId.isEmpty()) {

			throw new NullPointerException("False request...");

		}

		try {

			List<CaseComments> comments = caseCommentRepository.findByCaseIdIn(casesId);

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByUserId_' + #userId")
	public List<CaseComments> findByUserId(String userId) {

		if (userId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<CaseComments> comments = caseCommentRepository.findByUserId(userId);

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByUsersIdIn_' + #userId")
	public List<CaseComments> findByUserIdIn(List<String> userId) {

		if (userId == null || userId.isEmpty()) {

			throw new NullPointerException("False request...");

		}

		try {

			List<CaseComments> comments = caseCommentRepository.findByUserIdIn(userId);

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByCommentsPrefix_' + #comment")
	public List<CaseComments> findByCommentContainingIgnoreCase(String comment) {

		if (comment == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<CaseComments> comments = caseCommentRepository.findByCommentContainingIgnoreCase(comment);

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findBySendingTimeBefore_' + #sendingTime")
	public List<CaseComments> findBySendingTimeBefore(Instant sendingTime) {

		if (sendingTime == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<CaseComments> comments = caseCommentRepository.findBySendingTimeBefore(sendingTime);

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findBySendingTimeAfter_' + #sendingTime")
	public List<CaseComments> findBySendingTimeAfter(Instant sendingTime) {

		if (sendingTime == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<CaseComments> comments = caseCommentRepository.findBySendingTimeAfter(sendingTime);

			if (comments == null || comments.isEmpty()) {

				throw new Exception();

			}

			return comments;

		} catch (Exception e) {

			throw new NoSuchElementException("No such comments find at here...");

		}
	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "AdvocateRating", allEntries = true),
			@CacheEvict(value = "ClientFeedback", allEntries = true),
			@CacheEvict(value = "PostReaction", allEntries = true),
			@CacheEvict(value = "AppealHearing", allEntries = true),
			@CacheEvict(value = "CaseAppeal", allEntries = true), @CacheEvict(value = "CaseClose", allEntries = true),
			@CacheEvict(value = "CaseJudgement", allEntries = true), @CacheEvict(value = "Case", allEntries = true),
			@CacheEvict(value = "Case", allEntries = true), @CacheEvict(value = "CaseTracking", allEntries = true),
			@CacheEvict(value = "DocumentDraft", allEntries = true), @CacheEvict(value = "Hearing", allEntries = true),
			@CacheEvict(value = "ReadStatus", allEntries = true),
			@CacheEvict(value = "PaymentDetails", allEntries = true) })
	public boolean delete(String id, String userId) {

		if (id == null || userId == null) {

			throw new NullPointerException("False request...");

		}

		CaseComments existingCaseComments = null;

		try {

			existingCaseComments = caseCommentRepository.findById(id).get();

			if (existingCaseComments == null) {

				throw new Exception();

			}

			if (!existingCaseComments.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NullPointerException("No such case comments find at here...");

		}

		long count = caseCommentRepository.count();

		cleaner.removeCaseComment(id);

		return count != caseCommentRepository.count();

	}

}
