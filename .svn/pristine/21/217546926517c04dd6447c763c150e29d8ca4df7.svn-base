package com.future.my.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.future.my.vo.PanelRequestVO;

import java.util.List;
import java.util.Map;

@Mapper
public interface PanelRequestMapper {

    int insert(@Param("userId") String userId,
               @Param("manufacturer") String manufacturer,
               @Param("modelName") String modelName,
               @Param("panelName") String panelName,
               @Param("installAddress") String installAddress);

    List<Map<String, Object>> findAdminList(@Param("q") String q,
                                            @Param("status") String status,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);

    int countAdminList(@Param("q") String q,
                       @Param("status") String status);

    int approve(@Param("requestId") long requestId,
                @Param("adminId") String adminId);

    int reject(@Param("requestId") long requestId,
               @Param("adminId") String adminId,
               @Param("reason") String reason);

    Map<String, Object> findById(@Param("requestId") long requestId);

	List<PanelRequestVO> selectPendingList();
}
