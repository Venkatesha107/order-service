package com.venkat.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

//For each of the two methods: long before = repo.count(),
//assertThatThrownBy(...) on the call, then assert repo.count() - before
//equals a number you fill in.


@SpringBootTest
public class SelfInvocationTest {
    @Autowired CheckoutLabService cs;
    @Autowired OrderJpaRepository repo;


    @Test
    public void auditviaThis(){
        long before = repo.count();
        assertThatThrownBy(() -> cs.placeViaThis()).isInstanceOf(RuntimeException.class);
        assertThat(repo.count() - before).isEqualTo(0);
    }

    @Test
    public void auditviaBean() {
        long before = repo.count();
        assertThatThrownBy(() -> cs.placeViaBean()).isInstanceOf(RuntimeException.class);
        assertThat(repo.count() - before).isEqualTo(1);

    }
}
