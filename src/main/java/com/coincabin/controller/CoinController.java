package com.coincabin.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coincabin.model.Coin;
import com.coincabin.service.CoinService;

@RestController
@RequestMapping("/api/coins")
@CrossOrigin(origins = "*")
public class CoinController {

    private final CoinService service;

    public CoinController(CoinService service) {
        this.service = service;
    }

    // List (optional search: ?q=)
    @GetMapping
    public List<Coin> list(@RequestParam(value = "q", required = false) String q) {
        if (q == null || q.isEmpty()) return service.findAll();
        return service.search(q);
    }

    // Get one
    @GetMapping("/{id}")
    public ResponseEntity<Coin> getOne(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Create
    @PostMapping
    public ResponseEntity<Coin> create(@RequestBody Coin coin) {
        Coin saved = service.save(coin);
        return ResponseEntity.status(201).body(saved);
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<Coin> update(@PathVariable Long id, @RequestBody Coin payload) {
        return service.findById(id).map(existing -> {
            existing.setName(payload.getName());
            existing.setSymbol(payload.getSymbol());
            existing.setPrice(payload.getPrice());
            service.save(existing);
            return ResponseEntity.ok(existing);
        }).orElse(ResponseEntity.notFound().build());
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = service.delete(id);
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // Clear all (debug) — optional
    @DeleteMapping
    public ResponseEntity<Void> clearAll() {
        service.clearAll();
        return ResponseEntity.noContent().build();
    }
}
