package com.cet.service;

public interface NoteService {
    String get(Long questionId);
    void upsert(Long questionId, String content);
    void delete(Long questionId);
}
