package com.example.demo700.Services.AdminServices;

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
import org.springframework.stereotype.Service;

import com.example.demo700.CyclicCleaner.Cleaner;
import com.example.demo700.DTOFiles.AdminJoinRequestDTO;
import com.example.demo700.ENums.AdvocateSpeciality;
import com.example.demo700.ENums.RequestResponse;
import com.example.demo700.Model.AdminModels.Admin;
import com.example.demo700.Model.AdminModels.AdminJoinRequest;
import com.example.demo700.Model.AdminModels.CenterAdmin;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Repositories.AdminRepositories.AdminJoinRequestRepository;
import com.example.demo700.Repositories.AdminRepositories.AdminRepository;
import com.example.demo700.Repositories.AdminRepositories.CenterAdminRepository;
import com.example.demo700.Repositories.UserRepositories.UserRepository;
import com.example.demo700.Services.NotificationServices.NotificationService;

@Service
public class AdminJoinRequestServiceImpl implements AdminJoinRequestService {

	@Autowired
	private AdminRepository adminRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CenterAdminRepository centerAdminRepository;

	@Autowired
	private Cleaner cleaner;

	@Autowired
	private AdminJoinRequestRepository adminJoinRequestRepository;

	@Autowired
	private AdminService adminService;

	@Autowired
	private NotificationService notificationService;

