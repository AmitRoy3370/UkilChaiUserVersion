package com.example.demo700.CyclicCleaner;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo700.ENums.CasePayment;
import com.example.demo700.Model.AdminModels.Admin;
import com.example.demo700.Model.AdminModels.AdminJoinRequest;
import com.example.demo700.Model.AdminModels.CenterAdmin;
import com.example.demo700.Model.AdvocateModels.Advocate;
import com.example.demo700.Model.AdvocateModels.AdvocateAdditionalInfo;
import com.example.demo700.Model.AdvocateModels.AdvocateAdditionalInfoJoinRequest;
import com.example.demo700.Model.AdvocateModels.AdvocateDocuments;
import com.example.demo700.Model.AdvocateModels.AdvocateDocumentsJoinRequest;
import com.example.demo700.Model.AdvocateModels.AdvocateJoinRequest;
import com.example.demo700.Model.AdvocateModels.AdvocatePost;
import com.example.demo700.Model.AdvocateModels.AdvocateWorkingExperience;
import com.example.demo700.Model.AdvocateModels.AdvocateWorkingExperienceJoinRequest;
import com.example.demo700.Model.CaseModels.AppealCase;
import com.example.demo700.Model.CaseModels.AppealHearings;
import com.example.demo700.Model.CaseModels.Case;
import com.example.demo700.Model.CaseModels.CaseClose;
import com.example.demo700.Model.CaseModels.CaseComments;
import com.example.demo700.Model.CaseModels.CaseJudgment;
import com.example.demo700.Model.CaseModels.CaseRequest;
import com.example.demo700.Model.CaseModels.CaseTracking;
import com.example.demo700.Model.CaseModels.DocumentDraft;
import com.example.demo700.Model.CaseModels.Hearing;
import com.example.demo700.Model.CaseModels.ReadStatus;
import com.example.demo700.Model.ChatModels.ChatMessage;
import com.example.demo700.Model.ChatModels.Group;
import com.example.demo700.Model.ChatModels.GroupMessage;
import com.example.demo700.Model.ChatModels.ReadableChat;
import com.example.demo700.Model.CopyrightModels.Copyright;
import com.example.demo700.Model.CopyrightModels.CopyrightPayment;
import com.example.demo700.Model.CopyrightModels.CopyrightRegistrationProcess;
import com.example.demo700.Model.LiveLocations.LiveLocationData;
import com.example.demo700.Model.NotificationModel.Notification;
import com.example.demo700.Model.PaymentModels.PaymentDetails;
import com.example.demo700.Model.QNAModels.AnswerQuestion;
import com.example.demo700.Model.QNAModels.AskQuestion;
import com.example.demo700.Model.RJSCModels.RJSC;
import com.example.demo700.Model.RJSCModels.RJSCPayment;
import com.example.demo700.Model.RJSCModels.RJSCRegistrationProcess;
import com.example.demo700.Model.TinModels.Tin;
import com.example.demo700.Model.TinModels.TinRegistrationProcess;
import com.example.demo700.Model.TradeLicenseModels.TradeLicense;
import com.example.demo700.Model.TradeLicenseModels.TradeLicensePayment;
import com.example.demo700.Model.TradeLicenseModels.TradeLicenseRegistrationProcess;
import com.example.demo700.Model.Trademarkmodels.Trademark;
import com.example.demo700.Model.Trademarkmodels.TrademarkPayment;
import com.example.demo700.Model.Trademarkmodels.TrademarkRegistrationProcess;
import com.example.demo700.Model.UserActiveModel.UserActive;
import com.example.demo700.Model.UserModels.AdvocateRating;
import com.example.demo700.Model.UserModels.Capital;
import com.example.demo700.Model.UserModels.ClientFeedback;
import com.example.demo700.Model.UserModels.CompanyContact;
import com.example.demo700.Model.UserModels.CompanyInformation;
import com.example.demo700.Model.UserModels.CompanyRequestPayment;
import com.example.demo700.Model.UserModels.Director;
import com.example.demo700.Model.UserModels.PostReaction;
import com.example.demo700.Model.UserModels.RegistrationProcess;
import com.example.demo700.Model.UserModels.Shareholder;
import com.example.demo700.Model.UserModels.Subscription;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Model.UserModels.UserContactInfo;
import com.example.demo700.Model.UserModels.UserGender;
import com.example.demo700.Model.UserModels.UserLocation;
import com.example.demo700.Model.VatModels.Vat;
import com.example.demo700.Model.VatModels.VatPayment;
import com.example.demo700.Model.VatModels.VatRegistrationProcess;
import com.example.demo700.Repositories.AdminRepositories.AdminJoinRequestRepository;
import com.example.demo700.Repositories.AdminRepositories.AdminRepository;
import com.example.demo700.Repositories.AdminRepositories.CenterAdminRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateAdditionalDocumentsRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateAdditionalInfoJoinRequestRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateDocumentsJoinRequestRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateDocumentsRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateJoinRequestRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateRepositories;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateWorkingExperienceInJoinRequestRepository;
import com.example.demo700.Repositories.AdvocateRepositories.AdvocateWorkingExperienceRepository;
import com.example.demo700.Repositories.AdvocateRepositories.PostRepository;
import com.example.demo700.Repositories.CaseRepositories.AppealHearingRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseAppealRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseCloseRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseCommentRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseJudgementRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseRequestRepository;
import com.example.demo700.Repositories.CaseRepositories.CaseTrackingRepository;
import com.example.demo700.Repositories.CaseRepositories.DocumentDraftRepository;
import com.example.demo700.Repositories.CaseRepositories.HearingRepository;
import com.example.demo700.Repositories.CaseRepositories.ReadStatusRepository;
import com.example.demo700.Repositories.ChatRepositories.ChatMessageRepository;
import com.example.demo700.Repositories.ChatRepositories.GroupMessageRepository;
import com.example.demo700.Repositories.ChatRepositories.GroupRepository;
import com.example.demo700.Repositories.ChatRepositories.ReadableChatRepository;
import com.example.demo700.Repositories.CopyrightRepositories.CopyrightPaymentRepository;
import com.example.demo700.Repositories.CopyrightRepositories.CopyrightRegistrationProcessRepository;
import com.example.demo700.Repositories.CopyrightRepositories.CopyrightRepository;
import com.example.demo700.Repositories.NotificationRepository.NotificationRepository;
import com.example.demo700.Repositories.PaymentRepositories.PaymentDetailsRepository;
import com.example.demo700.Repositories.QNARepositories.AnswerRepository;
import com.example.demo700.Repositories.QNARepositories.QuestionRepository;
import com.example.demo700.Repositories.RJSCRepositories.RJSCPaymentRepository;
import com.example.demo700.Repositories.RJSCRepositories.RJSCRegistrationProcessRepository;
import com.example.demo700.Repositories.RJSCRepositories.RJSCRepository;
import com.example.demo700.Repositories.TinRepositories.TinRegistrationRepository;
import com.example.demo700.Repositories.TinRepositories.TinRepository;
import com.example.demo700.Repositories.TradeLicenseRepository.TradeLicensePaymentRepository;
import com.example.demo700.Repositories.TradeLicenseRepository.TradeLicenseRegistrationProcessRepository;
import com.example.demo700.Repositories.TradeLicenseRepository.TradeLicenseRepository;
import com.example.demo700.Repositories.TrademarkRepositories.TrademarkPaymentRepository;
import com.example.demo700.Repositories.TrademarkRepositories.TrademarkRegistrationProcessRepository;
import com.example.demo700.Repositories.TrademarkRepositories.TrademarkRepository;
import com.example.demo700.Repositories.UserActiveRepositories.UserActiveRepository;
import com.example.demo700.Repositories.UserLiveLocationRepositories.UserLiveLocationRepository;
import com.example.demo700.Repositories.UserRepositories.AdvocateRatingRepository;
import com.example.demo700.Repositories.UserRepositories.CapitalRepository;
import com.example.demo700.Repositories.UserRepositories.ClientFeedbackRepository;
import com.example.demo700.Repositories.UserRepositories.CompanyContactRepository;
import com.example.demo700.Repositories.UserRepositories.CompanyInformationRepository;
import com.example.demo700.Repositories.UserRepositories.CompanyPaymentRepository;
import com.example.demo700.Repositories.UserRepositories.DirectorRepository;
import com.example.demo700.Repositories.UserRepositories.PostReactionRepository;
import com.example.demo700.Repositories.UserRepositories.RegistrationProcessRepository;
import com.example.demo700.Repositories.UserRepositories.ShareholderRepository;
import com.example.demo700.Repositories.UserRepositories.SubscriptionRepository;
import com.example.demo700.Repositories.UserRepositories.UserContactInfoRepository;
import com.example.demo700.Repositories.UserRepositories.UserGenderRepository;
import com.example.demo700.Repositories.UserRepositories.UserLocationRepository;
import com.example.demo700.Repositories.UserRepositories.UserRepository;
import com.example.demo700.Repositories.VatRepositories.VatPaymentRepository;
import com.example.demo700.Repositories.VatRepositories.VatRegistrationProcessRepository;
import com.example.demo700.Repositories.VatRepositories.VatRepository;
import com.example.demo700.Services.RedisService;
import com.example.demo700.Services.UserServices.ImageService;

