package com.example.demo700.Services.UserServices;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class OtpDeliveryService {

    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${sms.provider:twilio}")
    private String smsProvider;

    @Value("${twilio.account.sid:}")
    private String twilioSid;

    @Value("${twilio.auth.token:}")
    private String twilioToken;

    @Value("${twilio.from:}")
    private String twilioFrom;

    public OtpDeliveryService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ==========================================
    // EMAIL
    // ==========================================
    public boolean sendEmail(String to, String challengeId, String otp) {
        if (to == null || to.isBlank()) return false;
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("Your verification code");
            msg.setText(
                "Your 2FA code is: " + otp + "\n" +
                "Challenge ID: " + challengeId + "\n" +
                "Expires in 5 minutes."
            );
            mailSender.send(msg);
            System.out.println("OTP email sent to " + maskEmail(to));
            return true;
        } catch (Exception e) {
            System.out.println("Email send failed: " + e.getMessage());
            return false;
        }
    }

    // ==========================================
    // SMS
    // ==========================================
    public boolean sendSms(String phone, String challengeId, String otp) {
        if (phone == null || phone.isBlank()) return false;
        try {
            if ("twilio".equalsIgnoreCase(smsProvider)) {
                return sendViaTwilio(phone, challengeId, otp);
            }
            System.out.println("SMS provider not configured; Challenge: " + challengeId + " OTP: " + otp);
            return true;
        } catch (Exception e) {
            System.out.println("SMS send failed: " + e.getMessage());
            return false;
        }
    }

    private boolean sendViaTwilio(String phone, String challengeId, String otp) {
        String toPhone = toE164(phone);
        String fromPhone = toE164(twilioFrom);

        System.out.println("Twilio config -> sid=" + (twilioSid == null || twilioSid.isBlank() ? "MISSING" : "OK")
                + ", token=" + (twilioToken == null || twilioToken.isBlank() ? "MISSING" : "OK")
                + ", from=" + fromPhone
                + ", to=" + toPhone);

        if (twilioSid == null || twilioSid.isBlank()
                || twilioToken == null || twilioToken.isBlank()
                || fromPhone == null || fromPhone.isBlank()) {
            System.out.println("Twilio credentials or FROM number missing");
            return false;
        }

        String url = "https://api.twilio.com/2010-04-01/Accounts/" + twilioSid + "/Messages.json";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(twilioSid, twilioToken);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("To", toPhone);
        form.add("From", fromPhone);
        form.add("Body", "Your 2FA code is " + otp + ". Challenge ID: " + challengeId + ". Expires in 5 minutes.");

        HttpEntity<MultiValueMap<String, String>> req = new HttpEntity<>(form, headers);

        try {
            ResponseEntity<String> resp = restTemplate.postForEntity(url, req, String.class);
            System.out.println("Twilio response: " + resp.getStatusCode() + " " + resp.getBody());
            return resp.getStatusCode().is2xxSuccessful();
        } catch (HttpStatusCodeException ex) {
            System.out.println("Twilio ERROR " + ex.getStatusCode() + " body: " + ex.getResponseBodyAsString());
            return false;
        }
    }

    // Convert local BD numbers like 01760415771 -> +8801760415771
    private String toE164(String raw) {
        if (raw == null) return null;
        String p = raw.replaceAll("[^0-9+]", "");
        if (p.isBlank()) return p;
        if (p.startsWith("+")) return p;
        if (p.startsWith("880")) return "+" + p;
        if (p.startsWith("0")) return "+88" + p;
        return "+880" + p;
    }

    private String maskEmail(String e) {
        int at = e.indexOf('@');
        if (at <= 1) return "***" + e.substring(at);
        return e.charAt(0) + "***" + e.substring(at);
    }
}
