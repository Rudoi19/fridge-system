package com.example.fridgesystem.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shopping_lists", indexes = {
        @Index(name = "idx_shopping_user", columnList = "user_id"),
        @Index(name = "idx_shopping_scheduled", columnList = "scheduled_at"),
        @Index(name = "idx_shopping_sent", columnList = "message_sent_at")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShoppingList {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(name = "title", length = 160)
    private String title;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "message_sent_at")
    private LocalDateTime messageSentAt;

    @OneToMany(mappedBy = "list", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ShoppingListItem> items = new ArrayList<>();

    public void setItems(List<ShoppingListItem> items) {
        this.items.clear();
        if (items != null) {
            items.forEach(i -> i.setList(this));
            this.items.addAll(items);
        }
    }
}