package com.sangyunpark99.brokerserver.engine.journal;

import com.sangyunpark99.brokerserver.engine.CancelRecord;
import com.sangyunpark99.brokerserver.engine.CommandRecord;
import com.sangyunpark99.brokerserver.engine.OrderRecord;
import com.sangyunpark99.brokerserver.engine.OrderType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;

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

    @Override
    public List<CommandRecord> readAll() {
        return journalEntityRepository.findAll(Sort.by("sequence")).stream()
                .map(this::toRecord)
                .toList();
    }

    private CommandRecord toRecord(JournalEntity entity) {
        return switch (entity.getType()) {
            case ORDER -> new OrderRecord(entity.getSequence(), entity.getSymbol(), OrderType.valueOf(entity.getOrderType()),
                    entity.getPrice(), entity.getCount(), entity.getOrderId());
            case CANCEL -> new CancelRecord(entity.getSequence(), entity.getOrderId());
        };
    }
}
