package com.venkat.orders;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/pg")
public class PagingLabController {

    private final OrderJpaRepository repository;
    public PagingLabController(OrderJpaRepository repository){
        this.repository=repository;
    }

    @GetMapping("/a")
    @Transactional(readOnly = true)
    public String offset(@RequestParam int page, @RequestParam int size) {
        Pageable pageable = PageRequest.of(page, size);          // page is 0-based
        Page<Order> result = repository.findAll(pageable);       // Page<T> is a List plus totals
        result.forEach(o -> o.getLines().size());                // wake every lazy collection
        return result.getNumberOfElements() + " of " + result.getTotalElements()
                + " (page " + result.getNumber() + "/" + result.getTotalPages() + ")";
    }

    @GetMapping("/b")
    @Transactional(readOnly = true)
    public String fetchJoin(@RequestParam int page, @RequestParam int size) {
        Pageable pageable = PageRequest.of(page, size);          // page is 0-based
        Page<Order> result = repository.findAllWithLines(pageable);       // Page<T> is a List plus totals
        result.forEach(o -> o.getLines().size());                // wake every lazy collection
        return result.getNumberOfElements() + " of " + result.getTotalElements()
                + " (page " + result.getNumber() + "/" + result.getTotalPages() + ")";
    }
}
