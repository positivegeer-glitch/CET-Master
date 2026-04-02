package com.cet.controller.student;

import com.cet.dto.ApiResponse;
import com.cet.dto.NoteRequest;
import com.cet.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/student/questions")
public class StudentNoteController {

    private final NoteService noteService;

    public StudentNoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/{qid}/note")
    public ApiResponse<Map<String, String>> get(@PathVariable("qid") Long qid) {
        return ApiResponse.ok(Map.of("content", noteService.get(qid)));
    }

    @PutMapping("/{qid}/note")
    public ApiResponse<Void> upsert(@PathVariable("qid") Long qid,
                                   @Valid @RequestBody NoteRequest req) {
        noteService.upsert(qid, req.getContent());
        return ApiResponse.ok();
    }

    @DeleteMapping("/{qid}/note")
    public ApiResponse<Void> delete(@PathVariable("qid") Long qid) {
        noteService.delete(qid);
        return ApiResponse.ok();
    }
}
