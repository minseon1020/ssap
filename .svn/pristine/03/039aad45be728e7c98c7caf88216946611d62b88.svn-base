package com.future.my.mail;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class EmailAuthService {

    private final JavaMailSender mailSender;

    public EmailAuthService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public String sendVerificationCode(String email) {
        String code = String.format("%06d", new Random().nextInt(999999));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("[SSAP] 회원가입 인증번호");
        message.setText("인증번호: " + code + "\n5분 안에 입력하세요.");

        mailSender.send(message);
        return code;
    }

    public void sendTempPassword(String email, String tempPw) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("[SSAP] 임시 비밀번호 발급 안내");
        message.setText("안녕하세요. SSAP 서비스입니다.\n\n"
                + "귀하의 임시 비밀번호는 [" + tempPw + "] 입니다.\n"
                + "로그인 후 반드시 비밀번호를 변경해 주세요.");

        mailSender.send(message);
    }
}
