package com.venkat.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@SpringBootTest
public class VersionRaceTest {
    @Autowired
    VersionLabService lab;

    @Test
    void secondStaleWriterGets409Material(){
        Long id=1L;
        Order userA = lab.loadAsUser(id);
        Order userB = lab.loadAsUser(id);

        lab.saveAsUser(userA, new BigDecimal("111.00"));
        assertThatThrownBy(() -> lab.saveAsUser(userB, new BigDecimal("999.00")))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
        assertThat(lab.loadAsUser(id).getVersion()).isEqualTo(userA.getVersion() + 1);
    }
}
