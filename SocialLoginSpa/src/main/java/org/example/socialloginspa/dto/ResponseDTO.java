package org.example.socialloginspa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
// 공통 API 응답 포맷을 제공하는 제네릭 DTO 클래스
public class ResponseDTO<T> {

    private String error;
    
    private List<T> data;

}
