package com.future.my.signup;

import com.future.my.customer.Customer;
import com.future.my.customer.CustomerDao;
import org.springframework.stereotype.Service;

@Service
public class RegisterService {

    private final CustomerDao customerDao;

    public RegisterService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    public boolean isDuplicateEmail(String email) {
        return customerDao.existsByLogId(email);
    }

    public void registerNewUser(RegisterForm form) {
        Customer c = new Customer();
        c.setLogId(form.getEmail()); // 로그인 ID = 이메일
        c.setLogPass(form.getPassword());
        c.setEmail(form.getEmail());
        c.setName(form.getName());
        c.setDelYn("N");
        c.setRoleId(1); // 기본 ROLE 1
        c.setAlpha2(form.getCountry()); // 국가 정보 저장 (Alpha2 코드)

        // phone은 아직 폼에 없으니 null
        customerDao.save(c);
    }
}
