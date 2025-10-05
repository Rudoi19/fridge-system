// src/main/java/com/example/fridgesystem/services/impl/ShoppingListServiceImpl.java
package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.models.*;
import com.example.fridgesystem.models.dto.*;
import com.example.fridgesystem.repos.ShoppingListRepository;
import com.example.fridgesystem.repos.UserRepository;
import com.example.fridgesystem.services.ShoppingListService;
import com.example.fridgesystem.services.SmsSender;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ShoppingListServiceImpl implements ShoppingListService {

    private final ShoppingListRepository lists;
    private final UserRepository users;
    private final SmsSender sms;

    public ShoppingListServiceImpl(ShoppingListRepository lists, UserRepository users, SmsSender sms) {
        this.lists = lists; this.users = users; this.sms = sms;
    }

    @Override @Transactional(readOnly = true)
    public List<ShoppingListDto> listMy(Long userId) {
        return lists.findByUser_IdOrderByIdDesc(userId).stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public ShoppingListDto getMy(Long userId, Long listId) {
        return toDto(findMine(userId, listId));
    }

    @Override
    public ShoppingListDto createMy(Long userId, ShoppingListCreateRequest req) {
        Users owner = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found"));

        ShoppingList entity = new ShoppingList();
        entity.setUser(owner);
        entity.setTitle(trimOrNull(req.title()));
        entity.setScheduledAt(req.scheduledAt());
        entity.setItems(mapItems(req.items(), entity));

        return toDto(lists.save(entity));
    }

    @Override
    public ShoppingListDto patchMy(Long userId, Long listId, ShoppingListPatchRequest req) {
        ShoppingList entity = findMine(userId, listId);
        if (req.title() != null) entity.setTitle(trimOrNull(req.title()));
        if (req.scheduledAt() != null) entity.setScheduledAt(req.scheduledAt());
        if (req.items() != null) entity.setItems(mapItems(req.items(), entity));
        return toDto(lists.save(entity));
    }

    @Override
    public void deleteMy(Long userId, Long listId) {
        ShoppingList entity = findMine(userId, listId);
        lists.delete(entity);
    }

    @Override
    public void sendNow(Long userId, Long listId) {
        ShoppingList entity = findMine(userId, listId);
        if (entity.getMessageSentAt() != null) return;

        Users u = entity.getUser();
        if (u.getPhoneNumber() == null || u.getPhoneNumber().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "no_phone");

        String msg = buildMessage(entity);
        sms.send(u.getPhoneNumber(), msg);
        entity.setMessageSentAt(LocalDateTime.now());
        lists.save(entity);
    }

    private ShoppingList findMine(Long userId, Long listId) {
        return lists.findByIdAndUser_Id(listId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "list_not_found"));
    }

    private List<ShoppingListItem> mapItems(List<ShoppingListItemRequest> reqs, ShoppingList parent) {
        List<ShoppingListItem> out = new ArrayList<>();
        if (reqs == null) return out;
        for (var r : reqs) {
            ShoppingListItem it = ShoppingListItem.builder()
                    .list(parent)
                    .name(r.name().trim())
                    .qty(r.qty())
                    .unit(r.unit() == null ? null : r.unit().trim())
                    .build();
            out.add(it);
        }
        return out;
    }

    private String trimOrNull(String s) { return s == null ? null : s.trim(); }

    private ShoppingListDto toDto(ShoppingList l) {
        List<ShoppingListItemDto> items = l.getItems().stream()
                .map(i -> new ShoppingListItemDto(i.getId(), i.getName(), i.getQty(), i.getUnit()))
                .toList();
        return new ShoppingListDto(l.getId(), l.getTitle(), l.getScheduledAt(), l.getMessageSentAt(), items);
    }

    private String buildMessage(ShoppingList l) {
        List<ShoppingListItem> its = l.getItems() == null ? List.of() : l.getItems();
        StringBuilder sb = new StringBuilder("Список покупок:\n");

        int shown = 0, limit = 12;
        for (int i = 0; i < its.size() && shown < limit; i++) {
            var it = its.get(i);
            sb.append(i + 1).append(". ").append(formatItem(it)).append("\n");
            shown++;
        }
        int more = Math.max(0, its.size() - shown);
        if (more > 0) sb.append("+").append(more).append(" ще");
        return sb.toString().trim();
    }

    private String formatItem(ShoppingListItem it) {
        String name = it.getName() == null ? "" : it.getName().trim();
        String qty  = it.getQty() == null ? "" : stripTrailingZeros(it.getQty());
        String unit = it.getUnit() == null ? "" : it.getUnit().trim();

        if (qty.isEmpty() && unit.isEmpty()) return name;
        if (qty.isEmpty()) return (name + " " + unit).trim();

        if (unit.matches("(?iu)^(шт|кг|л|г|гр|мл)$")) {
            return (name + " " + qty + unit).trim();
        }
        return (name + " " + qty + (unit.isEmpty() ? "" : " " + unit)).trim();
    }

    private String stripTrailingZeros(Double d) {
        String s = String.valueOf(d);
        if (s.endsWith(".0")) return s.substring(0, s.length() - 2);
        return s;
    }
}