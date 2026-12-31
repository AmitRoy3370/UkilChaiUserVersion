package com.example.demo700.Services.QNAServices;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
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

import com.example.demo700.CyclicCleaner.Cleaner;
import com.example.demo700.DTOFiles.AnswerResponse;
import com.example.demo700.DTOFiles.QuestionListResponseDTO;
import com.example.demo700.DTOFiles.QuestionResponse;
import com.example.demo700.ENums.AdvocateSpeciality;
import com.example.demo700.Model.AdminModels.CenterAdmin;
import com.example.demo700.Model.AdvocateModels.Advocate;
import com.example.demo700.Model.QNAModels.AskQuestion;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Repositories.AdminRepositories.CenterAdminRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateRepositories;
import com.example.demo700.Repositories.QNARepositories.QuestionRepository;
import com.example.demo700.Repositories.UserRepositories.UserRepository;
import com.example.demo700.Services.AdvocateServices.PostContentService;
import com.example.demo700.Services.NotificationServices.NotificationService;

@Service
public class QuestionServiceImpl implements QuestionService {

	@Autowired
	private QuestionRepository questionRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private AdvocateRepositories advocateRepository;

	@Autowired
	private CenterAdminRepository centerAdminRepository;

	@Autowired
	private PostContentService postContentService;

	@Autowired
	private AnswerQuestionService answerQuestionService;

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private Cleaner cleaner;

