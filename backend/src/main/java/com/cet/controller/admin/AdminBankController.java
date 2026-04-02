package com.cet.controller.admin;

import com.cet.dto.ApiResponse;
import com.cet.dto.CreateBankRequest;
import com.cet.entity.QuestionBank;
import com.cet.service.BankService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/banks")
public class AdminBankController {

    private final BankService bankService;

    public AdminBankController(BankService bankService) {
        this.bankService = bankService;
    }

    @PostMapping
    public ApiResponse<QuestionBank> create(@Valid @RequestBody CreateBankRequest req) {
        return ApiResponse.ok(bankService.create(req));
    }

    @GetMapping
    public ApiResponse<List<QuestionBank>> list() {
        return ApiResponse.ok(bankService.list());
    }

    @PostMapping("/{bankId}/import-excel")
    public ApiResponse<Void> importExcel(@PathVariable Long bankId,
                                         @RequestParam("file") MultipartFile file) {
        bankService.importExcel(bankId, file);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{bankId}")
    public ApiResponse<Void> delete(@PathVariable Long bankId) {
        bankService.deleteBank(bankId);
        return ApiResponse.ok();
    }
}
