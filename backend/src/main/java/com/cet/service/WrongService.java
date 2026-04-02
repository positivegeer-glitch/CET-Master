package com.cet.service;

import com.cet.dto.WrongItem;

import java.util.List;

public interface WrongService {
    List<WrongItem> listForCurrentUser();

    void deleteForCurrentUser(List<Long> wrongIds);
}
