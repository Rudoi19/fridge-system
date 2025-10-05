package com.example.fridgesystem.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expiry_digests", uniqueConstraints = {
        @UniqueConstraint(name = "uq_digest_user_date", columnNames = {"user_id", "for_date"})
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExpiryDigest {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="user_id", nullable=false)
    private Users user;

    @Column(name="for_date", nullable=false)
    private LocalDate forDate; // дата, на яку перевіряли (today+2)

    @Column(name="message", length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable=false)
    private Status status;

    public enum Status { SENT, FAILED }

    @Column(name="sent_at", nullable=false)
    private LocalDateTime sentAt;
}
