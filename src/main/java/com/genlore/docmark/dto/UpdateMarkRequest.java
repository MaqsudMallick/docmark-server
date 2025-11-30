 package com.genlore.docmark.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateMarkRequest {
    
    @NotBlank(message = "URL is required")
    private String url;
    
}
