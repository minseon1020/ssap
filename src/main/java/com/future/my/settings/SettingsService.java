package com.future.my.settings;

import com.future.my.customer.Customer;
import com.future.my.customer.CustomerDao;
import org.springframework.stereotype.Service;

@Service
public class SettingsService {

    private final CustomerDao customerDao;

    public SettingsService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    // 현재 비밀번호 검증(로그인ID + 비밀번호로 조회)
    public Customer verifyPassword(String logId, String currentPassword) {
        return customerDao.findActiveCustomerByLogin(logId, currentPassword);
    }

    public void updateProfile(String customerId, String name, String alpha2) {
        customerDao.updateCustomerName(customerId, name);
        customerDao.updateCustomerCountry(customerId, alpha2);
    }

    public void updateProfileImage(String customerId, String profileImg) {
        customerDao.updateProfileImg(customerId, profileImg);
    }

    public void changePassword(String customerId, String newPassword) {
        customerDao.updateCustomerPassword(customerId, newPassword);
    }

    // 회원 탈퇴
    public void withdraw(String customerId) {
        customerDao.deleteCustomer(customerId);
    }
}
