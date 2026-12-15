package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns skill names from request DTOs into managed Skill entities.
 * Existing skills are looked up case-insensitively through SkillRepository; names that do
 * not exist yet are created with the default category "General". Blank names and
 * case-insensitive duplicates are ignored.
 */
@Component
public class SkillResolver {

    static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> names) {
        if (names == null) {
            return new ArrayList<>();
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String name : names) {
            if (name != null && !name.isBlank()) {
                unique.putIfAbsent(name.trim().toLowerCase(), name.trim());
            }
        }
        List<Skill> skills = new ArrayList<>();
        for (String name : unique.values()) {
            skills.add(skillRepository.findFirstByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY))));
        }
        return skills;
    }
}
