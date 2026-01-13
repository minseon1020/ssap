package com.future.my.system;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public class CustSysRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustSysRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CustSysDto> findByCustId(String custId) {

        String sql = """
            SELECT
                CUST_SYS_ID,
                -- 시스템 이름 컬럼이 없어서 화면용으로 조합해서 보여줌
                (NVL(REGION_CODE, '지역미지정') || ' / 패널:' || NVL(PNL_ID,'-') || ' / 인버터:' || NVL(INV_ID,'-')) AS SYSTEM_NAME,
                INSTALL_DATE
            FROM CUST_SYS
            WHERE CUST_ID = ?
              AND (DEL_YN IS NULL OR DEL_YN = 'N')
            ORDER BY INSTALL_DATE DESC NULLS LAST, CUST_SYS_ID DESC
        """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CustSysDto dto = new CustSysDto();
            dto.setCustSysId(rs.getString("CUST_SYS_ID"));
            dto.setSystemName(rs.getString("SYSTEM_NAME"));

            Date d = rs.getDate("INSTALL_DATE");
            dto.setInstallDate(d != null ? d.toLocalDate() : null);

            return dto;
        }, custId);
    }
}
