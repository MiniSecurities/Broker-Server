package com.sangyunpark99.brokerserver.engine.journal;

import com.sangyunpark99.brokerserver.engine.CancelRecord;
import com.sangyunpark99.brokerserver.engine.CommandRecord;
import com.sangyunpark99.brokerserver.engine.OrderRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DbJournal implements Journal {

    private final JournalEntityRepository journalEntityRepository;

    @Override
    public void append(CommandRecord record) {
        JournalEntity entity = toEntity(record);

        try {
            journalEntityRepository.saveAndFlush(entity);
        } catch (RuntimeException e) {
            throw new JournalStateUnknownException("저널 저장 결과를 알 수 없습니다. 번호=" + entity.getSequence(), e);
        }
    }

    private JournalEntity toEntity(CommandRecord record) {
        return switch (record) {
            case OrderRecord o -> JournalEntity.order(o.sequence(), o.orderId(), o.symbol(), o.orderType().name(), o.price(), o.count());
            case CancelRecord c -> JournalEntity.cancel(c.sequence(), c.orderId());
        };
    }
}
