package com.dakinnir.linkservice.service;

import com.dakinnir.linkservice.dto.CreateLinkRequest;
import com.dakinnir.linkservice.dto.LinkResponse;
import com.dakinnir.linkservice.exception.LinkNotFoundException;
import com.dakinnir.linkservice.model.Link;
import com.dakinnir.linkservice.repository.LinkRepository;
import com.dakinnir.linkservice.util.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final LinkRepository linkRepository;

    @Value("${linkservice.base-url}")
    private String baseUrl; // e.g., http://localhost:8082

    public LinkResponse createLink(CreateLinkRequest request, String userEmail) {
        // Generate a unique short code
        String shortCode = ShortCodeGenerator.generate();

        Link link = Link.builder()
                .originalUrl(request.getOriginalUrl())
                .shortCode(shortCode)
                .userEmail(userEmail)
                .clickCount(0L)
                .build();

        linkRepository.save(link);

        return LinkResponse.builder()
                .shortCode(link.getShortCode())
                .originalUrl(link.getOriginalUrl())
                .shortUrl(baseUrl + "/" + link.getShortCode())
                .clickCount(link.getClickCount())
                .build();
    }

    public LinkResponse getLinkByShortCode(String shortCode) {
        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new LinkNotFoundException("Link not found"));

        // Optionally, increment click count
        link.setClickCount(link.getClickCount() + 1);
        linkRepository.save(link);

        return LinkResponse.builder()
                .shortCode(link.getShortCode())
                .originalUrl(link.getOriginalUrl())
                .shortUrl(baseUrl + "/" + link.getShortCode())
                .clickCount(link.getClickCount())
                .build();
    }

    public List<LinkResponse> getLinksForUser(String userEmail) {
        List<Link> links = linkRepository.findByUserEmail(userEmail);
        return links.stream().map(link ->
                LinkResponse.builder()
                        .shortCode(link.getShortCode())
                        .originalUrl(link.getOriginalUrl())
                        .shortUrl(baseUrl + "/" + link.getShortCode())
                        .clickCount(link.getClickCount())
                        .build()
        ).collect(Collectors.toList());
    }

    public void deleteLink(Long id, String userEmail) {
        Link link = linkRepository.findById(id)
                .orElseThrow(() -> new LinkNotFoundException("Link not found"));
        if (!link.getUserEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized");
        }
        linkRepository.delete(link);
    }
}