@Service
public class Cleaner {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserContactInfoRepository userContactInfoRepository;

	@Autowired
	private UserLocationRepository userLocationRepository;

	@Autowired
	private ImageService imageService;

	@Autowired
	private AdvocateJoinRequestRepository advocateJoinRequestRepository;

	@Autowired
	private AdminRepository adminRepository;

	@Autowired
	private CenterAdminRepository centerAdminRepository;

	@Autowired
	private AdvocateRepositories advocateRepository;

	@Autowired
	private AdminJoinRequestRepository adminJoinRequestRepository;

	@Autowired
	private ChatMessageRepository chatMessageRepository;

	@Autowired
	private NotificationRepository notificationRepository;

	@Autowired
	private PostRepository advocatePostRepository;

	@Autowired
	private AdvocateWorkingExperienceRepository advocateWorkingExperienceRepository;

	@Autowired
	private AdvocateWorkingExperienceInJoinRequestRepository advocateWorkingExperienceInJoinRequestRepository;

	@Autowired
	private AdvocateDocumentsRepository advocateDocumentsRepository;

	@Autowired
	private AdvocateDocumentsJoinRequestRepository advocateDocumentsInJoinRequestRepository;

	@Autowired
	private AdvocateAdditionalDocumentsRepository advocateAdditionalInfoRepository;

	@Autowired
	private AdvocateAdditionalInfoJoinRequestRepository advocateAdditionalInfoInJoinRequestRepository;

	@Autowired
	private QuestionRepository questionRepository;

	@Autowired
	private AnswerRepository answerRepository;

	@Autowired
	private AdvocateRatingRepository advocateRatingRepository;

	@Autowired
	private CaseRequestRepository caseRequestRepository;

	@Autowired
	private CaseRepository caseRepository;

	@Autowired
	private CaseAppealRepository caseAppealRepository;

	@Autowired
	private HearingRepository hearingRepository;

	@Autowired
	private AppealHearingRepository appealHearingRepository;

	@Autowired
	private DocumentDraftRepository documentDraftRepository;

	@Autowired
	private CaseJudgementRepository caseJudgmentRepository;

	@Autowired
	private ClientFeedbackRepository clientFeedbackRepository;

	@Autowired
	private PostReactionRepository postReactionRepository;

	@Autowired
	private ReadableChatRepository readableChatRepository;

	@Autowired
	private CaseCloseRepository caseCloseRepository;

	@Autowired
	private PaymentDetailsRepository paymentDetailsRepository;

	@Autowired
	private ReadStatusRepository readStatusRepository;

	@Autowired
	private UserActiveRepository userActiveRepository;

	@Autowired
	private CaseTrackingRepository caseTrackingRepository;

	@Autowired
	private UserLiveLocationRepository userLiveLocationRepository;

	@Autowired
	private UserGenderRepository userGenderRepository;

	@Autowired
	private GroupRepository groupRepository;

	@Autowired
	private GroupMessageRepository groupMessageRepository;

	@Autowired
	private CompanyInformationRepository companyInformationRepository;

	@Autowired
	private DirectorRepository directorRepository;

	@Autowired
	private ShareholderRepository holderRepository;

	@Autowired
	private SubscriptionRepository subscriptionRepository;

	@Autowired
	private CompanyContactRepository contactRepository;

	@Autowired
	private CapitalRepository capitalRepository;

	@Autowired
	private RegistrationProcessRepository processRepository;

	@Autowired
	private CompanyPaymentRepository paymentRepository;

	@Autowired
	private RedisService redisService;

	@Autowired
	private TinRepository tinRepository;

	@Autowired
	private TradeLicenseRepository tradeLicenseRepository;

	@Autowired
	private TradeLicenseRegistrationProcessRepository tradeLicenseRegistrationProcessRepository;

	@Autowired
	private TinRegistrationRepository tinRegistrationProcessRepository;

	@Autowired
	private TradeLicensePaymentRepository tradeLicensePaymentRepository;

	@Autowired
	private TrademarkRepository trademarkRepository;

	@Autowired
	private TrademarkRegistrationProcessRepository trademarkRegistrationProcessRepository;

	@Autowired
	private TrademarkPaymentRepository trademarkPaymentRepository;

	@Autowired
	private CopyrightRepository copyrightRepository;

	@Autowired
	private CopyrightRegistrationProcessRepository copyrightRegistrationProcessRepository;

	@Autowired
	private CopyrightPaymentRepository copyrightPaymentRepository;

	@Autowired
	private VatRepository vatRepository;

	@Autowired
	private VatRegistrationProcessRepository vatRegistrationProcessRepository;

	@Autowired
	private VatPaymentRepository vatPaymentRepository;

	@Autowired
	private RJSCRepository rjscRepository;

	@Autowired
	private RJSCRegistrationProcessRepository rjscRegistrationProcessRepository;

	@Autowired
	private RJSCPaymentRepository rjscPaymentRepository;

	@Autowired
	private CaseCommentRepository caseCommentRepository;

