package com.example.fridgesystem.services.impl.schedulers;

import com.example.fridgesystem.models.ShoppingList;
import com.example.fridgesystem.models.ShoppingListItem;
import com.example.fridgesystem.repos.ShoppingListRepository;
import com.example.fridgesystem.services.SmsSender;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
@Component
@RequiredArgsConstructor
public class ShoppingListScheduler {

    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");

    private final ShoppingListRepository lists;
    private final SmsSender sms;

    @Scheduled(cron = "0 * * * * *", zone = "Europe/Kyiv")
    public void processDue() {
        LocalDateTime now = LocalDateTime.now(KYIV);
        List<ShoppingList> due = lists.findByScheduledAtLessThanEqualAndMessageSentAtIsNull(now);
        for (ShoppingList l : due) {
            try {
                String phone = l.getUser().getPhoneNumber();
                if (phone == null || phone.isBlank()) continue;

                String msg = buildMessage(l);
                sms.send(phone, msg);

                l.setMessageSentAt(LocalDateTime.now(KYIV));
                lists.save(l);
            } catch (Exception ignored) { }
        }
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
        Double q = it.getQty();
        String qty  = q == null ? "" : (q % 1 == 0 ? String.valueOf(q.longValue()) : String.valueOf(q));
        String unit = it.getUnit() == null ? "" : it.getUnit().trim();

        if (qty.isEmpty() && unit.isEmpty()) return name;
        if (qty.isEmpty()) return (name + " " + unit).trim();

        if (unit.matches("(?iu)^(шт|кг|л|г|гр|мл)$")) {
            return (name + " " + qty + unit).trim();
        }
        return (name + " " + qty + (unit.isEmpty() ? "" : " " + unit)).trim();
    }
}
