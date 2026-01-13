package com.future.my.mapper;

import com.future.my.customer.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CustomerMapper {

        Customer selectActiveCustomerByLogin(
                        @Param("logId") String logId,
                        @Param("logPass") String logPass);

        int countByLogId(@Param("logId") String logId);

        int insertCustomer(Customer customer);

        // 이름 수정
        int updateCustomerName(
                        @Param("customerId") String customerId,
                        @Param("name") String name);

        // 비밀번호 수정
        int updateCustomerPassword(
                        @Param("customerId") String customerId,
                        @Param("logPass") String logPass);

        // 국가 수정
        int updateCustomerCountry(
                        @Param("customerId") String customerId,
                        @Param("alpha2") String alpha2);

        // 프로필 이미지 수정
        int updateProfileImg(
                        @Param("customerId") String customerId,
                        @Param("profileImg") String profileImg);

        // 이메일로 사용자 찾기
        Customer selectCustomerByEmail(@Param("email") String email);

        Customer selectCustomerByLogId(@Param("logId") String logId);

        // 회원 탈퇴 (soft delete)
        int deleteCustomer(@Param("customerId") String customerId);
}