	public void removeUser(String userId) {

		try {

			User user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			long count = userRepository.count();

			userRepository.deleteById(user.getId());

			if (count != userRepository.count()) {

				redisService.clearAllCaches();

				try {

					List<RJSC> list = rjscRepository.findByUserId(userId);

					for (RJSC i : list) {

						removeRJSC(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<RJSCRegistrationProcess> list = rjscRegistrationProcessRepository.findByUserId(userId);

					for (RJSCRegistrationProcess i : list) {

						removeRJSCRegistrationProcess(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<RJSCPayment> list = rjscPaymentRepository.findBySenderUserId(userId);

					for (RJSCPayment i : list) {

						removeRJSCPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Vat> list = vatRepository.findByUserId(userId);

					for (Vat i : list) {

						removeVat(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<VatRegistrationProcess> list = vatRegistrationProcessRepository.findByUserId(userId);

					for (VatRegistrationProcess i : list) {

						removeVatRegistrationProcess(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<VatPayment> list = vatPaymentRepository.findBySenderUserId(userId);

					for (VatPayment i : list) {

						removeVatPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Copyright> list = copyrightRepository.findByUserId(userId);

					for (Copyright i : list) {

						removeCopyright(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<CopyrightPayment> list = copyrightPaymentRepository.findBySenderUserId(userId);

					for (CopyrightPayment i : list) {

						removeCopyrightPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<CopyrightRegistrationProcess> list = copyrightRegistrationProcessRepository
							.findByUserId(userId);

					for (CopyrightRegistrationProcess i : list) {

						removeCopyrightRegistrationProcess(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Trademark> list = trademarkRepository.findByUserId(userId);

					for (Trademark i : list) {

						removeTrademark(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<TrademarkPayment> list = trademarkPaymentRepository.findBySenderUserId(userId);

					for (TrademarkPayment i : list) {

						removeTrademarkPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<TrademarkRegistrationProcess> list = trademarkRegistrationProcessRepository
							.findByUserId(userId);

					for (TrademarkRegistrationProcess i : list) {

						removeTrademarkRegistrationProcess(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<TradeLicense> license = tradeLicenseRepository.findByUserId(userId);

					for (TradeLicense i : license) {

						removeTradeLicense(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<TradeLicenseRegistrationProcess> license = tradeLicenseRegistrationProcessRepository
							.findByUserId(userId);

					for (TradeLicenseRegistrationProcess i : license) {

						removeTradeLicenseRegistrationProcess(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<TradeLicensePayment> license = tradeLicensePaymentRepository.findBySenderUserId(userId);

					for (TradeLicensePayment i : license) {

						removeTradeLicensePayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Tin> list = tinRepository.findByUserId(userId);

					for (Tin tin : list) {

						removeTin(tin.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<CompanyRequestPayment> list = paymentRepository.findBySenderUserId(userId);

					for (CompanyRequestPayment i : list) {

						removeCompanyPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<CompanyInformation> list = companyInformationRepository.findByCreatorId(userId);

					for (CompanyInformation i : list) {

						removeCompanyInformation(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Shareholder> holder = holderRepository.findByUserId(user.getId());

					if (holder == null) {

						throw new Exception();

					}

					for (Shareholder i : holder) {

						removeShareholder(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Director> director = directorRepository.findByUserId(userId);

					if (director == null) {

						throw new Exception();

					}

					for (Director i : director) {

						removeDirector(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Group> list = groupRepository.findByCreatedBy(user.getId());

					if (list.isEmpty()) {

						throw new Exception();

					}

					for (Group i : list) {

						removeGroup(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					UserGender gender = userGenderRepository.findByUserId(user.getId());

					if (gender == null) {

						throw new Exception();

					}

					removeUserGender(gender.getId());

				} catch (Exception e) {

				}

				try {

					LiveLocationData data = userLiveLocationRepository.findByUserId(user.getId());

					if (data != null) {

						removeUserLiveLocation(data.getId());

					}

				} catch (Exception e) {

				}

				try {

					UserActive userActive = userActiveRepository.findByUserId(user.getId());

					if (userActive != null) {

						removeUserActive(userActive.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<PostReaction> list = postReactionRepository.findByUserId(user.getId());

					for (PostReaction i : list) {

						removePostReaction(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<ClientFeedback> list = clientFeedbackRepository.findByUserId(user.getId());

					for (ClientFeedback i : list) {

						removeClientFeedback(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Case> list = caseRepository.findByUserId(user.getId());

					for (Case i : list) {

						removeCase(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<CaseRequest> list = caseRequestRepository.findByUserId(user.getId());

					for (CaseRequest caseRequest : list) {

						removeCaseRequest(caseRequest.getId());

					}

				} catch (Exception e) {

				}

				try {

					imageService.delete(user.getProfileImageId());

				} catch (Exception e) {

				}

				try {

					UserContactInfo userContactInfo = userContactInfoRepository.findByUserId(user.getId());

					if (userContactInfo == null) {

						throw new Exception();

					}

					removeUserContactInfo(userContactInfo.getId());

				} catch (Exception e) {

				}

				try {

					UserLocation userLocation = userLocationRepository.findByUserId(user.getId());

					if (userLocation == null) {

						throw new Exception();

					}

					removeUserLocation(userLocation.getId());

				} catch (Exception e) {

				}

				try {

					AdvocateJoinRequest advocateJoinRequest = advocateJoinRequestRepository.findByUserId(user.getId());

					if (advocateJoinRequest != null) {

						removeAdvocateJoinRequest(advocateJoinRequest.getId());

					}

				} catch (Exception e) {

				}

				try {

					Advocate advocate = advocateRepository.findByUserId(user.getId());

					removeAdvocate(advocate.getId());

				} catch (Exception e) {

				}

				try {

					Admin admin = adminRepository.findByUserId(user.getId());

					if (admin != null) {

						removeAdmin(admin.getId());

					}

				} catch (Exception e) {

				}

				try {

					CenterAdmin centerAdmin = centerAdminRepository.findByUserId(user.getId());

					removeCenterAdmin(centerAdmin.getId());

				} catch (Exception e) {

				}

				try {

					AdminJoinRequest adminJoinRequest = adminJoinRequestRepository.findByUserId(user.getId());

					if (adminJoinRequest != null) {

						removeAdminJoinRequest(adminJoinRequest.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<ChatMessage> list = chatMessageRepository.findByReceiverOrSender(userId, userId);

					for (ChatMessage i : list) {

						removeChatMessage(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Notification> list = notificationRepository.findByUserId(userId);

					for (Notification i : list) {

						removeNotification(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<AskQuestion> list = questionRepository.findByUserId(user.getId());

					for (AskQuestion i : list) {

						removeQuestion(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<AdvocateRating> list = advocateRatingRepository.findByUserId(user.getId());

					for (AdvocateRating i : list) {

						removeAdvocateRating(i.getId());

					}

				} catch (Exception e) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeUserContactInfo(String contactInfoId) {

		try {

			UserContactInfo userContactInfo = userContactInfoRepository.findById(contactInfoId).get();

			if (userContactInfo == null) {

				throw new Exception();

			}

			long count = userContactInfoRepository.count();

			userContactInfoRepository.deleteById(contactInfoId);

			if (count != userContactInfoRepository.count()) {

				// removeUser(userContactInfo.getUserId());

			}

		} catch (Exception e) {

		}

	}

	public void removeUserLocation(String userLocationId) {

		try {

			UserLocation userLocation = userLocationRepository.findById(userLocationId).get();

			if (userLocation == null) {

				throw new Exception();

			}

			long count = userLocationRepository.count();

			userLocationRepository.deleteById(userLocationId);

			if (count != userLocationRepository.count()) {

				// removeUser(userLocation.getUserId());

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateJoinRequest(String advocateJoinRequestId) {

		try {

			long count = advocateJoinRequestRepository.count();

			AdvocateJoinRequest request = advocateJoinRequestRepository.findById(advocateJoinRequestId).get();

			advocateJoinRequestRepository.deleteById(advocateJoinRequestId);

			if (count != advocateJoinRequestRepository.count()) {

				try {

					AdvocateWorkingExperienceJoinRequest workingExperience = advocateWorkingExperienceInJoinRequestRepository
							.findByAdvocateId(advocateJoinRequestId);

					if (workingExperience != null) {

						removeAdvocateWorkingExperienceJoinRequest(workingExperience.getId());

					}

				} catch (Exception e) {

				}

				try {

					AdvocateAdditionalInfoJoinRequest workingExperience = advocateAdditionalInfoInJoinRequestRepository
							.findByAdvocateId(advocateJoinRequestId);

					if (workingExperience != null) {

						removeAdvocateAdditionalInfoJoinRequest(workingExperience.getId());

					}

				} catch (Exception e) {

				}

				try {

					AdvocateDocumentsJoinRequest workingExperience = advocateDocumentsInJoinRequestRepository
							.findByAdvocateId(advocateJoinRequestId);

					if (workingExperience != null) {

						removeAdvocateDocumentsJoinRequest(workingExperience.getId());

					}

				} catch (Exception e) {

				}

				if (!request.getCvHexKey().isEmpty()) {

					imageService.delete(request.getCvHexKey());

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocate(String advocateId) {

		try {

			Advocate advocate = advocateRepository.findById(advocateId).get();

			if (advocate != null) {

				long count = advocateRepository.count();

				advocateRepository.deleteById(advocateId);

				if (count != advocateRepository.count()) {

					try {

						AdvocateWorkingExperience experience = advocateWorkingExperienceRepository
								.findByAdvocateId(advocate.getId());

						if (experience == null) {

							throw new Exception();

						}

						removeAdvocateWorkingExperience(experience.getId());

					} catch (Exception e) {

					}

					try {

						AdvocateDocuments documents = advocateDocumentsRepository.findByAdvocateId(advocate.getId());

						if (documents == null) {

							throw new Exception();

						}

						removeAdvocateDocuments(documents.getId());

					} catch (Exception e) {

					}

					try {

						AdvocateAdditionalInfo info = advocateAdditionalInfoRepository
								.findByAdvocateId(advocate.getId());

						if (info == null) {

							throw new Exception();

						}

						removeAdvocateAdditionalInfo(info.getId());

					} catch (Exception e) {

					}

					try {

						List<RJSCRegistrationProcess> list = rjscRegistrationProcessRepository
								.findByAdvocateId(advocate.getId());

						for (RJSCRegistrationProcess i : list) {

							removeRJSCRegistrationProcess(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<VatRegistrationProcess> list = vatRegistrationProcessRepository
								.findByAdvocateId(advocateId);

						for (VatRegistrationProcess i : list) {

							removeVatRegistrationProcess(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<CopyrightRegistrationProcess> list = copyrightRegistrationProcessRepository
								.findByAdvocateId(advocateId);

						for (CopyrightRegistrationProcess i : list) {

							removeCopyrightRegistrationProcess(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<TradeLicenseRegistrationProcess> license = tradeLicenseRegistrationProcessRepository
								.findByAdvocateId(advocate.getId());

						for (TradeLicenseRegistrationProcess i : license) {

							removeTradeLicenseRegistrationProcess(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<TinRegistrationProcess> process = tinRegistrationProcessRepository
								.findByAdvocateId(advocateId);

						for (TinRegistrationProcess i : process) {

							removeTinRegistrationProcess(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<RegistrationProcess> processes = processRepository.findByAdvocateId(advocateId);

						for (RegistrationProcess i : processes) {

							removeRegistrationProcess(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						LiveLocationData data = userLiveLocationRepository.findByAdvocateId(advocate.getId());

						if (data != null) {

							removeUserLiveLocation(data.getId());

						}

					} catch (Exception e) {

					}

					try {

						if (!advocate.getCvHexKey().isEmpty()) {

							imageService.delete(advocate.getCvHexKey());

						}

					} catch (Exception e) {

					}

					try {

						List<ReadStatus> list = readStatusRepository.findByAdvocateId(advocate.getId());

						if (!list.isEmpty()) {

							for (ReadStatus i : list) {

								try {

									removeReadStatus(i.getId());

								} catch (Exception e) {

								}

							}

						}

					} catch (Exception e) {

					}

					try {

						List<CaseRequest> list = caseRequestRepository.findByRequestedAdvocateId(advocate.getId());

						if (!list.isEmpty()) {

							for (CaseRequest i : list) {

								try {

									i.setRequestedAdvocateId("");
									caseRequestRepository.save(i);

								} catch (Exception e) {

								}

							}

						}

					} catch (Exception e) {

					}

					try {

						CenterAdmin centerAdmin = centerAdminRepository
								.findByAdvocatesContainingIgnoreCase(advocate.getId());

						if (centerAdmin != null) {

							centerAdmin.getAdvocates().remove(advocate.getId());

							centerAdminRepository.save(centerAdmin);

						}

					} catch (Exception e) {

					}

					try {

						List<Case> list = caseRepository.findByAdvocateId(advocate.getId());

						for (Case i : list) {

							removeCase(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<AdvocatePost> list = advocatePostRepository.findByAdvocateId(advocate.getId());

						if (!list.isEmpty()) {

							for (AdvocatePost i : list) {

								removePost(i.getId());

							}

						}

					} catch (Exception e) {

					}

					try {

						List<AnswerQuestion> list = answerRepository.findByAdvocateId(advocate.getId());

						for (AnswerQuestion i : list) {

							removeAnswer(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						try {

							List<AdvocateRating> list = advocateRatingRepository.findByAdvocateId(advocate.getId());

							for (AdvocateRating i : list) {

								removeAdvocateRating(i.getId());

							}

						} catch (Exception e) {

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAdmin(String adminId) {

		try {

			Admin admin = adminRepository.findById(adminId).get();

			if (admin != null) {

				long count = adminRepository.count();

				adminRepository.deleteById(adminId);

				if (count != adminRepository.count()) {

					CenterAdmin centerAdmin = centerAdminRepository.findByAdminsContainingIgnoreCase(admin.getId());

					if (centerAdmin != null) {

						centerAdmin.getAdmins().remove(admin.getId());

						centerAdminRepository.save(centerAdmin);

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCenterAdmin(String centerAdminId) {

		try {

			CenterAdmin centerAdmin = centerAdminRepository.findById(centerAdminId).get();

			if (centerAdmin != null) {

				long count = centerAdminRepository.count();

				centerAdminRepository.deleteById(centerAdminId);

				if (count != centerAdminRepository.count()) {

					try {

						removeUser(centerAdmin.getUserId());

					} catch (Exception e) {

					}

					try {

						List<TinRegistrationProcess> list = tinRegistrationProcessRepository
								.findByCenterAdminId(centerAdminId);

						for (TinRegistrationProcess i : list) {

							removeTinRegistrationProcess(i.getId());

						}

					} catch (Exception e) {

					}

					for (String i : centerAdmin.getAdmins()) {

						removeAdmin(i);

					}

					for (String i : centerAdmin.getAdvocates()) {

						removeAdvocate(i);

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAdminJoinRequest(String adminJoinRequestId) {

		try {

			AdminJoinRequest adminJoinRequest = adminJoinRequestRepository.findById(adminJoinRequestId).get();

			if (adminJoinRequest != null) {

				long count = adminJoinRequestRepository.count();

				adminJoinRequestRepository.deleteById(adminJoinRequestId);

				if (count != adminJoinRequestRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeChatMessage(String id) {

		try {

			ChatMessage chatMessage = chatMessageRepository.findById(id).get();

			if (chatMessage != null) {

				long count = chatMessageRepository.count();

				chatMessageRepository.deleteById(id);

				if (count != chatMessageRepository.count()) {

					try {

						ReadableChat readableChat = readableChatRepository.findByChatId(chatMessage.getId());

						if (readableChat != null) {

							removeReadableChat(readableChat.getId());

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeNotification(String id) {

		try {

			Notification notification = notificationRepository.findById(id).get();

			if (notification != null) {

				long count = notificationRepository.count();

				notificationRepository.deleteById(id);

				if (count != notificationRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removePost(String postId) {

		try {

			AdvocatePost post = advocatePostRepository.findById(postId).get();

			if (post != null) {

				long count = advocatePostRepository.count();

				advocatePostRepository.deleteById(postId);

				if (advocatePostRepository.count() != count) {

					if (post.getAttachmentId() != null) {

						imageService.delete(post.getAttachmentId());

					}

					try {

						List<PostReaction> list = postReactionRepository.findByAdvocatePostId(post.getId());

						for (PostReaction i : list) {

							removePostReaction(i.getId());

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeQuestion(String questionId) {

		try {

			AskQuestion question = questionRepository.findById(questionId).get();

			if (question != null) {

				long count = questionRepository.count();

				questionRepository.deleteById(questionId);

				if (count != questionRepository.count()) {

					if (question.getAttachmentId() != null) {

						imageService.delete(question.getAttachmentId());

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAnswer(String answerId) {

		try {

			AnswerQuestion answer = answerRepository.findById(answerId).get();

			if (answer != null) {

				long count = answerRepository.count();

				answerRepository.deleteById(answerId);

				if (count != answerRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateRating(String advocateRatingId) {

		try {

			AdvocateRating advocateRating = advocateRatingRepository.findById(advocateRatingId).get();

			if (advocateRating != null) {

				long count = advocateRatingRepository.count();

				advocateRatingRepository.deleteById(advocateRatingId);

				if (count != advocateRatingRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCaseRequest(String caseRequestId) {

		try {

			CaseRequest caseRequest = caseRequestRepository.findById(caseRequestId).get();

			if (caseRequest != null) {

				long count = caseRequestRepository.count();

				caseRequestRepository.deleteById(caseRequestId);

				if (count != caseRequestRepository.count()) {

					if (caseRequest.getAttachmentId() != null) {

						for (String i : caseRequest.getAttachmentId()) {

							imageService.delete(i);

						}

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCase(String caseId) {

		try {

			Case acceptedCase = caseRepository.findById(caseId).get();

			if (acceptedCase != null) {

				long count = caseRepository.count();

				caseRepository.deleteById(caseId);

				if (count != caseRepository.count()) {

					try {

						List<CaseComments> list = caseCommentRepository.findByCaseId(caseId);

						if (!list.isEmpty()) {

							List<String> ids = list.stream().map(CaseComments::getId).collect(Collectors.toList());

							caseCommentRepository.deleteAllById(ids);

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					if (acceptedCase.getAttachmentsId() != null) {

						for (String i : acceptedCase.getAttachmentsId()) {

							imageService.delete(i);

						}

					}

					try {

						List<CaseTracking> list = caseTrackingRepository.findByCaseId(acceptedCase.getId());

						if (!list.isEmpty()) {

							for (CaseTracking i : list) {

								try {

									removeCaseTracking(i.getId());

								} catch (Exception e) {

								}

							}

						}

					} catch (Exception e) {

					}

					try {

						List<ReadStatus> list = readStatusRepository.findByCaseId(acceptedCase.getId());

						if (!list.isEmpty()) {

							for (ReadStatus i : list) {

								try {

									removeReadStatus(i.getId());

								} catch (Exception e) {

								}

							}

						}

					} catch (Exception e) {

					}

					try {

						List<PaymentDetails> list = paymentDetailsRepository.findByCaseId(acceptedCase.getId());

						for (PaymentDetails i : list) {

							removePaymentDetails(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						CaseClose caseClose = caseCloseRepository.findByCaseId(acceptedCase.getId());

						if (caseClose != null) {

							removeCaseClose(caseClose.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<ClientFeedback> list = clientFeedbackRepository.findByCaseId(acceptedCase.getId());

						for (ClientFeedback i : list) {

							removeClientFeedback(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						CaseJudgment caseJudgment = caseJudgmentRepository.findByCaseId(acceptedCase.getId());

						if (caseJudgment != null) {

							removeCaseJudgment(caseJudgment.getId());

						}

					} catch (Exception e) {

					}

					try {

						DocumentDraft draft = documentDraftRepository.findByCaseId(acceptedCase.getId());

						if (draft != null) {

							removeDocumentDraft(draft.getId());

						}

					} catch (Exception e) {

					}

					try {

						List<Hearing> list = hearingRepository.findByCaseId(acceptedCase.getId());

						for (Hearing i : list) {

							removeHearing(i.getId());

						}

					} catch (Exception e) {

					}

					try {

						AppealCase appeal = caseAppealRepository.findByCaseId(acceptedCase.getId());

						if (appeal != null) {

							removeCaseAppeal(appeal.getId());

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCaseAppeal(String id) {

		try {

			AppealCase appeal = caseAppealRepository.findById(id).get();

			if (appeal == null) {

				throw new Exception();

			}

			long count = caseAppealRepository.count();

			caseAppealRepository.deleteById(id);

			if (count != caseAppealRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeHearing(String id) {

		try {

			Hearing hearing = hearingRepository.findById(id).get();

			if (hearing != null) {

				long count = hearingRepository.count();

				hearingRepository.deleteById(id);

				if (count != hearingRepository.count()) {

					try {

						List<PaymentDetails> list = paymentDetailsRepository
								.findByCaseIdAndPaymentFor(hearing.getCaseId(), CasePayment.CASE_HEARING_PAYMENT);

						int deletedHearingNumber = (hearing.getHearningNumber() - 1);

						PaymentDetails payment = list.get(deletedHearingNumber);

						long paymentDetailsCount = paymentDetailsRepository.count();

						paymentDetailsRepository.deleteById(payment.getId());

						if (paymentDetailsCount != paymentDetailsRepository.count()) {

						}

					} catch (Exception e) {

					}

					if (hearing.getAttachmentsId() != null) {

						for (String i : hearing.getAttachmentsId()) {

							try {

								imageService.delete(i);

							} catch (Exception e) {

							}

						}

					}

					try {

						AppealHearings appeal = appealHearingRepository.findByHearingId(hearing.getId());

						if (appeal != null) {

							removeAppealHearing(appeal.getId());

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAppealHearing(String id) {

		try {

			AppealHearings appeal = appealHearingRepository.findById(id).get();

			if (appeal != null) {

				long count = appealHearingRepository.count();

				appealHearingRepository.deleteById(id);

				if (count != appealHearingRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeDocumentDraft(String id) {

		try {

			DocumentDraft draft = documentDraftRepository.findById(id).get();

			if (draft == null) {

				throw new Exception();

			}

			long count = documentDraftRepository.count();

			documentDraftRepository.deleteById(id);

			if (count != documentDraftRepository.count()) {

				if (draft.getAttachmentsId() != null) {

					for (String i : draft.getAttachmentsId()) {

						try {

							imageService.delete(i);

						} catch (Exception e) {

						}

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCaseJudgment(String id) {

		try {

			CaseJudgment caseJudgment = caseJudgmentRepository.findById(id).get();

			if (caseJudgment != null) {

				long count = caseJudgmentRepository.count();

				caseJudgmentRepository.deleteById(id);

				if (count != caseJudgmentRepository.count()) {

					if (caseJudgment.getJudgmentAttachmentId() != null) {

						try {

							imageService.delete(caseJudgment.getJudgmentAttachmentId());

						} catch (Exception e) {

						}

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeClientFeedback(String id) {

		try {

			ClientFeedback feedback = clientFeedbackRepository.findById(id).get();

			if (feedback != null) {

				long count = clientFeedbackRepository.count();

				clientFeedbackRepository.deleteById(id);

				if (count != clientFeedbackRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removePostReaction(String id) {

		try {

			PostReaction postReaction = postReactionRepository.findById(id).get();

			if (postReaction != null) {

				long count = postReactionRepository.count();

				postReactionRepository.deleteById(id);

				if (count != postReactionRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeReadableChat(String id) {

		try {

			ReadableChat readableChat = readableChatRepository.findById(id).get();

			if (readableChat != null) {

				long count = readableChatRepository.count();

				readableChatRepository.deleteById(id);

				if (count != readableChatRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCaseClose(String id) {

		try {

			CaseClose caseClose = caseCloseRepository.findById(id).get();

			if (caseClose != null) {

				long count = caseCloseRepository.count();

				caseCloseRepository.deleteById(id);

				if (count != caseCloseRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removePaymentDetails(String id) {

		try {

			PaymentDetails paymentDetails = paymentDetailsRepository.findById(id).get();

			long count = paymentDetailsRepository.count();

			if (paymentDetails != null) {

				paymentDetailsRepository.deleteById(paymentDetails.getId());

				if (count != paymentDetailsRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeUserActive(String id) {

		try {

			UserActive userActive = userActiveRepository.findById(id).get();

			if (userActive != null) {

				long count = userActiveRepository.count();

				userActiveRepository.deleteById(id);

				if (count != userActiveRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeReadStatus(String id) {

		try {

			ReadStatus readStatus = readStatusRepository.findById(id).get();

			if (readStatus != null) {

				long count = readStatusRepository.count();

				readStatusRepository.deleteById(id);

				if (count != readStatusRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCaseTracking(String id) {

		try {

			CaseTracking caseTracking = caseTrackingRepository.findById(id).get();

			if (caseTracking != null) {

				try {

					List<CaseTracking> list = caseTrackingRepository.findByCaseIdAndStageNumberGreaterThan(
							caseTracking.getCaseId(), caseTracking.getStageNumber());

					if (!list.isEmpty()) {

						for (CaseTracking i : list) {

							i.setStageNumber(i.getStageNumber() - 1);
							caseTrackingRepository.save(i);

						}

					}

				} catch (Exception e) {

				}

				long count = caseTrackingRepository.count();

				caseTrackingRepository.deleteById(id);

				if (count != caseTrackingRepository.count()) {

					try {

						if (caseTracking.getCaseStage() == CasePayment.CASE_HEARING_PAYMENT
								|| caseTracking.getCaseStage().equals(CasePayment.CASE_HEARING_PAYMENT)) {

						} else {

							List<PaymentDetails> paymentDetails = paymentDetailsRepository
									.findByCaseIdAndPaymentFor(caseTracking.getCaseId(), caseTracking.getCaseStage());

							if (!paymentDetails.isEmpty()) {

								for (PaymentDetails i : paymentDetails) {

									try {

										removePaymentDetails(i.getId());

									} catch (Exception e) {

									}

								}

							}

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeUserLiveLocation(String id) {

		try {

			LiveLocationData data = userLiveLocationRepository.findById(id).get();

			if (data == null) {

				throw new Exception();

			}

			long count = userLiveLocationRepository.count();

			userLiveLocationRepository.deleteById(id);

			if (count != userLiveLocationRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeUserGender(String id) {

		try {

			UserGender gender = userGenderRepository.findById(id).get();

			if (gender == null) {

				throw new Exception();

			}

			long count = userGenderRepository.count();

			userGenderRepository.deleteById(id);

			if (count != userGenderRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeGroup(String id) {

		try {

			Group group = groupRepository.findById(id).get();

			if (group == null) {

				throw new Exception();

			}

			long count = groupRepository.count();

			groupRepository.deleteById(id);

			if (count != groupRepository.count()) {

				List<GroupMessage> list = groupMessageRepository.findByGroupIdOrderByTimestampAsc(group.getId());

				if (list.isEmpty()) {

					throw new Exception();

				}

				List<String> ids = list.stream().map(GroupMessage::getId).collect(Collectors.toList());

				groupMessageRepository.deleteAllById(ids);

			}

		} catch (Exception e) {

		}

	}

	public void removeGroupMessage(String id) {

		try {

			GroupMessage groupMessage = groupMessageRepository.findById(id).get();

			if (groupMessage == null) {

				throw new Exception();

			}

			long count = groupMessageRepository.count();

			groupMessageRepository.deleteById(id);

			if (count != groupMessageRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeCompanyInformation(String id) {

		try {

			CompanyInformation information = companyInformationRepository.findById(id).get();

			if (information == null) {

				throw new Exception();

			}

			long count = companyInformationRepository.count();

			companyInformationRepository.deleteById(id);

			if (count != companyInformationRepository.count()) {

				try {

					List<CompanyRequestPayment> list = paymentRepository.findByCompanyId(id);

					for (CompanyRequestPayment i : list) {

						removeCompanyPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<RegistrationProcess> process = processRepository.findByCompanyId(id);

					for (RegistrationProcess i : process) {

						removeRegistrationProcess(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Capital> list = capitalRepository.findByCompanyId(id);

					for (Capital i : list) {

						removeCapital(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<CompanyContact> list = contactRepository.findByCompanyId(id);

					for (CompanyContact i : list) {

						removeCompanyContact(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					List<Subscription> list = subscriptionRepository.findByCompanyId(id);

					for (Subscription i : list) {

						removeSubscription(i.getId());

					}

				} catch (Exception e) {

				}

				for (String i : information.getDocuments()) {

					try {

						if (imageService.attachmentExists(i)) {

							imageService.delete(i);

						}

					} catch (Exception e) {

					}

				}

				try {

					List<Shareholder> list = holderRepository.findByShareCompanyId(information.getId());

					for (Shareholder holder : list) {

						Map<String, List<Double>> map = holder.getSharePercentage();

						map.remove(information.getId());

						holder.setSharePercentage(map);

						holderRepository.save(holder);

					}

				} catch (Exception e) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeDirector(String id) {

		try {

			Director director = directorRepository.findById(id).get();

			if (director == null) {

				throw new Exception();

			}

			long count = directorRepository.count();

			directorRepository.deleteById(id);

			if (count != directorRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeShareholder(String id) {

		try {

			Shareholder holder = holderRepository.findById(id).get();

			if (holder == null) {

				throw new Exception();

			}

			long count = holderRepository.count();

			holderRepository.deleteById(holder.getId());

			if (count != holderRepository.count()) {

				if (imageService.attachmentExists(holder.getNid())) {

					imageService.delete(holder.getNid());

				}

				if (imageService.attachmentExists(holder.getTin())) {

					imageService.delete(holder.getTin());

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeSubscription(String id) {

		try {

			Subscription sub = subscriptionRepository.findById(id).get();

			if (sub == null) {

				throw new Exception();

			}

			long count = subscriptionRepository.count();

			subscriptionRepository.deleteById(id);

			if (count != subscriptionRepository.count()) {

				if (imageService.attachmentExists(sub.getSignatureId())) {

					imageService.delete(sub.getSignatureId());

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCompanyContact(String id) {

		try {

			CompanyContact contact = contactRepository.findById(id).get();

			if (contact == null) {

				throw new Exception();

			}

			long count = contactRepository.count();

			contactRepository.deleteById(id);

			if (count != contactRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeCapital(String id) {

		try {

			Capital capital = capitalRepository.findById(id).get();

			if (capital == null) {

				throw new Exception();

			}

			long count = capitalRepository.count();

			capitalRepository.deleteById(id);

			if (count != capitalRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeRegistrationProcess(String id) {

		try {

			RegistrationProcess process = processRepository.findById(id).get();

			if (process == null) {

				throw new Exception();

			}

			long count = processRepository.count();

			processRepository.deleteById(id);

			if (count != processRepository.count()) {

				removeCompanyInformation(process.getCompanyId());

			}

		} catch (Exception e) {

		}

	}

	public void removeCompanyPayment(String id) {

		try {

			CompanyRequestPayment payment = paymentRepository.findById(id).get();

			if (payment == null) {

				throw new Exception();

			}

			long count = paymentRepository.count();

			paymentRepository.deleteById(id);

			if (count != paymentRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeTin(String id) {

		try {

			Tin tin = tinRepository.findById(id).get();

			if (tin != null) {

				long count = tinRepository.count();

				tinRepository.deleteById(id);

				if (tinRepository.count() != count) {

					try {

						for (String i : tin.getDocuments()) {

							try {

								imageService.delete(i);

							} catch (Exception e) {
							}

						}

					} catch (Exception e) {
					}

					try {

						TinRegistrationProcess process = tinRegistrationProcessRepository.findByTinId(id);

						if (process != null) {

							removeTinRegistrationProcess(process.getId());

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeTinRegistrationProcess(String id) {

		try {

			TinRegistrationProcess process = tinRegistrationProcessRepository.findById(id).get();

			if (process == null) {

				throw new Exception();

			}

			long count = tinRegistrationProcessRepository.count();

			tinRegistrationProcessRepository.deleteById(id);

			if (count != tinRegistrationProcessRepository.count()) {

				removeTin(process.getTinId());

			}

		} catch (Exception e) {

		}

	}

	public void removeTradeLicense(String id) {

		try {

			TradeLicense license = tradeLicenseRepository.findById(id).get();

			if (license == null) {

				throw new Exception();

			}

			long count = tradeLicenseRepository.count();

			tradeLicenseRepository.deleteById(id);

			if (count != tradeLicenseRepository.count()) {

				try {

					TradeLicenseRegistrationProcess process = tradeLicenseRegistrationProcessRepository
							.findByTradeLicenseId(id);

					if (process == null) {

						throw new Exception();

					}

					removeTradeLicenseRegistrationProcess(process.getId());

				} catch (Exception e) {

				}

				try {

					for (String i : license.getDocuments()) {

						try {

							imageService.delete(i);

						} catch (Exception e) {
						}

					}

				} catch (Exception e) {
				}

				try {

					List<TradeLicensePayment> list = tradeLicensePaymentRepository.findByTradeLicenseId(id);

					for (TradeLicensePayment i : list) {

						removeTradeLicensePayment(i.getId());

					}

				} catch (Exception e) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeTradeLicenseRegistrationProcess(String id) {

		try {

			TradeLicenseRegistrationProcess process = tradeLicenseRegistrationProcessRepository.findById(id).get();

			if (process == null) {

				throw new Exception();

			}

			long count = tradeLicenseRegistrationProcessRepository.count();

			tradeLicenseRegistrationProcessRepository.deleteById(id);

			if (count != tradeLicenseRegistrationProcessRepository.count()) {

				removeTradeLicense(process.getTradeLicenseId());

			}

		} catch (Exception e) {

		}

	}

	public void removeTradeLicensePayment(String id) {

		try {

			TradeLicensePayment payment = tradeLicensePaymentRepository.findById(id).get();

			if (payment == null) {

				throw new Exception();

			}

			long count = tradeLicensePaymentRepository.count();

			tradeLicensePaymentRepository.deleteById(id);

			if (count != tradeLicensePaymentRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeTrademark(String id) {

		try {

			Trademark trademark = trademarkRepository.findById(id).get();

			if (trademark == null) {

				throw new Exception();

			}

			long count = trademarkRepository.count();

			trademarkRepository.deleteById(id);

			if (count != trademarkRepository.count()) {

				try {

					for (String i : trademark.getDocuments()) {

						try {

							imageService.delete(i);

						} catch (Exception e) {
						}

					}

				} catch (Exception e) {
				}

				try {

					TrademarkRegistrationProcess process = trademarkRegistrationProcessRepository.findByTradeMarkId(id);

					if (process == null) {

						throw new Exception();

					}

					removeTrademarkRegistrationProcess(process.getId());

				} catch (Exception e) {

				}

				try {

					List<TrademarkPayment> list = trademarkPaymentRepository.findByTradeMarkId(id);

					for (TrademarkPayment i : list) {

						removeTrademarkPayment(i.getId());

					}

				} catch (Exception e) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeTrademarkRegistrationProcess(String id) {

		try {

			TrademarkRegistrationProcess process = trademarkRegistrationProcessRepository.findById(id).get();

			if (process == null) {

				throw new Exception();

			}

			long count = trademarkRegistrationProcessRepository.count();

			trademarkRegistrationProcessRepository.deleteById(id);

			if (count != trademarkRegistrationProcessRepository.count()) {

				removeTrademark(process.getTradeMarkId());

			}

		} catch (Exception e) {

		}

	}

	public void removeTrademarkPayment(String id) {

		try {

			TrademarkPayment payment = trademarkPaymentRepository.findById(id).get();

			if (payment == null) {

				throw new Exception();

			}

			long count = trademarkPaymentRepository.count();

			trademarkPaymentRepository.deleteById(id);

			if (count != trademarkPaymentRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeCopyright(String id) {

		try {

			Copyright copyright = copyrightRepository.findById(id).get();

			if (copyright == null) {

				throw new Exception();

			}

			long count = copyrightRepository.count();

			copyrightRepository.deleteById(id);

			if (count != copyrightRepository.count()) {

				try {

					for (String i : copyright.getDocuments()) {

						try {

							imageService.delete(i);

						} catch (Exception e) {

						}

					}

				} catch (Exception e) {

				}

				try {

					List<CopyrightPayment> list = copyrightPaymentRepository.findByCopyrightId(id);

					for (CopyrightPayment i : list) {

						removeCopyrightPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					CopyrightRegistrationProcess process = copyrightRegistrationProcessRepository.findByCopyrightId(id);

					if (process == null) {

						throw new Exception();

					}

					removeCopyrightRegistrationProcess(process.getId());

				} catch (Exception e) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeCopyrightRegistrationProcess(String id) {

		try {

			CopyrightRegistrationProcess process = copyrightRegistrationProcessRepository.findById(id).get();

			if (process == null) {

				throw new Exception();

			}

			long count = copyrightRegistrationProcessRepository.count();

			copyrightRegistrationProcessRepository.deleteById(id);

			if (count != copyrightRegistrationProcessRepository.count()) {

				removeCopyright(process.getCopyrightId());

			}

		} catch (Exception e) {

		}

	}

	public void removeCopyrightPayment(String id) {

		try {

			CopyrightPayment payment = copyrightPaymentRepository.findById(id).get();

			if (payment == null) {

				throw new Exception();

			}

			long count = copyrightPaymentRepository.count();

			copyrightPaymentRepository.deleteById(id);

			if (count != copyrightPaymentRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeVat(String id) {

		try {

			Vat vat = vatRepository.findById(id).get();

			if (vat == null) {

				throw new Exception();

			}

			long count = vatRepository.count();

			vatRepository.deleteById(id);

			if (count != vatRepository.count()) {

				try {

					VatRegistrationProcess process = vatRegistrationProcessRepository.findByVatId(id);

					if (process == null) {

						throw new Exception();

					}

					removeVatRegistrationProcess(process.getId());

				} catch (Exception e) {

				}

				try {

					List<VatPayment> list = vatPaymentRepository.findByVatId(id);

					for (VatPayment i : list) {

						removeVatPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					for (String i : vat.getDocuments()) {

						try {

							imageService.delete(i);

						} catch (Exception e) {

						}

					}

				} catch (Exception e) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeVatRegistrationProcess(String id) {

		try {

			VatRegistrationProcess process = vatRegistrationProcessRepository.findById(id).get();

			if (process == null) {

				throw new Exception();

			}

			long count = vatRegistrationProcessRepository.count();

			vatRegistrationProcessRepository.deleteById(id);

			if (count != vatRegistrationProcessRepository.count()) {

				removeVat(process.getVatId());

			}

		} catch (Exception e) {

		}

	}

	public void removeVatPayment(String id) {

		try {

			VatPayment payment = vatPaymentRepository.findById(id).get();

			if (payment == null) {

				throw new Exception();

			}

			long count = vatPaymentRepository.count();

			vatPaymentRepository.deleteById(id);

			if (count != vatPaymentRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeRJSC(String id) {

		try {

			RJSC rjsc = rjscRepository.findById(id).get();

			if (rjsc == null) {

				throw new Exception();

			}

			long count = rjscRepository.count();

			rjscRepository.deleteById(id);

			if (count != rjscRepository.count()) {

				try {

					List<RJSCPayment> list = rjscPaymentRepository.findByRJSCId(id);

					for (RJSCPayment i : list) {

						removeRJSCPayment(i.getId());

					}

				} catch (Exception e) {

				}

				try {

					RJSCRegistrationProcess process = rjscRegistrationProcessRepository.findByRjscId(id);

					if (process == null) {

						throw new Exception();

					}

					removeRJSCRegistrationProcess(process.getId());

				} catch (Exception e) {

				}

				try {

					for (String i : rjsc.getDocuments()) {

						try {

							imageService.delete(i);

						} catch (Exception e) {

						}

					}

				} catch (Exception e) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeRJSCRegistrationProcess(String id) {

		try {

			RJSCRegistrationProcess process = rjscRegistrationProcessRepository.findById(id).get();

			if (process == null) {

				throw new Exception();

			}

			long count = rjscRegistrationProcessRepository.count();

			rjscRegistrationProcessRepository.deleteById(id);

			if (count != rjscRegistrationProcessRepository.count()) {

				removeRJSC(process.getRjscId());

			}

		} catch (Exception e) {

		}

	}

	public void removeRJSCPayment(String id) {

		try {

			RJSCPayment payment = rjscPaymentRepository.findById(id).get();

			if (payment == null) {

				throw new Exception();

			}

			long count = rjscPaymentRepository.count();

			rjscPaymentRepository.deleteById(id);

			if (count != rjscPaymentRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateWorkingExperience(String id) {

		try {

			AdvocateWorkingExperience advocateWorkingExperience = advocateWorkingExperienceRepository.findById(id)
					.get();

			if (advocateWorkingExperience != null) {

				long count = advocateWorkingExperienceRepository.count();

				advocateWorkingExperienceRepository.deleteById(id);

				if (count != advocateWorkingExperienceRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateDocuments(String id) {

		try {

			AdvocateDocuments documents = advocateDocumentsRepository.findById(id).get();

			if (documents == null) {

				throw new Exception();

			}

			long count = advocateDocumentsRepository.count();

			advocateDocumentsRepository.deleteById(id);

			if (count != advocateDocumentsRepository.count()) {

				List<String> list = documents.getAttachments();

				for (String i : list) {

					try {

						imageService.delete(i);

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateAdditionalInfo(String id) {

		try {

			AdvocateAdditionalInfo info = advocateAdditionalInfoRepository.findById(id).get();

			if (info == null) {

				throw new Exception();

			}

			long count = advocateAdditionalInfoRepository.count();

			advocateAdditionalInfoRepository.deleteById(id);

			if (count != advocateAdditionalInfoRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateWorkingExperienceJoinRequest(String id) {

		try {

			AdvocateWorkingExperienceJoinRequest advocateWorkingExperience = advocateWorkingExperienceInJoinRequestRepository
					.findById(id).get();

			if (advocateWorkingExperience != null) {

				long count = advocateWorkingExperienceInJoinRequestRepository.count();

				advocateWorkingExperienceInJoinRequestRepository.deleteById(id);

				if (count != advocateWorkingExperienceInJoinRequestRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateDocumentsJoinRequest(String id) {

		try {

			AdvocateDocumentsJoinRequest documents = advocateDocumentsInJoinRequestRepository.findById(id).get();

			if (documents == null) {

				throw new Exception();

			}

			long count = advocateDocumentsInJoinRequestRepository.count();

			advocateDocumentsInJoinRequestRepository.deleteById(id);

			if (count != advocateDocumentsInJoinRequestRepository.count()) {

				/*
				 * List<String> list = documents.getAttachments();
				 * 
				 * for (String i : list) {
				 * 
				 * try {
				 * 
				 * imageService.delete(i);
				 * 
				 * } catch (Exception e) {
				 * 
				 * }
				 * 
				 * }
				 */

			}

		} catch (Exception e) {

		}

	}

	public void removeAdvocateAdditionalInfoJoinRequest(String id) {

		try {

			AdvocateAdditionalInfoJoinRequest info = advocateAdditionalInfoInJoinRequestRepository.findById(id).get();

			if (info == null) {

				throw new Exception();

			}

			long count = advocateAdditionalInfoInJoinRequestRepository.count();

			advocateAdditionalInfoInJoinRequestRepository.deleteById(id);

			if (count != advocateAdditionalInfoInJoinRequestRepository.count()) {

			}

		} catch (Exception e) {

		}

	}

	public void removeCaseComment(String id) {

		try {

			CaseComments comments = caseCommentRepository.findById(id).get();

			if (comments == null) {

				throw new Exception();

			}

			long count = caseCommentRepository.count();

			caseCommentRepository.deleteById(id);

			if (count != caseCommentRepository.count()) {

			}

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

	}

}