	private static final String cacheValue = "Question";

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Answer", allEntries = true) })
	public AskQuestion AskQuestion(AskQuestion askQuestion, String userId, MultipartFile file) {

		if (askQuestion == null || userId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			if (!askQuestion.getUserId().equals(user.getId())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No Such valid user find at here..");

		}

		try {

			if (file != null && !file.isEmpty()) {

				String postContentId = postContentService.upload(file);
				askQuestion.setAttachmentId(postContentId);

			}

		} catch (Exception e) {

		}

		askQuestion = questionRepository.save(askQuestion);

		if (askQuestion == null) {

			throw new ArithmeticException("Question not added...");

		}

		try {

			List<Advocate> advocates = advocateRepository.findByAdvocateSpeciality(askQuestion.getQuestionType());

			if (advocates != null && !advocates.isEmpty()) {

				List<String> usersId = advocates.stream().map(Advocate::getUserId).collect(Collectors.toList());

				String message = "A new questions comes about the " + askQuestion.getQuestionType();

				List<String> destinations = new ArrayList<>();

				destinations.add("QuestionsPages");
				destinations.add("QuestionTypesPage");

				Map<String, String> map = new HashMap<>();

				map.put("questionsTypes", askQuestion.getQuestionType() + "");

				for (String i : usersId) {

					map.put("advocateUserId", i);
					
					notificationService.sendNotification((i), message, destinations, map);

				}

			}

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		return askQuestion;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAll'")
	public List<QuestionResponse> seeAll() {

		return getQuestionResponseFromQuestionList(questionRepository.findAll());
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByUser_' + #userId")
	public List<QuestionResponse> findByUserId(String userId) {

		if (userId == null) {

			throw new NullPointerException("False request...");

		}

		List<AskQuestion> list = questionRepository.findByUserId(userId);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such question find at here...");

		}

		return getQuestionResponseFromQuestionList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByMessage_' + #keyWord")
	public List<QuestionResponse> findByMessageContainingIgnoreCase(String keyWord) {

		if (keyWord == null) {

			throw new NullPointerException("False request...");

		}

		List<AskQuestion> list = questionRepository.findByMessageContainingIgnoreCase(keyWord);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such question find at here...");

		}

		return getQuestionResponseFromQuestionList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByPostTimeAfter_' + #time")
	public List<QuestionResponse> findByPostTimeAfter(Instant time) {

		if (time == null) {

			throw new NullPointerException("False request...");

		}

		List<AskQuestion> list = questionRepository.findByPostTimeAfter(time);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such question find at here...");

		}

		return getQuestionResponseFromQuestionList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByPostTimeBefore_' + #time")
	public List<QuestionResponse> findByPostTimeBefore(Instant time) {

		if (time == null) {

			throw new NullPointerException("False request...");

		}

		List<AskQuestion> list = questionRepository.findByPostTimeBefore(time);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such question find at here...");

		}

		return getQuestionResponseFromQuestionList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByPostTimeBetween_' + #start + '_' + #end")
	public List<QuestionResponse> findByPostTimeBetween(Instant start, Instant end) {

		if (start == null || end == null) {

			throw new NullPointerException("False request...");

		}

		List<AskQuestion> list = questionRepository.findByPostTimeBetween(start, end);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such question find at here...");

		}

		return getQuestionResponseFromQuestionList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByQuestionType_' + #questionType")
	public List<QuestionResponse> findByQuestionType(AdvocateSpeciality questionType) {

		if (questionType == null) {

			throw new NullPointerException("False request...");

		}

		List<AskQuestion> list = questionRepository.findByQuestionType(questionType);

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such question find at here...");

		}

		return getQuestionResponseFromQuestionList(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByQuestionId_' + #questionId")
	public QuestionResponse findByQuestionId(String questionId) {

		try {

			AskQuestion question = questionRepository.findById(questionId).get();

			if (question == null) {

				throw new Exception();

			}

			return getQuestionResponseFromQuestion(question);

		} catch (Exception e) {

			throw new NoSuchElementException("No such question find at here..");

		}

	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Answer", allEntries = true) })
	public AskQuestion updateQuestion(AskQuestion askQuestion, String userId, String questionId, MultipartFile file) {

		if (askQuestion == null || userId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			AskQuestion question = questionRepository.findById(questionId).get();

			if (question == null) {

				throw new Exception();

			}

			if (!question.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such valid question find at here...");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			if (!askQuestion.getUserId().equals(user.getId())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No Such valid user find at here..");

		}

		try {

			if (file != null && !file.isEmpty()) {

				String postContentId = postContentService.upload(file);
				askQuestion.setAttachmentId(postContentId);

			}

		} catch (Exception e) {

		}

		askQuestion.setId(questionId);

		askQuestion = questionRepository.save(askQuestion);

		if (askQuestion == null) {

			throw new ArithmeticException("Question not added...");

		}

		try {

			List<Advocate> advocates = advocateRepository.findByAdvocateSpeciality(askQuestion.getQuestionType());

			if (advocates != null && !advocates.isEmpty()) {

				List<String> usersId = advocates.stream().map(Advocate::getUserId).collect(Collectors.toList());

				String message = "A new questions comes about the " + askQuestion.getQuestionType();

				List<String> destinations = new ArrayList<>();

				destinations.add("QuestionsPages");
				destinations.add("QuestionTypesPage");

				Map<String, String> map = new HashMap<>();

				map.put("questionsTypes", askQuestion.getQuestionType() + "");

				for (String i : usersId) {

					map.put("advocateUserId", i);
					
					notificationService.sendNotification((i), message, destinations, map);

				}

			}

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		return askQuestion;
	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Answer", allEntries = true) })
	public boolean removeQuestion(String userId, String questionId) {

		if (userId == null || questionId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			AskQuestion question = questionRepository.findById(questionId).get();

			if (question == null) {

				throw new Exception();

			}

			try {

				CenterAdmin centerAdmin = centerAdminRepository.findByUserId(userId);

				if (centerAdmin == null) {

					throw new Exception();

				}

				long count = questionRepository.count();

				cleaner.removeQuestion(questionId);

				return count != questionRepository.count();

			} catch (Exception e) {

			}

			if (!question.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such valid user find it to delete the question...");

		}

		long count = questionRepository.count();

		cleaner.removeQuestion(questionId);

		return count != questionRepository.count();
	}

	private ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

	private QuestionResponse getQuestionResponseFromQuestion(AskQuestion question) {

		List<AskQuestion> list = new ArrayList<>();

		list.add(question);

		return getQuestionResponseFromQuestionList(list).get(0);

	}

	private List<QuestionResponse> getQuestionResponseFromQuestionList(List<AskQuestion> questions) {

		List<QuestionResponse> responses = new ArrayList<>();

		CompletableFuture<Map<String, User>> userFuture = CompletableFuture.supplyAsync(() -> {

			List<User> users = userRepository.findAll();

			if (users == null || users.isEmpty()) {

				return new HashMap<String, User>();

			}

			return users.stream().filter(Objects::nonNull).filter(user -> user.getId() != null)
					.collect(Collectors.toMap(User::getId, Function.identity(), (existing, replacement) -> existing));

		}, executor);

		List<String> allQuestionId = questions.stream().map(AskQuestion::getId).collect(Collectors.toList());

		List<AnswerResponse> answers = answerQuestionService.findByQuestionIdIn(allQuestionId);

		CompletableFuture<Map<String, List<AnswerResponse>>> answerFuture = CompletableFuture.supplyAsync(() -> {

			if (answers == null || answers.isEmpty()) {

				return new HashMap<String, List<AnswerResponse>>();

			}

			return answers.stream().filter(Objects::nonNull)
					.filter(answerResponse -> answerResponse.getQuestionId() != null)
					.collect(Collectors.groupingBy(AnswerResponse::getQuestionId, HashMap::new, Collectors.toList()));

		}, executor);

		CompletableFuture.allOf(userFuture, answerFuture).join();

		Map<String, User> userMap = userFuture.join();
		Map<String, List<AnswerResponse>> answerMap = answerFuture.join();

		for (AskQuestion question : questions) {

			try {

				QuestionResponse response = new QuestionResponse();

				try {

					response.setId(question.getId());

					try {

						response.setMessage(question.getMessage());

					} catch (Exception e) {

					}

					response.setPostTime(question.getPostTime());

					try {

						response.setAttachmentId(question.getAttachmentId());

					} catch (Exception e) {

					}

					try {

						response.setQuestionType(question.getQuestionType());

					} catch (Exception e) {

					}

					try {

						response.setUserId(question.getUserId());
						response.setUserName(userMap.get(question.getUserId()).getName());

						response.setFullName(userMap.get(question.getUserId()).getFullName());

					} catch (Exception e) {

					}

					try {

						response.setAnswers(answerMap.get(question.getId()));

					} catch (Exception e) {

					}

				} catch (Exception e) {

				}

				responses.add(response);

			} catch (Exception e) {

			}

		}

		return responses;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAllPaginated_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public QuestionListResponseDTO seeAll(Pageable pageable) {

		Page<AskQuestion> questions = questionRepository.findAll(pageable);

		if (questions.isEmpty() || !questions.hasContent()) {

			throw new NoSuchElementException("No such qna find at here...");

		}

		List<QuestionResponse> list = getQuestionResponseFromQuestionList(questions.getContent());

		String nextPage = null;

		if (questions.hasNext()) {

			nextPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() + 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		String previousPage = null;

		if (questions.hasPrevious()) {

			previousPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() - 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		QuestionListResponseDTO responseDTO = new QuestionListResponseDTO(list, questions.getNumber(),
				questions.getSize(), questions.getTotalElements(), nextPage, previousPage);

		return responseDTO;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByUserIdPaginated_' + #userId + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public QuestionListResponseDTO findByUserId(String userId, Pageable pageable) {

		if (userId == null) {

			throw new NullPointerException("False request...");

		}

		Page<AskQuestion> questions = questionRepository.findByUserId(userId, pageable);

		if (questions.isEmpty() || !questions.hasContent()) {

			throw new NoSuchElementException("No such qna find at here...");

		}

		List<QuestionResponse> list = getQuestionResponseFromQuestionList(questions.getContent());

		String nextPage = null;

		if (questions.hasNext()) {

			nextPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() + 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		String previousPage = null;

		if (questions.hasPrevious()) {

			previousPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() - 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		QuestionListResponseDTO responseDTO = new QuestionListResponseDTO(list, questions.getNumber(),
				questions.getSize(), questions.getTotalElements(), nextPage, previousPage);

		return responseDTO;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByKeywordPaginated_' + #keyWord + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public QuestionListResponseDTO findByMessageContainingIgnoreCase(String keyWord, Pageable pageable) {

		if (keyWord == null) {

			throw new NullPointerException("False request...");

		}

		Page<AskQuestion> questions = questionRepository.findByMessageContainingIgnoreCase(keyWord, pageable);

		if (questions.isEmpty() || !questions.hasContent()) {

			throw new NoSuchElementException("No such qna find at here...");

		}

		List<QuestionResponse> list = getQuestionResponseFromQuestionList(questions.getContent());

		String nextPage = null;

		if (questions.hasNext()) {

			nextPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() + 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		String previousPage = null;

		if (questions.hasPrevious()) {

			previousPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() - 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		QuestionListResponseDTO responseDTO = new QuestionListResponseDTO(list, questions.getNumber(),
				questions.getSize(), questions.getTotalElements(), nextPage, previousPage);

		return responseDTO;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByPostTimeAfterPaginated_' + #time + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public QuestionListResponseDTO findByPostTimeAfter(Instant time, Pageable pageable) {

		if (time == null) {

			throw new NullPointerException("False request...");

		}

		Page<AskQuestion> questions = questionRepository.findByPostTimeAfter(time, pageable);

		if (questions.isEmpty() || !questions.hasContent()) {

			throw new NoSuchElementException("No such qna find at here...");

		}

		List<QuestionResponse> list = getQuestionResponseFromQuestionList(questions.getContent());

		String nextPage = null;

		if (questions.hasNext()) {

			nextPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() + 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		String previousPage = null;

		if (questions.hasPrevious()) {

			previousPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() - 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		QuestionListResponseDTO responseDTO = new QuestionListResponseDTO(list, questions.getNumber(),
				questions.getSize(), questions.getTotalElements(), nextPage, previousPage);

		return responseDTO;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByPostTimeBeforePaginated_' + #time + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public QuestionListResponseDTO findByPostTimeBefore(Instant time, Pageable pageable) {

		if (time == null) {

			throw new NullPointerException("False request...");

		}

		Page<AskQuestion> questions = questionRepository.findByPostTimeBefore(time, pageable);

		if (questions.isEmpty() || !questions.hasContent()) {

			throw new NoSuchElementException("No such qna find at here...");

		}

		List<QuestionResponse> list = getQuestionResponseFromQuestionList(questions.getContent());

		String nextPage = null;

		if (questions.hasNext()) {

			nextPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() + 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		String previousPage = null;

		if (questions.hasPrevious()) {

			previousPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() - 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		QuestionListResponseDTO responseDTO = new QuestionListResponseDTO(list, questions.getNumber(),
				questions.getSize(), questions.getTotalElements(), nextPage, previousPage);

		return responseDTO;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByPostTimeBetweenPaginated_' + #start + #end + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public QuestionListResponseDTO findByPostTimeBetween(Instant start, Instant end, Pageable pageable) {

		if (start == null || end == null) {

			throw new NullPointerException("False request...");

		}

		Page<AskQuestion> questions = questionRepository.findByPostTimeBetween(start, end, pageable);

		if (questions.isEmpty() || !questions.hasContent()) {

			throw new NoSuchElementException("No such qna find at here...");

		}

		List<QuestionResponse> list = getQuestionResponseFromQuestionList(questions.getContent());

		String nextPage = null;

		if (questions.hasNext()) {

			nextPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() + 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		String previousPage = null;

		if (questions.hasPrevious()) {

			previousPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() - 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		QuestionListResponseDTO responseDTO = new QuestionListResponseDTO(list, questions.getNumber(),
				questions.getSize(), questions.getTotalElements(), nextPage, previousPage);

		return responseDTO;

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByQuestionTypePaginated_' + #questionType + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort")
	public QuestionListResponseDTO findByQuestionType(AdvocateSpeciality questionType, Pageable pageable) {

		if (questionType == null) {

			throw new NullPointerException("False request...");

		}

		Page<AskQuestion> questions = questionRepository.findByQuestionType(questionType, pageable);

		if (questions.isEmpty() || !questions.hasContent()) {

			throw new NoSuchElementException("No such qna find at here...");

		}

		List<QuestionResponse> list = getQuestionResponseFromQuestionList(questions.getContent());

		String nextPage = null;

		if (questions.hasNext()) {

			nextPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() + 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		String previousPage = null;

		if (questions.hasPrevious()) {

			previousPage = ServletUriComponentsBuilder.fromCurrentRequest()
					.replaceQueryParam("page", questions.getNumber() - 1).replaceQueryParam("size", questions.getSize())
					.toString();

		}

		QuestionListResponseDTO responseDTO = new QuestionListResponseDTO(list, questions.getNumber(),
				questions.getSize(), questions.getTotalElements(), nextPage, previousPage);

		return responseDTO;

	}

}
