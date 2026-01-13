package com.future.my.login;

import com.future.my.customer.Customer;
import com.future.my.customer.CustomerDao;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final CustomerDao customerDao;

    public LoginService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    public Customer login(String loginId, String password) {
        return customerDao.findActiveCustomerByLogin(loginId, password);
    }
    
    // Security용 추가 : ID로만 사용자 찾기
    public Customer findByLoginId(String loginId) {
        // CustomerDao에 해당 메서드가 구현되어 있어야 합니다.
        return customerDao.findByLoginId(loginId); 
    }
}