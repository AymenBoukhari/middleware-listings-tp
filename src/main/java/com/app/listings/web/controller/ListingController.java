package com.app.listings.web.controller;

import com.app.listings.application.service.ListingService;
import com.app.listings.application.service.UserService;
import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingResponseDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/listings")
public class ListingController {

    private final ListingService listingService;
    private final UserService userService;

    public ListingController(ListingService listingService, UserService userService) {
        this.listingService = listingService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ListingResponseDto> create(@Valid @RequestBody ListingRequestDto request,
                                                     Authentication authentication) {
        Long callerId = userService.findByEmail(authentication.getName()).getId();
        Listing created = listingService.create(callerId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(ListingResponseDto.from(created));
    }

    @GetMapping
    public Page<ListingResponseDto> list(@RequestParam(required = false) Category category,
                                         @RequestParam(required = false) BigDecimal maxPrice,
                                         @PageableDefault(size = 20) Pageable pageable) {
        return listingService.list(category, maxPrice, pageable)
                .map(ListingResponseDto::from);
    }

    @GetMapping("/{id}")
    public ListingResponseDto get(@PathVariable Long id) {
        return ListingResponseDto.from(listingService.findById(id, null));
    }

    @PutMapping("/{id}")
    public ListingResponseDto update(@PathVariable Long id,
                                     @Valid @RequestBody ListingRequestDto request,
                                     Authentication authentication) {
        Long callerId = userService.findByEmail(authentication.getName()).getId();
        return ListingResponseDto.from(listingService.update(id, callerId, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        Long callerId = userService.findByEmail(authentication.getName()).getId();
        listingService.delete(id, callerId);
    }
}