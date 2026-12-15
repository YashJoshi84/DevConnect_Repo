package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded summary of a developer, used when another resource (e.g. a project's owner)
 * refers to a developer. Avoids serialising the full entity graph.
 */
public class DeveloperSummaryDTO {
    private Long id;
    private String name;

    public static DeveloperSummaryDTO from(Developer developer) {
        DeveloperSummaryDTO dto = new DeveloperSummaryDTO();
        dto.id = developer.getDeveloperId();
        dto.name = developer.getName();
        return dto;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