	private static final String cacheValue = "AdminJoinRequest";

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public AdminJoinRequest addAdmin(AdminJoinRequest admin, String userId) {

		if (admin == null || userId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			if (!user.getId().equals(admin.getUserId())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		try {

			Admin _admin = adminRepository.findByUserId(userId);

			if (_admin != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("You already add as an admin...");

		} catch (Exception e) {

		}

		try {

			if (admin.getAdvocateSpeciality() != null) {

				for (AdvocateSpeciality i : admin.getAdvocateSpeciality()) {

					AdvocateSpeciality advocateSpeciality = AdvocateSpeciality.valueOf(i.toString());

					if (advocateSpeciality == null) {

						throw new Exception();

					}

				}

			}

		} catch (Exception e) {

			throw new ArithmeticException("Invalid speciality uploaded at here...");

		}

		try {

			AdminJoinRequest adminJoinRequest = adminJoinRequestRepository.findByUserId(userId);

			if (adminJoinRequest != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("You already requested as an admin...");

		} catch (Exception e) {

		}

		admin = adminJoinRequestRepository.save(admin);

		return admin;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'seeAll'")
	public List<AdminJoinRequestDTO> seeAll() {

		return getAdminJoinRequestResponse(adminJoinRequestRepository.findAll());

	}

	@Override
	@Cacheable(value = cacheValue, key = "#userId")
	public AdminJoinRequestDTO findByUserId(String userId) {

		if (userId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			AdminJoinRequest admin = adminJoinRequestRepository.findByUserId(userId);

			if (admin == null) {

				throw new Exception();

			}

			return getAdminJoinRequestResponse(admin);

		} catch (Exception e) {

			throw new NoSuchElementException("No such admin find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "#advocateSpeciality")
	public List<AdminJoinRequestDTO> findByAdvocateSpecialityContainingIgnoreCase(String advocateSpeciality) {

		if (advocateSpeciality == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<AdminJoinRequest> list = adminJoinRequestRepository
					.findByAdvocateSpecialityContainingIgnoreCase(advocateSpeciality);

			if (list.isEmpty()) {

				throw new Exception();

			}

			return getAdminJoinRequestResponse(list);

		} catch (Exception e) {

			throw new NoSuchElementException("No such admin find at here...");

		}

	}

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public AdminJoinRequest updateAdmin(AdminJoinRequest admin, String userId, String adminId) {

		if (admin == null || userId == null || adminId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			if (!user.getId().equals(admin.getUserId())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		try {

			Admin _admin = adminRepository.findByUserId(userId);

			if (_admin != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("You already add as an admin...");

		} catch (Exception e) {

		}

		try {

			if (admin.getAdvocateSpeciality() != null) {

				for (AdvocateSpeciality i : admin.getAdvocateSpeciality()) {

					AdvocateSpeciality advocateSpeciality = AdvocateSpeciality.valueOf(i.toString());

					if (advocateSpeciality == null) {

						throw new Exception();

					}

				}

			}

		} catch (Exception e) {

			throw new ArithmeticException("Invalid speciality uploaded at here...");

		}

		try {

			AdminJoinRequest adminJoinRequest = adminJoinRequestRepository.findByUserId(userId);

			if (adminJoinRequest != null) {

				if (!adminJoinRequest.getId().equals(adminId)) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("You already requested as an admin...");

		} catch (Exception e) {

		}

		admin.setId(adminId);

		admin = adminJoinRequestRepository.save(admin);

		return admin;
	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Admin", allEntries = true), @CacheEvict(value = "CenterAdmin", allEntries = true), @CacheEvict(value = cacheValue, allEntries = true) })
	public boolean deleteAdmin(String adminId, String userId) {

		if (adminId == null || userId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			AdminJoinRequest admin = adminJoinRequestRepository.findById(adminId).get();

			if (admin == null) {

				throw new ArithmeticException();

			}

			try {

				CenterAdmin centerAdmin = centerAdminRepository.findByUserId(userId);

				if (centerAdmin != null) {

					long count = adminJoinRequestRepository.count();

					cleaner.removeAdminJoinRequest(adminId);

					return adminJoinRequestRepository.count() != count;

				}

			} catch (ArithmeticException e) {

				throw new ArithmeticException("No such admin join request present at here...");

			} catch (Exception e) {

			}

			if (!admin.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException("No such admin find at here...");

		}

		long count = adminJoinRequestRepository.count();

		cleaner.removeAdminJoinRequest(adminId);

		return adminJoinRequestRepository.count() != count;

	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Admin", allEntries = true), @CacheEvict(value = "CenterAdmin", allEntries = true), @CacheEvict(value = cacheValue, allEntries = true) })
	public Admin handleAdminJoinRequest(String userId, String adminJoinRequestId, String response) {

		if (userId == null || adminJoinRequestId == null || response == null) {

			throw new NullPointerException("False request...");

		}

		System.out.println("All value are present...");

		try {

		    System.out.println("Fetching request via id...");

			AdminJoinRequest adminJoinRequest = adminJoinRequestRepository.findById(adminJoinRequestId).get();

			if (adminJoinRequest == null) {

				throw new Exception();

			}

			System.out.println("Fetched via id...");

			if (adminJoinRequest.getUserId().equals(userId)) {

				throw new ArithmeticException();

			}

			System.out.println("No one try to accept ownself as admin...");

		} catch (ArithmeticException e) {

			throw new ArithmeticException("You can't accept yourself as the admin...");

		} catch (Exception e) {

		    System.out.println("error in first try-catch:- " + e);

			throw new NoSuchElementException("No such admin request at here..");

		}

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			CenterAdmin centerAdmin = centerAdminRepository.findByUserId(user.getId());

			if (centerAdmin == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such valid user exist at here...");

		}

		try {

		    System.out.println("Response word checking...");

			RequestResponse requestResponse = RequestResponse.valueOf(response);

			if (requestResponse == null) {

				throw new Exception();

			}

			System.out.println("Response word is correct...");

		} catch (Exception e) {

			throw new ArithmeticException("In valid source request...");

		}

		RequestResponse requestResponse = RequestResponse.valueOf(response);

		AdminJoinRequest _adminJoinRequest = adminJoinRequestRepository.findById(adminJoinRequestId).get();

		User user = userRepository.findById(_adminJoinRequest.getUserId()).get();

		String name = user.getName();
		String requestedUserId = user.getId();

		System.out.println("name:- " + name + ", requested user:- " + requestedUserId);

		if (requestResponse == RequestResponse.ACCEPT) {

			AdminJoinRequest adminJoinRequest = adminJoinRequestRepository.findById(adminJoinRequestId).get();

			Admin admin = new Admin();

			admin.setId(adminJoinRequest.getId());
			admin.setAdvocateSpeciality(adminJoinRequest.getAdvocateSpeciality());
			admin.setUserId(adminJoinRequest.getUserId());

			try {

				admin = adminService.addAdmin(admin, admin.getUserId());

				CenterAdmin centerAdmin = centerAdminRepository.findByUserId(userId);

				if (centerAdmin.getAdmins().isEmpty()) {

					List<String> list = new ArrayList<>();

					list.add(admin.getId());

					centerAdmin.setAdmins(list);

				} else {

					centerAdmin.getAdmins().add(admin.getId());

				}

				centerAdminRepository.save(centerAdmin);

				cleaner.removeAdminJoinRequest(adminJoinRequestId);

				if (admin != null) {

					List<String> destinations = new ArrayList<>();

					destinations.add("ProfilePage");

					Map<String, String> map = new HashMap<>();

					notificationService.sendNotification(requestedUserId, name + " you are accepted as an admin.",
							destinations, map);

				}

				return admin;

			} catch (Exception e) {

				throw new ArithmeticException(e.getMessage());

			}

		} else if (requestResponse == RequestResponse.REJECT || requestResponse == RequestResponse.Delete) {

			cleaner.removeAdminJoinRequest(adminJoinRequestId);

			List<String> destinations = new ArrayList<>();

			destinations.add("ProfilePage");
			destinations.add("SeeMyProfile");

			Map<String, String> map = new HashMap<>();

			notificationService.sendNotification(requestedUserId, name + " you are rejected as an admin.", destinations,
					map);

			//throw new ArithmeticException("Admin join request denied...");

			return null;

		} else {

			throw new ArithmeticException("False request...");

		}

	}

	private ExecutorService executors = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

	private AdminJoinRequestDTO getAdminJoinRequestResponse(AdminJoinRequest request) {

		List<AdminJoinRequest> list = new ArrayList<>();

		list.add(request);

		return getAdminJoinRequestResponse(list).get(0);

	}

	private List<AdminJoinRequestDTO> getAdminJoinRequestResponse(List<AdminJoinRequest> list) {

		List<AdminJoinRequestDTO> responses = new ArrayList<>();

		CompletableFuture<List<String>> allUserIdFuture = CompletableFuture.supplyAsync(() -> list.stream()
				.map(AdminJoinRequest::getUserId).distinct().filter(Objects::nonNull).collect(Collectors.toList()),
				executors);

		CompletableFuture<Map<String, User>> userNameFuture = allUserIdFuture.thenApplyAsync(usersId -> {

			if (usersId.isEmpty()) {

				return new HashMap<>();

			}

			return userRepository.findAllById(usersId).stream()
					.collect(Collectors.toMap(User::getId, Function.identity()));

		}, executors);

		CompletableFuture.allOf(allUserIdFuture, userNameFuture).join();

		List<String> allUserId = allUserIdFuture.join();

		Map<String, User> userMap = userNameFuture.join();

		for (AdminJoinRequest adminJoinRequest : list) {

			try {

				AdminJoinRequestDTO response = new AdminJoinRequestDTO();

				response.setId(adminJoinRequest.getId());
				response.setUserId(adminJoinRequest.getUserId());

				try {

					response.setProfileImageId(userMap.get(adminJoinRequest.getUserId()).getProfileImageId());

				} catch (Exception e) {

				}

				response.setUserName(userMap.get(adminJoinRequest.getUserId()).getName());
				response.setFullName(userMap.get(adminJoinRequest.getUserId()).getFullName());
				response.setAdvocateSpeciality(adminJoinRequest.getAdvocateSpeciality());

				responses.add(response);

			} catch (Exception e) {

			}

		}

		return responses;

	}

}
