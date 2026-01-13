package com.future.my.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface MessageMapper {

    int insert(@Param("senderId") String senderId,
               @Param("receiverId") String receiverId,
               @Param("msgType") String msgType,
               @Param("msgContent") String msgContent);

    int countUnread(@Param("receiverId") String receiverId);

    List<Map<String, Object>> findLatest(@Param("receiverId") String receiverId,
                                         @Param("limit") int limit);

    int markRead(@Param("msgId") String msgId,
                 @Param("receiverId") String receiverId);
    
    // 기존 코드 아래에 추가
    List<Map<String, Object>> findMyNotifications(String userId);
    
    // 기존 코드 아래에 추가
    int markAllRead(String userId);
}
