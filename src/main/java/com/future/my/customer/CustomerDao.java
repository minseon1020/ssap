package com.future.my.customer;

import com.future.my.mapper.CustomerMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerDao {

    private final CustomerMapper customerMapper;

    public CustomerDao(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    // 로그인
    public Customer findActiveCustomerByLogin(String logId, String logPass) {
        return customerMapper.selectActiveCustomerByLogin(logId, logPass);
    }

    // 회원가입 중복 체크
    public boolean existsByLogId(String logId) {
        return customerMapper.countByLogId(logId) > 0;
    }

    // 회원가입 저장
    public void save(Customer customer) {
        if (customer.getRoleId() == null) {
            customer.setRoleId(1);
        }
        customerMapper.insertCustomer(customer);
    }

    // 이름 변경
    public void updateCustomerName(String customerId, String name) {
        customerMapper.updateCustomerName(customerId, name);
    }

    // 비밀번호 변경
    public void updateCustomerPassword(String customerId, String newPassword) {
        customerMapper.updateCustomerPassword(customerId, newPassword);
    }

    // 국가 변경
    public void updateCustomerCountry(String customerId, String alpha2) {
        customerMapper.updateCustomerCountry(customerId, alpha2);
    }

    // 프로필 이미지 변경
    public void updateProfileImg(String customerId, String profileImg) {
        customerMapper.updateProfileImg(customerId, profileImg);
    }

    public Customer findByLoginId(String loginId) {
        // mapper로 DB에서 logId로 사용자 조회
        return customerMapper.selectCustomerByLogId(loginId);
    }

    // 회원 탈퇴
    public void deleteCustomer(String customerId) {
        customerMapper.deleteCustomer(customerId);
    }
}
