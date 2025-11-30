package com.genlore.docmark.service;

import com.genlore.docmark.entity.Mark;
import com.genlore.docmark.entity.User;
import com.genlore.docmark.repository.MarkRepository;
import com.genlore.docmark.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MarkService {
    
    private final MarkRepository markRepository;
    private final UserRepository userRepository;
    
    public Mark createMark(String url, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Mark mark = Mark.builder()
                .url(url)
                .user(user)
                .build();
        
        return markRepository.save(mark);
    }
    
    public List<Mark> getMarksByUserId(Long userId) {
        return markRepository.findByUserId(userId);
    }
    
    public Mark getMarkById(Long markId) {
        return markRepository.findById(markId)
                .orElseThrow(() -> new RuntimeException("Mark not found"));
    }
    
    public List<Mark> getAllMarks() {
        return markRepository.findAll();
    }
    
    public Mark updateMark(Long markId, String newUrl, Long userId) {
        Mark mark = markRepository.findById(markId)
                .orElseThrow(() -> new RuntimeException("Mark not found"));
        
        if (!mark.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: Mark does not belong to user");
        }
        
        mark.setUrl(newUrl);
        return markRepository.save(mark);
    }
    
    public void deleteMark(Long markId, Long userId) {
        Mark mark = markRepository.findById(markId)
                .orElseThrow(() -> new RuntimeException("Mark not found"));
        
        if (!mark.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: Mark does not belong to user");
        }
        
        markRepository.delete(mark);
    }
    
    public void deleteAllMarksByUserId(Long userId) {
        List<Mark> marks = markRepository.findByUserId(userId);
        markRepository.deleteAll(marks);
    }
}
