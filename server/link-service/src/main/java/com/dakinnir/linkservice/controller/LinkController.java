package com.dakinnir.linkservice.controller;

import com.dakinnir.linkservice.dto.CreateLinkRequest;
import com.dakinnir.linkservice.dto.LinkResponse;
import com.dakinnir.linkservice.service.LinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/links")
@RequiredArgsConstructor
public class LinkController {

    private final LinkService linkService;

    @PostMapping
    public ResponseEntity<LinkResponse> createLink(
            @RequestBody @Valid CreateLinkRequest request,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        LinkResponse response = linkService.createLink(request, userEmail);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<LinkResponse> redirect(@PathVariable String shortCode) {
        LinkResponse response = linkService.getLinkByShortCode(shortCode);
        // For actual redirect, controllers can return ResponseEntity.status(302).location(URI)
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<LinkResponse>> getUserLinks(Authentication authentication) {
        String userEmail = authentication.getName();
        List<LinkResponse> links = linkService.getLinksForUser(userEmail);
        return ResponseEntity.ok(links);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLink(@PathVariable Long id, Authentication authentication) {
        String userEmail = authentication.getName();
        linkService.deleteLink(id, userEmail);
        return ResponseEntity.noContent().build();
    }
}