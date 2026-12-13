package com.example.demo700.Services.CaseServices;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.bson.types.ObjectId;

import com.example.demo700.CyclicCleaner.Cleaner;
import com.example.demo700.DTOFiles.CaseListResponseDTO;
import com.example.demo700.DTOFiles.CaseResponse;
import com.example.demo700.ENums.AdvocateSpeciality;
import com.example.demo700.Model.AdminModels.CenterAdmin;
import com.example.demo700.Model.AdvocateModels.Advocate;
import com.example.demo700.Model.CaseModels.Case;
import com.example.demo700.Model.CaseModels.CaseRequest;
import com.example.demo700.Model.CaseModels.CaseTracking;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Repositories.AdminRepositories.CenterAdminRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateRepositories;
import com.example.demo700.Repositories.CaseRepositories.CaseRepository;
import com.example.demo700.Repositories.UserRepositories.UserRepository;
import com.example.demo700.Services.AdvocateServices.AdvocateJoinRequestService;
import com.example.demo700.Services.AdvocateServices.CVUploadService;
import com.example.demo700.Services.UserServices.ImageService;

@Service
public class CaseServiceImpl implements CaseService {

	@Autowired
	private CaseRepository caseRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private AdvocateRepositories advocateRepository;

	@Autowired
	private CenterAdminRepository centerAdminRepository;

	@Autowired
	private Cleaner cleaner;

	@Autowired
	private ImageService fileUpload;

