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

    /** Anonymous caller (no credentials) -> null. */
    private Long callerId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return userService.findByEmail(authentication.getName()).getId();
    }

    @PostMapping
    public ResponseEntity<ListingResponseDto> create(@Valid @RequestBody ListingRequestDto request,
                                                     Authentication authentication) {
        Listing created = listingService.create(callerId(authentication), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(ListingResponseDto.from(created));
    }

    @GetMapping
    public Page<ListingResponseDto> list(@RequestParam(required = false) Category category,
                                         @RequestParam(required = false) BigDecimal maxPrice,
                                         @PageableDefault(size = 20) Pageable pageable,
                                         Authentication authentication) {
        return listingService.list(category, maxPrice, callerId(authentication), pageable)
                .map(ListingResponseDto::from);
    }

    @GetMapping("/{id}")
    public ListingResponseDto get(@PathVariable Long id, Authentication authentication) {
        return ListingResponseDto.from(listingService.findById(id, callerId(authentication)));
    }

    @PutMapping("/{id}")
    public ListingResponseDto update(@PathVariable Long id,
                                     @Valid @RequestBody ListingRequestDto request,
                                     Authentication authentication) {
        return ListingResponseDto.from(
                listingService.update(id, callerId(authentication), request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        listingService.delete(id, callerId(authentication));
    }
}