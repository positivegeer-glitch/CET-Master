package com.cet.service;

import com.cet.dto.BindPaperRequest;
import com.cet.dto.PaperListItem;
import com.cet.entity.Paper;

import java.util.List;

public interface PaperService {
    Paper bindAndCreate(BindPaperRequest req);
    List<PaperListItem> listAll();
    List<PaperListItem> listForStudent(String paperType);
    void deleteWrongPaperForCurrentUser(Long paperId);
    Paper getById(Long paperId);
}
