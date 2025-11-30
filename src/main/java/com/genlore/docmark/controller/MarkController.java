package com.genlore.docmark.controller;

import com.genlore.docmark.dto.CreateMarkRequest;
import com.genlore.docmark.dto.MarkResponse;
import com.genlore.docmark.dto.UpdateMarkRequest;
import com.genlore.docmark.entity.Mark;
import com.genlore.docmark.entity.User;
import com.genlore.docmark.service.MarkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/marks")
@RequiredArgsConstructor
public class MarkController {
    
    private final MarkService markService;
    
    @PostMapping
    public ResponseEntity<MarkResponse> createMark(
            @Valid @RequestBody CreateMarkRequest request,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        Mark mark = markService.createMark(request.getUrl(), user.getId());
        
        MarkResponse response = MarkResponse.builder()
                .id(mark.getId())
                .url(mark.getUrl())
                .userId(mark.getUser().getId())
                .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<List<MarkResponse>> getMyMarks(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<Mark> marks = markService.getMarksByUserId(user.getId());
        
        List<MarkResponse> responses = marks.stream()
                .map(mark -> MarkResponse.builder()
                        .id(mark.getId())
                        .url(mark.getUrl())
                        .userId(mark.getUser().getId())
                        .build())
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<MarkResponse> getMarkById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        Mark mark = markService.getMarkById(id);
        
        if (!mark.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        MarkResponse response = MarkResponse.builder()
                .id(mark.getId())
                .url(mark.getUrl())
                .userId(mark.getUser().getId())
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<MarkResponse> updateMark(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMarkRequest request,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        Mark mark = markService.updateMark(id, request.getUrl(), user.getId());
        
        MarkResponse response = MarkResponse.builder()
                .id(mark.getId())
                .url(mark.getUrl())
                .userId(mark.getUser().getId())
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMark(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        markService.deleteMark(id, user.getId());
        return ResponseEntity.noContent().build();
    }
    
    // Delete all marks for the authenticated user
    @DeleteMapping
    public ResponseEntity<Void> deleteAllMarks(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        markService.deleteAllMarksByUserId(user.getId());
        return ResponseEntity.noContent().build();
    }
}
