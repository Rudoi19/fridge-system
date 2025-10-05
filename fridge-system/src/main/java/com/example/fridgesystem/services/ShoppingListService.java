package com.example.fridgesystem.services;

import com.example.fridgesystem.models.dto.*;

import java.util.List;

public interface ShoppingListService {
    List<ShoppingListDto> listMy(Long userId);
    ShoppingListDto getMy(Long userId, Long listId);
    ShoppingListDto createMy(Long userId, ShoppingListCreateRequest req);
    ShoppingListDto patchMy(Long userId, Long listId, ShoppingListPatchRequest req);
    void deleteMy(Long userId, Long listId);
    void sendNow(Long userId, Long listId);
}
