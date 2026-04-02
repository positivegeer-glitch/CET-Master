package com.cet.service;

import com.cet.dto.AttemptDetailResponse;
import com.cet.dto.SaveAnswerRequest;
import com.cet.dto.StartAttemptRequest;
import com.cet.dto.SubmitResponse;

public interface AttemptService {
    Long start(StartAttemptRequest req);
    AttemptDetailResponse detail(Long attemptId);
    void saveAnswer(Long attemptId, SaveAnswerRequest req);
    SubmitResponse submit(Long attemptId);
    void setSelfScore(Long attemptId, int subjectiveScore);
    void resetPracticeAttempt(Long attemptId);
}
