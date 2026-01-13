package com.future.my.controller.panel;

import com.future.my.security.SecurityUtil;
import com.future.my.service.PanelWorkflowService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController // 1. 뷰(HTML)가 아닌 데이터(JSON/Text)를 반환하도록 변경
@RequiredArgsConstructor
public class PanelRequestController {

    private final PanelWorkflowService panelWorkflowService;

    // 2. JSON 데이터를 받기 위한 DTO 내부 클래스 (혹은 별도 파일로 분리 가능)
    @Data
    public static class PanelRequestDto {
        private String manufacturer; // JS의 key값과 일치해야 함
        private String model;        // JS의 key값과 일치해야 함
        // 필요한 경우 추가 필드
    }

    @PostMapping("/panel-requests")
    public ResponseEntity<String> createPanelRequest(@RequestBody PanelRequestDto dto) {
        
        // 3. 로그인 사용자 ID 가져오기
        String userId = SecurityUtil.currentLoginId();

        // 4. 서비스 호출 (DTO에서 데이터 꺼내서 전달)
        // installAddress 등 필수 아닌 값은 null 처리 혹은 JS에서 보내줘야 함
        panelWorkflowService.requestPanel(
                userId, 
                dto.getManufacturer(), 
                dto.getModel(), 
                null, // panelName (JS에서 안 보내면 null)
                null  // installAddress (JS에서 안 보내면 null)
        );

        // 5. 성공 메시지 반환 (JS의 .then(msg => alert(msg)) 부분으로 전달됨)
        return ResponseEntity.ok("패널 등록 요청이 정상적으로 접수되었습니다.");
    }
}