package com.sangyunpark99.brokerserver.engine.journal;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "journal")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JournalEntity implements Persistable<Long> {

    @Id
    private Long sequence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JournalType type;

    @Column(nullable = false)
    private String orderId;

    private String symbol;

    private String orderType;

    private Long price;

    private Integer count;

    @Transient
    private boolean isNew = true;

    private JournalEntity(Long sequence, JournalType type, String orderId, String symbol, String orderType, Long price, Integer count) {
        this.sequence = sequence;
        this.type = type;
        this.orderId = orderId;
        this.symbol = symbol;
        this.orderType = orderType;
        this.price = price;
        this.count = count;
    }

    @Override
    public @Nullable Long getId() {
        return sequence;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostPersist
    @PostLoad
    void markNotNew() {
        this.isNew = false;
    }

    public static JournalEntity order(long sequence, String orderId, String symbol, String orderType, long price, int count) {
        return new JournalEntity(sequence, JournalType.ORDER, orderId, symbol, orderType, price, count);
    }

    public static JournalEntity cancel(long sequence, String orderId) {
        return new JournalEntity(sequence, JournalType.CANCEL, orderId, null, null, null, null);
    }
}
