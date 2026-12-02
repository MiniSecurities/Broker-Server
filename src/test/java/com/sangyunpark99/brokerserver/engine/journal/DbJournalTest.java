package com.sangyunpark99.brokerserver.engine.journal;

import com.sangyunpark99.brokerserver.engine.CancelRecord;
import com.sangyunpark99.brokerserver.engine.CommandRecord;
import com.sangyunpark99.brokerserver.engine.OrderRecord;
import com.sangyunpark99.brokerserver.engine.OrderType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DisplayName("DB 저널")
class DbJournalTest {

    @Autowired
    private JournalEntityRepository journalEntityRepository;

    private DbJournal dbJournal;

    @BeforeEach
    void setUp() {
        dbJournal = new DbJournal(journalEntityRepository);
    }

    @AfterEach
    void tearDown() {
        journalEntityRepository.deleteAll();
    }

    @Test
    @DisplayName("주문 기록을 번호와 함께 그대로 저장한다")
    void appendsOrder() {
        dbJournal.append(new OrderRecord(1, "000660", OrderType.BUY, 10_000, 5, "B-1"));

        JournalEntity saved = journalEntityRepository.findById(1L).orElseThrow();
        assertThat(saved.getType()).isEqualTo(JournalType.ORDER);
        assertThat(saved.getOrderId()).isEqualTo("B-1");
        assertThat(saved.getSymbol()).isEqualTo("000660");
        assertThat(saved.getOrderType()).isEqualTo("BUY");
        assertThat(saved.getPrice()).isEqualTo(10_000L);
        assertThat(saved.getCount()).isEqualTo(5);
    }

    @Test
    @DisplayName("취소 기록은 주문 ID만 저장하고 나머지 칸은 비운다")
    void appendsCancel() {
        dbJournal.append(new CancelRecord(1, "B-1"));

        JournalEntity saved = journalEntityRepository.findById(1L).orElseThrow();
        assertThat(saved.getType()).isEqualTo(JournalType.CANCEL);
        assertThat(saved.getOrderId()).isEqualTo("B-1");
        assertThat(saved.getPrice()).isNull();
        assertThat(saved.getCount()).isNull();
    }

    @Test
    @DisplayName("같은 번호로 다시 저장하면 예외가 나고 먼저 저장된 기록은 바뀌지 않는다")
    void rejectsDuplicateSequence() {
        dbJournal.append(new OrderRecord(2, "000660", OrderType.BUY, 10_000, 5, "B"));

        assertThatThrownBy(() -> dbJournal.append(new OrderRecord(2, "000660", OrderType.SELL, 9_000, 3, "C")))
                .isInstanceOf(JournalStateUnknownException.class);

        JournalEntity saved = journalEntityRepository.findById(2L).orElseThrow();
        assertThat(saved.getOrderId()).isEqualTo("B");
        assertThat(saved.getPrice()).isEqualTo(10_000L);
    }

    @Test
    @DisplayName("저장한 기록을 번호 순서대로 다시 읽는다")
    void readsAllInSequenceOrder() {
        dbJournal.append(new OrderRecord(1, "035720", OrderType.SELL, 10_000, 10, "S-1"));
        dbJournal.append(new CancelRecord(2, "S-1"));

        List<CommandRecord> records = dbJournal.readAll();

        assertThat(records).containsExactly(
                new OrderRecord(1, "035720", OrderType.SELL, 10_000, 10, "S-1"),
                new CancelRecord(2, "S-1"));
    }
}
