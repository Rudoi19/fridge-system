package com.example.fridgesystem.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "shopping_list_items", indexes = {
        @Index(name = "idx_items_list", columnList = "list_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShoppingListItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "list_id", nullable = false)
    private ShoppingList list;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "qty")
    private Double qty;

    @Column(name = "unit", length = 16)
    private String unit;
}