	private static final String cacheValue = "Case";

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "AdvocateRating", allEntries = true),
			@CacheEvict(value = "ClientFeedback", allEntries = true),
			@CacheEvict(value = "PostReaction", allEntries = true),
			@CacheEvict(value = "AppealHearing", allEntries = true),
			@CacheEvict(value = "CaseAppeal", allEntries = true), @CacheEvict(value = "CaseClose", allEntries = true),
			@CacheEvict(value = "CaseJudgement", allEntries = true),
			@CacheEvict(value = "CaseComments", allEntries = true),
			// @CacheEvict(value = "Case", allEntries = true),
			@CacheEvict(value = "CaseTracking", allEntries = true),
			@CacheEvict(value = "DocumentDraft", allEntries = true), @CacheEvict(value = "Hearing", allEntries = true),
			@CacheEvict(value = "ReadStatus", allEntries = true),
			@CacheEvict(value = "PaymentDetails", allEntries = true) })
	public Case updateCase(Case acceptedCase, String userId, String caseRequestId, MultipartFile[] files) {

		if (caseRequestId == null || userId == null || acceptedCase == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Case case1 = caseRepository.findById(caseRequestId).get();

			if (case1 == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

		try {

			Case _caseRequest = caseRepository.findById(caseRequestId).get();

			if (_caseRequest == null) {

				throw new Exception();

			}

			Case oldCase = caseRepository.findByCaseNameIgnoreCase(_caseRequest.getCaseName());

			if (oldCase != null) {

				if (!oldCase.getId().equals(caseRequestId)) {

					if (!oldCase.getId().equals(caseRequestId)) {

						throw new ArithmeticException();

					}
					;

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Case name already exist at here...");

		} catch (Exception e) {

		}

		try {

			User user = userRepository.findById(acceptedCase.getUserId()).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such vaid user find at here....");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			Advocate advocate = advocateRepository.findByUserId(userId);

			if (advocate == null) {

				throw new Exception();

			}

			if (!advocate.getId().equals(acceptedCase.getAdvocateId())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such valid advocate find at here....");

		}

		try {

			List<String> list = new ArrayList<>();

			for (String i : acceptedCase.getAttachmentsId()) {
				if (fileUpload.attachmentExists(i)) {
					list.add(i);
				}

			}

			Case oldCase = caseRepository.findById(caseRequestId).get();

			for (String i : oldCase.getAttachmentsId()) {

				try {

					if (!list.contains(i)) {

						fileUpload.delete(i);

					}

				} catch (Exception e) {

				}

			}

			if (files != null) {

				int index = 0;

				for (MultipartFile file : files) {

					try {

						String id = fileUpload.upload(file);

						if (id != null) {

							list.add(id);

						}

					} catch (Exception e) {

					}

					++index;

				}

			}

			String s[] = new String[list.size()];

			int index = 0;

			for (String i : list) {

				s[index++] = i;

			}

			acceptedCase.setAttachmentId(s);

		} catch (Exception e) {

		}

		acceptedCase.setId(caseRequestId);

		acceptedCase = caseRepository.save(acceptedCase);

		return acceptedCase;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'caseName_' + #caseName")
	public CaseResponse findByCaseNameIgnoreCase(String caseName) {

		if (caseName == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Case acceptedCase = caseRepository.findByCaseNameIgnoreCase(caseName);

			if (acceptedCase == null) {

				throw new Exception();

			}

			return getCaseResponseFromCase(acceptedCase);

		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'caseNamePrefix_' + #caseName")
	public List<CaseResponse> findByCaseNameContainingIgnoreCase(String caseName) {

		if (caseName == null) {

			throw new NullPointerException("False request....");

		}

		List<Case> list = caseRepository.findByCaseNameContainingIgnoreCase(caseName);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		return getCaseResponseFromCaseList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'caseUser_' + #userId")
	public List<CaseResponse> findByUserId(String userId) {

		if (userId == null) {

			throw new NullPointerException("False request....");

		}

		List<Case> list = caseRepository.findByUserId(userId);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		return getCaseResponseFromCaseList(list);

	}

	@Override
	@Cacheable(value = cacheValue, key = "'caseType_' + #caseType")
	public List<CaseResponse> findByCaseType(AdvocateSpeciality caseType) {

		if (caseType == null) {

			throw new NullPointerException("False request....");

		}

		List<Case> list = caseRepository.findByCaseType(caseType);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		return getCaseResponseFromCaseList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'caseAdvocate_' + #advocateId")
	public List<CaseResponse> findByAdvocateId(String advocateId) {

		if (advocateId == null) {

			throw new NullPointerException("False request....");

		}

		List<Case> list = caseRepository.findByAdvocateId(advocateId);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		return getCaseResponseFromCaseList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'caseIssuedTimeAfter_' + #issuedTime")
	public List<CaseResponse> findByIssuedTimeAfter(Instant issuedTime) {

		if (issuedTime == null) {

			throw new NullPointerException("False request....");

		}

		List<Case> list = caseRepository.findByIssuedTimeAfter(issuedTime);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		return getCaseResponseFromCaseList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'caseIssuedTimeBefore_' + #issuedTime")
	public List<CaseResponse> findByIssuedTimeBefore(Instant issuedTime) {

		if (issuedTime == null) {

			throw new NullPointerException("False request....");

		}

		List<Case> list = caseRepository.findByIssuedTimeBefore(issuedTime);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		return getCaseResponseFromCaseList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAll'")
	public List<CaseResponse> findAllCase() {

		List<Case> list = caseRepository.findAll();

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		return getCaseResponseFromCaseList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findById_' + #caseId")
	public CaseResponse findById(String caseId) {

		if (caseId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			return getCaseResponseFromCase(caseRepository.findById(caseId).get());

		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here....");

		}

	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "AdvocateRating", allEntries = true),
			@CacheEvict(value = "ClientFeedback", allEntries = true),
			@CacheEvict(value = "PostReaction", allEntries = true),
			@CacheEvict(value = "AppealHearing", allEntries = true),
			@CacheEvict(value = "CaseAppeal", allEntries = true), @CacheEvict(value = "CaseClose", allEntries = true),
			@CacheEvict(value = "CaseJudgement", allEntries = true),
			@CacheEvict(value = "CaseComments", allEntries = true),
			// @CacheEvict(value = "Case", allEntries = true),
			@CacheEvict(value = "CaseTracking", allEntries = true),
			@CacheEvict(value = "DocumentDraft", allEntries = true), @CacheEvict(value = "Hearing", allEntries = true),
			@CacheEvict(value = "ReadStatus", allEntries = true),
			@CacheEvict(value = "PaymentDetails", allEntries = true) })
	public boolean removeCase(String caseId, String userId) {

		if (caseId == null || userId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Case case1 = caseRepository.findById(caseId).get();

			if (case1 == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			try {

				CenterAdmin centerAdmin = centerAdminRepository.findByUserId(userId);

				if (centerAdmin == null) {

					throw new Exception();

				}

				long count = caseRepository.count();

				cleaner.removeCase(caseId);

				return count != caseRepository.count();

			} catch (Exception e) {

			}

			Case case1 = caseRepository.findById(caseId).get();

			if (case1 == null) {

				throw new Exception();

			}

			Advocate advocate = advocateRepository.findByUserId(user.getId());

			if (advocate == null) {

				if (!case1.getUserId().equals(userId)) {

					throw new Exception();

				}

			}

			if (!case1.getAdvocateId().equals(advocate.getId()) && !case1.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException("No such valid user find at here...");

		}

		long count = caseRepository.count();

		cleaner.removeCase(caseId);

		return count != caseRepository.count();
	}

	private ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

	private CaseResponse getCaseResponseFromCase(Case _case) {

		List<Case> cases = new ArrayList<>();

		cases.add(_case);

		return getCaseResponseFromCaseList(cases).get(0);

	}

	private List<CaseResponse> getCaseResponseFromCaseList(List<Case> cases) {

		List<CaseResponse> responses = new ArrayList<>();

		List<String> allUserId = cases.stream().filter(Objects::nonNull).distinct().map(Case::getUserId)
				.collect(Collectors.toList());

		List<String> getAdvocatesId = cases.stream().filter(Objects::nonNull).distinct().map(Case::getAdvocateId)
				.collect(Collectors.toList());

		List<Advocate> advocates = advocateRepository.findAllById(getAdvocatesId);

		List<String> allAdvocateUserId = advocates.stream().map(Advocate::getUserId).collect(Collectors.toList());

		for (String i : allAdvocateUserId) {

			if (!allUserId.contains(i)) {

				allUserId.add(i);

			}

		}

		CompletableFuture<Map<String, String>> advocateFuture = CompletableFuture
				.supplyAsync(() -> advocates.isEmpty() ? new HashMap<>()
						: advocates.stream().filter(Objects::nonNull).filter(advocate -> advocate.getUserId() != null)
								.collect(Collectors.toMap(Advocate::getId, advocate -> advocate.getUserId(),
										(existing, replacement) -> existing)),
						executor);

		List<User> users = userRepository.findAllById(allUserId);

		CompletableFuture<Map<String, User>> userFuture = CompletableFuture.supplyAsync(() -> users.isEmpty()
				? new HashMap<>()
				: users.stream().filter(Objects::nonNull).collect(
						Collectors.toMap(User::getId, Function.identity(), (existing, replacement) -> existing)),
				executor);

		CompletableFuture.allOf(userFuture, advocateFuture).join();

		Map<String, User> userMap = userFuture.join();
		Map<String, String> advocateMap = advocateFuture.join();

		for (Case _case : cases) {

			try {

				CaseResponse response = new CaseResponse();

				response.setId(_case.getId());
				response.setAdvocateId(_case.getAdvocateId());
				response.setCaseName(_case.getCaseName());
				response.setCaseType(_case.getCaseType());
				response.setIssuedTime(_case.getIssuedTime());
				response.setUserId(_case.getUserId());
				response.setAttachmentsId(_case.getAttachmentsId());
				response.setUserName(userMap.get(_case.getUserId()).getName());
				response.setUserFullName(userMap.get(_case.getUserId()).getFullName());
				response.setAdvocateName(userMap.get(advocateMap.get(_case.getAdvocateId())).getName());
				response.setAdvocateFullName(userMap.get(advocateMap.get(_case.getAdvocateId())).getFullName());
				responses.add(response);

			} catch (Exception e) {

			}

		}

		return responses;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByCaseNameByPaginated_' + #caseName + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public CaseListResponseDTO findByCaseNameContainingIgnoreCase(String caseName, Pageable pageable) {

		if (caseName == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<Case> acceptedCase = caseRepository.findByCaseNameContainingIgnoreCase(caseName, pageable);

			if (acceptedCase == null || !acceptedCase.hasContent()) {

				throw new Exception();

			}

			List<CaseResponse> response = getCaseResponseFromCaseList((acceptedCase.getContent()));

			String nextUrl = null;

			if (acceptedCase.hasNext()) {

				nextUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() + 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			String previousUrl = null;

			if (acceptedCase.hasPrevious()) {

				previousUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() - 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			CaseListResponseDTO dtoResponses = new CaseListResponseDTO(response, acceptedCase.getNumber(),
					acceptedCase.getSize(), acceptedCase.getTotalElements(), nextUrl, previousUrl);

			return dtoResponses;

		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByUserIdByPaginated_' + #userId + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public CaseListResponseDTO findByUserId(String userId, Pageable pageable) {

		if (userId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<Case> acceptedCase = caseRepository.findByUserId(userId, pageable);

			if (acceptedCase == null || !acceptedCase.hasContent()) {

				throw new Exception();

			}

			List<CaseResponse> response = getCaseResponseFromCaseList((acceptedCase.getContent()));

			String nextUrl = null;

			if (acceptedCase.hasNext()) {

				nextUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() + 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			String previousUrl = null;

			if (acceptedCase.hasPrevious()) {

				previousUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() - 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			CaseListResponseDTO dtoResponses = new CaseListResponseDTO(response, acceptedCase.getNumber(),
					acceptedCase.getSize(), acceptedCase.getTotalElements(), nextUrl, previousUrl);

			return dtoResponses;

		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByCaseTypeByPaginated_' + #caseType + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public CaseListResponseDTO findByCaseType(AdvocateSpeciality caseType, Pageable pageable) {

		if (caseType == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<Case> acceptedCase = caseRepository.findByCaseType(caseType, pageable);

			if (acceptedCase == null || !acceptedCase.hasContent()) {

				throw new Exception();

			}

			List<CaseResponse> response = getCaseResponseFromCaseList((acceptedCase.getContent()));

			String nextUrl = null;

			if (acceptedCase.hasNext()) {

				nextUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() + 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			String previousUrl = null;

			if (acceptedCase.hasPrevious()) {

				previousUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() - 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			CaseListResponseDTO dtoResponses = new CaseListResponseDTO(response, acceptedCase.getNumber(),
					acceptedCase.getSize(), acceptedCase.getTotalElements(), nextUrl, previousUrl);

			return dtoResponses;
			
		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByAdvocateIdByPaginated_' + #advocateId + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public CaseListResponseDTO findByAdvocateId(String advocateId, Pageable pageable) {

		if (advocateId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<Case> acceptedCase = caseRepository.findByAdvocateId(advocateId, pageable);

			if (acceptedCase == null || !acceptedCase.hasContent()) {

				throw new Exception();

			}

			List<CaseResponse> response = getCaseResponseFromCaseList((acceptedCase.getContent()));

			String nextUrl = null;

			if (acceptedCase.hasNext()) {

				nextUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() + 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			String previousUrl = null;

			if (acceptedCase.hasPrevious()) {

				previousUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() - 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			CaseListResponseDTO dtoResponses = new CaseListResponseDTO(response, acceptedCase.getNumber(),
					acceptedCase.getSize(), acceptedCase.getTotalElements(), nextUrl, previousUrl);

			return dtoResponses;
			
		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByIssuedTimeAfterByPaginated_' + #issuedTime + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public CaseListResponseDTO findByIssuedTimeAfter(Instant issuedTime, Pageable pageable) {

		if (issuedTime == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<Case> acceptedCase = caseRepository.findByIssuedTimeAfter(issuedTime, pageable);

			if (acceptedCase == null || !acceptedCase.hasContent()) {

				throw new Exception();

			}

			List<CaseResponse> response = getCaseResponseFromCaseList((acceptedCase.getContent()));

			String nextUrl = null;

			if (acceptedCase.hasNext()) {

				nextUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() + 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			String previousUrl = null;

			if (acceptedCase.hasPrevious()) {

				previousUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() - 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			CaseListResponseDTO dtoResponses = new CaseListResponseDTO(response, acceptedCase.getNumber(),
					acceptedCase.getSize(), acceptedCase.getTotalElements(), nextUrl, previousUrl);

			return dtoResponses;
			
		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByIssuedTimeBeforeByPaginated_' + #issuedTime + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public CaseListResponseDTO findByIssuedTimeBefore(Instant issuedTime, Pageable pageable) {

		if (issuedTime == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<Case> acceptedCase = caseRepository.findByIssuedTimeBefore(issuedTime, pageable);

			if (acceptedCase == null || !acceptedCase.hasContent()) {

				throw new Exception();

			}

			List<CaseResponse> response = getCaseResponseFromCaseList((acceptedCase.getContent()));

			String nextUrl = null;

			if (acceptedCase.hasNext()) {

				nextUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() + 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			String previousUrl = null;

			if (acceptedCase.hasPrevious()) {

				previousUrl = ServletUriComponentsBuilder.fromCurrentRequest()
						.replaceQueryParam("page", acceptedCase.getNumber() - 1)
						.replaceQueryParam("size", acceptedCase.getSize()).toString();

			}

			CaseListResponseDTO dtoResponses = new CaseListResponseDTO(response, acceptedCase.getNumber(),
					acceptedCase.getSize(), acceptedCase.getTotalElements(), nextUrl, previousUrl);

			return dtoResponses;
			
		} catch (Exception e) {

			throw new NoSuchElementException("No such case find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAllByPaginated_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public CaseListResponseDTO findAllCase(Pageable pageable) {

		Page<Case> list = caseRepository.findAll(pageable);

		if (list.isEmpty() || !list.hasContent()) {

			throw new NoSuchElementException("No such case find at here...");

		}

		List<CaseResponse> response = getCaseResponseFromCaseList(list.getContent());
	

		String nextUrl = null;

		if (list.hasNext()) {

			nextUrl = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", list.getNumber() + 1)
					.replaceQueryParam("size", list.getSize()).toString();

		}

		String previousUrl = null;

		if (list.hasPrevious()) {

			previousUrl = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", list.getNumber() - 1)
					.replaceQueryParam("size", list.getSize()).toString();

		}

		CaseListResponseDTO dtoResponses = new CaseListResponseDTO(response, list.getNumber(),
				list.getSize(), list.getTotalElements(), nextUrl, previousUrl);

		return dtoResponses;
		
		
	}

}
