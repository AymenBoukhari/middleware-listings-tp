package com.app.listings.web.controller;

import com.app.listings.application.service.ListingService;
import com.app.listings.application.service.UserService;
import com.app.listings.domain.entity.Listing;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.HttpStatus;
import java.net.URI;
import java.util.List;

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
    public List<ListingResponseDto> list() {
        throw new UnsupportedOperationException("Not implemented yet");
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