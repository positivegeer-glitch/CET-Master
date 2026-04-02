package com.cet.service;

import java.util.List;

public interface WrongPaperService {
    Long generateForCurrentUser(Long basePaperId, String name, List<String> selectedTypes);
}
