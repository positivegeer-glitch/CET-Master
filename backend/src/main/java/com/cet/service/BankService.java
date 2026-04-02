package com.cet.service;

import com.cet.dto.CreateBankRequest;
import com.cet.entity.QuestionBank;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface BankService {
    QuestionBank create(CreateBankRequest req);

    List<QuestionBank> list();

    void importExcel(Long bankId, MultipartFile file);

    /** 删除题库及其关联数据 */
    void deleteBank(Long bankId);
}
